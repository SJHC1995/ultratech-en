"""E0: inspect existing OBJ exports without rebuilding or altering their meshes.

Nearest-direction and continuous shade functions are float32 emulations of the
inspected Forge 47.4.4 source, NOT an executed Java bake or a runtime AO test.
"""
from __future__ import annotations

import csv
import hashlib
import json
import math
from pathlib import Path

import numpy as np

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / 'tmp/conduit-client-audit/game/resourcepacks/copper-shape-study-v2/assets/ultratech_cable_study/models/block'
OUT = ROOT / 'tmp/conduit-client-audit/e0-lighting'
DIRS = np.array([(0, -1, 0), (0, 1, 0), (0, 0, -1), (0, 0, 1), (-1, 0, 0), (1, 0, 0)])
NAMES = ['DOWN', 'UP', 'NORTH', 'SOUTH', 'WEST', 'EAST']
SHADE = [0.5, 1.0, 0.8, 0.8, 0.6, 0.6]
F = np.float32


def nearest(normal, epsilon):
    n = np.asarray(normal, dtype=np.float32)
    best, value = 2, np.nextafter(F(0), F(1))
    for i, direction in enumerate(DIRS):
        dot = F(F(F(n[0] * F(direction[0])) + F(n[1] * F(direction[1]))) + F(n[2] * F(direction[2])))
        if dot > F(value + F(epsilon)):
            best, value = i, dot
    return best


def continuous(normal, ambient=False):
    x, y, z = np.asarray(normal, dtype=np.float32)
    factor = F(.9) if ambient else F(F(F(3) + y) / F(4))
    return float(min(F(F(F(x*x)*F(.6)) + F(F(y*y)*factor) + F(F(z*z)*F(.8))), F(1)))


def parse(path):
    vertices, normals, faces = [], [], []
    for line in path.read_text(encoding='ascii').splitlines():
        fields = line.split()
        if not fields: continue
        if fields[0] == 'v': vertices.append([float(x) for x in fields[1:4]])
        elif fields[0] == 'vn': normals.append([float(x) for x in fields[1:4]])
        elif fields[0] == 'f': faces.append([tuple(int(x) for x in value.split('/')) for value in fields[1:]])
    return np.array(vertices), np.array(normals), faces


def centerline(mask):
    a, b = [DIRS[i].astype(float) for i in range(6) if mask & (1 << i)]
    c = np.array((8., 8., 8.)); r = 4.8; origin = c + r * (a + b)
    return np.array([c + 8*a, c + r*a] + [origin-r*(math.cos(i*math.pi/16)*b+math.sin(i*math.pi/16)*a) for i in range(1,9)] + [c+8*b]) / 16


def closest(point, chain):
    answers = []
    for a, b in zip(chain, chain[1:]):
        ab = b-a; t = np.clip(np.dot(point-a,ab)/np.dot(ab,ab),0,1)
        answers.append(a+t*ab)
    return min(answers, key=lambda p: np.linalg.norm(point-p))


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    rows, summaries, grids = [], [], {}
    for mask in range(64):
        path = SOURCE / f'copper_network_{mask:02d}.obj'
        vertices, normals, faces = parse(path)
        ports = [DIRS[i] for i in range(6) if mask & (1 << i)]
        bend = len(ports)==2 and np.dot(*ports)==0
        chain = centerline(mask) if bend else None
        agreement, planarity, outward = [], [], []
        native, diffuse = [], []
        near, different = 0, 0
        for index, face in enumerate(faces):
            points = vertices[[v[0]-1 for v in face]]
            stored = normals[[v[2]-1 for v in face]]
            geometric = np.cross(points[1]-points[0],points[2]-points[0])
            length = np.linalg.norm(geometric)
            if length < 1e-12: raise ValueError((mask,index,'degenerate face'))
            geometric /= length
            dot = min(float(np.dot(geometric,n/np.linalg.norm(n))) for n in stored)
            agreement.append(dot)
            planar = max(abs(float(np.dot(geometric,p-points[0]))) for p in points)
            planarity.append(planar)
            if chain is not None:
                center=points.mean(axis=0); radial=center-closest(center,chain)
                outward.append(float(np.dot(geometric,radial)))
            n = stored[0]
            direction = nearest(n,1e-6); strict=nearest(n,0)
            sorted_axes=sorted(abs(F(x)) for x in n)
            margin=float(sorted_axes[-1]-sorted_axes[-2])
            near += margin < .001; different += direction != strict
            normal_shade=continuous(n)
            native.append(SHADE[direction]); diffuse.append(normal_shade)
            rows.append({'mask':mask,'obj_face':index,'nx':n[0],'ny':n[1],'nz':n[2],
                         'stable_direction_emulated':NAMES[direction], 'strict_direction_emulated':NAMES[strict],
                         'axis_margin':margin, 'native_shade_emulated':SHADE[direction],
                         'normal_shade_emulated':normal_shade, 'ambient_shade_emulated':continuous(n,True),
                         'stored_geometric_dot_min':dot,'nonplanarity_blocks':planar})
        summary={'mask':mask,'faces':len(faces),'sha256':hashlib.sha256(path.read_bytes()).hexdigest(),
                 'normal_dot_min':min(agreement),'max_nonplanarity_blocks':max(planarity),
                 'near_tie_faces':int(near),'stable_vs_strict_differences':int(different),
                 'outwardness':'certified against analytic swept centerline' if bend else 'not certified for this mask',
                 'outward_dot_min':min(outward) if outward else None,
                 'max_ring_native_step':None,'max_ring_continuous_step':None}
        if bend:
            assert len(faces)==80 and all(len(f)==4 for f in faces), 'Ring topology differs; do not guess indexing'
            grid=np.array(native).reshape(10,8); smooth=np.array(diffuse).reshape(10,8)
            summary['max_ring_native_step']=float(np.max(np.abs(np.diff(grid,axis=0))))
            summary['max_ring_continuous_step']=float(np.max(np.abs(np.diff(smooth,axis=0))))
            grids[str(mask)]={'native':grid.tolist(),'normal_based':smooth.tolist()}
            assert min(outward)>0,(mask,'inward sweep face')
        assert min(agreement)>.999999,(mask,'stored normal mismatch')
        assert max(planarity)<1e-7,(mask,'nonplanar face')
        summaries.append(summary)
    with (OUT/'faces.csv').open('w',encoding='ascii',newline='') as f:
        writer=csv.DictWriter(f,fieldnames=list(rows[0]));writer.writeheader();writer.writerows(rows)
    report={'status':'PASS within declared scope','model_count':64,'face_count':len(rows),
            'source_of_epsilon':'Mapped com.mojang.math.Constants.EPSILON = 1.0E-6F',
            'limits':['Float32 emulation, not executed Java selector or bake.',
                      'Outwardness certified only for 12 two-port swept bends; composite junctions not certified.',
                      'No runtime AO path or internal-crack/overlap certification.',
                      'Ring delta only meaningful for two-port bends, not arbitrary OBJ face order.'],
            'models':summaries,'bend_grids':grids}
    (OUT/'audit.json').write_text(json.dumps(report,indent=2)+'\n',encoding='ascii')
    md=['# E0 exported-OBJ lighting audit','',*['- '+s for s in report['limits']], '',
        '| Mask | Faces | Min normal dot | Near ties | Stable/strict differences | Max native step | Max continuous step |',
        '| --- | --- | --- | --- | --- | --- | --- |']
    for s in summaries:
        fmt=lambda v: '-' if v is None else f'{v:.6f}'
        md.append(f"| {s['mask']} | {s['faces']} | {s['normal_dot_min']:.12f} | {s['near_tie_faces']} | {s['stable_vs_strict_differences']} | {fmt(s['max_ring_native_step'])} | {fmt(s['max_ring_continuous_step'])} |")
    (OUT/'REPORT.md').write_text('\n'.join(md)+'\n',encoding='ascii')
    six=summaries[6]
    print(json.dumps({'models':64,'faces':len(rows),'normal_dot_min':min(s['normal_dot_min'] for s in summaries),
                      'certified_bends':len(grids),'mask_6':six,'runtime_tests':'not executed'},indent=2))


if __name__ == '__main__': main()

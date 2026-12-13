"""Independently compare actual E4 bake normals to generator ring normals.

Reads exports only. Builds generator meshes in memory; never rewrites OBJ files.
"""
from pathlib import Path
import csv
import importlib.util
import json
import math

import numpy as np

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT/'tmp/conduit-client-audit/e4-network'


def main():
    rows = list(csv.DictReader((OUT/'smooth-normals.csv').open(newline='',encoding='ascii')))
    by_mask = {}
    for row in rows:
        by_mask.setdefault(int(row['mask']), []).append(row)
    masks = list(range(64))
    assert sorted(by_mask)==masks
    s=importlib.util.spec_from_file_location('generator',ROOT/'scripts/prepare-copper-network-study.py')
    g=importlib.util.module_from_spec(s);s.loader.exec_module(g)
    shapes=g.load_shapes()
    original=g.sweep
    expected={}

    def record(module,mesh,centers,tangents,normal,material='jacket'):
        rings=original(module,mesh,centers,tangents,normal,material)
        for center,ring in zip(centers,rings):
            for point in ring:
                direction=np.asarray(point)-np.asarray(center)
                direction=direction/np.linalg.norm(direction)
                expected[tuple(np.round(np.asarray(point)/16,6))]=direction
        return rings

    g.sweep=record
    ports={}
    smooth=hard=0
    error=0.
    angles=[]
    for mask in masks:
        expected.clear()
        g.mesh_for(shapes,mask)
        shared={}
        for row in by_mask[mask]:
            p=np.array([float(row[c]) for c in ('x','y','z')])
            key=tuple(np.round(p,6))
            old,new=int(row['old_normal']),int(row['new_normal'])
            if row['smooth']=='false':
                assert old==new,(mask,'hard face changed')
                hard+=1
                continue
            smooth+=1
            n=np.array([float(row[c]) for c in ('nx','ny','nz')])
            assert abs(np.linalg.norm(n)-1)<1e-7
            assert key in expected,(mask,key)
            current=float(np.max(np.abs(n-expected[key])))
            error=max(error,current)
            assert current<1e-5,(mask,key,current)
            assert shared.setdefault(key,new)==new,(mask,key,'shared vertex discontinuity')
            packed=np.array([((new>>shift)&255)-256 if ((new>>shift)&255)>=128 else ((new>>shift)&255)
                             for shift in (0,8,16)],dtype=float)
            packed/=np.linalg.norm(packed)
            angle=math.degrees(math.acos(np.clip(np.dot(packed,n),-1,1)))
            angles.append(angle)
            assert angle<.6,(mask,key,'normal packing error',angle)
            for i,d in enumerate(g.DIRECTIONS):
                if not (mask & (1<<i)):
                    continue
                axis=int(np.flatnonzero(d)[0])
                plane=1 if d[axis]>0 else 0
                if abs(p[axis]-plane)<1e-6:
                    transverse=tuple(np.round(np.delete(p-.5,axis),6))
                    port=ports.setdefault((mask,i),{})
                    assert port.setdefault(transverse,new)==new
        # All source sweep vertices must actually appear in the renderer export.
        assert set(shared)==set(expected),(mask,'missing or unexpected sweep vertices')
    assert len(ports)==192
    representatives={}
    for (mask,direction),ring in ports.items():
        assert len(ring)==8,(mask,direction)
        axis=direction//2
        assert representatives.setdefault(axis,ring)==ring,(mask,direction,'cross-block seam normal mismatch')
    for filename in ('smooth_night-normals.csv','smooth_torch-normals.csv'):
        assert (OUT/filename).read_bytes()==(OUT/'smooth-normals.csv').read_bytes(),filename
    report={'masks':len(masks),'csv_vertices':len(rows),'smooth_vertices':smooth,
            'preserved_hard_vertices':hard,'audited_port_rings':len(ports),
            'normals_per_port':8,'max_analytic_component_error':error,
            'max_packed_normal_angle_degrees':max(angles),
            'shared_vertex_and_cross_block_port_normals':'PASS',
            'day_night_torch_export_equality':'PASS',
            'limits':['Topology is unchanged; this does not make the octagonal silhouette circular.',
                      'Junction geometry and its interior overlaps are not certified by this audit.']}
    (OUT/'normal-audit.json').write_text(json.dumps(report,indent=2)+'\n',encoding='ascii')
    print(json.dumps(report,indent=2))


if __name__=='__main__':
    main()

"""Compare E1 actual Forge quads to E0 OBJ directions by geometry, not face order."""
from collections import Counter
import csv
import importlib.util
import json
from pathlib import Path
import numpy as np

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('copper_e0', ROOT / 'scripts/audit-copper-obj-lighting.py')
e0 = importlib.util.module_from_spec(spec)
spec.loader.exec_module(e0)


def points_set(points):
    return np.unique(np.asarray(points,dtype=float),axis=0)


def same_geometry(a,b):
    if len(a)!=len(b): return False
    distances=np.max(np.abs(a[:,None,:]-b[None,:,:]),axis=2)
    return max(distances.min(axis=0).max(),distances.min(axis=1).max())<=1e-6


def main():
    expected = {mask:[] for mask in range(64)}
    for mask in range(64):
        vertices, normals, faces = e0.parse(e0.SOURCE / f'copper_network_{mask:02d}.obj')
        for face in faces:
            points = vertices[[v[0]-1 for v in face]]
            normal = normals[face[0][2]-1]
            expected[mask].append((points_set(points),e0.NAMES[e0.nearest(normal,1e-6)]))
    expected_count=sum(map(len,expected.values()))
    actual_count=0; unmatched=0; direction_mismatches=0
    flags = Counter()
    path = ROOT / 'tmp/conduit-client-audit/game/copper-baked-directions.csv'
    with path.open(encoding='ascii', newline='') as stream:
        for row in csv.DictReader(stream):
            points = [[row[f'{axis}{v}'] for axis in 'xyz'] for v in range(4)]
            actual_count+=1
            a=points_set(points); pool=expected[int(row['mask'])]
            candidates=[i for i,(b,_) in enumerate(pool) if np.max(np.abs(a.mean(axis=0)-b.mean(axis=0)))<=1e-6 and same_geometry(a,b)]
            if not candidates: unmatched+=1
            else:
                i=next((i for i in candidates if pool[i][1]==row['direction']),candidates[0])
                _,direction=pool.pop(i)
                direction_mismatches+=direction!=row['direction']
            flags[(row['shade'],row['quad_ao'])] += 1
    missing=sum(map(len,expected.values()))
    report = {'method':'one-to-one geometry matching within 1e-6 block; no decimal hash bins',
              'actual_file':str(path.relative_to(ROOT)),
              'expected_quads':expected_count,'actual_quads':actual_count,
              'missing_geometry':missing,'unmatched_geometry':unmatched,
              'direction_mismatches':direction_mismatches,
              'flags':[{'shade':a,'quad_ao':b,'count':n} for (a,b),n in flags.items()],
              'status':'PASS' if not (missing or unmatched or direction_mismatches) else 'FAIL',
              'comparator_note':'Initial rounded-key matching falsely split values across rounding boundaries; replaced with explicit coordinate-distance matching.',
              'limits':['Baked directions verified; effective runtime AO path and visible artifact causality remain untested.']}
    (e0.OUT/'e1-comparison.json').write_text(json.dumps(report,indent=2)+'\n',encoding='ascii')
    print(json.dumps(report,indent=2))
    if missing or unmatched or direction_mismatches: raise SystemExit(1)


if __name__ == '__main__': main()

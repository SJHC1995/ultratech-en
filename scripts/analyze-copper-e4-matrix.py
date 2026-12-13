"""Read-only E4 image evidence: smooth versus face/native, world light and repeats."""
from pathlib import Path
import hashlib
import importlib.util
import json

import numpy as np
from PIL import Image

ROOT=Path(__file__).resolve().parents[1]
s=importlib.util.spec_from_file_location('base',ROOT/'scripts/analyze-copper-e2-matrix.py')
a=importlib.util.module_from_spec(s);s.loader.exec_module(a)
a.OUT=ROOT/'tmp/conduit-client-audit/e4-network'


def main():
    matrix=json.loads((a.OUT/'matrix.json').read_text())
    assert [x['label'] for x in matrix]==['native','face_normal','smooth','smooth_night','smooth_torch','repeat_face','repeat_native']
    positions={}
    images=[]
    for row in matrix:
        m=row['mode']
        assert m['case']==row['label'] and m['reload_complete'] and not m['failure']
        assert m['cache_lists']==64 and m['quads']==4574
        assert m['outer_ao_true_calls']>0 and m['outer_ao_false_calls']==0
        assert m['smooth_lighting'] and not m['forge_pipeline']
        if row['label'].startswith('smooth'):
            assert m['smooth_sweeps'] and m['normal_diffuse']
            assert m['smooth_vertices']==9152 and m['hard_vertices']==9144
            assert m['untouched_junction_quads']==2238 and m['normal_palette_bits']==1
        if m['normal_diffuse']:
            assert m['normal_selections']>0 and m['normal_fallbacks']==0
        for frame in row['frames']:
            view=frame.get('view','air' if frame['image'].endswith('-air.png') else 'ground')
            assert frame['position']==positions.setdefault(view,frame['position'])
            if 'block' in frame:
                assert frame['block']['type']=='ultratech:conduit_bundle'
                assert frame['block']['properties']['up']=='true' and frame['block']['properties']['north']=='true'
            path=a.OUT/frame['image'];images.append(path)
            with Image.open(path) as im:assert im.size==(1920,1080)
    assert len(images)==18
    native=a.image('native','ground')
    dark=native.max(axis=2)<90
    mask=np.zeros(dark.shape,dtype=bool);todo=[(60,100)]
    while todo:
        x,y=todo.pop()
        if x<0 or y<0 or y>=dark.shape[0] or x>=dark.shape[1]:continue
        if mask[y,x] or not dark[y,x]:continue
        mask[y,x]=True;todo.extend(((x-1,y),(x+1,y),(x,y-1),(x,y+1)))
    mask &= a.image('native','air').max(axis=2)<90
    assert int(mask.sum())==33154
    ground={row['label']:a.image(row['label'],'ground') for row in matrix}
    comparisons={}
    warnings=[]
    for left,right in [('native','face_normal'),('face_normal','smooth'),('native','smooth'),
                       ('face_normal','repeat_face'),('native','repeat_native'),
                       ('smooth','smooth_night'),('smooth_night','smooth_torch')]:
        result=a.compare(ground[left],ground[right],mask)
        comparisons[left+'_vs_'+right]=result
        if right=='repeat_native':
            if result['changed_pixels']:
                warnings.append('Native control is not pixel-identical after the lighting sequence; cause not established.')
        elif right.startswith('repeat_'):assert result['changed_pixels']==0
        else:assert result['changed_pixels']>0
    mean={name:float((frame[mask] @ [.2126,.7152,.0722]).mean()) for name,frame in ground.items()}
    assert mean['smooth_night']<mean['smooth'] and mean['smooth_torch']>mean['smooth_night']
    confirmations=json.loads((a.OUT/'native-confirmation.json').read_text())
    assert len(confirmations)==2
    for frame in confirmations:
        assert frame['position']==positions['ground']
        images.append(a.OUT/frame['image'])
    for left,right in [('native','native_confirm_1'),('repeat_native','native_confirm_1'),
                       ('native_confirm_1','native_confirm_2')]:
        result=a.compare(a.image(left,'ground'),a.image(right,'ground'),mask)
        comparisons[left+'_vs_'+right]=result
        if left!='native':assert result['changed_pixels']==0
    report={'roi_xyxy':a.ROI,'cable_pixels':int(mask.sum()),'comparisons':comparisons,
            'status':'needs_review' if warnings else 'passed','warnings':warnings,
            'mean_luma_code':mean,'method':'Unmodified screenshots, fixed cable mask; RGB code statistics, not physical luminance.',
            'screenshot_sha256':{p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in images}}
    (a.OUT/'comparison.json').write_text(json.dumps(report,indent=2)+'\n',encoding='ascii')
    print(json.dumps({k:v for k,v in report.items() if k!='screenshot_sha256'},indent=2))
    if warnings:
        print('NEEDS REVIEW: native repeat differs; evidence retained, no exact-repeat acceptance claimed')
        raise SystemExit(2)
    print('PASS: eighteen matrix frames and two confirmations; world light response and controls restored')


if __name__=='__main__':
    main()

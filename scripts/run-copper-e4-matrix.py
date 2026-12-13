"""Capture analytic sweep normals in the existing owned disposable copper world."""
from pathlib import Path
import argparse
import importlib.util
import json
import shutil
import time

ROOT = Path(__file__).resolve().parents[1]
s = importlib.util.spec_from_file_location('e2', ROOT/'scripts/run-copper-e2-matrix.py')
e2 = importlib.util.module_from_spec(s); s.loader.exec_module(e2)
e2.OUT = e2.base.AUDIT/'e4-network'; e2.OUT.mkdir(parents=True, exist_ok=True)


def network_capture(label, view):
    cameras = {'overview':(9.8,66.6,18.2,3.8,65.,12.1),
               'tee':(4.7,63.7,14.2,3.5,64.5,12.5)}
    x,y,z,tx,ty,tz = cameras[view]
    e2.base.command(f'tp @s {x} {y} {z}')
    e2.base.call('look.at', {'x':tx, 'y':ty, 'z':tz})
    time.sleep(2)
    filename = e2.OUT/f'{label}-{view}.png'
    e2.base.call('capture.screenshot', {'output':str(filename), 'gui':False})
    return {'image':filename.name, 'view':view, 'position':e2.base.call('position.get')}


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--disposable-world-confirmed', action='store_true', required=True)
    p.parse_args()
    status = e2.base.call('status.all')
    assert status.get('inWorld') and not status.get('screen', {}).get('open')
    for lift in (0,4):
        block = e2.base.call('block.get', {'x':18,'y':64+lift,'z':12})
        assert block['type']=='ultratech:conduit_bundle'
        assert block['properties']['up']=='true' and block['properties']['north']=='true'
    tee = e2.base.call('block.get', {'x':3,'y':64,'z':12})
    assert tee['type']=='ultratech:conduit_bundle'
    assert sum(v=='true' for v in tee['properties'].values())==3
    assert e2.base.call('block.get', {'x':17,'y':64,'z':12})['type']=='minecraft:air'
    cases = [('native',False,False,'day'), ('face_normal',True,False,'day'),
             ('smooth',True,True,'day'), ('smooth_night',True,True,'night'),
             ('smooth_torch',True,True,'torch'), ('repeat_face',True,False,'day'),
             ('repeat_native',False,False,'day')]
    results = []
    torch_present = False
    try:
        for label,normal,smooth,phase in cases:
            print('Reloading',label,flush=True)
            e2.base.command('time set '+('noon' if phase=='day' else 'midnight'))
            wanted_torch = phase=='torch'
            if wanted_torch != torch_present:
                e2.base.command('setblock 17 64 12 '+('minecraft:torch' if wanted_torch else 'minecraft:air'))
                torch_present = wanted_torch
            e2.settings(label, normal=normal, smooth=smooth)
            frames = [e2.capture(label,lift) for lift in ((0,4) if phase=='day' else (0,))]
            if label in ('native','face_normal','smooth'):
                frames += [network_capture(label,view) for view in ('overview','tee')]
            e2.client_command('copper_e2_status')
            time.sleep(.3)
            mode = json.loads((e2.GAME/'copper-e2-status.json').read_text())
            assert mode['case']==label and mode['reload_complete'] and not mode['failure']
            assert mode['quads']==4574 and mode['cache_lists']==64
            assert mode['normal_diffuse']==normal and mode['smooth_sweeps']==smooth
            assert mode['outer_ao_true_calls']>0 and mode['smooth_lighting'] and not mode['forge_pipeline']
            if normal:
                assert mode['normal_selections']>0 and mode['normal_fallbacks']==0
            if smooth:
                assert mode['smooth_vertices']>0 and mode['hard_vertices']>0 and mode['untouched_junction_quads']>0
                shutil.copyfile(e2.GAME/'copper-sweep-normals.csv', e2.OUT/f'{label}-normals.csv')
            torch = e2.base.call('block.get', {'x':17,'y':64,'z':12})
            assert torch['type']==('minecraft:torch' if wanted_torch else 'minecraft:air')
            results.append({'label':label,'phase':phase,'mode':mode,'frames':frames,'tee':tee,'torch':torch})
            (e2.OUT/'matrix.json').write_text(json.dumps(results,indent=2)+'\n', encoding='ascii')
            print('Captured',label,'smooth vertices',mode['smooth_vertices'],flush=True)
    finally:
        (e2.GAME/'copper-e2.properties').write_text('case=baseline\nao_off=false\nshade_off=false\nquad_ao=keep\nnormal_diffuse=false\nsmooth_sweeps=false\n',encoding='ascii')
        if torch_present:
            e2.base.command('setblock 17 64 12 minecraft:air')
        e2.base.command('time set noon')
    print('PASS: seven E4 cases, eighteen native screenshots',flush=True)


if __name__=='__main__':
    main()

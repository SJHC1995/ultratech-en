"""Real six-direction copper junction in the owned disposable visual-study world."""
from pathlib import Path
import argparse
import importlib.util
import json
import time

ROOT=Path(__file__).resolve().parents[1]
s=importlib.util.spec_from_file_location('e2',ROOT/'scripts/run-copper-e2-matrix.py')
e2=importlib.util.module_from_spec(s);s.loader.exec_module(e2)
OUT=e2.base.AUDIT/'six-way-2026-12-09'
CENTER=(28,66,12)
DIRECTIONS=[('down',(0,-1,0)),('up',(0,1,0)),('north',(0,0,-1)),
            ('south',(0,0,1)),('west',(-1,0,0)),('east',(1,0,0))]
TAG='{conduit_tiers:[I;-1,-1,1,-1,-1,-1,-1,-1]}'
CAMERAS={'front':(32.5,67.0,16.5),'back':(24.5,66.8,8.5),
         'top':(31.0,70.0,15.0),'underside':(31.5,63.4,15.5),
         'detail':(30.2,66.0,14.3)}


def point(axis,distance=1):
    return tuple(c+v*distance for c,v in zip(CENTER,axis))


def inspect():
    block=e2.base.call('block.get',dict(zip(('x','y','z'),CENTER)))
    assert block['type']=='ultratech:conduit_bundle',block
    mask=sum(1<<i for i,(name,_) in enumerate(DIRECTIONS) if block['properties'][name]=='true')
    return {'mask':mask,'block':block}


def put(pos):
    e2.base.command('setblock '+' '.join(map(str,pos))+' ultratech:conduit_bundle'+TAG)


def capture(label,view):
    x,y,z=CAMERAS[view]
    e2.base.command(f'tp @s {x} {y} {z}')
    e2.base.call('look.at',{'x':28.5,'y':66.5,'z':12.5})
    time.sleep(2)
    path=OUT/f'{label}.png'
    e2.base.call('capture.screenshot',{'output':str(path),'gui':False})
    return {'image':path.name,'view':view,'position':e2.base.call('position.get'),'center':inspect()}


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--disposable-world-confirmed',action='store_true',required=True)
    p.parse_args()
    status=e2.base.call('status.all')
    assert status.get('inWorld') and not status.get('screen',{}).get('open')
    OUT.mkdir(parents=True,exist_ok=True)
    assert not (OUT/'evidence.json').exists(),'Do not overwrite an earlier accepted evidence set'
    positions=[CENTER]+[point(axis,n) for _,axis in DIRECTIONS for n in (1,2)]
    floor=[(x,63,z) for x in range(24,33) for z in range(8,17)]
    # This is a new bounded area separate from previous fixtures. Refuse to
    # overwrite existing blocks; do not issue a broad terrain-clearing fill.
    for pos in positions+floor:
        b=e2.base.call('block.get',dict(zip(('x','y','z'),pos)))
        assert b['type']=='minecraft:air',(pos,b)
    e2.base.command('time set noon');e2.base.command('weather clear')
    e2.base.command('gamemode spectator')
    e2.base.command('fill 24 63 8 32 63 16 minecraft:smooth_quartz')
    for pos in positions:put(pos)
    time.sleep(1)
    assert inspect()['mask']==63
    frames=[];transitions=[];removed=None
    try:
        e2.settings('six_way',normal=True,smooth=True)
        for view in CAMERAS:
            frames.append(capture('six-way-'+view,view))
        for i,(name,axis) in enumerate(DIRECTIONS):
            removed=point(axis)
            e2.base.command('setblock '+' '.join(map(str,removed))+' minecraft:air')
            time.sleep(.6)
            disconnected=inspect()
            assert disconnected['mask']==63^(1<<i),(name,disconnected)
            if name=='east':frames.append(capture('east-removed-front','front'))
            put(removed);removed=None
            time.sleep(.6)
            restored=inspect();assert restored['mask']==63,(name,restored)
            transitions.append({'direction':name,'disconnected':disconnected,'restored':restored})
        frames.append(capture('east-restored-front','front'))
        e2.client_command('copper_e2_status');time.sleep(.3)
        mode=json.loads((e2.GAME/'copper-e2-status.json').read_text())
        assert mode['case']=='six_way' and mode['reload_complete'] and not mode['failure']
        assert mode['smooth_sweeps'] and mode['normal_diffuse'] and mode['normal_selections']>0
        assert mode['normal_fallbacks']==0 and mode['quads']==4574
        node_observations=[]
        for pos in positions:
            b=e2.base.call('block.get',dict(zip(('x','y','z'),pos)))
            assert b['type']=='ultratech:conduit_bundle'
            node_observations.append({'position':pos,'block':b})
        result={'scope':'Real single-copper six-way visual preview; not energy throughput acceptance',
                'center':CENTER,'mode':mode,'nodes':node_observations,'frames':frames,'transitions':transitions}
        (OUT/'evidence.json').write_text(json.dumps(result,indent=2)+'\n',encoding='ascii')
        print('PASS: real mask 63, thirteen nodes, six removal/restoration checks, seven raw views',flush=True)
    finally:
        if removed is not None:put(removed)
        (e2.GAME/'copper-e2.properties').write_text('case=baseline\nao_off=false\nshade_off=false\nquad_ao=keep\nnormal_diffuse=false\nsmooth_sweeps=false\n',encoding='ascii')


if __name__=='__main__':main()

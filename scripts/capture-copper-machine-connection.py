"""Attach real FE endpoints to the existing disposable six-way copper fixture."""
from pathlib import Path
import argparse
import importlib.util
import json
import time

ROOT=Path(__file__).resolve().parents[1]
s=importlib.util.spec_from_file_location('e2',ROOT/'scripts/run-copper-e2-matrix.py')
e2=importlib.util.module_from_spec(s);s.loader.exec_module(e2)
OUT=e2.base.AUDIT/'machine-connection-2026-12-09'


def block(x,y,z):return e2.base.call('block.get',{'x':x,'y':y,'z':z})


def energy_query():
    e2.base.command('gamerule sendCommandFeedback true')
    e2.base.command('data get block 31 66 12 energy')
    time.sleep(.5)
    history=e2.base.call('chat.history',{'last':4})
    e2.base.command('gamerule sendCommandFeedback false')
    return history


def capture(label,position,target):
    x,y,z=position
    e2.base.command(f'tp @s {x} {y} {z}')
    e2.base.call('look.at',dict(zip(('x','y','z'),target)))
    e2.base.call('chat.clear')
    time.sleep(2)
    path=OUT/f'{label}.png'
    e2.base.call('capture.screenshot',{'output':str(path),'gui':False})
    return {'image':path.name,'position':e2.base.call('position.get'),'target':target}


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--disposable-world-confirmed',action='store_true',required=True)
    p.parse_args()
    status=e2.base.call('status.all')
    assert status.get('inWorld') and not status.get('screen',{}).get('open')
    OUT.mkdir(parents=True,exist_ok=True)
    assert not (OUT/'evidence.json').exists(),'Do not overwrite prior evidence'
    for x in (25,31):assert block(x,66,12)['type']=='minecraft:air'
    for x in (26,28,30):assert block(x,66,12)['type']=='ultratech:conduit_bundle'
    center=block(28,66,12);assert all(center['properties'][d]=='true' for d in ('down','up','north','south','west','east'))
    before_tip=block(30,66,12);assert before_tip['properties']['east']=='false'
    try:
        e2.settings('six_way_machine',normal=True,smooth=True)
        e2.base.command('time set noon')
        e2.base.command('setblock 31 66 12 ultratech:water_electrolyzer[facing=south]')
        time.sleep(1)
        machine=block(31,66,12);assert machine['type']=='ultratech:water_electrolyzer',machine
        tip=block(30,66,12);assert tip['properties']['east']=='true' and tip['properties']['west']=='true',tip
        unpowered=energy_query()
        e2.base.command('setblock 25 66 12 ultratech:creative_energy_core')
        time.sleep(5)
        assert block(25,66,12)['type']=='ultratech:creative_energy_core'
        assert block(26,66,12)['properties']['west']=='true'
        powered=energy_query()
        frames=[capture('machine-network',(33.5,68.,18.),(28.5,66.5,12.5)),
                capture('machine-endpoint',(29.3,66.0,15.1),(30.9,66.5,12.5)),
                capture('machine-reverse',(32.8,66.1,10.0),(30.8,66.5,12.5))]
        e2.client_command('copper_e2_status');time.sleep(.3)
        mode=json.loads((e2.GAME/'copper-e2-status.json').read_text())
        assert mode['case']=='six_way_machine' and mode['reload_complete']
        result={'machine':machine,'source':block(25,66,12),'before_tip':before_tip,'connected_tip':tip,
                'center':block(28,66,12),'unpowered_energy_query':unpowered,'powered_energy_query':powered,
                'mode':mode,'frames':frames,
                'known_limit':'Endpoint conduit blocks use the existing production geometry; the copper preview excludes endpoints.'}
        (OUT/'evidence.json').write_text(json.dumps(result,indent=2)+'\n',encoding='ascii')
        print(json.dumps({'unpowered':unpowered,'powered':powered},indent=2),flush=True)
        print('PASS: actual water electrolyzer and creative source connected; three native views saved',flush=True)
    finally:
        e2.base.command('gamerule sendCommandFeedback false')
        (e2.GAME/'copper-e2.properties').write_text('case=baseline\nao_off=false\nshade_off=false\nquad_ao=keep\nnormal_diffuse=false\nsmooth_sweeps=false\n',encoding='ascii')


if __name__=='__main__':main()

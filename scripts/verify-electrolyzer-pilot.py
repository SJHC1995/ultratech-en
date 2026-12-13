"""Stage and inspect the real single-machine art pilot in a separate reference bay."""
from pathlib import Path
import argparse
import hashlib
import importlib.util
import json
import time

from PIL import Image

ROOT=Path(__file__).resolve().parents[1]
s=importlib.util.spec_from_file_location('e2',ROOT/'scripts/run-copper-e2-matrix.py')
e=importlib.util.module_from_spec(s);s.loader.exec_module(e)
OUT=e.base.AUDIT/'electrolyzer-r3-2026-12-09'
M=(48,64,14);SOURCE=(44,64,9)
TAG='{conduit_tiers:[I;-1,-1,1,-1,-1,-1,-1,-1]}'
WIRES=[(44,64,z) for z in (10,11,12)]+[(x,64,12) for x in (45,46,47)]+[(47,64,z) for z in (13,14)]
DIRECTIONS=[('down',(0,-1,0)),('up',(0,1,0)),('north',(0,0,-1)),
            ('south',(0,0,1)),('west',(-1,0,0)),('east',(1,0,0))]


def block(pos):return e.base.call('block.get',dict(zip(('x','y','z'),pos)))


def put(pos,value):e.base.command('setblock '+' '.join(map(str,pos))+' '+value)


def wait_link(pos, direction):
    """Connection refresh is periodic (20 ticks), not synchronous with setblock."""
    deadline=time.monotonic()+5
    while time.monotonic()<deadline:
        observed=block(pos)
        if observed.get('properties',{}).get(direction)=='true':return observed
        time.sleep(.25)
    raise AssertionError((direction,pos,observed))


def capture(label,pos,target=(48.5,64.75,14.5)):
    e.base.command('tp @s '+' '.join(map(str,pos)))
    e.base.call('look.at',dict(zip(('x','y','z'),target)))
    e.base.call('chat.clear');time.sleep(2)
    path=OUT/f'{label}.png'
    e.base.call('capture.screenshot',{'output':str(path),'gui':False})
    return {'image':path.name,'position':e.base.call('position.get'),'machine':block(M)}


def energy():
    e.base.command('gamerule sendCommandFeedback true')
    e.base.command('data get block 48 64 14 energy');time.sleep(.3)
    history=e.base.call('chat.history',{'last':4})
    e.base.command('gamerule sendCommandFeedback false')
    replies=[json.loads(x['raw']) for x in history['messages'] if 'raw' in x]
    replies=[x for x in replies if x.get('translate')=='commands.data.block.query' and x['with'][:3]==['48','64','14']]
    assert replies,history
    return {'fe':int(replies[-1]['with'][-1]['text']),'reply':replies[-1]}


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--disposable-world-confirmed',action='store_true',required=True)
    parser.add_argument('--reuse-existing-fixture',action='store_true')
    args=parser.parse_args()
    assert e.base.call('status.all').get('inWorld')
    OUT.mkdir(parents=True,exist_ok=True)
    assert not (OUT/'evidence.json').exists(),'Do not overwrite accepted evidence'
    if args.reuse_existing_fixture:
        # Refuse to repurpose any unrecognized location or ordinary save.
        assert block(M)['type']=='ultratech:water_electrolyzer'
        assert block(SOURCE)['type']=='ultratech:creative_energy_core'
        for pos in WIRES:assert block(pos)['type']=='ultratech:conduit_bundle'
        put(SOURCE,'minecraft:air')
    else:
        for pos in [M,SOURCE]+WIRES:
            assert block(pos)['type']=='minecraft:air',pos
    # Only fill air. Preserve every earlier test fixture rather than deleting it.
    e.base.command('fill 40 63 8 57 63 20 minecraft:gray_concrete replace minecraft:air')
    assert block((48,63,14))['type']=='minecraft:gray_concrete'
    put(M,'ultratech:water_electrolyzer[facing=south]')
    for pos in WIRES:put(pos,'ultratech:conduit_bundle'+TAG)
    e.base.command('fill 40 64 10 57 67 10 minecraft:gray_concrete replace minecraft:air')
    e.base.command('fill 47 63 17 50 63 17 minecraft:yellow_terracotta replace minecraft:gray_concrete')
    e.base.command('time set noon');e.base.command('weather clear')
    frames=[];ports=[];temporary=None;before=energy()
    assert before['fe']==0
    put(SOURCE,'ultratech:creative_energy_core')
    time.sleep(5);after=energy();assert after['fe']>0
    try:
        e.settings('electrolyzer_r3',normal=True,smooth=True)
        frames.append(capture('pilot-overview',(53.8,65.,20.8)))
        frames.append(capture('pilot-close',(50.5,64.,17.2)))
        frames.append(capture('pilot-front',(48.5,64.,18.)))
        frames.append(capture('pilot-rear',(50.5,64.,12.)))
        # Rotation is an existing state property; no registry/state migration.
        for facing in ('north','east','west'):
            put(M,'ultratech:water_electrolyzer[facing='+facing+']')
            assert block(M)['properties']['facing']==facing
            frames.append(capture('facing-'+facing,(50.5,64.,17.2)))
        put(M,'ultratech:water_electrolyzer[facing=south]')
        for i,(name,axis) in enumerate(DIRECTIONS):
            pos=tuple(a+b for a,b in zip(M,axis))
            original=block(pos)
            if name=='west':
                assert original['type']=='ultratech:conduit_bundle'
                observed=original
            else:
                expected='minecraft:gray_concrete' if name=='down' else 'minecraft:air'
                assert original['type']==expected,(name,original)
                temporary=(pos,expected)
                put(pos,'ultratech:conduit_bundle'+TAG)
                observed=block(pos)
            opposite=DIRECTIONS[i^1][0]
            observed=wait_link(pos,opposite)
            assert observed['properties'][opposite]=='true',(name,observed)
            ports.append({'face':name,'conduit':observed,'position':pos})
            if temporary:
                put(pos,temporary[1]);temporary=None
        # Opaque adjacency must not produce a hole through the inset shell.
        assert block((49,64,14))['type']=='minecraft:air'
        put((49,64,14),'minecraft:light_gray_concrete')
        frames.append(capture('opaque-neighbor',(50.5,64.,17.2)))
        put((49,64,14),'minecraft:air')
        e.base.command('time set midnight')
        frames.append(capture('pilot-night',(50.5,64.,17.2)))
        e.base.command('time set noon')
        frames.append(capture('pilot-final',(50.5,64.,17.2)))
        hashes={}
        for frame in frames:
            path=OUT/frame['image']
            with Image.open(path) as im:assert im.size==(1920,1080)
            hashes[path.name]=hashlib.sha256(path.read_bytes()).hexdigest()
        (OUT/'evidence.json').write_text(json.dumps({'machine':M,'source':SOURCE,'wires':WIRES,
            'energy_before':before,'energy_after':after,'ports':ports,'frames':frames,'png_sha256':hashes,
            'scope':'Single-machine art pilot, not production acceptance'},indent=2)+'\n',encoding='ascii')
        print(f'PASS: four facings, six FE links, real charge {before["fe"]}->{after["fe"]}, {len(frames)} raw screenshots',flush=True)
    finally:
        if temporary:put(*temporary)
        e.base.command('time set noon')
        (e.GAME/'copper-e2.properties').write_text('case=baseline\nao_off=false\nshade_off=false\nquad_ao=keep\nnormal_diffuse=false\nsmooth_sweeps=false\n',encoding='ascii')


if __name__=='__main__':main()


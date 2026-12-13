"""Capture the real creative-power renderer in the owned disposable audit save."""
import argparse
import importlib.util
import json
import time
from pathlib import Path

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'tmp/creative-power-r1/client'
spec=importlib.util.spec_from_file_location('base',ROOT/'scripts/capture-copper-client-study.py')
base=importlib.util.module_from_spec(spec);spec.loader.exec_module(base)


def save(name,data):
    path=OUT/(name+'.json');assert not path.exists(),path
    path.write_text(json.dumps(data,indent=2)+'\n',encoding='ascii')


def command(value):base.command(value)


def photo(name,pos=None,target=None):
    path=OUT/(name+'.png');assert not path.exists(),path
    if pos:command('tp @s '+' '.join(map(str,pos)))
    if target:base.call('look.at',dict(zip(('x','y','z'),target)))
    time.sleep(1)
    base.call('capture.screenshot',{'output':str(path),'gui':False})
    save(name+'-camera',base.call('position.get'))


def main():
    global OUT
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--disposable-world-confirmed',action='store_true',required=True)
    parser.add_argument('--reuse-fixtures',action='store_true')
    parser.add_argument('--final',action='store_true')
    parser.add_argument('--shell-r2',action='store_true')
    args=parser.parse_args()
    if args.final:OUT=ROOT/'tmp/creative-power-r1/client-final'
    if args.shell_r2:OUT=ROOT/'tmp/creative-power-shell-r2/client'
    OUT.mkdir(parents=True,exist_ok=True)
    assert base.call('status.all').get('inWorld')
    if base.call('gui.info').get('open'):base.call('gui.close')
    assert base.call('block.get',{'x':98,'y':64,'z':14})['type']=='ultratech:creative_energy_core'
    fixture=ROOT/'src/gametest/resources/gameteststructures/inventory_safety.snbt'
    assert fixture.read_bytes()==(ROOT/'tmp/conduit-client-audit/game/gameteststructures/inventory_safety.snbt').read_bytes()
    command('gamemode spectator');command('tp @s 180 65 40');command('gamemode creative')
    command('gamerule sendCommandFeedback true')
    results=[]
    for test in ('allfacemodepairsagreewithactualenergyrouting',
                 'weakesttierandsinglecomponentbudgetremainunchanged',
                 'transferticksdonotreplacestaticmodeldata',
                 'electrolyzerconduitonebatchledger','conduitprobeemptyandsingle'):
        base.call('chat.clear');command('test run '+test);time.sleep(3)
        data=base.call('chat.history',{'last':10});save('test-'+test,data)
        assert any(test+' passed!' in x.get('plain','') for x in data.get('messages',[])),data
        results.append(test);print('PASS '+test,flush=True)
    save('test-results',results)
    command('gamerule sendCommandFeedback false');command('gamemode spectator')
    command('tp @s 163 65 18')
    cores=[(160,64,14),(166,64,14)]
    neighbors=[(165,64,14),(167,64,14),(166,63,14),(166,65,14),(166,64,13),(166,64,15)]
    for pos in cores+neighbors:
        expected=('ultratech:creative_energy_core' if pos in cores else 'ultratech:conduit_bundle') if args.reuse_fixtures else 'minecraft:air'
        assert base.call('block.get',dict(zip(('x','y','z'),pos)))['type']==expected,pos
    if not args.reuse_fixtures:
        command('fill 158 62 12 169 62 17 minecraft:gray_concrete replace minecraft:air')
        command('setblock 160 63 14 minecraft:gray_concrete keep')
        for pos in cores:command('setblock '+' '.join(map(str,pos))+' ultratech:creative_energy_core')
        for pos in neighbors:command('setblock '+' '.join(map(str,pos))+' ultratech:conduit_bundle{conduit_tiers:[I;-1,-1,1,-1,-1,-1,-1,-1]}')
    save('fixture-blocks',[{'pos':pos,'block':base.call('block.get',dict(zip(('x','y','z'),pos)))} for pos in cores+neighbors])
    base.call('input.key-press',{'key':'f1'})
    try:
        photo('pipeline',(99.5,64.5,18.5),(97.0,64.2,14.5))
        photo('standalone-phase-0',(162.0,63.75,17.0),(160.5,64.5,14.5))
        time.sleep(1.5);photo('standalone-phase-1')
        time.sleep(1.5);photo('standalone-phase-2')
        photo('six-way',(169.0,64.2,18.0),(166.5,64.5,14.5))
        photo('underside',(162.0,61.8,17.0),(160.5,64.4,14.5))
    finally:base.call('input.key-press',{'key':'f1'})
    command('tp @s 162 64 18');command('gamemode creative')
    base.call('look.at',{'x':160.5,'y':64.5,'z':14.5})
    print('PASS native phases captured; client left beside the creative source',flush=True)


if __name__=='__main__':main()

"""Verify and capture real gas meshes in the owned disposable client save."""
import argparse
import importlib.util
import json
from pathlib import Path
import time

ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'tmp/gas-pipe-r1/client'
spec=importlib.util.spec_from_file_location('base',ROOT/'scripts/capture-copper-client-study.py')
base=importlib.util.module_from_spec(spec);spec.loader.exec_module(base)
TESTS=['gasallmaskshavevalidmeshandbounds','gasmixedseamsmatchallsixfaces',
       'gasmachineseatsandtierjoinsdiffer','gasrendermetadataroundtripsandcaches',
       'fluidmixedseamsandseatsallsixfaces',
       'kindorderdoesnotmovelanesandpeerportsstayaligned','initialanddeltapacketscarrynotransportcounters',
       'everyfourkindcombinationhasdisjointstraightlanes',
       'transferticksdonotreplacestaticmodeldata','compactbundletransitiongetsanarmorreducer',
       'electrolyzerconduitonebatchledger','electrolyzerindependentgasbackpressure',
       'electrolyzersharedgasratebudget','conduitprobeemptyandsingle','conduitprobemixedmodesremainbounded']


def save(name,data):
    p=OUT/(name+'.json');assert not p.exists(),p
    p.write_text(json.dumps(data,indent=2)+'\n',encoding='ascii')


def command(text):
    base.command(text);time.sleep(.2)


def photo(name,position,target):
    p=OUT/(name+'.png');assert not p.exists(),p
    command('tp @s '+' '.join(map(str,position)))
    base.call('look.at',dict(zip(('x','y','z'),target)))
    time.sleep(1.2)
    base.call('capture.screenshot',{'output':str(p),'gui':False})
    save(name+'-camera',base.call('position.get'))


def gas(pos,tier=2,mixed=False,fluid=False):
    assert base.call('block.get',dict(zip(('x','y','z'),pos)))['type']=='minecraft:air',pos
    tiers=[-1]*8;tiers[5 if fluid else 6]=tier
    if mixed:tiers[2]=1
    command('setblock '+' '.join(map(str,pos))+' ultratech:conduit_bundle{conduit_tiers:[I;'+','.join(map(str,tiers))+']}')
    assert base.call('block.get',dict(zip(('x','y','z'),pos)))['type']=='ultratech:conduit_bundle'


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--disposable-world-confirmed',action='store_true',required=True)
    args=p.parse_args();OUT.mkdir(parents=True,exist_ok=True)
    assert base.call('status.all').get('inWorld')
    if base.call('gui.info').get('open'):base.call('gui.close')
    fixture=ROOT/'src/gametest/resources/gameteststructures/inventory_safety.snbt'
    assert fixture.read_bytes()==(ROOT/'tmp/conduit-client-audit/game/gameteststructures/inventory_safety.snbt').read_bytes()
    command('gamemode spectator');command('tp @s 176 65 40');command('gamemode creative')
    command('gamerule sendCommandFeedback true')
    results=[]
    for name in TESTS:
        base.call('chat.clear');command('test run '+name);time.sleep(3)
        data=base.call('chat.history',{'last':10});save('test-'+name,data)
        ok=any(name+' passed!' in m.get('plain','') for m in data.get('messages',[]))
        print(('PASS ' if ok else 'FAIL ')+name,flush=True)
        assert ok,data
        results.append({'test':name,'messages':data})
    save('results',results)
    command('gamerule sendCommandFeedback false')
    command('gamemode spectator');command('tp @s 140 66 18')
    for x in (136,144,152):command(f'fill {x-2} 62 12 {x+4} 62 18 minecraft:gray_concrete replace minecraft:air')
    for pos in [(136,64,14),(135,64,14),(137,64,14),(136,63,14),(136,65,14),(136,64,13),(136,64,15)]:gas(pos)
    for pos,mixed in [((143,64,14),False),((144,64,14),False),((145,64,14),True)]:gas(pos,mixed=mixed)
    command('fill 146 62 12 150 62 18 minecraft:gray_concrete replace minecraft:air')
    for pos,mixed in [((147,64,14),False),((148,64,14),False),((149,64,14),True)]:gas(pos,tier=1,mixed=mixed,fluid=True)
    for x,tier in ((151,2),(152,3),(153,4)):gas((x,64,14),tier=tier)
    time.sleep(2)
    base.call('input.key-press',{'key':'f1'})
    try:
        photo('pipeline-overview',(99.5,65,18.5),(96.5,64.0,14.5))
        photo('pipeline-underside',(96.5,61.8,17.3),(96.5,63.8,14.5))
        photo('gas-seat-close',(96.5,61.95,16.5),(96.5,63.95,14.5))
        photo('water-seat-close',(95.5,63.6,17),(95.5,64.5,14.5))
        photo('tank-gas-seat',(99.2,62.1,16.5),(97.0,63.5,14.5))
        photo('six-way',(139.1,65.3,18.3),(136.5,64.5,14.5))
        photo('mixed-adapter',(144.3,64.3,17.3),(144.9,64.6,14.5))
        photo('fluid-mixed-adapter',(148.3,64.3,17.3),(148.9,64.6,14.5))
        photo('tier-joins',(152.3,64.5,18),(152.5,64.5,14.5))
    finally:base.call('input.key-press',{'key':'f1'})
    command('tp @s 99.5 65 18.5');command('gamemode creative')
    base.call('look.at',{'x':96.5,'y':63.9,'z':14.5})
    print('Native captures saved; existing pipeline left available for inspection',flush=True)


if __name__=='__main__':main()

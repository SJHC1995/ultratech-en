"""Capture the real, one-machine GUI in the owned disposable client directory."""
import argparse
import importlib.util
import json
from pathlib import Path
import time

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('base', ROOT / 'scripts/capture-copper-client-study.py')
base = importlib.util.module_from_spec(spec)
spec.loader.exec_module(base)
OUT = ROOT / 'tmp/electrolyzer-gui-client'
M = (82,64,14)
SOURCE = (81,64,14)


def block(pos):
    return base.call('block.get', dict(zip(('x','y','z'), pos)))


def put(pos, value):
    base.command('setblock ' + ' '.join(map(str,pos)) + ' ' + value)
    time.sleep(.4)
    assert block(pos)['type'] == value.split('[')[0], (pos, block(pos))


def command(value):
    base.command(value)
    time.sleep(.4)


def merge(value):
    command('data merge block 82 64 14 ' + value)


def show(label):
    if base.call('status.all').get('screen',{}).get('open'):
        base.call('gui.close')
    base.call('block.interact', {'x':82,'y':64,'z':14})
    time.sleep(1)
    status = base.call('status.all')
    assert status['screen']['type'] == 'WaterElectrolyzerScreen', status
    assert status['screen']['size'] == 42, status
    base.call('input.mouse-move', {'x':5,'y':5})
    time.sleep(.25)
    path = OUT / (label+'.png')
    assert not path.exists(), 'Keep previous evidence'
    base.call('capture.screenshot', {'output':str(path),'gui':True})
    (OUT/(label+'-screen.json')).write_text(json.dumps(status,indent=2)+'\n',encoding='ascii')
    return status


def query():
    command('gamerule sendCommandFeedback true')
    command('data get block 82 64 14')
    replies = base.call('chat.history', {'last':4})
    command('gamerule sendCommandFeedback false')
    return replies


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('phase',choices=['setup','states'])
    p.add_argument('--disposable-world-confirmed',action='store_true',required=True)
    args=p.parse_args()
    status=base.call('status.all')
    assert status.get('inWorld'),status
    if status.get('screen',{}).get('open'):base.call('gui.close')
    if args.phase=='setup':
        for pos in (M,SOURCE):assert block(pos)['type']=='minecraft:air',pos
        command('fill 79 63 10 86 63 19 minecraft:gray_concrete replace minecraft:air')
        command('gamemode creative')
        command('time set noon')
        command('tp @s 84.5 64 17.2')
        base.call('look.at',{'x':82.5,'y':64.7,'z':14.5})
        put(M,'ultratech:water_electrolyzer[facing=south]')
        put(SOURCE,'ultratech:creative_energy_core')
        merge('{input_fluids:[{FluidName:"minecraft:water",Amount:3000},{},{}],output_fluids:[{},{},{}],energy:60000,progress:0}')
        # Container screens do not pause the integrated server: obtain actual
        # recipe outputs, rather than placing fabricated display numbers.
        show('running-start')
        time.sleep(11)
        show('running-produced')
        evidence=query()
        (OUT/'running-server-data.json').write_text(json.dumps(evidence,indent=2)+'\n',encoding='ascii')
        print('PASS: real WaterElectrolyzerScreen opened with 42 slots; running recipe screenshots captured')
    else:
        assert block(M)['type']=='ultratech:water_electrolyzer'
        merge('{input_fluids:[{},{},{}],progress:0}')
        show('awaiting-input')
        put(SOURCE,'minecraft:air')
        merge('{input_fluids:[{FluidName:"minecraft:water",Amount:3000},{},{}],energy:0,progress:0}')
        show('no-power')
        put(SOURCE,'ultratech:creative_energy_core')
        merge('{input_fluids:[{FluidName:"minecraft:water",Amount:3000},{},{}],output_fluids:[{FluidName:"ultratech:chlor_alkali_hydrogen",Amount:1320},{FluidName:"ultratech:electrochemical_oxygen",Amount:4000},{FluidName:"ultratech:electrochemical_oxygen",Amount:4000}],energy:60000,progress:0}')
        screen=show('output-blocked')
        x,y=screen['screen']['guiLeft'],screen['screen']['guiTop']
        base.call('input.mouse-move',{'x':x+219,'y':y+60})
        time.sleep(.4)
        base.call('capture.screenshot',{'output':str(OUT/'output-tanks-tooltip.png'),'gui':True})
        evidence=query()
        (OUT/'blocked-server-data.json').write_text(json.dumps(evidence,indent=2)+'\n',encoding='ascii')
        print('PASS: actual input-missing, power-missing and output-blocked snapshots captured')


if __name__=='__main__':main()

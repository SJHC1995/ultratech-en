"""Exercise the whole-machine art study in the owned disposable Minecraft save.

Captures are native framebuffer images, never retouched. This is visual smoke
testing, not recipe/progression or production acceptance.
"""
import argparse
import hashlib
import importlib.util
import json
from pathlib import Path
import time

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('base', ROOT / 'scripts/capture-copper-client-study.py')
base = importlib.util.module_from_spec(spec)
spec.loader.exec_module(base)
OUT = base.AUDIT / 'electrolyzer-whole-bb-r1/client'
M = (70, 64, 14)
TAG = '{conduit_tiers:[I;-1,-1,1,-1,-1,-1,-1,-1]}'
WIRES = [(70,64,13),(70,64,12),(71,64,12),
         (71,64,14),(72,64,14),(72,64,15),
         (70,64,15),(70,64,16),(69,64,16),
         (69,64,14),(68,64,14),(67,64,14)]
SOURCE = (66,64,14)
DIRECTIONS = [('down',(0,-1,0)),('up',(0,1,0)),('north',(0,0,-1)),
              ('south',(0,0,1)),('west',(-1,0,0)),('east',(1,0,0))]


def block(pos):
    return base.call('block.get', dict(zip(('x','y','z'), pos)))


def put(pos, value):
    base.command('setblock ' + ' '.join(map(str, pos)) + ' ' + value)


def capture(label, pos, target=(70.5,64.65,14.5)):
    base.command('tp @s ' + ' '.join(map(str, pos)))
    base.call('look.at', dict(zip(('x','y','z'), target)))
    base.call('chat.clear')
    time.sleep(2)
    path = OUT / (label + '.png')
    assert not path.exists(), 'Do not overwrite evidence: ' + str(path)
    base.call('capture.screenshot', {'output': str(path), 'gui': False})
    return {'image': path.name, 'player': base.call('position.get'), 'target': target,
            'machine': block(M), 'sha256': hashlib.sha256(path.read_bytes()).hexdigest()}


def energy():
    base.command('gamerule sendCommandFeedback true')
    base.command('data get block 70 64 14 energy')
    replies = base.call('chat.history', {'last': 5})
    base.command('gamerule sendCommandFeedback false')
    for entry in reversed(replies['messages']):
        raw = json.loads(entry.get('raw', '{}'))
        if raw.get('translate') == 'commands.data.block.query' and raw['with'][:3] == ['70','64','14']:
            return int(raw['with'][-1]['text'])
    raise AssertionError(replies)


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('phase', choices=['bare','connected','rotate','links','lighting'])
    p.add_argument('--disposable-world-confirmed', action='store_true', required=True)
    args = p.parse_args()
    status = base.call('status.all')
    assert status.get('inWorld') and not status.get('screen',{}).get('open'), status
    OUT.mkdir(parents=True, exist_ok=True)
    evidence = OUT / (args.phase + '-evidence.json')
    assert not evidence.exists(), 'Keep earlier results'
    result = {'phase':args.phase, 'machine':M, 'scope':'Disposable real-client visual smoke check'}
    base.command('gamemode spectator')
    base.command('gamerule doDaylightCycle false')
    base.command('gamerule doWeatherCycle false')
    base.command('gamerule doMobSpawning false')
    base.command('gamerule sendCommandFeedback false')
    base.command('time set noon')
    base.command('weather clear')
    if args.phase == 'bare':
        for pos in [M,SOURCE] + WIRES:
            assert block(pos)['type'] == 'minecraft:air', pos
        base.command('fill 62 63 7 78 63 21 minecraft:gray_concrete replace minecraft:air')
        put(M, 'ultratech:water_electrolyzer[facing=south]')
        assert block(M)['type'] == 'ultratech:water_electrolyzer'
        result['frames'] = [capture('bare-quarter',(73.2,64.2,18.2)),
                            capture('bare-front',(70.5,63.8,18.)),
                            capture('bare-rear',(68.,64.,11.)),
                            capture('bare-distance',(76.,65.,20.5))]
    else:
        assert block(M)['type'] == 'ultratech:water_electrolyzer'
    if args.phase == 'connected':
        result['energy_before'] = energy()
        for pos in WIRES:
            assert block(pos)['type'] == 'minecraft:air', pos
            put(pos, 'ultratech:conduit_bundle' + TAG)
        put(SOURCE, 'ultratech:creative_energy_core')
        time.sleep(5)
        result['energy_after'] = energy()
        assert result['energy_after'] > result['energy_before']
        result['source'] = block(SOURCE)
        result['wires'] = [{'position':pos,'block':block(pos)} for pos in WIRES]
        result['frames'] = [capture('connected-quarter',(73.2,64.2,18.2)),
                            capture('connected-rear',(67.7,64.2,10.8)),
                            capture('connected-seam',(71.8,63.4,16.6)),
                            capture('connected-distance',(76.,65.,20.5))]
    if args.phase == 'rotate':
        result['frames'] = []
        try:
            for face in ('north','east','south','west'):
                put(M, 'ultratech:water_electrolyzer[facing=' + face + ']')
                assert block(M)['properties']['facing'] == face
                result['frames'].append(capture('facing-' + face,(73.2,64.2,18.2)))
        finally:
            put(M, 'ultratech:water_electrolyzer[facing=south]')
    if args.phase == 'links':
        result['links'] = []
        for i,(name,axis) in enumerate(DIRECTIONS):
            pos = tuple(a+b for a,b in zip(M,axis))
            original = block(pos)
            temporary = name in ('up','down')
            if temporary:
                expected = 'minecraft:gray_concrete' if name == 'down' else 'minecraft:air'
                assert original['type'] == expected, original
            else:
                assert original['type'] == 'ultratech:conduit_bundle'
            try:
                if temporary:
                    put(pos, 'ultratech:conduit_bundle' + TAG)
                deadline = time.monotonic() + 6
                while time.monotonic() < deadline:
                    observed = block(pos)
                    if observed.get('properties',{}).get(DIRECTIONS[i^1][0]) == 'true':
                        break
                    time.sleep(.25)
                assert observed['properties'][DIRECTIONS[i^1][0]] == 'true', observed
                result['links'].append({'face':name,'position':pos,'observed':observed})
                if temporary:
                    result.setdefault('frames',[]).append(capture('vertical-' + name,(73.2,64.2,18.2)))
            finally:
                if temporary:
                    put(pos, expected)
    if args.phase == 'lighting':
        result['frames'] = []
        neighbor = (71,64,14)
        assert block(neighbor)['type'] == 'ultratech:conduit_bundle'
        try:
            put(neighbor, 'minecraft:light_gray_concrete')
            result['frames'].append(capture('opaque-side-neighbor',(73.2,64.2,18.2)))
        finally:
            put(neighbor, 'ultratech:conduit_bundle' + TAG)
        try:
            base.command('time set midnight')
            result['frames'].append(capture('night-unlit',(73.2,64.2,18.2)))
            for pos in ((67,63,17),(74,63,12)):
                assert block(pos)['type'] == 'minecraft:gray_concrete'
                put(pos, 'minecraft:sea_lantern')
            result['frames'].append(capture('night-worklights',(73.2,64.2,18.2)))
        finally:
            base.command('time set noon')
            for pos in ((67,63,17),(74,63,12)):
                if block(pos)['type'] == 'minecraft:sea_lantern':
                    put(pos, 'minecraft:gray_concrete')
    evidence.write_text(json.dumps(result,indent=2) + '\n', encoding='ascii')
    print(json.dumps({k:v for k,v in result.items() if k in ('phase','energy_before','energy_after')},indent=2))
    print('PASS: evidence saved to ' + str(evidence))


if __name__ == '__main__':
    main()

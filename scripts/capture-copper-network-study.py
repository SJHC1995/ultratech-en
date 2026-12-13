"""Operate the live copper network preview in the owned disposable study world.

The blocks here are real UltraTech conduits, not vanilla static carriers.
The preview wrapper changes only their visible mesh. Transport and hit boxes
retain the existing implementation, and the wrapper is not a release feature.
"""
from __future__ import annotations

import argparse
import importlib.util
import json
from pathlib import Path
import time


ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('copper_capture_base', ROOT / 'scripts/capture-copper-client-study.py')
base = importlib.util.module_from_spec(spec)
spec.loader.exec_module(base)
AUDIT = base.AUDIT
NODES = ([(x, 64, 12) for x in range(7)]
         + [(0, 64, z) for z in (13, 14)]
         + [(3, 64, z) for z in (13, 14, 15)]
         + [(6, 64, z) for z in (11, 10)]
         + [(6, y, 10) for y in (65, 66)]
         + [(x, 66, 10) for x in (7, 8)])
CAMERAS = {
    'overview': (9.8, 66.6, 18.2, 3.8, 65.0, 12.1),
    'tee': (4.7, 63.7, 14.2, 3.5, 64.5, 12.5),
    'elbow': (-1.0, 64.0, 15.2, .5, 64.5, 12.9),
    'vertical': (8.7, 65.0, 8.0, 6.5, 65.5, 10.5),
}
TAG = '{conduit_tiers:[I;-1,-1,1,-1,-1,-1,-1,-1]}'


def put(x, y, z):
    base.command(f'setblock {x} {y} {z} ultratech:conduit_bundle' + TAG)


def inspect_tee(label):
    result = base.call('block.get', {'x': 3, 'y': 64, 'z': 12})
    if result.get('type') != 'ultratech:conduit_bundle':
        raise RuntimeError('The target is not a real UltraTech conduit: ' + str(result))
    (AUDIT / ('network-state-' + label + '.json')).write_text(json.dumps(result, indent=2) + '\n', encoding='ascii')
    return result


def capture(camera, label):
    x, y, z, tx, ty, tz = CAMERAS[camera]
    base.command(f'tp @s {x} {y} {z}')
    base.call('look.at', {'x': tx, 'y': ty, 'z': tz})
    time.sleep(1.2)
    path = AUDIT / ('network-' + label + '.png')
    base.call('capture.screenshot', {'output': str(path), 'gui': False})
    if not path.is_file():
        raise RuntimeError('Missing native capture')
    print(path)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('mode', choices=['setup', 'disconnect', 'restore', *CAMERAS])
    parser.add_argument('--disposable-world-confirmed', action='store_true')
    parser.add_argument('--label')
    args = parser.parse_args()
    status = base.call('status.all')
    if not status.get('inWorld') or status.get('screen', {}).get('open'):
        raise RuntimeError('Enter the owned isolated test world and close its GUI first')
    if args.mode in ('setup', 'disconnect', 'restore') and not args.disposable_world_confirmed:
        parser.error('Verify the disposable game directory and world before changing its test scene')
    if args.mode == 'setup':
        base.command('gamemode spectator')
        base.command('time set noon')
        base.command('gamerule sendCommandFeedback false')
        base.command('tp @s 4 67 12')
        base.command('fill -1 64 8 10 68 17 minecraft:air')
        base.command('fill -5 63 7 13 63 20 minecraft:smooth_quartz')
        for pos in NODES:
            put(*pos)
        time.sleep(1)
        result = inspect_tee('connected')
        props = result.get('properties', {})
        assert all(props.get(name) == 'true' for name in ('east', 'west', 'south')), result
        print('Verified live T junction: east/west/south connected; nodes=' + str(len(NODES)))
    elif args.mode == 'disconnect':
        base.command('fill 3 64 13 3 64 15 minecraft:air')
        time.sleep(1)
        result = inspect_tee('disconnected')
        props = result.get('properties', {})
        assert props.get('south') == 'false' and all(props.get(name) == 'true' for name in ('east', 'west')), result
        print('Verified same block changed from T to east/west straight after branch removal')
        capture('tee', args.label or 'straight-after-branch-removal')
    elif args.mode == 'restore':
        for z in (13, 14, 15):
            put(3, 64, z)
        time.sleep(1)
        inspect_tee('restored')
        capture('tee', args.label or 'tee-after-branch-restore')
    else:
        capture(args.mode, args.label or args.mode)


if __name__ == '__main__':
    main()

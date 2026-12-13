"""Build/capture the isolated copper rendering scene through the MC Pilot bridge.

Only use with the disposable game directory from prepare-copper-client-study.py.
Screenshots are native framebuffer captures, never retouched or composited.
"""
from __future__ import annotations

import argparse
import json
import os
from pathlib import Path
import subprocess
import time


ROOT = Path(__file__).resolve().parents[1]
AUDIT = ROOT / 'tmp/conduit-client-audit'
CAMERAS = {
    'elbow': (1.10, 63.20, -0.55, 0.45, 64.17, 0.30),
    'terminal': (4.00, 62.98, -0.70, 3.66, 64.15, 0.20),
    'section': (5.45, 62.98, 0.25, 6.10, 64.15, 0.62),
    'current-conduit': (15.80, 64.50, 0.00, 12.60, 64.50, 2.50),
    'overview': (13.0, 66.3, -10.0, 6.0, 64.2, 0.8),
}


def call(action, params=None):
    file = AUDIT / 'rpc-parameters.json'
    file.write_text(json.dumps(params or {}), encoding='ascii')
    env = dict(os.environ)
    env.setdefault('MCT_CLIENT_WS_PORT', '25564')
    result = subprocess.run(['node', str(ROOT / 'scripts/mc-pilot-call.mjs'), action, '@' + str(file)],
                            cwd=ROOT, env=env, capture_output=True, text=True, encoding='utf-8', timeout=75)
    with (AUDIT / 'scene-protocol.jsonl').open('a', encoding='ascii') as log:
        log.write(json.dumps({'action': action, 'params': params or {},
                             'stdout': result.stdout, 'stderr': result.stderr,
                             'exit_code': result.returncode}) + '\n')
    if result.returncode:
        raise RuntimeError(action + ': ' + result.stderr + result.stdout)
    response = json.loads(result.stdout)
    if not response.get('success'):
        raise RuntimeError(str(response))
    return response['data']


def command(value):
    call('chat.command', {'command': value})
    # A sent command is not server-side proof. Verify key blocks after setup.
    time.sleep(0.25)


def setup():
    commands = ['gamerule doDaylightCycle false', 'gamerule doWeatherCycle false',
                'gamerule doMobSpawning false', 'time set noon', 'weather clear',
                'gamemode spectator', 'tp @s 1 65 0',
                'fill -8 63 -8 22 63 12 minecraft:smooth_quartz',
                'setblock 0 64 0 minecraft:glass',
                'setblock 3 64 0 minecraft:white_stained_glass',
                'setblock 6 64 0 minecraft:gray_stained_glass']
    nbt = '{conduit_tiers:[I;-1,-1,1,-1,-1,-1,-1,-1]}'
    for x, z in [(12, 0), (12, 1), (12, 2), (12, 3), (13, 3), (14, 3)]:
        commands.append(f'setblock {x} 64 {z} ultratech:conduit_bundle' + nbt)
    for value in commands:
        command(value)
    time.sleep(1.0)
    evidence = []
    for x, z, expected in [(0, 0, 'minecraft:glass'), (3, 0, 'minecraft:white_stained_glass'),
                           (6, 0, 'minecraft:gray_stained_glass'), (12, 3, 'ultratech:conduit_bundle')]:
        actual = call('block.get', {'x': x, 'y': 64, 'z': z})
        if actual.get('type') != expected:
            raise RuntimeError(f'Scene block mismatch at {x},64,{z}: {actual}')
        evidence.append({'position': [x, 64, z], 'expected': expected, 'client_observed': actual})
    (AUDIT / 'scene-block-verification.json').write_text(json.dumps(evidence, indent=2) + '\n', encoding='ascii')
    print('Scene block IDs verified through the running client. Static study is not a functional conduit.')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('mode', choices=['setup', *CAMERAS])
    parser.add_argument('--disposable-world-confirmed', action='store_true',
                        help='Required for setup; confirms the bridge points at the isolated study world.')
    args = parser.parse_args()
    AUDIT.mkdir(parents=True, exist_ok=True)
    status = call('status.all')
    if not status.get('inWorld'):
        raise RuntimeError('The isolated client has not entered a world.')
    if status.get('screen', {}).get('open'):
        raise RuntimeError('Close the current game screen before building or capturing the scene.')
    if args.mode == 'setup':
        if not args.disposable_world_confirmed:
            parser.error('Do not modify an unverified world. Confirm the isolated run and disposable world first.')
        setup()
        return
    x, y, z, tx, ty, tz = CAMERAS[args.mode]
    command(f'tp @s {x} {y} {z}')
    # Vanilla /tp facing defaults to a feet-based anchor. Use the inspected
    # bridge method, which explicitly computes the aim from player.getEyePos().
    call('look.at', {'x': tx, 'y': ty, 'z': tz})
    time.sleep(1.5)
    output = AUDIT / ('native-' + args.mode + '.png')
    reply = call('capture.screenshot', {'output': str(output), 'gui': False})
    if not output.is_file():
        raise RuntimeError('Capture reported success without creating the requested PNG: ' + str(reply))
    print(output)


if __name__ == '__main__':
    main()

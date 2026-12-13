"""Targeted TOP checks in the owned disposable save; fixtures were staged before the fix."""
import argparse
import importlib.util
import json
from pathlib import Path
import time

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'tmp/conduit-top-r1/verified'
GAME = ROOT / 'tmp/conduit-client-audit/game'
spec = importlib.util.spec_from_file_location('base', ROOT / 'scripts/capture-copper-client-study.py')
base = importlib.util.module_from_spec(spec)
spec.loader.exec_module(base)


def save(name, value):
    path = OUT / (name + '.json')
    assert not path.exists(), path
    path.write_text(json.dumps(value, indent=2) + '\n', encoding='ascii')


def capture(name):
    path = OUT / (name + '.png')
    assert not path.exists(), path
    base.call('capture.screenshot', {'output': str(path), 'gui': True})


def face(label):
    x, y = {'empty': (120.34375, 64.5), 'single': (122.5, 64.6875), 'mixed': (124.5, 64.5)}[label]
    base.command(f'tp @s {x} 64 18.5')
    base.call('look.at', {'x': x, 'y': y, 'z': 14.5})
    time.sleep(1.2)


def client_command(command):
    base.call('input.key-press', {'key': 't'})
    base.call('input.type', {'text': '/' + command})
    base.call('input.key-press', {'key': 'enter'})


def extended_view():
    def probe_slots():
        return [slot['index'] for slot in base.call('inventory.get')['slots']
                if slot.get('hasStack') and slot.get('item', {}).get('type') == 'theoneprobe:probe'
                and 0 <= slot.get('index', -1) < 9]
    slots = probe_slots()
    if not slots:
        base.command('give @s theoneprobe:probe 1')
        slots = probe_slots()
    assert slots, 'Keep a free hotbar slot for the owned test probe; do not overwrite player items'
    base.call('inventory.hotbar', {'slot': slots[0]})
    save('extended-probe-held', base.call('inventory.held'))
    face('mixed')
    base.call('input.key-down', {'key': 'shift'})
    try:
        time.sleep(.7)
        base.call('look.at', {'x':124.5,'y':64.5,'z':14.5})
        time.sleep(1.2)
        capture('mixed-extended')
    finally:
        base.call('input.key-up', {'key': 'shift'})
        base.call('inventory.hotbar', {'slot': 1})
    face('single')
    capture('final-single-normal')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--disposable-world-confirmed', action='store_true', required=True)
    args = parser.parse_args()
    OUT.mkdir(parents=True, exist_ok=True)
    assert base.call('status.all').get('inWorld')
    if base.call('gui.info').get('open'): base.call('gui.close')
    for x in (120,122,124):
        assert base.call('block.get', {'x':x,'y':64,'z':14})['type']=='ultratech:conduit_bundle'
    base.command('gamemode spectator')
    base.command('tp @s 122.5 64 18.5')
    base.command('gamemode creative')
    base.call('inventory.hotbar', {'slot': 1})
    held = base.call('inventory.held')
    assert 'ultratech:conduit_bundle' in json.dumps(held), held
    save('selected-item', held)
    for label in ('empty', 'single', 'mixed'):
        face(label)
        capture(label + '-normal')
    fixture = ROOT / 'src/gametest/resources/gameteststructures/inventory_safety.snbt'
    assert fixture.read_bytes() == (GAME/'gameteststructures/inventory_safety.snbt').read_bytes()
    base.command('tp @s 160 65 40')
    base.command('gamerule sendCommandFeedback true')
    results = []
    for name in ('conduitprobeemptyandsingle', 'conduitprobemixedmodesremainbounded',
                 'kindmismatchdoesnotjoinitemandelectriccomponents',
                 'savedfacemodesretaintheexistingschemaandlegacylinks'):
        base.call('chat.clear')
        base.command('test run ' + name)
        time.sleep(3)
        data = base.call('chat.history', {'last':10})
        save('test-' + name, data)
        assert any(name+' passed!' in m.get('plain','') for m in data.get('messages', [])), data
        results.append({'test': name, 'messages': data})
        print('PASS',name,flush=True)
    save('test-results', results)
    base.command('gamerule sendCommandFeedback false')
    # Existing opt-in development command uses the actual client resource reload.
    for n in (1, 2):
        status_file = GAME / 'copper-e2-status.json'
        previous = status_file.stat().st_mtime_ns if status_file.exists() else 0
        client_command('copper_e2_reload')
        deadline = time.monotonic() + 180
        while time.monotonic() < deadline:
            if status_file.exists() and status_file.stat().st_mtime_ns > previous:
                data = json.loads(status_file.read_text())
                if data.get('reload_complete'):
                    assert not data.get('failure'), data
                    save(f'reload-{n}', data)
                    break
            time.sleep(.5)
        else: raise TimeoutError('Actual resource reload did not finish')
        face('single')
        capture(f'single-after-reload-{n}')
        print('PASS resource reload',n,flush=True)
    face('mixed')
    capture('mixed-after-reloads')
    extended_view()
    print('Left client facing the single installed gas conduit',flush=True)


if __name__ == '__main__': main()

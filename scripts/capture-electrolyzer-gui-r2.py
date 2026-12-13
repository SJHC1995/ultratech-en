"""Capture R2 at scales 2/3/4 in the owned disposable world, never normal saves."""
import argparse
import importlib.util
import json
from pathlib import Path
import time

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('pilot', ROOT / 'scripts/capture-electrolyzer-gui-client.py')
pilot = importlib.util.module_from_spec(spec)
spec.loader.exec_module(pilot)
base = pilot.base
OUT = ROOT / 'tmp/electrolyzer-gui-r2/captures'
METRICS = ROOT / 'tmp/conduit-client-audit/game/electrolyzer-gui-metrics.json'


def save(name, data):
    path = OUT / (name + '.json')
    assert not path.exists(), 'Keep previous evidence: ' + str(path)
    path.write_text(json.dumps(data, indent=2) + '\n', encoding='ascii')


def close():
    if base.call('status.all').get('screen', {}).get('open'):
        base.call('gui.close')


def scale(value):
    close()
    base.call('input.key-press', {'key': 't'})
    base.call('input.type', {'text': '/electrolyzer_gui_scale ' + str(value)})
    base.call('input.key-press', {'key': 'enter'})
    time.sleep(1)
    metrics = json.loads(METRICS.read_text())
    assert metrics['scale'] == value, metrics
    assert metrics['gui_height'] >= 222, metrics
    assert max(metrics[k] for k in ('H2O', 'H2', 'O2', '330', '165', '8k', '60k')) <= 22, metrics
    assert metrics['150 FE/t'] <= 60, metrics
    return metrics


def hover(screen, x, y, name):
    base.call('input.mouse-move', {'x': screen['screen']['guiLeft'] + x,
                                 'y': screen['screen']['guiTop'] + y})
    time.sleep(.4)
    path = OUT / (name + '.png')
    assert not path.exists(), path
    base.call('capture.screenshot', {'output': str(path), 'gui': True})


def running(name):
    close()
    if pilot.block(pilot.SOURCE)['type'] != 'ultratech:creative_energy_core':
        pilot.put(pilot.SOURCE, 'ultratech:creative_energy_core')
    pilot.merge('{input_fluids:[{FluidName:"minecraft:water",Amount:3000},{},{}],output_fluids:[{},{},{}],energy:60000,progress:0}')
    pilot.show(name + '-start')
    time.sleep(10.4)
    screen = pilot.show(name)
    save(name + '-server-data', pilot.query())
    return screen


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--disposable-world-confirmed', action='store_true', required=True)
    args = parser.parse_args()
    OUT.mkdir(parents=True, exist_ok=True)
    pilot.OUT = OUT
    status = base.call('status.all')
    assert status.get('inWorld'), status
    assert pilot.block(pilot.M)['type'] == 'ultratech:water_electrolyzer'
    pilot.command('gamemode creative')
    pilot.command('tp @s 84.5 64 17.2')
    for value in (2, 3, 4):
        save(f'scale-{value}-metrics', scale(value))
        prefix = f'scale-{value}'
        screen = running(prefix + '-running')
        hover(screen, 127, 50, prefix + '-hydrogen-tooltip')
        hover(screen, 86, 50, prefix + '-cell-tooltip')
        close()
        pilot.merge('{input_fluids:[{},{},{}],progress:0}')
        pilot.show(prefix + '-no-input')
        close()
        pilot.put(pilot.SOURCE, 'minecraft:air')
        pilot.merge('{input_fluids:[{FluidName:"minecraft:water",Amount:3000},{},{}],energy:0,progress:0}')
        pilot.show(prefix + '-no-power')
        close()
        pilot.put(pilot.SOURCE, 'ultratech:creative_energy_core')
        pilot.merge('{input_fluids:[{FluidName:"minecraft:water",Amount:3000},{},{}],output_fluids:[{FluidName:"ultratech:chlor_alkali_hydrogen",Amount:1320},{FluidName:"ultratech:electrochemical_oxygen",Amount:4000},{FluidName:"ultratech:electrochemical_oxygen",Amount:4000}],energy:60000,progress:0}')
        screen = pilot.show(prefix + '-blocked')
        hover(screen, 153, 50, prefix + '-blocked-tanks-tooltip')
        hover(screen, 156, 8, prefix + '-status-tooltip')
        save(prefix + '-blocked-server-data', pilot.query())
        print('Captured four real states at GUI scale', value, flush=True)
    # Replay existing in-world contract tests only after checking the exact fixture.
    fixture = ROOT / 'src/gametest/resources/gameteststructures/inventory_safety.snbt'
    staged = ROOT / 'tmp/conduit-client-audit/game/gameteststructures/inventory_safety.snbt'
    assert fixture.read_bytes() == staged.read_bytes()
    close()
    pilot.command('tp @s 112 65 40')
    pilot.command('gamerule sendCommandFeedback true')
    for name in ('signedwirewordsandslots', 'otherprocessmenukeepscontract'):
        base.call('chat.clear')
        pilot.command('test run ' + name)
        time.sleep(3)
        data = base.call('chat.history', {'last': 12})
        save('test-' + name, data)
        assert any(name + ' passed!' in message.get('plain', '')
                   for message in data.get('messages', [])), data
        print(name, json.dumps(data), flush=True)
    pilot.command('gamerule sendCommandFeedback false')
    pilot.command('tp @s 84.5 64 17.2')
    base.call('look.at', {'x': 82.5, 'y': 64.7, 'z': 14.5})
    scale(3)
    running('final-running')
    print('Left the actual R2 screen open at GUI scale 3', flush=True)


if __name__ == '__main__':
    main()

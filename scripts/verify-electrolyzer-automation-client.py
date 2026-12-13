"""Run bounded real-server regressions and a finite-feed pipeline in the owned audit save."""
import argparse
import importlib.util
import json
from pathlib import Path
import re
import time

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'tmp/electrolyzer-automation/client-evidence'
spec = importlib.util.spec_from_file_location('base', ROOT / 'scripts/capture-copper-client-study.py')
base = importlib.util.module_from_spec(spec)
spec.loader.exec_module(base)
TESTS = [
    'electrolyzerdirectionalports', 'electrolyzerconduitonebatchledger',
    'electrolyzerindependentgasbackpressure', 'electrolyzerblockedbatchisatomic',
    'electrolyzerpowercutandrestart', 'electrolyzerpartialfeedrecovers',
    'electrolyzerreloadandtypeddrain', 'electrolyzertaggedroutingisolation',
    'electrolyzersharedgasratebudget', 'electrolyzercapsandothermachines',
    'signedwirewordsandslots', 'otherprocessmenukeepscontract',
    'incompatiblewatertagsblockwithoutconsuminginputs', 'typeddrainpreservestagsandsimulation',
]


def save(name, value):
    path = OUT / (name + '.json')
    assert not path.exists(), 'Keep previous evidence: ' + str(path)
    path.write_text(json.dumps(value, indent=2) + '\n', encoding='ascii')


def command(value):
    base.command(value)
    time.sleep(.2)


def close():
    if base.call('status.all').get('screen', {}).get('open'):
        base.call('gui.close')


def query(pos, path):
    base.call('chat.clear')
    command('data get block ' + ' '.join(map(str, pos)) + ' ' + path)
    data = base.call('chat.history', {'last': 3})
    lines = [m.get('plain', '') for m in data.get('messages', [])]
    for line in reversed(lines):
        match = re.search(r'following block data: (\d+)', line)
        if match:
            return {'amount': int(match[1]), 'path': path, 'position': pos, 'messages': data}
    raise AssertionError(data)


def setblock(pos, value):
    command('setblock ' + ' '.join(map(str, pos)) + ' ' + value)
    actual = base.call('block.get', dict(zip(('x', 'y', 'z'), pos)))
    assert actual['type'] == value.split('{')[0].split('[')[0], actual


def tests():
    fixture = ROOT / 'src/gametest/resources/gameteststructures/inventory_safety.snbt'
    staged = ROOT / 'tmp/conduit-client-audit/game/gameteststructures/inventory_safety.snbt'
    assert fixture.read_bytes() == staged.read_bytes()
    command('tp @s 160 65 40')
    command('gamerule sendCommandFeedback true')
    results = []
    for name in TESTS:
        base.call('chat.clear')
        command('test run ' + name)
        time.sleep(3)
        data = base.call('chat.history', {'last': 10})
        save('test-' + name, data)
        passed = any(name + ' passed!' in m.get('plain', '') for m in data.get('messages', []))
        results.append({'test': name, 'passed': passed, 'messages': data})
        save('progress-' + str(len(results)), results)
        print(('PASS ' if passed else 'FAIL ') + name, flush=True)
        assert passed, data
    save('test-results', results)


def native_pipeline():
    command('tp @s 99.5 65 18.5')
    time.sleep(3)
    nodes = {'feed': (94,64,14), 'water_pipe': (95,64,14), 'machine': (96,64,14),
             'power_pipe': (97,64,14), 'core': (98,64,14), 'gas_pipe': (96,63,14),
             'hydrogen': (95,63,14), 'oxygen': (97,63,14)}
    for name, pos in nodes.items():
        actual = base.call('block.get', dict(zip(('x','y','z'),pos)))
        assert actual['type'] == 'minecraft:air', (name, actual)
    command('fill 93 62 12 99 62 16 minecraft:gray_concrete replace minecraft:air')
    setblock(nodes['machine'], 'ultratech:water_electrolyzer[facing=south]')
    setblock(nodes['feed'], 'ultratech:basic_fluid_tank{tank:{FluidName:"minecraft:water",Amount:500},side_modes:[I;0,0,0,0,0,0]}')
    setblock(nodes['hydrogen'], 'ultratech:basic_fluid_tank{tank:{FluidName:"ultratech:chlor_alkali_hydrogen",Amount:1},side_modes:[I;0,0,0,0,0,1]}')
    setblock(nodes['oxygen'], 'ultratech:basic_fluid_tank{tank:{FluidName:"ultratech:electrochemical_oxygen",Amount:1},side_modes:[I;0,0,0,0,1,0]}')
    setblock(nodes['water_pipe'], 'ultratech:conduit_bundle{conduit_tiers:[I;-1,-1,-1,-1,-1,1,-1,-1],side_modes:[I;0,0,0,0,1,2]}')
    setblock(nodes['gas_pipe'], 'ultratech:conduit_bundle{conduit_tiers:[I;-1,-1,-1,-1,-1,-1,2,-1],side_modes:[I;0,1,0,0,2,2]}')
    setblock(nodes['power_pipe'], 'ultratech:conduit_bundle{conduit_tiers:[I;-1,-1,1,-1,-1,-1,-1,-1],side_modes:[I;0,0,0,0,2,1]}')
    setblock(nodes['core'], 'ultratech:creative_energy_core')
    command('data merge block 94 64 14 {side_modes:[I;0,0,0,0,0,2]}')
    # No manual machine ticking or direct output injection in this phase.
    time.sleep(12)
    ledger = {name: query(nodes[name], 'tank.Amount') for name in ('feed', 'hydrogen', 'oxygen')}
    ledger['input_tanks'] = [query(nodes['machine'], f'input_fluids[{i}].Amount') for i in range(3)]
    ledger['output_tanks'] = [query(nodes['machine'], f'output_fluids[{i}].Amount') for i in range(3)]
    save('native-one-batch-ledger', ledger)
    assert ledger['feed']['amount'] == 0, ledger
    assert ledger['hydrogen']['amount'] == 331 and ledger['oxygen']['amount'] == 166, ledger
    assert all(row['amount'] == 0 for row in ledger['input_tanks'] + ledger['output_tanks']), ledger
    base.call('chat.clear')
    base.call('look.at', {'x':96.5,'y':64.4,'z':14.5})
    base.call('capture.screenshot', {'output':str(OUT/'native-pipeline.png'), 'gui':False})
    save('native-nodes', nodes)
    command('gamerule sendCommandFeedback false')
    base.call('chat.clear')
    print('PASS finite 500 mB external feed -> 330 H2 + 165 O2, excluding identity seeds', flush=True)


def native_backpressure():
    # Reset only the separately owned scene for a second, independent ledger.
    nodes = json.loads((OUT/'native-nodes.json').read_text())
    for name in ('machine', 'water_pipe', 'gas_pipe', 'power_pipe', 'hydrogen', 'oxygen', 'feed'):
        actual = base.call('block.get', dict(zip(('x','y','z'),nodes[name])))
        expected = 'ultratech:water_electrolyzer' if name == 'machine' else (
            'ultratech:conduit_bundle' if name.endswith('_pipe') else 'ultratech:basic_fluid_tank')
        assert actual['type'] == expected, (name, actual)
    close()
    command('gamerule sendCommandFeedback true')
    command('data merge block 94 64 14 {side_modes:[I;0,0,0,0,0,0]}')
    command('data merge block 97 64 14 {side_modes:[I;0,0,0,0,0,0]}')
    command('data merge block 96 63 14 {side_modes:[I;0,0,0,0,0,0]}')
    command('data merge block 96 64 14 {input_fluids:[{},{},{}],output_fluids:[{},{},{}],energy:0,progress:0}')
    command('data merge block 95 63 14 {tank:{FluidName:"ultratech:chlor_alkali_hydrogen",Amount:16000}}')
    command('data merge block 97 63 14 {tank:{FluidName:"ultratech:electrochemical_oxygen",Amount:1}}')
    command('data merge block 94 64 14 {tank:{FluidName:"minecraft:water",Amount:500}}')
    command('data merge block 96 63 14 {side_modes:[I;0,1,0,0,2,2]}')
    command('data merge block 97 64 14 {side_modes:[I;0,0,0,0,2,1]}')
    command('data merge block 94 64 14 {side_modes:[I;0,0,0,0,0,2]}')
    time.sleep(12)
    ledger = {name: query(nodes[name], 'tank.Amount') for name in ('feed', 'hydrogen', 'oxygen')}
    ledger['outputs'] = [query(nodes['machine'], f'output_fluids[{i}].Amount') for i in range(3)]
    save('native-blocked-hydrogen-ledger', ledger)
    assert ledger['feed']['amount'] == 0 and ledger['hydrogen']['amount'] == 16000, ledger
    assert ledger['oxygen']['amount'] == 166, ledger
    assert [r['amount'] for r in ledger['outputs']] == [330,0,0], ledger
    # Controlled fixture withdrawal: free exactly 330 mB, then let normal ticks route it.
    command('data merge block 95 63 14 {tank:{FluidName:"ultratech:chlor_alkali_hydrogen",Amount:15670}}')
    time.sleep(2)
    restored = {'hydrogen': query(nodes['hydrogen'], 'tank.Amount'),
                'outputs': [query(nodes['machine'], f'output_fluids[{i}].Amount') for i in range(3)]}
    save('native-backpressure-recovery', restored)
    assert restored['hydrogen']['amount'] == 16000 and all(r['amount'] == 0 for r in restored['outputs']), restored
    command('gamerule sendCommandFeedback false')
    base.call('chat.clear')
    print('PASS native full H2 destination does not starve O2; H2 recovers after capacity is freed', flush=True)
    # Restore useful capacity and a finite water supply for user inspection only.
    command('data merge block 95 63 14 {tank:{FluidName:"ultratech:chlor_alkali_hydrogen",Amount:1}}')
    command('data merge block 94 64 14 {tank:{FluidName:"minecraft:water",Amount:16000}}')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--disposable-world-confirmed', action='store_true', required=True)
    args = parser.parse_args()
    OUT.mkdir(parents=True, exist_ok=True)
    assert base.call('status.all').get('inWorld')
    close()
    command('gamemode creative')
    tests()
    native_pipeline()
    native_backpressure()


if __name__ == '__main__':
    main()

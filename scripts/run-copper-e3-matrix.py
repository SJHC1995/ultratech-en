"""E3 native/continuous diffuse controls in the existing disposable copper scene."""
from pathlib import Path
import argparse
import importlib.util
import json
import time

ROOT = Path(__file__).resolve().parents[1]
s = importlib.util.spec_from_file_location('e2', ROOT/'scripts/run-copper-e2-matrix.py')
e2 = importlib.util.module_from_spec(s); s.loader.exec_module(e2)
e2.OUT = e2.base.AUDIT/'e3'; e2.OUT.mkdir(parents=True, exist_ok=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--disposable-world-confirmed', action='store_true', required=True)
    parser.parse_args()
    status = e2.base.call('status.all')
    assert status.get('inWorld') and not status.get('screen', {}).get('open'), status
    # Verify the existing E2 targets before issuing commands. Do not construct a
    # different player's world or clear any terrain in this follow-up experiment.
    for lift in (0, 4):
        block = e2.base.call('block.get', {'x':18, 'y':64+lift, 'z':12})
        assert block['type'] == 'ultratech:conduit_bundle', block
        assert block['properties']['up'] == 'true' and block['properties']['north'] == 'true'
    original = e2.base.call('block.get', {'x':17, 'y':64, 'z':12})
    assert original['type'] == 'minecraft:air', original
    cases = [('day_native', False, False, 'day'),
             ('day_normal', True, False, 'day'),
             ('day_flat', False, True, 'day'),
             ('night_native', False, False, 'night'),
             ('night_normal', True, False, 'night'),
             ('torch_native', False, False, 'torch'),
             ('torch_normal', True, False, 'torch'),
             ('repeat_day_native', False, False, 'day')]
    results = []
    try:
        for label, normal, flat, phase in cases:
            print('Reloading', label, flush=True)
            e2.base.command('time set ' + ('noon' if phase == 'day' else 'midnight'))
            e2.base.command('setblock 17 64 12 ' + ('minecraft:torch' if phase == 'torch' else 'minecraft:air'))
            e2.settings(label, shade=flat, normal=normal)
            frames = [e2.capture(label, lift) for lift in ((0, 4) if phase == 'day' else (0,))]
            e2.client_command('copper_e2_status')
            time.sleep(.3)
            mode = json.loads((e2.GAME/'copper-e2-status.json').read_text())
            assert mode['case'] == label and mode['reload_complete'] and not mode['failure']
            assert mode['cache_lists'] == 64 and mode['quads'] == 4574
            assert mode['normal_diffuse'] == normal and mode['outer_ao_true_calls'] > 0
            assert mode['smooth_lighting'] and not mode['forge_pipeline']
            if normal:
                assert mode['normal_selections'] > 0 and mode['normal_palette_bits'] == 1
                assert mode['normal_fallbacks'] == 0 and mode['normal_cache_lists'] == 128
            torch = e2.base.call('block.get', {'x':17, 'y':64, 'z':12})
            assert torch['type'] == ('minecraft:torch' if phase == 'torch' else 'minecraft:air')
            results.append({'label':label, 'phase':phase, 'mode':mode, 'frames':frames, 'torch':torch})
            (e2.OUT/'matrix.json').write_text(json.dumps(results, indent=2)+'\n', encoding='ascii')
            print('Captured', label, 'normal selections', mode['normal_selections'], flush=True)
    finally:
        (e2.GAME/'copper-e2.properties').write_text('case=baseline\nao_off=false\nshade_off=false\nquad_ao=keep\nnormal_diffuse=false\n', encoding='ascii')
        e2.base.command('setblock 17 64 12 minecraft:air')
        e2.base.command('time set noon')
    print('PASS: eight E3 cases, twelve native screenshots', flush=True)


if __name__ == '__main__':
    main()

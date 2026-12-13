"""Read-only checks of E3 raw screenshots, settings and world-light response."""
from pathlib import Path
import hashlib
import importlib.util
import json

import numpy as np

ROOT = Path(__file__).resolve().parents[1]
s = importlib.util.spec_from_file_location('analysis', ROOT/'scripts/analyze-copper-e2-matrix.py')
a = importlib.util.module_from_spec(s); s.loader.exec_module(a)
a.OUT = ROOT/'tmp/conduit-client-audit/e3'
CASES = ['day_native', 'day_normal', 'day_flat', 'night_native', 'night_normal',
         'torch_native', 'torch_normal', 'repeat_day_native']


def main():
    matrix = json.loads((a.OUT/'matrix.json').read_text())
    assert [row['label'] for row in matrix] == CASES
    frames = {}
    positions = {}
    for row in matrix:
        mode = row['mode']
        assert mode['case'] == row['label'] and mode['reload_complete'] and not mode['failure']
        assert mode['cache_lists'] == 64 and mode['quads'] == 4574
        assert mode['outer_ao_true_calls'] > 0 and mode['outer_ao_false_calls'] == 0
        assert mode['smooth_lighting'] and not mode['forge_pipeline']
        if row['label'].endswith('_normal'):
            assert mode['normal_diffuse'] and mode['normal_selections'] > 0
            assert mode['normal_fallbacks'] == 0 and mode['normal_palette_bits'] == 1
            assert mode['normal_cache_lists'] == 128
        else:
            assert not mode['normal_diffuse'] and mode['normal_selections'] == 0
        for frame in row['frames']:
            elevation = 'air' if frame['image'].endswith('-air.png') else 'ground'
            assert frame['position'] == positions.setdefault(elevation, frame['position'])
            assert frame['block']['type'] == 'ultratech:conduit_bundle'
            assert frame['block']['properties']['up'] == 'true'
            assert frame['block']['properties']['north'] == 'true'
            frames[(row['label'], elevation)] = a.image(row['label'], elevation)
    assert len(frames) == 12
    # Reuse the exact fixed mask from the completed E2 numeric comparison.
    dark = frames[('day_native', 'ground')].max(axis=2) < 90
    mask = np.zeros(dark.shape, dtype=bool)
    todo = [(60, 100)]
    while todo:
        x, y = todo.pop()
        if x < 0 or y < 0 or y >= dark.shape[0] or x >= dark.shape[1]:
            continue
        if mask[y, x] or not dark[y, x]:
            continue
        mask[y, x] = True
        todo.extend(((x-1, y), (x+1, y), (x, y-1), (x, y+1)))
    mask &= frames[('day_native', 'air')].max(axis=2) < 90
    assert mask.sum() > 30000
    report = {'roi_xyxy': a.ROI, 'cable_pixels': int(mask.sum()),
              'method': 'Fixed native cable pixel mask; read-only raw RGB code comparisons, not physical luminance.',
              'comparisons': {}, 'mean_luma_code': {}}
    for label, elevation in frames:
        rgb = frames[(label, elevation)][mask]
        report['mean_luma_code'][f'{label}-{elevation}'] = float((rgb @ [.2126, .7152, .0722]).mean())
    pairs = [('day_native', 'day_normal'), ('day_normal', 'day_flat'),
             ('day_native', 'repeat_day_native'), ('day_normal', 'night_normal'),
             ('night_normal', 'torch_normal'), ('night_native', 'night_normal'),
             ('torch_native', 'torch_normal')]
    for left, right in pairs:
        comparison = a.compare(frames[(left, 'ground')], frames[(right, 'ground')], mask)
        report['comparisons'][left+'_vs_'+right] = comparison
        if right == 'repeat_day_native':
            assert comparison['changed_pixels'] == 0
        else:
            assert comparison['changed_pixels'] > 0
    mean = report['mean_luma_code']
    assert mean['night_normal-ground'] < mean['day_normal-ground']
    assert mean['torch_normal-ground'] > mean['night_normal-ground']
    report['screenshot_sha256'] = {p.name: hashlib.sha256(p.read_bytes()).hexdigest()
                                  for p in sorted(a.OUT.glob('*.png'))}
    assert len(report['screenshot_sha256']) == 12
    (a.OUT/'comparison.json').write_text(json.dumps(report, indent=2)+'\n', encoding='ascii')
    print(json.dumps({k:v for k,v in report.items() if k != 'screenshot_sha256'}, indent=2))
    print('PASS: E3 changes shading, differs from flat control, responds to night and torch, restores native')


if __name__ == '__main__':
    main()

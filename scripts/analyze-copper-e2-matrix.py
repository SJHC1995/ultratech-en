"""Validate and compare raw E2 framebuffer evidence without modifying images."""
from pathlib import Path
import hashlib
import json

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'tmp/conduit-client-audit/e2'
CASES = ['native', 'ao_off', 'shade_off', 'both_off', 'quad_ao_true',
         'repeat_native_1', 'repeat_native_2']
# Fixed native-frame ROI inspected visually, excluding overlays and other cables.
ROI = (800, 275, 1070, 675)


def image(label, elevation):
    path = OUT / f'{label}-{elevation}.png'
    with Image.open(path) as im:
        assert im.size == (1920, 1080), (path, im.size)
        return np.array(im.convert('RGB').crop(ROI), dtype=np.int16)


def compare(a, b, mask):
    difference = np.abs(a - b)[mask]
    return {'pixels': int(mask.sum()),
            'changed_pixels': int(np.count_nonzero(np.any(difference != 0, axis=1))),
            'max_channel_delta': int(difference.max()),
            'mean_absolute_channel_delta': float(difference.mean())}


def main():
    matrix = json.loads((OUT / 'matrix.json').read_text())
    assert [item['label'] for item in matrix] == CASES
    generations = []
    cameras = {}
    for item in matrix:
        mode = item['mode']
        generations.append(mode['generation'])
        assert mode['case'] == item['label'] and mode['reload_complete']
        assert not mode['failure'] and mode['smooth_lighting'] and not mode['forge_pipeline']
        assert mode['cache_lists'] == 64 and mode['quads'] == 4574
        key = 'outer_ao_false_calls' if mode['ao_off'] else 'outer_ao_true_calls'
        assert mode[key] > 0
        assert len(item['frames']) == 2
        for elevation, frame in zip(('ground', 'air'), item['frames']):
            assert frame['image'] == f"{item['label']}-{elevation}.png"
            assert frame['block']['type'] == 'ultratech:conduit_bundle'
            assert frame['block']['properties']['up'] == 'true'
            assert frame['block']['properties']['north'] == 'true'
            expected = cameras.setdefault(elevation, frame['position'])
            assert frame['position'] == expected, (item['label'], elevation)
    assert all(b > a for a, b in zip(generations, generations[1:]))

    result = {'roi_xyxy': ROI, 'generations': generations,
              'method': 'Numeric RGB comparison of unmodified native screenshots; no crop images exported.',
              'comparisons': {}}
    # Select the ground-frame main cable once. Reuse that exact pixel mask for
    # both elevations; projected older cables behind the air fixture must not
    # enlarge the selected component. No pixels in the source files are changed.
    dark = image('native', 'ground').max(axis=2) < 90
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
    assert mask.sum() > 20000
    original_count = int(mask.sum())
    mask &= image('native', 'air').max(axis=2) < 90
    result['mask'] = 'Ground cable connected component intersected with native-air dark pixels; fixed across all comparisons.'
    result['ground_boundary_pixels_excluded'] = original_count - int(mask.sum())
    for elevation in ('ground', 'air'):
        frames = {label: image(label, elevation) for label in CASES}
        assert np.all(frames['native'].max(axis=2)[mask] < 90), elevation
        comparisons = {}
        for label in CASES[1:]:
            comparisons['native_vs_' + label] = compare(frames['native'], frames[label], mask)
        comparisons['shade_off_vs_both_off'] = compare(frames['shade_off'], frames['both_off'], mask)
        for key in ('native_vs_ao_off', 'native_vs_repeat_native_1',
                    'native_vs_repeat_native_2', 'shade_off_vs_both_off'):
            assert comparisons[key]['changed_pixels'] == 0, (elevation, key)
        assert comparisons['native_vs_shade_off']['changed_pixels'] > 0
        result['comparisons'][elevation] = comparisons
    result['screenshot_sha256'] = {
        path.name: hashlib.sha256(path.read_bytes()).hexdigest()
        for path in sorted(OUT.glob('*.png'))
    }
    assert len(result['screenshot_sha256']) == 14
    (OUT / 'comparison.json').write_text(json.dumps(result, indent=2) + '\n', encoding='ascii')
    print(json.dumps(result['comparisons'], indent=2))
    print('PASS: seven modes, fourteen raw images, fixed cameras and bounded bake caches')


if __name__ == '__main__':
    main()

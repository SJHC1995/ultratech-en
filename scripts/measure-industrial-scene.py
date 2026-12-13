"""Compare fixed 1920x1080 UltraTech line captures. Requires Pillow and numpy."""
import argparse
import json
from pathlib import Path

import numpy as np
from PIL import Image

# x0,y0,x1,y1. Exclude copper, badges, gauge water, flange and the ground plane.
BOXES = {
    'pipe': (840, 499, 1080, 579),
    'electrolyzer_cells': (380, 480, 590, 554),
    'electrolyzer_plate': (706, 391, 739, 428),
    'tank_shoulder': (1372, 501, 1442, 521),
}
SHOTS = ('line', 'night', 'cave')


def measure(path):
    with Image.open(path) as image:
        if image.size != (1920, 1080):
            raise ValueError(f'{path}: use the 1920x1080 reference camera, not a cropped image')
        rgb = np.asarray(image.convert('RGB'), dtype=np.float64)
    srgb = rgb / 255
    linear = np.where(srgb <= .04045, srgb / 12.92, ((srgb + .055) / 1.055) ** 2.4)
    luminance = linear @ [.2126, .7152, .0722]
    areas = {}
    for label, (x, y, right, bottom) in BOXES.items():
        pixels = rgb[y:bottom, x:right]
        areas[label] = {
            'Y': float(np.median(luminance[y:bottom, x:right])),
            'B-R': float((pixels[:, :, 2] - pixels[:, :, 0]).mean()),
        }
    # Equal vote per steel region, independent of the size of each sampling window.
    casing = float(np.median([stats['Y'] for k, stats in areas.items() if k != 'pipe']))
    if not casing:
        raise ValueError('Empty casing sample')
    # Measure column variation within one facet. Normalize for overall darkening.
    stripe = luminance[503:536, 840:1080].mean(axis=0)
    return {'samples': areas, 'casing_Y': casing, 'pipe_to_casing': areas['pipe']['Y'] / casing,
            'column_cv': float(stripe.std() / max(stripe.mean(), 1e-9))}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('folders', nargs='+', type=Path)
    parser.add_argument('--check', action='store_true', help='Gate the last folder on the daytime targets')
    opts = parser.parse_args()
    results = {}
    for folder in opts.folders:
        readings = {name: measure(folder / (name + '.png')) for name in SHOTS}
        results[str(folder)] = readings
    print(json.dumps(results, indent=2, allow_nan=False))
    if opts.check:
        day = readings['line']
        if not .8 <= day['pipe_to_casing'] <= 1.3:
            raise SystemExit('Daylight pipe/casing value outside reference band')
        for name, sample in day['samples'].items():
            if not 10 <= sample['B-R'] <= 30:
                raise SystemExit(f'Daylight B-R outside reference band: {name}')


if __name__ == '__main__':
    main()

"""Check the effective industrial reference tiles and process indicator. Requires Pillow."""
from pathlib import Path
from zipfile import ZipFile
import argparse
import json
import math
import re
from itertools import product
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ASSETS = Path('assets/ultratech')
LAYERS = [ROOT / 'src' / layer / 'resources' for layer in ('main', 'generated')]
CENTRIFUGE = 'uranium_gas_centrifuge'
MACHINES = ('water_electrolyzer', 'electrodialyzer', 'electroplating_tank', CENTRIFUGE)
TARGETS = ('steel_standard_pipe', *MACHINES, 'advanced_fluid_tank',
           'basic_machine_casing', 'steel_block')
PALETTE = ROOT / 'src/main/java/com/halfsword/ultratech/util/IndustrialPalette.java'
RAMPS = {int(v, 16) for v in re.findall(r'= 0x([0-9A-F]{6});', PALETTE.read_text('ascii'))}
# Preserve existing copper, water, decals, glass, frame, particle and scene materials.
EXCEPTIONS = {
    'machines/water_electrolyzer/copper': 'aa7952',
    'machines/water_electrolyzer/water_loop': '5d7278',
    'conduit/metal': 'dedede e8e8e8 f4f4f4',
    'conduit/steel_finish': 'eaeaea f4f4f4 fcfcfc',
    'basic_machine_casing': '34383d 202326 6d767f 4a5056 31353a 1e2124 151618 3a3f45 979ea6 ffae4e c87836',
    'steel_block': 'e3e5e7 68717a 7e8791',
    'tank_r1/scale': 'e4ecea',
    'tank_r1/glass': '101f29 334b5a 6b8796',
    'tank_r1/closed': '18232e 253038 303b44 454f58 95a3ac',
    'tank_r1/intake': '18232e 49bcff',
    'tank_r1/outlet': '18232e ffa443',
    'tank_r1/duplex': '18232e 49bcff ffa443',
    'tank_r1/brass': '4e3b29 71583b b58c54 e6c486',
    'tank_r1/deck': '131b22 29333b 657580',
    'tank_r1/lid': '17252f 25333d 35434d 3e505d 667985 aab6be bbc8cb',
    'tank_r1/metal': '697b86 8999a4 a8b4bc',
    'tank_r1/port': '10171d 34414b 465660 8b9ca7 bac5cc',
    'tank_r1/vessel': '34424b 4d5d67 72838d 73858e',
}
DECALS = {'tank_r1/' + n for n in ('closed', 'duplex', 'intake', 'outlet')}
WINDOW = 'machine_kit/indicator_running'
PILOT = (76, 224, 176, 255)


def check_panel(effective, name):
    parts = json.loads(effective(f'blockstates/{name}.json').read_text('utf-8'))['multipart']
    body = 'ultratech:block/' + name
    for facing, rotation in [('north', 0), ('east', 90), ('south', 180), ('west', 270)]:
        pauses = ('waiting', 'blocked', 'no_power') if name == CENTRIFUGE else (None,)
        for active, pause in product(('false', 'true'), pauses):
            state = {'facing': facing, 'running': active}
            if pause:
                state['pause'] = pause
            layers = [(p['apply']['model'], p['apply'].get('y', 0)) for p in parts
                      if p['when'].items() <= state.items()]
            expected = [(body, rotation)]
            if active == 'true':
                expected.append((body + '_indicator', rotation))
            elif pause in ('waiting', 'blocked'):
                expected.append((body + '_indicator_' + pause, rotation))
            if layers != expected:
                raise ValueError(f'Unexpected indicator layers for {state}: {layers}')
    item = json.loads(effective(f'models/item/{name}.json').read_text('utf-8'))
    if item.get('parent') != (body + '_inventory' if name == CENTRIFUGE else body):
        raise ValueError('Inventory model must stay idle')
    metadata = json.loads(effective(f'textures/block/{WINDOW}.png.mcmeta').read_text('utf-8'))
    if metadata.get('animation') != {'frametime': 5, 'interpolate': False}:
        raise ValueError('Unexpected indicator timing')


def allowed(name):
    colors = {int(v, 16) for v in EXCEPTIONS[name].split()} if name in EXCEPTIONS else RAMPS.copy()
    if name == 'tank_r1/socket':
        colors.update((0x54493E, 0xD9C299))
    if name.startswith('tank_r1/') and name not in DECALS | {'tank_r1/scale', 'tank_r1/port', 'tank_r1/glass'}:
        colors |= {((c & 0xFEFEFE) >> 1) + 0x293039 for c in colors}
    return colors


def check_centrifuge_shell(effective):
    def parts(suffix):
        return json.loads(effective(f'models/block/{CENTRIFUGE}{suffix}.json').read_text('utf-8'))['elements']

    base, head, rotor = parts(''), parts('_head'), parts('_rotor')
    # Sector rotations and the client animation share the same vertical axis.
    radius = max(math.hypot(x - 8, z - 8) for e in rotor
                 for x in (e['from'][0], e['to'][0]) for z in (e['from'][2], e['to'][2]))
    bottom = min(e['from'][1] for e in rotor)
    top = max(e['to'][1] for e in rotor)
    # The renderer offsets the upper drum by 12 units in the base coordinate system.
    for shell, shift in ((base, 0), (head, 12 - 16)):
        for e in shell:
            x, y, z = e['from']
            xx, yy, zz = e['to']
            if not (0 <= x < xx <= 16 and 0 <= y < yy <= 16 and 0 <= z < zz <= 16):
                raise ValueError(f'Out-of-block casing: {e["from"]} to {e["to"]}')
            if x >= 4.5 and xx <= 11.5 and z >= 4.5 and zz <= 11.5:
                continue  # The existing central spindle is inside the moving trim.
            if yy <= bottom + shift or y >= top + shift:
                continue
            if math.hypot(max(x - 8, 8 - xx, 0), max(z - 8, 8 - zz, 0)) <= radius:
                raise ValueError(f'Fixed casing touches the rotor sweep: {e["from"]} to {e["to"]}')
    # The front surround must frame, not cover, the existing pilot.
    for e in base:
        x, y, z = e['from']
        xx, yy, _ = e['to']
        if z < .625 and x < 11.5 and xx > 4.5 and y < 12.25 and yy > 10.25:
            raise ValueError('Console blocks the status panel')


def audit(jar):
    files = {}

    def effective(rel):
        path = ASSETS / rel
        source = next((layer / path for layer in LAYERS if (layer / path).is_file()), None)
        if not source:
            raise FileNotFoundError(path)
        if jar and jar.read(path.as_posix()) != source.read_bytes():
            raise ValueError(f'Stale packaged asset: {path}')
        return source

    def collect(model):
        meta = json.loads(effective('models/block/' + model + '.json').read_text('utf-8'))
        parent = meta.get('parent', '')
        if parent.startswith('ultratech:block/'):
            collect(parent.split('/', 1)[1])
        for key, value in meta.get('textures', {}).items():
            if value.startswith('#'):
                continue
            if not value.startswith('ultratech:block/'):
                raise ValueError(f'Unexpected reference: {value}')
            tile = value.split('/', 1)[1]
            files[tile] = effective('textures/block/' + tile + '.png')
        if model == 'steel_standard_pipe' and meta['textures']['metal'] != 'ultratech:block/conduit/steel_finish':
            raise ValueError('Missing isolated steel finish')

    for name in TARGETS:
        collect(name)
    for name in MACHINES:
        check_panel(effective, name)
        collect(name + '_indicator')
        model = json.loads(effective(f'models/block/{name}.json').read_text('utf-8'))
        if 'elements' not in model:
            model = json.loads(effective(f'models/block/machines/{name}.json').read_text('utf-8'))
        boxes = {(tuple(e['from']), tuple(e['to'])) for e in model['elements']}
        for bounds in [((0, 0, 0), (16, 1.25, 16)), ((0, 1.25, 0), (16, 2, 16)),
                       ((0, 6, 6), (.125, 10, 10)), ((15.875, 6, 6), (16, 10, 10)),
                       ((6, 6, 15.875), (10, 10, 16)), ((4.5, 10.25, .625), (11.5, 12.25, 1.25))]:
            if bounds not in boxes:
                raise ValueError(f'{name} misaligned chassis mount: {bounds}')
    for suffix in ('head', 'rotor', 'inventory', 'indicator_waiting', 'indicator_blocked'):
        collect(f'{CENTRIFUGE}_{suffix}')
    check_centrifuge_shell(effective)
    # Count actual surface use, not just declared texture aliases. The item shows both drums.
    for suffix, drums in [('rotor', 1), ('inventory', 2)]:
        model = json.loads(effective(f'models/block/{CENTRIFUGE}_{suffix}.json').read_text('utf-8'))
        for tile, per_drum in [('index_key', 1), ('clamp', 2), ('ceramic', 4), ('satin', 4)]:
            expected = f'ultratech:block/machines/{CENTRIFUGE}/{tile}'
            count = sum(any(face['texture'] == '#' + tile for face in e['faces'].values())
                        for e in model['elements'])
            if model['textures'].get(tile) != expected or count != drums * per_drum:
                raise ValueError(f'{suffix}: incorrect finish or count for {tile}: {count}')
    head = json.loads(effective(f'blockstates/{CENTRIFUGE}_head.json').read_text('utf-8'))
    if head['variants']['']['model'] != f'ultratech:block/{CENTRIFUGE}_head':
        raise ValueError('Missing centrifuge upper half')
    def bounds(suffix):
        elements = json.loads(effective(f'models/block/{CENTRIFUGE}{suffix}.json').read_text('utf-8'))['elements']
        return min(e['from'][1] for e in elements), max(e['to'][1] for e in elements)
    if bounds('') != (0, 16) or bounds('_head') != (0, 16) or bounds('_inventory') != (-8, 24):
        raise ValueError('Centrifuge must occupy exactly 32 model pixels')
    low, high = bounds('_rotor')
    if not (4.625 < low < high < 15.5 and 16.875 < low + 12 < high + 12 < 27.5):
        raise ValueError('Rotor touches a fixed bearing')
    if not {WINDOW, 'machine_kit/indicator_idle'} <= files.keys():
        raise ValueError('Missing indicator tile reference')
    for name, source in sorted(files.items()):
        with Image.open(source) as im:
            if im.size != (32, 128 if name == WINDOW else 32):
                raise ValueError(f'{name}: {im.size}')
            rgba = im.convert('RGBA')
            pixels = set(rgba.getdata())
            alpha = {a for _, _, _, a in pixels}
            if alpha != ({0, 255} if name in DECALS else {255}):
                raise ValueError(f'{name}: invalid alpha {alpha}')
            used = {r << 16 | g << 8 | b for r, g, b, a in pixels if a}
            bad = used - allowed(name)
            if name.startswith(f'machines/{CENTRIFUGE}/'):
                tile = name.rsplit('/', 1)[1]
                pilot = {(x, y) for x in (1, 2) for y in (1, 2)}
                for color, expected in (
                    (PILOT, pilot if tile == 'blocked' else set()),
                    ((30, 90, 70, 255), pilot if tile == 'waiting' else set()),
                    ((232, 163, 58, 255), {(11, 1), (11, 2)} if tile == 'blocked' else set()),
                ):
                    actual = {(x, y) for x, y in product(range(32), repeat=2) if rgba.getpixel((x, y)) == color}
                    if actual != expected:
                        raise ValueError(f'{name}: invalid indicator positions for {color}: {actual}')
            if bad or len(used) > 16:
                raise ValueError(f'{name}: {len(used)} colors, off-palette {list(map(hex, bad))}')
            if name == 'machine_kit/indicator_idle' and PILOT in pixels:
                raise ValueError('Running color on the idle panel')
            if name == WINDOW:
                for frame in range(4):
                    lit = {(x, y) for y in range(32) for x in range(32)
                           if rgba.getpixel((x, y + 32 * frame)) == PILOT}
                    if lit != {(x, y) for x in (1, 2, 5 + 2 * frame) for y in (1, 2)}:
                        raise ValueError(f'Invalid pilot or moving tick in frame {frame}')
            if name == 'conduit/steel_finish':
                for y in range(16):
                    if all(rgba.getpixel((x, y))[0] < 244 for x in range(16)):
                        raise ValueError(f'Dark band in sampled steel tile at row {y}')
            print(f'{name}: {im.width}x{im.height}, {len(used)} colors')
    print(f'PASS: {len(files)} reference tiles; jar checked={jar is not None}')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--jar', type=Path)
    args = parser.parse_args()
    if args.jar:
        with ZipFile(args.jar) as archive:
            audit(archive)
    else:
        audit(None)

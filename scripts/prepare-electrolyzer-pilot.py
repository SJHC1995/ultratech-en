"""Build one original plate-stack electrolyzer R3 in the opt-in study pack.

This is a stylized functional study, not an engineering-certified PEM design.
No external textures are read. Production gameplay and resources are unchanged.
"""
import hashlib
import json
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
AUDIT = ROOT / 'tmp/conduit-client-audit'
PACK = AUDIT / 'game/resourcepacks/copper-shape-study-v2'
ASSETS = PACK / 'assets/ultratech_cable_study'
TEXTURES = ASSETS / 'textures/block/electrolyzer_r3'
MODELS = ASSETS / 'models/block'
OUT = AUDIT / 'electrolyzer-r3-assets'


def make_textures():
    images = {}
    # Material surfaces are not universal framed panels. Structural borders are
    # actual end plates; only the electrical cabinet has a service-door seam.
    palette = {'cast': ('#687f8a', '#8398a0', '#526772'),
               'metal': ('#a3afb2', '#c2cacc', '#7b8b93'),
               'skid': ('#3d505b', '#5a6d78', '#2d3d46'),
               'busbar': ('#ab7850', '#c99464', '#7b5439'),
               'insulator': ('#31454d', '#4b626b', '#23343d'),
               'manifold': ('#4b7e88', '#7199a0', '#355e69')}
    for name, (base, light, dark) in palette.items():
        im = Image.new('RGBA', (32, 32), base)
        d = ImageDraw.Draw(im)
        # Sparse, deterministic surface grain; no random all-over speckle.
        for x, y in ((5, 7), (20, 11), (11, 23), (26, 26)):
            d.line((x, y, x + 2, y), fill=light)
        d.line((0, 0, 31, 0), fill=light)
        d.line((0, 31, 31, 31), fill=dark)
        images[name] = im
    # Exposed repeating cell edges: this pattern explains a real stack of
    # plates/gaskets. It is not a decorative stripe applied to the casing.
    im = Image.new('RGBA', (32, 32), '#8a9ca4')
    d = ImageDraw.Draw(im)
    for x in range(0, 32, 4):
        d.line((x, 0, x, 31), fill='#324951')
        d.line((x + 1, 0, x + 1, 31), fill='#b6c2c5')
        d.line((x + 3, 0, x + 3, 31), fill='#687f88')
    images['cell_edges'] = im
    # End plates have structural bolt seats at actual tie-rod heights.
    im = images['cast'].copy(); d = ImageDraw.Draw(im)
    for x, y in ((4, 5), (25, 5), (4, 25), (25, 25)):
        d.rectangle((x, y, x + 2, y + 2), fill='#344b55')
        d.line((x, y, x + 1, y), fill='#b3c0c4')
    images['end_plate'] = im
    im = images['cast'].copy(); d = ImageDraw.Draw(im)
    d.line((4, 3, 4, 28), fill='#435b67')
    d.line((4, 3, 27, 3), fill='#435b67')
    d.line((27, 3, 27, 28), fill='#435b67')
    d.line((4, 28, 27, 28), fill='#435b67')
    d.rectangle((7, 5, 23, 9), fill='#253c48')
    d.line((9, 6, 18, 6), fill='#76a8b1')
    d.rectangle((21, 6, 22, 7), fill='#be9856')
    for y in (24, 26):
        d.line((8, y, 23, y), fill='#3f5661')
    images['cabinet'] = im
    im = images['cast'].copy(); d = ImageDraw.Draw(im)
    d.rectangle((10, 10, 21, 21), fill='#344b55')
    d.rectangle((11, 11, 20, 20), outline='#879ba4')
    d.rectangle((13, 13, 18, 18), fill='#22353e')
    d.line((13, 13, 17, 13), fill='#68818a')
    images['service'] = im
    im = images['manifold'].copy(); d = ImageDraw.Draw(im)
    # 12x8 and 8x8 atlas islands retain a constant texel density on every pad.
    for x0, y0, x1, y1 in ((0, 0, 11, 7), (12, 0, 19, 7)):
        d.rectangle((x0, y0, x1, y1), fill='#395964', outline='#8da7ac')
        d.rectangle((x0+2, y0+2, x1-2, y1-2), fill='#233d46')
    images['utility'] = im
    TEXTURES.mkdir(parents=True, exist_ok=True)
    OUT.mkdir(parents=True, exist_ok=True)
    for name, im in images.items():im.save(TEXTURES / (name + '.png'))
    board = Image.new('RGB', (6 * 160, 2 * 164), '#18232c')
    draw = ImageDraw.Draw(board)
    for i, (name, im) in enumerate(images.items()):
        x, y = (i % 6) * 160, (i // 6) * 164
        board.paste(im.resize((128, 128), Image.Resampling.NEAREST), (x + 16, y + 4))
        draw.text((x + 10, y + 138), name, fill='white')
    board.save(OUT / 'texture-board.png')
    return images


def uv_for(a, b, side):
    x0, y0, z0 = a; x1, y1, z1 = b
    return {'north': [16-x1, 16-y1, 16-x0, 16-y0],
            'south': [x0, 16-y1, x1, 16-y0],
            'west': [z0, 16-y1, z1, 16-y0],
            'east': [16-z1, 16-y1, 16-z0, 16-y0],
            'up': [x0, z0, x1, z1],
            'down': [x0, 16-z1, x1, 16-z0]}[side]


def box(name, a, b, material, overrides=None, omit=(), pad=None):
    faces = {}
    for side in ('north', 'south', 'west', 'east', 'up', 'down'):
        if side in omit:continue
        pad_uv = [0, 0, 6, 4] if side == 'north' else [6, 0, 10, 4]
        faces[side] = {'texture': '#' + (overrides or {}).get(side, material),
                       'uv': pad_uv if side == pad else uv_for(a, b, side)}
    return {'name': name, 'from': a, 'to': b, 'faces': faces}


def main():
    images = make_textures()
    elements = [
        box('continuous_skid', [0, 0, 0], [16, 2, 16], 'skid', {'down': 'service'}),
        box('rear_rectifier_cabinet', [1, 2, 11], [15, 15, 16], 'cast',
            {'south': 'service', 'north': 'cabinet'}, omit=('down',)),
        box('left_compression_end_plate', [1, 2, 1], [4, 13, 11], 'cast', {'west': 'end_plate'}, omit=('down',)),
        box('right_compression_end_plate', [12, 2, 1], [15, 13, 11], 'cast', {'east': 'end_plate'}, omit=('down',)),
        box('electrolytic_cell_stack', [4, 4, 2], [12, 12, 10], 'cell_edges', omit=('west', 'east')),
        box('lower_tie_rod', [3, 3.5, .75], [13, 4.5, 1.75], 'metal', omit=('west', 'east')),
        box('upper_tie_rod', [3, 11.5, .75], [13, 12.5, 1.75], 'metal', omit=('west', 'east')),
        box('left_current_collector', [3, 13, 7], [5, 14, 13], 'busbar', omit=('down',)),
        box('right_current_collector', [11, 13, 7], [13, 14, 13], 'busbar', omit=('down',)),
        box('front_distribution_manifold', [5, 6, 0], [11, 10, 2], 'manifold',
            {'north': 'utility'}, omit=('south',), pad='north'),
        box('left_service_trunk', [0, 6, 6], [1, 10, 10], 'manifold',
            {'west': 'utility'}, omit=('east',), pad='west'),
        box('right_service_trunk', [15, 6, 6], [16, 10, 10], 'manifold',
            {'east': 'utility'}, omit=('west',), pad='east'),
        box('upper_service_header', [6, 12, 6], [10, 16, 10], 'insulator',
            {'up': 'utility'}, omit=('down',), pad='up'),
    ]
    model = {'parent': 'minecraft:block/block', 'ambientocclusion': True,
             'textures': {name: 'ultratech_cable_study:block/electrolyzer_r3/' + name for name in images},
             'elements': elements}
    model['textures']['particle'] = model['textures']['cast']
    MODELS.mkdir(parents=True, exist_ok=True)
    (MODELS / 'water_electrolyzer_r3.json').write_text(json.dumps(model, indent=2)+'\n', encoding='ascii')
    states = PACK / 'assets/ultratech/blockstates/water_electrolyzer.json'
    states.parent.mkdir(parents=True, exist_ok=True)
    states.write_text(json.dumps({'variants': {'facing='+f: {
        'model': 'ultratech_cable_study:block/water_electrolyzer_r3', **({'y': r} if r else {})}
        for f, r in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}}, indent=2)+'\n', encoding='ascii')
    item = PACK / 'assets/ultratech/models/item/water_electrolyzer.json'
    item.parent.mkdir(parents=True, exist_ok=True)
    item.write_text(json.dumps({'parent': 'ultratech_cable_study:block/water_electrolyzer_r3'}, indent=2)+'\n', encoding='ascii')
    for el in elements:
        assert all(0 <= a < b <= 16 for a, b in zip(el['from'], el['to']))
        for face in el['faces'].values():
            assert all(0 <= n <= 16 for n in face['uv'])
            assert face['texture'][1:] in images
    for name in images:
        with Image.open(TEXTURES / (name+'.png')) as im:
            assert im.size == (32, 32) and im.getextrema()[3] == (255, 255)
    report = {'revision': 'r3_functional_stack', 'elements': len(elements),
              'declared_faces': sum(len(el['faces']) for el in elements),
              'structural_groups': ['Continuous skid', 'Compressed cell stack with two end plates and tie rods',
                                    'Rear electrical cabinet with two current collectors', 'Integrated service manifolds'],
              'texture_sha256': {n: hashlib.sha256((TEXTURES/(n+'.png')).read_bytes()).hexdigest() for n in images},
              'bounds_pixels': [[0, 0, 0], [16, 16, 16]], 'original_assets': True,
              'engineering_scope': 'Stylized visual vocabulary; no certified PEM simulation or new gameplay',
              'rejected_revisions': ['r1_untextured_ring_ports', 'r2_generic_panel_box'],
              'acceptance': 'Unaccepted development study. Real-client visual inspection required.'}
    (OUT / 'generation.json').write_text(json.dumps(report, indent=2)+'\n', encoding='ascii')
    print(json.dumps(report, indent=2))


if __name__ == '__main__':main()

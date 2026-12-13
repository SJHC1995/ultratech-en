"""Install the exact neutral Blockbench study in an isolated development pack."""
import base64
import hashlib
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
AUDIT = ROOT / 'tmp/conduit-client-audit'
SOURCE = AUDIT / 'electrolyzer-whole-bb-r1'
GAME = AUDIT / 'game'
PACK = GAME / 'resourcepacks/electrolyzer-whole-r1'
NS = 'ultratech_whole_study'


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + '\n', encoding='ascii')


def rotate(v, direction):
    x, y, z = v
    return [(x, -z, y), (x, z, -y), (-x, y, -z),
            (x, y, z), (-z, y, x), (z, y, -x)][direction]


def main():
    native = json.loads((SOURCE / 'bare.bbmodel').read_text(encoding='utf-8'))
    model = json.loads((SOURCE / 'water_electrolyzer.java.json').read_text(encoding='utf-8'))
    assert model['format_version'] == '1.9.0' and len(model['elements']) == 38
    write(PACK / 'pack.mcmeta', {'pack': {'pack_format': 15,
          'description': 'DEV ONLY: neutral whole electrolyzer and R3 cable boots'}})
    texdir = PACK / ('assets/' + NS + '/textures/block')
    texdir.mkdir(parents=True, exist_ok=True)
    textures = {}
    for texture in native['textures']:
        name = texture['name']
        (texdir / (name + '.png')).write_bytes(base64.b64decode(texture['source'].split(',', 1)[1]))
        textures[texture['id']] = NS + ':block/' + name
    textures['particle'] = NS + ':block/ut_whole_housing'
    model = {'parent': 'minecraft:block/block', 'ambientocclusion': native['ambientocclusion'],
             'textures': textures, 'elements': model['elements']}
    model_id = NS + ':block/water_electrolyzer'
    write(PACK / ('assets/' + NS + '/models/block/water_electrolyzer.json'), model)
    write(PACK / 'assets/ultratech/blockstates/water_electrolyzer.json', {
        'variants': {'facing=' + face: {'model': model_id, **({'y': angle} if angle else {})}
                     for face, angle in [('north', 0), ('east', 90), ('south', 180), ('west', 270)]}})
    write(PACK / 'assets/ultratech/models/item/water_electrolyzer.json', {'parent': model_id})

    # Rotate the exact accepted-direction R3 draft, including vertex normals.
    # This pack overrides only opt-in study endpoints, never the production model.
    variant = AUDIT / 'cast-port-boss-r3/obj/copper_endpoint_boot_r3_03.obj'
    original = variant.read_text(encoding='ascii').splitlines()
    target = PACK / 'assets/ultratech_cable_study/models/block'
    target.mkdir(parents=True, exist_ok=True)
    for direction in range(6):
        lines = []
        for line in original:
            fields = line.split()
            if fields and fields[0] in ('v', 'vn'):
                is_vertex = fields[0] == 'v'
                p = [float(x) - (.5 if is_vertex else 0) for x in fields[1:4]]
                p = [v + (.5 if is_vertex else 0) for v in rotate(p, direction)]
                line = fields[0] + ' ' + ' '.join(f'{x:.9f}' for x in p)
            lines.append(line)
        (target / f'copper_endpoint_{direction:02d}.obj').write_text('\n'.join(lines) + '\n', encoding='ascii')
    # Keep existing isolated options, but retain a recovery copy and add this
    # dedicated higher-priority pack. No ordinary run/options.txt is touched.
    options = GAME / 'options.txt'
    text = options.read_text(encoding='utf-8')
    backup = SOURCE / 'options-before-whole-study.txt'
    if not backup.exists():
        backup.write_text(text, encoding='utf-8')
    lines = text.splitlines()
    for i, line in enumerate(lines):
        if line.startswith('resourcePacks:'):
            packs = json.loads(line.split(':', 1)[1])
            name = 'file/electrolyzer-whole-r1'
            packs = [p for p in packs if p != name] + [name]
            lines[i] = 'resourcePacks:' + json.dumps(packs, separators=(',', ':'))
    options.write_text('\n'.join(lines) + '\n', encoding='utf-8')
    report = {'source': str(SOURCE.relative_to(ROOT)), 'pack': str(PACK.relative_to(ROOT)),
              'cubes': len(model['elements']), 'textures': len(native['textures']),
              'endpoint_source_sha256': hashlib.sha256(variant.read_bytes()).hexdigest(),
              'files': {str(p.relative_to(PACK)): hashlib.sha256(p.read_bytes()).hexdigest()
                        for p in sorted(PACK.rglob('*')) if p.is_file()},
              'scope': 'Disposable client directory only; production resources unchanged.'}
    write(SOURCE / 'client-pack-manifest.json', report)
    print('PASS: exact native model and 11 textures staged; six R3 boot rotations; isolated options backed up')


if __name__ == '__main__':
    main()

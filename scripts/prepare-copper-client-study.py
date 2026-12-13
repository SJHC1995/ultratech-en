"""Prepare an isolated Forge OBJ rendering comparison; never patch production assets.

Three vanilla block IDs are static display carriers in this one resource pack:
glass = elbow, white_stained_glass = terminal, gray_stained_glass = section.
They do NOT acquire conduit capabilities, connectivity, or matching hit boxes.
"""
from __future__ import annotations

import importlib.util
import json
from pathlib import Path
import sys

import numpy as np
from PIL import Image


ROOT = Path(__file__).resolve().parents[1]
GAME = ROOT / 'tmp/conduit-client-audit/game'
PACK = GAME / 'resourcepacks/copper-shape-study-v2'


def write_json(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent=2) + '\n', encoding='ascii')


def main():
    # Reuse precisely the reviewed shape, not a separately redrawn approximation.
    name = 'ultratech_copper_study'
    spec = importlib.util.spec_from_file_location(name, ROOT / 'scripts/design-copper-cable-study.py')
    module = importlib.util.module_from_spec(spec)
    sys.modules[name] = module
    spec.loader.exec_module(module)
    models = PACK / 'assets/ultratech_cable_study/models/block'
    models.mkdir(parents=True, exist_ok=True)
    texture = PACK / 'assets/ultratech_cable_study/textures/block/white.png'
    texture.parent.mkdir(parents=True, exist_ok=True)
    Image.new('RGBA', (32, 32), (255, 255, 255, 255)).save(texture)
    write_json(PACK / 'pack.mcmeta', {'pack': {'pack_format': 15,
               'description': 'DEV ONLY: static cable form study, not functional conduits'}})
    materials = ['# Original palette; native Minecraft shading, no emissive tricks.']
    for material, (color, _) in module.MATERIALS.items():
        materials += ['newmtl ' + material, 'Ka 0 0 0',
                      'Kd ' + ' '.join(f'{v / 255:.6f}' for v in color),
                      'map_Kd ultratech_cable_study:block/white', '']
    (models / 'materials.mtl').write_text('\n'.join(materials), encoding='ascii')
    # These owned, temporary v1 carrier overrides incorrectly culled the floor.
    # Remove only those exact files; no normal resource directory is touched.
    for legacy in ('lapis_block', 'gold_block', 'emerald_block'):
        for folder in ('blockstates', 'models/item'):
            (PACK / ('assets/minecraft/' + folder + '/' + legacy + '.json')).unlink(missing_ok=True)
    report = []
    # No-occlusion display carriers prevent a hole in the floor below the mesh.
    for mesh, carrier in zip(module.build_meshes(), ('glass', 'white_stained_glass', 'gray_stained_glass'), strict=True):
        points = np.concatenate([p for p, _ in mesh.faces])
        lift = 0.02 - points[:, 1].min() / 16
        lines = ['# Static shape study. No transport or custom collision.',
                 'mtllib materials.mtl', 'o ' + mesh.name, 'vt 0.5 0.5']
        offset, normal_index, faces = 1, 1, 0
        for points, material in mesh.faces:
            normal = module.unit(np.cross(points[1] - points[0], points[2] - points[0]))
            p = points / 16
            p[:, 1] += lift
            for vertex in p:
                lines.append('v ' + ' '.join(f'{v:.8f}' for v in vertex))
            lines.append('vn ' + ' '.join(f'{v:.8f}' for v in normal))
            lines.append('usemtl ' + material)
            # Forge OBJ emits four vertices per face; triangulate ngons rather
            # than silently dropping most of a cap. Existing quads stay quads.
            polygons = [list(range(len(p)))] if len(p) <= 4 else [[0, i, i + 1] for i in range(1, len(p) - 1)]
            for polygon in polygons:
                lines.append('f ' + ' '.join(f'{offset + j}/1/{normal_index}' for j in polygon))
                faces += 1
            offset += len(p)
            normal_index += 1
        (models / (mesh.name + '.obj')).write_text('\n'.join(lines) + '\n', encoding='ascii')
        model_id = 'ultratech_cable_study:block/' + mesh.name
        write_json(models / (mesh.name + '.json'), {
            'loader': 'forge:obj',
            'model': 'ultratech_cable_study:models/block/' + mesh.name + '.obj',
            'automatic_culling': False, 'shade_quads': True, 'emissive_ambient': False,
            'ambientocclusion': False, 'render_type': 'minecraft:solid',
            'textures': {'particle': 'ultratech_cable_study:block/white'}})
        write_json(PACK / ('assets/minecraft/blockstates/' + carrier + '.json'),
                   {'variants': {'': {'model': model_id}}})
        write_json(PACK / ('assets/minecraft/models/item/' + carrier + '.json'), {'parent': model_id})
        report.append({'carrier': 'minecraft:' + carrier, 'mesh': mesh.name, 'faces': faces,
                       'status': 'static rendering study, not a working conduit'})
    GAME.mkdir(parents=True, exist_ok=True)
    options = GAME / 'options.txt'
    # Do not reset controls or settings when inspecting the same isolated run again.
    if not options.exists():
        options.write_text('\n'.join([
            'lang:en_us', 'resourcePacks:["vanilla","mod_resources","file/copper-shape-study-v2"]',
            'incompatibleResourcePacks:[]', 'renderDistance:6', 'simulationDistance:5',
            'graphicsMode:1', 'guiScale:2', 'maxFps:60', 'fullscreen:false',
            'pauseOnLostFocus:false', 'tutorialStep:none', 'narrator:0',
            'autoJump:false', 'onboardAccessibility:false', 'soundCategory_master:0.0',
            'overrideWidth:1280', 'overrideHeight:800', 'fov:0.0',
        ]) + '\n', encoding='ascii')
    write_json(ROOT / 'tmp/conduit-client-audit/study-carriers.json', report)
    print(json.dumps({'game_directory': str(GAME), 'static_carriers': report}, indent=2))


if __name__ == '__main__':
    main()

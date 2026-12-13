"""Generate opt-in, connection-aware copper cable study meshes for all 64 masks.

These models are selected by a development-only wrapper on real UltraTech
conduit block entities. No vanilla block is used as a network display carrier.
Port coordinates stay on a fixed 16-pixel grid; no per-model floor recentering.
"""
from __future__ import annotations

import importlib.util
import itertools
import json
import math
from pathlib import Path
import sys

import numpy as np


ROOT = Path(__file__).resolve().parents[1]
AUDIT = ROOT / 'tmp/conduit-client-audit'
PACK = AUDIT / 'game/resourcepacks/copper-shape-study-v2'
MODELS = PACK / 'assets/ultratech_cable_study/models/block'
# Minecraft 1.20.1 Direction ordinal order.
DIRECTIONS = np.array([(0, -1, 0), (0, 1, 0), (0, 0, -1),
                       (0, 0, 1), (-1, 0, 0), (1, 0, 0)], dtype=float)
CENTER = np.array((8., 8., 8.))
RADIUS = 1.65


def load_shapes():
    name = 'ultratech_copper_network_shapes'
    spec = importlib.util.spec_from_file_location(name, ROOT / 'scripts/design-copper-cable-study.py')
    module = importlib.util.module_from_spec(spec)
    sys.modules[name] = module
    spec.loader.exec_module(module)
    return module


def sweep(module, mesh, centers, tangents, normal, material='jacket'):
    """A constant bend-plane frame avoids twisting at vertical transitions."""
    normal = module.unit(normal)
    rings = []
    for center, tangent in zip(centers, tangents, strict=True):
        v = module.unit(np.cross(tangent, normal))
        rings.append([np.asarray(center) + RADIUS * (
            math.cos(math.pi / 8 + j * math.pi / 4) * normal
            + math.sin(math.pi / 8 + j * math.pi / 4) * v) for j in range(8)])
    for i in range(len(rings) - 1):
        middle = (np.asarray(centers[i]) + np.asarray(centers[i + 1])) / 2
        for j in range(8):
            k = (j + 1) % 8
            points = [rings[i][j], rings[i][k], rings[i + 1][k], rings[i + 1][j]]
            mesh.face(points, material, np.mean(points, axis=0) - middle)
    return rings


def frame_normal(direction):
    return (1, 0, 0) if abs(direction[1]) > .9 else (0, 1, 0)


def junction(module, mesh, directions):
    # Planar branches receive a compact molded puck, not a socket on each tile.
    axis = next((DIRECTIONS[i] for i in (1, 3, 5)
                 if all(abs(np.dot(DIRECTIONS[i], d)) < .1 for d in directions)), None)
    if axis is not None:
        mesh.lathe(CENTER, axis, [(-2.0, 2.6), (-1.55, 3.2),
                                  (1.55, 3.2), (2.0, 2.6)], 'gunmetal')
        mesh.lathe(CENTER, axis, [(2.015, 2.25), (2.14, 2.25)], 'jacket')
        mesh.lathe(CENTER, axis, [(2.15, .32), (2.23, .32)], 'copper', sides=6)
    else:
        # Truncated cube for non-planar junctions; its planar ports support all
        # six axes. Flat octagons plus eight triangular corner chamfers.
        outer, corner = 2.65, 1.75
        for a in range(3):
            rest = [i for i in range(3) if i != a]
            for sign in (-1, 1):
                points = []
                for u, v in [(outer, corner), (corner, outer), (-corner, outer),
                             (-outer, corner), (-outer, -corner), (-corner, -outer),
                             (corner, -outer), (outer, -corner)]:
                    p = CENTER.copy(); p[a] += sign * outer
                    p[rest[0]] += u; p[rest[1]] += v; points.append(p)
                out = np.zeros(3); out[a] = sign
                mesh.face(points, 'gunmetal', out)
        for signs in itertools.product((-1, 1), repeat=3):
            points = []
            for a in range(3):
                p = np.full(3, outer); p[a] = corner
                points.append(CENTER + p * np.array(signs))
            mesh.face(points, 'gunmetal', signs)
    # Hide the inner arm ends inside the molded junction. No coplanar caps.
    for d in directions:
        sweep(module, mesh, [CENTER + 1.7 * d, CENTER + 8 * d],
              [d, d], frame_normal(d))


def mesh_for(module, mask):
    mesh = module.Mesh(f'copper_network_{mask:02d}')
    directions = [d for i, d in enumerate(DIRECTIONS) if mask & (1 << i)]
    if not directions:
        rings = sweep(module, mesh, [CENTER + (0, 0, -4), CENTER + (0, 0, 4)],
                      [(0, 0, 1)] * 2, (0, 1, 0))
        mesh.face(rings[0], 'rubber', (0, 0, -1))
        mesh.face(rings[-1], 'rubber', (0, 0, 1))
    elif len(directions) == 1:
        d = directions[0]
        rings = sweep(module, mesh, [CENTER - 4 * d, CENTER + 8 * d],
                      [d, d], frame_normal(d))
        mesh.face(rings[0], 'rubber', -d)
    elif len(directions) == 2:
        a, b = directions
        if np.dot(a, b) < -.9:
            sweep(module, mesh, [CENTER + 8 * a, CENTER + 8 * b],
                  [b, b], frame_normal(a))
        else:
            radius = 4.8
            origin = CENTER + radius * (a + b)
            centers, tangents = [CENTER + 8 * a, CENTER + radius * a], [-a, -a]
            for i in range(1, 9):
                theta = i * math.pi / 16
                centers.append(origin - radius * (math.cos(theta) * b + math.sin(theta) * a))
                tangents.append(math.sin(theta) * b - math.cos(theta) * a)
            centers.append(CENTER + 8 * b); tangents.append(b)
            sweep(module, mesh, centers, tangents, np.cross(a, b))
    else:
        junction(module, mesh, directions)
    return mesh


def write_mesh(module, mesh, material_library='materials.mtl'):
    lines = ['# Development-only connection-aware copper mesh.',
             'mtllib ' + material_library, 'o ' + mesh.name, 'vt 0.5 0.5']
    offset, normal_index, emitted = 1, 1, 0
    for points, material in mesh.faces:
        normal = module.unit(np.cross(points[1] - points[0], points[2] - points[0]))
        for p in points / 16:
            lines.append('v ' + ' '.join(f'{value:.9f}' for value in p))
        lines.append('vn ' + ' '.join(f'{value:.9f}' for value in normal))
        lines.append('usemtl ' + material)
        polygons = [list(range(len(points)))] if len(points) <= 4 else [[0, i, i + 1] for i in range(1, len(points) - 1)]
        for polygon in polygons:
            lines.append('f ' + ' '.join(f'{offset + i}/1/{normal_index}' for i in polygon)); emitted += 1
        offset += len(points); normal_index += 1
    (MODELS / (mesh.name + '.obj')).write_text('\n'.join(lines) + '\n', encoding='ascii')
    model = {'loader': 'forge:obj', 'model': 'ultratech_cable_study:models/block/' + mesh.name + '.obj',
             'automatic_culling': False, 'shade_quads': True, 'emissive_ambient': False,
             'ambientocclusion': False, 'render_type': 'minecraft:solid',
             'textures': {'particle': 'ultratech_cable_study:block/white'}}
    (MODELS / (mesh.name + '.json')).write_text(json.dumps(model, indent=2) + '\n', encoding='ascii')
    return emitted


def validate(meshes):
    ports = {}
    for mask, mesh in enumerate(meshes):
        points = np.concatenate([p for p, _ in mesh.faces])
        assert np.isfinite(points).all()
        assert points.min() >= -1e-7 and points.max() <= 16 + 1e-7, (mask, 'outside block')
        for i, d in enumerate(DIRECTIONS):
            axis = int(np.flatnonzero(d)[0]); plane = 16 if d[axis] > 0 else 0
            edge = points[np.abs(points[:, axis] - plane) < 1e-7]
            cross = np.delete(edge - CENTER, axis, axis=1)
            ring = {tuple(np.round(p, 7)) for p in cross}
            if mask & (1 << i):
                assert len(ring) == 8, (mask, i, 'wrong port ring', len(ring))
                assert not ports.get(i) or ring == ports[i], (mask, i, 'port mismatch')
                ports[i] = ring
            else:
                assert not ring, (mask, i, 'unconnected face leaked')
    for a, b in [(0, 1), (2, 3), (4, 5)]:
        assert ports[a] == ports[b], (a, b, 'opposite ports disagree')
    return {'masks': len(meshes), 'port_checks': 64 * 6, 'status': 'PASS',
            'checks': ['finite geometry', 'fixed block-space origin', 'eight-vertex ports',
                       'cross-mask seam equality', 'opposite-port equality', 'no unconnected face ports']}


def main():
    module = load_shapes()
    if not (MODELS / 'materials.mtl').is_file():
        raise RuntimeError('Run prepare-copper-client-study.py first')
    meshes = [mesh_for(module, mask) for mask in range(64)]
    report = validate(meshes)
    report['quad_counts'] = [write_mesh(module, mesh) for mesh in meshes]
    report['scope'] = 'dev-only live copper electric conduit visual override; not release integration'
    (AUDIT / 'network-mesh-validation.json').write_text(json.dumps(report, indent=2) + '\n', encoding='ascii')
    print(json.dumps({k: v for k, v in report.items() if k != 'quad_counts'}, indent=2))


if __name__ == '__main__':
    main()

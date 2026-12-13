"""Original, isolated low-poly cable study. Does not modify runtime resources.

Coordinates use model pixels; OBJ files export block units (1/16 scale).
The software studio renders are not Minecraft screenshots or baked model tests.
"""
from __future__ import annotations

import argparse
import json
import math
from dataclasses import dataclass, field
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont


MATERIALS = {
    "jacket": ((48, 60, 67), 0.04),
    "rubber": ((25, 33, 39), 0.02),
    "gunmetal": ((67, 80, 91), 0.18),
    "steel": ((160, 174, 182), 0.32),
    "copper": ((184, 115, 65), 0.30),
    "copper_edge": ((217, 155, 94), 0.30),
    "ceramic": ((183, 189, 175), 0.06),
    "recess": ((17, 23, 28), 0.0),
}


def unit(value):
    a = np.asarray(value, dtype=float)
    length = np.linalg.norm(a)
    if length < 1e-10:
        raise ValueError("Degenerate direction")
    return a / length


def basis(axis):
    axis = unit(axis)
    u = np.array((0.0, 1.0, 0.0))
    if abs(np.dot(axis, u)) > 0.95:
        u = np.array((1.0, 0.0, 0.0))
    u = unit(u - axis * np.dot(axis, u))
    return u, unit(np.cross(axis, u))


@dataclass
class Mesh:
    name: str
    faces: list = field(default_factory=list)

    def face(self, vertices, material, outward):
        vertices = np.asarray(vertices, dtype=float)
        normal = np.cross(vertices[1] - vertices[0], vertices[2] - vertices[0])
        if np.linalg.norm(normal) < 1e-9:
            return
        if np.dot(normal, outward) < 0:
            vertices = vertices[::-1].copy()
        self.faces.append((vertices, material))

    def sweep(self, centers, tangents, radius, material="jacket", sides=8):
        rings = []
        for center, tangent in zip(centers, tangents, strict=True):
            u, v = basis(tangent)
            ring = [np.array(center) + radius * (
                math.cos(2 * math.pi * j / sides + math.pi / sides) * u
                + math.sin(2 * math.pi * j / sides + math.pi / sides) * v
            ) for j in range(sides)]
            rings.append(ring)
        for i in range(len(rings) - 1):
            center = (np.array(centers[i]) + np.array(centers[i + 1])) / 2
            for j in range(sides):
                k = (j + 1) % sides
                vertices = [rings[i][j], rings[i][k], rings[i + 1][k], rings[i + 1][j]]
                self.face(vertices, material, np.mean(vertices, axis=0) - center)

    def lathe(self, origin, axis, profile, material, sides=8, phase=None,
              inner=0.0, cap=True):
        """A genuinely polygonal sleeve; profile is (axial position, radius)."""
        origin, axis = np.array(origin, dtype=float), unit(axis)
        u, v = basis(axis)
        phase = math.pi / sides if phase is None else phase

        def ring(position, radius):
            return [origin + axis * position + radius * (
                math.cos(phase + j * 2 * math.pi / sides) * u
                + math.sin(phase + j * 2 * math.pi / sides) * v
            ) for j in range(sides)]

        rings = [ring(position, radius) for position, radius in profile]
        for i in range(len(rings) - 1):
            mid = origin + axis * (profile[i][0] + profile[i + 1][0]) / 2
            for j in range(sides):
                k = (j + 1) % sides
                points = [rings[i][j], rings[i][k], rings[i + 1][k], rings[i + 1][j]]
                self.face(points, material, np.mean(points, axis=0) - mid)
        if inner:
            front, rear = ring(profile[0][0], inner), ring(profile[-1][0], inner)
            mid = origin + axis * (profile[0][0] + profile[-1][0]) / 2
            for j in range(sides):
                k = (j + 1) % sides
                points = [front[j], front[k], rear[k], rear[j]]
                self.face(points, "recess", mid - np.mean(points, axis=0))
        if cap:
            for index, normal in ((0, -axis), (-1, axis)):
                if inner:
                    hole = ring(profile[index][0], inner)
                    for j in range(sides):
                        k = (j + 1) % sides
                        self.face([rings[index][j], rings[index][k], hole[k], hole[j]],
                                  material, normal)
                else:
                    self.face(rings[index], material, normal)

    def export(self, directory):
        lines = ["# Original UltraTech cable shape study; not a runtime asset.",
                 "# Coordinates in block units. No UVs or pixel textures authored yet.",
                 "mtllib materials.mtl", "o " + self.name]
        offset = 1
        for vertices, material in self.faces:
            normal = unit(np.cross(vertices[1] - vertices[0], vertices[2] - vertices[0]))
            for p in vertices / 16:
                lines.append("v " + " ".join(f"{v:.7f}" for v in p))
            for _ in vertices:
                lines.append("vn " + " ".join(f"{v:.7f}" for v in normal))
            lines.append("usemtl " + material)
            lines.append("f " + " ".join(f"{i}//{i}" for i in range(offset, offset + len(vertices))))
            offset += len(vertices)
        (directory / (self.name + ".obj")).write_text("\n".join(lines) + "\n", encoding="ascii")


def terminal(mesh, x=10.6, y=8.0):
    origin, axis = (x, y, 0.0), (0, 0, 1)
    # One boot only at the termination. No repeated ribs on the cable span.
    mesh.lathe(origin, axis, [(3.0, 1.8), (3.2, 1.98), (3.42, 1.76),
                             (3.64, 1.9), (3.86, 1.72), (4.08, 1.82),
                             (4.35, 1.74), (4.8, 1.69)], "rubber")
    # Hexagonal compression nut and restrained bright chamfers.
    mesh.lathe(origin, axis, [(1.94, 2.32), (2.12, 2.66), (2.88, 2.66),
                             (3.10, 2.13)], "copper", sides=6)
    mesh.lathe(origin, axis, [(2.12, 2.675), (2.23, 2.675)], "copper_edge", sides=6)
    # Hollow front shroud; the contact is recessed, never a glowing button.
    mesh.lathe(origin, axis, [(0.14, 2.42), (0.2, 2.5), (1.5, 2.5),
                             (1.78, 2.25), (2.0, 2.25)], "gunmetal", inner=1.62)
    mesh.lathe(origin, axis, [(0.0, 2.25), (0.13, 2.41)], "steel", inner=1.62)
    mesh.lathe(origin, axis, [(0.39, 1.48), (0.60, 1.48)], "ceramic", inner=0.75)
    mesh.lathe(origin, axis, [(0.94, 1.55), (1.12, 1.55)], "recess")
    mesh.lathe(origin, axis, [(0.19, 0.43), (0.31, 0.58), (1.13, 0.58)],
               "copper_edge", sides=8)
    # Small front fasteners, not a decorative cage around the whole cable.
    for angle in (0, math.pi / 2, math.pi, 3 * math.pi / 2):
        location = (x + 1.91 * math.sin(angle), y + 1.91 * math.cos(angle), 0)
        mesh.lathe(location, axis, [(-0.035, 0.14), (0.04, 0.19)], "steel", sides=6)


def cut_end(mesh, x=0, z=10, y=8):
    origin, axis = (x, y, z), (1, 0, 0)
    mesh.lathe(origin, axis, [(0.0, 1.65), (0.12, 1.65)], "jacket", inner=1.32)
    mesh.lathe(origin, axis, [(0.025, 1.32), (0.15, 1.32)], "ceramic", inner=0.99)
    mesh.lathe(origin, axis, [(0.09, 0.99), (0.16, 0.99)], "recess")
    for i in range(7):
        a = (i - 1) * math.pi / 3
        dz, dy = (0.0, 0.0) if i == 0 else (0.63 * math.sin(a), 0.63 * math.cos(a))
        mesh.lathe((x, y + dy, z + dz), axis, [(0.035, 0.27), (0.15, 0.27)],
                   "copper_edge", sides=6)


def build_meshes():
    elbow = Mesh("copper_elbow")
    centers, tangents = [(0, 8, 10), (5.8, 8, 10)], [(1, 0, 0)] * 2
    for i in range(1, 9):
        angle = math.pi / 2 * (1 - i / 8)
        centers.append((5.8 + 4.8 * math.cos(angle), 8, 5.2 + 4.8 * math.sin(angle)))
        tangents.append((math.sin(angle), 0, -math.cos(angle)))
    centers.append((10.6, 8, 4.6))
    tangents.append((0, 0, -1))
    elbow.sweep(centers, tangents, 1.65)
    terminal(elbow)
    cut_end(elbow)
    plug = Mesh("copper_terminal")
    plug.sweep([(10.6, 8, 4.6), (10.6, 8, 7)], [(0, 0, 1)] * 2, 1.65)
    terminal(plug)
    section = Mesh("copper_section")
    section.sweep([(0, 8, 10), (4.8, 8, 10)], [(1, 0, 0)] * 2, 1.65)
    cut_end(section)
    return elbow, plug, section


def render(mesh, width, height, camera, fill=0.80, shadow=True):
    """Orthographic flat-shaded Z-buffer render of the exported mesh faces."""
    camera = unit(camera)
    right = unit(np.cross(camera, (0, 1, 0)))
    up = unit(np.cross(right, camera))
    matrix = np.stack((right, -up, camera))
    all_points = np.concatenate([points for points, _ in mesh.faces])
    projected = all_points @ matrix.T
    low, high = projected[:, :2].min(axis=0), projected[:, :2].max(axis=0)
    scale = min(width / (high[0] - low[0]), height / (high[1] - low[1])) * fill
    center = (low + high) / 2

    def project(points):
        p = points @ matrix.T
        p[:, :2] = (p[:, :2] - center) * scale + np.array((width / 2, height / 2))
        return p

    background = Image.new("RGB", (width, height), (236, 239, 240))
    light = unit((-0.6, 1.5, -1.1))
    if shadow:
        mask = Image.new("L", (width, height))
        draw = ImageDraw.Draw(mask)
        floor = all_points[:, 1].min() - 0.10
        for points, _ in mesh.faces:
            cast = points - (points[:, 1:2] - floor) / light[1] * light
            projected_shadow = project(cast)
            draw.polygon([tuple(p[:2]) for p in projected_shadow], fill=50)
        mask = mask.filter(ImageFilter.GaussianBlur(max(2, scale * 0.10)))
        background.paste((110, 123, 128), (0, 0, width, height), mask)
    rgb = np.array(background)
    zbuffer = np.full((height, width), -np.inf)
    silhouette = np.zeros((height, width), dtype=bool)
    half = unit(light + camera)
    for points, material in mesh.faces:
        normal = unit(np.cross(points[1] - points[0], points[2] - points[0]))
        if np.dot(normal, camera) <= 1e-8:
            continue
        color, metal = MATERIALS[material]
        brightness = 0.48 + 0.52 * max(0, np.dot(normal, light))
        specular = metal * max(0, np.dot(normal, half)) ** 22 * 145
        shaded = np.clip(np.array(color) * brightness + specular, 0, 255).astype(np.uint8)
        p = project(points)
        for i in range(1, len(p) - 1):
            a, b, c = p[[0, i, i + 1]]
            x0, y0 = np.maximum(np.floor(np.min((a[:2], b[:2], c[:2]), axis=0)), 0).astype(int)
            x1, y1 = np.minimum(np.ceil(np.max((a[:2], b[:2], c[:2]), axis=0)), (width - 1, height - 1)).astype(int)
            if x1 < x0 or y1 < y0:
                continue
            denom = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1])
            if abs(denom) < 1e-9:
                continue
            yy, xx = np.mgrid[y0:y1 + 1, x0:x1 + 1] + 0.5
            w0 = ((b[1] - c[1]) * (xx - c[0]) + (c[0] - b[0]) * (yy - c[1])) / denom
            w1 = ((c[1] - a[1]) * (xx - c[0]) + (a[0] - c[0]) * (yy - c[1])) / denom
            w2 = 1 - w0 - w1
            depth = w0 * a[2] + w1 * b[2] + w2 * c[2]
            view = zbuffer[y0:y1 + 1, x0:x1 + 1]
            valid = (np.minimum(np.minimum(w0, w1), w2) >= -1e-8) & (depth > view)
            view[valid] = depth[valid]
            rgb[y0:y1 + 1, x0:x1 + 1][valid] = shaded
            silhouette[y0:y1 + 1, x0:x1 + 1][valid] = True
    return Image.fromarray(rgb), silhouette


def make_board(meshes, directory):
    board = Image.new("RGB", (1600, 1040), "#f5f6f5")
    draw = ImageDraw.Draw(board)
    regular = "C:/Windows/Fonts/segoeui.ttf"
    bold = "C:/Windows/Fonts/segoeuib.ttf"
    title = ImageFont.truetype(bold, 30)
    heading = ImageFont.truetype(bold, 19)
    body = ImageFont.truetype(regular, 17)
    small = ImageFont.truetype(regular, 15)
    draw.text((32, 22), "ULTRATECH / COPPER CABLE", font=title, fill="#243139")
    draw.text((33, 65), "SHAPE STUDY - NOT IN-GAME  |  Original swept mesh, no rail body or status-light decoration",
              font=body, fill="#5e6b70")
    hero, _ = render(meshes[0], 950, 710, (1.2, 1.1, -1.8), fill=0.85)
    board.paste(hero, (24, 112))
    draw.text((40, 130), "01 / CONTINUOUS JACKET + SWEPT BEND", font=heading, fill="#2c3d45")
    draw.text((40, 785), "Octagonal polymer jacket. One continuous 90-degree bend.", font=body, fill="#43545c")
    macro, _ = render(meshes[1], 574, 348, (0.65, 0.8, -2.8), fill=0.70)
    board.paste(macro, (1002, 112))
    draw.text((1018, 128), "02 / RECESSED CRIMP TERMINAL", font=heading, fill="#2c3d45")
    section, _ = render(meshes[2], 574, 348, (-2.8, 1.0, -0.8), fill=0.68)
    board.paste(section, (1002, 478))
    draw.text((1018, 494), "03 / CONDUCTOR CROSS-SECTION", font=heading, fill="#2c3d45")
    draw.line((32, 849, 1568, 849), fill="#c8ced0", width=1)
    swatches = [("Polymer jacket", "jacket"), ("Strain relief", "rubber"),
                ("Crimp copper", "copper"), ("Socket shroud", "gunmetal"),
                ("Insulator", "ceramic")]
    for i, (label, material) in enumerate(swatches):
        x = 40 + i * 232
        draw.rectangle((x, 872, x + 26, 898), fill=MATERIALS[material][0])
        draw.text((x + 36, 874), label, font=body, fill="#33444c")
    icon, mask = render(meshes[0], 32, 32, (1.2, 1.1, -1.8), fill=0.88, shadow=False)
    icon.putalpha(Image.fromarray((mask * 255).astype(np.uint8)))
    icon.save(directory / "silhouette-32.png")
    board.paste(icon.resize((96, 96), Image.Resampling.NEAREST), (1440, 868),
                icon.resize((96, 96), Image.Resampling.NEAREST))
    draw.text((1256, 878), "32px silhouette", font=small, fill="#55666e")
    draw.text((1256, 902), "Geometry only", font=small, fill="#55666e")
    draw.text((40, 936), "Material follows construction: copper at the crimp/contact; rubber at the bend and cable entry.",
              font=body, fill="#43545c")
    draw.text((40, 966), "No production assets replaced. UVs, pixel textures, network junctions and Minecraft baking remain out of scope.",
              font=body, fill="#43545c")
    draw.text((40, 1002), "Studio flat shading is for inspecting form, not a promise of in-game lighting or real-world connector certification.",
              font=small, fill="#6b777c")
    board.save(directory / "copper-cable-study.png")
    hero.save(directory / "copper-elbow-closeup.png")
    macro.save(directory / "copper-terminal-closeup.png")
    section.save(directory / "copper-section-closeup.png")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, default=Path("tmp/conduit-copper-study"))
    args = parser.parse_args()
    args.output.mkdir(parents=True, exist_ok=True)
    meshes = build_meshes()
    lines = ["# Original shape-study material palette; no external assets."]
    for name, (color, metal) in MATERIALS.items():
        lines += ["newmtl " + name,
                  "Kd " + " ".join(f"{v / 255:.5f}" for v in color),
                  f"Ks {metal:.3f} {metal:.3f} {metal:.3f}", "Ns 22", ""]
    (args.output / "materials.mtl").write_text("\n".join(lines), encoding="ascii")
    metadata = {"scope": "standalone shape study, not integrated into Minecraft", "meshes": []}
    for mesh in meshes:
        mesh.export(args.output)
        points = np.concatenate([p for p, _ in mesh.faces])
        metadata["meshes"].append({"name": mesh.name, "faces": len(mesh.faces),
                                   "bounds_model_pixels": [points.min(axis=0).tolist(), points.max(axis=0).tolist()]})
    (args.output / "study.json").write_text(json.dumps(metadata, indent=2) + "\n", encoding="ascii")
    make_board(meshes, args.output)
    print(json.dumps(metadata, indent=2))
    print(str(args.output / "copper-cable-study.png"))


if __name__ == "__main__":
    main()

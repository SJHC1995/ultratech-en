#!/usr/bin/env python3
"""Draw distinct 32px shafts, motors, transmissions, magnetic cores, bearings and gear groups."""
from __future__ import annotations

import argparse
import json
from pathlib import Path

from PIL import Image, ImageDraw


OUTLINE = (8, 12, 18, 255)
STEEL = (130, 153, 170, 255)
GOLD = (225, 173, 76, 255)
CYAN = (89, 218, 255, 255)
VIOLET = (202, 114, 255, 255)
GREEN = (77, 221, 133, 255)
RED = (225, 65, 66, 255)
AMBER = (255, 189, 72, 255)


def rect(draw, box, fill):
    draw.rectangle(box, fill=fill)


def trace(draw, points, colour):
    draw.line(points, fill=colour, width=1)
    for x, y in (points[0], points[-1]):
        rect(draw, (x, y, x + 1, y + 1), colour)


def material_colour(stem):
    if any(x in stem for x in ("quantum", "spacetime")):
        return (48, 78, 184, 255), CYAN, (18, 32, 95, 255)
    if any(x in stem for x in ("nihility", "shadow")):
        return (100, 45, 154, 255), VIOLET, (42, 18, 75, 255)
    if any(x in stem for x in ("wood", "wooden")):
        return (126, 77, 35, 255), (208, 147, 77, 255), (64, 35, 14, 255)
    if any(x in stem for x in ("bronze", "brass", "alnico", "samarium", "neodymium", "gold")):
        return (169, 112, 38, 255), AMBER, (80, 44, 14, 255)
    if any(x in stem for x in ("carbon", "diamond", "silicon", "ceramic", "zirconia", "nitride", "boron")):
        return (44, 117, 111, 255), CYAN, (18, 54, 51, 255)
    if any(x in stem for x in ("tungsten", "molybdenum")):
        return (77, 91, 102, 255), (177, 200, 215, 255), (36, 45, 53, 255)
    if any(x in stem for x in ("titanium", "cobalt", "vanadium")):
        return (55, 112, 154, 255), (122, 216, 255, 255), (23, 55, 80, 255)
    return STEEL, (204, 225, 237, 255), (58, 72, 82, 255)


def gear(draw, cx, cy, colour, dark, radius=5):
    for dx, dy in ((-radius, -2), (radius - 1, -2), (-2, -radius), (-2, radius - 1), (-radius + 1, radius - 1), (radius - 1, radius - 1)):
        rect(draw, (cx + dx, cy + dy, cx + dx + 2, cy + dy + 2), OUTLINE)
    rect(draw, (cx - radius + 1, cy - radius + 1, cx + radius - 1, cy + radius - 1), OUTLINE)
    rect(draw, (cx - radius + 2, cy - radius + 2, cx + radius - 2, cy + radius - 2), colour)
    rect(draw, (cx - 1, cy - 1, cx + 1, cy + 1), dark)


def draw_shaft(draw, stem):
    body, hi, dk = material_colour(stem)
    rect(draw, (7, 12, 25, 19), OUTLINE); rect(draw, (8, 13, 24, 18), body)
    trace(draw, [(9, 14), (23, 14)], hi); trace(draw, [(9, 18), (23, 18)], dk)
    rect(draw, (5, 11, 8, 20), OUTLINE); rect(draw, (6, 12, 7, 19), hi)
    rect(draw, (24, 11, 27, 20), OUTLINE); rect(draw, (25, 12, 26, 19), hi)
    if "precision" in stem or "deep_bore" in stem or "transmission" in stem:
        for x in (11, 16, 21):
            rect(draw, (x, 12, x + 1, 19), GOLD)


def draw_motor(draw, stem):
    body, hi, dk = material_colour("singularity" if "singularity" in stem else "steel")
    size = "micro" if "micro" in stem else "small" if "small" in stem else "medium" if "medium" in stem else "large" if "large" in stem else "giant" if "giant" in stem else "singularity"
    dims = {"micro": (10, 11, 20, 21), "small": (8, 10, 22, 22), "medium": (6, 9, 24, 23), "large": (5, 8, 25, 24), "giant": (4, 7, 26, 25), "singularity": (5, 8, 25, 24)}[size]
    x0, y0, x1, y1 = dims
    rect(draw, (x0, y0, x1, y1), OUTLINE); rect(draw, (x0 + 2, y0 + 2, x1 - 2, y1 - 2), body)
    for y in range(y0 + 4, y1 - 2, 4):
        trace(draw, [(x0 + 3, y), (x1 - 3, y)], hi)
    rect(draw, (x1, (y0 + y1) // 2 - 3, x1 + 4, (y0 + y1) // 2 + 3), OUTLINE)
    rect(draw, (x1 + 1, (y0 + y1) // 2 - 1, x1 + 4, (y0 + y1) // 2 + 1), STEEL)
    if "servo" in stem:
        gear(draw, x0 + 6, y0 + 6, hi, dk, radius=3)
    else:
        trace(draw, [(x0 + 2, y1 - 4), (x0 - 1, y1 - 1)], RED)
        trace(draw, [(x0 + 4, y1 - 3), (x0 + 1, y1 + 1)], CYAN)


def draw_transmission(draw, stem):
    body, hi, dk = material_colour("steel")
    rect(draw, (5, 8, 26, 23), OUTLINE); rect(draw, (7, 10, 24, 21), body)
    if "planetary" in stem:
        gear(draw, 16, 16, hi, dk, radius=5)
        for x, y in ((10, 12), (21, 12), (10, 20), (21, 20)):
            rect(draw, (x, y, x + 1, y + 1), GOLD)
    elif "cycloidal" in stem:
        gear(draw, 12, 16, hi, dk, radius=4); gear(draw, 20, 16, GOLD, dk, radius=3)
    elif "harmonic" in stem:
        trace(draw, [(8, 13), (12, 19), (16, 13), (20, 19), (23, 13)], hi)
    elif "hydraulic" in stem:
        rect(draw, (10, 12, 20, 14), CYAN); rect(draw, (14, 15, 17, 20), CYAN)
    elif "magnetic" in stem:
        trace(draw, [(10, 13), (10, 19), (16, 19), (16, 13)], GREEN)
        trace(draw, [(22, 13), (22, 19), (17, 19), (17, 13)], RED)
    elif "dual_clutch" in stem:
        gear(draw, 12, 16, hi, dk, radius=4); gear(draw, 20, 16, hi, dk, radius=4)
    elif "cvt" in stem:
        draw.ellipse((9, 11, 15, 21), fill=hi); draw.ellipse((18, 13, 23, 19), fill=hi); trace(draw, [(14, 12), (20, 14)], GOLD); trace(draw, [(14, 20), (20, 18)], GOLD)
    elif "electric" in stem:
        rect(draw, (12, 12, 19, 19), dk); trace(draw, [(15, 12), (15, 18), (20, 18)], AMBER)
    elif "automatic" in stem:
        for x in (9, 14, 19):
            rect(draw, (x, 12, x + 2, 19), hi)
    else:  # manual
        trace(draw, [(10, 20), (16, 12), (22, 20)], hi); rect(draw, (15, 10, 17, 12), GOLD)


def draw_magnetic_core(draw, stem):
    body, hi, dk = material_colour(stem)
    rect(draw, (8, 8, 23, 23), OUTLINE); rect(draw, (10, 10, 21, 21), body)
    rect(draw, (13, 13, 18, 18), OUTLINE); rect(draw, (14, 14, 17, 17), dk)
    for y in (10, 14, 18):
        trace(draw, [(10, y), (21, y)], hi)
    if "amorphous" in stem:
        for x in (11, 15, 19):
            rect(draw, (x, 11, x + 1, 20), hi)
    elif "ferrite" in stem:
        rect(draw, (11, 11, 20, 12), RED); rect(draw, (11, 19, 20, 20), RED)
    elif "rare_earth" in stem or "neodymium" in stem or "samarium" in stem:
        rect(draw, (11, 11, 12, 20), GREEN); rect(draw, (19, 11, 20, 20), RED)


def draw_bearing(draw, stem):
    body, hi, dk = material_colour(stem)
    rect(draw, (7, 7, 24, 24), OUTLINE); rect(draw, (9, 9, 22, 22), body)
    rect(draw, (12, 12, 19, 19), OUTLINE); rect(draw, (14, 14, 17, 17), dk)
    for x, y in ((11, 10), (20, 10), (10, 16), (21, 16), (11, 21), (20, 21)):
        rect(draw, (x, y, x + 1, y + 1), hi)
    if "diamond" in stem or "boron" in stem:
        for x, y in ((10, 10), (21, 10), (10, 21), (21, 21)):
            rect(draw, (x, y, x + 1, y + 1), CYAN)


def draw_gear_group(draw, stem):
    body, hi, dk = material_colour(stem)
    gear(draw, 12, 18, body, dk, radius=5)
    gear(draw, 20, 13, hi, dk, radius=4)
    if "wet" in stem:
        rect(draw, (23, 21, 25, 24), CYAN); rect(draw, (24, 20, 24, 20), CYAN)
    elif "wood" in stem:
        trace(draw, [(9, 10), (13, 14)], GOLD)


def draw_icon(stem: str):
    image = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    if stem.endswith("_shaft"):
        draw_shaft(draw, stem)
    elif stem.endswith("_motor"):
        draw_motor(draw, stem)
    elif stem.endswith("_transmission"):
        draw_transmission(draw, stem)
    elif stem.endswith("_magnetic_core"):
        draw_magnetic_core(draw, stem)
    elif stem.endswith("_bearing"):
        draw_bearing(draw, stem)
    elif stem.endswith("_gear_group"):
        draw_gear_group(draw, stem)
    else:
        raise ValueError(f"Unsupported mechanical icon: {stem}")
    return image


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--targets-json", type=Path, required=True)
    args = parser.parse_args()
    root = args.root.resolve()
    targets = json.loads((root / args.targets_json).read_text(encoding="utf-8"))
    created = []
    for entry in targets:
        target = root / "src/main/resources/assets/ultratech/textures" / entry["texture_path"]
        target.parent.mkdir(parents=True, exist_ok=True)
        draw_icon(Path(entry["texture_path"]).stem).save(target)
        created.append(entry["resource_id"])
    print(json.dumps({"created": created}, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

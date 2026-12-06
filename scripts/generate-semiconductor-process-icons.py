#!/usr/bin/env python3
"""Draw semiconductor-process wafers, substrates and chip packages as 32px icons."""
from __future__ import annotations

import argparse
import json
from pathlib import Path

from PIL import Image, ImageDraw


OUTLINE = (8, 12, 18, 255)
STEEL = (130, 154, 173, 255)
SILICON = (96, 154, 183, 255)
SILICON_HI = (168, 229, 245, 255)
CYAN = (89, 218, 255, 255)
VIOLET = (198, 111, 255, 255)
PURPLE = (118, 53, 173, 255)
GREEN = (82, 218, 132, 255)
RED = (225, 67, 68, 255)
AMBER = (255, 190, 73, 255)
GOLD = (224, 171, 73, 255)


def rect(draw, box, fill):
    draw.rectangle(box, fill=fill)


def trace(draw, points, colour):
    draw.line(points, fill=colour, width=1)
    for x, y in (points[0], points[-1]):
        rect(draw, (x, y, x + 1, y + 1), colour)


def wafer_colours(stem: str):
    if any(x in stem for x in ("nihility",)):
        return ((62, 28, 94, 255), VIOLET, (27, 11, 44, 255))
    if any(x in stem for x in ("singularity",)):
        return ((152, 39, 125, 255), (255, 109, 220, 255), (69, 13, 56, 255))
    if any(x in stem for x in ("spacetime", "quantum", "nano")):
        return ((42, 70, 172, 255), CYAN, (16, 28, 89, 255))
    if "ultimate" in stem:
        return ((165, 117, 30, 255), (255, 219, 110, 255), (78, 47, 13, 255))
    if "carbide" in stem:
        return ((44, 125, 96, 255), GREEN, (18, 55, 43, 255))
    return (SILICON, SILICON_HI, (41, 76, 98, 255))


def wafer(draw, stem):
    body, hi, dark = wafer_colours(stem)
    points = [(10, 4), (21, 4), (26, 9), (26, 21), (21, 26), (10, 26), (5, 21), (5, 9)]
    draw.polygon(points, fill=OUTLINE)
    inner = [(11, 6), (20, 6), (24, 10), (24, 20), (20, 24), (11, 24), (7, 20), (7, 10)]
    draw.polygon(inner, fill=body)
    trace(draw, [(11, 7), (20, 7)], hi)
    if "raw_wafer_slice" in stem:
        for x, y in ((9, 12), (14, 9), (20, 15), (14, 21)):
            rect(draw, (x, y, x + 2, y + 2), STEEL)
    elif any(x in stem for x in ("ground", "atomic_flat", "ultra_flat", "polished")):
        for y in (11, 15, 19):
            trace(draw, [(9, y), (22, y)], hi)
    elif "oxide" in stem:
        for x, y in ((10, 10), (20, 10), (10, 20), (20, 20)):
            rect(draw, (x, y, x + 2, y + 2), CYAN)
    elif "doped" in stem:
        for x, y in ((11, 11), (18, 11), (14, 17), (21, 19), (10, 20)):
            rect(draw, (x, y, x + 1, y + 1), GREEN if "silicon" in stem else VIOLET)
    elif any(x in stem for x in ("etched", "patterned", "photolithographic", "microstructured")):
        for x in (10, 14, 18, 22):
            trace(draw, [(x, 10), (x, 20)], hi)
        for y in (12, 16, 20):
            trace(draw, [(9, y), (22, y)], hi)
    elif "metallized" in stem:
        for x, y in ((10, 10), (17, 10), (10, 18), (17, 18)):
            rect(draw, (x, y, x + 3, y + 3), GOLD)
    elif "quantum_well" in stem:
        rect(draw, (11, 11, 20, 20), dark); rect(draw, (13, 13, 18, 18), hi); rect(draw, (15, 15, 16, 16), OUTLINE)
    elif "activated" in stem or "tested" in stem:
        rect(draw, (13, 13, 18, 18), OUTLINE); rect(draw, (15, 15, 16, 16), GREEN)
    elif "blank" in stem:
        rect(draw, (14, 14, 17, 17), hi)
    elif "silicon_wafer" in stem:
        trace(draw, [(9, 15), (22, 15)], hi); trace(draw, [(15, 9), (15, 22)], hi)


def substrate(draw, stem):
    colour = GREEN if "botanic" in stem else RED if "hematic" in stem else AMBER if "draconic" in stem else CYAN if any(x in stem for x in ("laser", "nano", "epitaxy", "quantum")) else STEEL
    rect(draw, (5, 9, 26, 22), OUTLINE); rect(draw, (7, 11, 24, 20), (49, 64, 75, 255))
    rect(draw, (8, 12, 23, 13), colour)
    if "botanic" in stem:
        for x, y in ((11, 16), (17, 15), (20, 18)):
            draw.polygon([(x, y), (x + 3, y - 2), (x + 4, y + 1), (x + 1, y + 3)], fill=GREEN)
    elif "hematic" in stem:
        draw.polygon([(16, 14), (19, 18), (16, 21), (13, 18)], fill=RED)
    elif "draconic" in stem:
        for x, y in ((11, 16), (16, 14), (20, 18)):
            draw.polygon([(x, y), (x + 2, y - 3), (x + 4, y), (x + 2, y + 3)], fill=AMBER)
    elif "carbon" in stem:
        for x, y in ((10, 15), (14, 18), (19, 15), (21, 19)):
            rect(draw, (x, y, x + 2, y + 1), (25, 30, 34, 255))
    else:
        for x in (10, 14, 18, 22):
            trace(draw, [(x, 15), (x, 19)], colour)


def chip(draw, stem):
    body = (34, 39, 51, 255)
    rect(draw, (8, 8, 23, 23), OUTLINE); rect(draw, (10, 10, 21, 21), body)
    if "independent_packaged" in stem or stem == "packaged_chip":
        for x in (6, 9, 22, 25):
            rect(draw, (x, 11, x + 1, 12), GOLD); rect(draw, (x, 17, x + 1, 18), GOLD)
        rect(draw, (13, 13, 18, 18), STEEL)
    elif "silicon_chip_die" in stem:
        rect(draw, (11, 11, 20, 20), SILICON); rect(draw, (13, 13, 18, 18), SILICON_HI)
    else:
        rect(draw, (11, 11, 20, 20), CYAN)
        for x in (12, 16, 20):
            for y in (12, 16, 20):
                rect(draw, (x, y, x + 1, y + 1), GOLD)


def draw_icon(stem: str):
    image = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    if "substrate" in stem:
        substrate(draw, stem)
    elif "chip" in stem and "wafer" not in stem:
        chip(draw, stem)
    else:
        wafer(draw, stem)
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

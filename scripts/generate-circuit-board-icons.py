#!/usr/bin/env python3
"""Draw readable, text-free circuit boards and endgame circuit icons at 32px."""
from __future__ import annotations

import argparse
import json
from pathlib import Path

from PIL import Image, ImageDraw


OUTLINE = (8, 12, 18, 255)
GOLD = (224, 170, 76, 255)
STEEL = (127, 153, 171, 255)
PAL = {
    "basic": ((40, 121, 92, 255), (113, 242, 185, 255), (18, 52, 42, 255)),
    "reinforced": ((159, 101, 35, 255), (255, 194, 95, 255), (77, 42, 16, 255)),
    "advanced": ((39, 113, 169, 255), (95, 216, 255, 255), (16, 45, 78, 255)),
    "elite": ((115, 64, 176, 255), (224, 147, 255, 255), (53, 25, 87, 255)),
    "nihility": ((70, 31, 105, 255), (197, 98, 255, 255), (27, 12, 44, 255)),
    "singularity": ((157, 42, 128, 255), (255, 111, 222, 255), (71, 14, 57, 255)),
    "spacetime": ((37, 72, 169, 255), (88, 181, 255, 255), (15, 30, 87, 255)),
    "ultimate": ((165, 118, 32, 255), (255, 219, 111, 255), (79, 48, 13, 255)),
}


def rect(draw, box, fill):
    draw.rectangle(box, fill=fill)


def board(draw, palette, *, width=22, height=18, x=5, y=7):
    body, bright, dark = palette
    rect(draw, (x, y, x + width, y + height), OUTLINE)
    rect(draw, (x + 1, y + 1, x + width - 1, y + height - 1), body)
    rect(draw, (x + 2, y + 2, x + width - 2, y + 2), bright)
    rect(draw, (x + 2, y + height - 2, x + width - 2, y + height - 2), dark)
    for px in range(x + 3, x + width - 1, 4):
        rect(draw, (px, y + height + 1, px + 1, y + height + 2), GOLD)
    return body, bright, dark


def trace(draw, points, color):
    draw.line(points, fill=color, width=1)
    for x, y in (points[0], points[-1]):
        rect(draw, (x, y, x + 1, y + 1), color)


def standard_circuit(draw, level):
    palette = PAL[level]
    body, hi, dk = board(draw, palette, width=20, height=17, x=6, y=7)
    rect(draw, (12, 12, 19, 18), OUTLINE); rect(draw, (13, 13, 18, 17), dk)
    trace(draw, [(8, 10), (12, 10), (12, 13)], hi)
    trace(draw, [(23, 11), (20, 11), (20, 15)], hi)
    trace(draw, [(8, 20), (11, 20), (11, 17)], hi)
    for x, y in ((9, 14), (22, 18), (17, 9)):
        rect(draw, (x, y, x + 1, y + 1), GOLD)


def machine_board(draw, level):
    body, hi, dk = board(draw, PAL[level], width=24, height=16, x=4, y=8)
    rect(draw, (12, 11, 19, 19), OUTLINE); rect(draw, (13, 12, 18, 18), dk)
    for y in (11, 14, 17):
        trace(draw, [(6, y), (11, y), (11, y + 1)], hi)
        trace(draw, [(25, y), (20, y), (20, y + 1)], hi)
    for x in range(7, 26, 4):
        rect(draw, (x, 21, x + 1, 22), GOLD)


def endgame_board(draw, kind):
    palette_key = {"cosmic": "spacetime", "nihility": "nihility", "quantum": "advanced", "spacetime": "spacetime"}[kind]
    body, hi, dk = board(draw, PAL[palette_key], width=22, height=20, x=5, y=6)
    if kind == "cosmic":
        for x, y in ((10, 11), (20, 11), (15, 20), (10, 22), (20, 22)):
            rect(draw, (x, y, x + 2, y + 2), hi)
        trace(draw, [(11, 12), (16, 16), (21, 12)], GOLD)
        trace(draw, [(11, 23), (16, 16), (21, 23)], hi)
    elif kind == "nihility":
        rect(draw, (12, 12, 19, 20), OUTLINE); rect(draw, (14, 14, 17, 18), (12, 5, 22, 255))
        for x, y in ((9, 10), (21, 10), (9, 22), (21, 22)):
            rect(draw, (x, y, x + 1, y + 1), hi)
        trace(draw, [(10, 11), (13, 14)], hi); trace(draw, [(21, 11), (18, 14)], hi)
    elif kind == "quantum":
        rect(draw, (12, 12, 19, 20), OUTLINE); rect(draw, (14, 14, 17, 18), hi)
        for x, y in ((10, 10), (21, 10), (10, 22), (21, 22)):
            rect(draw, (x, y, x + 2, y + 2), GOLD)
        trace(draw, [(11, 11), (14, 14)], hi); trace(draw, [(20, 11), (17, 14)], hi)
        trace(draw, [(11, 23), (14, 18)], hi); trace(draw, [(20, 23), (17, 18)], hi)
    else:
        rect(draw, (13, 10, 18, 23), OUTLINE)
        rect(draw, (14, 11, 17, 16), hi); rect(draw, (14, 18, 17, 22), GOLD)
        trace(draw, [(8, 12), (13, 14)], hi); trace(draw, [(23, 12), (18, 14)], hi)
        trace(draw, [(8, 22), (13, 20)], hi); trace(draw, [(23, 22), (18, 20)], hi)


def unique_quantum_readout(draw):
    body, hi, dk = board(draw, PAL["advanced"], width=20, height=18, x=6, y=7)
    rect(draw, (12, 12, 19, 19), OUTLINE); rect(draw, (14, 14, 17, 17), hi)
    for xy in ((10, 10), (20, 10), (10, 21), (20, 21)):
        rect(draw, (*xy, xy[0] + 1, xy[1] + 1), GOLD)
    trace(draw, [(11, 11), (14, 14)], hi); trace(draw, [(20, 11), (17, 14)], hi)


def unique_triple_domain(draw):
    body, hi, dk = board(draw, PAL["elite"], width=22, height=18, x=5, y=7)
    nodes = [((10, 12), (79, 219, 255, 255)), ((20, 12), (255, 129, 222, 255)), ((15, 20), (255, 211, 91, 255))]
    for (x, y), colour in nodes:
        rect(draw, (x - 2, y - 2, x + 2, y + 2), OUTLINE)
        rect(draw, (x - 1, y - 1, x + 1, y + 1), colour)
    trace(draw, [(12, 13), (15, 18)], hi); trace(draw, [(18, 13), (15, 18)], hi); trace(draw, [(12, 12), (18, 12)], hi)


def draw_icon(stem: str) -> Image.Image:
    image = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    if stem in {"basic_circuit", "advanced_circuit"}:
        standard_circuit(draw, stem.removesuffix("_circuit"))
    elif stem.endswith("_machine_circuit_board"):
        tier = stem.removesuffix("_machine_circuit_board")
        machine_board(draw, tier)
    elif stem.startswith("endgame_") and stem.endswith("_circuit_board"):
        endgame_board(draw, stem.removeprefix("endgame_").removesuffix("_circuit_board"))
    elif stem == "quantum_readout_circuit":
        unique_quantum_readout(draw)
    elif stem == "triple_domain_circuit":
        unique_triple_domain(draw)
    else:
        raise ValueError(f"Unsupported circuit icon: {stem}")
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

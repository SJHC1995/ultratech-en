#!/usr/bin/env python3
"""Draw text-free research fragments, data cartridges and terminal modules."""
from __future__ import annotations

import argparse
import json
import re
from pathlib import Path

from PIL import Image, ImageDraw


OUTLINE = (8, 12, 18, 255)
STEEL = (122, 149, 169, 255)
GOLD = (225, 172, 74, 255)
RED = (226, 66, 67, 255)
GREEN = (76, 222, 137, 255)
CYAN = (88, 217, 255, 255)
VIOLET = (201, 114, 255, 255)


def rect(draw, box, fill):
    draw.rectangle(box, fill=fill)


def stage_colour(stage: int):
    if stage <= 4:
        return (170, 112, 42, 255), (255, 201, 103, 255), (80, 45, 15, 255)
    if stage <= 8:
        return (43, 129, 95, 255), (105, 238, 180, 255), (18, 58, 43, 255)
    if stage <= 12:
        return (39, 109, 166, 255), CYAN, (15, 43, 76, 255)
    if stage <= 16:
        return (112, 64, 174, 255), VIOLET, (50, 26, 86, 255)
    if stage <= 20:
        return (151, 41, 125, 255), (255, 108, 220, 255), (68, 14, 56, 255)
    if stage <= 24:
        return (40, 67, 166, 255), (87, 179, 255, 255), (16, 27, 87, 255)
    if stage <= 27:
        return (67, 29, 102, 255), VIOLET, (27, 11, 44, 255)
    return (165, 118, 31, 255), (255, 220, 111, 255), (78, 47, 13, 255)


def trace(draw, points, colour):
    draw.line(points, fill=colour, width=1)
    for x, y in (points[0], points[-1]):
        rect(draw, (x, y, x + 1, y + 1), colour)


def data_card(draw, stage: int, *, fragment=False):
    body, hi, dk = stage_colour(stage)
    x, y, w, h = (7, 8, 18, 16) if not fragment else (9, 10, 13, 12)
    rect(draw, (x, y, x + w, y + h), OUTLINE)
    rect(draw, (x + 1, y + 1, x + w - 1, y + h - 1), body)
    rect(draw, (x + 2, y + 2, x + w - 2, y + 2), hi)
    if not fragment:
        rect(draw, (x + w - 3, y + 3, x + w - 2, y + h - 3), dk)
        for row in range(3):
            yy = y + 6 + row * 3
            trace(draw, [(x + 3, yy), (x + 6 + ((stage + row) % 5), yy)], hi)
        for node in range(3 + stage % 3):
            nx = x + 3 + (node * 4) % (w - 5)
            ny = y + 5 + ((node * 3 + stage) % (h - 6))
            rect(draw, (nx, ny, nx + 1, ny + 1), GOLD)
    else:
        draw.polygon([(x + 2, y + 2), (x + w - 3, y + 2), (x + w - 4, y + h - 3), (x + 3, y + h - 2)], fill=hi)
        trace(draw, [(x + 3, y + 7), (x + w - 5, y + 7)], body)


def book_fragment(draw, stage: int, piece: int):
    body, hi, dk = stage_colour(stage)
    # Each piece removes a different corner/edge from the same archival-page language.
    shapes = {
        1: [(9, 6), (22, 6), (24, 9), (24, 24), (8, 24), (8, 10)],
        2: [(8, 7), (20, 7), (24, 11), (24, 24), (9, 24), (8, 18)],
        3: [(9, 6), (24, 6), (24, 20), (20, 24), (8, 24), (8, 10)],
        4: [(8, 8), (22, 6), (24, 10), (24, 24), (8, 22)],
        5: [(8, 6), (24, 8), (22, 24), (8, 24)],
        6: [(8, 6), (24, 6), (24, 22), (20, 24), (8, 20)],
        7: [(10, 6), (24, 8), (24, 24), (8, 24), (8, 11)],
        8: [(8, 6), (22, 6), (24, 10), (22, 24), (8, 24)],
    }
    polygon = shapes[piece]
    draw.polygon(polygon, fill=OUTLINE)
    inset = [(x + (1 if x < 16 else -1), y + (1 if y < 16 else -1)) for x, y in polygon]
    draw.polygon(inset, fill=body)
    for y in (11, 15, 19):
        trace(draw, [(11, y), (20, y)], hi)
    rect(draw, (14, 8, 18, 10), GOLD)
    rect(draw, (15, 21, 17, 22), dk)


def module(draw, stem):
    if stem == "creative_research_unlocker":
        body, hi, dk = (62, 77, 90, 255), (255, 255, 255, 255), (31, 38, 45, 255)
    else:
        tier = stem.removesuffix("_research_terminal_upgrade_module")
        mapping = {"advanced": 10, "elite": 14, "cosmic": 22, "nihility": 25, "singularity": 19, "spacetime": 24, "ultimate": 30}
        body, hi, dk = stage_colour(mapping[tier])
    rect(draw, (9, 5, 22, 27), OUTLINE)
    rect(draw, (11, 7, 20, 25), body)
    for y in (9, 14, 19):
        rect(draw, (13, y, 18, y + 2), dk)
        rect(draw, (14, y, 17, y), hi)
    for y in (8, 13, 18, 23):
        rect(draw, (8, y, 9, y + 1), GOLD); rect(draw, (22, y, 23, y + 1), GOLD)


def special_chip(draw, stem):
    colour = RED if "purge" in stem else GREEN
    rect(draw, (8, 8, 23, 23), OUTLINE); rect(draw, (10, 10, 21, 21), (45, 55, 64, 255))
    if "purge" in stem:
        trace(draw, [(12, 12), (19, 19)], colour); trace(draw, [(19, 12), (12, 19)], colour)
    else:
        for x, y in ((12, 13), (19, 13), (15, 19)):
            rect(draw, (x, y, x + 2, y + 2), colour)
        trace(draw, [(13, 15), (16, 20), (20, 15)], colour)
    for x in (11, 15, 19):
        rect(draw, (x, 6, x + 1, 8), GOLD); rect(draw, (x, 24, x + 1, 26), GOLD)


BOOK_RE = re.compile(r"knowledge_book_fragment_stage_(\d)(?:_piece_(\d))?$")
DATA_RE = re.compile(r"research_data_stage_(\d+)$")


def draw_icon(stem: str):
    image = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    book = BOOK_RE.fullmatch(stem)
    data = DATA_RE.fullmatch(stem)
    if book:
        book_fragment(draw, int(book.group(1)), int(book.group(2) or 1))
    elif data:
        data_card(draw, int(data.group(1)))
    elif stem == "research_data_fragment":
        data_card(draw, 4, fragment=True)
    elif stem.endswith("_research_terminal_upgrade_module") or stem == "creative_research_unlocker":
        module(draw, stem)
    elif stem in {"research_purge_chip", "research_share_chip"}:
        special_chip(draw, stem)
    else:
        raise ValueError(f"Unsupported research icon: {stem}")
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

#!/usr/bin/env python3
"""Draw readable 32px industrial sensors, meters, scanners and detectors."""
from __future__ import annotations

import argparse
import json
from pathlib import Path

from PIL import Image, ImageDraw


OUTLINE = (8, 12, 18, 255)
STEEL = (122, 149, 169, 255)
GOLD = (225, 172, 74, 255)
RED = (224, 62, 63, 255)
GREEN = (72, 226, 135, 255)
CYAN = (89, 218, 255, 255)
VIOLET = (203, 118, 255, 255)
BLUE = (77, 132, 255, 255)
AMBER = (255, 191, 70, 255)


def rect(draw, box, fill):
    draw.rectangle(box, fill=fill)


def panel(draw, colour=STEEL, *, x=6, y=6, w=20, h=20):
    rect(draw, (x, y, x + w, y + h), OUTLINE)
    rect(draw, (x + 1, y + 1, x + w - 1, y + h - 1), colour)
    rect(draw, (x + 2, y + 2, x + w - 2, y + 2), (min(255, colour[0] + 45), min(255, colour[1] + 45), min(255, colour[2] + 45), 255))


def trace(draw, points, colour):
    draw.line(points, fill=colour, width=1)
    for x, y in (points[0], points[-1]):
        rect(draw, (x, y, x + 1, y + 1), colour)


def tier_colour(stem: str):
    if any(x in stem for x in ("cosmic", "spacetime")):
        return BLUE
    if "quantum" in stem or "squid" in stem:
        return VIOLET
    if any(x in stem for x in ("precision", "fiber_optic", "infrared", "spectral", "full_spectrum", "enhanced")):
        return CYAN
    return GREEN


def draw_redstone(draw, stem):
    c = RED if "analog" in stem else VIOLET if "neural" in stem else CYAN if "digital" in stem else AMBER
    panel(draw, (46, 55, 66, 255))
    if "analog" in stem:
        rect(draw, (10, 19, 22, 20), STEEL); trace(draw, [(16, 19), (20, 12)], c)
    elif "digital" in stem:
        for x in (10, 15, 20):
            for y in (11, 16):
                rect(draw, (x, y, x + 2, y + 2), c)
    elif "logic" in stem:
        rect(draw, (10, 12, 21, 20), OUTLINE); rect(draw, (11, 13, 20, 19), c)
        trace(draw, [(9, 15), (11, 15)], STEEL); trace(draw, [(20, 17), (23, 17)], STEEL)
    elif "neural" in stem:
        for x, y in ((11, 12), (20, 12), (15, 18), (11, 22), (20, 22)):
            rect(draw, (x, y, x + 2, y + 2), c)
        for a, b in [((12, 13), (16, 19)), ((21, 13), (16, 19)), ((12, 23), (16, 19)), ((21, 23), (16, 19))]:
            trace(draw, [a, b], c)
    else:
        rect(draw, (11, 11, 21, 22), OUTLINE); rect(draw, (13, 13, 19, 20), c)
        for x in (10, 22):
            rect(draw, (x, 14, x + 1, 16), GOLD); rect(draw, (x, 19, x + 1, 21), GOLD)


def draw_light(draw, stem):
    c = tier_colour(stem)
    panel(draw, (35, 54, 68, 255))
    rect(draw, (12, 12, 20, 20), OUTLINE); rect(draw, (14, 14, 18, 18), c)
    if "full_spectrum" in stem or "spectral" in stem:
        for idx, colour in enumerate((RED, AMBER, GREEN, CYAN, BLUE)):
            rect(draw, (8 + idx * 3, 9, 9 + idx * 3, 11), colour)
    elif "quantum" in stem:
        for x, y in ((10, 10), (20, 10), (10, 21), (20, 21)):
            rect(draw, (x, y, x + 1, y + 1), VIOLET)
        trace(draw, [(11, 11), (15, 15), (20, 11)], c)
    else:
        for x, y in ((16, 8), (16, 23), (8, 16), (23, 16)):
            trace(draw, [(16, 16), (x, y)], c)


def draw_pressure(draw, stem):
    c = tier_colour(stem)
    panel(draw, (47, 62, 75, 255))
    rect(draw, (10, 10, 22, 22), OUTLINE); rect(draw, (12, 12, 20, 20), c)
    rect(draw, (14, 14, 18, 18), (28, 35, 44, 255))
    for x, y in ((15, 8), (8, 15), (23, 15), (15, 23)):
        rect(draw, (x, y, x + 1, y + 1), GOLD)
    if "capacitive" in stem:
        rect(draw, (13, 14, 14, 18), STEEL); rect(draw, (19, 14, 20, 18), STEEL)
    elif "fiber_optic" in stem:
        trace(draw, [(9, 10), (13, 13)], CYAN); trace(draw, [(23, 22), (19, 19)], CYAN)


def draw_temperature(draw, stem):
    c = tier_colour(stem)
    panel(draw, (44, 59, 72, 255))
    rect(draw, (14, 9, 18, 20), OUTLINE); rect(draw, (15, 10, 17, 19), c)
    rect(draw, (12, 19, 20, 24), OUTLINE); rect(draw, (14, 20, 18, 23), c)
    if "infrared" in stem:
        for y in (10, 14, 18):
            trace(draw, [(8, y), (12, y)], RED)
    elif "cryogenic" in stem:
        for x, y in ((10, 12), (22, 12), (10, 21), (22, 21)):
            rect(draw, (x, y, x + 1, y + 1), CYAN)
    elif "spacetime" in stem:
        trace(draw, [(9, 10), (22, 22)], BLUE); trace(draw, [(22, 10), (9, 22)], VIOLET)


def draw_acceleration(draw, stem):
    c = tier_colour(stem)
    panel(draw, (47, 62, 76, 255))
    rect(draw, (13, 12, 19, 21), OUTLINE); rect(draw, (14, 13, 18, 20), c)
    trace(draw, [(16, 22), (16, 9)], c)
    draw.polygon([(16, 8), (13, 12), (19, 12)], fill=c)
    if "piezoelectric" in stem:
        for x in (9, 12, 20, 23):
            rect(draw, (x, 18, x + 1, 20), GOLD)
    elif "mems" in stem:
        for y in (10, 14, 18):
            trace(draw, [(9, y), (12, y)], STEEL)
    elif "quantum" in stem:
        rect(draw, (9, 9, 11, 11), VIOLET); rect(draw, (21, 21, 23, 23), VIOLET)


def draw_magnetic(draw, stem):
    c = tier_colour(stem)
    panel(draw, (44, 56, 68, 255))
    trace(draw, [(11, 11), (11, 21), (21, 21), (21, 11)], c)
    rect(draw, (13, 13, 19, 19), OUTLINE)
    if "hall" in stem:
        rect(draw, (14, 14, 18, 18), AMBER)
    elif "fluxgate" in stem:
        rect(draw, (15, 14, 17, 18), c)
    elif "magnetoresistive" in stem:
        for x in (14, 17):
            rect(draw, (x, 14, x, 18), c)
    elif "squid" in stem:
        rect(draw, (14, 14, 18, 18), VIOLET)
        for x, y in ((11, 11), (21, 11), (11, 21), (21, 21)):
            rect(draw, (x, y, x + 1, y + 1), VIOLET)


def draw_radiation(draw, stem):
    c = tier_colour(stem)
    panel(draw, (46, 53, 63, 255))
    rect(draw, (14, 14, 18, 18), OUTLINE); rect(draw, (15, 15, 17, 17), c)
    for poly in (
        [(16, 13), (12, 9), (15, 9)], [(19, 16), (23, 12), (23, 16)], [(16, 19), (12, 23), (16, 23)],
    ):
        draw.polygon(poly, fill=c)
    if "geiger" in stem:
        for x in (8, 10, 22, 24):
            rect(draw, (x, 10, x, 22), STEEL)
    elif "scintillation" in stem:
        for x, y in ((9, 9), (22, 9), (9, 22), (22, 22)):
            rect(draw, (x, y, x + 1, y + 1), AMBER)


def draw_fluid(draw, stem):
    c = tier_colour(stem)
    panel(draw, (42, 61, 72, 255))
    trace(draw, [(8, 16), (12, 16), (14, 12), (18, 20), (20, 16), (24, 16)], STEEL)
    if "level" in stem:
        rect(draw, (13, 11, 19, 21), OUTLINE); rect(draw, (14, 16, 18, 20), c)
    elif "density" in stem or "viscosity" in stem:
        rect(draw, (14, 12, 18, 20), c)
        if "viscosity" in stem:
            trace(draw, [(12, 11), (14, 13), (12, 15), (14, 17)], AMBER)
    elif "flow" in stem or "water" in stem or "cryogenic" in stem:
        draw.polygon([(15, 11), (20, 16), (15, 21), (11, 16)], fill=c)
    else:
        rect(draw, (14, 13, 18, 19), VIOLET)


def draw_scanner(draw, stem):
    tier = int(stem.rsplit("_", 1)[-1]) if "archaeological_scanner" in stem else 3
    c = (GREEN, CYAN, BLUE, VIOLET, AMBER)[max(0, min(4, tier - 1))]
    panel(draw, (43, 57, 68, 255), x=7, y=5, w=18, h=22)
    rect(draw, (10, 9, 22, 17), OUTLINE); rect(draw, (12, 11, 20, 15), c)
    trace(draw, [(11, 21), (16, 18), (21, 21)], c)
    for y in (20, 23):
        rect(draw, (12, y, 20, y), STEEL)


def draw_other(draw, stem):
    if stem == "single_photon_detector":
        panel(draw, (38, 49, 63, 255)); rect(draw, (14, 12, 18, 20), OUTLINE); rect(draw, (15, 13, 17, 19), AMBER)
        for x, y in ((9, 10), (22, 10), (9, 22), (22, 22)):
            rect(draw, (x, y, x + 1, y + 1), CYAN)
    elif stem == "geological_prospector":
        panel(draw, (61, 56, 44, 255)); trace(draw, [(9, 21), (14, 15), (19, 18), (24, 10)], AMBER)
        rect(draw, (11, 11, 15, 15), STEEL); rect(draw, (18, 19, 22, 22), GREEN)
    else:  # quantum_sensor
        panel(draw, (44, 39, 77, 255)); rect(draw, (12, 12, 20, 20), OUTLINE); rect(draw, (14, 14, 18, 18), VIOLET)
        for x, y in ((10, 10), (21, 10), (10, 21), (21, 21)):
            rect(draw, (x, y, x + 1, y + 1), CYAN)


def draw_icon(stem: str) -> Image.Image:
    image = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    if "archaeological_scanner" in stem:
        draw_scanner(draw, stem)
    elif "redstone_sensor" in stem:
        draw_redstone(draw, stem)
    elif "light_sensor" in stem:
        draw_light(draw, stem)
    elif "pressure_sensor" in stem:
        draw_pressure(draw, stem)
    elif "temperature_sensor" in stem:
        draw_temperature(draw, stem)
    elif "acceleration_sensor" in stem:
        draw_acceleration(draw, stem)
    elif "magnetic_field_sensor" in stem or stem == "squid_sensor":
        draw_magnetic(draw, stem)
    elif "radiation_sensor" in stem:
        draw_radiation(draw, stem)
    elif "fluid_sensor" in stem or "flow_meter" in stem or "water_flow_sensor" in stem:
        draw_fluid(draw, stem)
    else:
        draw_other(draw, stem)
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

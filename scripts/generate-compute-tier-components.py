#!/usr/bin/env python3
"""Draw distinct 32px compute components for the four industrial compute tiers."""
from __future__ import annotations

import argparse
import json
from pathlib import Path

from PIL import Image, ImageDraw


PALETTES = {
    "basic": {"body": (46, 122, 98, 255), "bright": (119, 241, 193, 255), "dark": (20, 57, 49, 255)},
    "advanced": {"body": (39, 116, 169, 255), "bright": (99, 219, 255, 255), "dark": (18, 48, 79, 255)},
    "elite": {"body": (118, 67, 178, 255), "bright": (225, 151, 255, 255), "dark": (55, 27, 89, 255)},
    "cosmic": {"body": (43, 59, 164, 255), "bright": (90, 178, 255, 255), "dark": (20, 28, 92, 255)},
}
OUTLINE = (9, 13, 20, 255)
STEEL = (134, 157, 176, 255)
GOLD = (225, 173, 76, 255)

FORMS = (
    "compute_storage",
    "crypto",
    "cpu",
    "gpu",
    "nic",
    "npu",
    "qpu",
    "ram",
    "tcp",
    "ucc",
)


def parse(stem: str) -> tuple[str, str]:
    for form in FORMS:
        suffix = f"_{form}"
        if stem.endswith(suffix):
            return stem[: -len(suffix)], form
    raise ValueError(f"Not a compute component: {stem}")


def rect(draw: ImageDraw.ImageDraw, xy: tuple[int, int, int, int], fill: tuple[int, int, int, int]) -> None:
    draw.rectangle(xy, fill=fill)


def outline_rect(draw: ImageDraw.ImageDraw, xy: tuple[int, int, int, int], body, bright, dark) -> None:
    rect(draw, xy, OUTLINE)
    x0, y0, x1, y1 = xy
    rect(draw, (x0 + 1, y0 + 1, x1 - 1, y1 - 1), body)
    if x1 - x0 < 5 or y1 - y0 < 5:
        return
    rect(draw, (x0 + 2, y0 + 2, x1 - 2, y0 + 2), bright)
    rect(draw, (x0 + 2, y1 - 2, x1 - 2, y1 - 2), dark)


def trace(draw: ImageDraw.ImageDraw, points: list[tuple[int, int]], colour) -> None:
    draw.line(points, fill=colour, width=1)
    for x, y in (points[0], points[-1]):
        rect(draw, (x, y, x + 1, y + 1), colour)


def draw_cpu(draw, palette):
    b, hi, dk = palette["body"], palette["bright"], palette["dark"]
    outline_rect(draw, (8, 8, 23, 23), b, hi, dk)
    outline_rect(draw, (11, 11, 20, 20), dk, hi, b)
    for offset in (10, 14, 18, 22):
        rect(draw, (offset, 5, offset + 1, 7), GOLD); rect(draw, (offset, 24, offset + 1, 26), GOLD)
        rect(draw, (5, offset, 7, offset + 1), GOLD); rect(draw, (24, offset, 26, offset + 1), GOLD)
    trace(draw, [(12, 15), (16, 15), (16, 12)], hi)
    trace(draw, [(19, 16), (17, 16), (17, 20)], hi)


def draw_gpu(draw, palette):
    b, hi, dk = palette["body"], palette["bright"], palette["dark"]
    outline_rect(draw, (3, 9, 27, 22), b, hi, dk)
    outline_rect(draw, (11, 11, 19, 19), dk, hi, b)
    for x in range(5, 10, 2):
        rect(draw, (x, 11, x, 19), STEEL)
    for x in range(21, 26, 2):
        rect(draw, (x, 11, x, 19), STEEL)
    for x in range(6, 26, 3):
        rect(draw, (x, 23, x + 1, 24), GOLD)
    trace(draw, [(5, 20), (9, 20), (9, 17), (11, 17)], hi)


def draw_npu(draw, palette):
    b, hi, dk = palette["body"], palette["bright"], palette["dark"]
    draw.polygon([(16, 6), (24, 11), (24, 20), (16, 26), (8, 20), (8, 11)], fill=OUTLINE)
    draw.polygon([(16, 8), (22, 12), (22, 19), (16, 24), (10, 19), (10, 12)], fill=b)
    for x, y in ((16, 12), (12, 16), (20, 16), (16, 20)):
        rect(draw, (x - 1, y - 1, x + 1, y + 1), hi)
    for a, z in [((16, 12), (12, 16)), ((16, 12), (20, 16)), ((12, 16), (16, 20)), ((20, 16), (16, 20))]:
        trace(draw, [a, z], dk)
    for x in (10, 14, 18, 22):
        rect(draw, (x, 4, x + 1, 6), GOLD)


def draw_ram(draw, palette):
    b, hi, dk = palette["body"], palette["bright"], palette["dark"]
    outline_rect(draw, (3, 10, 28, 21), b, hi, dk)
    for x in (6, 11, 16, 21):
        outline_rect(draw, (x, 12, x + 3, 18), dk, hi, b)
    for x in range(5, 28, 3):
        rect(draw, (x, 22, x + 1, 24), GOLD)
    trace(draw, [(5, 19), (8, 19), (8, 16)], hi)


def draw_nic(draw, palette):
    b, hi, dk = palette["body"], palette["bright"], palette["dark"]
    outline_rect(draw, (4, 9, 25, 22), b, hi, dk)
    outline_rect(draw, (25, 12, 29, 19), STEEL, hi, dk)
    outline_rect(draw, (7, 12, 13, 18), dk, hi, b)
    trace(draw, [(13, 15), (18, 15), (18, 11), (23, 11)], hi)
    trace(draw, [(13, 16), (18, 16), (18, 20), (23, 20)], hi)
    for x in range(6, 22, 3):
        rect(draw, (x, 23, x + 1, 24), GOLD)


def draw_crypto(draw, palette):
    b, hi, dk = palette["body"], palette["bright"], palette["dark"]
    outline_rect(draw, (8, 7, 23, 24), b, hi, dk)
    rect(draw, (12, 14, 19, 21), dk)
    rect(draw, (14, 11, 17, 14), hi)
    rect(draw, (15, 16, 16, 20), hi)
    for x in (10, 14, 18, 22):
        rect(draw, (x, 4, x + 1, 6), GOLD); rect(draw, (x, 25, x + 1, 27), GOLD)


def draw_qpu(draw, palette):
    b, hi, dk = palette["body"], palette["bright"], palette["dark"]
    outline_rect(draw, (7, 7, 24, 24), b, hi, dk)
    for xy in ((13, 10, 18, 11), (10, 13, 11, 18), (20, 13, 21, 18), (13, 20, 18, 21)):
        rect(draw, xy, hi)
    rect(draw, (12, 12, 19, 19), dk)
    rect(draw, (14, 14, 17, 17), hi)
    for x, y in ((8, 8), (22, 8), (8, 22), (22, 22)):
        rect(draw, (x, y, x + 1, y + 1), GOLD)


def draw_tcp(draw, palette):
    b, hi, dk = palette["body"], palette["bright"], palette["dark"]
    outline_rect(draw, (6, 8, 25, 23), b, hi, dk)
    outline_rect(draw, (13, 13, 18, 18), dk, hi, b)
    for x, y in ((8, 10), (21, 10), (8, 20), (21, 20)):
        rect(draw, (x, y, x + 2, y + 2), STEEL)
    for line in [[(10, 11), (13, 14)], [(21, 11), (18, 14)], [(10, 21), (13, 18)], [(21, 21), (18, 18)]]:
        trace(draw, line, hi)


def draw_ucc(draw, palette):
    b, hi, dk = palette["body"], palette["bright"], palette["dark"]
    rect(draw, (13, 5, 18, 26), OUTLINE); rect(draw, (5, 13, 26, 18), OUTLINE)
    rect(draw, (14, 6, 17, 25), b); rect(draw, (6, 14, 25, 17), b)
    outline_rect(draw, (11, 11, 20, 20), dk, hi, b)
    for x, y in ((14, 6), (6, 14), (24, 14), (14, 24)):
        rect(draw, (x, y, x + 2, y + 2), GOLD)


def draw_compute_storage(draw, palette):
    b, hi, dk = palette["body"], palette["bright"], palette["dark"]
    outline_rect(draw, (9, 4, 22, 27), b, hi, dk)
    for y in (8, 13, 18):
        outline_rect(draw, (12, y, 19, y + 3), dk, hi, b)
    for x in range(11, 21, 2):
        rect(draw, (x, 28, x, 29), GOLD)


DRAWERS = {
    "cpu": draw_cpu, "gpu": draw_gpu, "npu": draw_npu, "ram": draw_ram, "nic": draw_nic,
    "crypto": draw_crypto, "qpu": draw_qpu, "tcp": draw_tcp, "ucc": draw_ucc,
    "compute_storage": draw_compute_storage,
}


def render(form: str, tier: str) -> Image.Image:
    image = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    DRAWERS[form](ImageDraw.Draw(image), PALETTES[tier])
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
        tier, form = parse(Path(entry["texture_path"]).stem)
        target = root / "src/main/resources/assets/ultratech/textures" / entry["texture_path"]
        target.parent.mkdir(parents=True, exist_ok=True)
        render(form, tier).save(target)
        created.append(entry["resource_id"])
    print(json.dumps({"created": created}, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

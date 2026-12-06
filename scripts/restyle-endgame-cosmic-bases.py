#!/usr/bin/env python3
"""Replace decorative cosmic stripes with mottled nebula metal and star motes."""

from __future__ import annotations

import hashlib
import math
import re
from pathlib import Path

from PIL import Image


ROOT = Path(__file__).resolve().parents[1]
CATALOG = ROOT / "src/main/java/com/halfsword/ultratech/content/EndgameTechMaterial.java"
TEXTURE_DIR = ROOT / "src/main/resources/assets/ultratech/textures/item"
ITEM_PATTERN = re.compile(r'material\("(?P<id>endgame_cosmic_[a-z_]+)"')


def nearest(points: list[tuple[int, int]], x: float, y: float) -> tuple[int, int]:
    return min(points, key=lambda point: (point[0] - x) ** 2 + (point[1] - y) ** 2)


def noise(seed: int, x: int, y: int) -> int:
    value = seed ^ (x * 0x45D9F3B) ^ (y * 0x27D4EB2D)
    value ^= value >> 16
    value *= 0x45D9F3B
    value ^= value >> 16
    return value & 0xFFFFFFFF


def restyle(item_id: str) -> None:
    source = TEXTURE_DIR / f"{item_id}.png"
    with Image.open(source) as loaded:
        image = loaded.convert("RGBA")
    if image.size != (32, 32):
        raise AssertionError(f"{source} must be 32x32")
    pixels = image.load()
    seed = int.from_bytes(hashlib.sha256(item_id.encode("utf-8")).digest()[:4], "big")
    visible = [(x, y) for y in range(32) for x in range(32) if pixels[x, y][3] > 0]

    # Preserve the silhouette and shadow hierarchy, but replace every old
    # diagonal accent with granular navy, blue nebula, and occasional gold.
    for x, y in visible:
        red, green, blue, alpha = pixels[x, y]
        brightness = (red + green + blue) / 3
        roll = noise(seed, x, y) % 31
        if brightness < 44:
            color = (8, 13, 31)
        elif roll in {0, 1}:
            color = (255, 210, 92)
        elif roll in {2, 3, 4, 5, 6}:
            color = (48, 137, 255)
        elif roll in {7, 8, 9}:
            color = (26, 70, 164)
        elif brightness > 150:
            color = (100, 166, 255)
        else:
            color = (21 + roll % 8, 38 + roll % 15, 85 + roll % 32)
        pixels[x, y] = (*color, alpha)

    # Add asymmetric clusters instead of lines. Every component receives a
    # unique constellation, clipped to its own 32x32 silhouette.
    for index in range(9):
        angle = seed * 0.000001 + index * 2.41
        target_x = 16 + math.cos(angle) * (4 + (index % 4) * 2.4)
        target_y = 16 + math.sin(angle * 1.29) * (3 + (index % 3) * 2.9)
        x, y = nearest(visible, target_x, target_y)
        pixels[x, y] = (123, 191, 255, 255) if index % 4 else (255, 225, 128, 255)
        if index % 2 == 0:
            nx, ny = nearest(visible, x + (index % 3) - 1, y + ((index + 1) % 3) - 1)
            pixels[nx, ny] = (48, 111, 222, 255)
    image.save(source, "PNG")


def main() -> int:
    item_ids = [match.group("id") for match in ITEM_PATTERN.finditer(CATALOG.read_text(encoding="utf-8"))]
    if len(item_ids) != 9:
        raise AssertionError(f"Expected 9 cosmic terminal textures, found {len(item_ids)}")
    for item_id in item_ids:
        restyle(item_id)
    print(f"Restyled {len(item_ids)} cosmic terminal textures without stripes")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

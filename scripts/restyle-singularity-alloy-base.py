#!/usr/bin/env python3
"""Give the singularity-alloy animation source a non-linear dark-core surface."""

from __future__ import annotations

from pathlib import Path

from PIL import Image


ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "src/main/resources/assets/ultratech/textures/item/alloy/singularity_alloy_base.png"


def main() -> int:
    with Image.open(SOURCE) as loaded:
        image = loaded.convert("RGBA")
    if image.size != (32, 32):
        raise AssertionError(f"{SOURCE} must be 32x32")
    pixels = image.load()
    visible = [(x, y) for y in range(32) for x in range(32) if pixels[x, y][3] > 0]
    for x, y in visible:
        red, green, blue, alpha = pixels[x, y]
        brightness = (red + green + blue) / 3
        edge = any(
            not (0 <= nx < 32 and 0 <= ny < 32) or pixels[nx, ny][3] == 0
            for nx, ny in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1))
        )
        if edge and brightness > 70:
            color = (76, 83, 116)
        elif brightness < 35:
            color = (8, 9, 18)
        else:
            color = (20 + (x * 3 + y) % 8, 20 + (x + y * 2) % 8, 39 + (x * 5 + y * 3) % 16)
        pixels[x, y] = (*color, alpha)
    # A still frame has only three asymmetric pre-collapse motes. The dashed
    # particle orbit itself appears over the following animation frames.
    for x, y, color in ((15, 15, (150, 109, 255)), (18, 17, (92, 65, 184)), (13, 18, (225, 229, 255))):
        nearest = min(visible, key=lambda point: (point[0] - x) ** 2 + (point[1] - y) ** 2)
        pixels[nearest[0], nearest[1]] = (*color, 255)
    image.save(SOURCE, "PNG")
    print(f"Restyled singularity base without stripes: {SOURCE}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

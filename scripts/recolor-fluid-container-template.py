#!/usr/bin/env python3
"""Create template-based fluid-container variants without changing canister geometry."""
from __future__ import annotations

import argparse
import colorsys
import json
from pathlib import Path

from PIL import Image


def color_for(name: str) -> tuple[int, int, int]:
    value = name.lower()
    if any(token in value for token in ("water", "brine", "steam", "coolant")):
        return (54, 192, 235)
    if any(token in value for token in ("acid", "chlorine", "bleach", "alkali")):
        return (166, 224, 55)
    if any(token in value for token in ("oil", "tar", "creosote", "asphalt")):
        return (103, 61, 25)
    if any(token in value for token in ("gas", "hydrogen", "oxygen", "air", "helium", "nitrogen")):
        return (159, 222, 243)
    if any(token in value for token in ("energy", "quantum", "cosmic", "void", "antihydrogen")):
        return (157, 68, 230)
    if any(token in value for token in ("slurry", "liquor", "biomass", "resin")):
        return (68, 145, 86)
    return (231, 145, 45)


def body_color_for(name: str) -> tuple[int, int, int]:
    tier = name.split("_", 1)[0].lower()
    return {
        "copper": (180, 96, 45),
        "steel": (105, 118, 130),
        "titanium": (126, 149, 166),
        "tungsten": (91, 96, 106),
        "cosmic": (99, 112, 156),
        "quantum": (99, 83, 160),
        "shadow": (65, 69, 88),
        "spacetime": (67, 133, 157),
    }.get(tier, (165, 105, 55))


def recolor(source: Path, target: Path, color: tuple[int, int, int], body_color: tuple[int, int, int]) -> None:
    image = Image.open(source).convert("RGBA")
    pixels = image.load()
    for y in range(image.height):
        for x in range(image.width):
            red, green, blue, alpha = pixels[x, y]
            if alpha < 100:
                continue
            # Recolor only the warm copper body, retaining black outlines,
            # bolts and silver glass frame details.
            if red > green + 18 and green > blue + 8 and 45 <= (red + green + blue) / 3 <= 225:
                brightness = (red + green + blue) / (3 * 255)
                pixels[x, y] = (
                    round(body_color[0] * brightness),
                    round(body_color[1] * brightness),
                    round(body_color[2] * brightness),
                    alpha,
                )
    # The accepted copper template uses a centered observation window. Restrict
    # recoloring to it so the copper/steel body remains visually identical.
    for y in range(8, min(27, image.height)):
        for x in range(9, min(23, image.width)):
            red, green, blue, alpha = pixels[x, y]
            if alpha < 80:
                continue
            brightness = (red + green + blue) / 3
            # Keep dark frame, bolts and white specular highlights; tint the
            # colored/liquid midtones only.
            if 38 <= brightness <= 225 and max(red, green, blue) - min(red, green, blue) >= 12:
                ratio = brightness / 255
                pixels[x, y] = (
                    round(color[0] * ratio),
                    round(color[1] * ratio),
                    round(color[2] * ratio),
                    alpha,
                )
    target.parent.mkdir(parents=True, exist_ok=True)
    image.save(target)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--base", required=True)
    parser.add_argument("--targets-json", type=Path, required=True)
    args = parser.parse_args()
    root = args.root.resolve()
    base = root / args.base
    targets = json.loads((root / args.targets_json).read_text(encoding="utf-8"))
    created = []
    for entry in targets:
        relative = entry["texture_path"]
        name = Path(relative).stem
        target = root / "src/main/resources/assets/ultratech/textures" / relative
        recolor(base, target, color_for(name), body_color_for(name))
        created.append(entry["resource_id"])
    print(json.dumps({"base": str(base), "created": created}, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

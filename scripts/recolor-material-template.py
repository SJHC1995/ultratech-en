#!/usr/bin/env python3
"""Create static material derivatives by HSL-style template recoloring."""
from __future__ import annotations

import argparse
import colorsys
import json
import os
import re
from pathlib import Path

from PIL import Image


FORM_BASES = {
    "ingot": "item/aluminum_ingot.png",
    "plate": "item/aluminum_plate.png",
    "rod": "item/aluminum_rod.png",
    "dust": "item/bronze_dust.png",
    "powder": "item/chromium_powder.png",
    "wire": "item/copper_wire.png",
    "cable": "item/copper_cable.png",
    "gear": "item/copper_gear.png",
    "ring": "item/copper_ring.png",
    "screw": "item/copper_screw.png",
    "bolt": "item/copper_bolt.png",
    "washer": "item/copper_washer.png",
    "foil": "item/gallium_foil.png",
    "block": "block/aluminum_block.png",
}
FORM = re.compile(r"_(dust|powder|ingot|plate|rod|wire|cable|gear|ring|screw|bolt|washer|foil|block)$")


def tint_for(name: str) -> tuple[float, float, float, float]:
    """Return hue, saturation multiplier, lightness delta and saturation floor.

    The shared sprite silhouette is deliberately preserved.  These material
    groups only affect HSL colour, so an iron cable remains the same cable as a
    copper cable rather than becoming a visually unrelated item.
    """
    value = name.lower()
    if any(x in value for x in ("copper", "red_copper")):
        return 0.045, 0.96, 0.00, 0.52
    if any(x in value for x in ("bronze", "brass", "gold", "electrum")):
        return 0.105, 0.72, 0.02, 0.40
    if any(x in value for x in ("uranium", "plutonium")):
        return 0.305, 0.78, -0.02, 0.42
    if "thorium" in value:
        return 0.135, 0.55, 0.01, 0.30
    if any(x in value for x in ("vanadium",)):
        return 0.405, 0.60, -0.01, 0.35
    if any(x in value for x in ("cobalt",)):
        return 0.600, 0.68, 0.00, 0.50
    if any(x in value for x in ("gallium", "tantalum")):
        return 0.730, 0.54, -0.01, 0.34
    if any(x in value for x in ("quantum", "singularity")):
        return 0.725, 0.86, 0.02, 0.62
    if any(x in value for x in ("nihility", "shadow", "void")):
        return 0.785, 0.64, -0.08, 0.52
    if any(x in value for x in ("cosmic", "spacetime")):
        return 0.635, 0.78, 0.03, 0.54
    if any(x in value for x in ("lead",)):
        return 0.665, 0.34, -0.12, 0.24
    if any(x in value for x in ("nickel", "tungsten", "molybdenum", "rhenium")):
        return 0.570, 0.22, -0.02, 0.16
    if any(x in value for x in ("aluminum", "titanium", "chromium", "silver", "zirconium", "niobium")):
        return 0.575, 0.16, 0.04, 0.12
    if any(x in value for x in ("iron", "steel", "invar", "inconel", "hastelloy", "manganese")):
        return 0.585, 0.12, -0.02, 0.08
    if "tin" in value:
        return 0.575, 0.19, 0.02, 0.14
    if "silicon" in value:
        return 0.585, 0.28, 0.01, 0.20
    return 0.585, 0.30, 0.00, 0.18


def recolor(source: Path, target: Path, tint: tuple[float, float, float, float]) -> None:
    image = Image.open(source).convert("RGBA")
    pixels = image.load()
    hue, saturation_multiplier, lightness_delta, saturation_floor = tint
    for y in range(image.height):
        for x in range(image.width):
            red, green, blue, alpha = pixels[x, y]
            if alpha < 80:
                continue
            value = max(red, green, blue) / 255
            if value > 0.14:
                _, light, saturation_hls = colorsys.rgb_to_hls(red / 255, green / 255, blue / 255)
                target_saturation = min(0.88, max(saturation_floor, saturation_hls * saturation_multiplier))
                target_lightness = min(0.92, max(0.07, light + lightness_delta))
                nr, ng, nb = colorsys.hls_to_rgb(hue, target_lightness, target_saturation)
                pixels[x, y] = (round(nr * 255), round(ng * 255), round(nb * 255), alpha)
    if image.size != (32, 32):
        image = image.resize((32, 32), Image.Resampling.NEAREST)
    target.parent.mkdir(parents=True, exist_ok=True)
    temporary = target.with_suffix(".tmp.png")
    image.save(temporary, format="PNG")
    os.replace(temporary, target)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--targets-json", type=Path, required=True)
    args = parser.parse_args()
    root = args.root.resolve()
    targets = json.loads((root / args.targets_json).read_text(encoding="utf-8"))
    texture_root = root / "src/main/resources/assets/ultratech/textures"
    created = []
    for entry in targets:
        relative = entry["texture_path"]
        name = Path(relative).stem
        match = FORM.search(name)
        if not match:
            continue
        base = texture_root / FORM_BASES[match.group(1)]
        if not base.is_file():
            raise RuntimeError(f"Missing material template: {base}")
        recolor(base, root / "src/main/resources/assets/ultratech/textures" / relative, tint_for(name))
        created.append(entry["resource_id"])
    print(json.dumps({"created": created}, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

#!/usr/bin/env python3
"""Recolour raw-metal storage blocks without turning them into refined blocks."""
from __future__ import annotations

import argparse
import colorsys
import importlib.util
import json
import os
from pathlib import Path

from PIL import Image


def load_tint(root: Path):
    spec = importlib.util.spec_from_file_location(
        "material_template_colours", root / "scripts/recolor-material-template.py"
    )
    if spec is None or spec.loader is None:
        raise RuntimeError("Unable to load shared material palette")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module.tint_for


def recolor(template: Path, target: Path, tint: tuple[float, float, float, float]) -> None:
    image = Image.open(template).convert("RGBA")
    pixels = image.load()
    hue, saturation_multiplier, lightness_delta, saturation_floor = tint
    for y in range(image.height):
        for x in range(image.width):
            red, green, blue, alpha = pixels[x, y]
            if alpha < 80 or max(red, green, blue) <= 30:
                continue
            _, lightness, saturation = colorsys.rgb_to_hls(red / 255, green / 255, blue / 255)
            # Preserve raw-clump shading, seams, and embedded stone shadows.
            target_saturation = min(0.82, max(saturation_floor * 0.72, saturation * saturation_multiplier))
            target_lightness = min(0.84, max(0.08, lightness + lightness_delta - 0.035))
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
    tint_for = load_tint(root)
    targets = json.loads((root / args.targets_json).read_text(encoding="utf-8"))
    template = root / "src/main/resources/assets/ultratech/textures/block/raw_aluminum_block.png"
    if not template.is_file():
        raise RuntimeError(f"Missing raw-material block template: {template}")
    created = []
    for entry in targets:
        stem = Path(entry["texture_path"]).stem
        material = stem.removeprefix("raw_").removesuffix("_block")
        recolor(template, root / "src/main/resources/assets/ultratech/textures" / entry["texture_path"], tint_for(material))
        created.append(entry["resource_id"])
    print(json.dumps({"created": created}, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

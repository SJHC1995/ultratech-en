#!/usr/bin/env python3
"""Render grade variants of energy, fluid and item hatch front panels."""
from __future__ import annotations

import argparse
import colorsys
import json
import os
from pathlib import Path

from PIL import Image


HATCH_KINDS = (
    "energy_input_hatch",
    "energy_output_hatch",
    "fluid_input_hatch",
    "fluid_output_hatch",
    "item_input_hatch",
    "item_output_hatch",
)

GRADE_TINTS = {
    "basic": (0.585, 0.13, 0.00, 0.08),
    "reinforced": (0.090, 0.52, -0.02, 0.28),
    "advanced": (0.590, 0.72, 0.00, 0.38),
    "elite": (0.730, 0.78, 0.00, 0.50),
    "nihility": (0.790, 0.62, -0.08, 0.42),
    "singularity": (0.860, 0.74, 0.00, 0.48),
    "spacetime": (0.635, 0.80, 0.02, 0.50),
    "ultimate": (0.105, 0.66, 0.04, 0.42),
}


def parse(stem: str) -> tuple[str, str]:
    for kind in HATCH_KINDS:
        suffix = f"_{kind}"
        if stem.endswith(suffix):
            return stem[: -len(suffix)], kind
    raise ValueError(f"Not a hatch texture: {stem}")


def recolor(template: Path, target: Path, tint: tuple[float, float, float, float]) -> None:
    image = Image.open(template).convert("RGBA")
    pixels = image.load()
    hue, multiplier, light_delta, floor = tint
    for y in range(image.height):
        for x in range(image.width):
            red, green, blue, alpha = pixels[x, y]
            if alpha < 80 or max(red, green, blue) <= 22:
                continue
            _, lightness, saturation = colorsys.rgb_to_hls(red / 255, green / 255, blue / 255)
            # Direction arrows, energy glyphs, liquid windows and warning LEDs are
            # deliberately saturated; retain them as a stable port-language.
            if saturation >= 0.30:
                continue
            target_saturation = min(0.84, max(floor, saturation * multiplier))
            target_lightness = min(0.91, max(0.06, lightness + light_delta))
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
    generated = root / "src/generated/resources/assets/ultratech/textures/block"
    created = []
    for entry in targets:
        grade, kind = parse(Path(entry["texture_path"]).stem)
        template = generated / f"basic_{kind}.png"
        if not template.is_file():
            raise RuntimeError(f"Missing hatch template: {template}")
        recolor(template, root / "src/main/resources/assets/ultratech/textures" / entry["texture_path"], GRADE_TINTS[grade])
        created.append(entry["resource_id"])
    print(json.dumps({"created": created}, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

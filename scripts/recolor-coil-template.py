#!/usr/bin/env python3
"""Recolour coil materials while preserving each named winding geometry."""
from __future__ import annotations

import argparse
import colorsys
import importlib.util
import json
import os
from pathlib import Path

from PIL import Image


COIL_FORMS = tuple(
    sorted(
        (
            "fractal_spiral_coil",
            "air_core_coil",
            "fibonacci_coil",
            "fractal_coil",
            "helmholtz_coil",
            "iron_core_coil",
            "klein_bottle_coil",
            "mobius_coil",
            "multipole_coil",
            "solenoid_coil",
            "tornado_coil",
            "toroidal_coil",
            "twisted_coil",
            "vacuum_coil",
            "topological_coil",
        ),
        key=len,
        reverse=True,
    )
)


def load_tint(root: Path):
    spec = importlib.util.spec_from_file_location(
        "material_template_colours", root / "scripts/recolor-material-template.py"
    )
    if spec is None or spec.loader is None:
        raise RuntimeError("Unable to load shared material palette")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module.tint_for


def parse(stem: str) -> tuple[str, str]:
    for form in COIL_FORMS:
        suffix = f"_{form}"
        if stem.endswith(suffix):
            return stem[: -len(suffix)], form
    raise ValueError(f"Not a recognised coil form: {stem}")


def coil_tint(material: str, fallback):
    value = material.lower()
    if any(token in value for token in ("superconduct", "niobium_tin", "niobium_titanium")):
        return 0.615, 0.78, 0.02, 0.56
    return fallback(value)


def recolor(template: Path, target: Path, tint: tuple[float, float, float, float]) -> None:
    image = Image.open(template).convert("RGBA")
    pixels = image.load()
    hue, saturation_multiplier, lightness_delta, saturation_floor = tint
    for y in range(image.height):
        for x in range(image.width):
            red, green, blue, alpha = pixels[x, y]
            if alpha < 80 or max(red, green, blue) <= 26:
                continue
            _, lightness, saturation = colorsys.rgb_to_hls(red / 255, green / 255, blue / 255)
            target_saturation = min(0.90, max(saturation_floor, saturation * saturation_multiplier))
            target_lightness = min(0.91, max(0.08, lightness + lightness_delta))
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
    item_root = root / "src/main/resources/assets/ultratech/textures/item"
    created = []
    for entry in targets:
        stem = Path(entry["texture_path"]).stem
        material, form = parse(stem)
        template = item_root / f"copper_{form}.png"
        if not template.is_file():
            raise RuntimeError(f"Missing geometry template: {template}")
        recolor(template, root / "src/main/resources/assets/ultratech/textures" / entry["texture_path"], coil_tint(material, tint_for))
        created.append(entry["resource_id"])
    print(json.dumps({"created": created}, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

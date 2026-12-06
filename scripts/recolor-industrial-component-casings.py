#!/usr/bin/env python3
"""Recolour material casings while retaining modifier-specific industrial symbols."""
from __future__ import annotations

import argparse
import colorsys
import importlib.util
import json
import os
from pathlib import Path

from PIL import Image


FORMS = tuple(
    sorted(
        (
            "radiation_shielded_casing",
            "self_repairing_casing",
            "blastproof_casing",
            "reinforced_casing",
            "insulated_casing",
            "thermal_casing",
            "sealed_casing",
            "casing",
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
    for form in FORMS:
        suffix = f"_{form}"
        if stem.endswith(suffix):
            return stem[: -len(suffix)], form
    raise ValueError(f"Not an industrial casing: {stem}")


def casing_tint(material: str, fallback):
    if material == "carbon_fiber":
        return 0.565, 0.28, -0.12, 0.14
    if material == "stone":
        return 0.585, 0.05, -0.10, 0.04
    if material.startswith("endgame_"):
        return fallback(material.removeprefix("endgame_"))
    return fallback(material)


def symbol_zone(form: str, x: int, y: int) -> bool:
    if form == "casing":
        return False
    # The centre is the modifier badge: warning triangle, bolt, radiation
    # trefoil, seal, thermal stripe etc.  Keep its function colour stable.
    return 10 <= x <= 21 and 9 <= y <= 21


def recolor(template: Path, target: Path, tint, form: str) -> None:
    image = Image.open(template).convert("RGBA")
    pixels = image.load()
    hue, multiplier, light_delta, floor = tint
    for y in range(image.height):
        for x in range(image.width):
            red, green, blue, alpha = pixels[x, y]
            if alpha < 80 or max(red, green, blue) <= 22 or symbol_zone(form, x, y):
                continue
            _, lightness, saturation = colorsys.rgb_to_hls(red / 255, green / 255, blue / 255)
            target_saturation = min(0.84, max(floor, saturation * multiplier))
            target_lightness = min(0.90, max(0.06, lightness + light_delta))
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
        material, form = parse(Path(entry["texture_path"]).stem)
        template = item_root / f"copper_{form}.png"
        if not template.is_file():
            raise RuntimeError(f"Missing casing template: {template}")
        recolor(
            template,
            root / "src/main/resources/assets/ultratech/textures" / entry["texture_path"],
            casing_tint(material, tint_for),
            form,
        )
        created.append(entry["resource_id"])
    print(json.dumps({"created": created}, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

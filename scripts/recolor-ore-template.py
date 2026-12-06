#!/usr/bin/env python3
"""Recolor the mineral vein only while preserving each ore host rock."""
from __future__ import annotations

import argparse
import colorsys
import importlib.util
import json
import os
from pathlib import Path

from PIL import Image


HOST_TEMPLATES = {
    "deepslate_": "deepslate_copper_ore.png",
    "end_stone_": "end_stone_copper_ore.png",
    "netherrack_": "netherrack_copper_ore.png",
    "": "copper_ore.png",
}


def load_tint(root: Path):
    source = root / "scripts/recolor-material-template.py"
    spec = importlib.util.spec_from_file_location("material_template_colours", source)
    if spec is None or spec.loader is None:
        raise RuntimeError(f"Cannot load shared material palette from {source}")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module.tint_for


def host_prefix(stem: str) -> str:
    for prefix in ("deepslate_", "end_stone_", "netherrack_"):
        if stem.startswith(prefix):
            return prefix
    return ""


def copper_vein(red: int, green: int, blue: int, alpha: int) -> bool:
    """Copper-template vein mask.

    Vanilla-style hosts are grey, green-yellow, or red but do not satisfy the
    bright orange relation below.  The predicate therefore recolours the ore
    crystals only; it never HSL-tints the surrounding host rock.
    """
    return alpha >= 80 and red >= 135 and green >= 65 and blue <= 125 and red >= green + 35 and green >= blue + 25


def recolor(template: Path, target: Path, tint: tuple[float, float, float, float]) -> None:
    image = Image.open(template).convert("RGBA")
    pixels = image.load()
    hue, saturation_multiplier, lightness_delta, saturation_floor = tint
    for y in range(image.height):
        for x in range(image.width):
            red, green, blue, alpha = pixels[x, y]
            if not copper_vein(red, green, blue, alpha):
                continue
            _, lightness, saturation = colorsys.rgb_to_hls(red / 255, green / 255, blue / 255)
            target_saturation = min(0.90, max(saturation_floor, saturation * saturation_multiplier))
            target_lightness = min(0.92, max(0.10, lightness + lightness_delta))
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
    block_root = root / "src/main/resources/assets/ultratech/textures/block"
    created = []
    for entry in targets:
        relative = entry["texture_path"]
        stem = Path(relative).stem
        prefix = host_prefix(stem)
        template = block_root / HOST_TEMPLATES[prefix]
        if not template.is_file():
            raise RuntimeError(f"Missing host ore template: {template}")
        material = stem.removeprefix(prefix).removesuffix("_ore")
        recolor(template, root / "src/main/resources/assets/ultratech/textures" / relative, tint_for(material))
        created.append(entry["resource_id"])
    print(json.dumps({"created": created}, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

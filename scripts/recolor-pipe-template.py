#!/usr/bin/env python3
"""Recolour industrial pipe material families while preserving pipe geometry."""
from __future__ import annotations

import argparse
import colorsys
import importlib.util
import json
import os
from pathlib import Path

from PIL import Image


PIPE_FORMS = tuple(
    sorted(
        (
            "compressed_air_pipe_end",
            "compressed_air_pipe_side",
            "industrial_pipe_end",
            "industrial_pipe_side",
            "large_pipe_end",
            "large_pipe_side",
            "small_pipe_end",
            "small_pipe_side",
            "standard_pipe_end",
            "standard_pipe_side",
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
    for form in PIPE_FORMS:
        suffix = f"_{form}"
        if stem.endswith(suffix):
            return stem[: -len(suffix)], form
    raise ValueError(f"Not a supported pipe texture: {stem}")


def pipe_tint(material: str, fallback):
    if material == "plastic":
        return 0.575, 0.44, -0.04, 0.36
    if material == "polyethylene":
        return 0.545, 0.38, 0.02, 0.24
    if material == "pvc":
        return 0.485, 0.64, -0.02, 0.42
    return fallback(material)


def template_path(root: Path, material: str, form: str) -> Path:
    generated = root / "src/generated/resources/assets/ultratech/textures/block"
    if form.startswith("compressed_air") and material == "plastic":
        return generated / f"plastic_{form}.png"
    if material in {"polyethylene", "pvc"}:
        return generated / f"polyethylene_{form}.png"
    return generated / f"copper_{form}.png"


def recolor(template: Path, target: Path, tint: tuple[float, float, float, float]) -> None:
    image = Image.open(template).convert("RGBA")
    pixels = image.load()
    hue, saturation_multiplier, lightness_delta, saturation_floor = tint
    for y in range(image.height):
        for x in range(image.width):
            red, green, blue, alpha = pixels[x, y]
            if alpha < 80 or max(red, green, blue) <= 22:
                continue
            _, lightness, saturation = colorsys.rgb_to_hls(red / 255, green / 255, blue / 255)
            target_saturation = min(0.82, max(saturation_floor, saturation * saturation_multiplier))
            target_lightness = min(0.90, max(0.07, lightness + lightness_delta))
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
    created = []
    for entry in targets:
        material, form = parse(Path(entry["texture_path"]).stem)
        template = template_path(root, material, form)
        if not template.is_file():
            raise RuntimeError(f"Missing pipe geometry template: {template}")
        recolor(template, root / "src/main/resources/assets/ultratech/textures" / entry["texture_path"], pipe_tint(material, tint_for))
        created.append(entry["resource_id"])
    print(json.dumps({"created": created}, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

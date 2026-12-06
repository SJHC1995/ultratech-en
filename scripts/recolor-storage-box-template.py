#!/usr/bin/env python3
"""Create grade-coloured storage-box side/top/bottom textures from shared geometry."""
from __future__ import annotations

import argparse
import colorsys
import json
import os
from pathlib import Path

from PIL import Image


GRADE_TINTS = {
    "basic": (0.585, 0.16, 0.00, 0.10),
    "advanced": (0.590, 0.72, 0.00, 0.38),
    "elite": (0.730, 0.78, 0.00, 0.50),
    "cosmic": (0.635, 0.80, 0.02, 0.52),
    "nihility": (0.790, 0.62, -0.08, 0.42),
    "singularity": (0.860, 0.74, 0.00, 0.48),
    "spacetime": (0.635, 0.80, 0.02, 0.50),
    "ultimate": (0.105, 0.66, 0.04, 0.42),
}


def parse(stem: str) -> tuple[str, str]:
    for face in ("bottom", "top", "side"):
        suffix = "_storage_box" if face == "side" else f"_storage_box_{face}"
        if stem.endswith(suffix):
            return stem[: -len(suffix)], face
    raise ValueError(f"Not a storage-box texture: {stem}")


def source_name(face: str) -> str:
    return "basic_storage_box.png" if face == "side" else f"basic_storage_box_{face}.png"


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
        grade, face = parse(Path(entry["texture_path"]).stem)
        template = generated / source_name(face)
        if not template.is_file():
            raise RuntimeError(f"Missing storage template: {template}")
        recolor(template, root / "src/main/resources/assets/ultratech/textures" / entry["texture_path"], GRADE_TINTS[grade])
        created.append(entry["resource_id"])
    print(json.dumps({"created": created}, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

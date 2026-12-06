#!/usr/bin/env python3
"""Render grade-tinted and creative-fluid tank fronts from two tank templates."""
from __future__ import annotations

import argparse
import colorsys
import hashlib
import json
import os
from pathlib import Path

from PIL import Image


GRADE_TINTS = {
    "basic": (0.585, 0.20, 0.00, 0.10),
    "advanced": (0.590, 0.72, 0.00, 0.38),
    "elite": (0.730, 0.78, 0.00, 0.50),
    "cosmic": (0.635, 0.80, 0.02, 0.52),
    "nihility": (0.790, 0.62, -0.08, 0.42),
    "singularity": (0.860, 0.74, 0.00, 0.48),
    "spacetime": (0.635, 0.80, 0.02, 0.52),
    "ultimate": (0.105, 0.66, 0.04, 0.42),
}

FLUID_WINDOW_HUES = {
    "catalyst_coating_slurry": (0.245, 0.62, 0.30),
    "cosmic_primal": (0.630, 0.86, 0.55),
    "nihility_essence": (0.790, 0.78, 0.35),
    "precision_dielectric": (0.575, 0.72, 0.56),
    "quantum": (0.630, 0.88, 0.55),
    "semiconductor_cutting": (0.510, 0.64, 0.42),
    "shadow_state": (0.840, 0.74, 0.26),
    "void_energy": (0.770, 0.82, 0.18),
}


def fallback_fluid_window_hue(fluid: str) -> tuple[float, float, float]:
    """Return a stable, restrained HSL color for fluids without an explicit palette entry.

    Creative-infinite tank top/bottom faces do not expose the colored inspection
    window, but the shared renderer still receives a window hue.  A deterministic
    fallback keeps all generated paths supported without silently collapsing
    unknown fluids to one color or relying on Python's randomized ``hash()``.
    """
    digest = hashlib.sha256(fluid.encode("utf-8")).digest()
    hue = int.from_bytes(digest[:2], "big") / 65535.0
    saturation = 0.52 + (digest[2] / 255.0) * 0.22
    lightness = 0.34 + (digest[3] / 255.0) * 0.18
    return hue, saturation, lightness


def tint_pixel(red: int, green: int, blue: int, tint: tuple[float, float, float, float]) -> tuple[int, int, int]:
    hue, multiplier, light_delta, floor = tint
    _, lightness, saturation = colorsys.rgb_to_hls(red / 255, green / 255, blue / 255)
    target_saturation = min(0.88, max(floor, saturation * multiplier))
    target_lightness = min(0.91, max(0.06, lightness + light_delta))
    nr, ng, nb = colorsys.hls_to_rgb(hue, target_lightness, target_saturation)
    return round(nr * 255), round(ng * 255), round(nb * 255)


def is_window(x: int, y: int) -> bool:
    return 4 <= x <= 11 and 3 <= y <= 12


def recolor(
    template: Path,
    target: Path,
    body_tint: tuple[float, float, float, float],
    window_hue: tuple[float, float, float],
    *,
    has_front_window: bool,
) -> None:
    image = Image.open(template).convert("RGBA")
    pixels = image.load()
    window_h, window_s, window_l = window_hue
    for y in range(image.height):
        for x in range(image.width):
            red, green, blue, alpha = pixels[x, y]
            if alpha < 80 or max(red, green, blue) <= 22:
                continue
            if has_front_window and is_window(x, y) and max(red, green, blue) >= 55:
                nr, ng, nb = colorsys.hls_to_rgb(window_h, window_l, window_s)
                pixels[x, y] = (round(nr * 255), round(ng * 255), round(nb * 255), alpha)
            else:
                nr, ng, nb = tint_pixel(red, green, blue, body_tint)
                pixels[x, y] = (nr, ng, nb, alpha)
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
    parser.add_argument(
        "--output-root",
        type=Path,
        default=Path("src/main/resources/assets/ultratech/textures"),
        help=(
            "Texture root relative to --root (default: source-controlled main "
            "resource tree). Use an audit staging directory before installation."
        ),
    )
    args = parser.parse_args()
    root = args.root.resolve()
    targets = json.loads((root / args.targets_json).read_text(encoding="utf-8"))
    output_root = args.output_root if args.output_root.is_absolute() else root / args.output_root
    generated = root / "src/generated/resources/assets/ultratech/textures/block"
    created = []
    for entry in targets:
        stem = Path(entry["texture_path"]).stem
        face = ""
        for candidate in ("_top", "_bottom"):
            if stem.endswith(candidate):
                face = candidate
                stem = stem[: -len(candidate)]
                break
        if stem.startswith("creative_infinite_"):
            fluid = stem.removeprefix("creative_infinite_").removesuffix("_fluid_tank")
            template = generated / f"creative_infinite_quantum_fluid_tank{face}.png"
            window = FLUID_WINDOW_HUES.get(fluid, fallback_fluid_window_hue(fluid))
            # The creative tank's top/bottom faces have no front inspection
            # window. Tint the inset metal plates from the same fluid palette so
            # paired tank caps remain recognizable in dense creative inventories.
            body_tint = (
                window[0],
                max(0.30, min(0.62, window[1] * 0.62)),
                (window[2] - 0.43) * 0.28,
                0.20,
            )
        else:
            grade = stem.removesuffix("_fluid_tank")
            template = generated / f"basic_fluid_tank{face}.png"
            body_tint = GRADE_TINTS[grade]
            window = (body_tint[0], min(0.92, body_tint[3] + 0.28), 0.52)
        if not template.is_file():
            raise RuntimeError(f"Missing tank template: {template}")
        recolor(
            template,
            output_root / entry["texture_path"],
            body_tint,
            window,
            has_front_window=not face,
        )
        created.append(entry["resource_id"])
    print(json.dumps({"created": created}, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

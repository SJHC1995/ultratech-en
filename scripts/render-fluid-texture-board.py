#!/usr/bin/env python3
"""Render a deterministic 5x5 UltraTech fluid texture board for audit.

Fluid still/flow sprites are a protected layout class: they remain 16x16 with
their alpha channel intact rather than being forced through the normal 32x32
item/block sheet flow.  This helper reads each IndustrialFluid ARGB value from
the Java content definitions, renders non-text procedural liquid pixels, and
builds a real bordered 5x5 source board for the normal OCR/audit pipeline.
It deliberately does not install or accept any resource.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import re
from pathlib import Path
from typing import Any

from PIL import Image


ROOT = Path(__file__).resolve().parents[1]
FLUID_PATH = re.compile(r"^block/fluid/(?P<id>.+)_(?P<variant>flow|still)\.png$")
FLUID_CALL = re.compile(
    r"(?:\bfluid|\bairFluid|\bwaterFluid|\bcatalystFluid|new\s+IndustrialFluid)"
    r"\s*\(\s*\"(?P<id>[a-z0-9_]+)\"(?P<body>.*?)0x(?P<argb>[0-9A-Fa-f]{8})\s*\)",
    re.DOTALL,
)


def write_json(path: Path, value: Any) -> None:
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def parse_fluid_colors() -> dict[str, int]:
    colors: dict[str, int] = {}
    for path in (ROOT / "src" / "main" / "java" / "com" / "halfsword" / "ultratech" / "content").glob("*.java"):
        text = path.read_text(encoding="utf-8")
        for match in FLUID_CALL.finditer(text):
            colors[match.group("id")] = int(match.group("argb"), 16)
    return colors


def stable_noise(fluid_id: str, x: int, y: int, phase: int = 0) -> int:
    digest = hashlib.blake2s(f"{fluid_id}:{x}:{y}:{phase}".encode("utf-8"), digest_size=2).digest()
    return int.from_bytes(digest, "big")


def shade(channel: int, amount: int) -> int:
    return max(0, min(255, channel + amount))


def is_gas(fluid_id: str) -> bool:
    tokens = ("air", "gas", "hydrogen", "oxygen", "nitrogen", "argon", "neon", "helium", "krypton", "xenon", "deuterium", "tritium")
    return any(token in fluid_id for token in tokens)


def is_dense(fluid_id: str) -> bool:
    tokens = ("slurry", "paste", "liquor", "brine", "mud", "molten", "oil", "resin", "tar", "asphalt", "pulp")
    return any(token in fluid_id for token in tokens)


def render_fluid(fluid_id: str, argb: int, variant: str) -> Image.Image:
    alpha = (argb >> 24) & 0xFF
    red = (argb >> 16) & 0xFF
    green = (argb >> 8) & 0xFF
    blue = argb & 0xFF
    if is_gas(fluid_id):
        alpha = min(alpha, 176)
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    pixels = image.load()
    phase = 11 if variant == "flow" else 0
    dense = is_dense(fluid_id)
    dark_fluid = max(red, green, blue) < 56
    light_fluid = min(red, green, blue) > 220
    # Keep near-white fluids legible at 16px.  A small global cool shadow
    # preserves their identity while preventing the audit from treating a
    # fully filled liquid cell as an empty white checkerboard remnant.
    base_offset = -36 if light_fluid else 0
    for y in range(16):
        for x in range(16):
            sample_x = (x + (y // 3 if variant == "flow" else 0)) & 15
            noise = stable_noise(fluid_id, sample_x, y, phase) % 11 - 5
            ripple = ((sample_x * 3 + y * 5 + phase) % 9) - 4
            amount = noise + (ripple // 3)
            if dense:
                amount -= 2
            local_alpha = alpha
            if is_gas(fluid_id):
                local_alpha = max(72, alpha + (noise * 5))
            pixels[x, y] = (
                shade(red, amount * 3 + base_offset),
                shade(green, amount * 3 + base_offset),
                shade(blue, amount * 3 + base_offset),
                local_alpha,
            )

    # Small irregular inclusions communicate fluid class without readable glyphs,
    # regular stripes, rings, or a container silhouette.
    inclusion_count = 12 if dark_fluid else (7 if dense or light_fluid else 4)
    for index in range(inclusion_count):
        point = stable_noise(fluid_id, index, phase, 91)
        x = point & 15
        y = (point >> 4) & 15
        existing = pixels[x, y]
        if dark_fluid:
            # Dark oils and dense exotic fluids need a few warm/cool flecks so
            # the 16px sprite is visibly liquid rather than a black empty cell.
            pixels[x, y] = (
                shade(existing[0], 76),
                shade(existing[1], 31),
                shade(existing[2], 9),
                existing[3],
            )
        else:
            # Nearly white fluids (for example nihility essence) would become
            # visually blank if their only accent was another clipped highlight.
            # Use sparse cool-shadow flecks instead; this remains a liquid
            # texture rather than a container, stripe, glyph, or grid artifact.
            adjustment = -44 if light_fluid else (-28 if dense else 24)
            pixels[x, y] = (
                shade(existing[0], adjustment),
                shade(existing[1], adjustment),
                shade(existing[2], adjustment),
                existing[3],
            )
        if variant == "flow" and x < 15:
            adjacent = pixels[x + 1, y]
            if dark_fluid:
                pixels[x + 1, y] = (
                    shade(adjacent[0], 38),
                    shade(adjacent[1], 15),
                    shade(adjacent[2], 4),
                    adjacent[3],
                )
            else:
                pixels[x + 1, y] = (
                    shade(adjacent[0], adjustment // 2),
                    shade(adjacent[1], adjustment // 2),
                    shade(adjacent[2], adjustment // 2),
                    adjacent[3],
                )
    return image


def main() -> int:
    parser = argparse.ArgumentParser(description="Render one 5x5 fluid still/flow audit board.")
    parser.add_argument("--wave", type=Path, required=True, help="Wave JSON containing one 1-to-25 target fluid sheet.")
    parser.add_argument("--output-dir", type=Path, required=True)
    arguments = parser.parse_args()

    wave_path = arguments.wave if arguments.wave.is_absolute() else ROOT / arguments.wave
    wave = json.loads(wave_path.read_text(encoding="utf-8"))
    sheet = wave.get("sheets", [None])[0]
    if not isinstance(sheet, dict):
        raise SystemExit("Wave contains no sheet.")
    targets = sheet.get("targets", [])
    if not 1 <= len(targets) <= 25:
        raise SystemExit(f"Fluid board requires 1 to 25 targets, received {len(targets)}.")
    colors = parse_fluid_colors()
    output_dir = arguments.output_dir if arguments.output_dir.is_absolute() else ROOT / arguments.output_dir
    output_dir.mkdir(parents=True, exist_ok=True)
    tile_dir = output_dir / "rendered_tiles_16"
    tile_dir.mkdir(exist_ok=True)

    rendered: list[Path] = []
    metadata: list[dict[str, Any]] = []
    for slot, target in enumerate(targets, start=1):
        resource_id = str(target["resource_id"])
        texture_path = str(target["texture_path"])
        match = FLUID_PATH.match(texture_path)
        if not match:
            raise SystemExit(f"Target {resource_id} is not a block/fluid still or flow texture: {texture_path}")
        fluid_id = match.group("id")
        variant = match.group("variant")
        if fluid_id not in colors:
            raise SystemExit(f"No IndustrialFluid ARGB color found for {fluid_id}.")
        image = render_fluid(fluid_id, colors[fluid_id], variant)
        tile_path = tile_dir / f"{slot:02d}_{fluid_id}_{variant}.png"
        image.save(tile_path)
        rendered.append(tile_path)
        metadata.append(
            {
                "slot": slot,
                "resource_id": resource_id,
                "texture_path": texture_path,
                "fluid_id": fluid_id,
                "variant": variant,
                "argb": f"0x{colors[fluid_id]:08X}",
                "tile_path": str(tile_path),
            }
        )

    cell = 64
    border = 4
    canvas = Image.new("RGBA", (5 * cell + 6 * border, 5 * cell + 6 * border), (12, 16, 20, 255))
    for index, tile_path in enumerate(rendered):
        with Image.open(tile_path) as tile:
            enlarged = tile.convert("RGBA").resize((cell, cell), Image.Resampling.NEAREST)
            x = border + (index % 5) * (cell + border)
            y = border + (index // 5) * (cell + border)
            # Preserve the registered fluid alpha inside each cell. ``alpha_composite``
            # against the opaque board would silently turn semi-transparent fluid
            # pixels fully opaque before the audit splitter sees them.
            canvas.paste(enlarged, (x, y))
    source = output_dir / "fluid_board_source.png"
    canvas.save(source)
    write_json(
        output_dir / "fluid_render_manifest.json",
        {
            "wave": str(wave_path),
            "source": str(source),
            "tile_size": 16,
            "grid": {"columns": 5, "rows": 5, "cell_pixels": cell, "border_pixels": border},
            "targets": metadata,
        },
    )
    print(f"Rendered {len(rendered)} fluid tile(s) with {25 - len(rendered)} reserved blank cell(s): {source}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

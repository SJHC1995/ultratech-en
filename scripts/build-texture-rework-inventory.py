#!/usr/bin/env python3
"""Generate the complete, reuse-first UltraTech texture reconstruction inventory."""
from __future__ import annotations

import argparse
from collections import Counter, defaultdict
from pathlib import Path

from PIL import Image


SECTION_ORDER = ("Basic materials", "Stage machine(1-30)", "Industrial machines", "Item/Tools/Component", "GUI Elements")


def effective_textures(root: Path) -> dict[str, tuple[str, Path]]:
    result: dict[str, tuple[str, Path]] = {}
    for source, base in (
        ("generated", root / "src/generated/resources/assets/ultratech/textures"),
        ("main", root / "src/main/resources/assets/ultratech/textures"),
    ):
        if base.is_dir():
            for path in base.rglob("*.png"):
                result[path.relative_to(base).as_posix()] = (source, path)
    return result


def material_strategy(stem: str) -> tuple[str, str, str]:
    for suffix, base in (
        ("_dust", "material_powder_template"),
        ("_powder", "material_powder_template"),
        ("_ingot", "material_cast_template"),
        ("_nugget", "material_cast_template"),
        ("_plate", "material_fabricated_template"),
        ("_rod", "material_fabricated_template"),
        ("_wire", "material_fabricated_template"),
        ("_cable", "material_fabricated_template"),
        ("_gear", "material_fabricated_template"),
        ("_casing", "material_casing_template"),
    ):
        if stem.endswith(suffix):
            material = stem[: -len(suffix)].replace("_", " ")
            return f"Colour Change*{base}", f"{material} Colour/Saturation/Brightness", "fine-tune after reuse; Metal powder uncontainerable. "
    return "New", "-", "Independent semantic or non-standard materials. "


def row_for(relative: str, source: str, path: Path) -> tuple[str, str, str, str, str]:
    stem = path.stem
    with Image.open(path) as image:
        dimensions = f"{image.width}x{image.height}"
    if relative.startswith(("gui/", "font/", "entity/", "models/")):
        return "GUI Elements", "New", "-", "GUI/Fonts/Entities/Model special; Keep original layout, Do Not Force 32x32. "
    if relative.startswith("block/"):
        if any(token in stem for token in ("stage_", "boiler", "turbine", "fission", "fusion", "genesis")):
            return "Stage machine(1-30)", "New", "-", "Heads of the machine/Side/Top/Bottom; Active state separate optics. "
        if any(token in stem for token in ("machine", "reactor", "assembler", "furnace", "mixer", "separator", "pump")):
            return "Industrial machines", "New", "-", "New by Function; Interface, Liquid Level, Hot source or motion continuum. "
        return "Industrial machines", "Colour Change*industrial_block_base", f"{stem.replace('_', ' ')} Material Colour", "fine-tune after reuse; Structure Decorations. "
    if "fluid_container" in stem or stem.endswith("_tank"):
        tier = stem.split("_", 1)[0]
        return "Item/Tools/Component", f"Colour Change*{tier}_fluid_container_template", "Watch the liquid level of the window and the fluid color", "fine-tune after reuse; No text colour. "
    if any(token in stem for token in ("tool", "pickaxe", "sword", "axe", "shovel", "wrench", "armor")):
        return "Item/Tools/Component", "New", "-", "Tools/Equipment contours stand-alone; luminogenic zone, if necessary. "
    if any(token in stem for token in ("circuit", "processor", "wafer", "coil", "motor", "board")):
        return "Basic materials", "New", "-", "Functional Component; The circuit line and the luminoosphere are independent on demand. "
    strategy, target, note = material_strategy(stem)
    return "Basic materials", strategy, target, note


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--output", type=Path, default=Path("docs/ULTRATECH_TEXTURE_REWORK_INVENTORY.md"))
    args = parser.parse_args()
    root = args.root.resolve()
    output = args.output if args.output.is_absolute() else root / args.output
    grouped: dict[str, list[str]] = defaultdict(list)
    counts = Counter()
    for relative, (source, path) in sorted(effective_textures(root).items()):
        category, strategy, target, note = row_for(relative, source, path)
        with Image.open(path) as image:
            dimensions = f"{image.width}x{image.height}"
        grouped[category].append(
            f"| {category} | `assets/ultratech/textures/{relative}` | {dimensions} | {strategy} | {target} | {note} |"
        )
        counts[category] += 1
    lines = [
        "# UltraTech Pistol Reconstruct List(Reuse Priority)",
        "",
        "Main resources overwrite the same path generation resources. Normal item/block Target specification is **32x32**; GUI, Fonts, Entities, Animation and UV Specialized stickers retain original layout and are classified as special, Cant be scaled wrongly. ",
        "",
        f"Total number of valid stickers: **{sum(counts.values()):,}**. ",
        "",
    ]
    for section in SECTION_ORDER:
        lines += [f"## {section}", "", "| Category | Paste Name(Include Paths) | Dimensions | Reuse Policy | Coloured Target | Note |", "|---|---|---|---|---|---|"]
        lines.extend(grouped[section])
        lines.append("")
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text("\n".join(lines), encoding="utf-8")
    print(f"Wrote {sum(counts.values()):,} rows to {output}")
    print(dict(counts))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

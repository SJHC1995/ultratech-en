#!/usr/bin/env python3
"""Prepare a user-generated 5x5 texture board for the UltraTech audit flow.

This is deliberately a *preparation* step, not an importer.  It accepts one
external source image, requires actual detected grid borders, creates the 25
normalized tiles and an audit report, then leaves the batch in
``tmp/texture_audit`` for visual/OCR review and the required MCP second audit.
No source-controlled texture is overwritten by this script.
"""

from __future__ import annotations

import argparse
import json
import shutil
import sys
from datetime import datetime
from pathlib import Path
from typing import Any


ROOT = Path(__file__).resolve().parents[1]
IMAGE_STUDIO_ROOT = ROOT / "tools" / "image_studio"
if str(IMAGE_STUDIO_ROOT) not in sys.path:
    sys.path.insert(0, str(IMAGE_STUDIO_ROOT))

from ultratexture.audit import audit_sprite_sheet, write_audit_report
from ultratexture.core import clear_light_edge_background, make_grid, split_sprite_sheet


def write_json(path: Path, value: Any) -> None:
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Slice and audit a user-generated UltraTech 5x5 texture sheet without importing it."
    )
    parser.add_argument("--wave", type=Path, required=True, help="Wave JSON containing exactly one selected sheet.")
    parser.add_argument("--source", type=Path, required=True, help="User-generated 5x5 source PNG.")
    parser.add_argument("--sheet", type=int, default=1, help="Sheet number in the wave JSON (default: 1).")
    parser.add_argument(
        "--tile-size",
        type=int,
        default=32,
        choices=(16, 32, 64, 128),
        help="Normalized output size for each cell (default: 32). Use 16 for fluid still/flow textures.",
    )
    parser.add_argument(
        "--border-inset-ratio",
        type=float,
        default=0.02,
        help="Fraction trimmed inside each detected cell border before resize (default: 0.02).",
    )
    parser.add_argument(
        "--batch-id",
        default="",
        help="Audit directory name. Defaults to <wave>-external-<date>-<sheet>.",
    )
    parser.add_argument(
        "--transparent-background",
        action="store_true",
        help="Clear only edge-connected light checkerboard residue after slicing.",
    )
    parser.add_argument("--ocr-threshold", type=float, default=0.50)
    arguments = parser.parse_args()

    wave_path = arguments.wave if arguments.wave.is_absolute() else ROOT / arguments.wave
    source = arguments.source.resolve()
    if source.suffix.lower() != ".png" or not source.is_file():
        raise SystemExit(f"Source must be an existing PNG: {source}")
    wave = json.loads(wave_path.read_text(encoding="utf-8"))
    selected = next(
        (sheet for sheet in wave.get("sheets", []) if int(sheet.get("sheet", 0)) == arguments.sheet),
        None,
    )
    if selected is None:
        raise SystemExit(f"Sheet {arguments.sheet} was not found in {wave_path}")
    if int(selected.get("columns", 0)) != 5 or int(selected.get("rows", 0)) != 5:
        raise SystemExit("External texture sheets must use a 5x5 layout.")
    targets = selected.get("targets", [])
    if not 1 <= len(targets) <= 25:
        raise SystemExit(
            f"External texture reconstruction requires 1 to 25 targets, received {len(targets)}."
        )

    default_batch_id = f"{wave.get('wave', wave_path.stem)}-external-{datetime.now():%Y%m%d}-{arguments.sheet:02d}"
    batch_id = arguments.batch_id or default_batch_id
    batch_dir = ROOT / "tmp" / "texture_audit" / batch_id
    if batch_dir.exists():
        raise SystemExit(f"Audit directory already exists; choose a new --batch-id: {batch_dir}")
    batch_dir.mkdir(parents=True)

    copied_source = batch_dir / f"external_{source.name}"
    shutil.copy2(source, copied_source)
    tile_dir = batch_dir / "tiles"
    tiles = split_sprite_sheet(
        copied_source,
        tile_dir,
        columns=5,
        rows=5,
        tile_size=arguments.tile_size,
        prefix=copied_source.stem,
        border_inset_ratio=arguments.border_inset_ratio,
        detect_cell_borders=True,
        require_detected_borders=True,
    )
    cleared = (
        {tile.name: clear_light_edge_background(tile) for tile in tiles}
        if arguments.transparent_background
        else {}
    )
    review_path = make_grid(
        tiles,
        batch_dir / f"{copied_source.stem}_review.png",
        columns=5,
        gap=4,
        background="#151515",
        border=True,
    )
    manifest = ROOT / "tmp" / "texture_rework" / "effective_manifest.json"
    report = audit_sprite_sheet(
        copied_source,
        tiles,
        tile_size=arguments.tile_size,
        require_transparency=arguments.transparent_background,
        ocr_required=True,
        ocr_threshold=arguments.ocr_threshold,
        manifest_path=manifest if manifest.is_file() else None,
        populated_count=len(targets),
        target_resource_ids=[target["resource_id"] for target in targets],
        approved_palette_variant_groups=selected.get("approved_palette_variant_groups", {}),
        allow_opaque_full_cube_edges=not arguments.transparent_background,
    )
    report["external_source"] = str(source)
    report["copied_source"] = str(copied_source)
    report["review_path"] = str(review_path)
    report["cleared_edge_background_pixels"] = cleared
    report["next_gate"] = (
        "Create manual_visual_ocr_review.json for every OCR hit, then run MCP audit_sheet. "
        "Do not import textures until the second audit reports accepted=true."
    )
    write_audit_report(report, batch_dir / "initial_audit_report.json")
    write_json(
        batch_dir / "external_sheet_mapping.json",
        {
            "wave": str(wave_path),
            "sheet": arguments.sheet,
            "batch_id": batch_id,
            "source": str(source),
            "targets": [
                {
                    "slot": index,
                    "resource_id": target["resource_id"],
                    "texture_path": target["texture_path"],
                    "tile_path": str(tiles[index - 1]),
                }
                for index, target in enumerate(targets, start=1)
            ],
        },
    )
    print(f"Prepared external board: {batch_dir}")
    print(f"Review image: {review_path}")
    print(f"Initial accepted: {report.get('accepted')}")
    print(f"OCR hits: {len(report.get('source', {}).get('ocr', [])) + sum(len(tile.get('ocr', [])) for tile in report.get('tiles', []))}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

#!/usr/bin/env python3
"""Build a protected-aware 10-sheet / 250-texture UltraTech rework wave."""
from __future__ import annotations

import argparse
import json
import re
from pathlib import Path

import runpy

SHEET_SIZE = 25
SHEETS_PER_WAVE = 10
PROTECTED = re.compile(
    r"^(?:gui|font|entity|models)/|"
    r"(?:^|/)(?:water_wheel|windmill|animal_mill|animal_power_millstone|"
    r"research_terminal|research_wooden_table|advanced_star_chart_map|star_chart|"
    r"space_travel_scene_|assembly_target_body_|planet_|spacecraft_navigation_console)",
    re.IGNORECASE,
)


def material_mode(name: str) -> tuple[str, str]:
    if "fluid_container" in name or name.endswith("_tank"):
        return "fluid_container_palette", "fluid_container_template"
    if re.search(r"_(?:dust|powder|ingot|nugget|plate|rod|wire|cable|gear)$", name):
        return "mineral_derivative_palette_3", "mineral_derivative_template"
    return "none", "new_semantic_asset"


def english_description(name: str, mode: str) -> str:
    human = name.replace("_", " ")
    if mode == "fluid_container_palette":
        return f"industrial canister containing {human}, visible colored fluid window, no text"
    if mode == "mineral_derivative_palette_3":
        if name.endswith(("_dust", "_powder")):
            return f"loose granular pile of {human}, transparent background, no container"
        if name.endswith(("_ingot", "_nugget")):
            return f"cast metal form of {human}, industrial material icon"
        return f"fabricated industrial material form of {human}"
    return f"UltraTech industrial item texture: {human}, clear functional silhouette, no text"


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--wave", type=int, default=1)
    parser.add_argument("--output", type=Path, default=Path("tmp/texture_rework/waves/wave-001.json"))
    args = parser.parse_args()
    root = args.root.resolve()
    manifest_module = runpy.run_path(str(root / "scripts/build-texture-rework-manifest.py"))
    # The effective runtime inventory grew to 10,487 when the verified
    # endgame-animation resource set was added. Keep wave selection aligned
    # with the manifest's count assertion so it cannot silently skip assets.
    manifest = manifest_module["build_manifest"](root, 10_487)
    eligible = [
        entry for entry in manifest["entries"]
        if entry["status"] == "pending"
        and entry["asset_kind"] == "standard_32"
        and not PROTECTED.search(entry["texture_path"])
        and entry["consumer_status"] == "referenced"
    ]
    # Material/template assets are deliberately first: one 250-asset wave can reuse
    # the same three mineral forms or one container silhouette safely.
    eligible.sort(
        key=lambda entry: (
            0 if material_mode(Path(entry["texture_path"]).stem)[0] != "none" else 1,
            entry["category"],
            entry["texture_path"],
        )
    )
    # Accepted resources have already been removed from ``eligible`` via the
    # ledger.  Each newly numbered wave therefore consumes the current head of
    # the remaining queue; applying a historical offset would silently skip
    # unprocessed textures.
    chosen = eligible[: SHEET_SIZE * SHEETS_PER_WAVE]
    sheets = []
    for offset in range(0, len(chosen), SHEET_SIZE):
        entries = chosen[offset : offset + SHEET_SIZE]
        groups: dict[str, list[int]] = {}
        targets = []
        for index, entry in enumerate(entries, 1):
            name = Path(entry["texture_path"]).stem
            mode, family = material_mode(name)
            groups.setdefault(family, []).append(index)
            targets.append(
                {
                    "tile": index,
                    "resource_id": entry["resource_id"],
                    "texture_path": entry["texture_path"],
                    "description": english_description(name, mode),
                    "template_mode": mode,
                }
            )
        modes = {target["template_mode"] for target in targets}
        sheets.append(
            {
                "sheet": len(sheets) + 1,
                "columns": 5,
                "rows": 5,
                "template_mode": modes.pop() if len(modes) == 1 else "none",
                "approved_palette_variant_groups": groups,
                "targets": targets,
            }
        )
    payload = {
        "wave": args.wave,
        "sheet_size": SHEET_SIZE,
        "sheets_per_wave": SHEETS_PER_WAVE,
        "protected_rule": PROTECTED.pattern,
        "eligible_total": len(eligible),
        "selected_total": len(chosen),
        "sheets": sheets,
    }
    output = args.output if args.output.is_absolute() else root / args.output
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(payload, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"wave={args.wave} eligible={len(eligible)} selected={len(chosen)} sheets={len(sheets)} output={output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

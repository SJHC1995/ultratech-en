#!/usr/bin/env python3
"""Synchronize only reviewed endgame animation resources into build/resources/main.

Used for client smoke testing while Gradle is snapshotting the project's very
large generated-resource tree. Normal project-wide DataGen remains the source
of truth; this script copies only the current animation change surface.
"""

from __future__ import annotations

import json
import re
import shutil
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
CATALOG = ROOT / "src/main/java/com/halfsword/ultratech/content/EndgameTechMaterial.java"
MAIN = ROOT / "src/main/resources/assets/ultratech"
GENERATED = ROOT / "src/generated/resources/assets/ultratech"
BUILD = ROOT / "build/resources/main/assets/ultratech"
PATTERN = re.compile(r'material\("(?P<id>endgame_(?:shadow|quantum|spacetime|cosmic|nihility)_[a-z_]+)"')
CLASSIC_ALLOY_MODELS = (
    "shadow_alloy_ingot",
    "quantum_alloy_ingot",
    "spacetime_alloy_ingot",
    "singularity_alloy_ingot",
    "void_alloy_ingot",
    "cosmic_alloy_ingot",
    "nihility_alloy_ingot",
)
SINGULARITY_ALLOY_COMPONENT_MODELS = (
    "singularity_alloy_plate",
    "singularity_alloy_rod",
    "singularity_alloy_gear",
    "singularity_alloy_ring",
    "singularity_alloy_screw",
    "singularity_alloy_wire",
    "singularity_alloy_cable",
    "singularity_alloy_casing",
)


def copy_tree(source: Path, target: Path) -> int:
    copied = 0
    for file in source.rglob("*"):
        if file.is_file():
            destination = target / file.relative_to(source)
            destination.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(file, destination)
            copied += 1
    return copied


def main() -> int:
    item_ids = [match.group("id") for match in PATTERN.finditer(CATALOG.read_text(encoding="utf-8"))]
    if len(item_ids) != 45:
        raise AssertionError(f"Expected 45 terminal material IDs, found {len(item_ids)}")

    copied = 0
    copied += copy_tree(MAIN / "textures/item/endgame_animated", BUILD / "textures/item/endgame_animated")
    copied += copy_tree(MAIN / "textures/item/alloy", BUILD / "textures/item/alloy")
    for item_id in item_ids:
        source = GENERATED / "models/item" / f"{item_id}.json"
        target = BUILD / "models/item" / source.name
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(source, target)
        copied += 1
    for item_id in (*CLASSIC_ALLOY_MODELS, *SINGULARITY_ALLOY_COMPONENT_MODELS):
        source = GENERATED / "models/item" / f"{item_id}.json"
        target = BUILD / "models/item" / source.name
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(source, target)
        copied += 1

    generated_lang = json.loads((GENERATED / "lang/zh_cn.json").read_text(encoding="utf-8"))
    authored_lang = json.loads((MAIN / "lang/zh_cn.json").read_text(encoding="utf-8"))
    generated_lang.update(authored_lang)
    language_target = BUILD / "lang/zh_cn.json"
    language_target.parent.mkdir(parents=True, exist_ok=True)
    language_target.write_text(json.dumps(generated_lang, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    copied += 1

    print(f"Synchronized {copied} reviewed animation resources into {BUILD}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

#!/usr/bin/env python3
"""Synchronize generated models for the terminal Creative tab animation strips.

This mirrors the EndgameTechMaterial branch in ModItemModelProvider so resource
output remains usable if the project-wide DataGen task is unavailable.
"""

from __future__ import annotations

import json
import re
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
CATALOG = ROOT / "src/main/java/com/halfsword/ultratech/content/EndgameTechMaterial.java"
OUTPUT = ROOT / "src/generated/resources/assets/ultratech/models/item"
PATTERN = re.compile(r'material\("(?P<id>endgame_(?:shadow|quantum|spacetime|cosmic|nihility)_[a-z_]+)"')


def main() -> int:
    item_ids = [match.group("id") for match in PATTERN.finditer(CATALOG.read_text(encoding="utf-8"))]
    if len(item_ids) != 45:
        raise AssertionError(f"Expected 45 terminal material IDs, found {len(item_ids)}")
    OUTPUT.mkdir(parents=True, exist_ok=True)
    for item_id in item_ids:
        model = {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"ultratech:item/endgame_animated/{item_id}_animated"},
        }
        (OUTPUT / f"{item_id}.json").write_text(json.dumps(model, indent=2) + "\n", encoding="utf-8")
    print(f"Synchronized {len(item_ids)} animated Endgame Tech item models")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

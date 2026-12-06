#!/usr/bin/env python3
"""Audit UltraTech font resources and every code point used by localization."""

from __future__ import annotations

import json
import sys
from collections import Counter
from pathlib import Path

try:
    from fontTools.ttLib import TTFont
except ImportError as exc:
    raise SystemExit(
        "fonttools is required. Install it with: python -m pip install fonttools"
    ) from exc


ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src" / "main" / "resources" / "assets"
FONT_FILE = ASSETS / "ultratech" / "font" / "ultratech_terminal_fallback.ttf"
FONT_JSONS = (
    ASSETS / "minecraft" / "font" / "default.json",
    ASSETS / "minecraft" / "font" / "uniform.json",
    ASSETS / "ultratech" / "font" / "ultratech_terminal.json",
)
LANG_DIR = ASSETS / "ultratech" / "lang"
REPORT = ROOT / "output" / "font-glyph-audit.json"

CRITICAL_TEXT = (
    "UltraTech Industrial terminals Blueprint decode core Research complete Low compute "
    "Single-person game Multiplayer Game Options Exit Game "
    "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 "
    "SECTION !?.,:;+-=*/()[]{}<>_@#$%^&|~`'\""
)


def resource_path(provider: dict) -> Path | None:
    file_name = provider.get("file")
    if not file_name:
        return None

    namespace, separator, path = file_name.partition(":")
    if not separator:
        namespace, path = "minecraft", namespace

    if provider["type"] == "ttf":
        if path.startswith("font/"):
            raise ValueError(
                f"TTF provider '{file_name}' includes an invalid 'font/' prefix. "
                "Minecraft adds that prefix itself."
            )
        return ASSETS / namespace / "font" / path
    if provider["type"] == "bitmap":
        return ASSETS / namespace / "textures" / f"{path}.png"
    return None


def read_localized_characters() -> Counter[str]:
    characters: Counter[str] = Counter(CRITICAL_TEXT)
    for language_file in LANG_DIR.glob("*.json"):
        data = json.loads(language_file.read_text(encoding="utf-8"))
        for value in data.values():
            if isinstance(value, str):
                characters.update(value)
    return characters


def font_codepoints(path: Path) -> set[int]:
    font = TTFont(path, lazy=True)
    supported: set[int] = set()
    for table in font["cmap"].tables:
        if table.isUnicode():
            supported.update(table.cmap)
    return supported


def main() -> int:
    problems: list[str] = []
    for font_json in FONT_JSONS:
        data = json.loads(font_json.read_text(encoding="utf-8"))
        for provider in data["providers"]:
            try:
                path = resource_path(provider)
            except ValueError as exc:
                problems.append(f"{font_json.relative_to(ROOT)}: {exc}")
                continue
            if path and not path.exists():
                problems.append(
                    f"{font_json.relative_to(ROOT)}: missing {provider['type']} asset "
                    f"{path.relative_to(ROOT)}"
                )

    if not FONT_FILE.exists():
        problems.append(f"Missing primary UltraTech UI font: {FONT_FILE.relative_to(ROOT)}")
        supported = set()
    else:
        supported = font_codepoints(FONT_FILE)

    characters = read_localized_characters()
    examined = []
    missing = []
    for char in sorted(characters, key=ord):
        if char in "\n\r\t":
            continue
        item = {
            "codepoint": f"U+{ord(char):04X}",
            "character": char,
            "occurrences": characters[char],
            "primary_font": ord(char) in supported,
        }
        examined.append(item)
        if not item["primary_font"]:
            missing.append(item)

    REPORT.parent.mkdir(exist_ok=True)
    REPORT.write_text(
        json.dumps(
            {
                "font": str(FONT_FILE.relative_to(ROOT)).replace("\\", "/"),
                "examined_glyphs": len(examined),
                "missing_from_primary_font": missing,
                "glyphs": examined,
            },
            ensure_ascii=False,
            indent=2,
        ),
        encoding="utf-8",
    )

    if missing:
        problems.append(
            f"{len(missing)} localized glyph(s) are absent from the primary font. "
            f"See {REPORT.relative_to(ROOT)}."
        )

    if problems:
        print("FONT AUDIT FAILED")
        print("\n".join(f"- {problem}" for problem in problems))
        return 1

    print(
        f"FONT AUDIT PASSED: {len(examined)} localized glyphs checked individually; "
        f"report: {REPORT.relative_to(ROOT)}"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())

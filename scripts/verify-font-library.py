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
FONT_FILE = ASSETS / "ultratech" / "font" / "lato_regular.ttf"
FALLBACK = FONT_FILE.with_name("ultratech_terminal_fallback.ttf")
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
    if not FONT_FILE.with_name("lato_ofl.txt").is_file():
        problems.append("Missing Lato license")
    for font_json in FONT_JSONS:
        data = json.loads(font_json.read_text(encoding="utf-8"))
        providers = data["providers"]
        if ([p.get("id") or p.get("file") for p in providers[:3]] != [
                "minecraft:include/space", "ultratech:lato_regular.ttf",
                "ultratech:ultratech_terminal_fallback.ttf"]
                or providers[1].get("skip") != " "):
            problems.append(f"{font_json.name}: expected vanilla space, Lato, then Noto Sans SC")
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

    if not set(range(33, 127)).issubset(supported):
        problems.append("Lato must cover every printable ASCII character except space")
    fallback = font_codepoints(FALLBACK) if FALLBACK.exists() else set()
    if not all(cp in fallback for cp in (0x4E2D, 0x6587)):
        problems.append("CJK fallback unavailable")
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
            "primary_font": char != " " and ord(char) in supported,
            "covered": char == " " or ord(char) in supported or ord(char) in fallback,
        }
        examined.append(item)
        if not item["covered"]:
            missing.append(item)

    REPORT.parent.mkdir(exist_ok=True)
    REPORT.write_text(
        json.dumps(
            {
                "font": str(FONT_FILE.relative_to(ROOT)).replace("\\", "/"),
                "examined_glyphs": len(examined),
                "missing_from_primary_font": [it for it in examined if not it["primary_font"]],
                "missing_from_chain": missing,
                "glyphs": examined,
            },
            ensure_ascii=False,
            indent=2,
        ),
        encoding="utf-8",
    )

    if missing:
        problems.append(
            f"{len(missing)} localized glyph(s) are absent from the bundled fonts. "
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

# UltraTech Font Library

UltraTech replaces Minecraft's default and uniform fonts with a readable CJK-capable
industrial UI face. The primary typeface is Noto Sans SC, bundled as
`assets/ultratech/font/ultratech_terminal_fallback.ttf`.

The font definitions retain the original Minecraft space, bitmap-symbol, and Unihex
providers as fallbacks. This keeps private-use icons, rare Unicode, and vanilla layout
control glyphs intact while all normal Latin and Chinese text uses the UltraTech face.

`scripts/verify-font-library.py` is the source-of-truth audit. It checks every
character used by UltraTech's `zh_cn.json` and `en_us.json`, plus the critical vanilla
menu and terminal strings. It also rejects invalid TTF resource paths and missing font
assets. The detailed per-character result is written to
`output/font-glyph-audit.json`.

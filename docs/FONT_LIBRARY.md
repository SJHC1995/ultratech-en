# UltraTech Font Library

UltraTech uses the same spacing and typeface order in Minecraft's default and
uniform fonts and the UltraTech terminal. This affects other mods using these
Minecraft font IDs. No custom text renderer or Modern UI dependency is needed.

1. Minecraft's space provider preserves normal word separation.
2. Lato Regular renders Latin labels and digits at size 11 with 3x oversampling.
   The unmodified font comes from https://github.com/google/fonts/tree/main/ofl/lato
   and ships with its SIL Open Font License in `assets/ultratech/font/lato_ofl.txt`.
3. The existing Noto Sans SC face supplies CJK and other missing glyphs.
4. Vanilla symbol providers and Unifont remain available as fallbacks.

`scripts/verify-font-library.py` checks provider order, ASCII coverage and every
character used by UltraTech's `zh_cn.json` and `en_us.json`, plus the critical vanilla
menu and terminal strings. It also rejects invalid TTF resource paths and missing font
assets. The detailed per-character result is written to
`output/font-glyph-audit.json`.

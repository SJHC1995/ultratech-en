# UltraTech English repository rules

## Purpose

This is the standalone English UltraTech Forge mod repository. It is separate
from the legacy working tree. Source instructions must describe this checkout,
not assume that optional local tooling or old validation logs are present.

## Compatibility invariants

- Keep Minecraft 1.20.1, Forge 47.4.4, Java 17, and the existing Parchment mappings.
- Registry IDs, resource paths, locale keys, config keys, and save/NBT field names
  are compatibility identifiers. Never rename or translate them.
- Keep `zh_cn` resources as English compatibility aliases.
- Modify DataGen producers before regenerating files under `src/generated`.
- Preserve the 30-stage / six-milestone / 700-hour design baseline unless a
  separate gameplay change explicitly authorizes a different budget.

## Authored text

All authored prose, comments, UI strings, scripts, and commit messages must be
English and ASCII-only. Do not conceal untranslated labels with Unicode escapes
or HTML entities. Reject invalid invisible controls as well as non-ASCII text.
User-entered content, functional input recognition, and external data are not
translated merely to satisfy the source policy.

## Repository hygiene

- Do not commit `build/`, `.gradle/`, `run*/`, `logs/`, `tmp/`, or `dist/`.
- `tools/` and `AiImageAudit/` are external/local source trees, not part of this
  repository. The tracked `libs/` jars are separate runtime dependencies.
- Keep tokens, credentials, `.env` files, private keys, and player saves out.
- Do not add generated binary blobs when source fixtures or DataGen suffice.
- Do not delete existing assets or replace them wholesale as a cleanup shortcut.

## Validation

Run independent checks explicitly; one successful build is not a gameplay test:

```powershell
python -m unittest discover -s scripts/tests -v
python scripts/verify-english-text.py
& .\scripts\verify-generated-zh-cn.ps1
& .\scripts\verify-research-branch-tree.ps1
& .\scripts\verify-progression-audit.ps1
.\gradlew.bat build --no-daemon
.\gradlew.bat runGameTestServer --no-daemon
```

Run DataGen when generated content changes. Run the client and inspect relevant
interactions for client/UI changes. Report offline/cache limitations honestly.
`gradlew test` does not execute the separate UltraTexture Studio suite. Do not
report historical Studio test counts as tests run from this repository.

## Commits

Keep each change focused. Use `feat:`, `fix:`, `refactor:`, `docs:`, `chore:`, or
`test:` and explain why the affected behavior needed to change. Do not commit,
push, publish, or deploy merely because a local validation run passed.

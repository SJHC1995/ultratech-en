# UltraTech English repository rules

## Purpose
This repository is the English-only, Claude/Codex-handoff copy of the UltraTech
Forge mod. It is intentionally separate from the legacy working repository so
that automated agents can work on a clean, reproducible tree.

## Hard invariant: compatibility IDs never change
- Registry IDs, resource paths, locale keys, config keys and save/NBT field
  names are compatibility identifiers. Never rename or translate them.
- zh_cn language resources are kept as English aliases; they are not Chinese
  translations any more. Do not delete them and do not restore Chinese text.
- Files under src/generated are generated; regenerate with the project tasks
  instead of editing by hand.

## Authored text: English, ASCII-only
- All authored prose (source comments, UI text, docs, scripts, commit messages)
  must be English and ASCII-only.
- Do not hide non-English text behind Unicode escapes; the validation grep must
  stay clean.
- User-entered content and external data are exempt from this rule.

## Repository hygiene
- Never commit build outputs, runtime directories, caches, backups or local
  tooling (uild/, .gradle/, un*/, logs/, 	mp/, dist/, 	ools/,
  AiImageAudit/).
- Keep the repository free of secrets (tokens, keys, credentials, .env).
- Do not add binary blobs when a source or generated artifact will do.

## Validation before committing
- gradlew build or the project's CI-equivalent task passes.
- gradlew test passes (the Studio test suite).
- A repository-wide non-ASCII scan of authored text returns zero findings.

## Commit style
- One logical change per commit.
- Prefixes: eat:, ix:, efactor:, docs:, chore:, 	est:.
- Describe why, not just what; reference affected modules when useful.

# UltraTech English migration - 2026-12-06

## Verified scope

Final audit: **22,339 text files; 0 findings**.

The active, editable first-party text tree is English and ASCII-only. The audit
checks source, scripts, documentation, authored resources, generated resources,
and tool sources. It also parses JSON values and checks escaped CJK text, so
untranslated labels cannot pass merely by being written as Unicode escapes.

The final source-file count and findings are recorded in
`tmp/english-migration-final-audit.json`. Run the same gate again after editing:

```powershell
python scripts/verify-english-text.py
```

This is a source-text boundary, not a claim that every byte on disk is ASCII.
Excluded material includes third-party dependencies, binary images/fonts/models,
installed runtimes, historical release artifacts, signed manifests, local caches,
player data, and migration backups. The script documents its exclusion rules.
Text baked into pre-existing images has not been OCR-translated by this task.

## Language and compatibility changes

- UltraTech DataGen now emits English for both `en_us` and the retained `zh_cn`
  compatibility path. It no longer reloads authored Chinese overrides.
- The authored locale pair contains 7,749 equal English entries. The generated
  pair contains 18,292 equal entries. The packaged union contains 20,349 entries.
- AiImageAudit's locale pair contains 71 equal English entries, including in the
  rebuilt independent jar and the root project's development dependency.
- Legacy `zhName` fields/accessors and locale IDs remain stable API/schema names;
  their display values are English. Registered IDs and saved-data keys are stable.
- UltraTexture Studio defaults to English and normalizes old locale selections
  to English. Its language action no longer cycles back to a Chinese UI.
- The website uses authored English translations even with old stored browser
  locale preferences. The desktop harness and its installer configuration select
  English. Studio installer task descriptions were rewritten in English.
- Existing Unicode user input is not erased. Functional character-recognition
  ranges remain executable rules. Legacy external folder identities and command
  input aliases use explicit character codes, never untranslated display labels.
- The CDK command retains its original accepted legacy inputs and redemption
  state key while displaying English audio names. Accepted input tokens must not
  be translated as if they were explanatory prose.

## Data and documentation repairs

- Corrected engineering-unit text to ASCII forms such as `deg C`, `ohm`,
  `kg/m^3`, `mPa*s`, and `N*m`.
- Re-serialized the historical CSV exports with a CSV writer to preserve quoting,
  row counts, and their 16-column / 21-column schemas.
- Used existing English catalog titles for the industrial archive and mirrored
  the English Patchouli resources into the legacy locale path.
- Removed BOMs and migration-introduced whitespace in touched text files.
- Added an English root README and `CLAUDE.md`. Manually rewrote the two short
  development entries and the Studio architecture handoff.
- Historical long-form prose is explicitly marked as an automated English
  migration draft. It has **not** received line-by-line editorial review or fresh
  verification of its empirical claims. Do not publish it as a reviewed English
  paper without that work. Original text is retained in local migration backups.
- Existing damaged archive labels and OCR evidence are represented with explicit
  ASCII code-point notation where their original text was not recoverable.

## Validation evidence

| Check | Observed result |
| --- | --- |
| Installed skill environment check | Passed: Minecraft 1.20.1, Forge 47.4.4, Java 17, Parchment 2023.06.26-1.20.1 |
| `runData` | Exit 0 |
| Root `runData build` | Exit 0; 11m 32s |
| Root `build runClient` in `run-english-smoke` | Exit 0; 9m 40s; English main menu and both mod entries observed; normal Quit Game shutdown |
| Final command-alias compatibility `build` | Exit 0; 1m 27s |
| Independent AiImageAudit build | Exit 0; 49s |
| Studio unit suite | 221 tests passed; 146.792s; Qt offscreen |
| English locale-alias audit | Passed for authored, generated, and AiImageAudit resources |
| Literal language-key audit | 8,042 references; zero missing keys in either 20,349-key merged locale |
| Research-tree audit | Exit 0; 194 research entries; mandatory branch and Genesis gates passed |
| Progression audit | Exit 0; 700-hour design baseline; zero errors and zero warnings |
| Packaged jar locale inspection | English ASCII values and alias equality passed |
| PowerShell parser check | Zero errors in the migrated script set |
| External JavaScript syntax | 12 files passed `node --check` |
| Inline HTML scripts | Six scripts parsed successfully |

Local evidence includes `tmp/english-migration-*-build.log`,
`tmp/english-migration-studio-tests-final.log`, the final audit JSON, and bounded
client screenshots under `tmp/english-migration/`. These files are local
diagnostics, not release payloads.

The client smoke run used an isolated English game directory with the minimal
dependency stack, not the user's saves or the complete optional integration
modpack. Main-menu startup, resource loading, mod metadata, and normal shutdown
were checked. No in-world inventory/research interaction or multiplayer test was
performed in this migration. Development-account Realms authorization and stock
sound/shader warnings were non-fatal; they were not represented as resolved.

## Handoff and unfinished work

Read `../CLAUDE.md` first, then the owning implementation rather than relying on
historical plans. Studio Phase 3 remains unfinished: a passing unit suite does
not prove unified cross-entry idempotent billing/history settlement.

No commit, push, blog publication, paid image generation, or Studio installer /
portable release was performed by this migration. Old installers and the older
`ultratech-2.0.0-demo-all.jar` were not rebuilt into English releases. The current
mod build is `build/libs/ultratech-2.0.0-demo.jar`; the independent audit build is
`AiImageAudit/build/libs/aiimageaudit-1.1.0-all.jar`.

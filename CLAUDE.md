# UltraTech engineering handoff

## Start here

This is a large, actively edited Forge mod, not a Fabric project. Preserve all
pre-existing changes. Read `AGENTS.md`, `README.txt`, the relevant content catalog,
its registry consumers, and the nearest working implementation before editing.
Do not infer missing APIs, stage rules, or third-party registry IDs.

All first-party source text, generated descriptions, UI text, scripts, and
documentation must be English and ASCII-only. Do not conceal untranslated prose
with Unicode escapes. Existing locale IDs and file paths are compatibility IDs;
`zh_cn` resources are retained as English aliases, not Chinese translations.
Executable Unicode character recognition is not display text.

Legacy `zhName` accessors and locale IDs are compatibility identifiers; their
display values are English. External archive-folder names are not renamed by
this migration. A few PowerShell defaults construct those existing filesystem
identities from character codes, so old sample locations still work without
embedding non-English prose in source. User-entered prompts and local databases
are user data, not authored interface translations.

## Exact platform

| Component | Required value |
| --- | --- |
| Minecraft | 1.20.1 |
| Forge | 47.4.4 |
| Java | 17 |
| Mappings | Parchment 2023.06.26-1.20.1 |
| Main namespace | com.halfsword.ultratech |
| Mod ID | ultratech |

Read the actual `gradle.properties` and `build.gradle` for current versions and
dependencies. Do not silently change the existing Maven group spelling, registry
names, translation keys, saved-data keys, or network message IDs.

The installed `ultratech-forge-1-20-1` skill defines the project workflow. On this
machine, the environment check is:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Microsoft\jdk-17.0.20.8-hotspot'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
& "$env:USERPROFILE\.codex\skills\ultratech-forge-1-20-1\scripts\check-forge-env.ps1"
```

Use a different installed Java 17 path on another machine. Do not require the
current Windows user profile or embed local credentials in distributable files.

## Repository and resource ownership

- `src/main/java/com/halfsword/ultratech/content/`: authoritative content catalogs.
- `registry/`: existing `DeferredRegister` registries and their consumers.
- `datagen/`: recipes, language, models, loot, structures, and other generated data.
- `blockentity/`, `menu/`, `screen/`, `network/`: machine state and client/server UI.
- `src/main/resources/`: authored assets and data.
- `src/generated/resources/`: generated assets and data; fix their producer first.
- `docs/`: static blog, plans, historical research, and development records.
- `scripts/`: audits, content exporters, texture processing, and packaging tools.
- `libs/AiImageAudit-1.1.0.jar`: pinned independent client audit companion.
- `src/gametest/`: text fixtures for real-server inventory safety regressions.
- `scripts/tests/`: standard-library regression tests for repository checks.
- Companion/tool source trees (`AiImageAudit/`, `tools/image_studio/`, and the
  desktop harness) are intentionally outside this standalone repository.

This snapshot is a full checkout. Other clones can use sparse checkout or a
partial clone. Before treating a missing
asset as an implementation defect, inspect `git sparse-checkout list` and fetch
or materialize its path. Source resources override generated resources at the
same runtime path; inspect the resource-copy configuration before fixing a
duplicate. Do not directly patch only a generated JSON file.

## Gameplay invariants

Keep the existing 30-stage industrial progression and six milestones. The
700-hour figure is a design baseline, not a measured playthrough guarantee.
Mechanical strain / SU, steam, FE, heat, chemical energy, and research FloPS have
different semantics. Do not collapse them into an interchangeable numeric pool.

Research uses explicit player ownership, prerequisite IDs, and saved completion
state. Most industrial stages split the original research budget into a mainline
share and two mandatory branch shares. The split happens after the whole-stage
runtime floor is applied. Integer division remainder belongs to the mainline.
Alternative mainline entries are alternatives, not cumulative extra charges.
Do not regress a player's already unlocked stage during migration.

Magic integrations participate in progression through existing research and
integration catalogs. Check actual installed dependencies and optional-mod
conditions; do not invent an item ID, pressure API, gas capability, or recipe
serializer because a design document names one.

## Recent fixes to preserve

1. `StageResearchPlan.computeAllocationFor` owns the runtime allocation. Research
   entry costs and progression audits consume the same allocation.
2. An active research task keeps its initiating player. Opening the terminal does
   not transfer ownership. Selection packets require the matching open menu.
3. AiImageAudit defaults to an inventory overlay. Full-screen review retains the
   original creative tab, tab page, search, scroll position, and GUI dimensions.
4. Consecutive reviews reuse the original inventory framebuffer rather than
   photographing the review window itself.
5. Animated texture checks operate on a metadata-selected sprite frame, not the
   entire vertical animation strip.
6. A passing review transaction closes pending rework records, preserves review
   history, and allows a later failure to supersede an older passing badge.

These are implementation notes, not proof that every multiplayer or GUI path
has been manually tested. Recheck the latest validation report and game logs.

## AiImageAudit dependency handling

The independent companion's source tree is not included here. Build it in its
own source repository before replacing the pinned local runtime dependency.
Do not run `Push-Location AiImageAudit` assuming this checkout contains it.

The root project consumes `libs/AiImageAudit-1.1.0.jar` using ForgeGradle
`fg.deobf("local.aiimageaudit:AiImageAudit:1.1.0")`. Confirm that version against
the current build files before copying a new artifact. A production obfuscated
jar placed directly in the userdev `run/mods` folder can fail with mapping-related
`NoSuchMethodError`. Avoid loading two copies of the same mod.

Review data belongs under the active game directory's `texture_audit/`, including
the SQLite database, screenshots, thumbnails, and JSON/CSV exports. Never package
a player's audit database, saved worlds, account tokens, or API settings.

## Validation commands

Run Gradle jobs sequentially for the same project. Concurrent `runData`, `build`,
and `runClient` jobs have previously contended for Gradle file-hash locks.

```powershell
.\gradlew.bat runData --no-daemon
.\gradlew.bat build --no-daemon
& .\scripts\verify-language-keys.ps1
& .\scripts\verify-generated-zh-cn.ps1
& .\scripts\verify-research-branch-tree.ps1
& .\scripts\verify-progression-audit.ps1
python scripts/verify-english-text.py
python -B -m unittest discover -s scripts/tests -v
.\gradlew.bat runGameTestServer --no-daemon -Dultratech.textureSmokeClient=true
```

The historical `verify-generated-zh-cn.ps1` filename is retained for command
compatibility; its contract is English locale-alias parity.

For runtime changes, also launch `runClient` and inspect the relevant interaction
and `latest.log`. Do not call a successful compilation an in-game test. Research
changes need missing-prerequisite, missing-energy, interruption/resume, owner,
dimension, and multiplayer checks. Audit UI changes need keyboard input, cancel,
pass/fail persistence, repeated review, and creative-state restoration checks.

GameTests run against actual block entities in `run-gametest/`, not player saves;
their classes are excluded from the distributable mod jar. They are not run by
the default Gradle `test` task. CI runs them explicitly.

For external Studio work, run its own suite in its own repository. Historical
Studio test counts are not validation of this mod snapshot. Preserve AiMaMi,
strategy presets, single-request sheets, OCR gating, and billing contracts when
working on that separate tool.

## Texture and release boundaries

Ordinary item/block assets target crisp 32x32 pixel art. Animated strips and
UV-bound assets keep their intended layouts. Do not resize GUI, fonts, entities,
models, star maps, navigation scenes, water wheels, windmills, animal mills, or
research-terminal assets as part of an unrelated migration. Text translation
does not authorize rewriting binary image/font/model files.

Texture generation must be followed by OCR, alpha, crop, duplicate, consumer,
and semantic checks. Do not mark an unresolved OCR hit as accepted. Metal dust
icons have no containers. Use approved shape reuse and recoloring where specified.

Publishing, wallet spending, signing, and pushing releases are separate actions.
Do not claim a release or upload occurred unless its command and outcome were
actually observed. Never fabricate Ed25519 signatures or redistribute third-party
mods without checking their packaging requirements.

## Documentation evidence

Historical articles include reported sample counts, user-provided provenance,
and community anecdotes. They are not automatically verified research evidence.
Preserve the distinction between original work, derivative work, recipe edits,
and upstream assets. In particular, do not attribute the entire Stars Beneath
modpack to the author merely because the author developed community additions.
Keep source references and uncertainty; do not invent issue numbers or quotes.

## Before handing off

For an independent preview refactor, start with
`docs/PREVIEW_REFACTOR_HANDOFF.md` and `docs/REFACTOR_PLAN_2026-12-06.md`.
The first deliverable is a read-only review. Current local fixes and extraction
are not on the remote until explicitly committed and pushed. Industrial
megastructure designs and current-code client validation are not accepted by
the server regression results alone.

The English migration record is `docs/ENGLISH_MIGRATION_2026-12-06.md`. Historical
long-form prose is marked as an automatic migration draft, not a fully reviewed
English publication. Studio Phase 3 and cross-entry idempotent settlement remain
unfinished even though the English migration's 221-test unit run passed.

Inspect `git diff --check`, the English-text audit, locale key/alias checks, and
the relevant build/test output. State which commands actually passed, what was
not run, and which behavior remains uncertain. Keep stable IDs and technical
meaning; changing the language must not change recipes or progression budgets.

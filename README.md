# UltraTech

An industrial and space-technology mod for Minecraft Forge 1.20.1. UltraTech
connects materials, mechanical power, energy, chemistry, agricultural processing,
planetary exploration, and remote deployment through staged progression.

[Website](https://sjhc1995.github.io/ultratech/index.html) | [Engineering handoff](CLAUDE.md)

## Exact platform

- Minecraft 1.20.1; Forge 47.4.4; Java 17.
- Parchment 2023.06.26-1.20.1.
- Mod ID: `ultratech`; main package: `com.halfsword.ultratech`.
- GeckoLib is required. Read `build.gradle` for exact dependency versions.
- Optional integrations include JEI and The One Probe.

The project is under active development. Plans are not proof of implemented or
manually validated behavior. The 30-stage, six-milestone, 700-hour progression
is a design baseline, not a measured playthrough guarantee.

## English-only source policy

Editable first-party text must be English and ASCII-only: comments, UI labels,
generated descriptions, scripts, and documentation. Do not hide untranslated
prose in Unicode escapes. Existing `zh_cn` paths remain English compatibility
aliases. Keep registry IDs, saved-data keys, API contracts, and resource paths
stable. Functional Unicode input-recognition ranges are executable rules, not
untranslated display text.

This policy does not rewrite third-party binaries, fonts, images, installed
dependencies, signed release archives, local caches, or player saves.

## Main systems

- Early industry: water wheels, windmills, shafts, transmission, steam power.
- Energy and computation: FE networks, wireless power, separate research FloPS.
- Materials: metals, alloys, silicon, salt, petroleum, chemicals, and components.
- Traditional production: pottery, smelting, and manual early-stage processing.
- Agricultural industry: sorghum, rubber, oil palm, castor, sisal, jojoba, and more.
- Space: navigation, probes, planetary environments, relays, orbital computation.
- Deployment: planning data, terminals, resource requests, robot operations.
- Research: mainline progression, mandatory branches, integrations, archives.

## Repository layout

| Path | Responsibility |
| --- | --- |
| `src/main/java/com/halfsword/ultratech/content/` | Authoritative staged catalogs |
| `registry/` under the Java package | Existing DeferredRegister registries |
| `datagen/` under the Java package | Recipes, language, models, loot, structures |
| `blockentity/`, `menu/`, `screen/`, `network/` | Machine state and client/server UI |
| `src/main/resources/` | Authored assets and runtime data |
| `src/generated/resources/` | DataGen outputs included in the resource set |
| `docs/` | Static website, development records, research, plans |
| `scripts/` | Audits, exporters, packaging, texture processing |
| `libs/AiImageAudit-1.1.0.jar` | Pinned independent client audit companion |
| `src/gametest/` | Text fixtures for isolated real-server regressions |
| `scripts/tests/` | Standard-library quality-gate regressions |

This standalone snapshot is a full checkout. Other clones may use sparse
checkout; check that setting before declaring a resource missing.
Authored resources override generated resources at the same runtime path. Fix
the DataGen producer rather than editing generated JSON alone.

## Development and validation

Read `AGENTS.md`, use the installed UltraTech Forge skill, and run its environment
check before mod work. Import the repository as a Gradle project. Run Gradle
tasks sequentially to avoid cache-lock contention:

```powershell
.\gradlew.bat genIntellijRuns
.\gradlew.bat runData --no-daemon
.\gradlew.bat build --no-daemon
.\gradlew.bat runClient --no-daemon
```

Useful audits:

```powershell
python scripts/verify-english-text.py
python -B -m unittest discover -s scripts/tests -v
& .\scripts\verify-language-keys.ps1
& .\scripts\verify-generated-zh-cn.ps1
& .\scripts\verify-research-branch-tree.ps1
& .\scripts\verify-progression-audit.ps1
& .\scripts\verify-industrial-assets.ps1
```

The historical `zh_cn` audit command now verifies English alias parity. A build
is not a manual gameplay test. Inspect the actual interaction and logs when
changing menus, ownership, rendering, processing, or synchronization.

The real-server regression suite runs in a disposable `run-gametest/` world:

```powershell
.\gradlew.bat runGameTestServer --no-daemon -x downloadAssets -Dultratech.textureSmokeClient=true
```

Its Java classes are development-only and excluded from the distributable jar.
The headless server does not need client language, sound, or texture downloads.
`gradlew test` alone is not evidence that those GameTests ran. The separate
UltraTexture Studio test suite is not included in this repository.

See [the current quality review](docs/QUALITY_REVIEW_2026-12-06.md) for confirmed
defects, validation limits, and the proposed first-playtest priorities.

## Content completeness

Items need registration, display names, models, textures, creative-tab placement,
and applicable recipes. Blocks additionally need blockstates, block/item models,
drops, and mining tags. Machines need block entities, menus, screens, synchronized
data, automation contracts, processing data, and relevant JEI/TOP presentation.
Fluids need types, source/flowing variants, buckets, blocks, textures, and names.
World generation must use the existing feature and biome-modifier architecture.

For purple/black assets, raw translation keys, missing drops, or broken menus,
trace the complete registration/resource chain first.

## Independent audit mod

AiImageAudit source and Studio source are maintained outside this checkout;
there is no tracked `AiImageAudit/` or `tools/image_studio/` subproject here.
Build the companion in its own source repository when updating the pinned jar.
Its jar must pass through ForgeGradle's
`fg.deobf` pipeline in the UltraTech development client. Do not load the raw
production jar through `run/mods`, or load duplicate copies. Consult `CLAUDE.md`
and the current build files for artifact names and versions.

Audit records belong to the active game's `texture_audit/` directory. Never
package player worlds, audit databases, account tokens, or API configuration.

## Documentation and provenance

Start with `docs/index.html` and `CLAUDE.md`. Historical documents retain their
paths. Preserve distinctions between original assets, derivative additions,
recipe edits, and upstream work. Reported archive counts and community anecdotes
need source verification before being cited as established evidence. Never
invent issue numbers, quotes, upload results, signatures, or test outcomes.

# 2026-07-24: Fusion assembly infrastructure and client integrations

This is a historical development entry. It describes the changes and validation
reported on 2026-07-24, not a fresh verification of today's installed client.

## Update summary

The Extended Crafting and Mystical Agriculture integration was organized as an
independent, data-driven family of **512 UltraTech items**. Its recipes do not
depend on the previously defined technology-fusion or science-magic families.
DataGen produces the catalog:

| Category | Count |
| --- | ---: |
| Essence and crop fusion materials | 140 |
| Singularity and endgame fusion materials | 110 |
| Large-workbench components | 100 |
| Cross-mod process-chain materials | 80 |
| Fusion machines and device modules | 50 |
| Fusion consumables and catalysts | 32 |

For entries, research mappings, external inputs, and processing facilities, see
the [Extended Crafting and Mystical Agriculture catalog](./ULTRATECH_EXTENDED_AGRICULTURE_FUSION_CATALOG.md).

## Assembly infrastructure

- L2-L5: controlled crafting grids from 4x4 through 7x7.
- L6: an 8x8 integrated assembly platform.
- L7: a 9x9 integrated assembly platform.
- L8: UltraTech's own 10x10 Genesis assembly platform. Do not assume an external
  mod provides an unverified 10x10 API; this platform belongs to UltraTech.
- Precision Assembly Line: 5x3x5, taking high-density endgame batches from stage 19.
- Industrial Assembler: 7x5x7, taking Genesis and megastructure-controller batches
  from stage 25.

The controller binds a research owner when placed. Operation checks both stage
and the associated research entry; automated pipe input must not bypass that gate.

## Client integration record

The entry recorded these targets and their supporting libraries in the local
Forge 1.20.1 client:

- Extended Crafting, Mystical Agriculture, and Cucumber.
- Mekanism, Thermal Expansion, Thermal Foundation, CoFH Core,
  PneumaticCraft: Repressurized, and Ender IO.
- Re:Avaritia and Avaritia: Integration.
- Botania, Blood Magic, Draconic Evolution, Brandon's Core, and CodeChicken Lib.
- Astral Sorcery Community Edition, built from public Forge 1.20.1 source.
- Curios, Patchouli, Guideme, and other required libraries.

The recorded installation used locally built Avaritia: Integration and Astral
Sorcery Community Edition artifacts. Installation records and SHA-512 hashes
were kept in `run/mods/ultratech-extension-manifest.json`, outside committed source.

The Gradle `runClient` environment uses Parchment userdev remapping. A third-party
Mixin remapping failure there is not sufficient evidence that the same artifact
fails in a standard Forge launcher instance. AE2 remained a disabled local
candidate, not a hard dependency of this assembly integration; standard-launcher
validation was left as a separate task.

## Validation recorded at the time

- `runData --no-daemon`: passed.
- `build --no-daemon`: passed.
- `verify-extended-agriculture-fusion.ps1`: passed checks for 512 items, category
  quotas, research mappings, conditional recipes, L2-L8, and both assembly lines.
- Research-tree, progression, recipe-archetype, and recipe-manifest audits: passed.

The update retained the 30-stage, six-milestone, 700-hour design baseline.

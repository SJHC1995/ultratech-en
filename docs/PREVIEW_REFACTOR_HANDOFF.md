# Independent preview refactor handoff

Prepared: 2026-12-06, Asia/Taipei.

## Purpose

The owner intends to obtain an independent preview review before broader
refactoring. The first deliverable should be read-only analysis and a bounded
migration proposal, not an automatic rewrite of this repository.

Read `AGENTS.md`, `REPO_RULES.md`, `CLAUDE.md`, the installed Forge skill when
available, [the quality review](QUALITY_REVIEW_2026-12-06.md), and
[the incremental plan](REFACTOR_PLAN_2026-12-06.md). Inspect owning source rather
than treating those reports as proof of current behavior.

## Current handoff boundary

- Local checkout: `C:/ultratech-en`; branch `codex/stabilize-first-playtest`.
- Reviewed base: `c6685d8f1cc9008feccaa62a1fe22a64c4f607aa`.
- Repairs, test infrastructure, documentation and the first extraction are local
  uncommitted changes. No push or hosted CI run has been performed. A reader of
  the remote repository alone cannot yet see this local work.
- The prior dirty state includes staged removal of Python bytecode cache entries
  from the Git index. Local bytecode copies were retained. Do not treat the dirty
  tree as permission to reset, clean or discard any existing change.
- Raw validation logs and pre-extraction source copies are in ignored local
  `tmp/` paths. They may not exist in another clone. Reproduce the commands there;
  do not invent access to local logs or cite old counts as freshly executed tests.
- An older development client was running during planning. It was not stopped,
  restarted or accepted as a test of the new extraction. Current-code client
  inspection is still pending.

## Implemented and checked locally

The quality review records reproduced fixes for book loss, partial tree tapping,
optional recipe audit eligibility, multi-product output loss, tagged-fluid
consumption/extraction, tagged-output capacity, status-field synchronization and
kiln fuel quick-move behavior.

The first extraction introduces one internal `util/ItemOutputInventory` owner
for output packing. Ordinary process machines and plant controllers delegate
capacity checks and insertion to it. It allocates on copies, merges exact item/
NBT stacks first, respects slot/item limits and commits no slots if a requested
output batch cannot fit. It is not an atomic transaction over recipe inputs,
fluids, FE or arbitrary external capabilities. Domain costs and tick ordering
were not redesigned.

The current local build and all 28 server GameTests passed, including the
original 20 and eight output-packing cases. One case covers 750 deterministic
layouts against an independent capacity model. Fifteen Python repository tests
also passed. Locale aliases, research-tree and progression audits exited 0.
The jar excludes development tests. These results do not establish full play,
complete multiplayer, acceptable megastructure design or full mod compatibility.

## Owner decisions that are not negotiable cleanup targets

- Minecraft 1.20.1, Forge 47.4.4, Java 17 and existing Parchment mappings stay.
- Keep all registry IDs, resource/recipe IDs, NBT keys and locale identifiers.
- Preserve 30 stages, six milestones and the 700-hour design baseline. The last
  is a design figure, not a measured playthrough duration.
- FE, mechanical energy, steam and player-owned research FloPS are not one pool.
- Editable source, UI text and documents remain English and ASCII-only.
- Existing industrial megastructures are explicitly not accepted by the owner
  as authentic or complete. Do not preserve their current appearance or mechanics
  merely because they exist, and do not replace them without a process/structure/
  port/runtime design and a separate acceptance decision.
- Do not add content, redesign assets, change balance, rewrite save formats or
  replace registration architecture under the label of code cleanup.

## Required preview deliverable

1. Map the real dependencies among catalogs, registries, DataGen, recipes,
   block entities, menus, screens, networking, capabilities and saved data.
2. Separate confirmed defects, reproduced regressions, unverified risks,
   duplicated rules and deliberate domain differences. Include source pointers.
3. Propose a responsibility map and at most three independently testable first
   migrations. State files, invariants, consumer impact, save/wire compatibility
   and rollback for each. Do not propose a universal machine engine by default.
4. Explain which current code remains in place and why. File size alone is not
   evidence that a class should be split.
5. Provide an acceptance matrix and list any gameplay decisions that need the
   owner. No code edits or regeneration are part of this first preview deliverable.

## High-value next investigations

Subsequent local batch 2 work is described in
`REFACTOR_BATCH_2_2026-12-06.md`: canonical input allocation and private prepared
completion now have a 43-case passing server suite. This supersedes the earlier
28-test baseline for that scoped work, not the remaining gameplay/GUI acceptance
limits. Recipe-change progress ownership and arbitrary-capability transactions
are not solved by those results.

The final batch 2 build/server suite passed all 43 tests; the owner explicitly
deferred human in-game review. Continue with build, automatic regressions and
static checks unless the owner later requests game review. Do not treat a
stopped smoke client as a crash or an accepted visual/gameplay test.

- Confirmed transport concern: raw integer menu data crosses vanilla signed
  16-bit packets. Design full-width synchronization and overflow-safe display
  scaling together; audit every affected menu before changing wire indices.
- Recipe transaction coverage is incomplete. Reproduce input overlap, changed
  recipe selection, full recovery-output, tagged fluid/container transfer and
  interleaved automation cases before declaring a general solution.
- Preserve special rules for retained plantation inputs, catalyst cycles,
  infuser interruption loss, kiln fuel and biomass generation until characterized.
- The shared item allocator does not replace formed-multiblock verification.
- A fresh-world stages 1-4 route, real-player ownership/reload checks and measured
  active/idle factory profiles still need acceptance evidence.

## Reproduction commands

Use Java 17, the correct project directory, and sequential Gradle invocations:

```powershell
python -B -m unittest discover -s scripts/tests -v
python -B scripts/verify-english-text.py
.\gradlew.bat build runGameTestServer --offline --daemon --console=plain -x downloadAssets -Dultratech.textureSmokeClient=true
```

The offline command uses this machine's dependency cache. A fresh clone may need
an online setup. DataGen must run for changes to generated content; no DataGen
producer or generated recipe was changed in the first extraction. Client and
target interactions must be verified before calling a runtime change complete
or preparing a release. Never close a player's client to manufacture a test.

## Cable work now takes priority

The owner redirected work to cable quality. Read
[Cable system review and bounded rebuild plan](CABLE_SYSTEM_REVIEW.md) before
changing rendering or transport. It records source-confirmed topology,
geometry and thermal/FE defects, plus same-version Mekanism and EnderIO
references. The subsequent shared-edge implementation and its verification
are tracked in [Cable batch 1](CABLE_EDGE_BATCH_1.md). Bundle-aware rendering,
network caching, transfer recovery and thermal migration remain open.

The menu full-width synchronization candidate is suspended. Its unfinished
sources are archived under ignored `tmp/refactor-menu-sync/suspended-source/`;
the previous source baseline and protocol 1 were restored. The 47-test pre-fix
run reproduced three failures. The 54-test candidate was not executed and must
not be treated as accepted. See `REFACTOR_BATCH_3_MENU_SYNC.md`.

## Consolidated remaining-work inventory

Read [the remaining-work backlog](REMAINING_WORK_BACKLOG.md) for the consolidated
61-item inventory, including cable, menu, processing, structure, research,
networking and delivery work. It separates confirmed bugs, unverified risks,
design work, missing acceptance evidence and owner decisions. The source-confirmed
wireless control paths now have an approved owner/admin policy and a bounded
local repair; live multiplayer/operator-list acceptance remains outstanding.

The latest local cable baseline passed build and 54 server GameTests plus the
15 Python regressions. Those results supersede earlier scoped test totals, not
the unverified client, multiplayer, integration or physical-structure surfaces.
The inventory itself changes no production behavior and authorizes no push.

## Wireless access batch 1: latest local baseline

Read [wireless access batch 1](WIRELESS_ACCESS_BATCH_1.md) and its
[same-purpose reference review](WIRELESS_OWNERSHIP_REFERENCE_REVIEW.md).
Placement assignment stays unchanged; menu/config requests no longer reassign
ownership. Owner or permission-level-2 administrators may configure, with current
menu/entity checks and guarded hub/card actions. Request delta addition is bounded.

The pre-fix run had 14 failures in 72 tests; the fixed 72-test suite passed, then
the expanded final suite passed all 75 tests with build exit 0. The 15 Python
regressions also passed. Runtime audit: 194 research entries, 20 integration
links, 6 milestones and 0 findings. Existing FE/FloPS accounting, tick methods,
save fields, packet codecs and protocol 1 are retained.

These results supersede the earlier 54-test server baseline, not the suspended
54-test MENU candidate. The backlog keeps 61 tracked IDs with R01/R02 locally
completed and 59 open. No client/live-network acceptance, DataGen change,
ownership-transfer feature, commit, push or release is implied. Ordinary machine
IO, processing interruption/recipe-lock policy and other cable work remain open.

## Conduit interaction batch 1: latest local baseline

Read [conduit interaction batch 1](CONDUIT_INTERACTION_BATCH_1.md). Valid bundle
edits consume only for actual new installations or higher-tier upgrades; refused
edits cannot place an adjacent bundle. Old upgrade inputs are intentionally
consumed. Ordinary drops recover one plain item per installed kind/tier and the
missing pickaxe harvest tag is fixed. Legacy explosion-context recovery and
creative deletion remain unchanged.

The red server run reproduced 10 failures in 86 tests. After the fixes and six
extra coverage tests, build and all 92 server GameTests passed. DataGen exited 0,
changing exactly the bundle loot table and pickaxe tag. All 15 Python regressions
passed; the English/ASCII scan checked 22,139 files with zero findings.

This supersedes the wireless batch's 75-test verification baseline, not its
ownership contract. The inventory retains 61 IDs: 5 locally completed, 56 open.
No render/collision/model-sync, heat or residual-buffer implementation is implied.
Client review remains deferred; no commit, push or release was performed.

## Conduit visual batch 1: local foundation, client acceptance deferred

Read [the visual batch report](CONDUIT_VISUAL_BATCH_1.md). Immutable per-kind
snapshots drive a Forge static chunk model and a shared cuboid source for mesh,
selection and collision. Fixed face ports avoid peer membership remapping;
straight runs have no repeated central enclosure. Copper and steel electric
jackets differ physically; other material art is provisional. Modes, opposite
faces, external sockets and tier couplings affect the render-only snapshot.

Final build and all 105 server tests passed. The opt-in Forge DataGen model audit
passed 385 cases and 32,730 quads without a game window or GL context. Run it with
`scripts/check-conduit-model.ps1`, not the archived failed raw-JVM prototype.
All 15 Python regressions pass; the full ASCII scan checked 22,141 files with
zero findings, followed by final changed-file checks. The jar has the loader and
matching generated models, not test classes, retired parts or extracted DLLs.

C06/C08/C09/C10 now describe acceptance gaps, not absent source implementations.
The backlog keeps 61 IDs, 56 open and 5 previously completed; no visual item was
closed merely on the strength of a preview or headless test. Real model-loader
registration, atlas, lighting, target selection, late join and resource reload
remain unaccepted. Heat, residuals, topology caching and machine IO are unchanged.
No client, commit, push or release was performed.

# UltraTech incremental refactor plan

Date: 2026-12-06, Asia/Taipei.
Checkout: `C:/ultratech-en`.
Branch: `codex/stabilize-first-playtest`.

## Objective and boundaries

Replace duplicated behavioral rules with small, testable owning implementations.
Do not equate smaller files, more interfaces, or more content with better play.
Each batch must have a narrow contract, regression evidence and an independent
rollback path. Existing uncommitted work belongs to the baseline, not to cleanup.

The source inspection found 682 Java files, including development tests, with
104 block-entity classes, 43 menus, 45 screens, seven recipe classes and 54
DataGen classes. `ModRecipeProvider` has 8,046 lines. These counts locate work;
they do not by themselves establish defects or justify moving every class.

Preserve Minecraft 1.20.1, Forge 47.4.4, Java 17 and the existing mappings. Keep
all registry/resource IDs, NBT keys, recipe IDs, 30 stages, six milestones, and
the 700-hour design budget. Keep FE and research FloPS separate. Preserve
English/ASCII source and compatibility locale aliases. No automatic commit,
push, publication, dependency upgrade, texture replacement or save migration.

## Execution order

| Batch | Owning area | Work | Exit gate |
| --- | --- | --- | --- |
| 0 | Baseline and rollback | Capture current dirty state, preserve touched source files, verify exact environment and existing regressions | Existing failures distinguished from changes; no destructive reset |
| 1 | Item-output packing | Extract existing merge-first allocation; use it for preflight and insertion in ordinary industrial machines and plant controllers | Original 20 GameTests plus packing regressions pass; inputs, NBT, stack limits and output counts preserved |
| 2 | Recipe input and completion | Inventory ingredients, tag overlap, fluid contracts and energy costs; plan complete batches before consumption; migrate one family at a time | Insufficient input, insufficient energy, full output and reload never duplicate or lose material |
| 3 | Menu transport | Inventory raw integer fields and custom packet users; design full-width transport and overflow-safe scaling; migrate a bounded menu family first | Actual packet round trips at 32,767, 32,768, 65,535, 65,536 and high capacities; menu open/update/close and UI checks pass |
| 4 | Domain responsibilities | Move water treatment, catalysis, plantations and special failure behavior behind tested existing contracts | No universal machine superclass rewrite; domain regressions and save compatibility pass |
| 5 | Playable slice and performance | Complete a fresh-world stages 1-4 route; exercise automation and multiplayer ownership; profile representative active and idle factories | Reproducible profiles, measured observations and explicit remaining blockers |

Batch 2 does not silently decide whether every interruption pauses or resets a
machine. Domain-infuser interruption loss, kiln fuel use, reusable catalysts,
plantation retained inputs and biomass generation already differ. Preserve those
semantics until their contracts and tests exist; gameplay changes need a separate
decision. Do not introduce a second registry, recipe format or generic execution
framework merely to make the code look uniform.

Batch 3 must inspect `BaseMachineContainer`, all its subclasses and specialized
menus before changing wire indices. Vanilla `ClientboundContainerSetDataPacket`
uses signed 16-bit values; a source-level `int` is not full-width transport.
Changing transport is separate from changing stored FE or machine balance.

## This operation: batch 0 and batch 1 only

User clarification: the existing industrial megastructures are not accepted as
authentic or complete. This batch is consolidation only. Reusing an output
allocator does not validate a megastructure's process design, physical structure,
ports, animation, performance or gameplay. Those need a separate design and
acceptance pass; do not expand them or describe them as finished here.

### Evidence and chosen extraction

`IndustrialProcessMachineBlockEntity` and `PlantMultiblockControllerBlockEntity`
each contain an output-capacity simulator and a separate insertion algorithm.
The first was recently corrected to merge before filling empty slots. The second
still fills empty slots first. The castor loss case has a real two-item recipe;
the current plant-controller catalog does not contain that exact two-item case.
This extraction removes the duplicated rule without claiming a complete formed-
multiblock playtest.

No reusable item-output allocator exists in `util/`. The nearest working helper,
`FluidContainerTransferHelper`, handles player fluid containers, not internal
item-output slots. Extracting the already implemented item packing into a small
`ItemOutputInventory` helper is preferable to repurposing that unrelated code.

### Contract

- Operate only on a declared output range of the existing internal
  `ItemStackHandler`; do not change exposed automation capabilities or faces.
- Calculate on copies. Merge equal item/NBT stacks first, then use empty slots.
- Respect both item stack size and handler slot limits.
- Use one allocation implementation for simulation and commit. A failed batch
  must not partially change output slots. Do not mutate caller-owned results.
- Keep this an internal synchronous inventory operation, not a transaction over
  arbitrary external capabilities, input fluids, FE, callbacks or another tick.
- Preserve the existing placement of item consumption and fluid handling in the
  machine tick. Full recipe atomicity belongs to batch 2, not this extraction.
- Route ordinary processing, plantation/tapping outputs and plant-controller
  item outputs through the owning packing helper; retain domain preconditions.
- Test output holes, multiple products, full outputs, per-slot limits, unstackable
  items, differing NBT and multiple stacks of the same output.

### Files allowed in the first batch

- `util/ItemOutputInventory.java`: extracted internal packing rule.
- The two block entities: replace duplicated allocation bodies with delegation.
- `gametest/ItemOutputInventoryGameTests.java`: direct contract tests in the
  existing development-only namespace.
- This plan and the current quality review: actual evidence and remaining work.

Do not reformat or split the rest of these large classes. Do not edit DataGen
outputs, research data, registries, locale keys, menu transport or resource images.
DataGen is not required for an extraction that changes no generated content.

### Validation

Run Gradle sequentially. The existing isolated server regressions are the
baseline; new tests exercise the extracted rule. Run:

```powershell
.\gradlew.bat runGameTestServer --offline --daemon --console=plain -x downloadAssets -Dultratech.textureSmokeClient=true
.\gradlew.bat build runGameTestServer --offline --daemon --console=plain -x downloadAssets -Dultratech.textureSmokeClient=true
python -B -m unittest discover -s scripts/tests -v
python -B scripts/verify-english-text.py
```

Use the dependency-cached offline profile honestly; it is not proof of a fresh
machine's online setup. Recheck locale aliases, research and progression. Verify
that the release jar excludes development GameTests. Keep logs and source
backups in ignored `tmp/refactor-output-packing/`.

Client verification is required before marking the batch release-ready. An
existing development client was observed running at planning time. Do not stop,
restart, remotely control or count that older process as validation of new code.
Until an isolated current-code client check is completed, report client GUI and
formed-multiblock inspection as pending, even if server tests pass.

### Rollback and stop conditions

Save the two current block-entity files before editing them. Record the dirty
Git status and current diff; do not reset the branch or overwrite previous fixes.
If a batch fails, compare only the first-batch changes with these snapshots.
Removing a new helper requires reverting its delegates together; never leave
half of a migration in place.

Stop expanding scope if an unexpected gameplay cost, save-layout dependency,
third-party capability contract, or required client action appears. Record it
for the owning later batch instead of silently building another abstraction.

## Execution record

- Planning and exact environment check: complete.
- Baseline server regressions: exit 0; all 20 passed in the current checkout;
  `tmp/refactor-output-packing/baseline-server.log`.
- First-batch extraction: implemented; two block entities delegate to the same
  packing implementation. An unused private single-output capacity check was
  removed after confirming that it had no callers.
- Build and extended server regressions: exit 0; all 28 required GameTests passed
  in 2m 53s. The eight new contract tests include 750 deterministic layouts
  compared with an independent capacity model. Runtime progression: zero findings.
- Python repository tests: exit 0; 15 passed. Locale alias, research-tree and
  structural progression checks each exited 0.
- Authored-text audit: exit 0; 22,122 files, zero findings before the preview
  handoff addition. Final changed-file checks also cover subsequent documentation.
- The release jar contains the shared helper and excludes development GameTests.
- Current-code client and formed-multiblock inspection: pending.
- No commit or push has been authorized or performed.

Batch 1 has server-side evidence, but is not release-ready until current-code
client verification is completed. Batch 2 was subsequently authorized and its
scoped input/prepared-completion work is recorded in
[the second-batch report](REFACTOR_BATCH_2_2026-12-06.md). Batches 3-5 have not
been implemented. See [the preview review handoff](PREVIEW_REFACTOR_HANDOFF.md)
before expanding scope.

During batch 2, the owner explicitly deferred in-game human review. Current
acceptance is build, automated server regressions and static audits. Do not
launch more review sessions without a later request or claim physical/visual
megastructure acceptance from that limited test scope.

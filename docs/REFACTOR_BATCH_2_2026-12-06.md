# Batch 2: industrial input allocation and prepared completion

Date: 2026-12-06, Asia/Taipei.
Scope: local `ultratech-en`, existing stabilization branch and uncommitted baseline.

## Contract before implementation

IndustrialProcessRecipe matches each counted ingredient independently, while two
consumers greedily shrink slots. Overlapping alternatives can reuse one unit in
matching or consume a scarce item needed by a later requirement. Fluid inputs
are also checked independently, allowing repeated entries to share the same
stock. These are source findings to reproduce, not a claim that current catalog
recipes deliberately contain duplicate entries.

Extract one pure input planner used by recipe matching and both existing
consumers. Counted ingredients must receive a feasible allocation without
double-counting; broad alternatives must not starve narrower requirements.
Repeated fluid demands reserve against a copied stock together. Recipe fluid
entries keep their existing fluid-ID contract, and leftover stacks keep NBT.

For ordinary processing, prepare input remainders and complete item/fluid outputs
on private copies before changing real inventories or tanks. Reject preparation
without partial resource changes. Commit only on the same server thread, against
the existing internal handlers with non-mutating change callbacks. This is not
a distributed transaction or rollback mechanism for arbitrary external mods.

Retain per-tick FE payment, energy/FloPS separation, interruption behavior, kiln
fuel rules, catalyst-cycle costs, infuser failure loss and retained plantation
inputs. Do not retrofit a universal engine. Do not change public Forge capability
signatures, recipes, registries, stage budgets, NBT keys, models or textures.

Megastructure authenticity and physical acceptance remain explicitly out of
scope. Plant-controller consumption may use the same allocation rule without
being described as a completed industrial megastructure.

## Test and rollback boundary

Preserve current touched source under ignored `tmp/refactor-inputs/` before
editing. Add server regressions using explicitly synthetic datapack-like recipes
for overlaps/duplicate demands; do not present these as existing catalog cases.
Temporary test recipes must be restored synchronously in `finally`.

Keep the existing 28 server and 15 Python regressions. Cover insufficient total
stock, overlapping alternatives, exact deduction, full output, absent energy,
metadata preservation, catalysts and infuser interruptions. Verify generated
research/locale/progression contracts without editing generated content.

Build and run GameTests sequentially with Java 17 and the cached offline profile.
RunClient and target interaction evidence are separate from server tests. Do not
close or count a preexisting player client as validation of new code.

## Explicit limitations

- Per-tick FE already spent before an interruption is not refunded.
- This batch does not redesign legacy progress ownership when a recipe changes.
  A future additive save-field decision needs its own migration tests.
- Special plantation and failure-output rules are characterized, not unified
  into ordinary input consumption.
- The owner explicitly deferred in-game human review during this batch. Do not
  launch further game-review sessions or count automated server tests as a visual
  acceptance. Formed-multiblock and full integration acceptance also remain open.
- No automatic commit, push, release, dependency upgrade or publication.

## Evidence

- `ProcessInputInventory` now owns pure counted-item and fluid allocation.
  Item alternatives use integral capacities, not an expanded unit list; matching
  and consumption use the same allocation. Fluid requests reserve sequentially
  against copied stock, including repeated requests for the same fluid.
- Ordinary process machines and the plant-controller consumer prepare item and
  fluid input remainders plus whole outputs on private copies. Failed preparation
  does not partially commit stock. Existing per-tick FE charging remains separate.
- Fluid output preflight uses the real fill operation on copies instead of a
  second handwritten simulation. Controller typed extraction retains full NBT
  and simulation semantics, distinct from recipe fluid-ID consumption.
- Corrected pre-fix run: 38 GameTests, five failures, Gradle exit 1. See
  `tmp/refactor-inputs/red-corrected.log`. An earlier catalyst fixture incorrectly
  assumed the RUBBER_TREE module received boosts; the fixture was moved to an
  already eligible CASTOR machine without expanding gameplay eligibility.
- First post-fix run: all 38 passed. Final extended run: all 43 passed, Gradle
  exit 0, build/server duration 1m 47s. Runtime progression audit: zero findings.
  See `tmp/refactor-inputs/final-server.log`.
- New coverage includes an independent 288-case item-capacity oracle, shortages,
  exact repeated-fluid deduction, no-power/full-output recovery, copied NBT,
  large-demand arithmetic, catalyst-cycle and infuser-loss controls.
- Two controller-consumer probes use an explicitly synthetic persisted formed
  state before periodic structure validation. They test consumption, not physical
  formation, accepted megastructure design or complete world interaction.
- Existing save-field names and generated content were not changed. Raw backup
  and before/after evidence are ignored local files, not available in a clean clone.
- Static gates: 15 Python tests passed; locale alias, research-tree and progression
  audits each exited 0. The authored-text audit inspected 22,126 files with zero
  findings before the final documentation changes, which were checked separately.
- The release jar contains the canonical input helper and excludes GameTests.
- A separate client was started for a smoke check, but human in-game review was
  then deferred by the owner. The test launch was stopped deliberately; it is
  not a successful client/GUI acceptance and not a newly diagnosed mod crash.
  `runClient` exited 1 as a consequence of that deliberate stop. The separate
  build/GameTest invocation above exited 0. No player's original save was used.
- No commit, push or release was performed.

# UltraTech remaining-work backlog

Inventory updated: 2026-12-08, Asia/Taipei.
Checkout: `C:/ultratech-en`.
Base commit: `c6685d8f1cc9008feccaa62a1fe22a64c4f607aa`, plus local changes.

## Scope and evidence boundary

This is the consolidated known-work inventory for the current mod checkout,
not a claim that every defect in every machine, resource or companion tool has
been found. It contains 61 tracked items: 56 open and 5 locally completed.
Missing tests, design requests and
suspected risks are deliberately separated from confirmed implementation bugs.
An item may require only investigation or documentation, not a code change.

The inventory itself changes no production behavior. R01/R02 and C01-C03 point
to separate implemented batches and their executed verification. The owner
has deferred game review; no client, commit, push or release is authorized here.

### Classification

- BUG: confirmed implementation defect/inconsistency. Source-only findings are
  not presented as executed reproduction tests.
- RISK: a concrete path needing reproduction or measurement before a fix.
- DESIGN: requested functionality or usability work, not a crash claim.
- GAP: missing acceptance, scope, compatibility or reproducibility evidence.
- DECISION: known behavior whose replacement needs an explicit policy choice.
- DONE: locally implemented with scoped regression evidence; residual live
  acceptance remains explicit and does not imply distribution readiness.
- P0: close before other-player multiplayer distribution; not proof of a live
  exploit having been exercised.
- P1: correctness, loss, compatibility or delivery priority for the relevant path.
- P2: design, usability, hardening or measured-performance follow-up.

Tracked totals: BUG=2, DECISION=1, DESIGN=11, GAP=34, RISK=8, DONE=5.
Open priorities: P0=0, P1=36, P2=20. Tracked priorities including DONE remain
P0=1, P1=40, P2=20. No open P0 entry is not proof of multiplayer safety.

## Completed work: do not count these as open again

- Surplus research-book preservation and all-or-nothing tree-tap admission.
- Optional-mod recipe-audit eligibility and companion locale verification.
- Canonical internal output packing, counted input/fluid allocation and prepared
  ordinary completion for the two migrated consumers.
- The scoped tagged-fluid, catalyst/output and kiln fuel quick-move repairs
  described in the earlier reports. They do not establish universal transactions.
- Shared cable edge rules, opposite-face gating, valid alternate loop traversal
  and same-kind external-endpoint exclusion. Internal INPUT/OUTPUT links remain
  non-directional. The rate formula and minimum-position election are unchanged.
- Existing local verification: build and 54 server GameTests passed; 15 Python
  tests passed; the full ASCII scan checked 22,131 files with zero findings,
  followed by changed-document checks. These are previous executed results,
  not freshly rerun by this inventory task.
- Research/progression structural checks and the current server runtime audit
  passed. They do not prove full play, physical formation or every integration.
- Wireless R01/R02: placement ownership retained, configuration/card/menu
  authority enforced and signed request deltas bounded before addition. Latest
  local build and all 75 server GameTests passed; see WIRELESS_ACCESS_BATCH_1.md.
  The final runtime audit reported 194 research entries, 20 integration links,
  6 milestones and 0 findings. Client/live multiplayer acceptance is deferred.
- Conduit C01-C03: actual-change item consumption, upgrade-only validation,
  individual ordinary recovery drops and the missing pickaxe harvest tag.
  DataGen changed exactly two resources; build and 92 server GameTests passed.
  See CONDUIT_INTERACTION_BATCH_1.md. Render/shape work remains open.

The render/shape source defects now have a local implementation and headless
evidence in CONDUIT_VISUAL_BATCH_1.md: build and 105 server tests passed; the
Forge DataGen model audit passed 385 cases/32,730 quads. C06/C08/C09/C10 remain
open as acceptance gaps rather than being described as still-unimplemented
source bugs. Client registration, real redraw and visual usability are deferred.

See [cable batch 1](CABLE_EDGE_BATCH_1.md),
[processing batch 2](REFACTOR_BATCH_2_2026-12-06.md),
[quality review](QUALITY_REVIEW_2026-12-06.md), and the
[suspended menu proposal](REFACTOR_BATCH_3_MENU_SYNC.md).
The unexecuted 54-test MENU candidate is not the passing 54-test CABLE suite.
Production protocol remains 1.

## 1. Cables and transport: C01-C20

| ID | Priority | State | Remaining work | Acceptance / decision | Evidence / owner |
| --- | --- | --- | --- | --- | --- |
| C01 | P1 | DONE | Bundle edits distinguish rejection from no target; refused or repeated edits no longer consume held items or place an adjacent bundle. | Server tests cover count/NBT, survival/creative edits, new kinds and full bundles. General placement/foreign permission hooks are outside this bounded result. See CONDUIT_INTERACTION_BATCH_1.md. | CI.tryAddToBundle; CB.addConduit |
| C02 | P1 | DONE | Existing kinds accept strictly higher valid catalog tiers only; old installed tiers are consumed without refund and held creative stacks are retained. | Catalog matrix, repeated edits, unrelated kinds and face settings pass within the 92-test suite. See DESIGN_DECISIONS.md and CONDUIT_INTERACTION_BATCH_1.md. | CI.tryAddToBundle; CB.addConduit |
| C03 | P1 | DONE | Ordinary loot returns individual plain installed conduits, not an empty shell or consumed upgrade costs. The missing mineable/pickaxe tag is generated. | Actual survival break, repeated break, save/reload/rebuild and one-to-four-kind loot pass. Creative deletion and explosion-context legacy behavior are retained, not newly decided. See CONDUIT_INTERACTION_BATCH_1.md. | BLOCK.getDrops; CB.installedConduitDrops; LOOT; ModOreBlockTagProvider |
| C04 | P1 | RISK | Owner approved persistent runtime residual buffers, but intentional dismantling discards the removed part's residuals without recovery items or refunds. Implementation pending. | Reproduce item/fluid/FE/SU recovery, preserve metadata and tier budgets, and test runtime/reload retention versus intentional-removal loss. Removing one kind must preserve other kinds' buffers. See DESIGN_DECISIONS.md. | CB.moveItems, transferFluids, transferEnergy, transferStrain |
| C05 | P1 | DESIGN | Owner chose genuine heat transport and direct migration of existing thermal conduits, retaining tiers and face settings while disconnecting FE-only endpoints. Implementation is pending. | Inspect real heat contracts before choosing an API/dependency; back up saves before upgrading. Test legacy data, retained configuration and rejected FE-only links; do not replace old heat lines with electrical conduits. See DESIGN_DECISIONS.md. | KIND.THERMAL; BLOCK.canConnectTo; CB.tickServer |
| C06 | P1 | GAP | A Forge dynamic model, DataGen loader and per-kind/tier snapshot are implemented locally. Actual client loader registration, atlas and lighting acceptance remain open. | 385 baked-model cases pass under transformed Forge DataGen; no world traversal in getQuads. Do not treat the synthetic sprite audit as atlas or game acceptance. See CONDUIT_VISUAL_BATCH_1.md. | ConduitBundleModel; ConduitVisualState; MODELS.conduitStorageBlocks |
| C07 | P2 | DESIGN | Copper/steel electric straight, bend, junction, socket and tier-coupling geometry exist. Finished art for other kinds/tiers and actual usability remain unaccepted. | A code preview is available; no oversized enclosure on every straight run. Review materials, sockets and silhouette in game only when review resumes. | ConduitBundleGeometry; ConduitBundleModel; visual batch report |
| C08 | P2 | GAP | Fixed per-kind ports and bounded mixed-lane geometry are implemented. Insertion order and different peer memberships do not compact/remap ports. | 210 straight kind/axis combinations and mixed model cases pass; no eight-kind ordinal indexes a four-slot array. Real mixed-junction selection/usability remains C20 acceptance. | ConduitBundleGeometry.port; ConduitVisualGameTests; model audit |
| C09 | P1 | GAP | Bundle rendering, selection and collision now use the same cuboid source, without changing the other shared-pipe consumers. | 64 electric masks and 385 baked-model cases verify bounds. Actual client targeting/lighting remains deferred; the original 6/16 versus 4/16 source mismatch is no longer the implementation. | ConduitBundleGeometry; BLOCK.getShape/getCollisionShape; visual tests |
| C10 | P1 | GAP | Initial/delta render tags, ModelData and redraw requests exist; counters are excluded and identical snapshots reuse data. Live delivery/reload acceptance remains open. | Server hook/round-trip and tick identity tests pass. Verify late join, reconnect, chunk transitions and F3+T on a real client when allowed; no protocol bump was introduced. | CB.getUpdateTag/getUpdatePacket/handleUpdateTag/getModelData; visual batch report |
| C11 | P2 | RISK | Each member searches the component before checking whether it is controller. | Instrument BFS counts first. Compare a sound smaller-neighbor prefilter, memoization and persistent ownership; preserve election and item remainders. No unmeasured TPS claim. | CB.tickServer; collectNetwork |
| C12 | P1 | RISK | Discovery has no explicit loaded-chunk boundary contract. Forced loading is suspected, not demonstrated. | Verify owning lookup behavior and test boundaries. Approve loaded-only semantics before changing reachability; no stale controller or forced chunk loads. | CB.collectNetwork; forEachExternalEndpoint; BLOCK.canConnectTo |
| C13 | P2 | GAP | Any endpoint/topology cache needs a complete invalidation lifecycle. | Placement/removal, wrench edits, kind/tier edits, capability invalidation and chunk changes must invalidate the right component and endpoints. | CB; future cache owner |
| C14 | P1 | RISK | Redstone output face orientation needs characterization. | Six-direction getSignal/getDirectSignal tests with enabled/disabled faces, ordinary redstone blocks and bundle neighbors. Do not assume the suspected inversion is confirmed. | BLOCK.getSignal; CB.updateRedstone |
| C15 | P2 | DESIGN | Owner chose to reset fractional item-transfer timing on actual network split/merge; implementation pending. Do not preserve dormant old-node remainders that could later revive. | Test affected-controller/member state, repeated reconfiguration and low-rate recovery. Timing resets must not delete stock/buffers or occur on every ordinary search/save/reload. Keep election and rate formulas. See DESIGN_DECISIONS.md. | CB.itemRemainders; collectNetwork; transferItems |
| C16 | P2 | RISK | Highest milli-SU rates are close to signed-int capacity. The current nihility value still fits. | Add arithmetic bounds before adding multipliers or accumulation. Current 2,097,152,000 is not a reproduced overflow; test boundary calculations. | KIND.strainMilliRate; TIER; strain capability |
| C17 | P2 | RISK | Transfer counters mark all component members dirty repeatedly. | Measure save/dirtying cost and decide which counters require persistence before reducing updates. Preserve reporting correctness. | CB.setNetworkTransfer |
| C18 | P2 | DESIGN | Owner approved individual-kind removal: return its current-tier conduit, preserve other kinds/settings, and discard only the removed kind's residuals. Implementation pending. | Define safe controls; test tier-correct returns, no recovery of consumed upgrade inputs and no loss of remaining kinds/buffers. No residual-recovery item or empty-buffer prerequisite. See DESIGN_DECISIONS.md. | PIPE.use; CI; CB |
| C19 | P1 | GAP | Cable tests do not yet cover every transport kind and endpoint lifecycle. | Expand beyond the FE/item slice: fluid, gas, SU, advanced energy and actual redstone endpoints; test empty/full/partial/mode-change/recovery cases. | cable GameTests; CB |
| C20 | P2 | GAP | Cable rendering, actual targeting, lighting and mixed-bundle interaction remain unaccepted. | Perform explicit client checks only when the owner resumes game review. Server tests do not establish visual quality. | cable batch report; cable GameTests |

C01-C03 are locally implemented and headless-verified in
[the interaction report](CONDUIT_INTERACTION_BATCH_1.md), with a red run of
86 tests/10 failures and a final passing 92-test suite. Consuming the old conduit
on an approved upgrade is intentional; refused operations consume nothing.
Special break/removal variants beyond the scoped regressions still need their
own acceptance. C04 does not assume
every simulation mismatch is necessarily a malicious or invalid handler.

## 2. Menus and presentation: M01-M06

| ID | Priority | State | Remaining work | Acceptance / decision | Evidence / owner |
| --- | --- | --- | --- | --- | --- |
| M01 | P1 | BUG | Raw menu integers cross vanilla signed-short transport and can be truncated. | Resume the bounded implementation with real encode/decode tests at 32767, 32768, 65535, 65536 and high/signed values; include init, deltas and reopen. | BASE; StageMachineMenu; IndustrialProcessMachineMenu; suspended menu report |
| M02 | P1 | BUG | Bar and percentage multiplication can overflow before division. | Wide intermediate arithmetic, bounded results, zero/negative maxima and high capacities; do not change stored values or units. | BASE.progressScaled, energyScaled, progressPercent; specialized menus |
| M03 | P1 | GAP | All menu fields need a width/unit/consumer inventory before full migration. | Cover independent ContainerData users as well as base subclasses. The earlier proposal only targeted two families, not all menu classes. | menu directory; suspended menu report |
| M04 | P1 | GAP | Changed wire layout needs an explicit matching-build compatibility contract. | Decide version gating with the chosen transport, test reopen and mixed builds. Do not independently activate the archived protocol-2 proposal. | ModNetwork; suspended menu report |
| M05 | P2 | DESIGN | Missing blocked reasons should be filled precisely rather than showing only idle progress. | Inventory existing diagnostics, then cover actual ingredient/fluid/energy/research/structure/biome/output causes through language keys and synchronization. | PROCESS; IndustrialProcessMachineScreen; ResearchTerminalScreen |
| M06 | P2 | GAP | GUI scaling, long English text, controls, focus and reopen state need interaction acceptance. | Cover representative affected families when game review resumes. This is missing evidence, not a claim that every screen is broken. | menu and screen directories |

M01/M02 were reproduced in the suspended menu work. Its candidate was archived,
then source and protocol 1 restored; the defect is still open. Cable tests do
not repair or accept menu transport.

## 3. Processing, automation and persistence: P01-P10

| ID | Priority | State | Remaining work | Acceptance / decision | Evidence / owner |
| --- | --- | --- | --- | --- | --- |
| P01 | P1 | DESIGN | Owner chose to lock an active batch to its recipe until completion or manual cancellation, rather than automatically switching recipes. Implementation pending. | Persist compatible recipe identity; power/input resets keep the lock, output-only blockage keeps lock and progress. Test change/cancel/complete/reload and characterize legacy/missing-recipe fallbacks. See DESIGN_DECISIONS.md. | PROCESS.serverTick/findRecipe; PLANT.tickServer |
| P02 | P1 | DESIGN | Owner settled ordinary interruption behavior: power loss or missing inputs reset progress, output-only blockage pauses, and unload/restart preserves recipe lock/progress without offline catch-up. Implementation/verification pending. | Check actual conditions after load, preserve stocks and separate special domain costs. Do not treat unload as power loss, cancellation or dismantling. Test combined blockers and persistence; see DESIGN_DECISIONS.md. | PROCESS; PLANT; processing batch 2 report |
| P03 | P1 | DESIGN | Owner requested a complete reference-backed machine IO lifecycle, not piecemeal defaults. Keep new/legacy logistics left input/right output; use independent all-face FE input for ordinary consumers as the traced engineering baseline. Implementation pending. | Deliver the complete profile/roles/UI/transfer/config-copy/save/sync/invalidation/authority chain in MACHINE_AUTOMATION_REFERENCE_REVIEW.md. Preserve prior owner policies, later player edits and special machine contracts; no fake unsupported ports or wholesale framework import. | PROCESS.getCapability; PLANT.getCapability |
| P04 | P1 | GAP | Prepared internal completion is not a transaction across arbitrary external handlers or re-entrant callbacks. | Add callback/interleaved-automation cases before extending its scope; reject or document unsupported contracts instead of promising universal atomicity. | ItemOutputInventory; ProcessInputInventory; PROCESS; PLANT |
| P05 | P1 | GAP | Container/tank interactions need a complete conservation matrix. | Test partial fills/drains, stacked containers, full inventory, NBT, returned containers and simulation/execute differences. Failure must not partially mutate resources. | FluidContainerTransferHelper; FluidContainerItemCapabilityProvider |
| P06 | P2 | GAP | Special recipe costs have limited, not exhaustive domain regressions. | Expand catalysts, infuser interruption loss, retained plantation inputs, kiln fuel and biomass generation tests before extracting domain responsibilities. | PROCESS; processing batch 2 report |
| P07 | P2 | RISK | Industrial recipe lookup scans the recipe collection while ticking. | Profile active/idle factories before indexing/caching. Preserve input selection, multiple matching recipes and datapack-reload invalidation. | PROCESS.findRecipe; PLANT.findRecipe |
| P08 | P2 | GAP | Capability, conversion and displayed-unit contracts need a cross-system map. | Trace FE, milli-SU, heat, fluids/gases and FloPS. Identify real mismatches; do not label every conversion defective by analogy with THERMAL. | api, blockentity and menu directories |
| P09 | P1 | GAP | Machine persistence needs legacy and malformed-data fixtures. | Missing fields, old arrays, bad indices, interrupted batches and unload/reload must have defined behavior without duplication, deletion or stage rollback. | blockentity directory; PlayerResearchSavedData |
| P10 | P2 | DESIGN | Industrial authenticity needs chain-by-chain material/process evidence. | Trace inputs, intermediates, energy, byproducts and recovery routes for selected redesigns. Do not invent sample recipes or claim 257 packs were empirically reviewed. | content directory; ModRecipeProvider |

P01 is a concrete progress-identity risk, not yet a reproduced free-processing
case. P02 and P03 deliberately distinguish established behavior from an approved
replacement; do not homogenize every machine in a cleanup patch.

## 4. Multiblocks and megastructures: G01-G07

| ID | Priority | State | Remaining work | Acceptance / decision | Evidence / owner |
| --- | --- | --- | --- | --- | --- |
| G01 | P1 | DESIGN | The existing industrial megastructure designs are explicitly not accepted by the owner. | Specify individual process, shape, materials, ports, capacity and failure behavior before replacing or expanding them. Choose the first structures deliberately. | preview handoff; PLANT; SciFiMegastructureControllerBlockEntity; SuperconductingFactoryControllerBlockEntity |
| G02 | P1 | GAP | Consumer tests do not establish physical structure formation. | Build real valid and invalid structures in tests. The prior persisted formed=true consumption fixture is not structure-validation evidence. | ProcessInputGameTests; MultiblockStructureValidator; processing batch 2 report |
| G03 | P1 | GAP | Rotation, part and port requirements need negative formation tests. | Supported rotations/mirroring, missing parts, wrong-tier ports, facing and controller requirements produce correct formation or specific diagnostics. | multiblock directory; MultiblockPortBlockEntity |
| G04 | P1 | GAP | Port ownership and unlinking need lifecycle verification. | Two competing controllers, structure changes, controller removal, saved formed state and chunk reload must leave no stale or dual owner. Missing coverage is not proof of an exploit. | PLANT; MultiblockPortBlockEntity |
| G05 | P1 | GAP | Aggregate port throughput/capacity needs independent accounting tests. | Extra ports must not duplicate resources or bypass the approved controller budget. Specify accepted port counts and shared storage behavior. | PLANT; MultiblockControllerBlockEntity; MultiblockPortBlockEntity |
| G06 | P2 | DESIGN | Structure visuals should communicate the actual industrial process and interfaces. | Functional inlet/outlet, thermal, transmission and maintenance details must match the approved structure; protect excluded assets. Client acceptance stays deferred. | MODELS; multiblock directory |
| G07 | P2 | RISK | Large-structure validation and port scanning need measured profiles. | Measure active, idle, invalid and chunk-boundary structures before changing polling/caching. Verify invalidation after any optimization. | PLANT; SciFiMegastructureControllerBlockEntity; multiblock directory |

## 5. Research, packets and multiplayer: R01-R08

| ID | Priority | State | Remaining work | Acceptance / decision | Evidence / owner |
| --- | --- | --- | --- | --- | --- |
| R01 | P0 | DONE | Local wireless access batch preserves placement ownership and removes menu/packet reassignment; owner/admin-only configuration includes direct hub binding, card edits and stale menus. | Build and 75 server GameTests pass. Live two-player/operator-list review is deferred; not an anti-grief or trusted-mod API restriction. See WIRELESS_ACCESS_BATCH_1.md. | WirelessPowerBlock; WIRELESS.canConfigure/createMenu; WirelessPowerMenu; both wireless packets |
| R02 | P1 | DONE | Wireless signed deltas are bounded before addition, preserving the existing 0..2,000,000,000 target range without long overflow. | Long.MIN_VALUE, Long.MAX_VALUE, ordinary deltas and bounds pass server regressions; configuration does not change ownership. See WIRELESS_ACCESS_BATCH_1.md. | WirelessEnergyRequestPacket.handleOnServer; WIRELESS.adjustTargetRequestFe |
| R03 | P1 | GAP | Every serverbound message needs an authorization and bounded-input matrix. | Check sender/menu/position/dimension/ownership/type/action/length/repetition. Research selection already has menu and distance checks; do not claim the wireless gap exists everywhere. | network directory; ServerboundResearchSelectionPacket |
| R04 | P1 | GAP | Research ownership needs multi-player and multi-terminal lifecycle tests. | Two players, two terminals, logout/reconnect, unload and concurrent selections must not steal progress, complete twice or debit the wrong player. | ResearchTerminalBlockEntity; PlayerResearchSavedData; research selection packet |
| R05 | P1 | GAP | Research gates need runtime, alternate-entry and legacy-save coverage. | Exercise early knowledge, paired branches, mainline advancement and Genesis completion through actual entry points. Prevent bypasses without regressing historical unlocked stages. | StageResearchPlan; UltraResearchCatalog; ResearchTerminalBlockEntity; EarlyResearchProgression |
| R06 | P1 | GAP | Optional theory-to-applied integrations need restart/reload verification. | Installed, missing and later-installed supported mods must expose correct recipes/blueprints and not deadlock the approved core route. Installed content is not exempt from audit. | UltraResearchCatalog; ResearchTerminalBlockEntity; RuntimeRecipeVerifier |
| R07 | P1 | GAP | Compute requests need stale/duplicate/cancel/reload accounting tests. | Trace UUID/source ownership through cancellation, repeat completion and logout. No stale debit, duplicated completion or cross-owner credit; keep FloPS separate from FE. | PlayerResearchSavedData; ResearchTerminalBlockEntity; WIRELESS |
| R08 | P2 | GAP | The 700-hour design budget is not measured player pacing. | Begin with a reproducible fresh-world stages 1-4 route, then later gates and idle time. Record seed/profile, actual items and recipe IDs. Playthrough remains deferred. | StageResearchPlan; UltraResearchCatalog; quality review |

### R01/R02 source evidence and limits

The two wireless handlers check loaded position and an eight-block-range
distance, then mutate the target. They do not consult the existing owner or
active menu in those handlers. `WirelessPowerBlockEntity.setOwner` simply
assigns the sender UUID. The receiver handler calls it even before recognizing
whether the supplied action is supported. These are confirmed source-level
missing checks; the intended claiming/sharing policy and live exploitability
were not initially established by that fact alone. The owner has since chosen
owner/admin-only configuration; the still-present reassignment violates that
approved policy. createMenu also overwrites ownership, as detailed in the peer
review. No hostile live-client exercise was performed in this task.
Distance/loading checks must remain when adding authorization.

For R02, the setter clamps to 0..2,000,000,000 only after the caller computes a
long sum. For example, an existing positive target plus Long.MAX_VALUE can wrap
negative before reaching that setter. This is not repaired by the existing
clamp. Exact packet and arithmetic regressions are still required.

## 6. Resources, reproducibility and delivery: L01-L10

| ID | Priority | State | Remaining work | Acceptance / decision | Evidence / owner |
| --- | --- | --- | --- | --- | --- |
| L01 | P1 | GAP | Current DataGen has not been freshly regenerated and reconciled in the recent logic-only batches. | Run clean DataGen when that surface is changed; inspect its diff and audit generated research, locale, recipes, models and loot. No unexplained churn. | datagen directory; build.gradle; batch reports |
| L02 | P2 | GAP | Texture accounting needs runtime precedence and semantic evidence. | Merge main over generated before counting; track hashes, consumers, OCR, alpha, duplicates and protected modules. Header checks are not a semantic texture review. | verify-industrial-assets.ps1; datagen directory |
| L03 | P2 | GAP | Animated textures need actual reference and playback checks. | Verify model/custom consumers, mcmeta, frame layout, timing, alpha and loop continuity. An _animated filename is not proof of playback. Preserve special layouts. | assets/ultratech resource roots; datagen and screen directories |
| L04 | P1 | GAP | Content closure needs more than PNG presence and dimensions. | Trace registration, recipes, tags, loot, model consumers, language and creative exposure. Selected families need complete runtime links and no unintended progression shortcut. | registry/datagen directories; asset verifier |
| L05 | P1 | DECISION | License declarations need owner clarification. Root LICENSE.txt contains Forge/FML template text while mod_license is All Rights Reserved. | Choose and document intended UltraTech source/asset declarations, keeping applicable notices. Public visibility does not select a license. No automatic relicensing or legal conclusion. | LICENSE.txt; gradle.properties; mods.toml |
| L06 | P1 | GAP | Shipped dependencies and imported assets need a provenance/distribution manifest. | Record origin, author, version, hash and notices; distinguish original, modified and third-party content before releases/modpack distribution. | libs directory; LICENSE.txt; build.gradle |
| L07 | P1 | GAP | Fresh-machine dependency resolution is not established by an offline cached build. | Record resolved ForgeGradle/Librarian versions and local artifacts; address dynamic plugin ranges and bootstrap requirements without upgrading the pinned platform. | build.gradle; gradle.properties; Gradle wrapper |
| L08 | P1 | GAP | The remote repository still lacks current local repairs, tests and reports. | Prepare reviewed commits only when authorized; preserve unrelated dirty work and staged bytecode removals. Cite exact remotely available evidence, not ignored local logs. | preview handoff; current git status; cable batch report |
| L09 | P1 | GAP | Supported optional-mod and dedicated-server combinations need a matrix. | Test isolated core, declared supported integrations and a real dedicated server. textureSmokeClient omits some integrations; its success is not full-stack compatibility. | build.gradle; libs; RuntimeRecipeVerifier |
| L10 | P1 | GAP | Hosted CI and deployable release packaging remain unaccepted. | Run the prepared workflow after an approved push; verify clean DataGen, build/tests, packaged resources, test exclusion and required companion deployment. | Forge quality workflow; build.gradle |

## Source map

Java paths below are relative to `src/main/java/com/halfsword/ultratech/`.
Aliases above identify owning files/methods, not evidence that every listed
scenario has already been tested.

- CB: `blockentity/ConduitBundleBlockEntity.java`.
- BLOCK: `block/ConduitBundleBlock.java`.
- PIPE: `block/ConnectedPipeBlock.java`.
- CI: `item/ConduitItem.java`.
- KIND: `content/ConduitKind.java`; TIER: `content/ConduitTier.java`.
- MODELS: `datagen/ModBlockStateProvider.java`; LOOT: `datagen/ModLootProvider.java`.
- BASE: `menu/BaseMachineContainer.java`.
- PROCESS: `blockentity/IndustrialProcessMachineBlockEntity.java`.
- PLANT: `blockentity/PlantMultiblockControllerBlockEntity.java`.
- WIRELESS: `blockentity/WirelessPowerBlockEntity.java`.
- WirelessEnergyRequestPacket: `network/ServerboundWirelessEnergyRequestPacket.java`.
- WirelessEnergyReceiverPacket: `network/ServerboundWirelessEnergyReceiverPacket.java`.
- Cable tests: `gametest/ConduitConnectionGameTests.java`.
- Other referenced Java files live under their matching `blockentity/`, `screen/`,
  `menu/`, `research/`, `content/`, `network/`, `util/`, `gametest/` or `multiblock/`
  directories; the inventory validation resolves and checks each named file.
- Bundle loot: `src/generated/resources/data/ultratech/loot_tables/blocks/conduit_bundle.json`.
- Packaged metadata: `src/main/resources/META-INF/mods.toml`.
- Asset verifier: `scripts/verify-industrial-assets.ps1`.
- Workflow: `.github/workflows/forge-quality.yml`.

## Recommended execution lanes

1. Close R01/R02 before other-player multiplayer distribution. Keep permission
   and arithmetic fixes independent from visual cable work.
2. Conserve cable items in C01-C03, then complete a coherent visual/sync slice
   in C06-C10. C04/C05 recovery/heat migrations remain separate policy work.
3. Resume M01/M02 using actual packet round trips; inventory and migrate other
   menus rather than accepting them after two menu classes pass.
4. Characterize P01-P05 and physically form structures in G02-G05 before
   expanding abstractions or adding megastructure content.
5. Instrument C11/C17, P07 and G07 before choosing optimizations. A prefilter,
   per-tick memoization and persistent topology are different designs.
6. Close source/resource, reproducibility and integration gates before an
   approved release. L08 is not authorization to stage/push the dirty tree.

Do not replace these lanes with a universal machine/network superclass rewrite.
Keep registry/resource IDs, NBT keys, 30 stages, six milestones, 700 design hours,
Forge 47.4.4, Minecraft 1.20.1, Java 17 and Parchment mappings stable unless an
item has its own approved migration. Editable project text stays English/ASCII.

## Coverage limits and inventory verification

- This list consolidates known findings and explicitly missing acceptance work.
  It is not a warranty of exhaustive correctness across the entire mod.
- UltraTexture Studio and AiImageAudit source trees are outside the reviewed
  implementation in this English checkout. A tracked companion JAR does not
  establish its GUI behavior; their independent source/release work needs its
  own inventory. Do not invent defects for unread source.
- The owner deferred game review. C20, M06 and playthrough acceptance remain
  pending, not requests to launch a game now.
- Existing protected texture modules remain unchanged.
- LICENSE.txt was read directly. The earlier shorthand calling it merely GPL
  should not be used as a determination of UltraTech licensing. Its actual
  Forge/FML template contents and metadata discrepancy are recorded in L05.
- All item IDs are unique and every item has an explicit status, priority and
  acceptance target. Named source files and source-map paths are checked by
  the inventory validation; no missing-source finding is inferred from a sparse
  checkout. The current English checkout is not sparse.
- No production edits or game/Gradle executions were performed by this inventory.
  A final changed-document ASCII, row-count and source-reference check accompanies
  this report. Historical test totals above retain their original evidence scope.

# Cable system review and bounded rebuild plan

## Status and scope

This is a source-based diagnosis and an implementation plan, not a claim that
the cables have been rebuilt or visually accepted. Work is in `C:/ultratech-en`.
The owner redirected cleanup to cables; unfinished menu transport changes were
archived outside compilation and the previous source baseline was restored.
Protocol 1 remains current. See `REFACTOR_BATCH_3_MENU_SYNC.md` for that open bug.

Keep Minecraft 1.20.1, Forge 47.4.4, Java 17 and Parchment
2023.06.26-1.20.1. Preserve registration IDs, saved keys, recipes, stage gates,
the 30-stage progression and existing energy/FloPS separation. No client launch
or human game review is requested. The initial review changed no cable production code, textures or generated
resources. The subsequent shared-edge implementation is tracked separately in
[Cable batch 1](CABLE_EDGE_BATCH_1.md); consult that report for current status.
The next local interaction batch fixes upgrade accounting and ordinary recovery;
see [conduit interaction batch 1](CONDUIT_INTERACTION_BATCH_1.md). Build, DataGen
and 92 server tests passed. Those checks do not accept the existing cable mesh.
The rendering foundation is now implemented locally in
[visual batch 1](CONDUIT_VISUAL_BATCH_1.md), with shared geometry, render-only
snapshots and a static Forge model. Build, 105 server tests and the 385-case
DataGen mesh audit pass. Client art/atlas/redraw acceptance remains open; topology
caching and genuine heat remain separate unimplemented work.

## Original review findings: pre-fix snapshot

The internal visual-edge and traversal findings below were repaired in cable
edge batch 1. Other findings remain open unless a linked implementation report
explicitly closes them; this table is not a fresh claim that fixed bugs persist.

Paths below are relative to `src/main/java/com/halfsword/ultratech/` unless noted.

| Finding | Owning source | Consequence and evidence limit |
| --- | --- | --- |
| Every conduit item places the same bundle block. | `item/ConduitItem.java:52-55` | Sharing a block is not itself a defect, but its rendering must represent the installed contents. |
| The world model is a generic center and six arms, controlled only by six booleans. | `datagen/ModBlockStateProvider.java:414,480-514` | The model cannot express type, tier, lane placement or per-kind endpoint state. Recoloring item icons cannot fix this. |
| The model center is 6/16 wide; the shared selection shape center is 4/16 wide. | `datagen/ModBlockStateProvider.java:483`; `block/ConnectedPipeBlock.java:37` | Geometry and targeting disagree. Confirmed from definitions, not an in-game observation. |
| The shared shape is joined and optimized on each query. | `block/ConnectedPipeBlock.java:getShape` | A cache keyed by geometry state can avoid repeated construction. No frame-time gain has been measured. |
| Bundle-to-bundle visual connection checks shared kinds, not the opposite side's configuration. | `block/ConduitBundleBlock.java:canConnectTo` | A locally enabled face can draw a connection into a disabled neighbor face. |
| Network traversal follows adjacent bundles of the same kind without checking either face mode. | `blockentity/ConduitBundleBlockEntity.java:182-214` | Disabling an internal edge does not partition the collected network. External endpoint checks do not restore the missing internal routing rule. |
| Each member searches its component before deciding whether it is the controller. | `blockentity/ConduitBundleBlockEntity.java:58-83,182-217` | Repeated component scans scale poorly by inspection. This is not a measured TPS result. |
| Thermal is advertised as HU/t but uses FE capabilities and the FE transfer routine. | `content/ConduitKind.java:15`; `blockentity/ConduitBundleBlockEntity.java:77`; `block/ConduitBundleBlock.java:canConnectTo` | Heat and electricity are conflated. A new texture or label is not a physics fix. |
| Bundle contents have no type/tier-aware model-data consumer in the current client path. | `blockentity/ConduitBundleBlockEntity.java`; generated bundle blockstate and model files | A dynamic model needs explicit synchronized render state and invalidation. Do not infer a complete client sync fix from `sendBlockUpdated` alone. |

The existing renderer is a generic connected-pipe prototype. It should not be
described as an accepted, differentiated industrial cable system.

## Same-version primary-source comparisons

These references were inspected, not imported. Third-party implementation and
art licensing must be checked before copying anything. Follow architectural
patterns without copying assets or introducing a foreign registry framework.

### Mekanism: transmitter, topology and endpoints are separate concerns

The inspected `1.20.x` branch declares Minecraft 1.20.1. Its mappings and Forge
minor version differ from ours; signatures must be checked against our own
Forge sources before use. This branch reference can move.

- [Version declarations](https://github.com/mekanism/Mekanism/blob/1.20.x/gradle.properties).
- [Directional transmitter model data](https://github.com/mekanism/Mekanism/blob/1.20.x/src/main/java/mekanism/client/model/data/TransmitterModelData.java).
- [Cable tile and side capability handling](https://github.com/mekanism/Mekanism/blob/1.20.x/src/main/java/mekanism/common/tile/transmitter/TileEntityUniversalCable.java).
- [Universal cable and endpoint cache](https://github.com/mekanism/Mekanism/blob/1.20.x/src/main/java/mekanism/common/content/network/transmitter/UniversalCable.java).
- [Network registry and topology lifecycle](https://github.com/mekanism/Mekanism/blob/1.20.x/src/main/java/mekanism/common/lib/transmitter/TransmitterNetworkRegistry.java).

The useful distinction is between local transmitter state, endpoint discovery
and a managed network lifecycle. Directional connection data serves rendering;
network updates and structural invalidation are not a full search initiated by
every cable every tick. This does not establish a performance ratio for UltraTech.

### EnderIO: a bundle actually renders its contents

The inspected 1.20.1 branch was pinned to commit
`18ee1b17bf6879298e911fff751204b07f2e4228`.

- [Bundle-aware dynamic block model](https://github.com/Team-EnderIO/EnderIO/blob/18ee1b17bf6879298e911fff751204b07f2e4228/src/conduits/java/com/enderio/conduits/client/model/ConduitBlockModel.java).
- [Bundle block entity, synchronization and model data](https://github.com/Team-EnderIO/EnderIO/blob/18ee1b17bf6879298e911fff751204b07f2e4228/src/conduits/java/com/enderio/conduits/common/conduit/block/ConduitBlockEntity.java).

The model reads bundle model data, determines connected types on each face,
offsets individual conduits and renders connection-specific pieces. The block
entity updates its client bundle, shape and model data. The lesson is a complete
state-to-render chain, not merely narrower pipes. Its similarly named
`ConduitNetwork.java` is packet registration, not evidence for its transport
graph algorithm.

## Bounded first implementation: one electric cable vertical slice

Start with the existing ELECTRIC kind and one existing tier, not all eight kinds
and every tier in parallel. Select the actual tier ID from `ConduitTier.TIERS`;
do not invent a copper tier because the conductor happens to look like copper.
Keep old bundle saves readable. Other kinds retain their current behavior until
their own migration is designed and tested. Never claim that this sample fixes
thermal, gases, mechanical power or all mixed bundles.

### 1. Establish connection semantics before changing the mesh

- Characterize existing INPUT, OUTPUT, BOTH and DISABLED interactions. The
  current bundle uses one face-mode array for all installed kinds; preserve that
  saved contract unless a separately reviewed migration introduces per-kind modes.
- Define a single connection description used by server routing, visual arms,
  selection shape and inspection feedback. Distinguish a cable neighbor from a
  machine endpoint, an unconnected cap and a disabled face.
- At minimum, neither side of a disabled internal edge may conduct or draw an
  arm. Directional behavior needs an explicit rule: if modes control internal
  flow, A-to-B requires A output and B input, not just a non-disabled pair.
- Do not repair drawing only while leaving the unrestricted BFS intact. An
  undirected component is not proof of a valid directed source-to-target path.
  One-way edges must not permit energy to jump backwards through the network.
- Keep current rates and weakest-tier behavior while characterizing them.
  Capacity balancing is a different task from correcting topology.

### 2. Build a cable, not a center cube with interchangeable arms

- A straight run should read as one continuous insulated conductor, not a row
  of oversized junction boxes. Use exposed terminal metal only at appropriate
  machine sockets or end caps.
- An elbow, T junction and crossing need deliberate geometry. A connector collar
  belongs at an endpoint or actual joint, not automatically in every block.
- Use jacket, conductor and socket materials to distinguish function. Tier
  differences should be legible through physical details, not rainbow tinting.
- Mixed bundles need stable lane placement and clear joins. Adding a second kind
  must not make the first overlap it or silently exchange physical lanes.
- Derive render and targeting geometry from the same bounded state description.
  Cache immutable geometry by that state; do not grow an unbounded world-position
  cache. Preserve relevant block-item appearance and particle textures.
- Integrate through existing Forge model registration and DataGen. Check actual
  `ModelData`, geometry-loader and baked-model APIs before implementation. Do not
  substitute a per-tick animated block entity renderer for static cable meshes.

### 3. Synchronize only the state that the model needs

- Define a compact immutable render snapshot: installed kinds and tiers,
  per-face connection categories, lane layout and configured direction.
- Supply both initial chunk-load state and change updates. Loading a world,
  replacing a neighbor, wrenching a face and adding a conduit must converge to
  the same render state. Explicitly request model-data updates and chunk rebuilds
  only when render state changes.
- Do not send changing throughput counters to rebuild the cable mesh every tick.
- Keep persistence and render schemas distinct; retain existing saved keys.

### 4. Replace repeated discovery only after routing rules have tests

- Separate member topology, compatible endpoint cache and transfer execution.
  Schedule once per live component and kind, not one full BFS per member.
- Invalidate on place/remove, side configuration, installed kind/tier changes,
  endpoint capability invalidation and chunk load/unload. Never force-load chunks
  to finish discovery. Reject stale or removed endpoints before transfer.
- Splits, merges, controller removal and restart must preserve connectivity and
  budget rules. Directed reachability must survive caching.
- Account for actual extraction and insertion. Do not report simulated amounts
  as delivered energy. Adversarial external capabilities require a separately
  specified recovery policy; simulation alone is not an atomic transaction.

## Deferred semantic repairs

THERMAL needs an inventory of existing heat producers, consumers, capabilities
and stored data before a decision. Do not create an invented HU interface,
silently relabel HU as FE, delete thermal bundles or convert saved networks as
part of an electric-cable visual patch. Document the compatibility decision
before implementation. Apply the same discipline to gas/fluid distinctions and
mechanical transmission; one generic handler is not proof of correct physics.

## Acceptance gates for the electric slice

| Surface | Required evidence |
| --- | --- |
| Connection rules | Exhaustive face-mode pairs in all six directions; no connection to air or an incompatible endpoint; disabled opposite face blocks routing and appearance. |
| Routing | Straight, elbow, T, loop, split, merge and one-way chains; no reverse-flow shortcut through a common component. |
| Transfer | Source empty, target full, partial acceptance, multiple sources/targets, exact conservation for supported handlers, rate bounds and stop/resume. |
| Lifecycle | Placement/removal, wrench changes, endpoint invalidation, controller removal, save/reload and chunk boundaries without force-loading. |
| Rendering contract | Single and mixed bundle snapshots; stable lanes; initial/update parity; no missing sprites; render bounds and selection bounds agree. |
| Discovery cost | Instrument searches and endpoint refreshes; unchanged ticks do not rediscover the entire graph per member. Report counts before claiming TPS improvement. |
| Resources | Modify DataGen sources, then run `runData` and inspect generated models; do not patch only generated JSON. |
| Regression | Java 17 environment check, build, headless GameTests and existing repository audits. Run jobs sequentially. |

Offline geometry/mesh previews can support development but are not in-game
visual acceptance. The owner has deferred game review. A passing build alone
cannot establish that a cable looks good, targets correctly or survives chunk
transitions. No release or push is implied by this plan.

## Evidence retained from this review

- Skill environment check passed for the English checkout and Java 17.0.20.
- Primary reference files were inspected under ignored `tmp/cable-reference/`.
- Current generated bundle models and their DataGen producer were read together.
- The initial review was read-only. The later shared-edge batch is recorded in
  `CABLE_EDGE_BATCH_1.md`. Neither document claims a completed cable rewrite.

# UltraTech Industrial Reconstruction IV: Storage Fabric and Automation

## Intent

This plan extends Reconstruction III without adding a new mandatory mod
dependency or changing the finalized Research Terminal visuals. It makes
storage, network topology, and factory automation a progression of industrial
capabilities rather than a single late-game "digital chest".

The native UltraTech route must remain complete when AE2 is absent. If AE2 is
present, a separate optional compatibility layer may expose the same
capabilities through safe item and fluid interfaces. Research, blueprint
gates, machine safety checks, and UltraTech compute remain authoritative
inside UltraTech.

## Evidence Distillation

### Nova ECO storage reference

The local high-tech sample archive contains Nova Engineering e-storage
components used as item, fluid, and energy media, including high-tier energy
cells and e-storage casings embedded in late-game machine structures. The
useful abstract pattern is not a cell name or its capacity. It is:

1. Separate storage domains instead of a universal unbounded inventory.
2. Make high-density storage a structural dependency for late infrastructure.
3. Let the same storage technology support both player logistics and machine
   construction.
4. Charge a material, energy, and engineering cost for remote or dense access.

UltraTech adoption: item, fluid, energy, and compute are separate domains.
No foreign identifier, recipe amount, text, model, texture, or name is reused.

### AE2 reference

AE2 demonstrates four durable ideas:

1. Cell capacity has a type-diversity cost, so a compact system still rewards
   partitioning and planning.
2. Autocrafting is a contract: issue a request, reserve intermediate storage,
   dispatch a complete batch, and return the verified result.
3. Network capacity is visible engineering. Endpoints and links must report
   congestion rather than silently failing.
4. Remote links and subnetworks are useful because they restrict access,
   aggregate local machines, and bound fault domains.

UltraTech adoption: use original capacity, endpoint, and link-band values.
The native system uses "port budget" and "link lanes", not AE2 channel
semantics. A remote link always reports loaded state, active bandwidth,
latency, and reason for suspension.

### Expert-pack and high-tech sample reference

The external archive program now includes public source archives plus five
user-supplied high-tech sample ZIPs. Analysis is restricted to progression
shape, automation boundary, recovery outlet, maintenance risk, and information
architecture. The distilled rules are:

- Storage progression must unlock a concrete operation, not only larger values.
- Recipe edits must not turn storage into a bypass around process machines.
- Large facilities need local buffers and backpressure, not a global void.
- Every automatic request needs a cancellation, timeout, and output-return
  path.
- A terminal may summarize a network, but it must never hide a blocked line.

## Product Decision

Create the original **Industrial Storage Fabric** (ISF) across stages 11-30.
ISF has four separate media:

| Medium | Purpose | Authority |
|---|---|---|
| Material Ledger | Item stacks, typed lots, reserve stock | Native inventory handler |
| Process Reservoir | Fluids, pressure class, contamination marker | Native fluid handler |
| Energy Buffer | FE only, transfer and surge limits | Native energy storage |
| Compute Cache | FloPS work reservations and research cache | UltraTech compute service |

The first three use normal Forge capabilities at their boundaries. The compute
cache is never exposed as an item or fluid store. It remains a synchronized
server-side resource to prevent duplication and client-side spoofing.

## Stage Route

| Stage range | Capability jump | New ISF role | Old infrastructure retained |
|---|---|---|---|
| 1-10 | Local buffering | Existing crates, tanks, pipes, and machine inventories | Crates become overflow and repair stock |
| 11-15 | Indexed stock | Material ledger cabinet, reservoir rack, stock controller | Existing conduits feed the controller through ports |
| 16-20 | Controlled dispatch | Batch dispatcher, route card, work buffer, return verifier | Existing process machines become dispatch targets |
| 21-25 | Facility aggregation | Regional hub, cryogenic reservoir, protected energy bank | Subfactories retain local buffers and recovery loops |
| 26-30 | Cross-dimension orchestration | Entanglement relay, compute archive, terminal production contract | Early storage becomes cheap staging for endgame factories |

Each step solves one old pain point:

- Stages 11-15 remove manual searching without removing physical factories.
- Stages 16-20 remove repeated batch feeding while keeping machine throughput
  and input purity meaningful.
- Stages 21-25 remove isolated-facility logistics while exposing bottlenecks.
- Stages 26-30 remove distance as a logistical tax without allowing an
  unloaded or broken facility to fabricate results.

## Original Content Contract

### Native blocks and services

| ID family | Earliest stage | Function | Required state feedback |
|---|---:|---|---|
| `storage_fabric_cabinet_*` | 12 | Hosts material-ledger media | Fill, type limit, filter, offline |
| `process_reservoir_rack_*` | 13 | Hosts fluid media with class and contamination fields | Fill, pressure, temperature class, blocked |
| `fabric_port_*` | 14 | Controlled Forge item/fluid/energy boundary | Insert, extract, filter, backpressure |
| `fabric_controller_*` | 15 | Owns port budget, policies, and audit log | Online, overloaded, degraded, offline |
| `production_dispatcher_*` | 17 | Reserves, dispatches, and verifies industrial batches | Waiting, dispatching, return missing, complete |
| `facility_hub_*` | 22 | Aggregates local factory cells without deleting their autonomy | Link lanes, local queue, recovery backlog |
| `entanglement_relay_*` | 26 | Bounded remote material/compute synchronization | Remote loaded, suspended, latency, link integrity |
| `compute_archive_*` | 28 | Stores compute reservations and blueprint execution history | Reserved, active, expired, migration required |

### Data model

Add only after P0 validation:

- `StorageFabricProfile`: stage, media, capacity tier, type limit, port budget,
  link lanes, transfer ceiling, and recovery priority.
- `StorageFabricSavedData`: network UUID, owner/team permission, node list,
  media counters, production reservations, and `dataVersion`.
- `ProductionContract`: input reservation, target recipe ID, endpoint,
  expected outputs/byproducts, timeout, cancellation cause, and return check.
- `StorageRoute`: source, allowed consumer categories, overflow route, recovery
  destination, JEI route key, and research gate.

All fields need a migration table. A failed migration must make a network
read-only and show a repair state; it must never delete or duplicate contents.

## Recipe and Balance Archetypes

These are UltraTech contracts, not copied sample recipes.

| Archetype | Stages | Inputs | Output and constraint |
|---|---:|---|---|
| Ledger medium | 12-16 | casing, circuit board, older standard components | One removable material medium; capacity grows by stage budget |
| Reservoir medium | 13-18 | corrosion-resistant casing, seal, fluid gauge | One removable fluid medium; contamination requires a cleaning path |
| Port assembly | 14-20 | older pipe/conduit, valve, control circuit | One directional endpoint; filtered transfer and backpressure |
| Controller core | 15-22 | precision board, two old-stage components, energy buffer | Port budget and audit interface; no direct storage creation |
| Dispatch contract | 17-24 | route card, controller core, process machine interface | One verified batch; cancellation returns untouched reserved inputs |
| Facility aggregation | 22-26 | superconducting link, cryogenic seal, local controller | More local lanes; facility must retain independent buffers |
| Entanglement relay | 26-30 | quantum processor, stabilizer, previous link core | Remote bounded transfer; both ends must be active and loaded |
| Archive recovery | 20-30 | damaged medium plus recovery reagents | Lower-yield recovered medium materials, never free capacity |

All recipes must consume at least two earlier core components at an upgrade
point. StageBalanceProfile controls time, FE, and FloPS. Capacity pressure is
solved through parallel media, better routing, and link upgrades; never by
turning a single early cell into an endgame warehouse.

## Optional AE2 Compatibility

### Scope

AE2 remains optional. No UltraTech block, research, world save, recipe, or
client screen may require AE2 to load.

P1 compatibility is capability-first:

- Fabric ports expose standard Forge item, fluid, and energy handlers.
- An AE2 storage bus can see an authorized UltraTech material ledger or
  reservoir through its ordinary external-inventory behavior.
- An AE2 pattern provider can feed an UltraTech machine through a fabric port.
- The machine still validates its research lock, recipe, safety condition, and
  input batch locally.

P2 compatibility is API-isolated:

- Place AE2-specific code in `compat.ae2`, loaded only behind
  `ModList.get().isLoaded("ae2")`.
- Use an AE2 API `compileOnly` dependency with an explicit supported version
  range. Do not call AE2 classes from common registries or base block entities.
- Add adapter registration, error reporting, and a no-AE2 GameTest profile.

### Explicit boundaries

- AE2 may request or return materials; it may not mark UltraTech research as
  complete, consume or create FloPS, bypass facility start conditions, or
  resurrect timed-out production contracts.
- The adapter rejects incomplete batches, output mismatches, unresearched
  recipes, and unsafe machine states with a structured reason code.
- Remote fabric links do not pretend to be AE2 quantum bridges. They have
  original distance, energy, and synchronization rules and report when either
  endpoint is unloaded.

## UX Contract

The Research Terminal is not redrawn.

Instead, JEI, tooltips, the handbook, and machine overlays share these terms:

- `Reserved`: inputs are held for a production contract.
- `Dispatching`: a complete authorized batch is entering a machine.
- `Awaiting Return`: the machine accepted inputs but expected outputs have not
  returned.
- `Backpressure`: the destination cannot accept more output.
- `Remote Suspended`: a relay endpoint is unavailable or unloaded.
- `Recovery Required`: an exhausted medium or contaminated reservoir needs a
  recovery recipe.

Every storage medium shows source stage, compatible controller, type limit,
overflow rule, recovery path, and optional AE2 bridge status. Every machine
shows its currently selected fabric route and a compact blocked reason icon.

## Implementation Plan

### P0 - Archive, evidence, and compatibility boundary

1. Run the external archive script for local and public sources.
2. Produce an original evidence summary for each new source; do not commit
   foreign files.
3. Audit existing storage boxes, tanks, conduits, wireless power, and compute
   terminals to create an initial `StorageFabricInventory`.
4. Add a dependency boundary test that fails if common code imports `appeng`.

Exit gate: archive registry has SHA-256 records; no third-party archive exists
under `C:\ultratech`; compatibility decision is documented.

### P1 - Storage truth model and save migration

1. Define `StorageFabricProfile`, `StorageRoute`, and versioned
   `StorageFabricSavedData`.
2. Implement material, fluid, energy, and compute counters with reservation
   semantics.
3. Add explicit migration tests for empty, full, in-flight, and degraded
   networks.
4. Add duplication, lost-item, stale-reservation, and restart-state risk tags.

Exit gate: all storage mutations are server-authoritative and persist after
resource reload and restart.

### P2 - Native local network and controlled ports

1. Implement cabinets, reservoir racks, ports, and the first controller.
2. Reuse existing conduits and tanks as low-tier transport and staging.
3. Add filters, priorities, overflow to recovery, and compact status icons.
4. Add JEI categories and route cards for storage media and ports.

Exit gate: material and fluid can be stored, retrieved, filtered, blocked,
and recovered without AE2.

### P3 - Production contracts and machine integration

1. Add dispatcher and return verifier to existing IndustrialProcess machines.
2. Require full-batch reservation before dispatch.
3. Verify returned outputs and route every byproduct to a declared outlet.
4. Surface cancellation, timeout, and mismatch states in machine GUIs.

Exit gate: representative mineral, plant, petrochemical, and low-temperature
chains can run unattended without invisible loss or deadlock.

### P4 - Optional AE2 bridge

1. Add the isolated compatibility module and capability adapters.
2. Support authorized storage-bus access first, then pattern-provider dispatch.
3. Add bridge diagnostics to JEI and the handbook.
4. Run no-AE2, AE2-present, and mismatched-AE2-version startup tests.

Exit gate: AE2 adds convenience but cannot bypass UltraTech progression or
create duplicated inventory state.

### P5 - Facility and remote logistics

1. Add regional hubs, cryogenic reservoir policies, and link-lane accounting.
2. Add entanglement relays with loaded-endpoint verification and energy cost.
3. Attach nuclear, fusion, superconducting, and quantum facilities only after
their existing research gates.
4. Add offline, latency, congestion, and recovery overlays.

Exit gate: a staged facility network remains understandable when one remote
factory stops, fills, unloads, or loses power.

### P6 - Balance, audit, and release worlds

1. Extend `StageBalanceProfile`, `RecipeArchetype`, `IndustrialRoute`, recipe
   manifest, and JEI coverage verifier with ISF fields.
2. Add six milestone worlds: local stock, controlled chemistry, dispatch,
   recovery, remote facility, and endgame archive.
3. Run DataGen, build, static closure, manifest, runtime recipe, JEI, language,
   texture, migration, no-AE2, and AE2-present checks.
4. Publish a risk report with zero unresolved duplication, missing-return,
   missing-route, and migration findings.

## Acceptance Criteria

- Native UltraTech storage works without AE2.
- Every stored resource has a valid source, consumer, overflow/recovery outlet,
  and JEI R/U path.
- Production requests reserve inputs, send only complete batches, verify
  outputs, and recover safely after restart or timeout.
- Remote links visibly report loaded state and congestion.
- AE2 compatibility is optional, isolated, version-gated, and cannot bypass
  research, compute, safety, or facility constraints.
- The finalized Research Terminal layout and decoding animation remain
  unchanged.

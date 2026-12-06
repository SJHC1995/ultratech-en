# Local High-End Modpack Study - 2026-07-19

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


## Purpose

This is an original UltraTech design study based on user-supplied local
reference archives and guide data. It records interaction and progression
patterns only. It does not copy recipes, task text, localization, textures,
models, scripts, identifiers, or numerical values into UltraTech.

The source files remain in the local reference directory and are not part of
the UltraTech release:

- `personDrawModel/Motion Chart/High-end tech modification/ENDTECHEnd of projectv1.3.4 1.19Fit to Version.zip`
- `personDrawModel/Motion Chart/High-end tech modification/NPEcollection of personal additionsv3.6.2.zip`
- `personDrawModel/Motion Chart/High-end tech modification/NPEPrivate Task Line1.1.1(Fit3.6.2).zip`
- `personDrawModel/Motion Chart/High-end tech modification/Native technologyv2.2.zip`
- `personDrawModel/Motion Chart/High-end tech modification/Ruiyun_guide_book`

## What The Samples Do Well

### 1. Separate factory roles, rather than presenting every machine as equal

The samples naturally sort high-tier machinery into a few player-readable
roles:

- capacity replacement: a late facility executes an existing family faster
  or with greater parallelism;
- acquisition: a structure turns exploration, world access, or a controlled
  resource input into a renewable industrial source;
- power: a facility turns a constrained fuel or field into sustained supply;
- transformation: a facility creates a new physical state or high-tier
  intermediate;
- assembly: a facility condenses a mature supply chain into a final component;
- infrastructure: a network, computer, logistics, cooling, or research
  facility makes the rest of the factory work.

This is a strong way to make a multiblock memorable. The player can explain
what it is for before reading a recipe. UltraTech should keep exactly one
primary role on each core facility and treat any additional role as a visible
secondary bonus, not an undocumented shortcut.

### 2. Make upgrades visibly replace a prior pain point

Reference guide pages tend to answer one of these questions immediately:

- Which production bottleneck does this remove?
- Which input becomes cheaper or renewable?
- Which existing machine family now runs faster or in parallel?
- What special installation, cooling, network, or fuel restriction remains?

This reinforces the progression feeling that a large build changes the
factory rather than merely adding another recipe. The useful UltraTech rule
is: every core facility must name the old constraint it removes, the precise
capability it introduces, and one condition that prevents it from being a
free bypass.

### 3. Use compact machine pages as an explanation layer

The guide structure inspected here places a machine name, icon, category,
sort order, and one or a few focused pages beside the actual recipe system.
That is an effective complement to recipe browsing when its job is limited to
explaining purpose and operating constraints.

UltraTech already has a better place for this: research cards, JEI route
cards, Tooltip details, and handbook entries. These must be generated from
the same route and facility data as recipes. The player should never have to
guess which of these sources is current.

### 4. Treat compute, energy, storage, and research as different systems

The samples distinguish processing output, network capacity, stored research,
and research execution instead of presenting all of them as one generic
number. That separation is useful for factory planning.

UltraTech retains this separation:

- FE/SU/steam/fuel are production energy;
- FloPS is research and automation compute;
- AE2 or Core-compatible storage is material/logistics capacity;
- research points are player progression evidence.

The internal IEU ledger only audits energy conversion. It must never become a
second player-facing energy bar or be used to convert FloPS.

## Failure Patterns To Avoid

### 1. Too many equally important nodes

The inspected task export contains hundreds of task nodes across more than
twenty chapters, including broad catch-all and hidden sections. This can be
useful as a catalogue, but it obscures the next industrial action when every
machine appears equally central.

UltraTech policy:

- Main progression exposes one stage machine and one core facility goal.
- Each industrial chain may surface at most two representative support
  machines in main recommendations.
- Remaining machines are labelled as an alternative route, recovery system,
  logistics component, or optional accelerator.
- A route card must explicitly say when a machine is optional.

### 2. Documentation that admits JEI and tasks are the real source of truth

The reference machine introduction explicitly warns that it may be outdated
and points players at JEI and task content. That warning is honest, but it
means the player has three independently edited truth sources.

UltraTech policy:

- Recipe, research, route card, Tooltip, handbook summary, and machine GUI
  consume one generated `IndustrialRoute`/`CoreFacilityProfile` record.
- A change that affects input, output, time, FE/SU, FloPS, research gate,
  byproduct, or recovery outlet invalidates the generated documentation.
- The release audit blocks only on data disagreement, not on prose style.

### 3. Hard replacement of task configuration during an update

The reference update instructions require replacing a task configuration
directory. That is fragile for worlds with player progress.

UltraTech policy:

- Preserve player research, blueprint, factory, and route-completion state
  through explicit `dataVersion` migrations.
- New research or route metadata may be added without erasing completed
  state.
- Renames use migration mappings; unknown legacy integration content enters a
  sealed migration recovery crate instead of disappearing.

### 4. Extreme parallelism or one-tick execution as a default answer

Some sample high-tier facilities use enormous parallel counts or effectively
instant processing. That creates a spectacle, but it hides logistics,
buffering, heat, and output capacity problems.

UltraTech policy:

- Scale through visible parallel bays, port throughput, coolant, storage,
  contract capacity, and facility count.
- A late facility may reduce process time, but it must still expose batch
  size, power draw, output capacity, and recovery routing.
- The facility must not turn a unique midgame prerequisite into a free,
  unbounded source.

### 5. Unfinished machines shown as normal progression promises

Several reference descriptions list incomplete structures beside functional
machines. This makes a discovery layer exciting but uncertain.

UltraTech policy:

- A research card cannot present an unfinished facility as a current mainline
  source.
- Future concepts use a distinct `planned` status and cannot satisfy a route
  endpoint, research prerequisite, or JEI recommendation.

## New UltraTech Facility Contract

Every `CoreFacilityProfile` must provide this player-facing packet:

| Field | Player question answered |
|---|---|
| Primary role | What category of industrial problem does it solve? |
| Bottleneck removed | What old pain point stops mattering after commissioning? |
| New capability | What can the factory now do that it could not do before? |
| Required legacy components | What two prior investments stay valuable? |
| Startup contract | What initial energy, materials, logistics ports, and safety checks are required? |
| Operating contract | What continuous fuel/energy/coolant/compute/placement constraint remains? |
| Main output | What primary material, service, or capacity does it produce? |
| Secondary output | What optional bonus or side material is available? |
| Recovery outlet | Where do waste, coolant return, failures, and output overflow go? |
| Upgrade path | Which old machines become preheaters, buffers, regulators, or recovery modules? |

The packet is not a separate hand-authored UI. It is generated into the
research completion archive, JEI route card, detailed Tooltip, handbook
entry, and facility controller GUI.

## Direct Additions To Industrial Reconstruction VI

1. Tag all ten core facilities with one primary role from
   `DISTRIBUTION`, `THERMAL`, `FUEL`, `ELECTROCHEMICAL`, `ASSEMBLY`,
   `PURITY`, `CRYOGENIC`, `FIELD`, `QUANTUM`, or `COSMIC`.
2. Add a `primaryRole`, `bottleneckRemoved`, `operatingConstraint`, and
   `secondaryBenefit` field to `CoreFacilityProfile`.
3. Extend progression audit so a core facility fails validation when it lacks
   a recovery outlet, two legacy components, a first-start contract, or an
   explicit player benefit.
4. Render the facility packet from the existing research/JEI/Tooltip data
   sources without changing the research terminal layout.
5. Add a manual acceptance check for every three-stage facility: a player
   must be able to describe its role, build it from JEI-visible sources,
   start it with a recoverable failure result, and route all outputs.

## Acceptance Evidence

The local study inspected:

- 23 named task chapters and 745 chapter-node files in the supplied EndTech
  archive;
- 85 modular machine definition files and 27 compact guide entries in the
  supplied NPE archive;
- custom research, compute, database, and network controller scripts in the
  supplied primitive-technology archive;
- update notes focused on recipe behavior, energy accounting, UI/tooltips,
  task refresh, and stateful network initialization.

These observations are used only as design evidence for the original rules
above. They are not imported gameplay content.

## Second-Pass Structural Findings

This second pass reviewed the supplied compact guide book, representative
machine-definition metadata, the large task export, and the supplied change
notes. It confirms the earlier conclusions and adds several implementation
constraints for UltraTech.

### 1. A short machine page works when it establishes a contract

The compact guide pages use a small amount of information: an icon, a
category, a display order, the intended benefit, and an operating condition.
That is enough to orient a player when recipe browsing remains the detailed
source.

UltraTech application:

- A core-facility summary must state its role, bottleneck removed, main
  capability, and active constraint in no more than four player-facing lines.
- Detailed batch data, ports, cooling, byproducts, and recovery stay in the
  JEI route card and expanded Tooltip.
- The research completion archive explains why the facility changes the
  factory; it does not duplicate a second recipe manual.

### 2. Scale is compelling only when it keeps a physical operating boundary

The high-tier definitions often use large parallelism, very short processing,
or broad recipe replacement to create a climax. This is visually memorable,
but it becomes a weak industrial decision when the player no longer has to
plan input throughput, cooling, output buffering, or power stability.

UltraTech application:

- A replacement facility may consolidate a machine family, but its controller
  exposes a finite number of bays, ports, or production contracts.
- A late facility reduces the old bottleneck while retaining at least one
  continuous constraint: fuel, coolant, daylight, field stability, compute,
  logistics bandwidth, or output recovery.
- A facility may never advertise unlimited parallelism or one-tick completion
  as its normal operating identity.

### 3. Task graphs must be edited as player state, not disposable content

The large task export demonstrates the value of explicit prerequisite
structure. The accompanying update guidance also demonstrates a migration
risk: replacing an entire task-data directory treats existing player progress
as disposable.

UltraTech application:

- Research and route data remain versioned SavedData, with migration tables
  for renamed IDs and fields.
- A new route cannot invalidate completed player research.
- Data reload is checked against the generated manifest; the audit reports
  disagreement instead of asking a player to replace progress data.

### 4. Changelogs are a useful regression-test catalogue

The supplied maintenance notes focus heavily on recipe behavior, energy
accounting, controller initialization, GUI clarity, and lost/incorrect
processing. Those are more useful to UltraTech than any particular content
definition because they describe the failure modes a long industrial pack
actually accumulates.

UltraTech regression cases:

- a controller's advertised input and output must match runtime consumption;
- a production recipe must not silently disappear after reload;
- a network or grid controller must initialize safely after world load;
- GUI and Tooltip descriptions must reflect the generated route data;
- facility output changes require an energy-ledger and JEI-coverage pass.

### Resulting Design Rule

Every UltraTech core facility is judged by one question:

> Can a player identify the old bottleneck, commission the facility from
> JEI-visible sources, keep it supplied under a real constraint, and route
> every output or failure residue without guessing?

The answer must be demonstrably yes before a facility becomes a mainline
stage objective.

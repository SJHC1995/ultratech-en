# Gas and feed-water line geometry and machine seating R1

Date: 2026-12-09

## Scope

This addresses the small offset square rods, oversized single-gas hub and weak
machine seating in the supplied screenshots. It is a real static world-mesh
change, not a replacement screenshot, GUI mockup or texture-only recolor.
Minecraft 1.20.1 / Forge 47.4.4 / Java 17 / Parchment 2023.06.26-1.20.1.

The existing electrolyzer study's continuous plinth occupies y=0..2. Its bottom
already reaches the block boundary. The source does not justify blindly extending
a pipe into the neighboring block or rewriting the accepted machine silhouette.
The old single-gas mesh instead used an offset slot, a 1.5-pixel square arm and
an 8-pixel cube at a non-straight junction. Those proportions and anchors are
changed here. First actual inspection also exposed the same offset square-rod
problem in the feed-water conduit, so single-kind FLUID now uses the same round
architecture with a restrained blue-steel material. The earlier TOP fix remains.

## New single-kind fluid and gas geometry

| Element | Model-coordinate dimensions |
| --- | --- |
| Straight tube | 3 across flats, true octagonal section, centered at 8,8 |
| Cast junction | 3.75 across, chamfered, only on elbows/tees/multi-axis routes |
| External flange | 5 across flats, seated exactly at the 0 or 16 boundary |
| Flange thickness | 0.75, entirely inside the conduit's own cell |
| Weld neck | 3.75 across, returning to the 3-pixel pipe over 2 pixels |
| Mixed-bundle boundary | Existing 1.5-pixel square profile at its existing slot |
| Mixed transition | Local square-to-octagon, diameter reduction and lateral jog |

The octagon has eight planes subdivided at 16 shared perimeter points. That
allows the rare mixed-boundary adapter to contain the old square's exact corner
positions without leaving corner cracks. Mesh faces use outward winding, real
packed normals and the existing metal sprite/material. No glowing status or
imagined fluid movement is added. Straight same-kind bundle joins have no
repeated machine flanges or a cube at every block boundary. Tier joins remain
coaxial at the same diameter; this patch does not change throughput by diameter.

## Mixed-bundle continuity and synchronization

Only a block containing GAS alone or FLUID alone gets the new centered line. A multi-kind block
keeps its established narrow lane positions and geometry. On a single-to-mixed
edge, the single block adapts to the mixed neighbor's existing plane. Its other
faces remain centered. The adapter is built inside the single block, not by
moving the mixed block's other conduits.

Four sanitized render-only face masks are added to `ConduitVisualState`:

- `visual_gas_offset_faces`: connected faces needing the mixed-lane adapter.
- `visual_gas_machine_faces`: real external capability endpoints needing a seat.
- `visual_fluid_offset_faces`: the corresponding FLUID lane adapters.
- `visual_fluid_machine_faces`: the corresponding FLUID external seats.

The existing endpoint bitmask is preserved for older geometry and the copper
study. A tier/count transition is no longer mistaken for an external machine
flange in the new pipe path. All four new fields participate in equality, hashing,
packet serialization and cache lookup. Disabled faces cannot retain their bits.
They are computed from loaded neighbors only; no chunk is loaded to obtain art
metadata. Existing adjacent refresh plus periodic checking handles neighbor
changes. Saved conduit tiers, side modes, inventory, transport counters, item
drops, recipes, energy rates and the 4-kind limit are not changed.

## Mesh and collision implementation

`RoundPipeGeometry` describes rings, loft faces, fittings and conservative physical
envelopes. `ConduitBundleGeometry` retains the existing bounded geometry cache,
uses its original box-face path for other kinds/mixed bundles, and adds the
single fluid/gas mesh path. `ConduitBundleModel` bakes its extra faces once per visual
key, including normals, UVs and existing model transforms. It is not a per-tick
block-entity renderer and does not allocate geometry per world position.

Minecraft VoxelShape is axis-aligned: physical selection/collision conservatively
encloses the oblique pipe faces. It is not claimed to be an exact curved mesh
intersection. Pipe axes, sizes, endpoints and transitions come from the same
ring coordinates. Neither visual vertices nor physical bounds leave 0..16.

## Verification record

- Java 17 environment gate passed.
- Opt-in Forge DataGen model audit passed: 513 states, 295284 baked quads.
  It compares expected geometry/mesh faces with actual baked quads, validates
  bounds/color/cache behavior and retains the existing electric/mixed cases.
  Command used `JAVA_TOOL_OPTIONS=-Dultratech.conduitModelAudit=true` with
  `gradlew runData --offline --no-daemon --console plain`; exit 0, 1m 24s.
- The final tiny bolt footprint was then kept fully on the flange annulus.
- Final expanded audit passed: 641 states, 332050 quads, including single FLUID,
  GAS and all prior electric/mixed cases. `datagen-final-audit.log`: exit 0,
  1m 21s. `build-final.log`: exit 0, 48s. Intermediate results/logs are retained.
- Packaged class inspection passed: `RoundPipeGeometry` is shipped, the obsolete
  intermediate `GasPipeGeometry` class is absent, and GameTests are excluded.

`GasPipeVisualGameTests` covers all 64 masks with centered/offset routes, mesh
winding/normals/envelopes, all-six-face single/mixed seams and disabled edges,
machine seats versus tier joins, render metadata round-trip and cache identity.
The native verification also repeats processing and TOP regressions. Existing
render-packet tests now whitelist exactly the four new render-only scalar keys;
the old peer-alignment test explicitly exercises the neighbor-aware GAS/FLUID
adapter instead of assuming that a standalone pipe always uses a mixed lane.

Evidence directory: `tmp/gas-pipe-r1/`. The only client save used is the owned
`Copper-Cable-Visual-Audit` in the isolated game directory. Existing machine and
pipeline positions are reused without resetting their materials. New bounded
art fixtures are separate from ordinary saves and refuse occupied positions.

## Native client acceptance

`python scripts/verify-gas-pipe-client.py --disposable-world-confirmed` completed
with exit 0. Its 15 targeted in-world checks all passed:

1. All 64 connection masks, mesh winding, normals and physical bounds.
2. GAS single/mixed continuity on all six faces and disabled-side refresh.
3. Machine flange placement versus ordinary same-kind tier joins.
4. Render metadata serialization and cache identity.
5. FLUID single/mixed seams and machine seats on all six faces.
6. Stable lane order and neighbor-aware peer alignment.
7. Render packet privacy with the exact eight-key whitelist.
8. All four-kind straight-lane combinations remain disjoint.
9. Transfer ticks do not replace static render model data.
10. Existing compact-bundle armor reducer regression.
11. Electrolyzer one-batch resource ledger.
12. Independent gas-output backpressure.
13. Shared gas-output transfer budget.
14. TOP empty/single conduit regression.
15. TOP bounded mixed-mode regression.

Results are in `tmp/gas-pipe-r1/verification.log` and
`tmp/gas-pipe-r1/client/results.json`. These are targeted checks, not a claim that
the complete project test suite or a production modpack has passed.

Nine original 1920x1080 native screenshots were captured and visually inspected:

- `client/pipeline-overview.png`
- `client/pipeline-underside.png`
- `client/gas-seat-close.png`
- `client/water-seat-close.png`
- `client/tank-gas-seat.png`
- `client/six-way.png`
- `client/mixed-adapter.png`
- `client/fluid-mixed-adapter.png`
- `client/tier-joins.png`

Paths are relative to `tmp/gas-pipe-r1/`. The underside view shows the small gas
tee seated against the machine plinth and both tanks without a visible gap.
The feed-water view shows centered pipe/flange anchors instead of the old
offset square rod. The six-way fixture no longer has the oversized cube hub.
Mixed adapters visibly jog to the retained narrow lanes; tier joins remain
coaxial. Mixed bundles still retain their older box-shaped housing, and the
existing metal sprite produces visible longitudinal surface grain. Neither is
represented as a completed redesign or a subjective final art approval.

One additional actual client resource reload completed without failure. Its
status file was required to have a newer modification time than before the
request and report `reload_complete=true` with an empty failure string.
Evidence: `client/final-reload-status.json` and
`client/pipeline-after-reload.png`. The latter was inspected after cache rebuild.
HUD was restored and the client was left running in creative mode beside the
existing pipeline. The continuing `runClient` process has no final exit code.

## Remaining boundaries

- Non-fluid/gas single-kind pipes and the internal multi-kind housing are not redesigned.
- No arbitrary third-party off-center visual-port metadata is invented. The new
  neutral machine seat is centered on the existing capability face boundary.
- This does not promote the entire experimental electrolyzer/copper resource
  pack into release resources or change its silhouette.
- Exact curved collision, a new fairness scheduler, configurable fluid filters,
  new port roles and a broad machine-model rewrite are outside this batch.
- Dedicated multiplayer and chunk-unload stress remain separate acceptance
  surfaces. Client and server should use matching updated mod builds.

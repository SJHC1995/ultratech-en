# Water Electrolyzer GUI - Single-machine In-game Pilot

Date: 2026-12-09

## Requested boundary

Implement one actual game screen first, not a web-only preview and not a
replacement for every industrial GUI. The earlier HTML study is not runtime
evidence. The owning ID remains `ultratech:water_electrolyzer`.

Other industrial machines still use `IndustrialProcessMachineScreen`.
`BaseMachineScreen`, `BaseMachineContainer` and the shared background texture
provider are unchanged by this pilot. Their previously documented defects
are not marked resolved globally.

## Implementation

- `WaterElectrolyzerScreen`: native 256x240 container screen; ordinary Minecraft
  fonts, opaque rectangular panels and real slot frames. No web view, new GUI
  texture or external image asset is involved.
- `WaterElectrolyzerLayout`: menu and screen coordinate contract. Six machine
  slots remain indices 0..5; player inventory remains indices 6..41. The shared
  slot-index/shift-click contract is not reordered.
- `IndustrialProcessMachineMenu`: only the exact water-electrolyzer ID gets
  these coordinates and additional synchronization. All other IDs retain their
  old construction path, including the primitive kiln's reserved slots.
- `ElectrolyzerMenuData`: menu-only, server-authoritative fluid registry IDs,
  amounts and capacities for the real three input/three output tanks, plus
  stored FE/capacity. All complete integers are split into two 16-bit words;
  signed vanilla container transport is reconstructed using unsigned masks.
- Forty extra data words follow the existing fifteen only on this menu.
  No new C2S action or global network packet is added. Server/client must use
  the same updated mod build; stale-client compatibility is not promised.
- The UI groups matching recipe fluids by identity and exposes all individual
  tanks in hover details. The gauge capacity is the capacity of its occupied
  group, not an invented total capacity for the whole machine. Empty reserves
  are shared and disclosed in the tooltip; multiple occupied tanks show xN.
- Progress, input-ready and output-blocked flags come from existing processing
  data. Displayed FE/t is recipe demand, not consumption while stopped.
- The canonical recipe remains 500 mB water to 330 mB hydrogen and 165 mB
  oxygen at 150 FE/t for 200 ticks. No recipe, energy behavior, tank capacity,
  catalyst, canister or extra ingredient was introduced.
- English strings are generated through `ModLanguageProvider`, including the
  two previously missing fluid-type descriptions exposed by the new tooltip.

This first pilot targets the existing canonical electrolysis recipe. Alternate
recipe IDs, quality-tag-specific presentation and arbitrary datapack changes
are not a completed compatibility surface. Stored fluid NBT is not modified
by this UI; the menu samples identities/amounts/capacities, not full fluid tags.

## Actual client setup and evidence

Game directory: `tmp/conduit-client-audit/game`.
Save: `Copper-Cable-Visual-Audit`, not an ordinary player save.
New isolated bay: machine [82,64,14], creative FE source [81,64,14].
The original four-side cable fixture is not repurposed.
Capture helper: `scripts/capture-electrolyzer-gui-client.py`.
Evidence directory: `tmp/electrolyzer-gui-client/`.

`running-produced.png` is an actual client screenshot. Starting water was
supplied to the server-side test fixture; the real recipe then ran. The
following server NBT query recorded water 2500 mB, hydrogen 330 mB and oxygen
165 mB, matching the visible separate gauges. These output quantities were
produced by the recipe, not fabricated UI counters.

Additional actual snapshots cover missing input, zero FE with the source
removed, and output blocked by two full oxygen tanks while hydrogen space
remains. Those controlled storage conditions are server test setup, not
simulated frontend buttons. The client screen is `WaterElectrolyzerScreen`,
has 42 real slots and was captured at GUI scale 3.

## Verification history and outstanding acceptance

- Environment check: passed, fixed Forge 47.4.4 / Java 17 / Parchment stack.
- First compilation exposed Java's screen-factory generic inference issue;
  an explicit common container-screen return type corrected it.
- `runData build`: passed after correction, then passed again after fluid-name
  fixes. DataGen runs before a subsequent resource/build/client invocation so
  the latest generated language entries are actually merged into the runtime.
- The first actual client opened and processed correctly. Initial tooltip
  captures exposed raw fluid-type translation keys; English names were added
  at the DataGen source rather than editing generated files by hand.
- An optional in-world GameTest attempt then crashed in the vanilla
  `ReportGameListener.spawnBeacon` failure-reporting path before a structure
  position was available. That attempt is not counted as a test pass.
- The ordinary client directory lacked `gameteststructures/inventory_safety.snbt`;
  the existing Gradle fixture-copy task normally targets `run-gametest` only.
  The exact existing source fixture was copied to the isolated client directory
  for retry. No production structure resource or vanilla error handler was patched.
- Initial crash report and failed launch log are retained, not replaced with
  successful-looking evidence. The latest retry result must be recorded below.

Remaining acceptance includes wider fluid/recipe variants, more display sizes,
multiplayer validation and user visual approval. This is not a migration of the
other six screen families or a general menu-sync fix.

No commit, push, publication or installer update was requested or performed.

## Verified retry

The missing dev fixture was staged without changing production assets. The test
probe was also corrected to observe `ContainerSynchronizer.sendInitialData`:
ordinary `ContainerListener` updates are sparse and do not prove the total data
word count when values are zero. The production synchronization implementation
did not need a corresponding change.

Both tests then passed in the actual integrated server:

- `signedwirewordsandslots`: passed, 143 ms. Checks the complete 55-word initial
  menu contract, signed-short round-trip of 60000 FE/capacity, actual water
  identity and 3000 mB amount, 4000 mB tank capacity, and 42 bounded,
  non-overlapping slots.
- `otherprocessmenukeepscontract`: passed, 56 ms. Checks the primitive kiln's
  unchanged 15-word menu and machine/player inventory coordinates.

Evidence: `tmp/electrolyzer-gui-client/gametest-retry-results.json` and
`client-verified.log`. The earlier failed attempt remains in `client.log` and
the corresponding crash report. It was not reclassified as successful.

The current runtime language file was checked for both fluid-type descriptions.
Fresh GUI captures are under `tmp/electrolyzer-gui-client/verified/`.
The active `runClient` is deliberately left open for user inspection; no exit
code is claimed for that still-running invocation. DataGen/build command logs
and the earlier graceful restart's exit 0 are recorded separately.

## R2 follow-up

The narrower process-oriented refinement, three-scale client review and new
verification evidence are documented in [Water Electrolyzer GUI R2](WATER_ELECTROLYZER_GUI_R2.md).
The R1 evidence above remains historical and is not overwritten by R2.

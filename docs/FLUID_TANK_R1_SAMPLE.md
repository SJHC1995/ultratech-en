# Basic fluid tank R1 sample

## Contract

- Only the Basic tank receives the new static cube model and instrument-panel GUI.
- All eight ordinary tank tiers receive exact, split-word menu synchronization.
- Stable registry IDs, capacities, stage gates, recipes, storage NBT, fluid handling,
  face-button IDs and player inventory indices are unchanged.
- The user chose a model-fitting composite collision/selection shape, NOT a full cube.

## Geometry

`BasicFluidTankGeometry.CUBES` is the single source for DataGen and the Basic
block's optimized VoxelShape. The sample has 42 axis-aligned cube elements:
skid, top frame and lid, seven vessel sections, four boundary flanges and necks,
and four protected sight strips. Bounds stay in [0,16] on all axes.

The cut corners use one-model-pixel steps. This deliberately differs from the
external proposal's unverified 45-degree slabs: axis-aligned visible cubes and
collision volumes can match exactly, without an invisible rotated envelope.
Six centerline seats meet block boundaries; only four require protruding necks.
Full-footprint decks do not imply a full-body collision shape: the middle corners
and cover grooves remain empty.

There are no meshes or OBJ assets. Six reusable 32x32 material tiles are generated
by `ModBasicTankTextureProvider`. The sight strips are dark, opaque static
backings with NO painted liquid level. Dynamic world fluid and translucent glass
are explicitly deferred. The GUI already uses the actual fluid sprite and tint.

## Exact menu values

`FluidTankMenuData` follows the existing `ElectrolyzerMenuData` transport pattern.
Amount, capacity, transfer limit, input rate, output rate and registry fluid ID each
use two 16-bit words; six scalar face modes follow, for 18 words total. Decoding
masks signed wire shorts before recombination. Fluid identity and amount now come
from the same menu sample, not a potentially stale client block entity.

This changes the live menu wire contract, so client and server must update
together. It does not migrate or alter saved tanks. Broader network optimization
is not included: exact GUI state must not be replaced by quantized visual levels.

## GUI

- Basic screen: 176x174 logical pixels, unchanged 36 real inventory slots.
- Title, tier, fluid name, amount, capacity, percentage and honest state are visible.
- Actual still sprite and Forge tint replace the previous ID-hash color.
- Six direction-letter tiles retain original button IDs and display mode arrows.
- Empty/low/half/full gauge states are distinct; only full reaches the top.
- Exact values remain available in tooltips; long labels are clipped with ASCII dots.
- Filling/draining/flowing labels have a ten-tick presentation hold only.
- No invented pressure, temperature, alarms, processing slots or energy requirements.
- Non-Basic tanks keep their current screen during sample review.

## Validation and remaining work

Native GameTests in batch `fluid_tank_r1` cover all eight menu tiers through signed
wire-word mirrors, actual player-slot coordinates, six boundary seats, recessed
shape space and gauge edge cases. Development-only client snapshots are enabled
by the existing `ultratech.copperNetworkStudy` switch and excluded from release jars.

Record actual command outcomes and native screenshot paths in
`tmp/fluid-tank-r1/`; do not treat an editor preview as native-client evidence.
Required checks: runData, build, GameTest batch, Basic native model/GUI and Advanced
40000/64000 plus Nihility large-number menu samples. Later work: visual review,
dynamic world fluid, targeted render-pass validation and deliberate eight-tier
rollout. No claim is made that the current sample outperforms Mekanism.

## Observed R1 results

- `runData --offline --no-daemon --console plain`: exit 0, 1m 37s.
- `build --offline --no-daemon --console plain`: exit 0, 5m 31s; jar CRC passed,
  new GUI language keys and all 42 cubes present, development fixtures excluded.
- Native `/test run alltierssurvivesignedmenuwire`: passed (144ms).
- Native `/test run cubeshapehasrealrecessesandsixflushseats`: passed (24ms).
- Native `/test run gaugeneverreportsfalsefull`: passed (27ms).
- The native client reported Basic 0/16000, 8000/16000, 16000/16000; Advanced
  40000/64000; Nihility 262143999/262144000 and 4096000 mB/t transfer limit.
- Six screenshot states plus a real fluid-conduit connection were captured under
  `tmp/fluid-tank-r1/`, with no preview resource pack supplying the tank model.
- Native client exited normally (0); the previous resource-pack selection was restored.

The Blockbench MCP import was unresponsive, so it is not editor-validation
evidence. `tmp/fluid-tank-r1/basic-fluid-tank-r1.bbmodel` is an editable cube-only
project derived from the validated DataGen JSON, with embedded material textures.
Unrelated copper study fixtures in the distant test scene require their own study
pack and can show missing textures when that pack is disabled; the tank and its
real fluid-conduit connection did not rely on those fixtures.

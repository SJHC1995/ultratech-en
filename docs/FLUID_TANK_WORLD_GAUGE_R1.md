# Basic fluid tank world sight gauges R1

## Scope

Basic only. Four flat liquid readings sit in front of the existing opaque dark
backings. This is not a transparent tank volume, a glass simulation, or a new
fluid container. The 42-cube DataGen model and exact collision/selection union
are unchanged. Other seven tiers, R2 GUI, inventory item model, saved NBT,
capacity, transfer rules, stage gates and menu protocol are unchanged.

## Contract

`BasicFluidTankGauge` defines the common model-unit coordinates. The real visible
North opening is x=12..13, y=3.5..12.5; half of the authored backing is hidden by
the vessel. Its liquid plane is z=3.4, 0.1 model pixels in front of the backing,
but behind the guard front at z=3.25. Four clockwise rotations produce East,
South and West readings. Hidden 0.03-pixel side and endpoint overlaps avoid
seams. Only full readings overlap the upper cap. No top, back or side fluid
faces are emitted. Geometry is a single-sided, outward-wound quad per gauge.

Empty/invalid capacity emits nothing. Positive partial readings use
`clamp(9 * amount / capacity, 0.5, 8.5)` model pixels; full alone uses 9.
The bottom/top display clamps are deliberate visual approximations, not exact
volumetric measurements. The GUI remains the source of precise mB values.

The BER reads the existing defensive-copy getter once per visible Basic tank.
No misleading mutable "read-only" FluidStack accessor was introduced. No
per-tank animation state, smoothing, client tick simulation, particles or
per-frame geometry collections are added to production code.

## Rendering and synchronization

The pinned mapped Forge source confirms `Sheets.cutoutBlockSheet()` uses
`RenderType.entityCutout(LOCATION_BLOCKS)` and the entity vertex format, default
back-face culling and no alpha blending. Sprite and tint come from the actual
FluidStack client extension. Model-coordinate UVs crop rather than stretch the
animated atlas sprite. RGB is preserved; tint alpha is intentionally not blended
in this first flat-gauge pilot. This is not a claim of faithful translucent-fluid
rendering. Texture-alpha cutout still applies.

Each face samples its adjacent world's packed light, raising block light only
to the fluid type's own emission, preserving sky light. Ordinary water is not
forced full-bright. No depth-test bypass, manual global render-state changes or
private shader are used. Vanilla BER view distance remains 64 blocks, not an
unbounded off-screen renderer.

Existing `onContentsChanged`, block updates, initial update tags and update
packets are reused. No packet format or transfer logic changes were made.
Packet coalescing counts, absence of chunk rebuilds, numerical brightness
differences and 100/300-tank performance are not asserted without measurement.
The observer under `gametest/` records actual client BE state with no menu open;
it is opt-in and excluded from release jars.

## Validation

Record build, native GameTests and disposable-client observations in
`tmp/fluid-tank-world-r1/`. A direct packet/tag mirror test is not a two-client
network test. Screenshots must be labeled as native captures, with any crops
identified. Unexecuted parts of the external proposal remain explicit risks.

## Executed results (2026-12-11)

Environment preflight passed for the pinned stack. `compileJava --offline
--no-daemon --console plain` exited 0 (23s); `build --offline --no-daemon
--console plain` exited 0 (2m 44s). The release jar contains the renderer and
gauge classes and no `gametest/` classes. Existing deprecation/Gradle 9 warnings
remain; the project was not migrated to another toolchain.

`runClient -Dultratech.clientRunDir=tmp/conduit-client-audit/game
-Dultratech.clientAutomation=true -Dultratech.copperNetworkStudy=true --offline
--no-daemon --console plain` exited 0 (10m 48s), after a normal save/shutdown.
`runData` was not rerun: no DataGen, texture, model, language or recipe input was
changed. The generated Basic model still has the same 42 elements. Geometry,
storage, menu and R2-screen hashes were recorded in `unchanged-contracts.json`.

### Native GameTests

The following `/test run` commands passed in the disposable integrated-server
world; see `gametests.json` and `client.log`:

| Test | Native result |
| --- | --- |
| `worldgaugehashonestendpoints` | passed, 308 ms |
| `worldgaugeplanesarevisibleandoutward` | passed, 31 ms |
| `worldgaugepacketneedsnoopenmenu` | passed, 25 ms |
| `alltierssurvivesignedmenuwire` | passed, 84 ms |
| `cubeshapehasrealrecessesandsixflushseats` | passed, 16 ms |
| `r2panelgapsareinsideonlywhilevisible` | passed, 50 ms |

The geometry test checks visible center points against the actual cube union,
hidden seam overlaps, opaque backing depth and outward winding. It does not
mathematically prove visibility at every possible camera angle. The packet test
uses a tag/packet mirror and checks fluid replacement, empty state and defensive
copy isolation; it is not a substitute for a remote-client network test.

### Native captures and actual transfers

All full captures are unretouched 1920x1080 framebuffer images. `-detail.png`
files are crops only. `native-empty-half-full-contact.png` is explicitly a
labeled side-by-side assembly of three native crops, not a new game frame.

- `native-water-0/1/4000/8000/12000/15999/16000.png`: actual client amounts map
  to 0/0.5/2.25/4.5/6.75/8.5/9 model pixels, with no menu open. The empty gauge
  is dark; the half and full surfaces have visibly different upper edges.
- `native-half-north/east/south/west.png`: a half reading is visible on every
  cardinal side; the existing south pipe remains attached. Above/below and
  oblique captures show the rails/decks occluding the reading rather than it
  rendering through the structure. No flicker was noticed in this short check;
  that is not a quantified long-distance z-fighting guarantee.
- `native-fluid-lava/coolant/water.png`: actual fluid identity changes between
  lava, UltraTech coolant and water produce orange/cyan/blue readings without
  old-fluid residue. These are not palette edits to screenshots.
- `native-night-water/lava.png`: water darkens with the surroundings while
  lava remains visibly self-lit. No new dynamic world-light source was added;
  this is the fluid surface's lightmap/emission treatment only.
- `native-transfer-observations.json`: a temporary neighboring Basic tank used
  the existing fluid capabilities and server tick routines. With GUI closed,
  client fill observations were 2500, 5000, 7500, 10000, 13000, 15500, 16000 mB;
  drain observations were 14000, 11500, 9000, 6500, 4000, 1000, 0 mB. Both
  neighboring tanks may actively transfer, so these are not a new single-port
  throughput benchmark. Fill/drain endpoint captures and the client-state
  history corroborate a real world update path independent of menus.
- `native-initial-tracking.json`: the original full fixture was received before
  opening a tank menu. `native-before-retrack.png` / `native-after-retrack.png`
  and matching client snapshots confirm full water persisted after teleporting
  far enough for the client to unload it, then returning without opening a menu.

The temporary source tank was removed and verified as air, Basic was restored
to 16,000 mB water with all six Both modes, and the player returned to the
original position/orientation in Creative. HUD visibility was restored and the
test world's fixed noon restored. Pre-test GUI/fullscreen/resource-pack options
were preserved.

## Remaining limits

- This is a one-model-pixel sight opening, best read nearby. Widening it is a
  separate geometry/collision decision, not part of this implementation.
- No smooth interpolation; the display follows actual synchronized contents.
- No actual glass/translucent-fluid blending, waves or volume top surface.
- No two-client/dedicated-server session, server restart, shader-pack/Fabulous
  sorting matrix, resource-pack reload, or comprehensive adjacent-glass/fluid
  occlusion matrix was executed.
- No 100/300-tank frame-time test, packet counting, chunk-rebuild profiling or
  precise brightness/depth-buffer bound has been measured. No numerical claims
  about those properties are made.
- Other tiers deliberately retain their previous world models and do not draw
  this Basic-only BER. Item models and R2 source were unchanged, but every
  inventory/hand rendering perspective was not newly reviewed.

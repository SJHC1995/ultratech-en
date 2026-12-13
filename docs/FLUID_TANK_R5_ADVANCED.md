# Fluid tanks R5: Advanced sample

The Advanced tank (stage 9, 64,000 mB, nominal 1,000 mB/t) now uses the
instrumented design alongside Basic (stage 4, 16,000 mB, 250 mB/t).
The two use the same menu, renderer and screen. Elite through Nihility
still take the legacy model, collision and screen paths. No changes to
registry names, storage, research, recipes, network format or transfer rules.

## Extending a tank

- Select the profile in FluidTankGeometry.forTier. The cube list drives both
  ModBlockStateProvider and the optimized block shape. Do not register a
  separate block entity, menu or renderer. The pre-R5 Basic-only classes
  are now FluidTankGeometry, FluidTankGauge, FluidTankRenderer,
  InstrumentedFluidTankScreen and ModTankTextureProvider.
- Each profile supplies its own sight plane to the glass, guard rails,
  embossed marks and four outward-facing fluid quads. Coordinates are in
  sixteenths. Basic uses depth 2.70 and Advanced 1.10. Both expose a 2.5 by
  9 window, with an honest empty/full indication and three scale marks.
- Keep the outer port seat flush, centered and 7 units wide. The six face
  mode decals share this footprint. Blue and amber denote flow direction,
  not tank tier. The additive material tiles use the existing tank_r1 path.
- Basic retains its 56 cubes. The 75-cube Advanced model has twin rings,
  four inset tension rods with brass locks, an armored gauge recess and
  deeper sockets with isolating gaskets. The frame is structural decoration;
  it does not implement pressure mechanics.
- The screen selects the tank item from the open menu's tier, not a fixed
  Basic item. The side-panel JEI exclusion applies to both tiers. The title
  leaves room for the actual tier label. Rate bars show nominal utilization;
  the number represents observed transfers, including neighbor activity.

## Verification

- Gradle runData and build passed. A second build after the hydraulic
  rendering fix reused the same processed resources. Snapshot check:
  22,334 client assets, zero missing, unstable or mismatched.
- The R4 Basic model and common material files matched their pre-run
  snapshots. Advanced uses five new opaque 32x32 material tiles. In a
  straight-on projection of each gauge only the three index marks cover
  the opening (1.42 percent of its area).
- Isolated client: Advanced world levels of 0, 1, 32,000, 63,999 and
  64,000 mB yielded 0, 0.5, 4.5, 8.5 and 9 model pixels. Menu readings
  were 0, 2, 26, 51 and 52 GUI pixels. Six side buttons and 36 inventory
  slots; cycling North changed only North. Basic reused the screen and
  Elite opened the legacy screen.
- Two active Advanced tanks recorded 2,000 mB/t in either direction
  in separate trials. Each endpoint performed a transfer. Nominal transfer
  per tank remains 1,000 mB/t; no new per-network cap was introduced.
- A standard steel pipe reported east and west neighbors but was invisible:
  HydraulicPipeBlock inherited the invisible block entity render shape.
  It now selects its existing multipart model. No transfer logic changed.
- All 14 integrated game tests passed, including the hydraulic render
  regression and the two profile shape and sight checks. The final offline
  runClient exited 0 after the isolated world saved. One earlier launch
  stalled during the Gradle connectivity check and was stopped. The retry
  used cached dependencies. No multiplayer or custom font tests.
- Local evidence: tmp/fluid-tank-r5/{tanks-linked,pipe-seat,advanced,fill}.png
  and gametests.json. The optional comparison pack only overrides the
  electrolyzer in this disposable client. Its north state is a rotated
  reference for the A/B camera, NOT a production blockstate. The 64-cube
  electrolyzer is a visual study, not included in the release jar.

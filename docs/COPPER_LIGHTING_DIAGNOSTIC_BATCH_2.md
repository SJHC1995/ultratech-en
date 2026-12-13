# Copper lighting diagnostics: E2

Date: 2026-12-08. Follow-up to `COPPER_LIGHTING_DIAGNOSTIC_BATCH_1.md`.

## Scope and conclusion

E2 was executed in the real Forge 47.4.4 client, Minecraft 1.20.1, Java 17,
Parchment 2023.06.26-1.20.1. This is an opt-in development experiment, not a
production cable replacement or a release-quality visual acceptance.

The prominent bend shade discontinuity is sensitive to native cardinal-face
shading, not removed by turning off outer model AO. Disabling shade removes
the discontinuity but flattens the cable. Do not adopt shade-off as the fix.
The separate quad AO flag does affect measured pixels, especially near the
floor; it is not a substitute for correcting directional shading.

## Fixture and controls

Owned disposable world: `Copper-Cable-Visual-Audit`, under
`tmp/conduit-client-audit/game`. No normal player save was modified.

- Real `ultratech:conduit_bundle`, single copper electric conduit, tier 1.
- Root at `(18,64,12)`, neighbors UP and NORTH; observed blockstate mask 6.
- Identical three-node fixture translated four blocks upward.
- Camera at `(20,64.15,13.9)` or four blocks higher, aimed at
  `(18.5,64.8,11.95)` or the corresponding translated target.
- Noon, clear weather, spectator, no movement during captures.
- Native screenshots are 1920x1080 framebuffer PNGs, not redraws or composites.
- Smooth lighting stayed enabled; experimental Forge lighting stayed disabled.
- The source OBJ vertices, normals, UVs, directions, and vertex colors were
  not changed by E2. Copied quad vertex arrays are asserted identical.

`CopperE2Experiment` reads `copper-e2.properties` at model bake. It overrides
all three outer AO overloads and independently selects quad shade and quad AO.
Outer AO has no ModelData parameter: that switch is model-wide for the opt-in
study, not claimed to be copper-aware. The tested fixture is copper-only.

| Case | Outer AO | Quad shade | Quad AO | Bake generation |
| --- | --- | --- | --- | --- |
| native | Delegate (observed true) | Keep true | Keep false | 2 |
| ao_off | Force false | Keep true | Keep false | 3 |
| shade_off | Delegate (observed true) | Force false | Keep false | 4 |
| both_off | Force false | Force false | Keep false | 5 |
| quad_ao_true | Delegate (observed true) | Keep true | Force true | 6 |
| repeat_native_1 | Delegate (observed true) | Keep true | Keep false | 7 |
| repeat_native_2 | Delegate (observed true) | Keep true | Keep false | 8 |

Every case has ground and air frames. Status snapshots recorded 64 selected
quad lists and 4,574 selected quads after every reload. Each case observed
30 calls to the expected outer AO result and zero to the opposite result.
These are bake-generation/cache-shape observations, not a heap-retention test.

## Measured image comparisons

`scripts/analyze-copper-e2-matrix.py` reads the originals without changing or
exporting any image crops. Its numeric ROI is `(800,275)-(1070,675)`. The fixed
pixel mask is the connected foreground cable in native-ground intersected
with dark native-air pixels, avoiding projected older cables in the air view.
One boundary pixel is excluded; 33,154 foreground pixels remain. This is a
local cable comparison, not a full-frame equality claim or a photometric test.

| Comparison with native | Ground changed pixels | Air changed pixels | Maximum RGB channel delta, ground / air |
| --- | --- | --- | --- |
| Outer AO off | 0 | 0 | 0 / 0 |
| Quad shade off | 28,218 | 28,218 | 30 / 30 |
| Both off | 28,218 | 28,218 | 30 / 30 |
| Quad AO true | 11,138 | 1,269 | 9 / 1 |
| Repeat native 1 | 0 | 0 | 0 / 0 |
| Repeat native 2 | 0 | 0 | 0 / 0 |

Shade-off and both-off are also identical on the measured pixels at both
elevations. Mean absolute RGB-channel differences for quad-AO-true are
1.3620076008928033 near the floor and 0.015412921517765578 in the air. They
must not be reported as zero just because the difference is visually subtle.

Visual inspection of the native, outer-AO-off, shade-off, both-off and
quad-AO-true evidence confirms that shade-off flattens the surface rather
than providing a satisfactory smooth cylindrical-lighting solution.

## Source-grounded interpretation

E1 established that the raw baked quads have `shade=true` and
`hasAmbientOcclusion=false`. In the installed Forge source, the vanilla AO
face path calls `ForgeHooksClient.calculateFaceWithoutAO`. A quad with AO
disabled is handled with a single directional `getShade` value and lightmap
sample rather than the ordinary AO-face calculation. Thus outer AO selection
and the quad AO flag are distinct controls; the raw flag alone did not prove
which outer path had been selected. E2 now records the outer results too.

Together with E0/E1's matching geometric normals and baked directions, the
direction-shade A/B supports investigating continuous normal-based lighting
next. It does not establish that every junction is watertight, certify every
environment, or justify rewriting vertex colors immediately.

## Reproduction, failures, and evidence

1. Start the existing isolated study client with copper study and automation
   enabled; enter the owned disposable world.
2. Run `python -B scripts/run-copper-e2-matrix.py`.
3. Run `python -B scripts/analyze-copper-e2-matrix.py`.

MC Pilot's direct `chat.command` did not intercept the Forge client commands
in this environment: the server rejected them as unknown. The first runner
was stopped while waiting; it is not a successful test. The corrected runner
uses real ChatScreen input (`T`, command text, Enter). All seven reloads then
completed. Vanilla world commands still use the bridge command action.

Evidence under `tmp/conduit-client-audit/`:

- `e2/matrix.json`: effective settings, AO counters, cameras, real blocks.
- `e2/comparison.json`: numeric results and SHA-256 of all 14 raw screenshots.
- `e2/<case>-ground.png` and `e2/<case>-air.png`: original frames.
- `scene-protocol.jsonl`: bridge request/response trail, including failed setup.
- `e2-client.log`: real client, resource reloads and orderly shutdown.
- `e2-build.log`: subsequent build verification.

The runner restores baseline settings on disk in `finally`. The last active
case was baseline-equivalent. The world was saved and the owned client exited
normally. No global Forge setting, OS display setting, transport logic, tier,
collision shape, registry, progression, or production resource was changed.

## Validation and limits

- Forge environment check: exit 0.
- Matrix runner: seven completed cases, 14 frames, generations 2 through 8.
- Numeric validation: exit 0; repeat-image equality asserted on the fixed mask.
- Real `runClient`: exit 0 after save/quit and normal shutdown.
- Final `gradlew.bat build --offline --daemon --console=plain -x processResources
  -Dultratech.textureSmokeClient=true -Dnet.minecraftforge.gradle.check.certs=false`:
  exit 0, 31 seconds. One existing `ResourceLocation(String,String)` deprecation
  warning and Gradle deprecation notices remain; this is not a warning-free build.
- Release-jar inspection: exit 0. Diagnostic classes, MC Pilot classes and study
  assets are absent from `build/libs/ultratech-2.0.0-demo.jar`.
- Changed-file ASCII check, Python syntax check and scoped `git diff --check`:
  exit 0. No commit, push or release was performed.
- `runData` was not run: no registry, recipe, tag or production asset changed.
- `processResources` was skipped: existing unchanged resource output was reused.
- A final source-only cleanup shares the immutable selected map between wrappers,
  avoids a redundant inner `getQuads` call, and logs effective E2 settings. The
  screenshots predate that non-shading cleanup; the final build verifies it.

No production adoption yet. Socket/contact proportions, junction interior
overlaps, selection/collision matching, multiple conduit kinds/tiers/endpoints,
transport throughput, multiplayer, dimensions, Embeddium/shaders, and actual
cache object reclamation remain unverified or pending from earlier batches.

Next bounded experiment: preserve world lighting while evaluating continuous
normal-based diffuse shading on this same copper fixture, with an unmodified
native control. Do not use emissive/fullbright output, disable global AO, or
expand the material/tier matrix to hide this unresolved surface problem.

# Copper lighting diagnostics: E3 continuous diffuse experiment

Date: 2026-12-08. Follows `COPPER_LIGHTING_DIAGNOSTIC_BATCH_2.md`.

## Result and boundary

Implemented a development-only, opt-in continuous-normal diffuse experiment
on the existing single-copper network preview. The bend no longer has the
same abrupt cardinal-direction shade transitions, while its cross section
retains directional contrast. Night darkens it and a real torch lights it.
It is visibly different from the flat shade-off control.

This is not a finished production renderer. The existing OBJ stores flat
face normals. E3 does not average adjacent normals or produce smoothly
interpolated cylindrical vertex normals; low-poly facets remain. No geometry,
UV, material palette, texture, tier, collision, gameplay or save format changed.

## Implementation

`CopperNormalDiffuseStudy` uses the inspected Forge 47.4.4
`QuadLighter.calculateShade(normalX, normalY, normalZ, constantAmbientLight)`.
It normalizes each existing packed signed-byte normal, multiplies vertex RGB
by the continuous diffuse factor, then marks that quad `shade=false` so the
renderer does not apply cardinal-face shade a second time. It preserves the
original quad AO flag, tint, sprite and direction. Every non-color vertex
integer is asserted unchanged: this includes packed light, geometry, UVs and
normals. The alpha byte is retained when rebuilding the color integer.

This use of vertex RGB is diffuse modulation, not emissive/fullbright output.
No fixed bright lightmap is written. The normal game lightmap still controls
day/night and block-light response. Outer AO continues to delegate normally;
the global smooth-lighting and Forge pipeline options are not changed.

The existing development experiment settings accept `normal_diffuse=true`.
It cannot be combined with AO-off, shade-off or a changed quad-AO flag. This
prevents an ambiguous experiment with several lighting changes enabled.

### World-aware selection and cache lifetime

`getModelData` samples the six directional shade values plus the unshaded
factor from the actual `BlockAndTintGetter`. Only the inspected ordinary and
constant-ambient palettes are recognized. Unknown palettes or missing model
data use the original native selected quads instead; fallback counts are
reported. No world, block entity or dimension reference is stored in a cache.

Two immutable 64-mask maps are created per diffuse-enabled bake. All wrappers
share them. In constant-ambient dimensions, the renderer applies 0.9 even to
`shade=false`: the stored RGB multiplier compensates that one factor so it
is not applied twice. This branch was constructed with invariant checks but
was NOT exercised in a Nether/End game capture; it is not runtime-certified.

Per-bake normal/fallback counters are included in `copper-e2-status.json`.
Native/E2 controls are the default; old E2 settings without the new field
remain valid. Diagnostic classes remain under the excluded `gametest` package.

## Actual client test

Minecraft 1.20.1, Forge 47.4.4, Parchment 2023.06.26-1.20.1 and Java 17.
The shell initially selected Java 21; the environment check rejected it.
The process-local Java environment was corrected to the installed Java 17,
and the baseline check passed before compilation. No system Java setting changed.

Used the same owned disposable world, mask-6 copper fixture, coordinates,
cameras and 1920x1080 native framebuffer captures as E2. No ordinary save was
opened. Only a temporary torch at `(17,64,12)` and time-of-day were changed.
The torch was removed and noon restored after testing. No fixture terrain or
conduit was rebuilt for E3.

| Case | Diffuse | World lighting | Captures | Generation |
| --- | --- | --- | --- | --- |
| day_native | Native cardinal | Noon | Ground, air | 2 |
| day_normal | Continuous normal | Noon | Ground, air | 3 |
| day_flat | Shade-off control | Noon | Ground, air | 4 |
| night_native | Native cardinal | Midnight | Ground | 5 |
| night_normal | Continuous normal | Midnight | Ground | 6 |
| torch_native | Native cardinal | Midnight plus torch | Ground | 7 |
| torch_normal | Continuous normal | Midnight plus torch | Ground | 8 |
| repeat_day_native | Native cardinal | Noon restored | Ground, air | 9 |

Each diffuse case observed 30 normal-map selections, zero native fallbacks
and only the ordinary world palette. All eight cases recorded 64 native
mask lists / 4,574 quads and observed outer AO true. The two diffuse maps
contain an additional 128 mask lists. This bounds the designed cache shape,
not a heap/GC reclamation certification.

### Measured image evidence

The read-only comparison uses the E2 cable ROI `(800,275)-(1070,675)` and a
fixed mask of 33,154 foreground cable pixels. Source screenshots are never
repainted, composited or overwritten. No image-generation service was used.

| Ground comparison | Changed pixels | Maximum RGB channel delta |
| --- | --- | --- |
| Native vs normal, noon | 31,076 | 14 |
| Normal vs flat control, noon | 31,321 | 25 |
| Initial vs repeated native, noon | 0 | 0 |
| Normal noon vs normal midnight | 33,154 | 38 |
| Normal midnight vs normal torch-lit | 33,154 | 38 |

Weighted mean RGB luma codes (not physical luminance) on that fixed mask:

- Continuous normal, noon: 37.63618402002774.
- Continuous normal, midnight: 12.320068872534234.
- Continuous normal, midnight plus torch: 35.41830080834891.
- Flat shade-off control, noon: 53.0946.

These support preserved world-light response in this fixture, not a claim of
universal lighting compatibility. Visual inspection also confirms that the
torch is outside the measured cable and the scene becomes dark at midnight.

## Reproduction and evidence

Start the existing isolated study profile, enter `Copper-Cable-Visual-Audit`,
and use the bridge port actually opened by that client. This run used 25560.
The screenshot helper now respects an explicit `MCT_CLIENT_WS_PORT` override
while retaining its existing 25564 default. An initial attempt at 25564 found
no listener; no test was counted until the real client port was verified.

```powershell
$env:MCT_CLIENT_WS_PORT = '25560'
python -B scripts/run-copper-e3-matrix.py --disposable-world-confirmed
python -B scripts/analyze-copper-e3-matrix.py
```

The runner requires explicit disposable-world confirmation, validates the
existing copper fixture and verifies the torch target starts as air. Like
E2 it sends the Forge client reload/status commands through real ChatScreen
input. Setting already-air back to air caused harmless server no-op messages
in some raw frames; target block observations, not those command replies,
verify the torch state. The messages were not edited out of the evidence.

Evidence under `tmp/conduit-client-audit/`:

- `e3/matrix.json`: effective modes, cameras, block observations and counters.
- `e3/comparison.json`: numeric results and SHA-256 of all 12 raw PNGs.
- `e3/day_normal-ground.png`: actual noon preview, not a target mockup.
- `e3/night_normal-ground.png` and `e3/torch_normal-ground.png`: world light.
- `e3-matrix.log`, `e3-client.log`, `e3-build.log`: execution evidence.
- `scene-protocol.jsonl`: local automation request/response trail.

## Validation and remaining work

The matrix runner and read-only image validator exited 0. Eight cases and
12 captures completed. The final native control matches the initial native
control exactly on the measured cable pixels. The world was saved and the
owned client quit normally; the active mode was native and disk settings
were reset to baseline. Build and jar inspection outcomes are recorded below.

- `check-forge-env.ps1 -ProjectRoot C:\ultratech-en`: exit 0 after selecting Java 17.
- `run-copper-e3-matrix.py --disposable-world-confirmed`: exit 0.
- `analyze-copper-e3-matrix.py`: exit 0, including native-repeat equality and
  night/torch response assertions.
- Real isolated `runClient`: exit 0 after orderly save and quit.
- `gradlew.bat build --offline --daemon --console=plain -x processResources
  -Dultratech.textureSmokeClient=true -Dnet.minecraftforge.gradle.check.certs=false`:
  exit 0, 26 seconds. Gradle deprecation notices remain.
- Release jar inspection: exit 0; no diagnostic, bridge or study assets shipped.
- Changed-file ASCII, Python syntax, trailing-whitespace and scoped
  `git diff --check`: exit 0.

The isolated client was launched with `runClient --offline --daemon
--console=plain -x downloadAssets -x processResources`, the same texture-smoke
and certificate properties above, plus `-Dultratech.clientAutomation=true`,
`-Dultratech.copperNetworkStudy=true` and
`-Dultratech.clientRunDir=tmp/conduit-client-audit/game`.

No `runData` was required: there were no registry, recipe, language, model or
production resource changes. The build reused unchanged `processResources`
output, explicitly skipping that task.

Remaining: true smooth vertex-normal design with intentional hard edges;
surface/detail and socket proportions; multiple tiers, kinds and endpoints;
selection/collision parity; transport and multiplayer; non-ordinary dimension
runtime validation; custom palettes; Embeddium, shaders and Forge's alternate
lighting pipeline. Do not ship this experimental RGB modulation as a general
shader-compatible solution. No production adoption, commit, push or release.

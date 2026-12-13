# Copper lighting diagnostics: E4 analytic sweep normals

Date: 2026-12-08. Follow-up to `COPPER_LIGHTING_DIAGNOSTIC_BATCH_3.md`.

## Bounded implementation

The next visual problem after E3 was faceted surface lighting and the join
between a bend and a straight cable. E4 adds analytic per-vertex sweep normals
to the opt-in copper preview, then uses E3's continuous normal diffuse path.
It does not increase polygon count, change the silhouette, replace textures,
or add speculative tiers. Production transport, registries, progression,
selection/collision and save data are unchanged.

`CopperSweepNormalStudy` reconstructs normals from the inspected generator's
centerlines: cylinder axes for straight jackets and the radius-4.8px quarter
circle plus its two tangent lines for bends. The jacket radius is 1.65px.
These constants are guarded by radial-distance and topology checks; if the
source geometry changes, re-audit it rather than silently smoothing a different
mesh. Normals are packed into the existing signed-byte vertex field.

The vertex transform asserts all fields other than NORMAL are unchanged.
The following diffuse transform still changes only vertex RGB, not lightmap,
positions or UVs. Alpha, sprite, tint, quad direction and AO flags are retained.
The existing world-aware palette guard, native fallback and per-bake immutable
cache lifetime remain in use. E4 requires `normal_diffuse=true` and its own
`smooth_sweeps=true` switch; both default to false.

### Hard edges are intentional

- Rubber end caps keep their original normals.
- Junction cores, chamfers, cover plates and their hard transitions keep theirs.
- Jacket arms extending from junctions use the same radial normals as the next
  straight block, rather than inheriting the core's hard-face lighting.
- The octagonal geometry and hard physical outline remain octagonal. Smooth
  lighting is not a claim of more geometry or a rounder collision shape.

Junction arms are identified only when every quad vertex matches the actual
generated arm radius and axial extent. A core face cannot qualify merely
because its normal points in a similar direction. This avoids a global
position-weld/normal-average pass that could smooth over seals or cover edges.

## Two observed iterations, not a hidden replacement

The first pass smoothed the 22 zero/one/two-link masks while leaving all
three-or-more-link junction geometry untouched. Its seven-case real-client
matrix completed, and the independent generator-ring audit passed:
4,160 smooth vertex records, 192 preserved cap records and 36 eight-point ports.

However, the actual close-up of the tee showed the short jacket segments
inside the junction block still faceted against the neighboring smooth cable.
That was a real remaining seam, despite the first audit passing its narrower
scope. The implementation was extended to smooth those arms, not the core.

The first pass remains under `tmp/conduit-client-audit/e4/`, including its
18 source screenshots, normal CSVs, numeric report, and copies of the original
first-pass audit/image scripts. The revised matrix writes to a different
directory, `tmp/conduit-client-audit/e4-network/`; source evidence was not
repainted or silently replaced. First-pass client log: `e4-client.log`.

## Independent normal audit

`scripts/audit-copper-sweep-normals.py` reads actual Java bake CSVs. It separately
loads the existing mesh generator and captures its ring-center/ring-vertex
pairs in memory to compute the expected radial normals. It does not run the
generator's file-writing entry point or alter OBJ resources.

The audit checks unit length, analytic agreement, signed-byte packing error,
identical normals at shared jacket vertices, and matching normals at ports
across connection masks and opposite faces. Hard-face normal integers must
remain identical. Day/night/torch exports must be byte-identical because
geometric normals must not depend on world lighting.

The revised scope covers all 64 masks and all 192 connected port occurrences,
eight normals per port. The unchanged three-way-and-higher core faces are not
certified as watertight or free of interior overlaps by this audit.

## Actual client verification

Uses the existing owned disposable `Copper-Cable-Visual-Audit` world, mask-6
ground and air fixtures, plus fixed-camera views of its real connected network
and tee. No production save was opened. The only temporary world changes are
noon/midnight and the same verified torch position used in E3.

| Case | Shading | World lighting | Views |
| --- | --- | --- | --- |
| native | Original cardinal | Noon | Ground, air, network, tee |
| face_normal | E3 face-normal diffuse | Noon | Ground, air, network, tee |
| smooth | E4 sweep-normal diffuse | Noon | Ground, air, network, tee |
| smooth_night | E4 | Midnight | Ground |
| smooth_torch | E4 | Midnight plus torch | Ground |
| repeat_face | E3 restored | Noon | Ground, air |
| repeat_native | Native restored | Noon | Ground, air |

`scripts/analyze-copper-e4-matrix.py` validates all 18 native framebuffer
screenshots, mode counters, fixed cameras, restored controls and night/torch
response. The numeric cable ROI/mask follows E2/E3. Raw screenshots are not
generated images, collages, retouched renders or cropped replacements.

### Reproduction

Start the existing isolated copper client and enter the owned disposable world.
The runner explicitly requires disposable-world confirmation and verifies the
existing fixture, tee and initially empty torch location before changing time.

```powershell
$env:MCT_CLIENT_WS_PORT = '25564'
python -B scripts/run-copper-e4-matrix.py --disposable-world-confirmed
python -B scripts/audit-copper-sweep-normals.py
python -B scripts/analyze-copper-e4-matrix.py
```

The first client's synthetic Escape presses stopped opening the pause screen.
Rather than kill the process, its exact owned Java process/window was verified
and closed through the ordinary window-close request. Its client log confirmed
world saving and `runClient` exited 0. No unrelated Java process was terminated.

## Remaining boundaries

This remains a development experiment, not production cable adoption. No
shader, Embeddium or alternate Forge pipeline compatibility is certified.
Non-ordinary dimension palettes retain the E3 implementation/limitations and
have not received new in-game acceptance here. Mixed bundles and endpoints
continue using the original model. Production packaging excludes these
diagnostic classes and the study assets.

Still pending: junction/core industrial detail and socket proportions, interior
overlap checks, selection/collision parity, tier/bundle expansion, transport,
multiplayer and explicit cache-reclamation profiling. Do not hide those tasks
behind successful lighting screenshots. No commit, push or release requested.

No `runData` is needed for this batch: no production data or assets changed.
`processResources` may be skipped only with the unchanged existing resources.
Final revised-run metrics and command outcomes are recorded below.

## Revised-run outcomes and an unresolved baseline warning

The independent normal audit exited 0:

- All 64 connection masks and 18,296 exported vertex records inspected.
- 9,152 jacket vertex records receive analytic normals.
- 9,144 cap/core vertex records retain their exact original normal integers.
- 2,238 junction core quads remain outside the jacket transform.
- 192 connected ports, eight normals each, agree across masks and opposite faces.
- Maximum analytic normal component error: `3.0607309930985593e-7`.
- Maximum signed-byte packing angle error: `0.2879055843384094` degrees.
- Shared-jacket vertex normals agree; day/night/torch CSV exports are byte-identical.

The revised matrix runner exited 0 with seven cases and 18 native screenshots.
Visual inspection included the mask-6 bend, connected-network overview and tee.
The tee arm seam from the first pass is improved; the core retains its hard
cover/chamfer edges. The GPU interpolates per-vertex diffuse RGB; it does not
evaluate a new lighting shader per fragment. The physical outline is unchanged.

The image validator is deliberately NOT an all-green result. It exited **2**
with `status=needs_review`, retaining the numeric report and original images:

| Measured ground-cable comparison | Changed pixels / 33,154 | Maximum RGB channel delta |
| --- | --- | --- |
| E3 face normals vs E4 smooth normals | 32,425 | 10 |
| E3 initial vs E3 restored | 0 | 0 |
| Native initial vs native restored | 438 | 1 |
| E4 noon vs E4 midnight | 33,154 | 35 |
| E4 midnight vs E4 torch-lit | 33,154 | 35 |

Two additional unmodified native confirmation frames were captured after the
matrix, without changing the implementation. They match each other and the
restored native frame exactly on the measured cable. The restored native frame
also matches the earlier E3 native reference in the separate historical ROI
comparison. Nevertheless, the first native frame's 438 one-level RGB differences
remain unexplained. This is not asserted to be harmless flicker or attributed
to an E4 shader defect without evidence. The exact initial-native-repeat gate
remains unaccepted; its tolerance was not quietly widened to obtain a pass.

Final evidence is under `tmp/conduit-client-audit/e4-network/`:

- `normal-audit.json`, three `*-normals.csv` files: actual normals and audit.
- `matrix.json`: runtime settings, counters, positions and target observations.
- `comparison.json`: read-only image comparisons, warning and screenshot hashes.
- `native-confirmation.json` and two `native_confirm_*-ground.png` frames.
- `historical-native-comparison.json`: separate earlier-native reference check.
- `smooth-overview.png`, `smooth-tee.png`, `smooth-ground.png`: actual previews.

Normal-map selection recorded zero fallbacks in the ordinary-world test.
Geometry and lightmap invariants ran during the actual bake. The final active
mode and on-disk configuration were restored to native. The torch was removed,
noon restored, and the revised owned client was gracefully closed through its
verified window as well; both `runClient` processes exited 0 with world saving.

### Acceptance decision and next priority

Keep E4 opt-in and excluded from releases. First investigate the initial-native
capture discrepancy with explicit lightmap/sample metadata and a settled initial
control. After that, prioritize junction/socket geometry and selection/collision
parity before multiplying this design across materials or bundle types.
No assertion of general shader compatibility or final industrial appearance.

The Forge/Java environment check exited 0. The initial shell was explicitly
set to the installed Java 17 for each Gradle invocation; no system setting changed.
Both isolated clients used `runClient --offline --daemon --console=plain
-x downloadAssets -x processResources` with the existing texture-smoke,
client-automation and copper-study properties and the disposable game directory.
Final build, packaging and static checks are recorded after completion below.

- `gradlew.bat build --offline --daemon --console=plain -x processResources
  -Dultratech.textureSmokeClient=true -Dnet.minecraftforge.gradle.check.certs=false`:
  exit 0, 28 seconds. Existing Gradle deprecation notices remain.
- Release-jar inspection: exit 0; no diagnostic classes, MC Pilot classes or
  copper study asset namespace included.
- Changed-file ASCII, Python syntax, trailing-whitespace and scoped
  `git diff --check`: exit 0.
- Image validator: exit 2 as documented above, not waived by the successful build.
- No commit, push, release, production-resource overwrite or normal-save change.

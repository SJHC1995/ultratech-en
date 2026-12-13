# Live copper network visual study

## Scope

This follows the isolated static sample in `COPPER_CABLE_CLIENT_STUDY.md`.
The new scene uses 18 real `ultratech:conduit_bundle` blocks, each containing
only tier-index-1 copper electric conduit. They are not vanilla display blocks.

An explicitly enabled development wrapper reads the existing immutable
`ConduitVisualState` from real block-entity `ModelData`. It selects a baked
mesh for the effective six-face connection mask. Server connectivity, transport,
tiers, side modes, save fields, registry IDs, and protocol are unchanged.

The wrapper is a visual development fixture under `gametest/`, not the final
production renderer. The existing jar exclusion removes this package. It is
disabled unless `-Dultratech.copperNetworkStudy=true` is passed to the client.

## Visual construction

- Straight segments meet at the block boundary with the same octagonal profile.
- No sleeve, crimp nut, or socket is repeated at ordinary straight block joins.
- Two perpendicular ports use a continuous swept bend with a 4.8-model-pixel
  centerline radius and 1.65-model-pixel cable radius.
- A constant bend-plane frame prevents arbitrary profile rotation on vertical
  bends; every port remains centered at model coordinate 8 on the other axes.
- Three/four coplanar branches use one compact molded junction body.
- Non-planar junctions have a truncated central housing for six-axis ports.
- All 64 masks are generated, including a short capped isolated segment.
- Native Minecraft lighting and flat original material colors are used. There
  is no shader pack, fabricated glow, upscaling, or screenshot compositing.

## Sources and preparation

- `scripts/prepare-copper-network-study.py`: generates and validates the meshes.
- `CopperNetworkStudyClient.java`: opt-in model registry wrapper and mask logs.
- `scripts/capture-copper-network-study.py`: constructs, alters, and captures
  the test network through the locally pinned MC Pilot bridge.

The generator reuses `Mesh`, palette, and normal handling from the single-cable
study. Its block-space origin is fixed; the per-object floor recentering used
for a standalone display would break adjacent cable alignment and is not used.

```powershell
python -B scripts/prepare-copper-client-study.py
python -B scripts/prepare-copper-network-study.py
```

Start the isolated automation client as documented in the static study, adding
`'-Dultratech.copperNetworkStudy=true'`. Enter the owned disposable world
`Copper-Cable-Visual-Audit`, then:

```powershell
python -B scripts/capture-copper-network-study.py setup --disposable-world-confirmed
python -B scripts/capture-copper-network-study.py overview
python -B scripts/capture-copper-network-study.py tee --label tee-connected
python -B scripts/capture-copper-network-study.py elbow
python -B scripts/capture-copper-network-study.py vertical
python -B scripts/capture-copper-network-study.py disconnect --disposable-world-confirmed
python -B scripts/capture-copper-network-study.py restore --disposable-world-confirmed
```

The destructive setup area is bounded to the fixture above its quartz platform
in this disposable world. The confirmation flag is not authorization to run it
against a normal player save.

## Verified evidence

The mesh generator passed 384 mask/face port checks across all 64 masks:
finite coordinates, block bounds, eight-vertex ports, matching cross-mask port
rings, equal opposite-face rings, and no ports on unconnected block faces.
See `tmp/conduit-client-audit/network-mesh-validation.json`.

The real Forge client logged:

```text
COPPER_NETWORK_STUDY_READY masks=64 wrapped=65 devOnly=true
COPPER_NETWORK_STUDY_OBSERVED mask=56 branches=3
```

The 65 wrapped entries include the existing block-state model variants and
inventory model. Inventory or nonmatching conduit data follows the original
model; it does not become a copper network by default.

At the same world position `(3,64,12)`, the client observed:

| Scene state | Block ID | East | West | South |
| --- | --- | --- | --- | --- |
| Connected T | `ultratech:conduit_bundle` | true | true | true |
| Branch removed | `ultratech:conduit_bundle` | true | true | false |
| Branch restored | `ultratech:conduit_bundle` | true | true | true |

The native screenshots confirm the molded T junction disappears when the
branch is removed, leaving an uninterrupted east/west span, then returns when
the branch is restored. No model file was swapped between these captures.
Client block-property records are `network-state-connected.json`,
`network-state-disconnected.json`, and `network-state-restored.json`.

Native images under `tmp/conduit-client-audit/`:

- `network-overview-final.png`: continuous network with horizontal and vertical bends.
- `network-tee-connected.png`: real conduit and its compact T junction.
- `network-elbow.png`: close horizontal bend.
- `network-vertical.png`: rise and vertical-to-horizontal transition.
- `network-straight-after-branch-removal.png`: same camera after removal.
- `network-tee-after-branch-restore.png`: same camera after restoration.

`network-overview-detail.png` is an inspection crop of the native final overview
using pixel rectangle `(570,350,1530,760)`. No resampling, repainting, compositing,
or upscaling was applied. The uncropped 1920x1080 source remains available.
Crop metadata and native image hashes are in `network-runtime-evidence.json`.

### Commands and packaging checks

- Environment check: passed Minecraft 1.20.1 / Forge 47.4.4 / Java 17 /
  Parchment 2023.06.26-1.20.1.
- Mesh generator and 384 mask/port checks: exit 0.
- `runClient` with the explicit study and automation flags: exit 0 after native
  inspection and saving/quitting the owned test world.
- `build --offline --daemon --console=plain -x processResources` with the
  texture smoke dependency profile: exit 0. No study or automation flag was
  enabled for this packaging check.
- Processed production resources were reused because their inputs had not
  changed in this work. The study assets are generated separately outside the
  production resource tree, so no production `runData` was required here.
- Jar audit: no `gametest/`, MC Pilot classes, refmap, or study namespace assets
  were shipped. The real production conduit renderer remains in the jar.
- Syntax/ASCII checks and `git diff --check` passed for touched source paths.

The final quit RPC lost its connection during shutdown. Save logs and the
Gradle exit code, not that interrupted RPC, establish successful cleanup.

## Acceptance limits

This is a live connection-aware copper visual preview, not a released cable
replacement. It does not complete these remaining areas:

- Other tiers, multiple kinds bundled into one block, and tier reducers.
- New-style machine endpoints: endpoint-bearing states use the original model.
- Matching selection/collision geometry: existing shapes remain unchanged and
  are coarser than this preview mesh.
- Completed pixel textures, finish detail, or final artistic approval. The
  current large spans still look plain under native lighting.
- A dark facet transition remains visible on the vertical bend. Matching port
  coordinates does not prove seamless shading; its lighting-versus-mesh cause
  has not been isolated and should not be described as fully fixed.
- Energy-transfer throughput, multiplayer redraw/ownership, chunk lifecycle,
  large-network FPS/TPS, or full six-axis in-game acceptance. Theoretical port
  validation is not a substitute for those tests.

The previous production visual branch's known socket/contact proportion
GameTest failure is neither repaired nor waived by this preview.

# Copper six-way visual check

Date: 2026-12-09. Development preview only, following the E4 sweep-normal study.

## Test scene and observed result

Used the existing owned disposable `Copper-Cable-Visual-Audit` world with
Minecraft 1.20.1, Forge 47.4.4, Java 17 and the pinned Parchment mappings.
The new isolated fixture has thirteen real `ultratech:conduit_bundle` blocks:
center `(28,66,12)` plus two blocks along each of the six cardinal directions.
The input NBT is the same single-copper tier configuration as the E4 preview.

All fixture and floor positions were verified as air before placement. Only
the new bounded test area was populated; no earlier fixture was cleared and
no ordinary player save was opened. The test floor occupies `(24,63,8)` through
`(32,63,16)`. This scene stays in the disposable world for later inspection.

The center's six blockstate connections were true, producing mask 63. The
actual client model log also observed `mask=63 branches=6`. E4 analytic sweep
normals and continuous diffuse were enabled, with 265 normal-map selections
and zero palette fallbacks at the final snapshot.

Each adjacent branch was removed individually and restored before the next:

| Direction removed | Center mask after removal | Center mask after restoration |
| --- | --- | --- |
| Down | 62 | 63 |
| Up | 61 | 63 |
| North | 59 | 63 |
| South | 55 | 63 |
| West | 47 | 63 |
| East | 31 | 63 |

Seven original 1920x1080 framebuffer screenshots were captured and inspected:
front, reverse, top, underside, core close-up, east-removed front and
east-restored front. The close-up intentionally crops distant arm ends;
the front/reverse views show their full extent. No image generation, repaint,
composite or asset replacement was used.

No obvious missing external face was visible in these camera views. The
junction core retains its chamfered hard edges while the jacket is smoothly
lit. The central core remains visually plain. This visual observation is not
a proof against hidden internal intersections or a final aesthetic approval.

## Evidence and reproduction

Runner: `scripts/capture-copper-six-way-study.py`.

```powershell
$env:MCT_CLIENT_WS_PORT = '25564'
python -B scripts/capture-copper-six-way-study.py --disposable-world-confirmed
```

The runner refuses to overwrite an accepted evidence set or existing target
blocks. The already-built fixture must not be blindly rebuilt by rerunning it.

Evidence: `tmp/conduit-client-audit/six-way-2026-12-09/`:

- `evidence.json`: thirteen nodes, runtime mode, cameras and six state transitions.
- `image-sha256.json`: SHA-256 for all seven unmodified screenshots.
- `six-way-front.png`, `six-way-back.png`, `six-way-top.png`.
- `six-way-underside.png`, `six-way-detail.png`.
- `east-removed-front.png`, `east-restored-front.png`.

Additional logs are `six-way-client.log`, `six-way-capture.log` and
`six-way-build.log` under `tmp/conduit-client-audit/`.

The world-entry click returned a bridge timeout with `resultUnknown=true`.
The actual world state was checked and found already joined; the click was
not blindly replayed. The capture runner was started only after that check.

## Scope and validation

- Forge/Java environment check: exit 0.
- Six-way runner: exit 0; all six disconnect/restore checks passed.
- Screenshot dimension/hash and evidence-count checks: exit 0.
- New Python source syntax and ASCII checks: exit 0.
- `gradlew.bat build --offline --daemon --console=plain -x processResources
  -Dultratech.textureSmokeClient=true -Dnet.minecraftforge.gradle.check.certs=false`:
  exit 0, 32 seconds. Existing Gradle deprecation notices remain.
- The owned client was gracefully closed through its verified window. `runClient`
  exited 0 after world saving, with the on-disk experiment flags reset to native.
- No Java, model, texture, production registry or data changes in this task.
  `runData` was not needed and unchanged `processResources` output was reused.

This checks real connectivity state and appearance, NOT energy throughput,
multiplayer routing, arbitrary mixed bundles, endpoint capabilities, selection
or collision parity. The earlier E4 native-reference one-level RGB warning
remains open; this scene does not waive or resolve that image acceptance gate.
No production adoption, commit, push or release.

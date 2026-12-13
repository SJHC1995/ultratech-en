# Conduit visual batch 1: synchronized geometry foundation

Date: 2026-12-08, Asia/Taipei.
Checkout: `C:/ultratech-en`; Minecraft 1.20.1, Forge 47.4.4, Java 17 and pinned Parchment.

## Scope and acceptance boundary

Implement a static chunk model driven by immutable per-kind render snapshots,
with a shared part description for rendering, selection and collision. Copper
and steel electric jackets are the initial deliberate samples. Other kinds get
fixed non-overlapping port/lane positions, not a claim of finished material art.
Transport algorithms, throughput formulas, saved fields, energy domains and
research progression are not redesigned.

No game client, window or OpenGL context is launched. The owner deferred live
client review. Compile, DataGen, server geometry tests, a DataGen model-baking
audit and code previews are separate evidence, not live visual acceptance.

## Architecture

- `ConduitVisualState`: immutable normalized tier/face/connection snapshot;
  defensive arrays, valid catalog pairs and at most four visible lanes.
- `ConduitBundleGeometry`: one common cuboid/shape source, bounded 256-state
  cache, continuous straight runs and junction/endpoint geometry. The cache is
  keyed by static value, never world position or transport counters.
- Eight kinds have explicit fixed face ports. Electric stays centered; other
  kinds use distinct ring positions. No enum ordinal indexes a four-lane array.
  Different peer memberships therefore keep shared ports aligned.
- Mixed bends use a junction enclosure; individual arms do not intersect outside
  it. Pure straight bundles have no enclosure on every block. Internal routing
  inside the enclosure is not claimed as visible independent wire geometry.
- Per-kind connection classification reuses existing face/capability rules.
  Equal-tier bundle joins, external sockets and tier couplings are distinct.
  The existing thermal-as-FE defect is not silently relabeled as solved.
- `ConduitBundleBlockEntity` supplies initial chunk tags, delta BE packets and
  ModelData. Render tags carry only tiers, modes, links and socket/coupling bits.
  Transport counters remain in the existing persistent data, not the mesh key.
- Client tag handling updates model data and requests redraw; repeated identical
  tags do not rebuild it. Server neighbor/mode/tier changes refresh snapshots.
  Snapshot capture checks loaded neighbors; broader transport chunk-loading
  semantics remain C12, not changed by this work.
- `ConduitBundleModel`: Forge geometry loader and cached static baked quads, not
  a tick renderer. The bounded 128-state quad cache belongs to the baked instance
  and expires on model reload. No mutable texture cache survives resource reload.
- DataGen authors the loader model, blockstate and item parent. Existing authored
  overrides were checked: none shadow these generated conduit model paths.

The loader uses existing Minecraft white-concrete/iron materials and the current
conduit particle texture. These are a coherent geometry baseline, not newly
generated UltraTech texture art. In-game atlas/lighting acceptance is outstanding.

## Evidence

Logs and pre-edit snapshots are in ignored `tmp/conduit-visual-batch/`.

| Check | Executed result | Evidence |
| --- | --- | --- |
| Installed skill environment gate | Exit 0; Java 17.0.20 and pinned Forge/Parchment | Same target baseline as the preceding batches. |
| Initial compile | Exit 0 | `compile.log`. |
| DataGen | Exit 0 | `datagen.log`; 2 model/blockstate updates, 1 new loader model and 7 retired part models removed by the provider cache. Prior-batch loot/tag changes are not attributed to this batch. |
| First combined verification | Exit 1 overall; all 105 server tests passed before the optional raw-JVM audit failed at Forge bootstrap | `verification.log`; not a passing combined command. |
| Raw-JVM retry | Exit 1; registry bootstrap unavailable | `model-audit-retry.log`; prototype moved under `plain-jvm-audit-attempt/`, not retained as an active task. |
| Initial audit wrapper | Exit 1; PowerShell split an unquoted dotted JVM property | `datagen-model-audit.log`; wrapper fixed by quoting the arguments. |
| Forge DataGen model audit | Exit 0; 385 cases, 32,730 baked quads | `final-model-audit.log`; checks production FaceBakery face bounds, colors, omitted faces and cache reuse against the common parts. The wrapper requires the exact success marker, not just a successful DataGen exit. |
| Final build and server suite | Exit 0; all 105 passed | `final.log`; previous 92 plus 13 visual-state/geometry tests. |
| Runtime progression audit | 194 research entries, 20 integration links, 6 milestones, 0 findings | Final server log; not a full playthrough. |
| Python regressions | Exit 0; 15 passed | `python-tests.log`. |
| English/ASCII | Exit 0; final full scan checked 22,141 files, 0 findings | `final-ascii-audit.json`; final report text checked again. |
| Method-scope audit | PASS; 12 existing transport/interaction/persistence bodies unchanged | `scope-audit.json`; load only initializes derived render state after existing fields. |
| Package audit | PASS | `package-audit.json`; new loader class present, 3 generated JSON files match, no GameTest classes, old model parts or extracted native DLL shipped. |
| Review patch and wrapper | Exit 0; 21 scoped paths, valid PowerShell syntax | `final-review.json`; reverse-check only, nothing applied or staged. |

The 13 server tests cover 64 electric face masks, copper/steel geometry,
socket distinction, 210 straight four-kind/axis combinations, peer port alignment,
defensive snapshot serialization, initial/delta/identical packet hooks, opposite
face changes, tier couplings, removal, actual collision/selection equality,
unchanged tick model data and the 256-entry cache bound. Packet tests exercise
the production hooks using detached/server entities, not a live remote client.

The 385 model cases comprise 256 electric tier/mask/socket cases, 128 mixed
mask/socket cases and the empty clip. Repeated cases are intentional; do not
report them as 385 unique snapshots or as additional server GameTests.

The model audit uses a synthetic sprite and the production FaceBakery path;
it must not be reported as a texture-atlas or real client networking test.
It runs as an opt-in development provider inside Forge DataGen so registries
and event transformations are initialized correctly. The plain-JVM prototype
failed at Forge bootstrap and was archived outside compilation rather than
adding reflection, fake event constructors or a production workaround.

Use Java 17 and run Gradle commands sequentially from the checkout:

```powershell
.\scripts\check-conduit-model.ps1
.\gradlew.bat build runGameTestServer --offline --daemon --console=plain -x downloadAssets '-Dultratech.textureSmokeClient=true' '-Dnet.minecraftforge.gradle.check.certs=false'
python -B -m unittest discover -s scripts/tests -v
python -B scripts/verify-english-text.py --report tmp/conduit-visual-batch/ascii-audit.json
python -B scripts/render-conduit-geometry-preview.py
```

The model-audit wrapper extracts the existing cached Minecraft 1.20.1 LWJGL core
native under ignored tmp, restores JAVA_TOOL_OPTIONS on exit and never starts a
client. A missing cached native fails clearly; it is not downloaded. The final
Gradle flag skips only the offline ForgeGradle connectivity probe, not artifact
TLS validation. The preview script needs Pillow and the Windows Segoe UI font.

The eight-case code preview is `tmp/conduit-visual-batch/geometry-preview.png`.
It uses the exported common boxes and a small software depth buffer; it is not
a Minecraft screenshot and does not simulate the real atlas or lighting.
The scoped review patch is `tmp/conduit-visual-batch/CONDUIT_VISUAL_BATCH_1.patch`;
earlier edge/interaction fixes are retained in its before images, not repackaged.

## Remaining work

Actual client model registration, atlas stitching, lighting, chunk redraw on
late join/F3+T, reconnect, real chunk load/unload and mixed-bundle usability need
acceptance when the owner resumes game review. The thin non-electric lane style
is not finished industrial art. No measured FPS/TPS claim is made.

No commit, push, release, new gameplay dependency, packet protocol change or save
migration is performed. See REMAINING_WORK_BACKLOG.md for the other open work.

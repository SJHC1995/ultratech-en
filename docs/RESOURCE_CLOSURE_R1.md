# Client resource closure R1

Date: 2026-12-10

## Finding

The R2 enclosure preview overlapped a Gradle resource copy and produced temporary
missing models. The adjacent conduit row recovered after the build completed
and resources were reloaded, but one water-wheel parent-model warning remained
in that running process.

Read-only inspection found the authored water-wheel JSON, generated idle/active
parents, OBJ, MTL and texture in the source/build/archive chain. A fresh native
client launch produced zero missing-model/texture warnings; loading the same
saved world and performing a subsequent hot reload also produced zero such
warnings. No water-wheel model, texture or animation was changed to mask the
warning. This supports a transient reload-state problem; it does not establish
the exact internal cache responsible or prove all future reloads fault-free.

## Resource preflight

`scripts/check-client-resource-snapshot.py` compares the effective client asset
set with development output or a built JAR. Authored resources override generated
resources. The en_us/zh_cn dictionaries are checked using the existing merge rule:
generated keys plus authored overrides. No translations are changed.

- Default full mode checks file content (merged dictionary content for languages).
- `--quick` checks coverage/size of all assets and exact content of critical
  models, blockstates, materials, water-wheel/creative-power/conduit assets and
  merged language dictionaries. It is intentionally not a full integrity proof
  for same-size changes in other assets.
- Missing, mismatched or unstable files return a failing exit status. Empty
  sources are not accepted as a successful audit.
- `scripts/mc-pilot-call.mjs` runs quick preflight before scripted
  `copper_e2_reload` text/command requests. Failed or timed-out preflight prevents
  that request from being sent. Normal RPC JSON output is not polluted by the
  checker output. The preflight subprocess has a 20-second bound.

This is a point-in-time check, not a filesystem lock. Manual F3+T and other
external reload paths are not intercepted. Always finish resource-producing
Gradle tasks before reloading the running client.

## Executed checks

Evidence directory: `tmp/resource-closure-r1/`.

- Installed Forge/Java 17 environment gate passed. Checkout is not sparse.
- `python scripts/tests/test-client-resource-snapshot.py`: 8 tests passed.
  Fixtures use disposable temporary directories, not the real build. Tests cover
  missing output, changed output, source precedence, language merging, JARs,
  empty-source rejection and the explicit boundary of quick mode.
- Full development-output audit: 22303 assets, 0 missing/mismatched/unstable.
  `development-snapshot.json`.
- Full JAR audit of `build/libs/ultratech-2.0.0-demo.jar`: 22303 assets, 0
  missing/mismatched/unstable. `jar-snapshot.json`.
- Quick audit: 1853 content-checked assets plus 20450 size-checked assets, no
  findings. Measured wall time was approximately 3.8 seconds in this environment.
  `quick-snapshot.json` and `tmp/client-resource-preflight/latest.json`.
- `node --check scripts/mc-pilot-call.mjs`: passed.

No Java, DataGen definition or game resource changed in this pass, so runData and
build were not needlessly repeated while the client was open. The prior R2
successful build is the audited archive; this pass is script/runtime validation,
not a fresh all-project build/test-suite result.

## Native lifecycle verification

- The existing isolated client saved and returned to title, then closed normally:
  its previous runClient process exited 0.
- A new `runClient` launched with the same Java 17, isolated game directory and
  existing automation/study switches. `cold-client.log` is the actual new log.
- Cold startup: zero missing-model/texture warnings, including the water wheel.
  `cold-asset-warning-summary.json`.
- The same owned `Copper-Cable-Visual-Audit` save was reopened. Both source
  blocks and all six adjacent wiring fixture block types matched the previous
  recorded state (8 blocks). This is not a full save-data/resource-ledger audit.
  `reopened-fixtures.json`.
- The automation adapter's title-screen click requests timed out. The native
  Windows UI was responsive; the intended save was selected through that UI.
  This is recorded as an adapter limitation, not a Minecraft startup crash.
- One real hot reload went through the new MC Pilot preflight successfully.
  Its status file had a newer modification time, reported completion and no
  failure. The new log interval contains zero missing-model/texture warnings.
  `guarded-reload-status.json`, `guarded-reload-warning-summary.json`.
- Native screenshots: `cold-native.png`, `after-reload-core.png`,
  `after-reload-neighbors.png`. The rotating source and neighboring conduit row
  were inspected after the lifecycle checks. No purple fallback was observed.
- All 29 tracked water-wheel resource files retain their previous SHA-256 hashes:
  `protected-water-wheel-before.json`, `protected-water-wheel-after.json`.
- HUD was restored. The new client is left open; no final exit code is claimed
  for that continuing process.

## Boundaries and next bounded work

This is not a shader-pack, dedicated-server, performance or full modpack test.
The source-output audits do not validate arbitrary enabled resource-pack
overrides, texture aesthetics, or third-party licensing.

The next bounded delivery should remove the dependency on development-only
overrides for a single agreed machine/cable visual path, rather than copying the
entire experimental pack into production. Keep the current stable IDs, ports,
energy rates and DataGen ownership, and repeat default-client/normal-JAR checks.

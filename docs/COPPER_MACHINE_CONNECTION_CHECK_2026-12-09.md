# Copper six-way junction with a real machine

Date: 2026-12-09. Visual/nominal energy check, not production acceptance.

## Actual setup

Extended the existing owned disposable six-way fixture rather than using a
static carrier or a fake machine model. Center remains `(28,66,12)`.

- East machine at `(31,66,12)`: `ultratech:water_electrolyzer[facing=south]`.
- West source at `(25,66,12)`: `ultratech:creative_energy_core`.
- Existing thirteen single-copper conduit blocks connect the two endpoints.
- Both new endpoint positions were verified as air before placement.
- The center retains all six connection directions.

The machine definition provides a 60,000 FE buffer and an actual Forge energy
capability. Source inspection confirmed it is a normal registered industrial
process machine, not a texture-only display. The fuel-based basic crusher was
not used because its exposed capability is item handling rather than FE.

Server `data get block 31 66 12 energy` observations:

| State | Stored FE |
| --- | --- |
| Machine installed, before creative source | 0 |
| After connecting the source through the junction | 60,000 |

Raw translated server replies and timestamps are retained in `evidence.json`.
Validation parses the raw command translation payload rather than inferring
charge from a screenshot. The machine-side conduit's east connection changed
from false to true. Its west conduit connection remains true.

This proves a nominal stored-energy increase with this arrangement. It does
not measure FE/t, test routing fairness under multiple loads, validate recipes,
or demonstrate continuous hydrogen/oxygen production. No process inputs were
provided and no research gates were changed.

## Important visible defect: endpoint fallback

The actual endpoint close-up shows a round jacket transitioning abruptly into
the old rectangular conduit body and socket. The mismatch is present at both
the machine and source ends; it was not hidden or replaced in the images.

The current development wrapper selects the new copper study mesh only when
`visual.endpoints(ConduitKind.ELECTRIC) == 0`. A conduit block adjacent to a
real FE capability has an external endpoint, so the entire endpoint block
delegates to the existing production model. This is an explicit unimplemented
preview boundary, not a failed energy connection.

The status counter `normal_fallbacks=0` counts missing/unknown lighting palette
fallbacks only. It does NOT mean endpoint blocks used the new round mesh.
Future endpoint work must preserve the native capability, side modes and
resource routing while unifying the jacket-to-socket geometry. Do not simply
remove the endpoint guard and erase the socket.

## Evidence

Runner: `scripts/capture-copper-machine-connection.py`.

```powershell
$env:MCT_CLIENT_WS_PORT = '25564'
python -B scripts/capture-copper-machine-connection.py --disposable-world-confirmed
```

It refuses to overwrite accepted evidence or pre-existing machine/source
positions. The fixture remains in the disposable world for later inspection;
blindly rerunning placement is not supported.

Under `tmp/conduit-client-audit/machine-connection-2026-12-09/`:

- `evidence.json`: actual block observations, mode, cameras and energy queries.
- `validation.json`: parsed FE values, connection transition and PNG hashes.
- `machine-network.png`: six-way, source and machine together.
- `machine-endpoint.png`: round/rectangular transition and machine socket.
- `machine-reverse.png`: reverse view with the TOP 60.0 kFE reading.

All three are original 1920x1080 client framebuffer captures and were viewed.
No repainting, generated mockups or production texture changes were used.
Some command feedback remains visible in raw captures; it was not edited out.

## Validation and scope

- Forge 47.4.4 / Minecraft 1.20.1 / Java 17 environment check: exit 0.
- Capture runner: exit 0.
- Energy-payload parsing, connection transition and image checks: exit 0.
- Runner ASCII and Python syntax: exit 0.
- No Java, registry, recipe, shader, model or production asset changes.
  `runData` was unnecessary; existing unchanged resource output was reused.
- The E4 initial-native one-level RGB warning is not resolved by this test.
- Endpoint visual parity, multiple loads, sustained operation, multiplayer and
  collision parity remain unaccepted. No commit, push or release requested.

The test uses the existing isolated `runClient` profile, not an ordinary save.
Experiment flags were reset to native on disk after capture. Final client
shutdown/build results are recorded below.

- The verified owned Java window received a graceful close request; the
  disposable world saved and `runClient` exited 0.
- `gradlew.bat build --offline --daemon --console=plain -x processResources
  -Dultratech.textureSmokeClient=true -Dnet.minecraftforge.gradle.check.certs=false`:
  exit 0, 28 seconds. Existing Gradle deprecation notices remain.
- New source/document ASCII, whitespace, Python syntax and scoped
  `git diff --check`: exit 0. The endpoint appearance mismatch remains open.

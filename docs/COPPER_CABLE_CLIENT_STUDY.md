# Copper cable client rendering study

Follow-up: `COPPER_NETWORK_CLIENT_STUDY.md` records a separate opt-in live
connection-aware preview on real conduit blocks. The static-carrier evidence
and limitations below describe this earlier single-object study only.

## Scope and acceptance boundary

This is a comparison inside a real Minecraft 1.20.1 / Forge 47.4.4 client,
using Java 17 and the checkout's existing Parchment mappings. It separates:

1. The existing functional UltraTech conduit implementation.
2. The newly authored copper shape study rendered by Forge's OBJ loader.

The second is deliberately NOT a finished conduit integration. Its static
display carriers are `minecraft:glass` (elbow), `minecraft:white_stained_glass`
(terminal), and `minecraft:gray_stained_glass` (conductor section). They retain
their vanilla collision and do not transport energy, join networks, react to
adjacent cables, or implement conduit interaction rules. No claim about the
working cable's final appearance should be inferred from these samples.

The resource pack only lives in the disposable game directory. It must not
be installed in a normal gameplay instance or shipped with UltraTech.

## Reproducible preparation

```powershell
python -B scripts/design-copper-cable-study.py
python -B scripts/prepare-copper-client-study.py
```

Both use the same original mesh generator, rather than independently redrawing
a more flattering in-game sample. The Forge export includes explicit UVs,
normals, and triangulated polygon caps. Material colors use a white atlas
texture and OBJ diffuse colors, with ordinary Minecraft lighting. No shader
pack, fake emissive lighting, or postprocessed screenshot is used.

Studio specular highlights and soft cast shadows from the earlier software
render are not supplied by this native rendering setup. Inspect real visual
differences rather than treating the studio picture as an exact guarantee.

## Automation dependency

Source: https://github.com/kzheart/mc-pilot

- Release: `v0.20.2`.
- Source commit inspected: `49f3424bd240da9af8e70402388bc4d721b3597a`.
- Asset: `mct-client-mod-forge-1.20.1.jar`.
- Internal mod version: `0.10.1`.
- SHA-256: `c4fbd56e3b3e1edfd41752228c8742303291dfe04ab673f57d27ccf627268e8f`.
- The checksum matches the release API's published asset digest.
- License: MIT. No third-party model assets are reused.

The original asset is retained under `tmp/conduit-client-audit/`. Its declared
`mct.refmap.json` is missing. In this Parchment runtime the tick-task and input
mixins fail to resolve SRG selectors, leaving control requests timing out even
after the real client reaches its title screen.

`python -B scripts/prepare-mc-pilot-userdev.py` creates the local compatibility
artifact `libs/mct-client-mod-forge-1.20.1-0.10.1-userdev1.jar`. It adds only the
missing refmap, derived from the checkout's actual
`build/createSrgToMcp/output.srg`. Every original jar entry is checked for byte
equality; no class bytecode, original license, or manifest is modified. The
22 mixin classes have no unresolved SRG selectors. See
`tmp/conduit-client-audit/userdev-refmap-report.json` for derived checksums.
Do not redistribute this development adaptation as the upstream release.

Both local jar filenames are excluded through the checkout's local Git
exclude file. The compatibility artifact enters the dev runtime through `fg.deobf`, NOT
by directly placing an obfuscated release jar into a Parchment run's mods
directory. The dependency is enabled only by the explicit automation flag.

The inspected WebSocket server binds to loopback. This study uses port
25564 via `MCT_CLIENT_WS_PORT`, with no global MCP settings or firewall edits.
`scripts/mc-pilot-call.mjs` calls its documented protocol directly using
Node's built-in WebSocket implementation; no global npm package is required.

MCTest was also evaluated, but the documented 1.20.1 artifact and metadata
URLs returned HTTP 404 during setup. This study uses MC Pilot instead.

## Isolated client launch

Set `JAVA_HOME` to a Java 17 installation and prepend its `bin` to `PATH`.
The cached assets are reused; do not overwrite the normal `run/` directory.

```powershell
$env:MCT_CLIENT_WS_PORT = '25564'
.\gradlew.bat runClient --offline --daemon --console=plain -x downloadAssets `
  '-Dultratech.textureSmokeClient=true' `
  '-Dultratech.clientAutomation=true' `
  '-Dultratech.clientRunDir=tmp/conduit-client-audit/game' `
  '-Dnet.minecraftforge.gradle.check.certs=false'
```

The certificate property skips ForgeGradle's configuration-time connectivity
probe for this dependency-cached offline launch; it is not a TLS bypass for
downloading artifacts or a persistent project setting.

## Local protocol examples

```powershell
node scripts/mc-pilot-call.mjs screen.size
node scripts/mc-pilot-call.mjs status.all
node scripts/mc-pilot-call.mjs capture.screenshot '@tmp/conduit-client-audit/title-capture.json'
```

Use `@file.json` for parameters to avoid Windows shell JSON quoting issues.
Requests have an explicit deadline and print the tool's actual success/error
reply. Screenshots are saved from the game's native framebuffer.

## Observed runtime evidence

Preparation, static OBJ index validation, finite geometry checks, and ASCII
checks passed. The repaired bridge successfully drove the real title screen,
created the disposable creative superflat world `Copper-Cable-Visual-Audit`,
executed scene commands, inspected block IDs, positioned the camera, and saved
native framebuffer screenshots. Logs, screenshots, and the disposable world
live under `tmp/conduit-client-audit/`.

The final enabled resource pack is `file/copper-shape-study-v2`. The first
pack is retained only as setup history and is no longer selected.

| Native image | Observation |
| --- | --- |
| `native-elbow.png` | Continuous jacket, swept bend, and recessed terminal render in game. |
| `native-terminal.png` | Crimp nut, shroud, insulator, and contact remain distinguishable. |
| `native-section.png` | Seven conductor strands and the insulation layers are visible. |
| `native-current-conduit.png` | Existing functional conduit retains the rejected rectangular beam-like design. |
| `native-overview.png` | Both kinds of objects coexist in the same test world. |
| `native-forge-provenance.png` | F3 view records Minecraft 1.20.1, Forge runtime, Java 17, and the actual GPU. |

All these PNG files were verified as native 1920x1080 captures. They have not
been composited, upscaled, or retouched. Their checksums and the distinction
between static carriers and production conduits are in `runtime-evidence.json`.
`scene-block-verification.json` records client-observed block IDs. The glass
names shown by The One Probe are deliberate evidence of the static carriers,
not evidence that those blocks became functional UltraTech conduits.

### Problems found only in game

- The first solid vanilla display carriers caused the quartz floor face to be
  culled beneath the non-cubic mesh. Switching the test carriers to no-occlusion
  glass blocks removed the visible sky-colored holes in the final captures.
- The original terminal's steel rim and shroud shared a front plane. The
  shroud now starts behind the lip. The old native frame is retained as
  `native-elbow-before-fixes.png`, not counted as a final acceptance image.
- Vanilla `/tp ... facing` used a feet-based aim anchor, pointing the camera
  above the sample. The capture script now uses the bridge's eye-based
  `look.at` implementation after teleporting.
- Modifier chords are not a fully validated input path: Ctrl+A did not select
  the world-name text, and a physical F3+T attempt was intercepted by the input
  method. The name was corrected using individual Backspace events; the new
  pack was selected through Minecraft's resource pack UI instead. Do not
  assume arbitrary keyboard chords work because clicks and screenshots pass.

### Remaining visual and functional work

The native result preserves the geometry, but it is flatter than the studio
render. The studio's specular response and soft cast shadows are not reproduced.
This study uses flat material colors, not completed pixel-textured metal and
rubber surfaces. Fine screws and thin edges still alias at distance. These
screenshots are not a performance benchmark or a final art approval.

Production work still requires a real connection-aware mesh, straight/bend/T
and mixed-lane variants, machine endpoints, tier transitions, model-data/cache
integration, matching selection shapes, and regression/client checks. No
production Java or production resource assets were modified in this study.
The pre-existing rejected implementation is preserved, not silently accepted.

For reproduction after entering the disposable world:

```powershell
python -B scripts/capture-copper-client-study.py setup --disposable-world-confirmed
python -B scripts/capture-copper-client-study.py elbow
python -B scripts/capture-copper-client-study.py terminal
python -B scripts/capture-copper-client-study.py section
python -B scripts/capture-copper-client-study.py current-conduit
```

The setup confirmation flag must only be used after verifying the isolated
game directory and disposable world. It is not permission to alter an ordinary
player save. Native UI state (F1, F3, fullscreen) affects the captured frame;
the script does not silently manipulate or postprocess the image to conceal it.

The initial `runClient` command exited successfully after opening the real
Forge title screen and being closed for the refmap repair. The original
bridge's failed requests are retained as setup failures, not test passes.
The repaired `runClient` also exited with code 0 after inspection. The log
confirms all test-world dimensions were saved; the loopback listener is closed.
The final quit action lost its bridge connection during shutdown, so its RPC
is not recorded as a successful reply. Process exit and save logs establish
cleanup instead. The world and native screenshots remain on disk.
For the repaired restart only, `processResources` was skipped because that
task had just completed and none of its inputs changed; this is not a
recommended permanent shortcut for editing production assets.

No separate `runData` or release build was performed for this isolated static
resource-pack/tooling study. The initial client launch ran `compileJava` and
`processResources`; no production Java/resource inputs changed for the repaired
restart. The standalone scripts passed syntax and ASCII checks, and
`git diff --check` passed for the touched paths. This does not replace release
or networked-conduit acceptance testing when the actual renderer is integrated.

Prior unaccepted production visual work remains separate. Its last headless
regression reported one failing socket/contact proportion test; this rendering
study does not repair or waive that failure and does not mark the conduit
visual backlog complete.

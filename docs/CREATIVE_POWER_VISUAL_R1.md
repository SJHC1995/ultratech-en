# Creative power containment unit R1

Date: 2026-12-10

The later shell redesign is documented in [CREATIVE_POWER_SHELL_R2.md](CREATIVE_POWER_SHELL_R2.md).
R1 below records the original rack and animation implementation, not the current
static enclosure geometry.

## Contract

- Existing ID: `ultratech:creative_energy_core`.
- Minecraft 1.20.1, Forge 47.4.4, Java 17, Parchment 2023.06.26-1.20.1.
- Replace the repeated purple/cyan cube art with a steel containment frame.
- All six existing supply faces remain centered and reach the cell boundary.
- The user's follow-up requests real three-dimensional rotation, not only an
  animated texture strip. The world renderer contains an independently spinning
  faceted energy core, counter-rotating angular cage and four small orbital sparks.
- This is original code-native art. No Draconic Evolution models, textures,
  shaders or code are copied, and that mod is not a new dependency.
- Energy output, capabilities, NBT, interaction, light level, collision and
  unbreakability remain unchanged. No progression or balance change is intended.

## Static model and resource ownership

`ModCreativePowerVisualProvider` owns six opaque 32x32 pixel material textures and
builds the cube-element models consumed by `ModBlockStateProvider`. It is
registered in the existing `ModDataGenerators` list. Generated files stay in
`src/generated/resources`; no authored main-resource override is introduced.

The world model has 60 elements: a boundary-touching steel frame, open inspection
windows, support straps, small ventilation panels and six seated output sockets.
There is no opaque central cube hiding the animation. Contact faces are centered
and terminate at 0/16, so existing cable geometry is not stretched or moved.
Initial native inspection showed that the 8-pixel shoulder hid too much motion.
The final shoulder is 6 pixels wide and the contact is 5 pixels wide; four small
bolts remain within each shoulder. Socket centers and face-boundary depth do not
move. This increases the inspection opening rather than stretching the core out
of the block.

Inventory and TOP deliberately use a separate 73-element static model with a
visible core and angular cage. It does not invoke a block-entity renderer from
the item renderer or show an empty enclosure when no block entity exists.
Inventory animation is not part of this batch.

The old `block/creative_energy_core.png` remains as a legacy asset, but neither
new model references it. Other creative fluid tanks and unrelated power devices
are not restyled.

## Real world animation

`CreativeEnergyCoreRenderer` is bound in the existing client-only renderer setup.
Its meshes are constructed once, not rebuilt from block models every frame.

- Inner faceted core: +1.25 degrees/tick, with a small periodic vertical drift.
- Outer angular cage: -0.5 degrees/tick, tilted on two axes.
- Four tiny local spark meshes: an orbital visual, not particle-engine entities.
- Core/sparks use full-bright vertex lighting; this is not a bloom shader.
- The outer cage uses the supplied lighting. The existing block light is unchanged.
- Clock: level game time plus partial tick, bounded to a common 7200-tick period.
  Every component's period divides that bound; wrapping does not jump.
- No added server ticker, energy counters, persistent animation angle or packets.
- Local meshes remain inside the existing block's unit bounds. Renderer view
  distance is 32 blocks; off-screen rendering is not enabled.

This is a visual convention for an always-available creative source. It does not
pretend the decorative rotation speed measures actual FE throughput.

## Verification

- Installed Forge environment gate passed with Java 17.
- Initial static-only `runData`: exit 0, 1m 38s; superseded by the animated version.
- `scripts/verify-creative-power-visual.py` verifies resource priority, model/item
  references, six flush centered seats, bounds and opaque 32x32 textures.
- Animated-version `gradlew runData --offline --no-daemon --console plain`:
  exit 0, 5m 23s (`tmp/creative-power-r1/datagen-animated.log`).
- `python scripts/verify-creative-power-visual.py`: exit 0; 60 world elements,
  73 inventory elements, six flush centered supply faces, six opaque 32px textures.
- `gradlew build --offline --no-daemon --console plain`: exit 0, 3m 24s
  (`tmp/creative-power-r1/build.log`). Gradle reports `test NO-SOURCE`, so this
  result is not presented as a unit-test suite run.
- Packaged `ultratech-2.0.0-demo.jar`: all ten target model/state/texture files
  match generated resources byte-for-byte; the new renderer class is present.
- An early concurrent client launch failed with a Gradle file-hash-cache lock
  timeout, not a game crash. The build was allowed to finish, then the client
  was relaunched sequentially. No lock files were deleted.
- Final clearance revision `runData`: exit 0, 1m 8s
  (`tmp/creative-power-r1/datagen-clearance.log`). The visual audit passed again.
- Final clearance revision `build`: exit 0, 4m 7s
  (`tmp/creative-power-r1/build-final.log`). The final packaged resources were
  checked against both the DataGen output and the exact native-client mirror.
- The sequential `runClient` remains running; no final process exit code is
  claimed for it. Native acceptance below is the runtime evidence.

## Native acceptance and media

`verify-creative-power-client.py --disposable-world-confirmed` completed with
exit 0. After reducing the shoulders, it was repeated with
`--reuse-fixtures --final`; exit 0. Both passes ran five existing in-world tests:

1. All face-mode pairs agree with actual energy routing.
2. Weakest-tier and shared component transfer budget remain unchanged.
3. Transfer ticks do not rebuild immutable visual model data.
4. Electrolyzer one-batch conduit resource ledger.
5. Empty/single conduit TOP regression.

Evidence: `tmp/creative-power-r1/verification-final.log` and
`tmp/creative-power-r1/client-final/test-results.json`, with complete per-test
chat results. The test fixture is verified against its checked-in source before
use. Only the owned isolated `Copper-Cable-Visual-Audit` save is used.

The final asset-only clearance revision was mirrored byte-for-byte into the
already enabled isolated electrolyzer study pack, then loaded with one actual
resource reload. `client-final/mirror-manifest.json` records all ten resource
hashes; `client-final/reload-status.json` records successful completion with a
newer status-file modification time and no failure. This mirror is not a new
release dependency. The Java renderer was loaded by a fresh native client run.

Native screenshot inspection covers the existing machine pipeline, standalone
source at three successive phases, six-way wired source and underside view.
The final core/cage change orientation while the frame/contacts stay stationary.
The smaller shoulders expose more of that motion. The wiring fixture has one
source with all six adjacent electric lines. Some core occlusion by real frame
and connector geometry is intentional; this is an enclosed source, not an
unobstructed giant Draconic Evolution sphere.

Final screenshots are in `tmp/creative-power-r1/client-final/`. Native silent
video: `tmp/conduit-client-audit/game/recordings/creative-power-r1-clearance-spin.mp4`.
The recorder finalized successfully with encoder exit 0, 1920x1080, 274 captured
frames, 275 encoded frames and measured capture rate about 29.96 fps. The recorder
reported 22 dropped capture opportunities; this is not described as lossless
frame-for-frame capture. Full recorder metadata is in
`client-final/recording-final.json`.

`client-final/rotation-preview.gif` is a 480x460 crop of that native video sampled
at 15 fps (138 frames), with no resizing, redrawing or synthesized motion. Its
short preview repeat is a clip boundary, not the runtime animation wrap seam.
The client HUD was restored after capture.

## Remaining boundaries

- Dedicated-server launch, shader packs and a large field of animated sources
  are separate acceptance surfaces.
- Other creative generators, fluid tanks and the mixed conduit housing are not
  redesigned here.
- This does not promote the existing experimental electrolyzer/copper art pack
  into the release resource set.

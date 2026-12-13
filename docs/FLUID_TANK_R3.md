# Fluid tank R3: ports, gauges and accounting

## Scope

Basic (stage 4, 16,000 mB) is the visual pilot. The seven later tanks retain
their previous screens and models. The ordinary tank block entity serves all
eight tiers, so its accounting and rollback fixes apply to all eight. Creative
infinite tanks are a different block entity. No new recipes, registry IDs,
tier rates, energy costs, slots, menu words or research requirements.

## Reading the tank

- The Basic DataGen model and collision/selection shape share 56 cuboids.
  The center seats remain flush. The skid has an inset isolation layer and
  the lid has fasteners. This is not the old R1 collision shape.
- North glass spans x=11.625..14.125, y=3.5..12.5. Its backing starts at
  z=2.80; the liquid sits at 2.70, behind the two guards. Each quarter scale
  has short ticks at 25% and 75% and a longer tick at 50%. The four sides
  are rotations of a single assembly. The ticks are physical, not part of
  the fluid sprite. A narrow highlight ends at the partial liquid surface.
- A client-only renderer owns weakly keyed samples. Partial updates rebase
  from the current reading and interpolate over two game ticks. Empty, full,
  changed fluid or tags, initial visibility and long render gaps snap to the
  synchronized reading. A partial level is clamped to 0.5..8.5 model pixels.
  The GUI, not the sight glass, gives exact mB. No fake liquid simulation.
- Each face has a cutout decal: inward blue, outward orange, both colors,
  or a gray shutter. These indicate configuration, not actual flow. Empty
  tanks still display them. The port plane is 0.025 model pixels outside
  the seat to avoid depth conflict; collision is not enlarged for decals.
  Wrench and menu changes notify block trackers even without fluid movement.
- The existing GUI uses the same input/output colors. The bars show nonzero
  rates with at least one pixel and saturate at the tier's active rate; the
  tooltip shows the measured amount. The two bars are not netted together.

## Meter and rollback

The server records completed transfers by world game time. The menu reads
the previous completed tick so another block acting before or after this
tank's own tick cannot erase the measurement. Direct and sided capability
calls count successful EXECUTE operations only. Internal pull and push
operations use the underlying store directly and book only the accepted
amount. A rollback copies the original stack including its tag. No simulated,
rejected or returned amount contributes to throughput.

The tier limit is still the active pull or push budget, not a shared hard cap
on every external handler. For example, two adjacent active tanks can move
more than one tank's own active rate. A full input or empty output skips
its scan. Storage and mode changes still mark the block entity dirty; idle
ticks no longer do so unconditionally. The old transient last_input_mb and
last_output_mb fields are ignored on load, not replayed or persisted. The
tank and side_modes tags remain in place.

## Native validation (2026-12-12)

Evidence: tmp/fluid-tank-r3/ (local; not runtime resources). Forge 47.4.4,
Minecraft 1.20.1, Java 17, Parchment 2023.06.26-1.20.1. The environment
check passed. After a stalled ForgeGradle server preflight, builds used
--offline -Dnet.minecraftforge.gradle.check.certs=false per invocation only.
No Gradle settings were changed. Initial runData and build exited 0.

The first pipe capture obscured the central chevrons. R3 repeats the mode
colors along the upper and lower shoulders of the flange. The second
runData build exited 0; processResources ran before generation, so the
four regenerated decal PNGs were copied to the existing build resource
tree before packaging. The final Java-only build -x processResources
exited 0. The final jar passed CRC, includes the renderer and motion class,
excludes gametest code, and matches the generated model and all 11 PNGs
byte-for-byte for textures, structurally for JSON. Quick asset preflight
covered 22,329 assets (1,855 byte comparisons; remaining checks by size).

Two runClient sessions exited 0. Both used a disposable copy of the test
save, a temporary Quick Play init script, the automation and study flags,
and the existing compiled classes/resources (-x compileJava -x processResources).
The first session reproduced a spectator-only null extraData error. Vanilla
spectator interaction calls openMenu without the Forge position buffer.
The server now refuses that path. The final spectator screenshot shows the
generic vanilla refusal (its wording about loot is not tank-specific).
Creative mode still opens the R3 GUI. No such exception in the final log.
The MC Pilot mixin minVersion warning/error and missing optional copper
study previews are unrelated to the tank; this was not a clean-log run.

Final integrated-server GameTests:

- tankmetercountscommittedtransfers passed! (155ms)
- tankpartialrejectionkeepstag passed! (62ms)
- tankmodepacketwhileempty passed! (19ms)
- tankmotionisbounded passed! (10ms)
- gaugeneverreportsfalsefull passed! (14ms)
- worldgaugehashonestendpoints passed! (8ms)
- worldgaugeplanesarevisibleandoutward passed! (20ms)
- worldgaugepacketneedsnoopenmenu passed! (8ms)
- alltierssurvivesignedmenuwire passed! (34ms)
- cubeshapehasrealrecessesandsixflushseats passed! (21ms)
- r2panelgapsareinsideonlywhilevisible passed! (13ms)

### Native evidence and limits

- rim-both.png and sided-south.png: connected Basic tank, half full.
  A fitting can still mask central arrows; the rim carries the configuration.
- tank-array.png: eight adjacent tanks with four port configurations,
  water, coolant and lava. This is not a performance benchmark.
- gui-fill.png and gui-drain.png: two active tanks; 500 mB/t total measured
  in the appropriate direction, versus a 250 mB/t active budget per tank.
  Sample JSON and screenshot times differ slightly during transfer.
- tank-fill-drain.mp4: silent native 1920x1080 capture, 24 fps, 183 encoded
  frames, six dropped and six duplicated by the recorder. Finalization and
  decoding succeeded. A temporary neighbor behind the visible tank performed
  the transfer; the foreground pipe demonstrates clearance only.
- No dedicated server, two-player session, third-party shader matrix or
  100/300-tank performance test. The pilot is still an opaque gauge rather
  than transparent glass with simulated liquid volume.

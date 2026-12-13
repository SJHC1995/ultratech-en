# Creative power shell R2: folded containment yokes

Date: 2026-12-10

Follow-up lifecycle/resource checks are in [RESOURCE_CLOSURE_R1.md](RESOURCE_CLOSURE_R1.md).
The water-wheel warning noted below did not recur after a cold launch and a
subsequent clean hot reload; its resource files were not altered.

## Scope and visual contract

The user rejected the ordinary rectangular rack around the rotating creative
power core. R2 replaces the four upright corner posts and straight box frame,
not merely their colors. Existing block ID, six supply capabilities, energy
rates, light level, collision, interaction, save data and rotating renderer are
unchanged. Target: Minecraft 1.20.1 / Forge 47.4.4 / Java 17 /
Parchment 2023.06.26-1.20.1.

The new original structure is a radial containment assembly:

- Six stepped octagonal output collars, with a dark contact and titanium bevel.
- Twelve folded, chamfered yokes joining adjacent collar shoulders.
- Pale ceramic inserts following the yoke bends, dark load-bearing faces and
  small amber/cyan shoulder keys. These are static material details, not flow meters.
- No outer corner posts or rectangular window grid. The removed corners and
  open middle expose the already implemented rotating core/cage.
- Each contact is still 5 pixels across flats, centered at 8,8 and seated at
  exactly 0/16. Cable anchors and diameter are not moved to fit the new artwork.

## Source and integration

`datagen/CreativePowerShellMesh.java` owns the model-pixel geometry and original
palette. It emits triangles with explicit UVs and outward normals, exported in
1/16 block units. Triangulation avoids twisted quads at folded bevels.

`ModCreativePowerVisualProvider` emits two OBJ files, one shared MTL and the
32px material textures through CachedOutput. `ModBlockStateProvider` references
them through Forge 47.4.4's existing `ObjModelBuilder` / `forge:obj` loader.
No new renderer, shader, third-party art or mod dependency is introduced.
The Forge loader builder and material resolution were inspected in the exact
47.4.4 source archive before use.

World model: 1872 triangles, 18 groups (6 collars + 12 folded yokes).
Inventory/TOP model: 2024 triangles, 20 groups, including a static core/cage.
The inventory does not rely on a block entity existing. Its normal static
presentation is retained rather than adding an item-renderer recursion.

The geometry is statically baked into the chunk model. It does not add per-tick
model generation or expand the existing animation renderer's draw distance.
It is denser than the former rack; a large field of sources is not benchmarked.

## Validation

- Installed environment gate passed with the fixed Java 17 toolchain.
- `gradlew runData --offline --no-daemon --console plain`: exit 0, 1m 9s.
  Evidence: `tmp/creative-power-shell-r2/datagen.log`.
- `python scripts/verify-creative-power-visual.py`: exit 0. It checks OBJ normals
  against winding, nondegenerate triangles, UVs, material/texture closure, model
  and item references, all six flush contacts, 12 yokes, no main-resource override,
  unit bounds and seven opaque 32x32 textures.
- It also checks the closest point on every world triangle to the core center.
  Minimum shell radius: 0.3982579 blocks. This is outside a 0.375-block clearance
  sphere; the unchanged rotating cage fits inside approximately 0.3724 blocks.
  This tests full triangles, not just a minimum vertex distance.
- Raw audit: `tmp/creative-power-shell-r2/static-audit.json`.

## Native evidence handling

The only game save used is the owned isolated `Copper-Cable-Visual-Audit`.
Fourteen generated resources are mirrored exactly into its already enabled
development study pack, with SHA-256 records in `client/mirror-manifest.json`.
The prior known R1 mirror is backed up under `previous-mirror/`; unexpected
contents are refused rather than overwritten blindly.

An initial preview reload overlapped Gradle's resource-copy phase. The target
shell loaded correctly, but unrelated generated assets temporarily appeared as
missing models while build/resources was being rebuilt. Those preliminary
`shell-preview` / `wired-preview` images are diagnostic, not final acceptance.
Final acceptance requires a new resource reload after build completion and
inspection of the surrounding pipeline as well as the changed shell.

## Final acceptance

- `gradlew build --offline --no-daemon --console plain`: exit 0, 3m 59s
  (`tmp/creative-power-shell-r2/build.log`). `test NO-SOURCE` is not a test-suite
  result. No broad gameplay-suite pass is claimed.
- Packaged `build/libs/ultratech-2.0.0-demo.jar`: all 14 changed model, state,
  material and texture resources match both DataGen and the exact native-client
  mirror byte-for-byte. Evidence: `package-audit.json`.
- After the build finished, a second actual resource reload restored the adjacent
  row's normal appearance. It was inspected in `client/neighbors-after-build.png`
  and again in the final pipeline view. No adjacent purple/black fallback remains
  in those inspected fixtures. The earlier previews remain as failure evidence.
- Final reload delta contains one separate `water_wheel.json` missing-model
  warning, recorded in `client/reload-final-warning-summary.json`. It does not
  reference the changed shell or the restored conduit row. The water wheel was
  not modified and this warning is not claimed to have been fixed.
- `python scripts/verify-creative-power-client.py --disposable-world-confirmed
  --reuse-fixtures --shell-r2`: exit 0. All five targeted native regressions pass:
  face-mode energy routing, weakest-tier/shared budget, immutable visual state
  during transfers, electrolyzer resource ledger and TOP empty/single display.
  Evidence: `verification.log`, `client/test-results.json` and per-test chat JSON.
- Native final inspection covers the pipeline, standalone source at three
  animation phases, six-way wired source and underside. It shows faceted collars
  and folded yokes instead of the former rack, with visibly more open core space.
  The rotational renderer remains the actual R1 client implementation.

Final native silent video:
`tmp/conduit-client-audit/game/recordings/creative-power-shell-r2-spin.mp4`.
1920x1080, approximately 9 seconds, recorder finalized with encoder exit 0,
274 captured / 275 encoded frames, measured capture rate about 30 fps.
The recorder reports 12 dropped capture opportunities; this is not a lossless
frame-for-frame capture claim. Full metadata: `client/recording-final.json`.

`client/rotation-preview.gif` is only a 480x460 crop sampled from the native video
at 15 fps, with no redrawing or synthesized motion. Its short preview repeat is
not the runtime animation wrap boundary. The HUD was restored and the original
isolated client remains open; no final runClient process exit code is claimed.

## Boundaries

- The real collision remains the previous full block; the holes are visual.
- Animation behavior is retained from R1 and is not presented as a new shader
  equivalent to Draconic Evolution. No copied Draconic Evolution assets are used.
- Inventory/TOP is static; shader packs, dedicated-server launch and large-field
  performance remain separate verification surfaces.
- Other industrial machines, fluid tanks and mixed conduit housings are not
  restyled in this batch. Existing experimental machine/copper art is not
  promoted wholesale into release resources.

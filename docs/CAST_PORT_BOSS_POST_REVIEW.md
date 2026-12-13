# Cast Port Boss - Post-review Study

## Decision

Accept the external review's central criticism: the R2 specimen introduced
too many nested outlines and a bright removable-cover appearance. Retire it
as an art candidate rather than adding another layer of decoration.

R3 is a five-piece cast boss plus one plain opaque housing-context cube.
It is still an interface specimen, not a completed Water Electrolyzer.
No claim of superiority to Mekanism follows from these technical checks.

## Review claims checked against owning data

| Review point | Finding and action |
| --- | --- |
| Multiple nested frames and dominant silver plate | Supported by the inspected specimen. Removed the silver plate, screws, marker, independent seat frame, gasket frame and cap. |
| Possible transparent spots | Substantiated in the oblique R2 frame: 77 enclosed transparent pixels under a four-neighbor alpha flood-fill check. All seven source textures are opaque and the front frame has no interior transparent pixels, so texture alpha alone was not the cause. The earlier tests missed this view-dependent failure. |
| Estimated port/carrier dimensions | Replace estimates with source values: carrier 16, silver insert 12, seat outer width 7 model units. The pinned Mekanism port shell is 8 units wide. |
| Cable owns nut and boot | Confirmed by `CopperNetworkStudyClient` / `CopperEndpointStudy` and the endpoint OBJ source. They are composed on the conduit side of the boundary, not in the machine model. |
| Nut is 5.2 across and covers a 4.5 square hole | Not established as stated. The 5.2 diameter belongs to the largest flange profile; the steel hex profile uses radius 2.32 and the terminal flange radius is 2.4. A 4.5 square has corner radius 3.182, so the terminal cannot cover its corners completely. Keep an opaque bore floor, rather than claiming complete coverage. |
| 9x9 boss | Treat as a proposal, not a requirement. R3 starts with 7x7 to avoid increasing the interface footprint from 49 to 81 square model units. |
| Visible 1.5-unit boot taper | Implemented as a separate draft OBJ. Original nut and mounting-flange face vertices are unchanged; rubber and its internal bore are the changed parts. |

The 77-pixel diagnostic is an image-space test, not a complete explanation of
every missing/intersecting face. R3 avoids relying on a collection of cut-up
backing panels: the continuous housing wall closes rays behind the socket.

## R3 contract

- Block-grid center: [8,8] on the nominal connection face.
- Machine boundary and boss end face: Z=0.
- Housing face: Z=1. No machine geometry crosses the block boundary.
- Boss: four contiguous bars, outer width/height 7, square bore 4.5.
- Bore floor: dark face at Z=0.875, separated from the backing wall to avoid
  coplanar rendering. The backing housing remains opaque behind the opening.
- Port module: five cubes / 17 declared faces.
- Housing context: one cube / six faces.
- Entire bare specimen: six cubes / 23 faces, compared with R2's 19 cubes /
  47 faces. This is a geometry comparison, not a runtime performance result.
- No dust-cap switching is implied. The bare state is an open dark socket.
- Boss and housing share the same base color. The steel nut is lighter.
- No corner screws, amber rectangle, micro-dashes or glow are added.

The boot draft starts at axial coordinate 4.3 and overlaps the rear of the
existing nut near 5.8, giving approximately 1.5 units of visible taper. It
extends slightly farther under the nut to avoid a disconnected butt joint.
The terminal still ends at coordinate 8 in the conduit-centered frame, which
maps to the neighboring machine boundary. No overhang workaround was used.

The terminal does not completely cover the square bore. Corner darkness is
intentional and backed by opaque geometry; full annular bearing, all-angle
appearance and exact lighting still need Minecraft evaluation.

## Artifacts and authorship

Generator: `scripts/build-cast-port-boss-blockbench-study.py`.
All project creation, cubes, UVs, textures, the imported mesh fixture and the
six viewport captures use the live Blockbench MCP. Legacy Java format is
selected through the native project dialog. Models are read back from live
project resources and exported with Blockbench's codec.

Under `tmp/conduit-client-audit/cast-port-boss-r3/`:

- `bare.bbmodel`, `bare.java.json`: five-piece boss with housing context.
- `connected.bbmodel`: boss plus real copper body and experimental boot.
- `bare-*.png`, `connected-*.png`: front, oblique and side editor captures.
- `obj/copper_endpoint_boot_r3_03.obj`: isolated boot variant.
- `fixture-sources.json`: source hashes and variant face count.
- `mcp-actions.jsonl`: actual tool-call audit, excluding image payloads.

The unmodified original body and socket remain in their earlier development
pack. Their hashes are checked against the earlier fixture manifest. Only
the new variant is imported into the R3 specimen; the runtime wrapper still
uses the previous models.

## Verification and limits

`python -B scripts/tests/test_cast_port_boss_study.py`: exit 0, eight tests.

Checks cover native cube/face counts, legacy export, full opaque backing,
bounded coordinates, texture opacity/value hierarchy, unchanged original
asset hashes, exact preservation of steel/gunmetal face vertices, the boot
profile, the prior 77-pixel failure, and zero enclosed transparent pixels in
all six new editor views. The final oblique and side connected renders were
also viewed. The boss bar end faces were closed after first visual inspection.

`runData`, `build` and `runClient` were not run for this editor-only specimen.
No new Java, production resource, recipe, registry, capability or collision
change was made. No commit, push or publication was requested.

Remaining gates: complete original machine silhouette; a four-side connected
fixture; oblique mating seam under Minecraft lighting; normal-distance and
low-light readability; inventory view; opaque adjacency; rotation/culling;
and later runtime registration of any accepted model. Do not infer aesthetic
acceptance from the eight tests or treat a Blockbench image as a game capture.

The review's suggested gas nozzles are not adopted as working ports: the
existing industrial machine exposes output fluids downward. Visual labels
and port directions must follow the actual capability policy.

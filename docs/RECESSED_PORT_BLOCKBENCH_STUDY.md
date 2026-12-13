# Recessed Port - Blockbench Study

## Scope

Original UltraTech energy-port specimen, not a whole Water Electrolyzer and
not a modified Mekanism model. Created with the running Blockbench 5.2.4 / MCP
1.10.1 instance through native project, texture, cube, UV and mesh tools.

The original copper jacket and endpoint OBJ meshes were imported only as a
dimensionally accurate connected fixture. Their vertices, faces and material
colors were read from the existing development study, not replaced by an
approximate cylinder. Mekanism assets are absent from this specimen.

## Geometry and visual decisions

- The casing has an actual opening, not a port painted on an intact cube.
- The opening is 7x7 model units before the thin half-unit metal seat.
- The metal seat leaves a 6x6 internal region.
- A dark receiver gasket narrows the mating opening to 4.5x4.5 units. It runs
  from the connection plane Z=0 to the receptacle floor at Z=1.75, avoiding
  the appearance of hardware floating above an empty recess.
- The current copper endpoint's actual terminal-plane vertices fit inside
  that opening. Its larger compression hardware remains outside the machine.
- The casing and seat stay entirely within the block; no extra round socket
  is mounted on every machine face.
- The amber dot is a static resource/type marker, not a live status indicator.
- The disconnected specimen has a recessed dust cap. The connected specimen
  omits it. These are two static studies, not implemented automatic switching.

An exposed copper contact from the first draft was removed after viewport
review because it projected through the closed cap and distracted from the
connection. The final displayed frames do not contain it.

## Editable source and exports

`scripts/build-recessed-port-blockbench-study.py` sends actual MCP operations.
It does not manufacture a .bbmodel JSON and pretend it was authored in the
editor. PNG surfaces are original 32x32 integer-coordinate pixel drawings,
embedded into the live project through the texture tool. The editable model
and Java export are read from Blockbench's own resource/codec output.

The standalone port uses `java_block` with the native `1.9.0` format range
(Minecraft 1.9 through 1.21.5), covering the project's Minecraft 1.20.1 target.
The connected fixture uses `free` because the existing cable is an OBJ mesh,
not a legal Java cube-only model. That fixture is a presentation/fit check,
not a replacement Java block export.

Under `tmp/conduit-client-audit/recessed-port-bb-study/`:

- `port.bbmodel`: editable closed-port Java project, 15 cubes / 39 faces.
- `port.java.json`: native Java codec output, legacy format verified.
- `connected.bbmodel`: open port plus the actual cable study geometry.
- `port-oblique.png`, `port-front.png`: closed-cap editor renders.
- `connected-oblique.png`, `connected-side.png`: connected editor renders.
- `*-identity.json`: original cube contracts and live project URIs.
- `copper-source-hashes.json`: identities of the two imported OBJ sources.
- `mcp-actions.jsonl`: tool-call audit without binary image payloads.

The exported texture names are authoring identifiers. No namespaced texture
paths, production resource pack or DataGen registration have been wired up.
Do not drop the prototype JSON into a release and call it integrated.

## Verification

`python -B scripts/tests/test_recessed_port_study.py`: exit 0, seven tests.

Checks cover the legacy Java format, valid face references, native cube
coordinates and enabled-face counts, closed/open centerlines, attached solids,
embedded opaque 32x32 textures, exact imported copper vertex/face data, terminal
plane clearance, full unclipped viewport frames and ASCII source files.

Both connected angles and the corrected closed-cap view were visually
inspected. The renders are Blockbench output, not Minecraft screenshots.
No new Java source, gameplay state, capability routing, research progression,
collision or production resource files were changed. Existing unrelated dirty
work was not reset. No commit, push or publication was requested.

`runData`, `build` and `runClient` were not run for this standalone editor
specimen: there is no production registration or resource integration to test
yet. They remain required when adopting an actual machine model.

## Remaining acceptance

Post-review status: the later material R2 oblique render has 77 enclosed
transparent pixels despite opaque source textures and a solid front capture.
The original seven checks did not test this condition. R2 is not an accepted
art candidate. See `CAST_PORT_BOSS_POST_REVIEW.md` for the verified findings
and the simpler replacement specimen; do not interpret the earlier checks as
proof that every view was free of gaps.

- Verify the port as part of the complete original machine silhouette.
- Validate all required orientations and neighboring blocks in Minecraft.
- Design an explicit connection-dependent cap policy before implementing it.
- Verify UV sampling, culling, lighting and the actual cable-to-machine seam
  in the real renderer; editor fit alone is not sufficient.
- Reassess face count after merging the seat into the machine shell. The
  standalone specimen is not a claim of optimal six-face production geometry.
- No visual acceptance is inferred from the seven technical tests.

# UltraTech industrial style guide - Visual System v0

Applies to the standard steel hydraulic pipe, advanced tank, water
electrolyzer, electrodialyzer, electroplating tank and gas centrifuge.
It is not a mass reskin of other pipe grades,
conduit bundles or legacy machines. The machine is the focal point. A pipe
must remain traceable in a dark plant without becoming the brightest object.

## Material and value

IndustrialPalette is the sRGB source of truth for the new baked tints and
generated frame tiles. Values below are unlit RGB, not framebuffer samples.

| Role | RGB | Use |
| --- | --- | --- |
| Insulation | #101418 | Gasket, socket interior |
| Recess | #12181D | Bores and socket outline |
| Dark | #1C252C | Deep collar, pipe seal |
| Casing | #2B373F | Frame and skid base |
| Panel | #3D4D58 | Inset and plinth reveal |
| Cast | #506470 | Manifold, sleeve and vessel edging |
| Steel | #5B6E7A | Tube, short shoulders and bevels |
| Brushed | #697F8B | Weld, cell and socket |
| Highlight | #8396A2 | Lip and pressure plate |
| Lip | #9AAEB8 | Transition and tie rod |
| Glint | #B7C3CB | Narrow highlights on machine edges only |
| Bronze | #AB8050 | Pipe locking band, not a signal |

Prefer three steps per surface. Use a crisp one-texel top/left edge and a
dark bottom/right return where the UV layout supports it. Reserve glints
for narrow machine details. Copper is a material, not a running indicator.
Keep the authored copper and water loop. Do not add a specular shader,
particles or emissive trim to passive tubing.

## Density and ownership

- A full 16-unit block face uses 32x32 texels. An atlas may use 64x64
  when it holds multiple faces at that density. Small mapped surfaces
  still have their existing UVs; image dimensions alone do not prove
  uniform projected density.
- Keep opaque tiles opaque, cutout decals binary, grain sparse (about
  15% or less for new steel), and no more than 16 visible colors per tile.
  No blurred lines, gradients, numbers or text on physical surfaces.
- SteelPipeGeometry supplies the tint. ModConduitMaterialTextureProvider
  generates an isolated grayscale steel_finish multiplier. The existing
  metal tile remains the break particle and other conduits keep their art.
- ModTankTextureProvider owns the advanced-specific titanium, collar, stay
  and socket plus the six neutral electrolyzer tiles at their original IDs.
  Do not shadow them with src/main PNGs. The skid reveal is still at row
  28 and the pressure-plate highlight at row 0. Shared tank decals, glass,
  liquid rendering and the other tank profiles are unchanged.

## Signal semantics

The live tank convention wins over the proposed medium palette. The blue
#49BCFF chevron means intake, orange #FFA443 means outlet, both mean
duplex, and gray means closed. Rim marks repeat the state when a pipe
obscures the central mark. The gauge uses the contained fluid color.
Water and intake can both look blue; copper, brass and outlet can all
read warm. Do not infer direction from a metal band or fluid color.

For a future coordinated port kit only: medium by color, direction by
shape. Reserved candidates are energy #E8B23A, fluid #3FA7C9, gas #3FBFA0,
item #8DC24A and hazard #E26A2C. Keep signal areas below 5% of a face.
The three electrochemistry machines and centrifuge use the running indicator (#4CE0B0). Standby
#E8A33A and fault #E5533D remain proposals, not live status colors.
Keep at most six lit texels per face. Do not mix conventions one machine
at a time.

## Machine Kit - activity panel and membrane press

water_electrolyzer, electrodialyzer and electroplating_tank opt into
InstrumentedProcessMachineBlock. The normal server recipe path
sets running on an actual processing tick and
clears it on a failed precondition. A completion tick counts as running,
so continuous batches do not blink between recipes. This is not an FE
presence light. Insufficient feed, unpowered and blocked are all idle;
the panel does not claim to distinguish why. No new BE fields or packets.

The north-authored chassis mounts a 7 by 2 bezel above the process area.
It includes the idle display and is the inventory parent. Multipart
DataGen rotates a single emissive window with the body only while running.
The window occupies x=5..11, y=10.75..11.75, z=0.5625, in front of the
bezel at z=0.625. Its baked block-light floor is 12, not a world light.
ModProcessIndicatorProvider owns the panel assets. Its active sprite has
four 32x32 frames at five ticks each. A steady 2x2 pilot and one moving
1x2 tick indicate activity. The sweep is atlas-synchronized, not recipe
progress. No renderer or per-frame server update is required.

The electrolyzer retains vertical cells and copper collectors. The two
short dark louvers below its display are vents, not power contacts.
The electrodialyzer uses five horizontal plate edges, side clamps and a
pressure deck. MachineKitModels builds its static mesh in DataGen.
Match the skids, idle bezel and three coupling planes in
scripts/audit-industrial-tiles.py. This shared geometry does not imply
shared fluid access rules. Before opting in another machine, check the
tick path, mounting space, orientation and port clearance.

### Plating baths

The open tank has three independent cells, each aligned with its own
front sight window and two suspended plates. PlatingBathGeometry owns
the common bounds. The two bars span the cells; they are not pipe ports.
Only the existing three input tanks hold liquid. Each stores up to 4000 mB.
Each nonempty cell rounds up to one of 16 visible levels. A 250 mB
plating operation therefore lowers the corresponding cell by one step.
This is a stepped display, not interpolated motion or a recipe progress bar.

The placement and chunk-load paths use the same process BE factory.
The plating subtype keeps the process registry ID and disk format. Its
visual update tag contains only a marker, fluid IDs and level steps.
An empty tag with the marker clears all three cells. PlatingBathModel
augments the block model during chunk rebuilds, never the inventory item.
It uses the still sprite and tint per fluid, with two solid quads per wet
cell and none per dry cell. No per-frame renderer is registered on the
shared industrial machine type.

### Centrifuge - two-block profile

The base and head each span 16 model pixels. The head is clearance and
casing only, with no second inventory, ticker, loot table or block item.
Its use action opens the base menu. Placement requires a clear upper
cell. Existing single-block saves are not expanded into occupied space.
The shorter legacy profile can be replaced in a clear two-block space.

The drive keeps the radiological BE and server ticker. Its running bit
is published by the normal paid work path, not derived from FE storage,
the previous progress value, a GUI or a wall clock. Only the centrifuge
has a client phase ticker. The rotor advances one turn per 40 active
client ticks and parks at its current phase on interruption. Its phase
is cosmetic and local, not serialized or synchronized across viewers.

MachineKitModels generates the static housing, the moving drum model,
and a centered, complete static inventory view. Both drum sections use
the same pivot and phase. The renderer skips other machines that share
the BE type. Neither the control panel nor the pipe couplings rotate.

The centrifuge uses IndustrialPalette.Precision. Keep its overrides local
to CentrifugeFinish, including replacements for shared kit surfaces.
All coordinates below are zero-based texels on a 32 by 32 tile. Keep the
original full-face and implicit UV conventions in MachineKitModels.

| Tile or face | Finish |
| --- | --- |
| deck, collar, plinth, gasket | G2 skid, T2 rim on G3, G3 plinth, G1 seams |
| enamel, hatch, cheek, louver | G3 housing, G1 recess, G5 highlights, T2 rails |
| guide, guard | T3 post face, narrow T4 edge and T2/T1 sides, graphite guards with oxide heads |
| waist, table | G2 waist with G1 lips; only its top uses T2 with T1/T3 edges |
| cap, hub | G2 graphite, T1 steps, G1 wells |
| ceramic, satin | Legacy names for S2 stainless (S4 at x=3) and G5 blackened facets |
| clamp, index_key | T1 clamp with T3/T4 edge; oxide index with one B4/B3 notch at x=13..18, y=8..9 |
| bearing | Moving collars only. Bronze inserts at y=8..24, x mod 8 < 6, skipping every third row |
| socket, bore, titanium | Graphite socket with T2 lip, dark opening, T2 trim |
| indicator | Idle window x=0..13, y=0..3: G4 upper/left edge, G2 cells and G1 dividers |

The server updates running and pause together. An active tick wins even
when it finishes a batch. While stopped, no valid input means standby,
then an obstructed output takes priority over insufficient FE. Do not
infer motion from progress, GUI time or the energy remaining after work.

| World panel | Screen | Motion |
| --- | --- | --- |
| Dim green pilot | Standby | Parked |
| Green pilot and moving tick | Running | Same client phase as the world rotor |
| Dark bezel | Low power | Parked |
| Green pilot and fixed amber end mark | Blocked | Parked |

Waiting and blocked inherit the running indicator face, with their own
static window tiles. They never stack with the animated overlay. The
inventory remains unlit. The 214 by 230 screen keeps the six process
slots and 36 player slots in their original order. Gauge tooltips show
three server-sampled tanks per side. Energy uses two 16-bit words per
value, as on the water electrolyzer.

The lower drive groups the original pilot, a recessed three-blade grille
and two side cheeks into one console. A slot below the hollow waist rim
leaves a glimpse of the lower drum. The upper drum is the main moving
surface: keep its four sight lines clear between the stepped corner
guards. The head has no facing property, so the guards and stepped cap
must work from all four sides. The front surround belongs to the base,
which rotates with the ports. The item reuses both shells and both drums.
Keep the moving mesh and its render cost independent of casing detail.

## Measured dimensions, not new targets

Model units per block: 16. Standard steel is 3.75 across flats. The
six-section elbow has a 4.5 centerline radius. Branch bodies measure
6.25 / 6.5 / 6.75 / 7 across flats for three through six arms. The
shoulder, neck and weld together extend 1.25 per active outlet.

On the machine end, the fitting starts 2.375 from the boundary. The
4.5-wide locking band is 0.25 long. The flare reaches 6 across flats
(1.6 times the pipe width) with a 0.5-long flat lip. The 5-wide seal
back sits 0.1875 behind the contact plane. Never cover the seam by
pushing geometry into a neighbor.

## Regression checks

Run the Forge data task with -Dultratech.conduitModelAudit=true in the
data JVM. Compare STEEL_MESH_AND_SHAPE_SHA256 across runs on the same
toolchain. The hash includes the profile keys, physical shape boxes,
baked positions, normalized UVs on a test sprite, normals, directions
and shade flags. It intentionally excludes tint and sprite identity.

Run from the project root after DataGen and build:

    python scripts/audit-industrial-tiles.py --jar build/libs/ultratech-2.0.0-demo.jar
    python scripts/measure-industrial-scene.py tmp/style-v0/before tmp/style-v0/after --check

The first script resolves authored assets before generated assets and
checks the referenced tiles against their material palettes, including
existing decals, grain, particles and the test floor. It does not inspect
the vanilla fluid atlas. The second uses fixed 1920x1080 camera samples,
not a whole-screen average or arbitrary player screenshots. Keep FOV 70,
gamma 0.5 and the HUD hidden. See INDUSTRIAL_STYLE_V0_FINDINGS.md.

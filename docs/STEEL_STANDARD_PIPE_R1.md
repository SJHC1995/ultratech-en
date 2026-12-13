# Standard steel pipe: continuous runs and machine seats

The R6 tank comparison used a separate hydraulic block, not the fluid
channel in a conduit bundle. Only ultratech:steel_standard_pipe opts into
this model. The registry, six connection flags, fluid capabilities, side
modes and rates are unchanged.

- Two opposite links form a continuous octagonal tube, 3.75 units across
  the flats. A right angle uses six sections along a 4.5-unit bend radius.
  Three or more links use the R2 casting described below.
- A connected neighbor of a different block type gets a weld neck, lock
  band, 6-unit flange and gasket. The gasket stops at the block boundary.
  The item and isolated block show the same short capped spool.
- SteelPipeGeometry builds the mesh and a conservative selection/collision
  envelope from the same sections. SteelPipeModel bakes static chunk quads;
  no per-frame renderer or extra saved data is needed. The mesh thread
  reads the existing link flags and neighbor block types, never capabilities.
- ModBlockStateProvider owns the blockstate, loader and item parent. The
  former multipart center and six arms must not be referenced after runData.

## R2 branch casting

The three-way through six-way junctions share a faceted steel shell, not a
box behind six intersecting pipes. Twelve bevels and eight hexagonal corners
connect the six octagons. Across the flats the shell grows from 6.25 to 7
model units as branches are added. Each active outlet tapers through a short
weld neck into the original tube. Inactive faces are flush, without stubs.
The casting stops short of the existing machine fittings even at six links.

The bake audit also checks the 42 branch masks without machine seats. Every
interior directed edge must have exactly one reverse edge; the only openings
are eight edges per connected block boundary. Machine gaskets have a recessed
backing disk, so they retain their separate seat check.

## Rechecking the model

Enable -Dultratech.conduitModelAudit=true in the data JVM. The bake audit
checks all 729 combinations of absent, straight-through and seated links,
including cached quads, winding and vertex bounds. In a client, compare the
R6 water electrolyzer to advanced tank run, then remove branches from a
six-way junction and replace a steel neighbor with stainless steel and back.
The last operation changes the seat without changing the two link flags.

The first oblique mixed joint showed daylight between the square arm and
the octagonal gasket. The gasket now has a recessed three-quad back and a
short taper into the smaller contact. The audit checks all seated directions
for this back, not just total face counts. Local captures in tmp/steel-pipe-r1:
before-seal.png vs sealed.png, sealed-back.png, line-final.png, riser-front.png
and seat-final.png. This was checked in an isolated Forge singleplayer save.
No multiplayer or alternative renderer coverage is implied.

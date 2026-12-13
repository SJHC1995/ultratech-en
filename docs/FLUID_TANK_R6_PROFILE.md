# Advanced tank and water electrolyzer R6

Supersedes the R5 tank silhouette and the temporary electrolyzer comparison.
The regular game paths now use both designs. No preview pack is required.

## Advanced tank

- The barrel itself spans 10 by 10 model units instead of 12 by 12.
  The gauge plane is 2.40 units behind each face. All six connections
  still meet the block boundary, with longer horizontal necks.
- The cap and base have an exposed envelope of 18 by 18. Only the
  16 decorative rim pieces may project outside the block. The other
  91 cubes define collision and selection. Each wing stops one unit short
  of either corner so that diagonal neighbors do not overlap.
- Each wing assigns all its visible quads to the same cull direction.
  FluidTankBlock hides the group beside occupied cells except hydraulic
  pipes. The in-bounds backing remains present. Check all five faces of
  each wing when changing DataGen; culling only the outer face leaves
  floating edges between tanks. No extra saved block states are used.
- The other seven profiles, GUI, fluid transfer, inventory data and
  nominal volumes and rates have not changed.

## Water electrolyzer

The authored model under models/block/machines/ uses seven exposed cells,
asymmetric copper collectors and two contacts separated by an insulator.
Its 67 cubes use the original machine materials and the generated tank
tiles. The ordinary blockstate and inventory parent still own the rotations
and rendering. This is a static visual change only; the contacts do not
implement additional capability rules. The R5 comparison pack should not
be installed over this model.

## Local checks

The R6 captures and command logs are under tmp/fluid-tank-r6, outside
the shipped mod. Compare profile.png, corner.png, adjacent.png,
top-pair.png, line-final.png and cell-final.png. The check used vanilla
plus mod resources, an isolated Forge client and an integrated server.
The two changed JSON assets were staged incrementally on top of the
preflighted resource tree, not a clean resource build. The JAR check
compares both models byte-for-byte with their sources. Multiplayer and
third-party rendering replacements have not been tested.

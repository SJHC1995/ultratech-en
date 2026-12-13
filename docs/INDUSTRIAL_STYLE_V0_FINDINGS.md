# Visual System v0 - reference observations

Date: 2026-12-12. Forge 47.4.4, Minecraft 1.20.1, Java 17.
These are local singleplayer observations, not universal lighting constants.

## Evidence and reproducibility

In tmp/style-v0 open compare.html. The before and after folders contain
five matched views (plant, six, tee, riser, line), a close-up of the gauge
(scale), a night shot and a roofed lighting study (cave). All are raw
1920x1080 framebuffer captures in an isolated copy of the development
world with vanilla and mod resources only. The gallery clips the originals
in the browser; it does not change them. The after folder also includes
enclosed.png, a fully walled lighting check, and reload.png.
The save, screenshots and launcher files are local, not packaged assets.

Camera coordinates in the fixture are player feet followed by look target:

| Shot | Position | Target |
| --- | --- | --- |
| line, night, cave | 290.5 63.61 26.25 | 290.5 64.5 24.5 |
| plant | 299.5 63.88 26.34 | 299.5 65.05 24.5 |
| riser | 299.5 64 26.76 | 299.5 65 24.5 |
| tee | 320.98 65.32 25.63 | 320.5 66.6 24.5 |
| six | 321.38 65.67 25.42 | 320.5 66.5 24.5 |
| scale | 291.23 63.2 25.5 | 291.35 64.5 24.5 |

The reference horizontal run has a south-facing electrolyzer at 289 64 24,
steel_standard_pipe at 290 64 24 and a 32000 mB advanced tank at 291 64 24.
The vertical run has a second tank above the electrolyzer only in plant.
The support at 300 64 24 was minecraft:polished_deepslate. Only the test
fixture now uses ultratech:basic_machine_casing instead. The reference
floor uses ultratech:steel_block in both sets. Vanilla assets were not edited.

## Value and hue

The script linearizes sRGB, then uses Rec.709 luminance coefficients.
The denominator is the median of three patch medians (electrolyzer
cells, pressure plate and tank shoulder), not the whole image. The
daytime limits are 0.8 to 1.3 for the ratio and 10 to 30 for mean B-R.

| Light | Pipe/casing before | After |
| --- | ---: | ---: |
| Noon | 2.063 | 1.273 |
| Midnight | 1.775 | 1.200 |
| Steel roof and one sea lantern | 1.038 | 0.965 |
| Enclosed, one sea lantern | Not captured | 1.038 |

Noon B-R after: pipe 19.59, cells 15.74, plate 13.90, shoulder 21.54.
Warm local lighting can invert B-R. Do not gate underground scenes on
the daylight hue threshold. The dip under the elbow at the block boundary
is still visible; palette work is not a replacement lighting engine.

## Banding and gauge

The horizontal pipe audit records 16 quads on the unit audit sprite.
All have shade=true and normalized UV (0,0) (0.5,0) (0.5,0.5) (0,0.5).
The first eight directions are U,N,D,D,D,S,U,U; the next eight are
U,S,D,D,D,N,U,U. In the former metal tile rows 0, 6 and 12 of the sampled
16x16 area were full-width 222 gray against a 244 base. Each segment
repeated those rows. This explains transverse stripes within a single
facet, where direction is fixed. The new multiplier has sparse flecks and
neutral boundaries. It does not change UV, normal quantization or AO.
The daytime single-facet column coefficient of variation declined from
0.131 to 0.103; it also includes ambient shading, not just texture noise.

The three light marks are deliberate scale cubes. FluidTankGeometry places
them at 25%, 50% and 75% of gauge height. The center mark is longer and
coincides with the water surface at half capacity. The close-up and opaque
scale tile support this interpretation. They were not removed.

## Validation boundary

The before and after data runs agreed on all 729 steel profiles:
SHA-256 42c7b1a3042aaf231b744c6a3887ab094fc1bdc824d932584886c85d3c063d1f.
The neighboring conduit audit also passed 705 cases. Twenty tank and
gas/pipe GameTests passed; these are the relevant suites, not the whole mod.
The packaged JAR matched 28 effective reference tiles. The client resource
reload used the development command calling Minecraft.reloadResourcePacks,
not a physical F3+T chord. Its second generation completed without failure.
No pixels differed inside the line equipment region [220,1780) x [330,835)
after reloading. The initial direct chat.command did not intercept the
client command; the client chat screen did. Optional copper study namespace
model warnings and the MC Pilot mixin version diagnostic are unrelated
to the tested block models. No multiplayer or replacement renderer tests.

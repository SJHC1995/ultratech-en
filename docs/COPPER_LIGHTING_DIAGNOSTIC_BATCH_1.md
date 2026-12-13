# Copper lighting diagnostic batch 1: E0 and E1

## Boundary

This batch independently checks the external review's numerical claims. It
does not implement baked diffuse colors, smooth normals, a new production
renderer, connector designs, selection shapes, or an in-world E2 matrix.
All Java instrumentation is opt-in and in the release-excluded GameTest package.

## E0: exported OBJ inspection

Command: `python -B scripts/audit-copper-obj-lighting.py` (exit 0).

- Existing exports were inspected, not regenerated.
- 64 models, 4,574 faces.
- Minimum stored/geometric normal dot: 0.9999999999999997.
- All inspected faces meet the declared 1e-7-block planarity tolerance.
- Outwardness was checked against the swept centerline for the 12 two-port
  bends. It was NOT certified for the composite junctions or every other mask.
- Near-ties and strict/stabilized selector differences are reported per mask.
- Direction selection emulates float32 operations, the mapped Direction order,
  and the actual `Constants.EPSILON = 1e-6F` in Forge's stable selector.

Mask 6 independently reproduces the reviewer's result:

| Measurement | Result |
| --- | --- |
| Faces | 80 |
| Maximum native ring-to-ring shade step | 0.40 |
| Maximum continuous-model ring-to-ring step | 0.0650210976600647 |
| Near-tie faces at margin below 1e-3 | 16 |
| Stable versus strict float32 direction differences | 0 |

These remain mathematical shade comparisons, not measured screen luminance.
The CSV and report explicitly distinguish unchecked internal cracks/overlaps
and junction outwardness from the normal and swept-bend checks that passed.

Outputs: `tmp/conduit-client-audit/e0-lighting/REPORT.md`, `audit.json`, `faces.csv`.

## E1: actual Forge bake

`CopperBakedDirectionAudit` exports the actual baked quad positions, direction,
shade flag, and quad AO flag from the 64 registered models. It does not change
those values. Enable it only with the existing copper study and
`-Dultratech.copperBakedAudit=true` in the isolated client profile.

The real `runClient` compiled the fixture, opened the title screen, exported
the data and exited with code 0. No player world was entered for E1.

Command: `python -B scripts/compare-copper-baked-directions.py` (exit 0).

- Expected quads: 4,574. Actual quads: 4,574.
- Missing geometry: 0. Unmatched geometry: 0.
- Baked direction mismatches: 0.
- All 4,574 exported quads have `shade=true`, `hasAmbientOcclusion=false`.

Matching is one-to-one by geometry within 1e-6 block, independent of OBJ/bake
face order. The first comparator used decimal hash bins and falsely split
matching float/double positions at rounding boundaries. That comparator was
replaced with explicit coordinate-distance matching; the false-positive issue
is recorded in the final comparison JSON, not treated as a renderer defect.

Outputs: `game/copper-baked-directions.csv` and
`e0-lighting/e1-comparison.json` under `tmp/conduit-client-audit/`.

## AO remains a separate question

The isolated options file currently has `ao:true`. The outer preview wrapper
delegates AO decisions to the original conduit model, while the inner OBJ
model's AO flag is false. The raw baked quad flag being false does not, by
itself, establish that the renderer selected the non-AO path.

Do not describe the visible artifact as a proven shading-only defect yet.
The actual in-world AO path has not been instrumented in this batch.

## Next bounded batch: E2

1. Add a dev-only file-driven mode, read at model bake, so no code restart is
   needed per matrix case. Do not change the global Forge lighting config.
2. Isolate outer AO by overriding all three `useAmbientOcclusion` overloads
   on the opt-in study model. These APIs do not receive ModelData, so do not
   claim this override can identify the conduit kind. Confine that experiment
   to the owned copper-only fixture; normal mode must retain original delegation.
3. Independently retain/disable `quad.isShade()`. Test the quad AO flag as a
   separate factor; do not conflate it with the outer AO decision.
4. Record the actual effective outer AO value and test mode with every capture.
5. Use the same mask-6 fixture, camera, time and world for the four combinations
   of AO delegated/off and shading on/off. Repeat four blocks above the floor.
6. Compare fixed-camera frames before selecting a lighting policy. Preserve
   native source frames and distinguish any inspection crops.

Production adoption, Embeddium/shader compatibility, dimension ambient handling,
cache reload acceptance and the existing socket-proportion regression remain
separate, unfinished work. Do not promote the development fixture on the strength
of E0/E1 alone.

## Validation and remaining scope

- Forge environment check: exit 0.
- E0 script: exit 0.
- Real client bake/export: exit 0 after closing the title screen.
- E1 coordinate-distance comparison: exit 0.
- Build: exit 0, using `-x processResources` because production resource inputs
  were unchanged. No release artifact is published by this diagnostic batch.
- No production `runData` was necessary: the existing dev OBJ files were read,
  not regenerated or moved into production resources.
- E2 in-world AO/shade matrix: NOT executed. No lighting fix is claimed.

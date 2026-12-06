# UltraTech Final Alloy Animation Paste Record (2026 - 08 - 03)

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


## Scope

Add this batch 11 Grandpa MCP Generated `32x32` Final Alloy Frame, And by certainty Pillow Post-processing generated 11 Grandpa `32x320`(10 Frame Vertical)Animated long strips:

- `shadow_alloy`
- `quantum_alloy`
- `spacetime_alloy`
- `singularity_alloy`
- `void_alloy`
- `cosmic_alloy`
- `nihility_alloy`
- `endgame_shadow`
- `endgame_quantum`
- `endgame_spacetime`
- `endgame_nihility`

The resource directory is:

```text
src/main/resources/assets/ultratech/textures/item/alloy/
```

## Generating and auditing evidence

- Generator: UltraTexture Studio MCP Bridge `v1.6.1`.
- Form of request: a `5x5` straight out of the board;The former 11 grid is used as this batch material, and the later 14 grid keeps only border spaces.
- Request product: `tmp/texture_audit/endgame_alloy_animation_2026-08-03/image_20260803-120559_1.png`.
- Slice method: MCP based on actual border detection to cut and to be unified to `32x32`.
- OCR: Full scan.Misidentification of `P` (confidence `0.6279`) in the 11 cell;The manual amplification review confirmed that the cell contained only a silver ash contour and a pure white interior, which did not contain text, watermarks or numbers, and had been recorded as having been reviewed in the second audit.
- Second audit: `accepted`.2, 3, 4, 8 grid share the contours of "Premise-to-Sun" and are perceived to be similar;Their material color, Grid/Light/The core semantics are different, As Visible `endgame_forged_ingot_silhouettes` Controlled visual records, Not an unspecified duplicate.

Original drawing boards, slices, audits of JSON and frame previews are kept in `tmp/texture_audit/endgame_alloy_animation_2026-08-03/` and are not included in the version resource.

## Reprocessing

Script:

```text
scripts/generate-endgame-alloy-animations.py
```

Rules:

1. The frame 0 is consistent with the MCP frame by byte.
2. Frame 1-9 Use frame by frame `0->1` smooth energy curves, Animated bar passed `0->9->1` Two-way cycle complete"Energy->Peak->Fall Back", Do not use soft focus, Scale or resist sawn teeth.
3. Do not use a global sweep template; 11 The material has animated syntax:
   - Shadow: The cracks came back and set the purple flames;
   - Quantum: White quantum dots are moving in independent orbit;
   - Spacetime: The golden time-sequence grid is running point by point in the scanning direction;
   - (a) Odd: the core of the centre shrinks and sets out gravitational rings subject to ingular tailoring;
   - (a) Vacant space: three cracks, fork in, laced and distilled;
   - Zhuu: The blue cloud is drifting and the golden sun forms a rotating star stream;
   - Nihility: Silver and white matter is granulated from the edges, And then youre gonna congee;
   - The Shadow of the End: Dark red purple canopy flows along the contours;
   - Final Quantum: Cyan-white plasma arc-by-part;
   - Final time-space: light gold time grid-by-line locking and flashing points;
   - The end is nothing: Silver blue particles aggregate to the pure white core.
4. Gradients occur only in the energy, crack, nebula or gravitational area within the ingot;The contour is still on the edge of sharp pixels.
5. Each product is certified as `32x320`, 10 frame vertically and records SHA - 256 in `material_animated_list.txt`.
6. Each animation strip generates `*.png.mcmeta`, which is played in a two-way cycle of `0->9->1`, and is played in a frame 2 pick, avoiding a sharp jump back from the last frame to the first frame.

Implementation:

```powershell
py -3.12 .\scripts\generate-endgame-alloy-animations.py --write-frame-previews
```

## Current access to borders

This batch generated as agreed and placed in the animation resource directory. The warehouse search did not find any existing Java or model for the `*_animated.png` consumer, nor did it bind `.png.mcmeta` for this new file.They are therefore currently accepted animated assets rather than operational animated animations already shown on the general goods model.To actually play the item, subsequent access must be provided to existing or new customer-rendering consumers;It is not possible to assume by the filename that Minecraft will automatically read the long strip.

## Authentication Results

Implemented and adopted:

```text
Python 3.12 -m py_compile scripts/generate-endgame-alloy-animations.py
scripts/verify-industrial-assets.ps1
gradlew.bat runData --no-daemon
gradlew.bat build --no-daemon
```

- Static frame passes MCP Second audit, Result is `accepted`.
- 11 All the basics `32x32`; 11 Every cartoon `32x320`.
- The 0 frame of each animation is fully consistent with its base frame;The 1 - 9 frame contains measurable RGB or alpha changes.
- Resource check foot report: `Validated 16342 UltraTech PNG texture(s)` and confirm that the research terminal protection sticker has not been modified.
- `runData` with `build` & Use exit code `0` Successfully Ended, Use Java 17, Forge 47.4.4, Minecraft 1.20.1.

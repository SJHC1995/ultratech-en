# Mekanism Machine Form Study - Minecraft 1.20.1

## Scope and identity

Read-only reference study, pinned to Mekanism `v1.20.1-10.4.16.80`.
The Electrolytic Separator is the primary reference. The Metallurgic Infuser
is a separately named comparison, not an electrolyzer and not an UltraTech
design. No reference assets were installed in UltraTech production resources.

Source geometry and UVs were reconstructed through the live Blockbench MCP
server and read back for verification. This is a Blockbench inspection, not
a Minecraft runtime test. The JSON does not establish which editor its author
used. The infuser explicitly credits CyanideX.

## Electrolytic Separator: massing before details

Coordinates use Minecraft's 16-unit block grid; dimensions below are X/Y/Z.

| Source part | From | To | Size | Structural reading |
| --- | --- | --- | --- | --- |
| base | 0,0,0 | 16,4,16 | 16,4,16 | One full-width base, a quarter of the block height |
| tank1 | 8,4,0 | 16,16,16 | 8,12,16 | One tall half-width main mass |
| tank3 | 0,4,0 | 7,14,7 | 7,10,7 | First smaller vessel-like mass |
| tank2 | 0,4,9 | 7,14,16 | 7,10,7 | Matching smaller mass behind the first |

These four cubes establish the silhouette. The small masses stop two units
below the tall mass. There is a one-unit gap between the tall and small
masses and a two-unit gap between the two small masses. Those gaps are actual
empty space, not black lines painted on a full cube. Their chemical identities
are not established by the model names alone.

## The seven tube cubes form one connected pipe tree

The visual path can be followed continuously:

1. `tube1`: 7,10,7.5 -> 8,11,8.5, meeting the main mass at X=8.
2. `tube7`: 6,10,7.5 -> 7,12,8.5, turning the path upward.
3. `tube2`: 4,12,7.5 -> 7,13,8.5, crossing toward the smaller masses.
4. `tube3`: 3,12,7.5 -> 4,15,8.5, rising to the upper manifold.
5. `tube4`: 3,15,3 -> 4,16,13, spanning the two smaller masses.
6. `tube5`: 3,14,3 -> 4,15,4, dropping to the first small mass.
7. `tube6`: 3,14,12 -> 4,15,13, dropping to the other small mass.

Thus seven small cubes read as one routed assembly, not seven arbitrary
decorations. The pipe is subordinate to the three larger masses and the base.

## Ports: separate geometry, support and illumination

The source has three square port shells, three bridging/support pieces and
three LED face elements. The outer port shells are about 8x8 units and one
unit thick. They are not tiny ports: their strong brown square borders are a
major visual accent, which is precisely the part we do not intend to copy.

Some shells bridge the one- or two-unit spaces between primary masses. The
smaller `portToggle*b` pieces support that transition. The LED elements reuse
the shell bounds but declare only the outward face and a separate LED atlas.
Their Forge light values must not be confused with extra solid geometry.

| Category | Elements | Declared faces |
| --- | ---: | ---: |
| Base and three primary masses | 4 | 21 |
| Connected pipe tree | 7 | 32 |
| Port shells and supports | 6 | 15 |
| Port LED faces | 3 | 3 |
| Total | 20 | 71 |

Several source ports extend by 0.01 units across the block boundary. That is a
reference detail, not permission to introduce overhang into the UltraTech
study. Many hidden faces are absent. Declared-face counts are not an FPS
benchmark or a substitute for observing baked geometry in Minecraft.

## UV and material organization

The separator uses a 32x32 main atlas, 16x16 secondary parts/port atlases and
an independent LED atlas. Individual faces sample deliberate atlas regions;
they do not each stretch the entire atlas over their surface. Mirrored UVs
reuse corresponding panel and lid regions. The visible metal is mostly
restrained grays, with light edges and dark recesses providing pixel-scale
depth. There is no basis for calling the asset an untextured flat-color model.

The meaningful split is: geometry creates the massing, gaps, elevated pipe and
port depth; UV artwork creates panel borders, local material variation and
the appearance of smaller hardware. Increasing cube count alone will not
reproduce this organization.

## Metallurgic Infuser comparison - a different machine

The infuser has 10 elements and 44 declared faces. Its base is 16x4x16 and
its rear body is 16x12x8. Three front plates are each 14x3x7, with one-unit
vertical gaps between them. A thin divider, two upper connectors and two small
bars complete the model. Its recognizable form is a stepped plate bank
attached to a taller rear body, not the separator's three vessel-like masses.

It is useful for studying broad plates, recesses and repeated spacing. It
must never be shown or described as the Electrolytic Separator.

## UltraTech consequences

- Reuse the idea of a few readable masses and connected secondary assemblies,
  not Mekanism's actual shape or texture assets.
- Do not add a large round socket to every side merely to signal capability.
- Test an original shallow recessed port, a thin neutral metal seat and a
  small resource marker instead of the thick brown square frame.
- A connected view must use the real copper endpoint dimensions. A convincing
  loose port render does not establish jacket-to-machine continuity.
- A closed dust cap is only a visual study until connection-dependent model
  switching is implemented; do not claim that behavior already exists.

## Local evidence

Under `tmp/mekanism-reference-1.20.1/form-study/`:

- `electrolytic_separator-parts.json`: all 20 source parts and face details.
- `metallurgic_infuser-parts.json`: all 10 comparison parts and face details.
- `*_REFERENCE.bbmodel`: editable reference reconstructions with embedded art.
- `electrolytic_separator-whole.png`: correctly framed primary reference.
- `electrolytic_separator-top.png`: top-view primary reference.
- `metallurgic_infuser-whole.png`: separately identified comparison.
- `mcp-actions.jsonl`: live tool-call audit without image payloads.

Early `*-textured.png` captures used the narrow active viewport and are
cropped; do not use them as whole-machine presentation images. The `*-whole`
captures use a dedicated 1100x900 offscreen view. All reference assets and the
upstream MIT notice remain in the temporary reference directory.

Verification: 20/10 element counts, source from/to coordinates, enabled-face
counts and the legacy Java format were checked against the live project
resources. Forge culling, dynamic port recoloring and exact LED lighting are
not reproduced by the editor inspection. No production build, DataGen run or
game launch was required for this read-only reference work.

## Primary sources

- [Electrolytic Separator model](https://github.com/mekanism/Mekanism/blob/v1.20.1-10.4.16.80/src/main/resources/assets/mekanism/models/block/electrolytic_separator.json)
- [Metallurgic Infuser model](https://github.com/mekanism/Mekanism/blob/v1.20.1-10.4.16.80/src/main/resources/assets/mekanism/models/block/metallurgic_infuser.json)
- [Pinned upstream license](https://github.com/mekanism/Mekanism/blob/v1.20.1-10.4.16.80/LICENSE)

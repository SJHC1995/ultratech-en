# Water Electrolyzer - Whole-machine Editor Study

Date: 2026-12-09

## Review response

The user considered the main form broadly acceptable but disliked its color.
Keep the silhouette rather than restarting the modeling exercise. Replace the
blue-heavy palette with neutral industrial grays. This is not release approval.

| Material | Base color | Role |
| --- | --- | --- |
| Housing and cast bosses | #555f65 | One continuous painted enclosure |
| Plinth | #30383d | Dark supporting base |
| Compression plates | #929b9e | Lighter metal stack ends |
| Cell cassettes | #6f7b81 | Mid-value metallic stack |
| Gaskets | #272e33 | Dark separators |
| Tie rods | #9da6a9 | Exposed metal fasteners |
| Internal water loop | #5d7278 | Restrained gray-blue functional accent |
| DC collectors | #aa7952 | Restrained copper functional accent |
| Socket floor | #202a30 | Opaque recess backing |

No large silver port plate, corner-screw decoration, amber label, baked text
or emissive glow is added. All source textures are opaque 32x32 PNGs embedded
in the native project. The surface treatment is still deliberately sparse;
these checks do not establish finished production texturing or art quality.

## Geometry and scope

- 38 cubes and 151 declared faces; machine bounds remain within [0,16].
- Continuous lower enclosure, compressed upper cell stack, tie rods, internal
  water-loop bars, DC collectors and four simplified horizontal cast bosses.
- Each boss retains the five-piece R3 design. The enclosure backs the recess.
- Repainting was checked against the live project before/after: elements
  were identical. A separate small surface fix then moved the rear collector's
  top and rear surfaces outward by 0.125 units to avoid coplanar overlap.
- Original blue-palette artifacts are retained under `blue-palette-R0/`.
- No registry, recipe, capability, collision or production resource changed.
- Top and bottom FE capabilities still exist in owning game code, but are not
  represented by dedicated ports in this study. Four-side visuals are not a
  claim of six-side completion. Internal water pipes are not new gas outputs.

## Native editor artifacts

Generator: `scripts/build-whole-electrolyzer-blockbench-study.py`.
Project creation, material painting, cube/UV operations, fixture import and
captures were performed through the live Blockbench MCP. Native Java codec
export uses `1.9.0`, the legacy Java model mode covering Minecraft 1.20.1.

Directory: `tmp/conduit-client-audit/electrolyzer-whole-bb-r1/`.

- `bare.bbmodel`: neutral whole-machine study.
- `water_electrolyzer.java.json`: codec export, not installed game data.
- `connected.bbmodel`: four-side editor cable fixture in free-model format.
- `bare-*.png`, `connected-*.png`: native 1200x1000 editor captures.
- `bare-report.json`, `connected-report.json`: geometry and limitations.
- `fixture-sources.json`: imported cable source paths, placements and hashes.
- `mcp-actions.jsonl`: actual tool invocation audit without image payloads.

The fixture uses existing copper network body meshes and the separate R3 boot
draft. It is not an in-game screenshot or a working FE-network verification.
Camera framing targets the actual scene center [0,8,0], accounting for the
native model parent's [-8,0,-8] translation.

## Verification

`python -B scripts/tests/test_whole_electrolyzer_study.py`: exit 0, six tests.

Checks cover source/native/export geometry parity, bounded coordinates, legacy
codec mode, resolved texture references, opaque 32x32 embedded textures, sampled
palette values, preservation of the prior geometry except the documented rear
contact fix, fixture source hashes, explicit missing vertical-port visuals,
capture framing, closed lower front alpha, ASCII source and Python syntax.
These are local artifact checks and require the generated study directory.

The neutral bare front-quarter, bare rear-quarter and connected front-quarter
captures were viewed. Visual inspection found the intended gray/silver hierarchy
and an unobscured copper rear contact. This does not prove all-angle game quality.

`runData`, `build` and `runClient` were not run for this editor-only change.
Production integration still needs DataGen texture-path wiring, facing and
inventory verification, lighting/seam checks and an explicit decision on the
unrepresented vertical capability faces. No commit or push was performed.

## Subsequent real-client follow-up

The user subsequently requested in-game verification. See
`WATER_ELECTROLYZER_CLIENT_CHECK_2026-12-09.md` for actual screenshots,
nominal FE delivery, six connection detections, four facings, inventory checks
and the remaining vertical-port, selection-outline and GUI defects. The
editor-only verification above is historical, not the latest test boundary.

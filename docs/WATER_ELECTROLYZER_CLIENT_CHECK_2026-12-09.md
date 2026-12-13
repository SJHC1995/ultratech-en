# Whole Water Electrolyzer - Real-client Check

Date: 2026-12-09

## Scope

Follow-up to `WATER_ELECTROLYZER_WHOLE_BLOCKBENCH_STUDY.md`, requested by the
user after the neutral-palette preview. This is an actual Minecraft client
check with visual inspection of captured frames, not another editor render.
It is not full gameplay or release acceptance.

Environment check passed: Minecraft 1.20.1, Forge 47.4.4, Java 17.0.20,
Parchment 2023.06.26-1.20.1. Working checkout: `C:/ultratech-en`.

## Isolation and reproducible inputs

- Game directory: `tmp/conduit-client-audit/game`.
- Save selected through the game UI: `Copper-Cable-Visual-Audit`.
- New bay: machine at [70,64,14], creative FE source at [66,64,14].
- Dedicated pack: `resourcepacks/electrolyzer-whole-r1` in that game directory.
- Original options copied to `electrolyzer-whole-bb-r1/options-before-whole-study.txt`.
- The dedicated pack has higher priority than the earlier copper study pack.
- All 38 native exported cubes and 11 embedded PNGs are preserved exactly.
- Six experimental cable boot rotations preserve source faces and transform
  both positions and normals. They override opt-in study endpoints only.
- Production Java/resources, recipes, registries and collision were not edited.

Preparation: `scripts/prepare-whole-electrolyzer-client-study.py`.
In-world fixture/capture: `scripts/capture-whole-electrolyzer-client-study.py`.
The local MC Pilot listener for this launch was 127.0.0.1:25560, not the helper's
historical 25564 default. Set `MCT_CLIENT_WS_PORT=25560` for this session.

## Evidence

Under `tmp/conduit-client-audit/electrolyzer-whole-bb-r1/`:

- `build-verification.log`: successful Gradle build.
- `client-verification.log`: actual Forge client launch and model baking.
- `client-pack-manifest.json`: staged resource hashes and source identity.
- `client/*-evidence.json`: observed block states, positions and measurements.
- `client/capture-manifest.json`: hashes of 22 native 1920x1080 screenshots.
- `client/connected-clean-close.png`: close in-game view, not composited.
- `client/machine-menu.png`: separately identified GUI problem.
- `client/inventory-item-tooltip.png`: actual creative inventory icon/tooltip.

The log reports 151 general quads for each of the four machine-facing models,
with native AO enabled. `ELECTROLYZER_PILOT_READY wrapped=0` confirms the older
OBJ-specific machine lighting wrapper did not replace the new cube model.
This does not measure draw-call cost or establish a performance budget.

## Results and limitations

| Check | Observed result | Judgment |
| --- | --- | --- |
| Bare front/quarter views | Gray enclosure, silver stack and copper accent appear in game; no missing-texture checkerboard seen. | Sampled visual smoke pass. |
| Horizontal cable connections | Four real conduit neighbors rendered against the cast bosses; sampled close/rear views show no obvious sky-through socket gap. | Horizontal study looks viable; not an all-angle proof. |
| FE delivery | Server block-data query changed from 0 to 59392 FE after connecting the creative source. | Nominal actual delivery passed. |
| Four facings | Client block states observed as north/east/south/west; model and front-display orientation change with them. | Rotation smoke pass, not four real hand-placement tests. |
| Six connection directions | Neighbor conduit properties point toward the machine on all six sides. | Connection detection passed; not six separate powered-transfer tests. |
| Vertical appearance | Top cable lands on the stack without a dedicated machine socket; underside likewise lacks a designed interface. | Incomplete visual contract; not release-ready. |
| Direct opaque side neighbor | Temporarily replaced the east test conduit with concrete; sampled front shell remained closed. Test conduit tier and machine-facing link restored afterward. | Limited adjacency smoke pass. |
| Night | Captured without added worklights and with two temporary floor sea lanterns. Dark body and tiny display have limited low-light separation. | Readability remains an art issue. No fullbright/emissive workaround used. |
| Creative item | Actual held item ID is `ultratech:water_electrolyzer`; icon and tooltip render, with no missing-texture checkerboard. | Inventory smoke pass. |
| Machine interaction | Actual `IndustrialProcessMachineScreen`, title Water Electrolyzer, 42 menu slots opened. | Interaction opens, but GUI visual acceptance fails. |
| Selection outline | Existing full-block outline still encloses the inset machine geometry. | Shape/model mismatch remains; collision was not changed or physically certified. |

The GUI frame visibly places the Inventory label through the machine-meter
area, and the background does not clearly present the full inventory layout.
The existing screen uses inventoryLabelY=72 while the output-fluid meter is
at y=75. The new resource pack contains no GUI overrides. Record this as a
separate screen/layout defect, not a successful UI check or a demonstrated
side effect of the new machine mesh. Do not expand a palette-only change into
a silent rewrite of every screen sharing `BaseMachineScreen`.

The metal still uses sparse flat-color surface treatment. The game does not
reproduce studio specular lighting, and these screenshots do not justify a
claim of superiority to Mekanism. Keep the user-approved overall form.

## Corrected test coverage and tooling caveats

The first opaque-neighbor attempt used [71,65,14], diagonally above the
machine. Its raw `opaque-neighbor.png` is retained but is not evidence for
direct side adjacency. `adjacency-correction-evidence.json` and
`opaque-side-neighbor.png` record the corrected [71,64,14] test and restore.
The capture script now uses the correct coordinate.

Initial captures retain HUD/selection overlays. Later rotation/night/close
captures hide HUD using the game's F1 action. No image was retouched to remove
an artifact. Native screenshot files are 1920x1080 even where bridge response
metadata reports the 960x540 logical GUI size.

The optional automation mod logs a missing Mixin minVersion diagnostic.
It did not prevent entry, model baking or the recorded interactions. No new
study-model missing-texture/load error was found in the inspected log.
Some Escape automation and a `save-all flush` command attempt were unreliable
or unsupported; they are not counted as passes or proof of world persistence.

## Executed checks

1. Skill environment checker: exit 0.
2. Pack preparation: exit 0.
3. `gradlew.bat build --offline --no-daemon --console plain`: exit 0, 41 seconds.
4. `gradlew.bat runClient -Dultratech.clientRunDir=tmp/conduit-client-audit/game
   -Dultratech.clientAutomation=true -Dultratech.copperNetworkStudy=true
   --offline --no-daemon --console plain`: entered the actual test world;
   exited with code 0 after verification and graceful client-window closure.
5. Five capture phases: exit 0; nominal FE, rotations and links asserted.
6. Corrected direct-adjacency capture: exit 0 after a paused-world failed
   attempt; restored cable/link verified rather than treating dispatch as proof.
7. `python -B scripts/tests/test_whole_electrolyzer_study.py`: exit 0, nine tests.

No `runData` was needed for this isolated pack: no production DataGen source
or generated production data changed. A future production integration must
still run the normal DataGen/build/client gates.

## Next closure work

1. Finish top/bottom visual interfaces without changing existing capability
   directions or the accepted whole-machine silhouette.
2. Choose intentional selection/collision bounds and verify reach/interaction.
3. Repair the machine GUI layout as a separate bounded change, with inventory,
   meter, slot, tooltip and scaling checks for affected screen consumers.
4. Improve restrained material/readability details without rebuilding the form.
5. Only then consider production DataGen wiring and broader gameplay regression.

No commit, push or publication was performed.

## Cleanup

Only the verified owned development client process was asked to close, through
its native window close request (not a forced process kill). The integrated
server save/shutdown log and successful Gradle exit were checked afterward.
The loopback automation listener is closed. Test-world assets and evidence
remain in the isolated audit directory; no ordinary game installation changed.

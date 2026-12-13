# Water Electrolyzer GUI R2

Date: 2026-12-09

## Scope and review interpretation

This is a refinement of one real Forge screen, not an HTML concept and not a
global GUI migration. The external review correctly identified the weak flow
hierarchy, low-level fluid visibility, ambiguous energy/progress color, and
misaligned lower inventory. Its measurements were approximate and its API
suggestions were explicitly unverified. They were checked against this checkout
before implementation. No Mekanism code or assets are copied.

The panel is now 176 x 222 logical pixels. Three input and three output item
buffers keep their original indices. Player inventory spacing is conventional.
The canonical recipe, tanks, energy processing and automation behavior do not
change. Existing R1 live server synchronization is preserved.

## Implementation

- `WaterElectrolyzerLayout`: shared dimensions, slot coordinates and gauge floor.
- `ModElectrolyzerGuiTextureProvider`: a dedicated original 256 x 256 atlas,
  generated through DataGen. Panel, well and instrument frames use three levels.
  Widget windows are transparent. No text is baked into the texture.
- `WaterElectrolyzerScreen`: live Forge fluid sprites/tints, consistent ticks,
  H2O/H2/O2 captions, a segmented amber FE meter, two electrodes in a teal
  progress cell, input pipe and a one-to-two output manifold.
- Status uses a short word plus a distinct shape. Running-only bubbles and
  pipe dashes are cosmetic; they do not report measured throughput.
- Aggregate blocked status hatches the whole output manifold. It does not
  claim to diagnose a particular output tank.
- Exact tank quantities, capacities, nominal FE/t, processing time and recipe
  details are tooltips. Shared output reserves and the 2 px visibility floor
  are disclosed explicitly.
- English display strings are generated through `ModLanguageProvider`.

The external proposal needed two small corrections: ten 3 px segments plus
nine 1 px gaps span 39 px, not 40; the renderer uses ten 4 px pitches. Also,
full `mB` captions overlap under product gauges only 26 px apart. Main-view
quantities are compact neutral numbers constrained to 22 px; hover retains
exact values and units. The existing global font is deliberately not replaced.

## Verification procedure

Use Java 17 for every Gradle invocation. The shell's default Java is 21 and
correctly fails the environment gate; it is not used for this build.

1. Run the installed Forge environment checker with this checkout as root.
2. Run `runData --offline --no-daemon --console plain` to generate the atlas and
   all updated language entries.
3. Run a separate `build runClient` invocation so newly generated resources are
   actually merged before client startup.
4. Use only `tmp/conduit-client-audit/game`, its owned disposable save and test
   machine at [82,64,14]. Never write to an ordinary player save.
5. Capture four actual machine states at GUI scales 2, 3 and 4. Gas in the
   running case must be produced by the server recipe. Blocked storage and
   missing input/FE are controlled server fixture setup, not fake UI counters.
6. Repeat signed-wire/slot contract tests and the unchanged primitive-kiln
   menu test in the integrated server.

`ElectrolyzerGuiClientStudy` is an opt-in development-only scale/real-font
measurement command. It is guarded by the existing study property and excluded
from release jars with the other `gametest` classes. The capture script refuses
to overwrite prior evidence. The original dev GameTest structure must be staged
and byte-identical before tests; do not repeat the R1 missing-fixture crash.

## Evidence and limitations

Current evidence directory: `tmp/electrolyzer-gui-r2/`.

- Static check passed: touched Java files are ASCII, atlas is 256 x 256, window
  pixels are transparent and the panel is opaque.
- Final DataGen passed, exit 0, in 3m 45s. Its log is `datagen-final.log`.
- `build` completed (including `reobfJar` and `check`) before the persistent
  `runClient` task. The combined invocation is still running deliberately, so
  no process exit code is claimed for that invocation. Log: `client.log`.
- Release-jar inspection passed: the new screen, atlas and current English
  strings are packaged; all development GameTest/study classes are excluded.
- `capture-electrolyzer-gui-r2.py --disposable-world-confirmed` exited 0.
  `capture.log` and `captures/` retain 12 real state screenshots across GUI
  scales 2, 3 and 4, plus their real screen metadata and tooltips.
- All 12 panel captures were visually inspected. Short status, formula and
  amount captions do not overlap at those scales. Native tooltips were also
  inspected, including wrapped recipe text at scale 4.
- Real-font measurements: H2O 19 px, H2/O2 13 px, three-digit amounts 16 px,
  60k 16 px and 150 FE/t 36 px. Short states range from 36 to 43 px.
- Actual server processing recorded 2500 mB water, 330 mB hydrogen and
  165 mB oxygen after starting with 3000 mB water and empty outputs. These
  product values were not seeded for the running evidence.
- `signedwirewordsandslots` passed in 127 ms, including the revised slot
  coordinates and zero/nonempty gauge-floor boundaries.
- `otherprocessmenukeepscontract` passed in 58 ms, preserving the primitive
  kiln's 15-word synchronization and existing coordinates.
- Native mouse clicks moved the hotbar item into the input buffer, verified
  output-slot insertion rejection, and restored the same item. Evidence:
  `captures/native-slot-clicks.json`. This used actual displayed hitboxes,
  not a direct simulated container transfer.
- `captures/verified-running.png` is the full native screenshot. Its
  `verified-running-panel.png` companion is a crop only, with no resizing or
  redrawing. The manual follow-up initially used a relative screenshot path;
  MC Pilot saved that image under the disposable game directory. The unchanged
  original was copied into the common evidence directory after this was
  detected. Original paths remain recorded in `scene-protocol.jsonl`.

The client is left open on this screen at scale 3. Its real input tanks were
replenished after the final evidence capture so the user has time to inspect
processing. That supply is finite: eventual no-input or output-blocked status
is expected, not an animation failure. The original four-side cable art scene
and ordinary player saves were not repurposed.

No output-specific blocking reasons, side configuration, dumping, upgrades,
measured live draw rate, or history controls are added. Those need backend work.
Multiplayer, arbitrary datapack recipe variants and visual approval by the user
remain separate acceptance surfaces. No global font or other screen family is
changed, and no commit or publication is performed.

The subsequent backend/transport closure and actual external-pipeline ledgers
are documented in [Water Electrolyzer automation](WATER_ELECTROLYZER_AUTOMATION.md).

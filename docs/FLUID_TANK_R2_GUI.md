# Basic fluid tank R2 GUI

## Scope and unchanged contracts

Only the Basic sample receives this revision. Other tier screens, the 18-word
menu protocol, tier capacities, stored fluids, recipes and block geometry remain
unchanged. All 36 real player slots keep their R1 indices and coordinates.
There is no facing property, no reverse-cycle GUI packet, no new simulation and
no change to the server's six face-button IDs.

## Reading surface

The main screen stays 176x174. The name has 127 logical pixels, with rows at
y=24, 36 and 47. Amount shares its row with the state; capacity uses `of ...`
and shares its row with percentage. Empty content is `No fluid`, separate from
the `Empty` state. IN and OUT share one y=63 row, with two 40x6 bars at y=64.
Labels have measured horizontal padding rather than touching their bars.
Inventory label y=80; slots y=92/110/128 and hotbar y=150 are unchanged.

## Left configuration surface

`FluidTankGuiLayout` owns the coordinate contract. The closed tab is 22x22 at
(-22,8). The open panel is 72x110 at (-72,8). Six 18x18 face controls use a
north-up world compass, not machine-relative front/back. Their original menu IDs
remain D=0, U=1, N=2, S=3, W=4, E=5. Tab order is entry, N, U, W, E, S, D.

The tab's six-cell colored summary reads live server-synchronized modes. The
open map adds direction letters, axis-aware arrows/X glyphs and a focused/hovered
face caption with world axis and mode text. Color is not the only mode cue.
Closed controls are hidden, inactive and unfocused. Open state is remembered only
in client memory, never world/player saved data. Extremely narrow windows with
less than 72 logical pixels on the left cannot open the panel; no off-screen
interactive controls are knowingly exposed.

## Safety and compatibility

`hasClickedOutside` owns the entire visible panel rectangle, including gaps,
header, captions and center icon; the hidden panel does not capture outside
clicks. This avoids treating panel-gap clicks as the container's -999 drop slot.
The JEI plugin supplies dynamic extra areas for the closed tab or open panel,
so ingredient/bookmark layouts can avoid it. JEI itself remains optional.

Clicks send existing menu-button IDs. Modes are never predicted locally; live
buttons, captions and summary use synchronized server state. Cross-client
concurrent updates still require a two-player runtime check; a one-client
demonstration must not be reported as multiplayer validation.

## Validation evidence

Use `tmp/fluid-tank-r2/` for logs, native captures at GUI scales 2/3/4, four-mode
glyph captures, keyboard checks and carried-stack click checks. The development
snapshot helper records open state, active/visible face count, focus, carried
stack and JEI extra areas, and is excluded from release jars.

GameTests in `FluidTankR2GameTests` cover visible versus hidden external areas,
all six original IDs, non-overlapping targets and ordinary minimum logical
window bounds. They do not replace native mouse/release, font, tooltip, JEI or
multiplayer tests. Do not roll the sample to all tiers before visual review.

## Executed validation (2026-12-11)

All commands ran with Microsoft Java 17.0.20 and the existing pinned Forge
configuration. Logs and unretouched native framebuffer captures are in
`tmp/fluid-tank-r2/`. Files ending in `-detail.png` are crops only, not mockups.

| Command | Exit | Evidence |
| --- | --- | --- |
| `gradlew runData --offline --no-daemon --console plain` | 0 | `datagen.log`, 1m 22s |
| `gradlew build --offline --no-daemon --console plain` | 0 | `build.log`, 4m 43s |
| `gradlew runClient -Dultratech.clientRunDir=tmp/conduit-client-audit/game -Dultratech.clientAutomation=true -Dultratech.copperNetworkStudy=true --offline --no-daemon --console plain` | 0 | `client.log`, 7m 18s; normal save and shutdown |

The isolated `Copper-Cable-Visual-Audit` save was used, not a normal player save.
Six native GameTests passed. Exact `/test run` names and measured completion
times, also recorded in `gametests-chat.json`:

- `r2panelgapsareinsideonlywhilevisible`: 499 ms.
- `r2compassretainsallsixserverids`: 44 ms.
- `r2panelfitsnormalminimumlogicalwindow`: 45 ms.
- `alltierssurvivesignedmenuwire`: 81 ms.
- `cubeshapehasrealrecessesandsixflushseats`: 42 ms.
- `gaugeneverreportsfalsefull`: 43 ms.

### Native UI and inventory evidence

- `native-half-open-scale2/3/4.png`: 1920x1080 framebuffer, logical sizes
  960x540, 640x360 and 480x270. No off-screen panel, clipped slots or overlapping
  IN/OUT labels were observed. The fluid amount was 8,000/16,000 mB with a
  26-pixel gauge in all three captures.
- `native-empty-open-scale3.png`: `No fluid`, `Empty`, 0%, zero gauge pixels.
- `native-full-open-scale3.png`: 16,000 mB, `Full`, 100%, 52 gauge pixels.
- `native-half-closed-scale3.png`: closed tab with the full-width reading well.
- `native-mode-disabled/input/output/both.png` and matching JSON: four actual
  server-acknowledged North modes. Filenames were assigned from the observed
  mode values, not an assumed cycle. The unchanged server cycle observed from
  Both was Input, Output, Disabled, Both. Small `-glyph.png` files are native
  crops of the selected tile; no redraw or recoloring was applied.
- Keyboard Tab selected `Sides` while closed; Enter opened the panel; the next
  Tab selected `North (-Z)`; Enter cycled only North's synchronized mode.
  Closing returned focus to `Sides`, with zero visible/active face controls.
  Open snapshots showed six visible/active faces.
- Real mouse press/release safety check: seven newly supplied test cobblestone
  items were picked up from an initially empty hotbar slot. Clicking panel
  blank space, closing the tab and reopening it all retained exactly seven
  cobblestone on the cursor. `carried-before-gap.json`, `carried-after-gap.json`,
  `carried-tab-closed.json`, and `carried-tab-open.json` record this. Returning
  the stack produced a zero-item cursor (`carried-returned.json`). Only those
  test items were then removed, restoring the originally empty slot.
- Native font widths were IN=10, OUT=20, `262,143,999 mB`=70,
  `of 262,144,000 mB`=81, Draining=38 and 100%=25 logical pixels. Thus the
  largest tested amount plus state and 6-pixel gap uses 114/127 pixels;
  capacity plus percentage and gap uses 112/127. The line height was 9.
- Dynamic JEI exclusion rectangles were 22x22 closed and 72x110 open. JEI
  initialized successfully with the new handler, and its visible right-hand
  ingredient list did not overlap either surface in the scale captures.

GUI scale and fullscreen/resource-pack settings were restored to their
pre-test values after normal shutdown. Test-created items were removed and the
fixture tank was restored to its original full amount and six Both modes.

### Remaining checks and deliberate limits

- No two-player concurrent side update test has been run.
- A populated left-hand JEI bookmark list has not been exercised; the dynamic
  extra-area integration is present, but that is not equivalent to testing
  every bookmark layout or another overlay mod.
- Long custom fluid names use the measured clipping and full tooltip path;
  arbitrary resource-pack fonts and all custom names have not been sampled.
- Other seven tier screens deliberately retain R1. This is a Basic-only visual
  sample, not a completed all-tier rollout or an approval of its final art.

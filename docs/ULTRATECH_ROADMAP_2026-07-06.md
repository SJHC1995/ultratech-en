# UltraTech 2026-07-06 Development planning and acceptance records

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


## Todays target

- Redraw the Sterling engine sticker to fit the Sterling engine ' s principles and maintain the UltraTech industry style.
- Generates a more refined logo for UltraTech and accesss the top display of the Forge Mode page.
- Generates a poster-like promotional map and updates the Gite Pages front page `docs/index.html`.
- Continue the steam power chain to express clarity: boiler-made steam, engine-out SU.

## Completed

### Stelling engine sticker

- Document: `src/main/resources/assets/ultratech/textures/block/stirling_engine.png`
- Resolution: 64x64
- Visual structure:
  - Red copper hot caps and fire cases.
  - Blue and white cold-and-scattered fins.
  - Central back to thermal tubes and the heat channel.
  - Pistols, Curves and wheels.
  - Dark steel racks, Rivet, Metrics and base.

### Steam engine hierarchy expression

- Original `steam_turbine` Explicitly L3 Steam turbines.
- L1/L2 The engine is no longer passing through active/idle Two sets of distinctly different and relevant maps to switch the appearance.
- The working state retains only the running particles and light fire and avoids the stairwell jump.

### UltraTech Branding resources

- Add Module logo:
  - `src/main/resources/ultratech_logo.png`
  - `docs/assets/ultratech_logo.png`
- Configured in `src/main/resources/META-INF/mods.toml`:
  - `logoFile="ultratech_logo.png"`

### Posters

- Add Base Generation:
  - `docs/assets/ultratech_promo_base.png`
- Add Final Poster:
  - `docs/assets/ultratech_promo.png`
- Poster style: Deep Space Industrial Base, Vapour Machine, SU Power Chain, Research Terminal, Launch Tower, Orbit Satellite and Vision Planet.
- The file and logo are superseded locally to avoid creating a misword, obscurity or wrong branding.

### Blog Planning Page

- Rewrite `docs/index.html` For the clean UTF-8.
- Use of posters as the first screen background on the first page, Top Presentation UltraTech logo.
- Synchronize today's development of records, visual results, next steps and validation orders.

## Current focus on acceptance and inspection

| Priority | Item | Acceptance and inspection standards |
|---|---|---|
| P0 | Module Details Page logo | `runClient` opens the mod details after UltraTech logo appears at the top and does not press text |
| P0 | Sterling Tide | The heat, cold, back-pipe, wheel features are visible when you create the bar and you put it. |
| P0 | Steam power chain | The boiler only produces steam, The engines out SU |
| P1 | Sterling Mechanism | Follow-up access temperature differential, flying wheel inertia and real SU output curve |
| P1 | TOP/JEI | Follow-up to complete steam, temperature, pressure, maintenance, SU output tips |

## Follow-up plan

1. Enter Game Check Module Details Page logo Percentage.
2. Go to the game and check the Stellin engine with the L3 steam engine sticker.
3. The low pressure boiler - L1 - SU Pipe
4. The high-pressure boiler - L2 motor - SU pipe.
5. To make the real temperature differential logic for the Sterling engine.
6. TOP/JEI status statement for steam chain machines.

## Authentication Command

```powershell
.\gradlew.bat runData
.\gradlew.bat build
.\gradlew.bat runClient
```

# UltraTech 2026-07-04 Development planning and acceptance records

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


This is a document 2026-07-04 The space that was proposed that day, Research, Compute, Star Chart, Probe, Relays, Mining robots and GUI - Im not asking you to. The baseline for the project is Forge 1.20.1, Forge 47.4.4, Modid `ultratech`, and package path `com.halfsword.ultratech`.

## Todays target

The goal today is not to continue to pile new blocks, but to put the closed loops that are already being laid on the system:

- The probe explores the stars first, Confirm coordinates and status.
- Relay station to resume communications; When signalless, the detector operates silently and recovers and supplements historical records.
- The space navigator can only write the coordinates of the star already detected.
- The Advanced Star Map is designed to target the star, the coordinates of the Earth are available at the plant and other stars must be detected first.
- Space dimensions carry long-range operational drawings, self-propelled after take-off, and land at the altitude of the counterpart star upon arrival.
- Mining robots, ground-based transit stations, orbital transit stations and space minerals transit stations form virtual resource links.
- Research terminals and algorithm networks are responsible for long-term progress pressures, and players see "demand calculus, network requests, actual writing, computing caches" and do not show internal percentages of reference.

## Todays restoration

### Logical calculation of terminal output links

- Logo calculation of terminal service end-to-end writing logic to read `visibleBroadcastComputeRequest()`, And broadcast terminals GUI The network request to display the same source.
- `Actual Write` Write player binding algorithm caches for random stabilization areas requested by the network, Range is the requested value 0.94 Present 0.99 Double.
- `Actual Write` No longer subject to a small base output block of the processor, Processor output used to determine only the availability of chips and to calculate the durable consumption ratio.
- The processor and the memory chip are cumulatively worn instead of being overdrive to avoid being overdrive at the highest output.

### Logical calculation terminal GUI

- Re-formatted left-hand energy zone: energy text, current value, capacity value, energy bar space.
- `Actual Write` Move text above the writing bar, Writing a bar no longer presses text.
- The bottom gray block is only shown in the rows "demand" and "request", avoiding crowding in with the progress bar.
- Replace the right monitor text with " actually written " and no longer uses the vague output/supply.

### Planning Document and Gitee Pages

- Rewrite today's plan Markdown for clean UTF - 8.
- Rewrite `docs/index.html` Develop log pages for blog.
- The document clearly distinguishes between fixed, ongoing, pending, P0 risks.

## Current system compact

### Numerical Network

1. Operational terminals such as research terminals, space terminals and mining terminals initiate demand from players to bind their calculus networks.
2. Compute the radio terminal aggregation request and generate the network request value.
3. The reasoning calculates the terminal consumption of FE and the long duration of the chip, and writes the algorithm into the player's binding cache.
4. GUI Show only data that the player understands:
   - `Demand is a force`
   - `Network Request`
   - `Actual Write`
   - `Calculator Cache`
5. Not on the face of the game `100%`, `120%` Waiting for internal redundancy text.

### Space exploration

1. The probe explores automatically in the order of the star, and the advanced detector skips the probe.
2. The Moon, Mars, requires a 1 class detector and 1 class relay.
3. Mercury requires a 2 class heat-resistant detector and 2 class relay.
4. Venus, The Goliath needs it 3 Level-I detector and 3 Level Relay.
5. The 4 class detector and 4 class relay are required for the SOS superstar.
6. Virtual upgrades are prohibited at repeater stations and only new and more advanced sites can be launched.
7. The monitoring terminal should have a dynamic overview page, which should then be converted to the planetary pages;Switching is based on a relay platform on the target planet.

### Navigation and landing

1. Well take off and go into space.
2. The voyage is self-propelled, Players dont need to fly.
3. Show target planets when approaching; Show Earth paste on return.
4. Create mode speeds of navigation 5 Light Speed.
5. The Moon, Mars, Mercury landing point is `Y=400`.
6. Venus drops to `Y=500`.
7. The navigational accuracy shows two decimal places.

### Mining and transit

1. Mining robots are virtual threads that the player binds.
2. Mining robots split solids, Liquid, Gases three.
3. Different star environments require different levels of robots.
4. Planet Earth station consolidates local collections.
5. The planets orbiting station is responsible for the orbital trans-shipment.
6. The higher the level of the intermediate-range space minerals transit station,, The bigger the sip.
7. The Earth is the final space mineral transit station, and the size determines the final return speed limit.
8. Collecting terminals display virtual solid, liquid, gaseous resource values;Real mineral conversion is handled by a separate machine.

## Completed

| Modules | Completed |
| --- | --- |
| Logical calculation terminal | Rehabilitation"The interface is requested but actually written 0"Data source error, Adjusting Writing Area GUI Gap |
| Mining robotics acquisition surveillance terminal | Remove Player Object Bar, use advanced star chart for the overview, and real slider for right-hand information |
| Space Industrial Terminal | Launch/surveillance/deployment terminal removal column, additional site, ingestion, virtual resource information |
| Create instrument deployment/Remove Items | Support the deployment or deletion of single-planet/one-planet-wide detection, relay, mining instrument data |
| Ceres | Accessed dimensions, squares, resource closure, outposts and drilling rig base |
| Vesta | Enabled dimensions, hard-coded detectors/relay speed arrays, squares and resource base |
| Localize | (b) Repair of selected space suits, detectors, repeater, terminal values;We still need to scan the whole thing |

## P0 To-do

| Priority | Matters | Acceptance and inspection standards |
| --- | --- | --- |
| P0 | Research terminal real-start calculus request | Click on the study to generate demand, broadcast terminal to show requests, reasoning terminal to write to research progress |
| P0 | Probe/Relay Endurance | Close and reopen the post-world detectors, relays, coordinates, event records. |
| P0 | Detector multi-range | The same player can have multiple probe threads at the same time, and the watch terminal can switch view |
| P0 | The coordinates of the navigator write limit | The undetected planet cannot write the map coordinates, And give a hint |
| P0 | Rocket entity | Placeable, rideable, spoilable, paste-free game |
| P0 | Mars/Mercurys landscape is isolated from minerals | Mars, Mercury, no more blanks, minerals don't mix with other planets. |
| P0 | GUI Overlap Scan | Research, broadcasting, reasoning, detectors, surveillance, mining and transit terminal text unbridled, non-crossing |

## P1 - Im gonna grind it

- Research terminals continue to grind on complex technological profiles, filling in the research buttons, searching, right-hand details, nodal connections, lock-in, researchable.
- The detector monitors the terminal dynamic overview page, and the planetary slider must be able to drag.
- Watch terminal right text without indentation squeezes.
- Star chart cover only maintains the box cursor and does not use the cross cursor.
- Planets and satellites hover Add selected effects.
- The monitoring terminal maps the repeater station and shows only the actual relay.
- The `zh_cn.json` is a full-scale cleanup of missing keys, miscodes and English-language residues.

## P2 Fine arts and resources

- * Complete and graded the complete maps of the detectors, repeater stations and space suits at all levels.
- The rocket and the starcar reference Ad Astra interactive structure, but with UltraTech, draw self-drawing and own name.
- New terminal block patches continue to be used for top/floor/four-side differences, and colour-synchronized studies of the algorithm system.
- The Advanced Star Chart continues to use the user-specified old diagram, and the zooming is clear and not overstretched.

## Verify Record

This round is to be carried out:

```powershell
Get-Content -Raw -Encoding utf8 src/main/resources/assets/ultratech/lang/zh_cn.json | ConvertFrom-Json | Out-Null
Get-Content -Raw -Encoding utf8 src/main/resources/assets/ultratech/lang/en_us.json | ConvertFrom-Json | Out-Null
.\gradlew.bat build
```

This user does not request to start the client; If next run-time GUI/Entity acceptance and inspection, Start `runClient` must first execute completely `.\gradlew.bat build`.

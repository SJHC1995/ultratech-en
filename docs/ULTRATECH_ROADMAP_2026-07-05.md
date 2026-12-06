# UltraTech 2026-07-05 Space, Planning records for the computation and assembly systems

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


This is a document 2026-07-05 The day around the space system, Star Chart, Moon sky, Multi-environmental assembly smart deployment robot cluster, Space compute station, Probe/Relay assembly terminal, JEI Formula, GUI Layout, Content proposed and processed by localization and building stability. Its also on the next game acceptance list.

## Core objectives for today

- Space and astrograph experience continues to converge "playable, understandable, credible": automatic navigation, target bodies, return-of-air maps, planet locking and pre-detection are subject to consistent rules.
- The system is uniform"Network Cache / Compute / Actual Write"Semantics, Not normal GUI Its exposed 120% Such crosswords.
- The new assembly system must be a real consumption: the backpack material, the terminal FE, and the player binding the network caches are verified by the service end before the output package is produced.
- Multi-environmentally assembled smartly deploy robotic cluster surveillance terminals continue to be grinded by reference maps: large canvas on the left, the first message block on the right highlights power and computation, sliders can be dragged and information does not press the border.
- Planning Markdown today to be updated in tandem with the Gite Pages front page as a tracking blog-like record.

## Completed today

### Packing terminals and packages

- Three types of assembly terminals have been added and are accessible: space computing station assembly terminals, planetary detectors assembly terminals, and repeat signal station assembly terminals.
- Install GUI using a stand-alone material list interface: the material icon is no longer rendering, the number is shown only in tooltip.
- Service-end assembly logic to transactional order:
  1. Read the corresponding grade formulation.
  2. Full simulation material consumption in backpack snapshot.
  3. Check in the assembly terminal FE Sufficient.
  4. Checks whether player binding network caches are sufficient; Well start the math request only when its too late.
  5. After all satisfaction, the network cache, terminal FE and materials are uniformly deducted and packaged or detector/relay products are issued.
- Fixing the problem of "width of the terminal and requesting power from the network": FE is now a direct reminder when it is insufficient and does not send the power request into the network.
- (a) The assembly terminal FE energy is exposed through the Forge energy and BigEnergy capabilities and is permanently preserved;External charge-making leads to FE changes, which will mark the change in the block entity.
- Install GUI by adding the "Terminal Power: Current / Demand" line to allow a direct view of whether electricity is actually available and whether it will be deducted.

### JEI & with Formula

- Space compute station, Planetary probe, Relay station three sets 7 Level assembly formula is plugged in JEI Classification.
- Planetary detectors and relay stations generate 7 class assembly recipe by list of materials.
- The missing assembly assembly assembly items, models, 64 x 64 stickers and language keys have been completed, including cable beams, seals, heaters, antennas, transceivers, solar wings, propellant tanks, etc.

### Chinese Keys and Display Rules

- Replace the word "network computing" with the word "network cache" in the space industry terminal.
- Replace "Current for power: %s/t" with "Calculated request: %s" for "System for power: %s" to avoid mis-symmetrical display of one-time assembly requirements as a tick value.
- Fixing new assembly terminals, JEI classification, cable beams, seals, heaters, etc., with a set of `????` Chinese key values.
- Repair assembly terminals FE Not enough hint key.

### Multi-environmental assembly robot cluster and surveillance terminals

- Add a new 7 class "Multi-environmentally assembled robotic cluster" article and gradually replace the old mono-robots presentation.
- Multi-environmental assembly smart deploy robotic cluster surveillance terminals use drag-and-roller bar to switch stars.
- The left side of the surveillance terminal is based on an advanced astrograph/stellar canvas, and the right side information block continues to be in close proximity by reference map: electricity, computing, machine population, materials, environment, communications, stages, operations and historical records.
- Only deployed/relayed platforms should display the corresponding surveillance content;The undeployed planet does not show pseudoimage, which is the focus of the subsequent game inspection.

### Space and Moon Sky

- The moon's dimension is connected to independent rendering, and no longer follows the main world celestial body.
- When the Moon returns and approaches it, the Moon icon no longer relies on missing patches to avoid purple and black pieces.
- The target star of the air-map, the one-way advance of the progress, preloading of the target near the space dimension, 16 x 16 block remains the focus of the subsequent grinding.

## Current focus on acceptance and inspection

| Priority | Item | Acceptance and inspection standards |
| --- | --- | --- |
| P0 | Install terminal service validation | (b) Unproduced, uncut FE when the backpack material is insufficient, and no request for calculation;FE Not produced when insufficient, No need for power; Network cache insufficient and material/FE initiated the algorithm request only when it is satisfied |
| P0 | Probe terminal FE Show | GUI Can not open message FE With the current formulation FE Demand |
| P0 | JEI assembly formula | Three sets of configurations can show the amount of material in JEI only in tooltip or recipe text, without pressurizing the material icon |
| P0 | Chinese Key Value | New assembly terminals, detectors/relays, component items, JEI classification no longer displays `????` or original keynames |
| P0 | Numerical Network | Merge 10 tick Request, Network cache to merge request times redundancy, Actual write-keeping 0.94 Present 0.99 Stable Float |
| P0 | Detector and relay | The searcher thread, repeater platform and silent logs after closing the game are not lost, supporting multiple detection threads for the same player |
| P0 | Navigational stations | Undetected Planet Bans Writing to Star Map Coordinates; ..is detected for writing, And show the correct star name |
| P0 | Navigation and landing | Auto-drive after entering space dimension, no relapsing, preloading of 16 x 16 block near target, landing Y coordinates according to target rules. |
| P1 | Rocket entity | Placed, rideable, broken, paste-set, unbreakable process |
| P1 | Mars/Mercury | Earth's actually being created, minerals are not a series of planets, and there's no problem of a moon mine going to Mars/Water. |

## Next priority round

1. Enter Game Validation Assembly Terminal: Empty backpack click assembly, None FE Click on the assembly, No material FE, Theres material. Theres material FE No Network Cache, Five paths with full capacity.
2. Continue grinding research terminals: the research buttons actually initiate calculus requests, and the progress of the research is driven by network caches and actual writing.
3. Continue grinding detectors/relays: durability, multi-line range, silent flights, re-entry of signals and re-entry.
4. Continue grinding space navigator: no planet is detected to be written off, and the high-end map locking coordinates require second confirmation at the service end.
5. Continue to grind the space shuttle operation drawings: the target star shows only one, progress is one-way, and automatic flight is calculated by the vehicle's velocity and distance from the star.
6. Continue to grind multiple environmental assembly surveillance terminals: plaque ratio, right-side position, map the rings of real sense, undeployed planets do not show animation.
7. Continue to repair rocket entities: ride, destroy, paste, create bars, break-down paths.
8. Review Mars/Messad generator to isolate from minerals to ensure that different planetary resources do not collude.

## Current round of authentication commands

```powershell
node -e "JSON.parse(require('fs').readFileSync('src/main/resources/assets/ultratech/lang/zh_cn.json','utf8')); JSON.parse(require('fs').readFileSync('src/main/resources/assets/ultratech/lang/en_us.json','utf8')); console.log('lang ok')"
.\gradlew.bat --% -Dnet.minecraftforge.gradle.check.certs=false build
```

Current round `build` Its passed. `runData` was not reruned because the current round did not change the datagen program;The following round continues to change the recipe generator or paste generator, which will require running `runData` and building.

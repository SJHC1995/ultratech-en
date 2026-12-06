# UltraTech 2026-07-07 Development planning and acceptance records

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


## Theme for the day

2026-07-07 The point is to put UltraTech Spaceline from"It works"Push to"Managable, Markable, Directly accepted"Phase of the project: Star Chart, Navigational stations, Probe/Relays, Create Mode Up, Outer Space Dimension, Io Dimensions, Wireless Energy Network, Deployment/Watch Terminal, Water truck/Windmill power-out axes, etc. were incorporated into the closed ring on the day.

## Completed

### Space Star Chart and Navigation

- The creation of the moded star map has supported the double-clicking of the planet icon to be transmitted directly to the planets that have been achieved and no longer into the airing motion drawing process.
- When the star map returns to the main world, the Earth coordinates use the main world birth point and avoid rewriting the high-level star chart Earth anchor point.
- The target of the map has been extended to the Moon, Mars, Mercury, Venus, Vale, Fusion, Saturn, Uranus, Neptune, Pluto and Io, among others, to the realization of the celestial bodies.
- The space vehicle navigational station continues to maintain the "undetected planet prohibited from writing coordinates".

### Star Chart Marker Terminal

- Add"Star Chart Marker Terminal"Planning Entry.
- Terminal is a single block, Right shot open GUI.
- GUI shows the current list of explored stars on the left side, and the marking details on the right side.
- Each explored target has a maximum of 3 textmarks and a maximum of 50 characters.
- Colour labels for red, blue, green, yellow, purple, white 6 are supported.
- Mark to save player persistent NBT, Keep the cross-dimensional.
- The tags are synchronized to the spacecraft navigational stellar interface, which is used to record on-site information such as the Rare Mines "Derelict" Base Plan.

### Probe, Relay and Watch Terminal

- The detector and signal relay stations follow the "launch new equipment" rule and are not being upgraded in a virtual manner.
- The detector level, signal relay level, and the space suit level remain independent of each other.
- The surveillance terminal shows that the planet of the non-deployed signal relay platform cannot open the details page by planetal switching.
- Planets that have been detected but have not stopped the probes, and the state of the components indicates that there is no detector on the current planet.
- Advanced detectors allow for the jump through already detected planets and continue to detect their own grade limits in sequence.

### Planets and Dimensions

- Venus, Vale, Fusion, Saturn, Uranus, Neptune, Pluto, Io's dimensions, resources, environmental threats and space system engagement have been integrated into the realization route.
- The Vale Star Explorer/ Relay Minimum Level has been adjusted to L3.
- Mercury requires a secondary heat-resistant detector and a secondary signal relay station.
- Mars, the Moon, only require a first-stage detector and a first-stage relay support.
- The generation of final minerals on the planet/inner nucleus, which should not occur, is prohibited.

### Multi-environmental assembly smart deployment robot cluster

- The name "robots" is unified as "mechanical people/robots clusters".
- Deployment terminal and monitoring terminal logical split: deployment terminal responsible for creating, editing, activation, suspending and cancelling plans;Watch Terminal Read-only Show-A-View.
- The plan is isolated from the target planet and data is permanently integrated into the player deployment data.
- The monitor canvas is empty when it is not deployed by default and only the assembly and assembly animation is played after the plan is started.
- Plan status is in line DRAFT, PENDING, ACTIVE, PAUSED, COMPLETED, CANCELLED.

### Wireless Energy Network

- Wireless energy network is re-engineered by a chain of request-> broadcast-> network input-to-receiving terminals.
- Harmonize output by cycle after request consolidation.
- The side maintenance network cache shows that percentages are not directly visible.
- The actual 0.94 is written to stabilize the floating between 0.99 areas by the requested value.
- The receiving terminal supports local FE cache, priority, waiting, Forge Energy output.

### Water truck, Windmills and power-outaxis

- The water and windmill power-out axis is clearly planned: the output axis must be a real power link point and the player should not be prevented from placing the output axis in the slot.
- Water truck is now in a position to reverse to the new version of the quadrant: Rendering Press 5x5, Decision by development 4x5, All fours are empty.
- Water tankers that destroy dynamic structures need to simultaneously clean up associated stairwells.
- Water truck flow drive rules continue to be applied"Instead, its offsetting, Same-Stand 10 SU, Bubble column is driven without superseding output"Acceptance and inspection.

### Documentation and Resources

- `docs/ULTRATECH_ROADMAP_2026-07-07.md` Created.
- `docs/index.html` Updated to 2026-07-07 Status Page.
- The most recent updates have been added: spacecraft modularization components, cross-galactic preset templates, ship-assembly assembly tables, spacecraft name terminals, spacecraft recovery ports, star chart marking terminals.
- Build status as: Pass.

## Current focus on acceptance and inspection

| Priority | Item | Acceptance and inspection standards |
|---|---|---|
| P0 | Star Chart Marker Terminal | The planet has been explored to add, save and empty 3 labels;Color correct; Its still there after we re-enter the world.  |
| P0 | Spacecraft navigator tag display | Displays the tags on the planet when it is selected, and does not show unexplored planet data. |
| P0 | Create star map straight up | Double click icon to target dimension; The coordinates of the Earth are the same as the birthplace of the Lord World.  |
| P0 | Chinese Key Value | `zh_cn.json` No Bad Code, No Missing Keys, No Output???"Class ranking error.  |
| P1 | Multi-environmental deployment terminals | Do not play animations without deployment; Started and pushed to real-time.  |
| P1 | Water truck/Windmill Output Axes | The output axis can be placed in design position, right-clicking and TOP point to the main structure, without " placing " . |
| P1 | Wireless Energy Network | Network Cache, Request, Actual write to uniform by 10 tick Merge rhythm display, Value is stable.  |

## Follow-up grinding plan

1. GUI for star chart tag terminals, service-end saver packages, creation bars, models, loot, labels and language closed loops.
2. Render player local tags in the spacecraft navigation table map interface.
3. Yeah `zh_cn.json` Do it for once JSON Parsing and Chaos Inspection.
4. Execute `.\gradlew.bat runData` to generate new terminal resources.
5. Execute `.\gradlew.bat build` to validate the compilation and resource closed loop.
6. GUI/ interactively related content is followed up with `runClient` live machine check.

## Scale Status

Were out of consumption today, Project advance normal.

## Authentication Command

```powershell
.\gradlew.bat runData
.\gradlew.bat build
.\gradlew.bat runClient
```

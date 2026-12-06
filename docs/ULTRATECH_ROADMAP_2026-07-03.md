# UltraTech 2026-07-03 Planning documents and receiving and inspection records

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


This document record 2026-07-03 This round UltraTech Actual realization status, User demand coverage, Next priority and acceptance calibration. The baseline for the project is Forge 1.20.1, Forge 47.4.4, Modid `ultratech`, and package path `com.halfsword.ultratech`.

## Today s Conclusion

The current round focuses on space exploration, detector signals, a network of algorithms, asterisk interaction, dimension entry processes and GUI grinding forage.The current focus conclusions are as follows::

- Deep space navigation has been moved from "in situ countdown" to service-end automatic propulsion, with a speed multiplier that affects both the timing of the voyage and the speed of physical movement.
- The creation mode speed is calculated at 5 velocity, and the Earth is estimated to be using a relative position to Mars, recently about 36 seconds, and as far as 264 seconds.
- The navigational process was adjusted to enter `ultratech:space` first, after long transition animations and then fall into target dimensions.
- The Moon, Mars, Mercury and Venus remain currently open targets, and Venus, Jupiter, Saturn, Uranus, Neptune and Pluto are registered dimensions but temporarily prohibited from entering.
- The launch sequence of the probes has been re-oriented to the Moon, Mars and Mercury, and will continue to the next explorable target when one is achieved.
- The detector and repeater state needs to be sustained to avoid loss after closing the game.
- The map uses old graphic resources to correct tag coordinates and add selected effects to the mouse-suspending planet and satellite.
- The space navigator must wait for the detector to confirm the coordinates of the target before it can be written into the corresponding map.
- Monitor terminal styles synchronized to the calculus research system, but the map layout was maintained and the green electrical circuit background was no longer used.
- The research terminal, the computational terminal, the probe three terminals still need to be fine-tuned, especially with regard to text spacing, progress bar position and arithmetical synchronization.

## Completed today

### Deep-air navigation

- Add space dimension `ultratech:space` as the intermediate transition dimension for all interplanetary navigation.
- After taking off, break through 1000 without entering the target dimension, it goes into space.
- Return to space dimension, And then back to the Lord.
- Space transition HUD consists of stars, sun, Earth, target planet, course and progress.
- Navigational precision is shown as two decimal places, such as `42.35%`.
- Players are automatically driven by the service in space dimensions and no longer need to fly manually.
- Service end routes are driven by smooth curves, and the longer the target, the longer the path.
- The voyage time and player position were tied to the same pace, avoiding "changed speed but no change in velocity".

### Star charts and targets

- The Advanced Astrograph continues to use old graphic resources to avoid new drawing style deviations from demand.
- Starchart image zooms to prevent excessive, vague or mark-off.
- The Earth coordinates are known to be the coordinates of the exit plant.
- The re-calibration of the planet ' s markers and the dynamic selection of the planet and satellite at the time of suspension.
- The coordinates of the moon, Mars and Mercury are explored and written by the probe.
- When no target is explored, the hint is not detected, rather than written directly.

### Detector and trunking systems

- Planetary detectors no longer have a target specified by the launch terminal, but will automatically select the next target at the exploration progress.
- The detection sequence is reordered to the moon, Mars, Mercury.
- Synchronize the sequence of the target display in the launch terminal.
- Planetary detectors and solid fuels should be consumed directly at launch.
- Solid-state fuels no longer use the coal concept and are registered as space fuel items separately.
- Relay stations and repeat launch terminals have been included in the planning.
- Earth orbit relay is by default capable of launching.
- The target planet continues to need to be detected before it can be launched.
- There is no repeat, and the virtual signal drops by curve with the distance of navigation.
- With a repeat in Earth orbit, the intensity of the signal within the Earth increases with the number of repeaters.
- If the detector is not signaled after it reaches the target, the system silently calculates the event, coordinates and damage state.
- Once the signal is restored, the probe returns the historical coordinates and current status.
- Surveillance terminals require the mapping of repeater stations, including orbital relays and signal pulse links.

### Numerical Research Network

- The speed and the power of the study have been balanced in multiple rounds, Target process time is set 1000 hour total process design.
- Research progress binds the player knowledge base, not individual machines.
- Research terminals remove chip release functions and chips are replaced by reasoning terminals.
- The computing broadcast terminal is responsible for consolidating the computational requests for other terminals.
- Other terminals start with a request to the Player Calculator Network.
- The computer broadcast terminal will broadcast to the reasoning terminal after 20% redundancy.
- Computes terminal requests, consumes FE and writes algorithms to players to bind the network.
- Calculus and FE Show as abbreviation, Avoid displaying a large amount 0, For example: `KFE`, `MFE`, `TFE`.
- The creation of calculators and the creation of a reliable storage provide unlimited computing power and unlimited storage routes.

### Dimension Route

- The moon's dimensions require a real landscape and living environment: vacuum, low gravity, water, oxygen-free, temperature-deficit, Moon, Moon Sea, impact pit, Moonside powder, water ice, etc.
- Mars and Mercury dimensions have joined the route, but the world ' s integrity needs to be revised.
- Venus, Jupiter, Saturn, Uranus, Neptune and Pluto have been registered as future targets and are currently prohibited from entering.
- The entry of unopen dimensions must be accompanied by a clear indication, rather than a silent failure.
- Future planetary entry processes are unified as take-off, space dimensions, long transition animation, near target stickers, and target dimensions.

### GUI - Im gonna grind it

- The monitoring terminals no longer use green electrical circuit background and bottom short-state bars.
- Watching the right-hand text of the terminal does not indent and requires a fixed layout area and tooltip tow long text.
- The detector component status bar cannot exceed the GUI boundary.
- The entries in the column should be deleted from multiple terminals to avoid duplication of content.
- The coordinates text should be changed to a tooltip display, avoiding `XYZ` crowding with numbers.
- The calculator log should be in the white field at the bottom, Not with it `Supply 0/t` Text position.
- Energy words, progress bars, chips, storage tanks, and durable bars need to continue to be drawn and aligned.
- Research terminals should have real "research" buttons and calculator request behaviour, which cannot be just display pages.

## Current system planning

### Stage 1-3: Ex-mechanical power

The early power is still dominated by real time SU, which does not allow for internal storage.The experience of animal grinders, water trucks and windmills is designed to look dynamic, energy-intensive and to produce real results.

- Animal grinding boards: Only dynamic tractor poles are retained, cord-bound tracking poles are tied, and animals and rods are determined by the availability of feed.
- Water trucks: The model is close to the real car, and more detailed maps are required for wetwood, stone base, metal connections.
- Windmill: as a phase 3 wind source, bearing the age of gearbox.

### Stage 4: Mechanical Gearbox

The mechanical gear box is used as a multi-source SU converbence and speed core.

- Multiple sources of input are received at the same time.
- The gears are long, The bigger the teeth, the faster the more they consume.
- The highest gear ratio cannot exceed the gearing gear ratio itself.
- Gear gears are long-lasting, and theyre above the gear gears.
- Status indicator light placed directly below the gear tank.
- Work requires the first gear groups.
- The gearbox is all over the side using 64 x 64 gear grouping charts, up and down to the axle output.

### Stage 5-6: Steam Power

The low-pressure and high-pressure steam boiler continues to use SU, and the main machine has no internal SU cache.

- The water consumption of low pressure boilers has been lowered and dynamic values are required.
- The boiler connection requires real testing and cannot be connected but does not show.
- GUI object slots cannot be pressed into progress bars or status bars.
- High pressure boiler output SU, with the independent advanced kinetic energy cacher responsible for the identity of the first SU storage device.

### Pipes and storage tanks

The system of a pipeline needs to be consolidated from a piecemeal registration to a unified catheter system.

- SU energy pipelines, wood catheters, liquid catheters, articles catheters, gas catheters, heat catheters, electrical catheters are integrated into the catheters.
- A single grid can be plugged into multiple catheters, but the material phase must be reprogrammed to avoid cheap duplication at each stage.
- The normal conduit is shown as a centre, and only the connection direction reaches the corresponding side.
- Wrench can channel in, Output, Disabled.
- tooltip It has to be fully localized.
- Create infinite water, The magma storage tanks must be in the creation bar.
- The GUI reference heat tank style, which allows for input output.

### Research and knowledge

The research system needs to move from machine progress to a long-term knowledge base for players.

- 1-4 The first stage of knowledge is the debris of the Monuments Knowledge Book into the research table.
- The same series of 8 pieces of knowledge plus a blank book of knowledge can be randomly unlocked for this stage of machinery or technology.
- 1-4 The complete phase of the study is still being completed by the research desk.
- Late data is from other planetary monuments or interstellar traders.
- Each machine and technology is unlocked and the speed of the study is added to a small amount.
- The destruction phase can clear the chip.
- Sharing chips can only share a level of research lower than five and lower the level of research.
- The research instructions need to be provided by level, with `researchclear`.

### Space

The goal of the space system is to allow players to explore, locate, write and sail.

- The probe explores the planet.
- The surveillance terminal shows the dynamic position, state, event and trunking links of the detector.
- Send and receive terminals for signal access.
- The navigator is responsible for writing the star map after we have confirmed the coordinates of the target.
- The ejection strength affects the voyage time, with the minimum flight time designed to be twice the minimum detector.
- Creation of navigational use 5 A multi-light-speed exception.
- The target planets are displayed on approach to the target, and the size of the Sun varies from distance to distance.

## Request Overrides Table

| Demand | Status | Annotations |
| --- | --- | --- |
| We need to change the speed of the voyage | Achieved | Service end navigator is advancing at any moment. Speed no longer affects the countdown. |
| Were gonna fly, Dont fly | Achieved | Every space dimension in space tick Auto-push Player |
| creative-mode navigation 5 Light Speed | Achieved | Mars uses recent/Farest relative position estimate |
| First, go to space dimension | Achieved | Add `ultratech:space` to target dimension |
| All planets first registered dimensions | Basis achieved | Venus is registered to Pluto, Locked for the time being |
| The probe automatically continues on the next planet | Achieved orientation | The moon in order, Mars, Mercury |
| The navigator must wait for the coordinates to be detected | Pending review | Need to write logic again for GUI and service end |
| Monitor terminal displays relays | Planned/Partially achieved | We need to continue to check visual effects in the game |
| The game of the detector and relay shutdown is not lost | Pending review | Need to check SavedData Save and Load Paths |
| GUI Text does not overlap | Keep grinding | We still need to do a stop-by-end check |
| Localize no question mark or glitch | Keep grinding | Current document has been rewritten as UTF - 8, which requires to continue cleaning resources |
| Mars, Mercury Earth Generation | Pending rehabilitation | User feedback remains problematic |

## Next Priority

### P0: Its a real experiment

- Enter the game to open research, calculator broadcast, reasoning, detector launch, surveillance, incoming and outgoing, and repeat launch.
- Check if there are still question marks, obfuscated, unlocalized key, cross-border text and progress bars in the Chinese environment.
- After testing the launch detectors, the detectors and 16 solid fuel were immediately consumed.
- Close and reopen the world, confirming that detectors, repeaters, coordinates identified and a player knowledge base still exist.
- The tests were non-relay, Earth-relay and target-relay three signal states.
- Unable to write astrometrics when testing the navigator without seeing the target.
- Tests of automatic flight after entering space, and the longer the target travels.

### P1: System grinding

- Complete the research terminal real-life research button, calculator requests, right-hand technical node details.
- The study of scientific and technological maps is grouped by power, materials, logistics, space, survival, planetary resources.
- The continuous adjustment of the algorithms shows that the "request, broadcast, supply, cache, consumption" is torn down to a clear tooltip.
- Monitors the dynamic status of the terminal screen, including the transfer of the ground, the ring moon, the ring fire, the ring water, solar wind interference, meteor damage and the resumption of signals.
- To modify Mars, Mercury and the world to ensure that the surface is not blank.

### P2: Fine arts and experience

- The animal grinder continues to modify the lead rods for the modulation, the ropes for the binding, the animal ring and the feed progress strip.
- Water truck stickers close to the real-world truck, Avoid plastic.
- The catheter stickers continue to be re-made, with the centre and the interface layer clear.
- The mechanical gear box stickers are maintained for 64 x 64, with the same gear set on all sides, with a clear output from the top and bottom axes.

## Verify Record

Current round implemented:

- `.\gradlew.bat build`: Success.
- `.\gradlew.bat runClient`: Started, no startup crash due to the current cruise modification.

Attention:

- There is currently a large number of untraceed resources and source files in the warehouse, and a separate scope of the stage is required before subsequent submission.
- There are still existing liquid blockstate variant warnings in the logs that are not included in the current cruise changes.
- Documents and HTML have been rewritten as UTF - 8, and if any further obscurity occurs, the editor 's encoding and PowerShell 's output code are checked.

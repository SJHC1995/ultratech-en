# UltraTech Corporate Planning and Current Road Map

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


Update Date: 2026-07-02
Item: UltraTech
Mod ID: `ultratech`
Package path: `com.halfsword.ultratech`
Target environment: Minecraft Forge 1.20.1 / Forge 47.4.4 / Java 17

## 1. Project positioning

UltraTech is a large-scale industrial mod route that moves from animal power, wind water machinery, steam, electricity, nuclear industry, fusion, high-energy physics to interstellar industry and final technology.The core goal is not to pile more machine blocks, but to allow players to build up real systems of energy, logistics, research, computing, materials and planetary resources.

Current design principles:

- The early machine uses SU (Strain Unit) as a real-time mechanical power, and the low-stage machine does not cache SU in-house.
- The FE, the electricity network, heat, gas, advanced energy, computing and research thresholds are gradually being introduced in the middle and late stages.
- The research progress binds the player knowledge base, not the individual machine squares.
- Important machines must have a clear input, Output, Maintenance, Environmental impacts, GUI, Tooltip, JEI/TOP Information DataGen Resource Condensation.
- Visual reference allows only for the absorption of information structures and interactive layers, and prohibits the use of third-party proprietary names, stickers, models, text or identifiable resources.
- The machine's appearance is gradually replaced by real industry models and fine-lined maps, avoiding purple black blocks, black-floor transparent posters and hard-line text maps.
- Planetary dimensions resources must serve the stage of progress and prohibit the blundering of final minerals on industrial planets such as the Moon, Mars and Mercury.

## 2. Created content diagram

Main registration centres:

- `ModItems`
- `ModBlocks`
- `ModBlockEntities`
- `ModMenuTypes`
- `ModFluids`
- `ModRecipes`
- `ModCreativeModeTabs`
- `ModLootModifiers`

Resources and data are dominated by Forge DataGen, supported by handwritten resources.Adding content must keep models, posters, languages, loot, recipe, creation bars, world-generated data closed.

## 3. Stage Machine Main

| Stage | Times | Core mechanisms | Content of representation | Current Status |
|---:|---|---|---|---|
| 1 | The animal age | Animal tow, Feeding, Real time SU | Animal grinder. | Specialized models and logic are in place to continue to refine the ropes, track poles, feed time and rotation feedback |
| 2 | The Watermill Age | Water flow speed, Im not immersed, Real time SU | Water Wheel, The canal, Sensor | Achieved, water truck models replaced and posters still need to remain close to real car |
| 3 | Windmill age | Height, Open, Weather factor | Wind tower | Accessed Phase Framework, To grind visual and environmental feedback |
| 4 | The Age of Mechanical Gear Boxes | Multi-Input Stream, Teeth rate change, The gears are long | Mechanical Gearbox | A GUI and Gear Group Logic exists, continuing to verify multi-source input, TOP and Tooltip |
| 5 | The low-pressure steam boiler age | Water + Fuel preheating, Output SU | Low Pressure Steam Boiler | There is a basic logic, Low pressure water consumption needs to be fun early |
| 6 | High-voltage steam boiler age | Temperature, Pressure, Heavy steam output | High-Pressure Boiler, Advanced kinetic energy cacher | A master line, advanced cacher, is available as an independent SU storage device |
| 7-8 | Advanced steam/Hot machine | Steam turbines, Sterling, Thermal variance | Steam turbines, Stirling Engine | Planning phase |
| 9-12 | Internal combustion/Gas | Fuel chain, Gas Turbine, Thermal electricity | Internal combustion engine, Gas Turbine | Planning phase |
| 13-16 | The Power Age | FE, Electricity, Power conversion, Photovolt/Light and hot | Switch station, Electro-Tarco, Solar Matrix | Planning phase |
| 17-24 | Nuclear industry and fusion | Fragmentation, Multiculture, Melting salt, Tokamak | Fragment reactor, Cyclical Stack, Laser fusion | Planning phase |
| 25-30 | High-energy physics and finality | Stranger, anti-material, odd spots, hollow, emptiness, nothing. | Singularity Generator, Cosmic Gate, Genesis Core | Start with materials and equipment, System to be closed |

## 4. Energy and plumbing systems

### 4.1 SU Mechanical

Stage 1-3 machines processed in groups of tick Real-time outputs SU, and immediately forward it to the next recipient or SU A conduit. Discarded by air-turning if no recipient is present. Advanced kinetic energy cachers are the first independent device in the current design that allows the storage of SU.

Follow-up focus:

- SU pipes, wood old pipes and catheter-benching systems are harmonized.
- Ensure that mechanical gear boxes are stable for multiple source inputs.
- TOP displays real-time input, output, empty rotation and connection.
- SU -> FE The conversion must be at the right stage, Avoiding early and cheap energy-sharing.

### 4.2 Conduit Bundle

The current direction is a complex catheter system that " co-exists multiple catheters within a square grid " .The pipes are no longer cheaply covered at every stage, but are thinly distributed by materials and technology nodes.

Plan included:

- Item Conduit
- Fluid catheter
- SU Power catheter
- FE Electric Conduit
- Thermal Conduit
- Gas Conduit
- Advanced Energy Conduit
- Signal/Redstone catheter

Follow-up focus:

- The catheter stickers continue to improve, Connecting movement.
- The wrench adjusts the input, output, closing and extraction priorities.
- The conduit must be connected to real Capability, at least to one kind of real machine.
- Tooltip is fully localized and residual `%s`, question mark or keyname is prohibited.

## 5. Research, Knowledge base and algorithm

### 5.1 Current Positioning

The research system is renamed UltraTech own system: "Quantification Matrix".It draws on information levels of complex research terminals, but does not use third-party-specific naming, maps, models or text.

Core division of labour:

- Study progress saved in `PlayerResearchSavedData`, binding players.
- Research terminals no longer plug in chips, only the Player Knowledge Bank and Player Tie Network Calculus, and output research data.
- The reasoning calculates the terminal by inserting a calculator logic processor and a algorithm storage unit to generate and write to the player network algorithm.
- A calculator radio terminal is used to view/belt player network computations.
- Research desk responsibility phase 1-4 Scattered knowledge debris and knowledge documentation.
- Scanner terminal processing of intermediate and later relics, interstellar merchant data and planetary information.

### 5.2 Query Matrix GUI Orientation

The current research terminal has been converted to a higher independent GUI, and the player 's object bar has been moved down to avoid overlap with the research panel.Page Structure:

- Overview: Network computing, research needs, power consumption, current queue.
- Technology: Index to left, details on right, bottom resource/authority matrix.
- Machine Page: Show the unlocking status of the machine at the nearby stage.

Follow-up experience goals:

- The technology tree has clear nodes, dependencies, machine unlocks, technology unlocks and sources of information.
- Each machine or technology can be unlocked to provide a micro-efficiency added to the follow-up study.
- The division of tasks between the front-period and fragmented knowledge, the research desk, the research terminal and the scanner terminal is clear.
- Later information is required from other planetary monuments or interstellar traders.
- GUI draws text only through localization, without baking text into a poster.

### 5.3 Study the rhythm

Overall process target 1000 Hours. The research curve should allow players to accelerate through machine construction, material chains, planetary exploration and computing networks, rather than just in-situ progress bars.

Current orientation:

- Early stage 1 - 4: Battery of Knowledge Book + Blank Knowledge Book + Study of Wood Table Unlocking Fragmented Technology, and complete learning of data through research.
- Medium-term phase 5+: Research terminal consumes the gamer network ' s computing power and energy.
- Later: Scanner terminals, planetary relics, interstellar merchants, dedicated data sources.
- Write to player knowledge base after right-key study of data.
- The sharing of chips can only be at a level lower than its own, and the production/coding will be lower at its own level.
- The destruction phase is being cleared for high-risk replacement/testing.

## 6. Logistics, Storage and fluid systems

Current existing or planned:

- Multipage item storage boxes, style reference utility multipage storage, but to form UltraTech ' s own skin language.
- All levels of fluid storage tanks, GUI approach thermal storage tanks: liquid position clear, input output clear.
- Create infinite water, Lava and multi-fluorinated tanks.
- Liquid containers and buckets can import/export right-click physical blocks or interact with right-clicks in GUI.
- The tank supports the input/output surface adjustment, and the wrench adjusts the catheter or tank face configuration.

Follow-up focus:

- Storage box Tooltip Pages/Trainage Formats Unsole of `%s` Residues.
- Top of the tank, Bottom, Side-Package Distinction.
- Fluids, gases, heat, advanced energy are fully integrated into the real transmission logic.
- All machines `quickMoveStack` It must be complete, Avoid GUI Interact Blank.

## 7. Materials and manufacturing systems

There are now large-scale material communities:

- Primary metals, alloys, ore host, rough ore, shredding/cleaning/smelting direction.
- Bases such as plates, poles, gears, screws, rings, shells, cables, silks, etc.
- The gear group is consumed as a mechanical gear box with a long-term and maximum-to-peer limit.
- The wire series enters cores such as the algorithmic logic processor, the algorithmic storage unit, and goes beyond decoration.

Rules:

- The alloy is not naturally generated, We have to go through the machine or alloy process.
- Final materials cannot be found in industrial planets such as the Moon, Mars and Mercury.
- Advanced materials must rely on the front-stage processing chain and planetary resources, and cannot be obtained cheaply on one-step synthesis.

## 8. Space and Planetary Dimensions

### 8.1 Space systems

Current space access mode:

- Orbital lifters provide smooth lifts.
- The player reaches the target dimension when the navigation conditions are met by Y > = 1000.
- Spacecraft navigator calibrates the star map and consumes the player network for calculatorizing the target planet.
- The star map records the target celestial body, the landing coordinates, the return anchor, the research threshold and the environmental risk.
- Return must use custom sequences and no longer rely on the original version to transmit animated experiences.

### 8.2 Moon

Objective:

- Vacuum, Oxygenless, No natural water.
- Low gravity.
- Lunar Regolith, Moons bastion, Anorthosite, Carbage rock, KREEP, Water Ice, Titanium ore, Helium-3.
- If you dont wear a suit and an oxygen tank, youll choke.
- The polar permanent shadow zone and the water ice service oxygen chain.

### 8.3 Mars

Objective:

- Rare atmosphere, Its cold dust, IOX surface.
- We need a probe and a space position.
- Information on later sites as a source of research in the medium to later stages.

### 8.4 Mercury

Objective:

- Near vacuum, Extreme day and night temperature differential, A strong solar wind.
- Karory Basin, Spider Topography, Cricket System, Thermal Fragmentation, Permanent Shadow Water Ice.
- The nuclear area only produces general industrial metals such as iron, nickel, sulphides, titanium, chromium and so on, and final minerals are prohibited.

### 8.5 Debugment of dimensions

Direction already in place:

- Creates the planet's reset seal, "Stellar Space Roadmark", to be used for the specified dimensions of reset.
- Space Creation tabs focus on space debugging and creating tools.

## 9. GUI And visual norms

We have to avoid it:

- Just do it right in GUI Paste.
- GUI object slots are pressed in progress bars, buttons or data panels.
- Show black in the transparency area of the sticker.
- Language files appear in `???`, uncoded or `%s` residuals.
- The missing model leads to the purple black piece.
- Direct use of third-party names, resources or identifiable interface assets.

Recommended norms:

- All GUI Localize the file.
- Mouse hover shows details.
- The status lights represent normal, empty, under-maintained and resource-poor.
- Complex machines use sidebars or break pages.
- Specialized models and other equipment for critical machines 64x64 More fine-text maps.
- Study End Use UltraTech - Yes, I do"Query Matrix"Terminology and visual languages.

## 10. Create and debug content

Current/Planning:

- Energy Nucleus: Super-high energy output, For testing.
- Create calculator processors and create a store of computing power.
- Create infinite water/Lava/Multi-fluorinated storage tanks.
- Create research-level upgrades and commands.
- Studying emptied commands and levels of research instructions.
- CDK Exchange mechanisms and special exchange items.

These elements should be concentrated in the debugging or counterpart system creation column and should not be mixed into the normal survival synthesis chain.

## 11. Recent Priority

### P0: Stability and closed circle

- Clean up all question marks, gimmicks, unlocalized Tooltip.
- Check for purple black pieces and transparent black bottom.
- Run! DataGen, build, runClient, Practical record-keeping issues.
- Check all squares/Whether the item is in the reasonable creation bar.
- The clarator can connect at least one kind of real machine.

### P1: Research and arithmetic

- Continue to refine the UltraTech metric matrix, the algorithm network terminal and the technology map.
- The results of the study are presented in the form of a single experience of research lists, machine nodes, knowledge banks, computing and data sources.
- Clear division of labour between previously fragmented knowledge, research wood tables, research terminals, scanner terminals.
- Avoid any re-use of third-party-specific names and resources.

### P2: Early mechanical experience

- Animal grinding boards: animal tug, tethering, tracking rod rotation, feed time and mill feedback.
- Water truck: Real car and car, Water and rotation speed.
- Gear boxes: Multisource input, long-lasting gear groups, gear limits, status lamps and GUI layout.

### P3: Pipes and storage

- The catheter model continues to rise, Connecting movement.
- Wrestlers uniformly configured catheter/Tank/Machine face.
- Thermal, gas, advanced energy is planned for the thin material nodes before progressive realization.

### P4: Star exploration

- Moon, Mars, Mercurys terrain continues to be measured.
- Space positioning terminal GUI increases planetary selection, detector, and algorithmic access.
- Mid-term and post-interstellar data access study on planetary relics and interstellar merchants.

## 12. Development of acceptance and inspection lists

Check at least every new addition before it is finished:

- Registration ID Stable.
- Whether the creation bar is reasonable.
- `zh_cn.json` / `en_us.json` Is it possible? UTF-8, No question mark, None `%s` Residues.
- Is there a model of the item?, Paste, Tooltip.
- Do you have blockstate, model, sticker, loot, dig tag?
- Whether GUI is non-overlapping, non-text-based, no-tamped progress bar.
- Capability Could it be a real connection?.
- DataGen Is it running?.
- Whether `gradlew build` is passed.
- GUI, dimensions, retrofitting, world generation, network and Capability must run `runClient` after changing.

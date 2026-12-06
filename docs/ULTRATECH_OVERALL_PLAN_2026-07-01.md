# UltraTech Corporate Planning Document (new)

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


> 2026 - 07 - 02 Update: This document is kept as a stage in the planning archive.The current release portal and the latest road map should be viewed with priority [`ULTRATECH_ROADMAP_2026-07-02.md` ](./ULTRATECH_ROADMAP_2026-07-02.md) and [`index.html` ](./index.html)].Research, algorithms, catheters and space systems are integrated using UltraTech for their own names and resources, and no third-party proprietary names, posters, models or text are used.

- Item: UltraTech
- Mod ID: `ultratech`
- Minecraft: `1.20.1`
- Forge: `47.4.4`
- Java: 17
- Base pack: `com.halfsword.ultratech`
- Current Date: 2026-07-01

## 1. Core positioning

UltraTech is a mega-technology industry mod with the "real industry evolution + science fiction finals technology" as its main line.The whole experience is being progressively advanced from animal power, wind water machinery, steam, combustion, electricity, nuclear industry, quantum/temporal technology, to empty, dead, and non-scaling technology.

Core principles:

1. ** Progress in phasing**: all machines, materials, energy, computing, logistics will be unlocked step by step to avoid going beyond the top of the top.
2. **Multi-energy systems co-exist**: early SU mechanical power, medium- and late FE electrical power, advanced stage of expansion of heat, gas, advanced energy, wireless energy, computing, etc.
3. ** Research binding player**: progress in research, learning stage written to player knowledge base, not squares themselves.
4. ** Machine Real Logic Priority**: Machines are not pure piece of map, and require input, output, environmental impact, maintenance, wear, GUI, capability interface.
5. ** Resource closure**: registration, creation, localization, modeling, stickers, loot, datogen, JEI/TOP gradually closed.
6. ** Visual quality is not perfunctory**: Models and GUI must be industrialization, tiered, avoiding purple pieces, hard-coded text maps, overlap UI.

---

## 2. Current system layout

### 2.1 Foundation project structure

Main Directory:

- `src/main/java/com/halfsword/ultratech/registry`: Registration Centre.
- `src/main/java/com/halfsword/ultratech/content`: Data definitions for materials, stages, tubes, fluids, computing, machines, etc.
- `src/main/java/com/halfsword/ultratech/block`: Square logic.
- `src/main/java/com/halfsword/ultratech/blockentity`: Machine/Truck/Cyber/Entity Block Logic.
- `src/main/java/com/halfsword/ultratech/item`: Articles, tools, tooltip, containers, etc.
- `src/main/java/com/halfsword/ultratech/menu`: Service-end container menu.
- `src/main/java/com/halfsword/ultratech/screen`: Client GUI.
- `src/main/java/com/halfsword/ultratech/datagen`: Models, posters, recipe, loot, tag, world-generated data generation.
- `src/main/java/com/halfsword/ultratech/compat`: JEI / The One Probe Compatibility.
- `src/main/java/com/halfsword/ultratech/research`: Player research archive.
- `src/generated/resources`: DataGen output resource.

### 2.2 Registration Centre

Current Main Register Category:

- `ModItems`
- `ModBlocks`
- `ModBlockEntities`
- `ModMenuTypes`
- `ModFluids`
- `ModRecipes`
- `ModCreativeModeTabs`
- `ModLootModifiers`

Subsequent additions should continue to be used in these categories of registration, avoiding confusion caused by the creation of a new parallel registration system.

---

## 3. Phase main line planning

### 3.1 Phase summary

| Stage | Times | Core energy/Mechanisms | Representative Machine | Current Status |
|---:|---|---|---|---|
| 1 | The animal age | Animal tow, Hay Feed, Real time SU | Animal grinder. | Achieved, Still need to optimize the animation/Model |
| 2 | The Watermill Age | Water currents, Im not immersed, Real time SU | Water wheel. | Achieved, Model paste optimized but refined |
| 3 | Windmill age | Height, Weather, Open, Real time SU | Wind tower | Existing Frames, Need to continue to improve performance |
| 4 | The Age of Mechanical Gear Boxes | SU Quick!, - A high-class, Diversion | Mechanical Gearbox | Base logic achieved, GUI/ multi-source input required to continue grinding |
| 5 | The age of low-pressure steam | Water + solid fuel - > vapour - SU | Low Pressure Steam Boiler | Base logic achieved, Water consumption has been lowered to a clear direction |
| 6 | High-voltage steam age | Pressure, Temperature, High-Pressure Steam, SU Cache | High Pressure Steam Boiler/Advanced kinetic energy cacher | Base logic achieved |
| 7 | The Steam Wheel Age | Continuous steam rotation, Stable mechanical output | Steam turbines | To be achieved |
| 8 | Sterling/Hot machine age | Temperature differential power, Heat interface | Sterling engine. | To be achieved |
| 9-12 | Internal combustion/Gas age | Fuel, Gas, Thermal electricity | Internal combustion engine, Gas Turbine, Thermoelectric Generator | To be deepened |
| 13-16 | The Power Age | FE, Electricity, Power conversion, Photovolt/Light and hot | Switch station, Electro-Tarco, Photovoltaic Matrix | Theres a robotic plan, It takes real logic |
| 17-24 | Nuclear Industry Age | Fragmentation, Multiculture, Melting salt, fusion, Radiation | Fragment reactor, Tokamak, Laser Fusion Chamber | To be systematized |
| 25-27 | High-energy physics age | Particle, Strange matter, Simplicity | Muon Generator, Strange Compressor | To be systematized |
| 28-30 | The ultimate age of technology | Quantum, Spacetime, Void, Cosmic, Nihility | Singularity Generator, Cosmic Gate, Genesis Core | Materials/The equipment component has begun |

### 3.2 Phase-in-progress norms

Each stage of the new machine must contain:

1. `Block`
2. `BlockEntity`
3. `Menu`
4. `Screen`
5. Energy/Fluid/Item Capability
6. DataGen: Models, Posters, Blockstate, Loot, Recipe, lang
7. JEI/TOP Information Presentation
8. Create Bar Group
9. Studying the unlocking conditions
10. Handbook/Source of knowledge

---

## 4. Energy system planning

### 4.1 SU Mechanical

SU Its the core of early to medium-term mechanical power.

Current Design:

- Stage 1-3: Realtime Output, No internal storage capacity.
- Stage 4: The gear box SU Were going to have to change speed, - A high-class, Diversion, Not straight FE.
- Stage 6: Advanced kinetic energy cache allows storage of SU.
- SU The catheter has been integrated into the unified catheter system.

To-do:

- Multisource input to gearbox continues to strengthen.
- SU Conduit connection determination and sticker checks on an ongoing basis.
- SU -> FE The switch should be placed later, No early and cheap power transfer.

### 4.2 FE Electrical

FE is used for power age, radio power, computational research, and end-of-life equipment.

Currently joined:

- Radio-power network basic component.
- Creating the energy core: Infinite output FE for debugging and creating patterns.
- Research terminal consumption FE.

Study the current power consumption formula for terminals:

```text
The chips base power x 200^Chip Level Index
```

Annotations: From every level `200000` Double down to every level `200` Double, Avoiding high levels is completely unrunable.

### 4.3 Heat/Gases/Advanced Energy

There is a classification of the planning and catheters, but the real logic still needs to be gradually accessed.

Priority:

1. Thermal catheters: service steam boilers, heat and power, photothermal, nuclear reactors.
2. Gas catheters: Services hydrogen, tritium, tritium, fluoride, fission/fusion chain.
3. Advanced Energy Conduit: Quantum/Full-scale energy for service phase 25+.
4. Avoid having cheap catheters at every stage; The piped material must be diluted in stages.

---

## 5. Research and knowledge-base system

### 5.1 Current mechanisms

Research Data, Phase Unlock and Player Tie.

- Player research data storage: `PlayerResearchSavedData`
- The research terminal is responsible for the consumption and computation of FE resources only, and the production of data items for research.
- Right-key study of data objects.
- Writing Player Knowledge Base after learning.
- Research must be studied by level, No jumping.

### 5.2 Research Terminal

Current GUI Page:

1. Overview
2. Science Tree / Study List
3. Machine Research Unlock List

Current design elements:

- Research progress bound player.
- The algorithm processor and the algorithm memory are long.
- The speed of research has decreased 10000 Double.
- The power values are flipped at each level 10000 Double.
- Power consumption, every grade 200 Double.

### 5.3 Follow-up research programme

Should be expanded to:

- Player Knowledge Bank Page.
- Learned technology tree browsing.
- Machine formulation unlocks by player knowledge.
- JEI Display of Formula"Need phase X Research".
- The research terminal border continues to expand: Overview / Technology Tree / Machine / Materials / Energy / Task.

---

## 6. Logistics, Storage, Control planning

### 6.1 Harmonized catheter discipline

Current direction: UltraTech composite catheter, a square grid that can accommodate multiple different media catheters and configures the input, output, extraction and closing state of each side by wrench.

Type of pipe:

- Item Conduit
- Electric Conduit
- SU Power catheter
- Fluid catheter
- Gas Conduit
- Thermal Conduit
- Advanced Energy Conduit
- Red stone/Signal Conduit

Current:

- Cubes.
- Supports multiple catheters insertion.
- Connecting side dynamics display.
- The sticker has been re-made to be more industrialization.

To-do:

- The conduit GUI or probe information shows which catheters are contained in the interior.
- Wrench Configure Every Side Input/Output/Disabled.
- Different catheter colours, Mobile Animations, Transfer Status Lamps.
- The linkage test matrix with all the machines Capability.

### 6.2 Storage

Current planning: UltraTech Multipage items storage boxes, High-volume page emphasis, Clear slot index, Configure input output surfaces and harmonize Tooltip.

To-do:

- Tooltip continues to be uniform to avoid `%s` residuals.
- Page Switch GUI Optimization.
- AutoInput/Output Configuration.
- Linked to the articles catheter.

### 6.3 Fluid storage tanks

Current:

- Multi-level fluid storage tanks.
- Create an infinite fluid storage tank.
- Create infinite water/Lava storage tanks.
- GUI Use UltraTech Self-employed industrial storage tank style, Focus on liquid levels, Capacity, Enter output and lock status.
- Supports right-click import of containers/Export.

To-do:

- The top/floor/side texture of all tanks continues to vary.
- Fluid display window dynamic rendering of real colour.
- Input/Output face and catheter connection tests.

---

## 7. Material system planning

### 7.1 Primary metals

Primary metal mineral production system:

- Copper, Tin, Iron, Gold, Lead, Uranium, Plutonium, Titanium, Tungsten, Niobium, Beryllium, Nickel, Chromium, Silicon, Aluminum, Silver, Zirconium, Vanadium, Molybdenum, Wait.
- Each ore 4 type of host material: stones, deep rock, meadow rock, hell rock.
- Coarse ore, Coarse ore blocks, Ingot, Base.

Follow-up focus:

- World Generating Balance.
- Mineral distribution of different dimensions.
- Radiation metal handling risk.
- Crush, Mine washing, Fulfill Processes.

### 7.2 Totals systems

A large amount of alloy is currently planned, And its gonna take a stage chain.

Bases set:

- Ingot
- Block
- Plate
- Rod
- Gear
- Screw
- Ring
- Casing
- Cable

Principles:

- The alloy is not naturally generated.
- Alloy obtained through alloy furnaces or stage machines.
- The high-end alloy has to depend on low-level alloy + New Elements.
- The final alloy must rely on the counterpart pre-end drive.

### 7.3 Beyond the Horizon

Final series:

- Shadow
- Quantum
- Spacetime
- Cosmic
- Nihility

Currently, there is a final equipment and partial material orientation.

To-do:

- Full Synth Chain.
- Source of scarce material.
- Final material particles/Photo-sync.
- Prevent the acquisition of end-of-service equipment too early.

---

## 8. Chemical, Fluid, Nuclear industry planning

### 8.1 Fluid systems

Fluid Major Category:

1. Basic Fluid: Steam, Water, Lubricant Oil, Coolant.
2. Chemical Fluid: Acid, Chew, Alkyl, Aromatic hydrocarbons.
3. Nuclear industry fluids: heavy water, thorium, tritium, uranium hexafluoride, liquid sodium, melted salt.
4. Low temperature fluids: Liquid Hydrogen, Liquid Helium, Liquid Nitrogen, Liquid oxygen, etc.
5. Final fluids: quantum fluids, empty energy fluids, space-time condensate, vanity, etc.

Follow-up focus:

- Fluid colours, transparency, drums, containers, tank consistency.
- Acid/Corrosive logic.
- Thermal fluid temperature and cooling systems.
- Nuclear fuel treatment chain.

### 8.2 Non-fluent chemicals

Form:

- Powder
- Crystal
- Granule

Characteristics:

- Purity NBT.
- Impacts on the success of complex synthesis.
- Semiconductor, nuclear industry, advanced alloy, terminal front-motion use.

To-do:

- Pure system real access formula.
- Chemical reactor, Separators, Crystal, Centrifugal.

---

## 9. Calculate, Chip and control system planning

### 9.1 Circuit board system

8 Level:

- Basic
- Advanced
- Elite
- Ultimate
- Singularity
- Spacetime
- Cosmic
- Nihility

Component:

- Blank Wafer
- Etched Wafer
- CPU
- RAM
- I/O
- GPU
- NIC
- Crypto
- NPU
- QPU
- TCP
- UCC

Follow-up:

- Advanced component unlocked by stage, Low stage is not allowed.
- Machine computing needs are linked to chip grade.
- Timeliness of computing devices, Overheated, Cooling requests.

### 9.2 Sensor/Controler/ Display/Protection/Cooling

A large number of components have been planned and will need to be actually connected to the machine in the next step:

- Sensor Impact Automation Control.
- Controls determine the efficiency and stability of the machine.
- Show module for advanced GUI Or the machine upgrades.
- Protect Widgets from Overload, Exploding, Radiation accidents.
- Cooling component service high-calculation, High temperature, High-energy machine.

---

## 10. Machine Visualization and GUI Normative

### 10.1 Modelling Regulation

1. Important machines must have a specific model, no longer only cumeAll.
2. Early machines are realistic: wood, stone, iron, leather, gear, roller.
3. Steam machines are industrial: boilers, nails, pipes, pressure meters, pistons.
4. Electrical machinery works: transformers, wires, insulations, main lines.
5. Nuclear industry heavy-duty installations: shielding, warning signs, cooling interfaces.
6. The final machine is science-fiction but not cheap: hierarchical structure, light core, particles, rotational structure.

### 10.2 GUI Normative

Ban:

- Draw text directly into the poster.
- GUI Overlay of Elements and Items Bar.
- Progress strips none tooltip.
- The purple black block is in position.

I have to:

- Localize all text.
- Mouse hover shows detailed parameters.
- JEI Jump to clear.
- Machine Knowledge Book/The formula entry is clear.
- Sidebar break for complex machines.

---

## 11. Create/Debug Tool

Current existing or planned:

- Create an infinite fluid storage tank.
- Creative Infinite Water Tank.
- Create an infinite magma storage tank.
- Energy Nucleus: Infinite FE Output.

Principles:

- Should only appear in the creation bar, Not involved in normal synthesis.
- Specify the Tooltip writing "Creation/debugging devices".
- Could be used to test the conduit, Machines, Research on end-use power.

---

## 12. Create Bar Collapse Planning

Current Create Bar Orientation:

- `UltraTech-Materials`
- `UltraTech-Minerals`
- `UltraTech-Circuits and research`
- `UltraTech-Radio power`
- `UltraTech-Power core`
- `UltraTech-Move Component`
- `UltraTech-Shell Structure`
- `UltraTech-EMPRETECTION COMPONENT`
- `UltraTech-Mechanical parts`
- `UltraTech-Material base`
- `UltraTech-Technical component`
- `UltraTech-Fluid systems`
- `UltraTech-Pipes and storage`
- `UltraTech-Chemical intermediate`
- `UltraTech-Final technology`
- `UltraTech-Final equipment`
- `UltraTech-Machines`

Follow-up:

- Avoiding repetition of the same item in the creation column.
- Debug/Created items concentrated on the relevant system columns, Add as necessary `UltraTech-Create debugging`.
- Sort the bar by stage.

---

## 13. JEI with TOP Integrated planning

### JEI

Pre-presentation:

- Basic grinding bed formulation.
- Stage machine research door control formulations.
- Alloy furnace formulation.
- Chemical Response Formula.
- Fluid treatment formulation.
- Machines GUI Left of progress bar open JEI Formula.

### The One Probe

Pre-presentation:

- Current energy sources/Fluid/Item/Calculator Status.
- Machine phase.
- Maintenance value.
- Input/Output face state.
- Current research needs.
- The type and amount of the internal catheter in the catheter.

---

## 14. Recommendations on immediate priorities

### P0: Stability and closed circle

1. Clear All `???` Localize.
2. Scan the source of the purple and black block.
3. All registered squares are identified as having models, stickers, loot, creation bars.
4. The catheter and the machine Capability connection matrix test.
5. Study Right-Key Learning and JEI Door-control.

### P1: Early experience with grinding

1. Animal grinding boards: continue to optimize animal tuning, tracking poles, ropes, feed time, mill feedback.
2. Water trucks: The stickers are closer to real carcass, and the rotation animations match the currents.
3. Windmill: High-air wind, Weather, Openness Realization.
4. Gearbox: GUI does not overlap and input source/output target is visualized.

### P2: The steam phase is closed

1. Low pressure boilers: water consumption, fuel heat, temperature curve dynamic.
2. High-Pressure Boiler: Pressure, Overpressure, Depression, Safety Valve.
3. Steam pipe, Heat and fluid catheters are connected.
4. The mobile energy cacher, SU pipe, gear case form a complete mechanical network.

### P3: Research/Calculator system extension

1. Player Knowledge GUI.
2. Study List Page Break.
3. Each machine independently studies nodes.
4. Machine formulation for real check player research phase.
5. Overheating, durability, cooling units for calculator/storage units.

### P4: Material and chemical depth

1. Crush, Mine washing, Smelting, The alloy furnace.
2. Chemical reactor, Crystal, Centrifugal.
3. Purity NBT Impact Formula.
4. Semiconductor link to circuit board system.

---

## 15. Development of a code-based checklist

Every new system must be checked:

- [ ] Registration ID Steady, Named Unified.
- [ ] Add the right creation bar.
- [ ] `zh_cn.json` / `en_us.json` No `???`.
- [ ] Theres a box blockstate/model/item model/texture.
- [ ] Theres a box loot table.
- [ ] The item has model/texture/lang/tooltip.
- [ ] GUI No text paste, No overlap.
- [ Laughs ] Capitality is in the right direction.
- [ ] DataGen Runable.
- [ ] `gradlew build` Success.
- [ ] Machine-type content run `runClient` to do actual testing.

---

## 16. Next Recommended Development Task

It is recommended that the next steps be carried forward in the following order::

1. ** Early mechanical network connection**: animal grinder / water truck / windmill -  ??  SU pipe - > gearbox - > kinetic energy cacher.
2. ** Study of real access to door control**: recipe or machine placement/use of the inspection player knowledge base.
3. **Clear beam information display**: TOP displays internal catheters and traffic volumes and turns the wrench.
4. ** Phase 7 steam turbine**: real conversion of boiler steam to a stable mechanical output.
5. ** Unified Machine Manual/Knowledge Book**: Each machine GUI can open the machine recipe and description.

# UltraTech Report on the Antiquities Industry and the High Sorghum Bioplastic System

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


Date: 2026-07-08

## Reference repository confirmation

This is based on local warehouses `C:\ASDUST` with `C:\creative-craft` Codes and resources that can be directly seen to extract, Do not write whats not happening as a reference warehouse mechanism.

### ASDUST Anti-Cultural Industries

The ancient systems identified from `C:\ASDUST` include:

- Original process machine `machinecraft`: Includes manual processes such as water processing, mixing, making, etc.
- `simple_kiln`: For brick-burning, pottery, grass-wood ash, lime, etc.
- The ancient chain of materials: mixed sandballs, yellow earth, grass ash, coal balls, raw lime, ripe lime, bricks, bricks, bricks, pottery bowls, pottery cans, clay sun-mocks.
- Acronyms: cassiterite powder, peacock powder, plume ore powder, corroded copper.

UltraTech Putting these elements in a stand-alone module while they are being achieved `primitive`, Register as `PRIMITIVE_INDUSTRY_ITEMS` And the ancient machine, Not dependent on the sorghum, Bioplastics or CreativeCraft Crops.

### CreativeCraft Crops and Steam Fragment

Confirmed from `C:\creative-craft`:

- Sorghum crops, seeds, products: `sorghum_crop`, `sorghum_seeds`, `sorghum`.
- Blueberry Crop, Feed, Output: `blueberry_crop`, `blueberry_seeds`, `blueberry`.
- Golden Zubes and Plantation Resources: `calendula`, `potted_calendula`.
- Vapour power shredder `steam_power_crusher` and associated resources.

UltraTech has migrated sorghum, blueberries, and golden flower stickers.The sorghums in it are two high crop logics in UltraTech and are split into upper and lower scales using the CreativeCraft sorghum phase;Blueberries with CreativeCraft phases;Gold flowers are added to UltraTech as a plantable crop.

## UltraTech

### Crops

- Add `calendula`, `calendula_seeds`, `calendula_crop`.
- The resource is already available in `C:\creative-craft` for sorghum and blueberries.
- Use of golden flowers CreativeCraft Its `calendula.png` Pumping crop phase.
- Fills in crop models, dropsheets, recipe of seeds, creation bar and Chinese English key values.

### Antiquated Industrial Module

Add ancient machine:

- Old-fashioned slurry workstation.
- Ancient earth kilns
- The old-fashioned mill.
- The ancient wood storage tanks.
- The ancient pottery tank.

Add a new ancient processing profile over:

- Yellow earth, impurities.
- Mixing sandballs
- Coal ball.
- Plumbing, ripe lime.
- Bricks, bricks, bricks.
- Toads, pots.
- Cystic powder, peacock powder, round lead ore powder
- Coarse Bronze Sun

### High sorghum bioplastic module

Add a sorghum bioplastic machine:

- High sorghum harvester.
- Sorghum Crusher
- Detachment
- Liquefied reactor
- Sugar cans.
- fermentation jars
- Molecular Dehydration Tower
- Steam blaster.
- Base treatment slots
- Albination system
- Pyrolysis reactor
- A live stove.
- Ethylene Synthetic Tower
- Aggregator
- Ethylene production line
- Synthetic rubber production line
- esterization response sheet
- Swire machine.
- Bioplastic styling machines

Add processing chain:

```mermaid
flowchart LR
  A["Sorghum"] --> B["Sorghum Harvester"]
  B --> C["Sorghum Grain"]
  B --> D["Sorghum Stalk"]
  D --> E["Crushed Sorghum Stalk"]
  C --> F["Starch Slurry"]
  F --> G["Gelatinized Starch"]
  G --> H["Glucose Solution"]
  H --> I["Ethanol Fermentation Broth"]
  I --> J["99.5%Fuel ethanol"]
  J --> K["Ethylene"]
  K --> L["Polyethylene Pellet / Antifreeze / Synthetic Rubber"]
  E --> M["Steam-Exploded Stalk"]
  M --> N["Cellulose Slurry + Lignin"]
  N --> O["High-Purity Cellulose"]
  O --> P["Cellulose Acetate"]
  P --> Q["Bioplastic Pellet"]
  Q --> R["Bioplastic Industrial Part"]
```

## Principle of separation

- The ancient module item is located in `PRIMITIVE_INDUSTRY_ITEMS`, the machine is located in `primitive_*`, processing recipe path `industrial_process/primitive/...`.
- The sorghum bioplastic modular article is located in `SORGHUM_BIOPLASTIC_ITEMS`. The machine is located in the sorghum/chemical namespace and handles recipe path `industrial_process/sorghum/...`.
- The two modules share only the UltraTech General Machine Base Class, menu, screen, recipe sequencer, and do not depend on each other for exclusive items or exclusive machines.

## Authentication

- `node` JSON Parsing: `en_us.json`, `zh_cn.json` All passed.
- `.\gradlew.bat runData`: Through, produce crops, machines, processes recipe, models, stickers, loot.
- Follow-up is still recommended to go to `runClient`: Golden Flower Phase, upper and lower sorghum paste connection, ancient machine GUI, fluid input/output direction.

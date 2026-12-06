# UltraTech Development Log - 2026-07-14

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


## Space debris and relics exploration

This time, the relics of six additional planetary dimensions were explored, and the relics were generated in the existing terrain without rewriting the planet's surface generator.

| Planet | The theme of the remains | Core findings |
| --- | --- | --- |
| Moon | Observed outposts, The crash detector, Ancient Observatory | Lunar Tech Fragment, Titanium Alloy Scrap, Research Data Fragment |
| Mars | Abandoned base, Dry canal, Weather stations | Martian Tech Core, Rare Alloy Scrap, Geological samples |
| Mercury | Mining facilities, Thermal power generation remains | Heat-Resistant Alloy Component, Solar Array Fragment, Radiation Shielding Plate |
| Ceres | Under the ice lab, Drilling platform | Ice Drilling Core, Water ice samples, Carbon meteor fragments |
| Io | Volcanic Observatory, Sulphur collection facility | Corrosion-Resistant Alloy, Sulphur crystal, Volcanic recorder |
| Pluto | Deep space communications station, Polar research facilities | Deep space communications parts, Refrigerated samples, Plutonian Crystal |

- Each site consists of surface exposure structures, underground extensions, entrances, optional barriers and the centre core.
- The minimum space and the resulting density of the relics are determined by the type of planet and are applied to the current surface height.
- `ArchaeologicalScannerItem` Use FE Search for any nearer remains, and adopted `RuinLocator` Return to Target Position.
- `RuinsDetectorBlockEntity` completes the marking near the remains.`RuinExplorationSavedData` saves detected and explored sites.
- `ArtifactAnalysisTerminalBlockEntity` performs time-consuming analysis of unanalytic objects, accesss the results to research data and subsequent recipe unchains.
- (b) The reeking of regenerative metals, wind glass, relic steel, relic circuits, relic cores and relic locks constitute exploratory structural material;Specially designed relic excavation tools to keep special drops.

## Superconductor factory

The superconductor plant after phase 22 has landed on five separate multi-walled structures and is closed to the cryogenic pipeline, magnetic field transducer and superconductor flow platoons.

```text
Cryogenic Thermal Core
  -> Liquid Nitrogen / Liquid Helium
Superconductor Fabrication Zone
  -> Superconductor Circle
Magnetic Field Generation Ring
  -> Magnetic field
Magnetic Confinement Vessel
  -> Constraint plasma
Magnetohydrodynamic Generator Array
  -> FE Back to the factory
```

| Building | Dimensions | Main duties |
| --- | --- | --- |
| Cryogenic Thermal Core | 8 x 8 x 6 | Maintaining cryogenics and providing cooling capacity for production lines |
| Superconductor Fabrication Zone | Three multi-coated lines | Consumption of cooling media and raw materials, Make superconductor loops |
| Magnetic Field Generation Ring | 10 x 10 x 4 | Consort and FE, Output Strong Magnetic Field |
| Magnetic Confinement Vessel | 10 x 8 x 6 | Verify plasma magnetic binding and maintain binding status |
| Magnetohydrodynamic Generator Array | 12 x 6 x 5, Four Channels | Convert plasma and magnetic field to FE |

### Structure and Port

- The five control groups share a multiple-block scan frame, with the structure definition being exported from DataGen to `data/ultratech/multiblock_structures/superconducting_factory/`.
- The construction uses 8-grade structural housing, reinforced housing, venting vents, gearing boxes, circuit boards and input/output warehouse systems.
- `cryogenic_pipe` For low temperature media connections, `magnetic_field_conductor` Transfer magnetic field status, `superconducting_busbar` Provide superconductive energy links.
- Controller checks structural integrity, adjacent ports, cooling media, coil, plasma and FE;Discontinuation of output in the event of a lack of any key link.

### Run closed loops

1. The cryogenic helium provides liquid nitrogen or helium.
2. Superconductor reserve areas consume cooling media and materials and produce superconductor loops.
3. The magnetic field generates a ring-consumption superconductor and FE, and a strong magnetic field.
4. Magnetic restraint containers consume strong magnetic fields and plasmas and establish a binding state.
5. Magnetic hydrogenic arrays consume a constricted plasma and magnetic field, output FE.
6. FE Ill send it back to the factory through the current, Part of it maintains a low temperature and magnetic field system on a continuous basis.

## Mainly achieved location

- `com.halfsword.ultratech.ruins`: Site site, creation, sustainability and world events.
- `SuperconductingFactoryControllerBlockEntity`: Plant controller, structural status, port validation and production cycle.
- `SuperconductingLinkBlockEntity`: Low temperature, magnetic field and superconductive network nodes.
- `ModSuperconductingFactoryStructureProvider`: DataGen structure output for five buildings.
- The corresponding Block, BlockEntity, Menu, Screen, Register, Language, Models, Vest and Recide have closed with DataGen resources.

## Verify Record

The following commands have been completed in the Forge 1.20.1, Forge 47.4.4, Java 17 environment:

```powershell
.\gradlew.bat compileJava
.\gradlew.bat runData
.\gradlew.bat build
```

`runClient` has been initiated to the initialization of resources and audio, and no error was made in loading the current round superconductors, models and structural resources.

Recent Build Product:

```text
build/libs/ultratech-1.0.0.jar
```

## Follow-up inspection and acceptance

1. Five multi-blocks are built on the Survivor Archive to verify structural error tips and port rating.
2. Covers the break in low temperature media, magnetic field break-ups, plasma deficiency, full output end load and FE break-up scene.
3. Long-range scanning, repeat detection, detector marking and analysis end-of-service studies are carried out on six types of planetary relics.

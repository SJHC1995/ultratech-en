# UltraTech Research Terminal 200 Article studies: Star-Fly Narrative, The Kodol main line and full catalogue planning

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


> **Status: Scope and product decisions confirmed; The actual compatibility of starfish is still subject to verification; Not achieved. **
>
> **Revision date: 2026-07-24. ** This revision incorporates the confirmed product requirements of "The magic is part of the industrial backbone" "Research terminal no longer carries the research blueprint" "All studies are shown in the same scroll catalogue" and "Knowledge must be clearly open to research once acquired".
>
> This paper only examines the extent, number, stage location, compatibility boundaries and acceptance rules of tree extension;No Gradle dependent, no registration of Astral Sorcery objects or machines, no recipe generation, no modification of the current archive status.Implementation must be confirmed as applicable Minecraft 1.20.1 Forge Actual module identifier, Release of source and compatible borders.

## One, Decision-making confirmed

1. The total number of studies for UltraTech has been expanded from ** 180** to ** 200**.
2. Added 20 The article is strictly divided into::
   - **8 A purely magical narrative study**;
   - **12 The Entries of the Entries of the Entries of the Art**.
3. The star is here 20 of the article **11 Article(55%)**, Thats"Most of the young":
   - 5 The story of the stars pure magic;
   - 6 The Star of the Faik.
4. Star Fai-chan**Stage 8**Im going to study narratives, But the stage 8-12 No request for Star-Fried Moot, No request for starfish material, Do not bind star-blowing machines or formulas.
5. Starting with phase 13**, Astral Sorcery is gradually bound in the order of "Measure interface control/material  ??  industrial application " .
6. Its not changed **30 Stage, 6 Milestones, 700 Hours, FloPS Separate from energy, Each stage 2 A compulsory feeder**Baseline.
7. In the absence of target magic mod, all bound nodes must be downgraded to a complete theoretical description and cannot lock the 14 phase and the industrial main line after it.
8. **Magic is not a reward. ** The one who takes the slot `magic_integration` Nodes & Normal `key_branch` Full equivalent: Theyre part of the main line, It has to be recorded"This stage of the feeder 0/2, 1/2, 2/2"And the next stage ahead.
9. **Research terminals only management studies. ** The "Schematic of Research" displays and blueprints to unlock commitments are removed from the `ResearchTerminal` study list, details, screening and completion feedback;Independent `BlueprintResearchTerminal`, with the already available blueprint squares and their recipe compatible logic, are not included in the current round, avoiding misdirecting the "no blueprints in the terminal" to delete the global blueprint system.
10. **The default full volume of the research directory is visible. ** Research terminal loads all approximately 200 at once using a single rolling, searchable, filtered virtual list;No more previous/lower page buttons should be used to hide the research entry.
11. **Knowledge-Open research must be explained. ** When the player has acquired all knowledge at a certain stage of the process through a research desk, a knowledge book or a scanning terminal, the terminal must recalculate and clearly show: open, missing, missing, missing, research data insufficient or inadequate;There should be no "no reason for the silence" of "knowledge is fully acquired but research is still open".

## Two, Pre-implementation assessment and identification of borders

### 2.1 verified project fact (2026 - 07 - 24)

This round only plans, evaluates and documents are uploaded, and no changes have been made to Java, DataGen, recipe, dependent or archived data.The results of the current engineering inspection are as follows::

| Item | Verifyed | Conclusion on this plan |
|---|---|---|
| Forge/Java Baseline | `check-forge-env.ps1` Its passed: Minecraft 1.20.1, Forge 47.4.4, Java 17, Parchment 2023.06.26-1.20.1.  | This could be done as currently in the Forge architecture, without environmental barriers. |
| Total current research | `src/generated/resources/data/ultratech/research` is currently ** 180**;The existing research tree audit also includes 180 as a hard baseline. | 200 is a clear data migration task that must be upgraded simultaneously and cannot be simply added to the directory without changing the authentication. |
| Current Magic Main | `StageResearchPlan` Current only phase 16, 17, 19, 26 Map is compulsory `magic_integration` Nodes.  | Stage 8 with 13-15 The stars glamour is not coded yet, Thats right"Planning first, Post-realization"Status.  |
| Current star-blowing dependent | Current `build.gradle` Undeclared Star Fai-related development/Run dependent; There are no starfish in the project API, Item ID Or a formula compatible code.  | Mod ID, Maven Coordinate, Release or API cannot be speculated;Only complete theoretical research designs can be retained here.  |
| Terminal/Phase structure | Existing systems already in place `ResearchKind`, `StageResearchPlan`, `ResearchTerminal` and harmonize the directory of research entries.  | No new parallel system required; Expand existing fields, Phase mapping and terminal status is sufficient.  |

### 2.2 Assessment findings

** Conclusion: The programme is operational but should remain "structured and compatible" for the time being.** 200 The goal will not change 30 Stage, 6 Milestone or 700 Hours, Because of the stage 8, 13, 14, 15 The necessary stairwells are from the existing budget; The remaining new files do not include additional lead time. Existing research catalogues, stage pre-positions and model deficit theoretical downgrading models are also sufficient to carry the extension.

Theres only one real blocker: According to the user"Star Fai"Need to be recognized before its achieved**Actual orientation Minecraft 1.20.1 Forge Target module, modid, Version, Licences and open sources**. Before the item is confirmed,, Any `astralsorcery`, Name of the item, Formula, Reliance on coordinates or API Calles are guesses, Can not write to project. Stage 8-12 The narrative nodes need not wait for confirmation; But the stage 13-15 Its"Applyd"Industrial interfaces must wait for compatibility target verification before landing.

### 2.3 Risks and control measures

| Risk | Tier | Control measures | Adoption of standards |
|---|---|---|---|
| Astral Sorcery bugging to incompatible mod, modid or version | High | (a) The release of source and operation load verification before any dependent, item or recide code;Only theoretical nodes are generated when not verified.  | Both the missing and the primer environment can be activated, No guess ID.  |
| Research by 180 Expand to 200 Back, The old audit still 180 When correct | High | The same submission was made for the update of DataGen, research tree audit, budget audit and catalogue count. | All audits clearly validated 200, with no old constant missing. |
| Stage 8/13-15 Replaced feeder lines leading to the retrogression or jamming of old files | Medium | Retain original study ID; Only new thresholds for archiving that has not yet passed the corresponding stage are implemented.  | There is no remedial course in the archives, and there is no deadlock in the archives without the archives. |
| 200 bar studies make terminal lists page break, hide or difficult to locate again | Medium | Replace the page with a single virtual scroll directory, search and filter;Status determined by single service provider.  | Any entry can be scrolled/searched and show the only reason for the jam. |
| Replace industrial books with magic or increase the night waiting tax | Medium | Stage 8-12 No binding; Phase 13 - 15 is used only as an industrial measurement, control and material conditionalities interface. | FE, FloPS, protection, logistics, existing material chains or re-export. |
| The archive nodes are adding to the total research time | Low | Default for archive and application research 0 Main line budget; Redistribution of costs from the same stage, if required.  | 700 Hourly budget audit is not drifting.  |

### 2.4 Next move after this round is confirmed

1. This planning document is submitted and forwarded as the only scope contract; This round is not coded.
2. Confirm the star-fast-compatible target before its implemented; Confirm that material must contain a public release page, 1.20.1 Forge Loadable Evidence, Actual `modid` Border with Permit.
3. (a) Create independent implementation batches in the order of implementation of section VII, once compatibility targets have been confirmed;Each batch runs `runData`, `build` and studies tree/pacing audits.
4. If the confirmation shows that the target star Faim Models are not legal on this baseline,, Stable Load, Keep 11 The narrative of the Star Fai study and abstract industrial syntax, And will"Applyd"The state continues to downgrade to theory, Do not impose by replacing unknown third-party modules.

## III, Current baseline and target data model

### 3.1 Baseline of current study

As at 2026-07-23, DataGen Its in the catalogue 180 Article studies:

| `kind` | Current number | Semantic |
|---|---:|---|
| `mainline` | 34 | Phase and main device.  |
| `key_branch` | 52 | Key feeder required for phase propulsion.  |
| `magic_integration` | 8 | Four of the current mandatory enchantment industrial interfaces.  |
| `archive` | 86 | Archive, Application instructions and non-stage door studies.  |
| **Total** | **180** | Current audit baseline.  |

Current phase 16, 17, 19, 26 Separated plants, Blood magic, Dragons and endless two obligatory chores. This structure is not deleted; This plan only adds to the early narrative of the star, Stage 13-15 and the gradual binding of the, And the other additional files on the magic industry.

### 3.2 Target Number

The target structure after implementation is as follows::

| `kind` | Target Number | Change | Annotations |
|---|---:|---:|---|
| `mainline` | 34 | 0 | No additional parallel phase.  |
| `key_branch` | 46 | -6 | The six common feeder lines for phase 13 - 15 are replaced by Astral Sorcery, which is to be repaired;For phase 8 two general-purpose feeders read phase Astral Sorcery |
| `magic_integration` | 14 | +6 | Phase 13 - 15, each of two Astral Sorcery industrial binds. |
| `archive` | 106 | +20 | Retain the replaced generic theory and carry the additional non-mandatory narrative and applied research. |
| **Total** | **200** | **+20** | Total only acceptances and acceptances of the research catalogue.  |

"Replace"Its not the same as deleting old research: Previous stage 8, 13, 14, 15 The general theory must be converted to an archive study, Retain its statement, Historical archiving compatibility and readability; Add a new star node to assume the original sub-sink. The total would therefore add a net 20 instead of replacing the old node with a new node.

### 3.3 Recommended data field

No parallel research system for Star Fai alone. New node follows `ResearchEntry` and DataGen research dossier, adding only auditable categories:

| Fields | Example: | Purpose |
|---|---|---|
| `kind` | `key_branch`, `magic_integration`, `archive` | Continue to interpret the hyphenation of the propulsion by existing research terminals.  |
| `research_class` | `arcane_narrative`, `magitech_application` | Distinguishing between pure narratives and science-magic combinations without both being disguised as recipe doors. |
| `integration_family` | `astral`, `botanic`, `hematic`, `draconic`, `avaritia` | For filtering, Archives and audits.  |
| `binding_phase` | `theory`, `adapter`, `process` | 8 - 12 without binding, phase 13 starting gradually binding. |
| `required_mods` | Empty list or actual star-dray module identification to be confirmed | Show pure theory when missing, Not as a hard lock.  |

If the existing dossier is not suitable for adding fields, allow the four to be written to `details`/archiving text and to be analysed by a study tree audit;A second set of player research files should not be created for classification presentation needs.

### 3.4 Study of end-of-service functional boundaries and information architecture

The research terminal should be a "routing station" rather than a general catalogue that combines research, machine recipe, blueprint lists and page-by-page navigation.After implementation, it presents only the following information directly relevant to the study:

| Regional | Fixed content | Re-emerging content |
|---|---|---|
| Top Status | Current stage, open research, completed, secondary completion, current FloPS/ data status. | Page, Turn Page Button.  |
| Left Directory | Virtual scroll list of all studied; By stage, type, main line, mandatory feeder, science-magic, archive, researchable, screened. | "Current Page Only"Interrupted list.  |
| Right Details | Title, stage, type, family affiliation, pre-position, pure theory/application, cause of obstruction, description of industrial capacity after completion. | Study blueprint cards, Blueprint output, Blueprint pick-up entrance.  |
| Bottom Actions | Action, Go on, Cancel Research; Position missing pre-or next target.  | Blueprints are turned over, blueprints receive or reward the blueprints as research is completed. |

"All Show" does not require all 200 cards to be drawn on screen at once;It requires that all entries be scrollable in the same continuum, searchable, filtered and no page breaker threshold.Realize should re-render and scrollbars with existing list, Not for 200 Article study copying 200 Set button.

### 3.5 Knowledge acquired into open-State contracts for research

Research usability must be driven by a single service-end determination, with terminals, books, scanning terminals and chat tips only reading the same results.It is recommended that the status be reduced to the following cross-cutting priorities::

1. `COMPLETED`: Player has completed a study;
2. `IN_PROGRESS`: The research is advancing;
3. `AVAILABLE`: Knowledge, pre-position, phase and resource requirements are met and can start;
4. `MISSING_KNOWLEDGE`: Lack of material or mechanical knowledge and the specific localized name of ID/;
5. `MISSING_PREREQUISITES`: Knowledge is complete but lacked main or two essential support lines;
6. `INSUFFICIENT_RESEARCH_DATA`: All ahead but insufficient research data;
7. `INSUFFICIENT_COMPUTE`: Research data are sufficient but not sufficient for FloPS or terminal;
8. `THEORY_UNAPPLIED`: The study is complete and progress is taken into account, but compatible with the mod is not loaded.

The contract is both a rehabilitation standard for the issue of "why is there no open research after full knowledge is acquired" and the only source of explanation for the subsequent automated testing;UI cannot speculate or reset another pre-logic logic.

## Four, 20 Quota matrix for new studies

### 4.1 A pure magic narrative: 8 Article

| Serial number | Recommendations ID | Stage | Family | Secondary syntax | Tie Status |
|---:|---|---:|---|---|---|
| 1 | `astral_sky_observation` | 8 | Star Fai | Dome observation: for the first time in the age of heaters, the sky, cycles and measurable light. | Pure theory; Retrenched sub-train 1.  |
| 2 | `astral_starlight_folio` | 8 | Star Fai | Star Faizal: Converting natural observations into a reviewable engineering record.  | Pure theory; Retrenched sub-train 2.  |
| 3 | `astral_lunar_log` | 9 | Star Fai | Monthly run-in records: the time window is a production planning factor, not a random punishment. | Archive; No binding.  |
| 4 | `astral_seasonal_ephemeris` | 10 | Star Fai | Seasonal calendar: Establish narrative links between fuel, climate and long-term plant maintenance. | Archive; No binding.  |
| 5 | `astral_constellation_archive` | 12 | Star Fai | Constellation archives: conceptual preparation for observation, calibration and control in the subsequent grid phase. | Archive; No binding.  |
| 6 | `botanic_living_energy_chronicle` | 16 | Plant | Lifecapable archives: the narrative boundary of growth, transformation and industrial responsibility. | Archive; Missing Model Readable.  |
| 7 | `hematic_vitality_ledger` | 17 | Blood magic | Lifebook: Emphasis on safe supply, measurement and recovery, not a tax on sacrifice materials. | Archive; Missing Model Readable.  |
| 8 | `draconic_field_legend` | 19 | Ryu-seok | High-energy field legend: Writes the risk, diagnosis and recovery of extreme energy into a readable history. | Archive; Missing Model Readable.  |

The first five are at the stage of the star 8 Its starting to appear, But only to change the narrative and end-direction, No change phase 8-12 Formula, Machines, Materials, Energy or module dependent.

### 4.2 Coding together: 12 Article

| Serial number | Recommendations ID | Stage | Family | `binding_phase` | Stage role |
|---:|---|---:|---|---|---|
| 1 | `astral_photometric_calibration` | 13 | Star Fai | `adapter` | The Astral Sorcery observation is translated into a readable syntax for grid and research instrument. |
| 2 | `astral_starlight_bus` | 13 | Star Fai | `adapter` | Create a controlled Star Fai industrial interface; No circumvention of FE, FloPS or protections are allowed. |
| 3 | `astral_constellation_control` | 14 | Star Fai | `adapter` | Constellation control is interpreted as a grid load, transmission and stability hint. |
| 4 | `astral_lens_annealing` | 14 | Star Fai | `process` | The optical whole map is available in the syntax of the existing silicone, optical and precision components. |
| 5 | `astral_celestial_material_conditioning` | 15 | Star Fai | `process` | Conditionalized Astral Sorcery materials into established routes for optical voltage, precision manufacturing and upgrading of research terminals. |
| 6 | `astral_observatory_contract` | 15 | Star Fai | `process` | (c) Validation of stable operations, data contribution and re-export with observation contracts. |
| 7 | `botanic_mana_heat_exchange` | 16 | Plant | `process` | The existing active energy interface is supplemented by a heat exchange and recovery description. |
| 8 | `botanic_catalyst_reclamation` | 16 | Plant | `process` | Clear for flowering catalysts to have recovered or lower-graded exports.  |
| 9 | `hematic_essence_metering` | 17 | Blood magic | `adapter` | Completing crediting, buffering and decommissioning diagnostics for life-precision interfaces. |
| 10 | `hematic_entropy_recovery` | 17 | Blood magic | `process` | Create a semantic restoration for entropy or non-activated material.  |
| 11 | `draconic_flux_instrumentation` | 19 | Ryu-seok | `adapter` | (c) Access to existing controllers for observation, locking and failure signals from high-density sites. |
| 12 | `avaritia_compression_interlock` | 26 | infinite | `process` | The final pre-creatures are replenished with stabilization, maintenance and restoration constraints. |

of which no 1-6 The strip is starfish, The new research is part of the project 30%, The new science demon 50%, New Star Fai study 55%. Stage 13-15 The six starfish replaces the corresponding general compulsory feeder; They are essential links to the main industrial line, not to the evaporable branches of magic.The remaining six exist in the form of an application of the archives, without adding additional phases.

## Five, Stage 8-15 Rule on replacement and reservations

### 5.1 Stage 8: Only in narratives, Do not bind to the pattern group

Two general feeders at 8 remain of heat, gradient and maintenance value at this stage.On implementation:

1. (a) Retain the two original feeder lines to `archive`, without deleting ID and without deleting the historical archive text;
2. Use `astral_sky_observation` with `astral_starlight_folio` Occupation stage 8 Two key feeder slots;
3. Two new nodes do not write actual Astral Sorcerymod depend, do not produce Astral Sorcery items recipe, and do not require players to install Astral Sorcery;
4. Phase 9 mainline continues to check only the existing rules of " Phase 8 both branches completed " , so there are no deadlocks in the old archive and missing model environment.

### 5.2 Stage 9-12: Narrative progress, No increase in industrial taxes

Stage 9-12 The three star-blowing files are available only at research terminals"Next target"Language: Time, Observation, Maintenance cycle, Optical preparation and data sampling. They cant:

- Rewriting of existing structures for internal combustion engines, gas turbines, heat or current switching stations;
- Forced players to collect star-blowing objects;
- Existing books that replace steam, fuel, compressed air, FE or FloPS;
- The waiting for a return to exports is made by "waiting night" or "waiting day" .

### 5.3 Stage 13-15: Progressive binding

Stage 13, 14, 15 Two stars each `magic_integration` Sub-lines. The order of the advance must be:

```text
Stage 8-12: Narrative and observation language
  -> Stage 13: Measuring interfaces and controlled translation
  -> Stage 14: Electricity grid/Optical control
  -> Stage 15: Material conditionalities and observation contracts
```

Tie does not allow Star Fai to bypass industry. At each stage, the existing industrial base is required as the primary consumer:

| Stage | Existing industrial carry | Prohibited Design |
|---:|---|---|
| 13 | `dc_converter_station`, grid protection, research terminal power supply | Replace it with starfish FE Conversion or no-cost generation.  |
| 14 | `ac_substation_tower`, copper wire, insulation, instrumentation | Skip transmission loss, Load and Protection.  |
| 15 | `photovoltaic_matrix`, Silicon, Optical/Physical | The whole silicon and the encapsulation chain is replaced by magic material.  |

## Six, Budget, Compatibility and archiving constraints

### 6.1 700 Hourly budget

- Stage 8, 13, 14, 15 New mandatory node uses the existing replacement feeder 25% + 25% Phase budget.
- The remaining 12 new files/application studies do not generate new phase budgets, increase the main line FloPS requirements and do not change the total 700 hour budget.
- If it is to be hoped that the archives nodes will be time-consuming in the future, it will be necessary to first allocate significantly and rerun the budget audit from the existing archives or the main line budget at the same stage;No time will be allowed to slip.

### 6.2 Degraded missing model

The actual mod identification, version and source of Astral Sorcery must be separately identified before implementation.Before confirmation, Stage 13-15 The only research data that can be used is"Candidate Compatibility Interface"Expression, No hard-coded guessed items ID, Label, Formula, API Or rely on the coordinates.

We must respect it after confirmation:

1. Completed Astral Sorcery studies show "pure theory/unapplied" in a missing model environment, but are counted as feeder;
2. (a) The completed study automatically converts to "applied" without duplicate fees after the installation of the corresponding mod and the restart or reloading of the data;
3. Compatibility is only possible through `IntegrationMode.has(...)` or the existing compatible door at the equivalent price.
4. Do not copy third-party recipe, task text, values, script, language or asset.

### 6.3 Old Archive

- Overstepped 8, 13, 14, 15 Old archive does not force new nodes;
- (a) The archiving that did not pass those stages proceeded in accordance with the new double-line rule;
- The original generic theory, changed to an archive, must retain readable text and original research ID;
- Do not delete the player ' s research records, do not retreat from the unlocked phase.

## VII, Order of implementation

1. **Reliance on authentication**: Confirming target star Faim Model 1.20.1 Forge Version, modid, Licence, Published Source, Development of environmental loading and missing behaviour.
2. **Study Directory Extension**: Yes `UltraResearchCatalog`, `StageResearchPlan`, DataGen dossier , and then click the 180 Adjust to 200.
3. **Phase slot migration**: Stage 8 and phase 13-15 The old General Service feeder was converted to a file; New Node takes the original slot.
4. ** Terminal presentation**: Add "Preception / science-magic combination" "Astral Sorcery" and "Theory / applied" filtering and detail description;Keep all researches presented on the same page.
5. **Terminal Condense**: Delete `ResearchTerminal` All the research blueprints inside UI, button, Clinding and Blueprint Unlock Text; Change the directory to a continuous scroll/search/screening, and proactively refresh the UA status after the completion of knowledge.
6. ** Compatible portal**: Add a binding process description or existing controller portal after confirmation of dependence;Stage 8 - 12 does not add any actual bindings or re-introduce blueprint displays in research terminals.
7. ** Audit and migration**: Extension of research tree audit, budget audit, research usability audit and old archiving for future compatibility validation.

## VIII, Receiving and inspection list

- [ ] `src/generated/resources/data/ultratech/research` just happens to be 200.
- [ ] Add 20 Its just right 8 Article `arcane_narrative`, 12 Article `magitech_application`.
- [ ] Star Fai is adding 20 Its just right 11 Article: 5 Rule, 6 The leprechauns.
- [ ] Stage 8 Two new stars no real model dependent, No star-blake formulation or item requirements.
- [ ] Stage 9-12 The Star Fai research is a non-coeded file.
- [ ] Phase 13 - 15 each has two Astral Sorcery mandatory feeders and its industry carries the corresponding grid, control/optic, optical/precision routes, respectively.
- [ ] Two essential secondary lines are still required at each stage; Stage 9, 14, 15, 16 The main line is not to bypass the two branches of the previous phase.
- [ ] All magic nodes that assume the slots during the phase are considered as essential links in data, service-end prepositions and terminal states.
- [ ] There are no dead locks when the Star-Feating Moot is missing; Study Auto-Application completed after patching.
- [ ] `ResearchTerminal` no longer displays, awards or promises to study blueprints;The stand-alone blueprint system is available without being influenced by the current round.
- [ ] Terminals present all studies in a single scroll directory;Search and filter not missing entries through page breaks.
- [ ] Yeah"Knowledge is complete"Phase study, Well be in a state of emergency `AVAILABLE`, `MISSING_PREREQUISITES`, `INSUFFICIENT_RESEARCH_DATA`, `INSUFFICIENT_COMPUTE`, `IN_PROGRESS`, `COMPLETED` or `THEORY_UNAPPLIED` One of them, And show the corresponding cause.
- [ ] 30 Stage, 6 Milestones, 700 Hours, 17 Industrial routes, 20 Industrial connection does not drift.
- [ ] `runData`, `build`, Research tree audit, Progress audit, The prototype formula was approved.

## Nine, Not Target for this Round

- Do not install or declare star-fails dependent at this planning stage.
- Do not add Astral Sorcery machines, articles, squares, fluids, recipe or third-party assets.
- Dont write Star Fai into a phase 8-12 and materials tax.
- The list of studies is not replaced by a blueprint list in `ResearchTerminal`, nor are the unsatisfied studies hidden in page breaks.
- Do not delete any of the original generic theories, Old research ID, Player Archived Data or User File.

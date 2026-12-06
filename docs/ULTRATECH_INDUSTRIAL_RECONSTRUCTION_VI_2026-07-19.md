# UltraTech Development Log - 2026-07-19: Industrial Reconstruction VI: Double-routing formula and unified energy books

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


## Whats this round gonna do?

The industrial chain can be long, but players should not be allowed to stop because of information gaps, single routes or dead by-products.The current round of the existing industrial route beams into a structure "retroactive, alternative route available, clear for recovery and export" and a uniform internal energy ledger check to see if the energy supply is sufficient to support a group of actual plants.

The established panel, card layout and decoded animation of the research terminal were not altered.Player Still GUI, JEI and Tooltip I saw it SU, Steam, Fuel, FE and FloPS; `IEU` exists only in the development-period audit and generation report and will not become a new game unit.

## Double-routing formula

Six sets of key material routes now have a pair of complementary definitions:

| Industrial chain | Capital/High-purity route | Resources/Cycle route |
|---|---|---|
| Minerals | Direct thermal metallurgical and stabilization refining | Scan, ELECTRONIC AND INTRODUCTION |
| Fuel | High heat value, Shorter logistics fraction routes | Biomass, Residues and by-product gas cycle |
| Polymer | Chlor-alkali-Steady Quality Route for Alkyl | The resin and biopolymers route |
| Industrial gases | Air splits and pure gas supply | Chemical by-product gas purification recovery |
| Purity | Vacuum/High-temperature energy route | Wet-to-purification and low-purification retort recovery |
| Final Substances | High-energy response main line | Waste recycling aids |

The main product of the two routes uses the same material labels, so the main line does not require the player to maintain both plants at the same time.The characteristic by-products of each route are retained as an optional late-stage entry, providing 20% throughput, recycling rate or parallel proceeds, without becoming a stage threshold.

This round has dropped the contract to a searchable data: six groups of 12 variants have been bound to a real-generated recipe and have stated their real or fluid products.DataGen will generate `route_materials/*` articles/fluid labels;The recipe template validation will also check for recipe presence, product is consistent with the declared endpoint, and endpoint is entered into the corresponding label.This route is no longer a "alternative" to be written in the notes only.

The shared items label is now entering the actual main line formulation, Not just in audit metadata: Mineral feed for roller, Polymer feed for drying and colouring masons, High-purity feed for man-made graphite, Final prefabricated feed for feedback matrix and full integration mode terminal compression. Players can choose one of the same stages of the course, without losing the main line access to the recipe entrance by choosing the wrong feedstock route.

Fluid routes deliberately preserve physical boundaries. Fuel and process gases are shown as parallel sources for the same phase in JEI, Tooltip and the audit, but do not erroneously mix diesel, palm biodiesel, compressed air or CO2 recovery into the same type of input.Only physical equivalents of solid intermediates are shared when using running labels;This does not make "any fluids can replace any fluids" by "optional routes".

## Energy books

The internal books are accounted for in a uniform way by `IEU` (Industriat Energy Unit):

- `1 FE = 1 IEU`
- `1 SU = 4 IEU`
- Low-pressure vapour, high-pressure vapour, thermal fluid, chemical fuel, nuclear fuel and fusion fuel have clear heat carriers.
- All conversion files record efficiency, heat dispersion demand and by-product exports;The efficiency is fixed below 100% and the recycling chain is always lower than the main chain.

Define one in every three stages"Standard industrial module": 4 Taipei main processor, 1 Logistics equipment, 1 Recycled equipment and equipment 1 Public works equipment. Its peak load is marked as `L`, Recommended continuous supply fixed `2.5L`, Normal loads not exceeding rated energy 80%, and keep at least the rated load 10 Minute buffer. The recommended continuous capacity for each generation of energy upgrades has increased at least tenfold.

The stage core machine Tooltip Now, well use their primary energy units to show these two targets, For example: `FE/t`, `SU/t`, Steam, Chemical fuel, Nuclear fuel or fusion fuel. The player does not need to see `IEU` or to judge directly the continuous supply and the 10-minute buffer that the plant should prepare for this stage before the expansion.

Research algorithms remain a stand-alone path, with all players 'visible text being unified to `FloPS`.Formatters are displayed by value `1,256 FloPS`, `1.2K FloPS`, `3.4T FloPS` Waiting for readable format; No more FE, SU or internal thermal books will be mixed.

## The factory expansion orgasm

Phase 1 - 30 each of three phases corresponds to a core facility contract: mechanical transmission station, steam workshop, fuel refining island, electrochemical grid centre, precision assembly park, high-purification material plant, isotope cryogenic complex, superconductor fusion field, quantum material casting plant, and cosmic terminal mega-companion.

Each facility records two old-age core components, first-time energy start-up, representative controllers and recycling exports.Old machines are not simply eliminated but continue to participate in higher-level plants as preheating, pressure, cache, recycling or logistics support equipment.

## Failure recovery

Industrial treatment follows the rules of recoverable partial loss:

- Refuse to start before startup without materials, No resources.
- (a) Only loss of 12.5% is locked in the base when power is lost, instability or supply is cut;Energy entered not returned.
- The failure is recovered from low-grade materials of 80%, the rest entering the shielded ceramics, fillings or sealing of the exit.
- Output jams suspend the process and do not continue to consume input or energy.

The syntax of the state is: stand-by, short-soft, waiting for energy, running, jamming, instability and danger.JEI route card, items Tooltip, research recommendations and audit information used data from the same source.

## Current round of validation

- `runData`: Pass; Generate energy books, route variant information, research files and resources.
- `build`: Pass.
- Recipe climate, progress audit, review template, language keys and industrial resource check: passed.
- `FloPS` Text Format Check: Pass; Java, the handwritten language file and the resulting language file found no old writing or error.
- Audit reports: 152 Article studies, 20 Industrial link, 3,569 Artigraded formulation; Risk label is zero.
- Double-routing: 12 / 12 variants hit real recipe and shared product labels;The four shared items labels have a main line consumer.
- 14 source material icons for Integration V have been incorporated into DataGen to avoid the client missing map position.

- `runClient`: complete registration freeze, reloading of resources, JEI configuration loading and texture image construction;No missing UltraTech / JEI anomaly or UltraTech missing.
- The final client returns the current round to complete the same resource reloading, registration freeze and JEI image construction;Local Realms authorized and original sound environment warning does not affect UltraTech loading.
- Research terminal resources remain under protection and have not been rewritten for the current round.

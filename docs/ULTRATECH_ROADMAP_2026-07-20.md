# UltraTech Roadmap - 2026-07-20

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


## Todays iterative target

The experience of turning the already operational industrial chain, research and recipe data into a player who can understand, learn, convert and continue**.No new isolated machines or fiction shortcuts are added and priority is given to closing the player path between pre-existing and intermediate- and post-research terminals.

This day s baseline fixed to:

- Minecraft 1.20.1
- Forge 47.4.4
- Java 17
- Parchment 2023.06.26-1.20.1

## Landed: The first part of the research experience is closed

### 1. The research request will not be expanded indefinitely by UI

The deployment and validation of the request is done in the syntax of the "renewing of the current gap by source" and not in the form of a cumulative and repeated request.This opens the interface, refreshs the state or repeats the validation does not keep the requirements of the FloPS for the same machine up and down.

### 2. The research terminal first shows the main line

The research terminal retains the full study, immediate research, and three local screening models for the main line phase.Use the "mainline phase" default to avoid the player not knowing the next step at the beginning of the flat-down research catalogue.

### 3. Pre-knowledge books become transportable research vehicles

Eight simultaneous-stage pieces of debris from the wood table were studied, with a blank book of knowledge, and random knowledge was no longer directly entered into the player ' s archive;Now it's written into a book of "Knowledge Books" with a stable knowledge of ID.

The book of knowledge has two complementary uses:

1. ** Right-click learning**: entry of the subject in the book into the player ' s personal knowledge base;Books are not consumed and are suitable for reading, collection and subsequent digitization.
2. **Scanner terminal digitized**: Consuming knowledge books, - Put it on"Next stage of the main line study costs"Its 5% Writing to Player s Research Cache. Research terminals still consume FloPS to complete the study, so the knowledge book is an acceleration material for the exploration of lateral computational studies in the forward period rather than a panacea key that bypasses energy, algorithms or pre-conditions.

The scanner retains the original phase 5+ study decoded data path;The book of knowledge uses the same input slot, but does not occupy the relics/trade information slot.

## Next stage(Prioritize)

### P0: Visual"Next target"

A player-visible target card is generated for each three-stage core facility:

- Old bottlenecks addressed by the facility;
- Two old-age inputs that need to be retained;
- First start of input and ongoing operation constraints;
- Main product, By-product and failure to resume export;
- JEI, Tooltip, Research Archives and Facilities GUI

Acceptance and acceptance: From the point of view of any phase of the research interface, the player can also know the next core machine, a key package and the current conditions that are lacking without looking at the outside Wiki.

### P1: Explanatory feedback on progress of research

The research terminal, scanner and calculator broadcast terminal are shown in the same player status display:

- Current research objectives;
- The Cache Increase of Digital Knowledge Books;
- Current FloPS request, provided with minimum running thresholds;
- Distinction between Cache, Calculus, Energy, Pre-adequacy.

Acceptance and acceptance: The same study will not produce contradictory progress or demand figures in the three interfaces.

### P2: Plant restoration and route feedback

Continue to translate existing industrial routes into operational recovery information:

- (a) Five states of lack of materials, energy, full output, stoppage, instability;
- Each of these states gives a recent recovery exit;
- Each alternative route is clear "when replaced, when accelerated and when recovered".

Receiving and inspection: Route audit, JEI card is consistent with the same input/output/recycling logic for the running machine.

### P3: Version of the analysis collection and migration

Each round involving player state, study of ID, recipe endpoint or resource modification must be maintained simultaneously:

- SavedData Version and Migration Policy;
- Research generated/Formula audit;
- Language Keys, Model, Texture Check;
- Minimum client regression log.

Acceptance and inspection: Once the world has been updated, the studies, knowledge and computation requests completed will not be lost or replaced.

## - The evidence of acceptance on this day

- Forge has passed an environmental check confirming Java 17, Forge 47.4.4 and the root directory of the project.
- `runData` is passed and the knowledge book model and the Chinese/English language key are generated.
- Force re-enforcement `build` Pass, Additional items, Menu, Screen and Creative Page Code compiled successfully.
- Language key check passed: `en_us` and `zh_cn` are both missing.
- Client starts forge registration, resource reloading, font loading, recipe loading;The network authorizes the one Probe configuration of the Hot Update Warning to be an external environment item and is not attributable to the UltraTech logic.

## Current round of risk and subsequent hand-held

Autobuild and load client resources overrides registration, models and languages, but the following hand-inspections still need to be completed in the interactive world:

1. Whether the log-table article displays the corresponding knowledge name after writing;
2. Whether right-key knowledge books only add personal knowledge to the first record;
3. (a) Whether to scanned the book and increase the cache/pace visible at the research terminal after scanning it;
4. (a) Whether to scan for the consumption of knowledge books when the calculator is fully in place;
5. The original phase of 5+ studies whether the data decoder and relics/trade information thresholds remain unchanged.

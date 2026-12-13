# UltraTech quality review and first-playtest plan

Review date: 2026-12-06, Asia/Taipei.

## Scope and evidence boundary

- Repository: https://github.com/SJHC1995/ultratech-en.
- Reviewed base: `c6685d8f1cc9008feccaa62a1fe22a64c4f607aa`.
- Local working branch: `codex/stabilize-first-playtest`.
- Platform: Minecraft 1.20.1, Forge 47.4.4, Java 17, Parchment
  2023.06.26-1.20.1. No platform or dependency upgrade was attempted.
- This is a focused review, not a claim to have audited every machine or played
  through all 30 stages. The baseline contains 679 Java source files and 2,500
  generated recipe JSON files. Content volume is not completion evidence.
- No player saves, protected textures, registry IDs, NBT keys, stage budgets,
  energy/FloPS boundaries, or release credentials were changed.
- No commit, push, hosted CI execution, release, or publication was performed.

## Confirmed defects addressed locally

### Research-table assembly destroyed surplus input books

`ResearchWoodenTableBlockEntity.assembleRandomKnowledge` accepted a normal stack
of blank knowledge books or vanilla books, then replaced the entire stack with
one knowledge book. With 64 input books, 63 disappeared. This was not a recipe
cost: only one book is needed to produce the existing single output.

The fix copies and shrinks the input stack by one, preserves its NBT, keeps the
knowledge-book output in the existing slot, and returns the remainder through
the existing player-inventory/drop pattern. A full inventory drops only the
uninserted remainder. Fragment requirements and knowledge selection are intact.

### A rejected tree tap could still deposit fluid

`IndustrialProcessMachineBlockEntity.harvestTreeResource` previously executed a
fluid fill before checking whether the whole harvest fitted. An output with
only 100 mB free accepted part of a 200 mB harvest and returned failure. The
caller therefore did not apply the successful-tap tool cost, and recovery did
not start. A zero-yield request also counted as a successful harvest.

The fix rejects nonpositive yield and simulates capacity before committing the
full deposit. Blocked output remains unchanged; tapping can resume after space
is freed. Successful harvest recovery still uses the existing persisted state.

### Missing optional mods generated 512 false recipe errors

An isolated core server reported 512 `runtime_recipe_missing` findings for
extended-agriculture recipes. For example,
`ultratech:fusion/extended_agriculture/supremium_quantum_dot` has Forge
`mod_loaded` conditions for `mysticalagriculture` and `enderio`. Neither was
installed in that profile, so Forge correctly omitted the recipe.

The generated manifest includes the dependency list, but its default
`expected_runtime=true` bypassed dependency eligibility in
`RuntimeRecipeVerifier.loadManifest`. Runtime expectation now also requires all
declared dependencies. Core recipes remain mandatory, and installed integration
recipes remain subject to serializer and presence checks. The manifest and
actual recipe conditions were not edited to hide errors.

### Standalone checkout validation depended on excluded companion sources

`verify-generated-zh-cn.ps1` required an `AiImageAudit/` source tree that this
repository intentionally excludes. It now validates the exact tracked runtime
artifact, `libs/AiImageAudit-1.1.0.jar`, and also checks companion sources when
present. Missing evidence, missing locale files, and mismatched English aliases
still fail. There is no silent companion skip.

### English/ASCII checks missed invisible corrupt control bytes

`REPO_RULES.md` contained literal backspace and bare carriage-return bytes.
These are ASCII, so the previous non-ASCII check did not detect them. The
document was repaired and the scanner now detects invalid controls and bare
carriage returns. Normal tabs and line endings remain valid. Standard form-feed
page breaks in license files are preserved; the license text was not rewritten.

## Regression coverage added

`scripts/tests/test_repository_checks.py` uses Python's standard library and
PowerShell. Its 15 cases cover source scanning, decoded/escaped untranslated
text, invisible controls, normal line endings, license page breaks, and
companion locale verification with and without source trees.

Real Forge GameTests cover:

1. Returning 63 surplus blank books from a stack of 64.
2. Returning vanilla books without losing custom NBT.
3. Keeping the one-book/eight-fragment recipe cost unchanged.
4. Dropping only the surplus when the player inventory is full.
5. Rejecting incomplete fragments without consuming inputs.
6. Rejecting partial fluid deposits and recovering after capacity is freed.
7. Persisting successful tapping recovery across block-entity NBT reload.
8. Rejecting zero-yield tapping without changing recovery or stored fluid.
9. Checking every optional dependency while retaining core recipe eligibility.
10. Comparing the actual server RecipeManager with the generated manifest.

The tests use an isolated `run-gametest/` world, real registered blocks, items,
fluids and server code. The Forge fake player avoids a real login/network
connection. GameTest classes are excluded from the distributable jar. Passing
these cases does not establish correctness of all automation or multiplayer.

The new GitHub Actions workflow runs repository tests, DataGen, locale/research/
progression checks, a build, and the headless GameTests. It has read-only default
permissions, does not persist checkout credentials, and pins actions to commit
IDs. This workflow has not been run on GitHub.

## Verification record

Local logs are under ignored `tmp/repository-review/`. Final outcomes are
recorded below after execution; a pending entry is not a pass.

| Check | Result / evidence |
| --- | --- |
| Exact platform check | Passed on the new checkout, Java 17.0.20 |
| Unmodified offline baseline build | Exit 0; `baseline-offline-build.log`; Gradle `test` had no sources |
| Corrected pre-fix GameTests | Exit 1; 5 of 8 failed for surplus-book loss, partial fill, and zero yield; `gametest-red-corrected.log` |
| Python repository regressions | Exit 0; 15 passed; `repository-tests-final.log` |
| Post-fix build and 10 GameTests | Exit 0; all 10 passed; 8m 34s combined build/server run; `gametest-green.log` |
| Runtime progression audit in the core server | Zero findings after the fix, compared with 512 false missing-recipe findings before it |
| Locale alias and language-key audits | Both exit 0; zero missing language keys; tracked companion JAR checked |
| Research and progression audits | Both exit 0; 194 research entries, 30 two-branch stages, 6 milestones, 700 design hours, zero structural findings |
| Asset shape/presence audit | Exit 0; 17,125 PNG files checked across authored and generated roots (not a unique runtime-texture count) |
| Full authored-text audit | Exit 0; 22,118 text files, zero findings; `text-final.log` |
| Local DataGen rerun | Not run in this runtime-only patch; existing generated resources were audited; CI DataGen execution remains unverified |
| Isolated client smoke check | Exit 0; reached and visually inspected the English main menu, then quit normally; 2m 1s; `client-smoke.log` |
| Hosted CI and full optional-mod stack | Not run |

Initial online dependency preparation encountered a Mojang connection timeout.
The dependency-cached build succeeded offline. Headless GameTests omit
`downloadAssets`, which is unnecessary for server logic. Network availability
must not be misreported as a successful fresh-machine bootstrap.

The client used `run-quality-review-20261206/`, not the player's normal `run/`
directory. It loaded Forge 47.4.4 and reported seven loaded mods on the menu.
This was a startup/menu check, not a survival playthrough or machine-screen
interaction test. Logs include nonfatal vanilla sound/shader warnings, a Forge
update notice, and a Realms authorization failure for the development login.
These were not suppressed or treated as proof of authenticated multiplayer.

## Next priorities: make one complete experience before adding more content

The following are recommendations, not implemented features or measured player
feedback. Keep the 30-stage design, but prove a small playable slice first.

### Priority 1: a first-session route through stages 1-4

Create a survival acceptance route from a fresh world to the first working
production chain and early research unlocks. Record the real input items,
acquisition sources, prerequisites, generated outputs, power connections and
time spent. A new player should not need an administrator command, developer
knowledge, or a companion source tree to finish the route.

Acceptance evidence should include the seed/profile, recipe IDs, a reproducible
save, actual times and the exact point where testers needed outside help. The
700-hour figure remains a design budget, not an observed completion time.

### Priority 2: explain why a machine is not working

Expose precise blocked reasons: missing ingredient/fluid, insufficient energy,
unmet research, invalid biome/structure, blocked output, or wrong connection.
Use the existing synchronized menu/data architecture and English language keys.
Do not present all failures as an idle progress bar. Test GUI scaling and long
names in game rather than assuming generated text fits.

### Priority 3: make automation and recovery contracts explicit

`IndustrialProcessMachineBlockEntity.getCapability` currently exposes the full
item handler on every side; fluids distinguish the bottom output from other
input sides. Review and document item insertion/extraction behavior before
changing it, because existing factories can depend on the current contract.

Its normal processing loop also resets progress on an unavailable recipe or
failed run condition. Decide per mechanism whether interruptions should pause,
reset, or consume something. Test blocked output, power loss, chunk unload and
save/reload. Do not globally change these semantics without deciding the cost
and migration consequences.

### Priority 4: profile a real factory instead of optimizing by intuition

The industrial recipe lookup filters the machine's recipe type while operating.
Measure representative factories before introducing caching or indexes. Capture
machine count, active/idle ratio, tick time, allocations, save time and chunk
boundaries. Preserve resource-reload invalidation and multi-recipe matching if
indexing becomes justified. No performance improvement is claimed here.

### Priority 5: keep integration and release claims evidence-based

Run a matrix for the isolated core, selected supported integrations, and a
dedicated server. Missing optional mods must not prevent core completion;
installed mods must not hide missing recipes behind permissive checks.

The root GPL license text and `mod_license=All Rights Reserved` metadata do not
agree. The owner should clarify the intended license and distribution rights;
this review does not change the license or make a legal determination. Also
verify companion/library redistribution terms before publishing a modpack.

## Hygiene and residual risks

- Removed 23 tracked Python bytecode entries from the Git index only; their local
  disk copies remain. Added ignore rules for future Python cache artifacts.
- Corrected README/handoff claims about excluded Studio and companion sources.
- No end-to-end first-hour playthrough, 30-stage balance study, complete texture
  review, full integration matrix, or two-real-player session was performed.
- The asset script checks resource shape/presence; it is not a replacement for
  OCR, semantic icon review, or an in-game consumer/rendering audit.
- Client menu startup alone cannot prove machine GUI, multiplayer ownership,
  automation routing, or save migration correctness.

## Follow-up: processing transactions and menu behavior

The second review keeps the same branch and compatibility boundaries. It uses
real catalog recipes through public server tick and menu entry points, rather
than reflective calls into private production methods. Ten additional
GameTests live in `IndustrialProcessingGameTests` and are excluded from the
release jar by the existing development-test package rule.

### Byproducts could disappear despite a successful capacity check

The castor dehuller yields two hulled seeds and one husk per bean. Prepare its
output slots as `[empty, 60 hulled seeds, 64 husks]`. The old preflight correctly
merged seeds into the second slot and reserved the empty slot for the husk.
Actual insertion instead placed seeds into the first empty slot immediately;
there was then no slot for the husk, which was silently discarded.

Insertion now follows the same two-pass policy as preflight: merge compatible
stacks first, then use empty slots, respecting each item's stack limit. The
catalog recipe and input/output quantities are unchanged.

### Capacity checks did not use the metadata of actual outputs

Catalysis completion adds `UltraTechCatalystQuality` and
`UltraTechCatalystCycles` to catalyst items, while preflight examined untagged
results. Three partially filled, fully compatible tagged catalyst stacks were
therefore incorrectly reported as full. The regeneration recipe now simulates
its actual decorated output before deciding whether it can run.

Water output simulation had the opposite error: it compared only fluid identity,
while Forge's real fill compares fluid identity and NBT. Occupied output tanks
containing the same fluid with incompatible legacy/foreign quality metadata
could pass the space check, reject the real output, and still consume feed water
and brine. This is a reproduced controlled state, not a claim about a reported
player save. Preflight now uses the decorated `FluidStack` and full tag equality,
preserves inputs when blocked, and recovers after incompatible output is removed.

### Integration status flags never reached the client menu

The industrial-process block entity exposed indices 0-14, but declared a count
of 13. The client already expected 15 fields. Indices 13 and 14 represent ready
inputs and blocked outputs; neither was registered for synchronization. The GUI
could consequently keep displaying the waiting state despite available inputs.

A shared `DATA_COUNT=15` now defines the server and client field count. A real
menu listener test covers blocked output, recovered space, and missing-input
transitions. It checks the synchronization contract, not a screenshot's color.

### Shift-clicking kiln fuel fell through into material insertion

The old `else if` combined fuel detection with the negation of the transfer
result. When fuel insertion succeeded, the condition became false and the next
material-input branch also ran. A fully moved stack could report failure; a
partially moved stack could put fuel overflow into material slots.

Fuel transfer is now an exclusive branch. Tests check a normal successful move
and a nearly full fuel slot: 63 coal plus a five-coal input becomes 64 coal in
the fuel slot and four remaining in the player inventory, with no material-slot
contamination. Existing fuel-first routing is preserved.

### Tagged feed water was not consumed, and typed extraction failed

The recovery tests led to a second fluid-path defect. Recipe matching counts
input fluid by registry identity. Consumption then constructed an untagged
`FluidStack` and asked each Forge tank to drain it. Forge correctly refused that
request when upstream processing had added water-quality NBT. The water softener
could therefore emit 240 mB while its 250 mB tagged feed remained in the tank.

The same helper backed public typed extraction, so a correctly tagged extraction
request was also converted into an untagged request and failed. Two additional
GameTests reproduced these issues before their fix.

Internal consumption now follows the recipe's existing fluid-ID contract and
drains the actual matching tank contents. Public typed extraction instead keeps
the caller's full `FluidStack`, preserves its quality tags, respects simulation,
and never combines different grades in the returned stack. No fluid IDs, grade
definitions, recipe quantities, or public Forge capability signatures changed.

### Follow-up evidence and remaining scope

- Before the fixes: 18 GameTests ran, six failed, and the other twelve passed;
  Gradle exit 1. See `tmp/repository-review/processing-red.log`.
- The additional tests cover the five defect groups above, plus no-power/full-
  output recovery and continuing a real processing cycle after NBT reload.
- An intermediate run exposed two fixture assumptions: the two-product recipe
  needs two free output slots, and an untyped drain may return only one tank per
  call. Those fixtures were corrected without weakening the output assertions.
- With those corrections, the original 18 cases passed. The new tagged-flow
  probes then produced two failures out of 20 tests; Gradle exit 1. See
  `tmp/repository-review/processing-tagged-red.log`.
- Final build and server run: Gradle exit 0; all 20 required GameTests passed;
  2m 23s; runtime progression audit reported zero findings. See
  `tmp/repository-review/processing-final-green.log`.
- Python repository checks: exit 0, 15 passed. Locale aliases, research tree and
  structural progression checks each exited 0 on the follow-up rerun.
- Full authored-text scan: exit 0, 22,119 files with zero findings. The changed
  source and report files were also checked after the final fluid fix.
- Follow-up client GUI inspection was interrupted by the user's Escape action;
  it was not accepted. Source checks above completed, but the client check did not.
- No DataGen producer, recipe JSON, registry, research budget or resource image
  changed. DataGen is not rerun for these runtime/menu-only fixes.

One separate, wider issue needs a protocol-level review: the base machine menu
registers integer `ContainerData` directly, while Minecraft 1.20.1's
`ClientboundContainerSetDataPacket` writes and reads each value as a signed
16-bit short. FE values and capacities above 32,767 can therefore be displayed
incorrectly. This review verified the owning Minecraft packet source, but did
not change the shared menu protocol or claim an end-to-end network fix.

At that review point, the plant multiblock controller had a similar empty-slot-
first output insertion pattern. Its current catalog recipes do not produce two
distinct item outputs, so the castor byproduct-loss case was not established
there. The subsequent bounded extraction is tracked in
[the incremental refactor plan](REFACTOR_PLAN_2026-12-06.md): both block entities
now delegate item packing to one implementation. This is not acceptance of the
industrial megastructure designs or a formed-multiblock playtest. Input/fluid/FE
transactions and physical megastructure behavior remain separate work.

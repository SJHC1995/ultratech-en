# Water Electrolyzer automation closure

Date: 2026-12-09

## Contract and scope

This follows the one-machine R2 GUI pilot. It does not add buttons, change
progression, alter research, rename resources or move every machine to a new
automation model. Target stack: Minecraft 1.20.1, Forge 47.4.4, Java 17,
Parchment 2023.06.26-1.20.1. The inspected checkout is `C:/ultratech-en`;
`git sparse-checkout list` reports that this worktree is not sparse.

The real DataGen recipe remains:

```
500 mB minecraft:water
  -> 330 mB ultratech:chlor_alkali_hydrogen
   + 165 mB ultratech:electrochemical_oxygen
200 ticks, 150 FE/t, 30000 FE per uninterrupted batch
```

The recipe deliberately totals 495 mB of output, not 500. The ledger validates
the authored recipe, not a claim that mB across different fluids is physical
mass. No chemistry or balance adjustment is hidden in this work.

Existing automation layout stays world-relative: DOWN exposes the output array;
other world faces expose the input array. No new left/right or facing-relative
layout is introduced. FE and research FloPS remain separate.

## Source findings and changes

### Sided port operations

Previously `getCapability` selected input or output `FluidTankArray`, but both
arrays offered unrestricted `fill` and `drain`. A purported output face could
accept feed fluid, and a purported input face could be siphoned by an automatic
neighbor. This is a role-enforcement defect, not a GUI color problem.

`IndustrialProcessMachineBlockEntity` now wraps only this pilot's sided fluid
capabilities: input accepts filling only; output accepts draining only. Inspection
returns copies. Successful executed capability mutations mark the owner dirty;
simulation does not change storage. New capability optionals follow the existing
load/invalidation lifecycle. Ordinary internal processing and NBT layout remain
unchanged.

Unsided input maintenance access is preserved, including the ability to drain
accidentally supplied fluid. No new recipe-based intake filter or dump UI is
invented. Other process-machine IDs retain their prior capability behavior.

### Multi-fluid conduit routing

`ConduitBundleBlockEntity.transferFluids` previously began with the untyped
`drain(int)` call. That exposes only the first available fluid in this machine.
If every destination rejected hydrogen, oxygen in the next tank was never tried.

The shared FLUID/GAS transport loop now visits available source-tank candidates,
simulates and executes typed requests with the exact fluid and NBT, and retains
one aggregate network-wide transfer budget. It can skip a blocked fluid and
deliver another product without deleting the blocked fluid or relabeling tags.
No buffers, new routing protocol, persistent schema or conduit rates are added.

This transport change is shared by fluid and gas conduits, so it is not claimed
to affect only the electrolyzer. Regression coverage includes tagged identities
and a shared 1280 mB/t steel-gas budget. Other conduit kinds are untouched.

### Interruption policy is preserved

The existing machine resets progress on missing power, missing valid feed or
blocked output. Materials are committed on successful completion, not reserved
and consumed at the start. Already spent FE is not refunded. This work tests
restart behavior but does not silently change it into pause/resume.

## Test design

`ElectrolyzerAutomationGameTests` uses the real registered electrolyzer,
basic fluid tanks, copper fluid/electric conduits, a steel gas conduit and the
creative FE source, with the real recipe. The fixture fits the existing 5 x 5 x 5
`inventory_safety` template. Synchronous tests call real server entry points;
they are not claims about natural wall-clock ticking.

Ten focused tests cover:

1. All six sided port roles, simulation purity, snapshot isolation and preserved
   unsided maintenance access.
2. External 500 mB water supply, conduit FE ledger, two gas destinations and no
   extra production after feed exhaustion.
3. A full hydrogen destination while oxygen can still leave, followed by recovery.
4. All-or-nothing blocked batch and exact recovery quantities/energy.
5. Mid-cycle power failure and a full new cycle after power restoration.
6. A 499 mB incomplete feed, then recovery after the missing 1 mB arrives.
7. Partial-progress NBT reload, exact typed drain and no completed-batch replay.
8. Two NBT-distinct variants of the same fluid, with the first destination blocked.
9. One aggregate gas transfer budget across multiple source fluids and ticks.
10. Capability invalidation/reload and unchanged behavior of another machine ID.

Destination tanks are primed with 1 mB of the intended gas to establish their
accepted identity. Assertions subtract those seeds. Full-output and tag-specific
fixtures are explicitly staged through NBT, not misrepresented as real recipe
production. Gas in the ordinary running-ledger tests is actually produced.

`scripts/verify-electrolyzer-automation-client.py` adds targeted existing GUI and
tagged-fluid regressions, then builds a separate finite-feed pipeline in the
owned `Copper-Cable-Visual-Audit` save. That second phase waits for normal
integrated-server ticks, without manually ticking the machine or injecting
products. It records exact final server NBT for source, input, output and both
destination tanks. It refuses to overwrite evidence or occupied scene positions.

## Validation record

- Environment gate: passed using explicit Java 17.
- `build --offline --no-daemon --console plain`: exit 0, 3m 3s.
- `runData` is not needed for these Java capability/routing/test changes: no
  content list, registry, recipe, language or generated resource source changed.
- `runClient` compiled the latest test class and launched successfully. It is
  deliberately still open in the owned audit save, so no exit code is claimed
  for that running invocation.
- The targeted client verification script exited 0: ten new tests and four
  existing GUI/tagged-fluid regressions passed in the actual integrated server.
  Results: `client-evidence/test-results.json`.
- The standalone natural-tick backpressure follow-up also exited 0. Its log is
  `native-backpressure.log`. This phase was added after the first scripted run
  and executed separately without overwriting the first run's evidence.
- Release-jar inspection passed: the directional-port implementation is
  packaged and development GameTests are excluded.
- Focused `git diff --check`, script parsing and source/document ASCII checks
  passed. No resource or localization edits were necessary.

## Observed integrated-server results

| Focused test | Result |
| --- | --- |
| Directional ports and simulation | Passed, 100 ms |
| External conduit batch and FE ledger | Passed, 83 ms |
| Independent gas backpressure/recovery | Passed, 43 ms |
| Blocked batch atomicity | Passed, 32 ms |
| Power cut and full restart | Passed, 44 ms |
| Incomplete feed and recovery | Passed, 38 ms |
| NBT progress reload and typed drain | Passed, 44 ms |
| NBT-distinct conduit candidates | Passed, 24 ms |
| Shared gas rate budget | Passed, 31 ms |
| Capability lifecycle/other-machine isolation | Passed, 29 ms |

The existing signed GUI wire/slot test, primitive-kiln menu test, incompatible
water-tag output recovery and typed drain/tag simulation regressions also
passed. These are observed success messages, not just dispatched commands.

## Natural-tick external pipeline

The scene is separate from the original cable art fixture and R2 GUI machine:

- Feed tank [94,64,14], copper fluid conduit [95,64,14].
- Electrolyzer [96,64,14], facing south.
- Copper electric conduit [97,64,14], creative FE core [98,64,14].
- Steel gas conduit [96,63,14], below the machine output.
- H2 destination [95,63,14], O2 destination [97,63,14].

With 500 mB only in the external feed tank, normal game ticks produced:

| Storage | Observed final amount |
| --- | --- |
| External water source | 0 mB |
| All machine input tanks | 0, 0, 0 mB |
| All machine output tanks | 0, 0, 0 mB |
| H2 destination | 331 mB = 1 mB seed + 330 mB real product |
| O2 destination | 166 mB = 1 mB seed + 165 mB real product |

Evidence: `client-evidence/native-one-batch-ledger.json` and native framebuffer
capture `native-pipeline.png`. No manual machine tick calls or direct output
insertion were used in this phase.

A second independently reset fixture supplied another 500 mB with the H2
destination staged full at 16000 mB. After normal ticking, that destination
remained 16000 mB, the machine retained exactly 330 mB H2, and the O2 destination
contained its seed plus 165 mB new O2. Freeing exactly 330 mB of destination
capacity by a controlled fixture withdrawal let normal ticking drain retained
H2. Its destination returned to 16000 mB and all machine output tanks became
empty. Evidence: `native-blocked-hydrogen-ledger.json` and
`native-backpressure-recovery.json`.

After both ledgers were checked, the external source was replenished for user
inspection. The client remains beside this scene. Supply is finite; eventual
no-input status is expected. `final-pipeline-running.png` is a native capture
with F1 hiding the HUD; the HUD was immediately restored. Existing tank,
gas-conduit and creative-source art was not redesigned in this round.

Logs, source baselines and runtime evidence: `tmp/electrolyzer-automation/`.
Existing unrelated dirty worktree edits are preserved. No commit or publication
is performed.

## Residual boundaries

- No per-product GUI blocking diagnosis or configuration controls yet.
- No general fluid-filter UI: destination priming uses existing tank semantics.
- The existing first-source/first-fluid preference is retained when the leading
  fluid has accepting capacity; this is not a new fairness scheduler.
- As before, transfer assumes compliant, stable capability handlers on the server
  thread. A third-party handler that contradicts its own simulation/execution
  contract is not covered by a new distributed rollback transaction.
- Existing non-pilot process machines still expose their legacy broad handlers.
- Dedicated-server multiplayer, chunk unload/reload across a live network and
  third-party transport compatibility require separate validation.

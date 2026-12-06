# UltraTech Calculator Request Identification - Implement and Receiving and Inspection Planning

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


## Objective

Allows every calculator to be retroactive, retraceable, retried, and allows broadcast terminals to always pull up only requests that have not been requested by Laikh UUID.The rule applies to all computing machines for research, blueprints, space, wireless energy, robots, giants and subsequent access.

## Completed Foundation

1. `PlayerResearchSavedData` data version upgraded to `6`.
2. Eight UUID is used for both research requests and machine requests.
3. The placement machine uses " Machine Type + Dimension + Coordinates " as a stable source key.
4. Broadcastends perform 120% redundancy checks by source sort.
5. Only UUID requests are hacked when the excess is exceeded;The rest can be carried out with requests to continue broadcasting.
6. Empty request immediately clears zero panel demand and broadcast values.
7. Old anonymous aggregation requests to be removed during migration and to avoid archival legacy.

## Follow-up access guidelines

Any additional calculator consumer must satisfy the following interface contracts:

1. `requestNetworkCompute(sourceId, amount)` to submit ongoing demand.
2. `sourceId`, which is a stable and distinguishable example;The square entity shall contain dimensions and coordinates.
3. Call `clearNetworkComputeRequest(sourceId)` when task is completed, canceled, invalid or no longer lacking calculus.
4. The player calls `restartNetworkComputeRequest(sourceId, amount)` when retrying "launch" or "decode " .
5. No old ones allowed to recover UUID Blacklist, And not every time tick New UUID Crossing limit.
6. All status text continues with `FloPS` and does not show internal redundancy units.

## Receiving scenes

| scene | Projected |
|---|---|
| No Processor | (a) Request to wait without creating a permanent blacklist;Panel does not show historical needs |
| Low-level processor cannot carry the request | Only UUID should be blacklisted and the rest of the requests recalculated. |
| Study terminal click to retry | New UUID Generated, old UUID remains on the historical blacklist |
| Two similar machines have different coordinates. | Each has an independent request and an independent blacklist. |
| Mission accomplished/machine stopped | Source requests cleared, demand zero and broadcast zero. |
| 5 Archive Loading | Study UUID retention, anonymous old queue cleared |
| Restart the world. | Version 6 machine requests are aligned with UUID blacklist |

## Autovalidation

- Static search should not have `requestNetworkCompute(...)` calls without source parameters.
- Compiled from `compileJava` with `build`.
- Run-time check the reasoned terminal panel: `0 FloPS` is requested, and `0 FloPS` is required.
- The denial, retest button and progress status of the regression research terminal.

## Residual risk

Machine requests are settled in a uniform manner by the player network cache, so that a large amount of automation equipment from the same player will compete for the processing unit level during the same broadcast cycle.(a) The current ranking of stable sources to ensure that the results can be repeated;If priority UI is added, the priority field should be added to the request record instead of re-inducing an anonymous total.

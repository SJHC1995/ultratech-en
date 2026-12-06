# UltraTech Development Log - 2026 - 07 - 18: Research calibration and processing speed limit

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


## Study rhythm calibration

The current round will only be adjusted to study time-consuming values and calculus, without altering the established research terminal layout, card style or study texture.

The previous Quest did not have the single tick output of the processor as a physical cap, resulting in a potential one-time full-filling of large research requests.Each processor now has a maximum of tick FloPS per tick statement, and the study is time-consuming and re-determined by the research cost, minimum computing needs and processor output.

Research still uses old algorithm caches and end processes; No new mandatory countdowns, no changes in existing behaviour after closing the interface, and no new research interactions are added.

## Long Budget

| Stage | Minimum computing power requirement | Counterpart single processor output |
|---|---:|
| 5-8 | 4 FloPS | 1 FloPS |
| 9-12 | 32 FloPS | 8 FloPS |
| 13-16 | 512 FloPS | 128 FloPS |
| 17-20 | 8,192 FloPS | 2,048 FloPS |
| 21-24 | 131,072 FloPS | 32,768 FloPS |
| 25-27 | 2.1M FloPS | 524.3K FloPS |
| 28 | 33.6M FloPS | 8.4M FloPS |
| 29 | 536.9M FloPS | 134.2M FloPS |
| 30 | 1.1B FloPS | 134.2M FloPS |

The cost of each study that can be implemented at the end of the study is charged"Original research cost"with"Minimum calculator x 24,000 tick"Larger value in. (a) The processor tot-tick writing is strictly subject to its own output;Press the stage curve of the current single processor, Foundation to Phase 29 Budget floors correspond to at least 80 min, Stage 30 for at least 160 min, So theres no time for an instant study in 20 minutes. The research points and the unlocking of the research sites remain in their original stages of responsibility; This round does not make research more difficult by adding additional material, hiding waiting or new UI thresholds.

## Data & Display

- Processor write to be strictly limited to the declared `FloPS/t`.
- The minimum calculator requirements for the stage are adjusted upwards and correspond to the number of recommended parallel processors.
- The cost of the study increases the minimum budget for the 20 minute.
- The completion rate of the research terminal remains on a cache basis, and ETA continues to be estimated by real-time output.

## Scan Chinese-language files

Structure scan of `zh_cn.json`:

- JSON Normally parsed.
- Total 7,732 Key.
- No missing keys relative to `en_us.json`.
- No common code damage characters found.

This time, we dont have to change the Chinese script; The remaining ASCII proprietary, unit and history compatible keys are left for independent local batch processing to avoid mixing with the long-calibration of the research.

## Authentication

To be implemented `runData` Regenerated all research files, Check that each generating research entry contains long-duration fields, And not less than 24,000 tick; The project will then be implemented with `build` validation of Java and resource packs.

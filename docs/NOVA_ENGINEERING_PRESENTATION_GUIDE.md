# Nova Engineering Research Presentation Guide

UltraTech keeps its existing stage-unlock runtime logic. This guide describes
the Nova Engineering research presentation layer generated alongside it.

## Research Dossiers

Every stage machine receives a generated research dossier under
`data/ultratech/research/`. Each dossier includes:

- research ID and preview item;
- Nova technology level from `1.0` through `14.1`;
- tier grouping from `tier_1-0` through `tier_5-2`;
- research-point equation (`base x factor = total`);
- minimum compute per tick;
- prerequisite stage marker;
- two localized introduction paragraphs;
- completion and archive paragraphs;
- a localized quotation.

The display formula intentionally matches the authored examples:

- `Animal-Power Millstone [L1]`: level `1.0`, initial research, `0 FLOPS`;
- `Steam Turbine [L7]`: level `5.0`, `1,000 x 24 = 24,000` points,
  `0.75T FLOPS`.

Tier boundaries are fixed for display consistency:

| Tier | Stages |
|---|---|
| `tier_1` | 1-8 |
| `tier_2` | 9-16 |
| `tier_3` | 17-24 |
| `tier_4` | 25-28 |
| `tier_5` | 29-30 |

## Machine Tooltips

Stage-machine item tooltips use a compact research card:

1. Name plus `[Lx]` stage label.
2. One-line operating role.
3. Divider, input, output, and rated speed.
4. A red warning line for high-pressure, nuclear, fusion, and terminal machinery.
5. Divider, `Hold ALT for detailed parameters`, and a quotation.

Holding ALT reveals the minimum compute demand, a five-star recommendation,
the recommendation reason, and the suggested alternative route. This same item
tooltip is visible from JEI, so machine guidance follows the item wherever it
is inspected.

Recommendation is presentation only. It never alters recipes, processing,
research unlock behavior, or machine runtime values.

## Research Terminal UI

The research terminal remains named as research. Its overview panel displays:

- technology level, research-point equation, and minimum compute;
- research progress and a presentation-only ETA;
- unlock preview and prerequisite state;
- a short machine description in the monitor footer.

The bottom stage tabs select `1-5`, `6-10`, `11-15`, `16-20`, or `21-30`
and focus the technology-tree page on that band. They are client-only
navigation controls and do not alter player research state.

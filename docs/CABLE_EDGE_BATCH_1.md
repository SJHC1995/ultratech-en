# Cable batch 1: shared internal edge rules

## Scope

This batch implements the source-grounded shared-edge contract in the English
checkout. It is not the cable geometry, client synchronization, topology-cache
or transfer-recovery rewrite. No registry, recipe, stage, rate, saved key or
blockstate property is being renamed or added.

The contract is deliberately narrow: two neighboring bundles connect for a
given kind if both contain that kind and both facing sides are enabled.
INPUT, OUTPUT and BOTH remain equivalent for internal links. This does not
introduce directional trunk flow; machine endpoint direction rules stay intact.

## Implementation boundary

- A small pure `ConduitLinkRules` helper owns the face-mode truth table.
- `ConduitBundleBlockEntity.canLinkTo` supplies both bundles' actual kind and
  opposite-face state to that helper.
- Both visual arm discovery and BFS adjacency use that same entry point.
- BFS marks a node visited only after accepting an edge. A closed shortcut must
  not suppress a different, valid route to the same node around a loop.
- Same-kind-neighbor classification for external endpoints stays independent
  of link openness. A disabled neighboring redstone bundle must not become an
  external redstone source just because it is no longer a network member.

There is no controller prefilter or persistent cache in this batch. Controller
election remains minimum x, then y, then z. The weakest member tier, component
rate budget and controller-owned item remainder are unchanged.

## Compatibility impact

A disabled internal face formerly conducted invisibly. It now partitions the
network. This is an intentional correction with consequences for existing saves:

- Machines beyond a disabled face can lose supply until that face is enabled.
- Each resulting component gets its own controller and budget; aggregate
  throughput and the weakest tier can therefore differ after a split, even
  though the rate formula and election rule are unchanged.
- Existing per-block item remainders are not redistributed during split/merge.
- Face modes remain shared across all kinds installed in the bundle.

This is not a new energy model. THERMAL's existing HU/FE mismatch remains open.
The conduit replacement/item-loss behavior is also unchanged and needs its own
decision and regression tests.

## Regression fixture boundaries

`ConduitConnectionGameTests` uses the existing registered bundle block and its
public server tick entry point, without reflecting into private graph methods.
Controlled compliant FE/item capabilities are exposed by test-only subclasses
of the existing registered creative-energy block entity. They are not new
production registries or changes to the creative core.

All transfer probes execute synchronously within a GameTest invocation. They
characterize one explicit call per member per simulated transfer tick, not a
complete natural-world scheduler, chunk lifecycle or client session.

Coverage:

1. All 16 mode pairs in all six directions: visual arms, actual FE transfer and
   conservation with compliant handlers (96 live world configurations).
2. Disabled opposite-face arms in all six directions.
3. Three-member split, no extraction while isolated and rejoin with legacy
   INPUT/INPUT internal modes and a single component budget.
4. A closed shortcut with a valid alternate route around a four-node loop.
5. Mixed kinds with an electric-only gap blocking item transmission.
6. Closed same-kind redstone neighbors excluded from external endpoint reads.
7. Weakest-tier and single-budget behavior independent of member tick order.
8. Controller removal followed by one-budget re-election at the next tick call.
9. Full and partially accepting compliant FE sinks.
10. Controller-owned 1 item/s remainder over twenty explicit tick calls.
11. Independent NBT snapshot/load preserving all five existing keys, legacy
    mode values and disabled-edge behavior.

NBT fixtures copy the saved tag before changing or loading a live entity, so
their array data is independent, as it would be after serialization. An initial
probe omitted that copy and exposed a fixture aliasing problem; it was corrected
before the authoritative pre-fix run. Do not classify that initial test failure
as evidence of a production mode-direction regression.

## Verification commands

Use Java 17 and run Gradle jobs sequentially:

```powershell
.\gradlew.bat runGameTestServer --offline --daemon --console=plain -x downloadAssets -Dultratech.textureSmokeClient=true -Dnet.minecraftforge.gradle.check.certs=false
.\gradlew.bat build runGameTestServer --offline --daemon --console=plain -x downloadAssets -Dultratech.textureSmokeClient=true -Dnet.minecraftforge.gradle.check.certs=false
python -B -m unittest discover -s scripts/tests -v
python -B scripts/verify-english-text.py
```

The final flag skips ForgeGradle's configuration-time certificate-connectivity
probe for this offline invocation, which previously stalled in an HTTPS
handshake. It does not disable certificate validation for downloaded artifacts,
change runtime TLS configuration or alter project files. Dependencies must
already exist in this machine's cache.

No DataGen source or generated resource is changed; `runData` is not required
for this logic-only batch. The owner deferred game review, so `runClient` is
not requested or run. Automated server results cannot establish visual polish.

## Execution evidence

- Forge environment check: exit 0, pinned versions and Java 17.0.20 verified.
- Authoritative pre-fix run: Gradle exit 1, 54 GameTests completed and four
  required tests failed. The failures reproduce false opposite-face arms,
  invisible routing across disabled faces and the same routing defect after an
  independent saved-tag round-trip. Log: `red-final.log`.
- Post-fix `build runGameTestServer`: exit 0, all 54 required tests passed,
  including the previous 43 regressions and 11 cable tests. Log: `green.log`.
- The 96-configuration face matrix, alternate loop route, redstone exclusion,
  lowest-tier budget, controller removal and compliant-handler checks passed.
- Runtime progression audit: 194 research entries, 20 integration links,
  six milestones and zero findings in the post-fix server log.
- Python repository regressions: exit 0, all 15 passed. Log: `python-tests.log`.
- Whole-repository English/ASCII audit: exit 0, 22,131 files, zero findings.
  Subsequent changed-document checks also passed.
- Research-tree and structural progression audits: exit 0 each. The latter
  checks the existing generated report, not newly regenerated content; the
  current runtime audit independently reported zero findings.
- Scope audit: twelve existing tick, persistence, insertion, endpoint and
  transfer methods are unchanged; six neighboring source/DataGen files still
  match HEAD. See `scope-audit.json`.
- Jar inspection: the shared rule is included, development GameTests excluded.
- No client, DataGen, commit, push or release operation was performed.

All named logs are retained under ignored `tmp/cable-edge-batch/`. The earlier
`red.log` used the initial NBT fixture and is not the authoritative pre-fix
result. `red-final.log` is the corrected evidence.

## Remaining work

Bundle-aware geometry and targeting, client model-data synchronization, bounded
discovery cost, chunk-load safety, adversarial-handler recovery, conduit swaps,
redstone face-index characterization and thermal migration remain separate work.
No TPS improvement, new cable appearance or complete subsystem acceptance is
claimed by a passing shared-edge regression suite.

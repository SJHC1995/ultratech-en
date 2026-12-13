# Conduit interaction batch 1: upgrades and ordinary drops

Date: 2026-12-07, Asia/Taipei.
Checkout: `C:/ultratech-en`, Minecraft 1.20.1 / Forge 47.4.4 / Java 17.

## Bounded contract

- Keep existing conduit kind/tier IDs, catalog order, four-kind capacity, face
  settings, transfer formulas, energy domains and save keys.
- New kinds occupy one free lane. An installed kind accepts only a higher
  valid catalog tier. Same-tier, lower-tier, unsupported-tier and full-bundle
  requests must not consume held items or fall through to adjacent placement.
- A survival upgrade consumes one new conduit and the previously installed
  lower tier. The old conduit is not refunded. Creative held items are retained,
  but creative mode does not bypass tier ordering or capacity.
- Ordinary bundle loot emits one plain registered item for each installed valid
  kind/tier. Do not add an empty bundle or consumed upgrade inputs. Face settings,
  counters and timing are not copied into the dropped items.
- Use the existing DataGen provider and vanilla dynamic block loot context,
  traced against the mapped 1.20.1 ShulkerBoxBlock implementation. Do not put
  item spawning in onRemove or maintain a second drop path.
- Leave creative deletion and explosion policy at their prior behavior. The
  dynamic callback preserves the legacy empty-shell result for explosion loot
  contexts; the existing survives_explosion pool condition remains in force.
  That legacy exception is not an approved final explosion design.

## Implementation

All Java paths below are relative to `src/main/java/com/halfsword/ultratech/`.

| Source | Change |
| --- | --- |
| `blockentity/ConduitBundleBlockEntity.java` | Validate catalog membership, kind availability and strictly increasing tier before mutation; return true only for an actual installation/upgrade. Project valid installed entries into fresh plain recovery stacks. |
| `item/ConduitItem.java` | Distinguish no bundle from rejected bundle editing. Rejection cannot fall through to adjacent placement; only an actual server-side change consumes an item and reports success. |
| `block/ConduitBundleBlock.java` | Supply installed-content dynamic loot through the existing block loot evaluation, with no extra onRemove spawning. Preserve the previous explosion-context shell branch. |
| `datagen/ModLootProvider.java` | Generate the existing bundle loot ID with a dynamic entry; preserve pool rolls and survives_explosion. |
| `datagen/ModOreBlockTagProvider.java` | Add the bundle to mineable/pickaxe. The existing correct-tool requirement otherwise prevents even a diamond pickaxe from harvesting the block. No new minimum-tier gate is added. |
| `gametest/ConduitInteractionGameTests.java` | Actual item use, valid/invalid catalog ordering, ordinary loot, survival break/rebuild, metadata, repeated edits and unchanged creative/explosion/game-rule paths. |

No item/block/loot ID is added or renamed. The generated changes are exactly
`data/ultratech/loot_tables/blocks/conduit_bundle.json` and
`data/minecraft/tags/blocks/mineable/pickaxe.json`; no other tracked generated
file changed and no untracked generated output appeared.

## Verification evidence

Logs and pre-edit source copies are under ignored
`tmp/conduit-interaction-batch/`.

- Installed skill environment check: exit 0 with the explicit Java 17.0.20 PATH.
- Before fixes: server exit 1, 86 total tests and 10 failures, all in the 11 new
  conduit tests. The earlier 75 tests remained passing. `red.log` includes the
  real player-break failure, not only loot-list checks.
- DataGen: exit 0 (`datagen.log`). Its scope audit passed with exactly the two
  generated resource changes listed above (`datagen-scope.json`).
- Python regressions: exit 0, all 15 passed (`python-tests.log`).
- Scope audit: 12 existing transport, edge, face and persistence method bodies
  are textually unchanged (`scope-audit.json`).
- Build and expanded server regressions: exit 0, all 92 tests passed
  (`green.log`): the existing 75 plus 17 conduit tests. The catalog matrix covers
  every valid initial kind/tier against all catalog tiers, including unsupported
  target pairs. This is server interaction evidence, not client visual review.
- Full English/ASCII audit: exit 0, 22,139 files checked and 0 findings
  (`ascii-audit.json`), followed by changed-file inspection after final reporting.
- `git diff --check` for the production/resource scope: exit 0; only an existing
  Git LF/CRLF conversion warning was emitted for ModLootProvider.java.
- Final changed-file English/ASCII and trailing-whitespace check: 13 files,
  0 findings. Scoped patch reverse-check: exit 0 (`final-review.json`).
- Final jar: the new loot table and pickaxe tag exactly match generated JSON;
  GameTest classes are excluded. This does not certify clean-clone packaging.
- Final server progression audit: 194 research entries, 20 integration links,
  6 milestones, 0 findings; not a progression playthrough.

The longer final build spent time hashing resource outputs. A read-only thread
dump showed active Gradle file hashing, not an ownership permission failure or
a reason to stop another user's process. No daemon/client was terminated.

The scoped review patch is
`tmp/conduit-interaction-batch/CONDUIT_INTERACTION_BATCH_1.patch`.
Its before images include the earlier cable edge fixes: this batch does not
repackage those prior changes or stage unrelated working-tree modifications.

Commands use Java 17 and sequential Gradle invocations:

```powershell
.\gradlew.bat runGameTestServer --offline --daemon --console=plain -x downloadAssets -Dultratech.textureSmokeClient=true -Dnet.minecraftforge.gradle.check.certs=false
.\gradlew.bat runData --offline --daemon --console=plain -x downloadAssets -Dultratech.textureSmokeClient=true -Dnet.minecraftforge.gradle.check.certs=false
.\gradlew.bat build runGameTestServer --offline --daemon --console=plain -x downloadAssets -Dultratech.textureSmokeClient=true -Dnet.minecraftforge.gradle.check.certs=false
python -B -m unittest discover -s scripts/tests -v
python -B scripts/verify-english-text.py --report tmp/conduit-interaction-batch/ascii-audit.json
```

The certificate flag bypasses only ForgeGradle's configuration-time connectivity
probe for this dependency-cached offline run, not artifact TLS validation.
No project-wide certificate setting is changed.

## Explicit exclusions

This batch does not implement bundle-aware rendering, render-state sync, shared
render/collision geometry, single-kind dismantling controls, genuine heat or
residual buffers. Topology split/merge timing policy is also separate. Ordinary
break/rebuild clears face settings; saving and loading an intact bundle does not.
The interaction tests target installed-bundle editing and ordinary recovery;
they do not certify every general placement, claim-plugin or foreign-mod hook.
The explosion regression evaluates a loot context, not a live TNT simulation.

The owner deferred client review. Do not launch a client, close a running game,
claim visual acceptance, commit, push or publish a release through this task.

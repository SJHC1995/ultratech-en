# Wireless access batch 1: ownership and configuration safeguards

Date: 2026-12-07, Asia/Taipei.
Scope: local `C:/ultratech-en`, approved owner/admin configuration policy.
Implementation is bounded to the existing wireless blocks, menus and two packets.
No registry, recipe, stage, resource, save-key or packet-layout changes.

## Contract

- Placement keeps assigning the placing server player through the existing
  `WirelessPowerBlock.setPlacedBy` path.
- Opening a menu or changing request/receiver settings cannot assign ownership.
- The owner or a server actor with permission level 2 or above may configure.
  Creative mode alone grants no override. Admin edits preserve the real owner.
- Interactive menus require the current block entity, authorized actor, same
  dimension and valid range. Replacing a block with the same type invalidates
  the old menu, as does loss of authorization.
- The two configuration packets use the same menu-owned target validation and
  reject closed/wrong menus, invalid targets and unsupported receiver actions.
- Identity-card binding through the hub block interaction and normal/quick-move
  menu edits follow the same authorization boundary.
- An unowned legacy device is not claimed by passive viewing. This batch does
  not add a new claiming/transfer command or invent a missing account UUID.
- Signed request deltas are bounded before addition, then the existing target
  clamp applies. Keep 0..2,000,000,000 and existing ordinary adjustment behavior.

## Changes

All Java paths are under `src/main/java/com/halfsword/ultratech/`.

| Source | Work |
| --- | --- |
| `blockentity/WirelessPowerBlockEntity.java` | Add one owner/admin check; remove viewer reassignment; validate hub binding; add overflow-safe delta adjustment. |
| `block/WirelessPowerBlock.java` | Authorize before binding cards or opening an interactive menu; use the existing vanilla localized locked-container message for denial. |
| `menu/WirelessPowerMenu.java` | Validate current entity/authority, guard click and quick-move paths, protect card slot actions and share packet-target validation. |
| `network/ServerboundWirelessEnergyRequestPacket.java` | Delegate decoded server dispatch to the shared guard; adjust the target safely without setting the owner. |
| `network/ServerboundWirelessEnergyReceiverPacket.java` | Validate action before any mutation, then authorize the actual menu target; no owner reassignment. |
| `gametest/WirelessAccessGameTests.java` | Owner/admin/outsider, menu identity, card actions, codec, extreme delta and persistence regressions. |

Before writing the fixes, the existing packet bodies were extracted unchanged
into `handleOnServer` methods. The original Forge callbacks still enqueue those
methods using the context's actual sender. This behavior-preserving extraction
allows codec round trips plus the production server dispatch in GameTests,
without reflective construction of Forge's package-private network context.
It is not a live Netty/authentication or network-thread scheduling test.

Packet registrations, IDs, directions, codecs, menu data indices and protocol 1
remain unchanged. This is not the suspended full-width menu migration.

## Verification evidence

Logs and original files are retained under ignored
`tmp/wireless-access-batch/`. Executed results:

| Check | Result | Evidence |
| --- | --- | --- |
| Installed skill environment check | Exit 0 with Java 17.0.20 | Minecraft 1.20.1, Forge 47.4.4 and pinned Parchment verified. The default shell selected Java 21; rerunning with the explicit Java 17 PATH passed. |
| Pre-fix server regressions | Exit 1; 72 tests, 14 failures | `red.log`; the existing 54 tests passed, while new cases reproduced ownership, unauthorized card/menu access and delta-overflow defects. |
| Initial fixed build and server regressions | Exit 0; all 72 passed | `green.log`. |
| Final build and expanded server regressions | Exit 0; all 75 passed | `final.log`; adds successful owner/admin card binding, ordinary card inventory movement and invalid quick-move indices. |
| Runtime progression audit | 194 research entries, 20 integration links, 6 milestones, 0 findings | Logged during the final server run; not a full progression playthrough. |
| Python script regressions | Exit 0; 15 passed | `python-tests.log`. |
| English/ASCII audit | Exit 0; final full scan checked 22,137 files, 0 findings | `final-ascii-audit.json`; earlier scan: 22,136 files, 0 findings. |
| Scope preservation | PASS | `scope-audit.json`; nine existing ownership/tick/accounting/persistence methods, both packet codecs and four protocol/content/ledger files remain unchanged. |
| Packaged test exclusion | PASS | Final jar contains the production wireless menu, with no GameTest classes. |
| Review patch and whitespace | Exit 0 | Scoped patch reverse-check and `git diff --check`; Git only reported existing LF/CRLF conversion warnings. |

The final suite consists of the previous 54 tests plus 21 wireless tests.
The pre-fix failures and passing final suite refer to real server-side runs,
not only source inspection. The command intentionally leaves the client closed.

Use Java 17; run Gradle sequentially:

```powershell
.\gradlew.bat runGameTestServer --offline --daemon --console=plain -x downloadAssets -Dultratech.textureSmokeClient=true -Dnet.minecraftforge.gradle.check.certs=false
.\gradlew.bat build runGameTestServer --offline --daemon --console=plain -x downloadAssets -Dultratech.textureSmokeClient=true -Dnet.minecraftforge.gradle.check.certs=false
python -B -m unittest discover -s scripts/tests -v
python -B scripts/verify-english-text.py
```

The last Gradle flag skips only the configuration-time ForgeGradle certificate
connectivity probe for this dependency-cached offline invocation. It does not
disable TLS validation for artifact downloads or change project configuration.
No DataGen source/resources changed, so no regeneration is required for this
batch. The denial message uses an existing Minecraft localization key.

The scoped review patch is `tmp/wireless-access-batch/WIRELESS_ACCESS_BATCH_1.patch`.
It contains only this batch's five production files, new test file and report;
unrelated working-tree changes are not staged, reset or bundled into it.

## Boundaries and residual work

- No client or live two-player network test is launched; the owner deferred game
  review. The regression actors are Forge fake players with explicitly simulated
  permission levels, not a test of real operator-list/login synchronization.
- This is a configuration/menu/binding boundary, not a world claim or anti-grief
  system. Block destruction, raw Java calls from trusted server mods and existing
  sided automation capabilities are not made player-permission-aware here.
- The existing placement contract is preserved. No speculative owner UUID is
  synthesized for old unowned devices; controlled legacy repair is separate work.
- Energy requests, receiver allocation, saved fields, FE/FloPS accounting, actual
  conversion factors and inventories are not redesigned.
- Complete machine IO configuration, recipe locking/interruption changes,
  heat migration and conduit residual/removal policies are separate approved
  work, not implemented by this permission patch.
- No commit, push, release, automatic save migration or ownership-transfer
  feature is performed or added by this batch.

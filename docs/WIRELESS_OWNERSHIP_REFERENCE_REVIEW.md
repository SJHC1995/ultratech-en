# Wireless power ownership: same-purpose reference review

Date: 2026-12-07, Asia/Taipei.
Status: primary-source review retained as the pre-fix baseline; the bounded
repair is now implemented locally and verified by build and 75 server GameTests.
See [wireless access batch 1](WIRELESS_ACCESS_BATCH_1.md) for scope and limits.
Target checkout: `C:/ultratech-en`, Minecraft 1.20.1 / Forge 47.4.4 / Java 17.

## Why the preceding ownership question was unnecessary

The current local `WirelessPowerBlock.setPlacedBy` already assigns the placing
server player's UUID through `wireless.setOwner(serverPlayer)` (lines 66-69).
There is no need to invent a new initial-claiming game mechanic before repairing
the existing ownership chain.

In the pre-fix snapshot, three subsequent entry points overwrote that owner:

| Entry point | Pre-fix owning source | Pre-fix consequence |
| --- | --- | --- |
| Open machine menu | `blockentity/WirelessPowerBlockEntity.java:430-433` | createMenu calls setOwner for the viewer. |
| Edit request amount | `network/ServerboundWirelessEnergyRequestPacket.java:35-36` | Configuring the device assigns the sender before editing the request. |
| Receiver action | `network/ServerboundWirelessEnergyReceiverPacket.java:34` | The sender becomes owner before the action is recognized. |

Java paths in this document are relative to
`src/main/java/com/halfsword/ultratech/`.
These are source-confirmed mutations, not a live hostile-client reproduction.
The owner already approved owner/admin-only configuration and no ownership
transfer through ordinary configuration. The pre-fix paths violated that policy;
the implementation report tracks their repair, including card/menu entry points.

## Peer snapshots actually inspected

| Project | Branch | Pinned commit | Version evidence |
| --- | --- | --- | --- |
| Flux Networks | 1.20 | `20a3d8b2ffe9bcd489afec2e58af5849276473ae` | gradle.properties declares Minecraft 1.20.1. |
| Powah | 1.20.1 | `b7343d065eec0c57c4bd99dcde7bbdbccccf1307` | gradle.properties declares Minecraft 1.20.1. |

Powah's common source is used for behavioral analysis, not as permission to
import another loader's APIs. No third-party assets/code or new dependency was
added. Source files and pinned URL manifests are under ignored
`tmp/wireless-ownership-reference/`.

## Flux Networks: device owner is distinct from network access

`FluxDeviceBlock.setPlacedBy` records the placing player's UUID on the device,
after reading supported dropped-item settings. `TileFluxDevice.onPlayerInteract`
checks access before opening the menu; its createMenu does not perform viewer
ownership reassignment. The network separately tracks an owner, members and
access levels. `AccessLevel` distinguishes use, edit and deletion authority.

Important difference: the inspected Flux device permits access when it is not
connected to a valid network, and network public/member settings can authorize
other users. UltraTech's already chosen owner/admin-only configuration rule is
not a claim that Flux uses that exact policy. Do not blindly inherit its
abandoned-device exception or copy a member/network system that UltraTech lacks.

- [Placement lifecycle](https://github.com/SonarSonic/Flux-Networks/blob/20a3d8b2ffe9bcd489afec2e58af5849276473ae/src/main/java/sonar/fluxnetworks/common/block/FluxDeviceBlock.java).
- [Device interaction and access](https://github.com/SonarSonic/Flux-Networks/blob/20a3d8b2ffe9bcd489afec2e58af5849276473ae/src/main/java/sonar/fluxnetworks/common/device/TileFluxDevice.java).
- [Network ownership and membership](https://github.com/SonarSonic/Flux-Networks/blob/20a3d8b2ffe9bcd489afec2e58af5849276473ae/src/main/java/sonar/fluxnetworks/common/connection/FluxNetwork.java).
- [Access levels](https://github.com/SonarSonic/Flux-Networks/blob/20a3d8b2ffe9bcd489afec2e58af5849276473ae/src/main/java/sonar/fluxnetworks/api/network/AccessLevel.java).

## Powah: owner-keyed energy storage, not the current GUI viewer

`EnderNetwork` stores channel arrays keyed by owner UUID. `AbstractEnderTile`
reads/writes the owner with its stored data and resolves energy using that owner
and its channel. Its placement path assigns a real placing server player only
when no owner is already present. It can therefore preserve stored ownership,
unlike Flux's placer assignment. These are different re-placement policies,
not evidence of a single universal rule across wireless-power mods.

The useful match for UltraTech is stable owner identity and isolated balances,
not copying Powah's channel count or replacing UltraTech's existing request,
broadcast, receiver and player-owned research/energy relationships.

- [Owner-keyed EnderNetwork](https://github.com/Technici4n/Powah/blob/b7343d065eec0c57c4bd99dcde7bbdbccccf1307/common/src/main/java/owmii/powah/block/ender/EnderNetwork.java).
- [Stored owner and placement lifecycle](https://github.com/Technici4n/Powah/blob/b7343d065eec0c57c4bd99dcde7bbdbccccf1307/common/src/main/java/owmii/powah/block/ender/AbstractEnderTile.java).

## UltraTech baseline to retain

- Keep existing placement-time assignment. The owner's latest instruction
  delegates reference-backed engineering rather than selecting a new first-use
  or first-view claiming mechanic.
- Preserve the stored `owner` UUID and current UUID-keyed request/receiver state
  in `WirelessPowerNetwork`. GUI access is not an account-selection operation.
- Preserve existing energy/FloPS semantics. A permission repair does not grant
  a viewer access to another UUID's requests, balances or wireless allocation.
- Keep the approved configuration policy: owner or authorized server admin may
  edit; an ordinary request never changes ownership, even for an administrator.
- Do not silently implement public networks, member roles, extra channel counts,
  a new ledger or ownership-transfer UI merely because the references have them.

## Complete repair surface

| Surface | Required behavior |
| --- | --- |
| Placement | Set the legitimate placing player's identity through the existing lifecycle, not through later menu/config requests. |
| Persistence | Preserve existing valid owner UUIDs over save/reload. Do not synthesize missing ownership from the next viewer. |
| Menu open | No owner mutation. Deny unauthorized interactive configuration access unless a real read-only view is implemented. |
| Menu lifetime | Recheck target validity and applicable authority; stale menus cannot keep editing a changed/removed device. |
| Config packets | Validate sender, matching active menu/target, loaded state, distance, component, supported action and authority before mutation. |
| Numeric inputs | Bound or saturate request arithmetic before addition can overflow. |
| Card/binding actions | Audit direct block interactions, menu slots and quick-move as mutating paths, not just the two custom packets. |
| Cache/registration identity | Configuring a device cannot move its registration to the viewer's UUID. Explicit future transfers must unregister old identity before registering the new one. |
| Missing legacy owner | Preserve valid existing ownership; never let passive UI access claim an unowned account. Identify affected legacy/command-placed cases and provide a controlled repair path, not automatic ownership guessing. |
| Administration | An administrative config override changes settings only, not ownership or account balance. Use the project's real server permission model, not creative mode as an authorization shortcut. |

Keep scope reviewable. Removing one setOwner call is not acceptance of the whole
surface while another menu, packet or binding interaction still overwrites it.
This source review alone did not establish every card/menu path's exploitability.
The subsequent implementation inspected and covered direct hub binding, card
slot click/quick-move and stale-menu paths with server-side regressions.

## Required regressions

1. Real placement assigns the placer; a second player's interaction cannot
   replace that UUID.
2. Owner configuration succeeds without ownership change; admin configuration
   also leaves the owner and account identity unchanged.
3. Wrong player/menu/position, unsupported action and distant/unloaded targets
   produce no setting, ownership, binding or stock mutation.
4. Request bounds handle Long.MIN_VALUE/Long.MAX_VALUE and ordinary deltas before
   overflow, without granting ownership on rejection.
5. Save/reload, menu reopen and two-player sessions retain the same identity.
6. Existing resource registrations/balances do not migrate to the viewer, and
   no read-only path permits card removal/binding as a side effect.

Build/headless regressions are recorded separately in WIRELESS_ACCESS_BATCH_1.md.
Client and live multiplayer review remain deferred; this source study alone is
not repair evidence or acceptance of the real operator/login lifecycle.
The inventory and decision log are updated to remove the unnecessary initial-
ownership poll and to include createMenu in the known R01 mutation surface.

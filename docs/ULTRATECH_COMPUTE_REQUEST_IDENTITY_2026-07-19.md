# UltraTech Development Log - 2026-07-19: Computer requests for identity and broadcasting arbitration

> English migration draft: historical prose was automatically translated and has not been proofread line by line. Verify claims and terminology against the owning source before quoting or publishing.


## Why?

The lack of capacity of all the machines before that eventually remitted into an anonymous total.The processor panel may thus still display old demand values after the end of the mission;When the total amount exceeds the redundancy of the single reasoned algorithm terminal, it is not possible to indicate which machine submitted the excess application.

This retrofit transformed the computing network from "volume broadcasting" to "requesting broadcasting with identity".Show still in play `FloPS`, No new internal units for players to understand.

## Request for contract

Each research or machine computation request has an eight-digit hexadecimal UUID.The request record contains source, request volume, UUID and status;Keep the same UUID while running from the same source until the broadcast is accepted, the request is completed, the source is cleared or the player is explicitly re-launched.

| Status | Broadcasting behaviour | Machine behavior. |
|---|---|---|
| Waiting for processor | No radio, no blacking. | Continue to wait after installation or commissioning of processors |
| Loadable | Enter the redundancies with 20% | Writing Player Network Cache |
| Over and above installed processors | UUID | The UUID is no longer broadcast. |
| Relaunch | Create a new UUID | New request for re-participation in arbitration |
| Unactive request | Demand and broadcast values are immediately zero | Do Not Show Historical Residues |

The blacklist is for UUID, not for ID, machine type or player.Upgrading processors do not automatically revive rejected old UUID;Re-clicking on the research terminal will start creating a new UUID.The re-implementation of the corresponding operation would also create new requests for space, detection, deployment and blueprint missions with clear operational access.

## Accessed System

- Research terminal and blueprint research terminal.
- Decomposition algorithmic and calculator radio terminals.
- Wireless energy request end.
- Spacecraft navigator, detector transmitter, repeater station transmitter.
- Detection of incoming and outgoing terminals and detection and surveillance terminals.
- Space industrial terminals, deployment plans and mining robotic networks.
- Science fiction giant controller.

The source key of the placed machine consists of the type of machine, the dimensions and the coordinates of squares, so that similar machines with different dimensions or positions will not share the request UUID.

## Archive Migration

Upgrade `PlayerResearchSavedData` to data version `6`:

- Version `5` Research UUID, Sources and blacklists continue to read.
- Version `6`: Add a new machine request table and machine request UUID blacklist.
- Version `5` and earlier versions of anonymous aggregation requests are cleared when first read.They have no source or UUID, and their retention will only create a "ghost demand".
- A valid request will continue to be established in the current state of the study at the next normal operation, and will not be due to the progress of the relocation loss study.

## Panel fixes

The "needs" reading of the reasoning algorithm terminal only indicates that the current retroactive request is available.If there is no request for research, Machine request or left queue, `Demand` with `Request` Show both `0 FloPS`, No longer keep the previous round of historical values.

## Authentication

- `compileJava --offline --no-daemon`: Pass.
- All `requestNetworkCompute` calls have requested a visible source.
- All players maintain their visible computing units as `FloPS`.
- The archive version migration will remove the old anonymous queue and keep the long-standing research UUID status.

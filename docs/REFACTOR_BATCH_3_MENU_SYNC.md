# Batch 3: bounded full-width menu transport

## Scope before implementation

Inspecting all 43 menu source files found seven direct BaseMachineContainer
subclasses. No project menu overrides setData or adds standalone DataSlots.
Most remaining menus register raw ContainerData independently. Existing custom
selection/research packets do not carry machine menu integer fields.

This batch opts in only StageMachineMenu and IndustrialProcessMachineMenu.
Their logical data counts remain 21 and 15. Other menus retain their wire layout
and remain explicit migration work. No registry, DataGen, save-field, resource,
research-budget or energy-cost changes are authorized.

Minecraft 1.20.1 ClientboundContainerSetDataPacket writes both index and value
as signed shorts. Full-width values cannot be proven with a direct Java setter:
the automated tests must encode and decode the actual vanilla packet and use
real menu synchronization entry points.

## Transport contract

Use an opt-in ContainerData adapter on the existing vanilla transport, not a
second packet registry or an unbounded custom message. Keep low words at the
original indices; append high words and per-field commit revisions. Publish the
logical int only when its commit marker arrives. This avoids exposing half-old,
half-new values when either word changes. Unchanged words remain cached for
delta updates. Full initialization and menu reopen must restore every field.

Packets travel on the existing ordered Minecraft connection. This is per-field
commit, not an atomic snapshot of all logical fields or protection against an
arbitrarily reordered transport. Bounds must respect signed-short wire indices.
Raw ContainerListener consumers see transport metadata; logical getters and
ContainerData indices remain unchanged. Existing flag assertions must stay
intact while ignoring appended wire metadata.

Advance the existing strict Forge channel protocol from 1 to 2 so mixed builds
are rejected rather than misinterpreting extra wire fields. Keep all eight
message IDs and directions unchanged. Client and server must update together;
no save migration is needed. No actual two-client handshake is claimed from a
source-level compatibility check.

Use long intermediate arithmetic and bounded results for common progress/energy
scaling and the two opted-in menus' fluid/burn/rate bars. Do not change stored
values or physical units. Other specialized scaling methods are not implicitly
accepted by this batch.

## Gates and rollback

Back up touched source in ignored tmp/refactor-menu-sync before edits. Preserve
all previous uncommitted work. Revert this bounded migration together, including
the protocol version, if needed; do not reset the whole checkout.

Use existing Java 17 / Forge 47.4.4 / Minecraft 1.20.1 / Parchment mappings.
Run build and headless GameTests sequentially, plus Python and static audits.
Test actual wire round trips, boundary integers, signed values, word-isolation,
commit visibility, wraparound, reopen and scaling overflow. Keep the existing
43 server regressions. No runClient or human game review is requested; the owner
has explicitly deferred it. Physical megastructures remain unaccepted.

## Evidence

The owner redirected work to cable quality before this migration was verified.
The pre-fix run executed 47 GameTests, with three failures reproducing FE
truncation, stage progress truncation and scaling overflow. The later 54-test
candidate was not run and must not be reported as accepted.

All unfinished menu-source changes and new adapter/test files were preserved
under ignored `tmp/refactor-menu-sync/suspended-source/`. Only the five files
touched by this batch were restored from their exact pre-batch snapshots. The
new adapter and test source were moved out of production/test compilation.
Previous input/output repairs and the protocol-1 baseline remain in place.
No whole-tree reset or discard of earlier work was performed.

The menu transport issue remains open. Cable review takes priority, and this
document is a suspended proposal rather than implementation evidence.

## Restoration verification attempt

The post-restoration build/server rerun stalled in a configuration-time HTTPS
SSL handshake and was aborted. It did not produce a passing result or execute
the candidate suite. The identified wrapper alone was stopped; no player client
was involved. Thread evidence and status are retained under ignored
`tmp/refactor-menu-sync/restored-baseline-threads.txt` and
`restored-baseline-status.txt`. Source restoration is not equivalent to a fresh
passing build. Repeat verification after resolving the configuration stall.

## Later baseline verification during cable batch 1

The subsequent cable batch build and headless server completed successfully
with protocol 1 and the restored pre-menu-migration source: all 54 tests passed
(the previous 43 plus 11 cable regressions). See `CABLE_EDGE_BATCH_1.md` and
`tmp/cable-edge-batch/green.log`. This resolves the lack of a post-restoration
build result, not the suspended integer transport bug. The 54-test cable suite
is distinct from the unexecuted 54-test menu candidate.

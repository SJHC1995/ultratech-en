# Owner design decisions

Recorded: 2026-12-07, Asia/Taipei.
Scope: UltraTech mod checkout at `C:/ultratech-en`.

These are policy decisions, not evidence of completed implementation.
Keep stable backlog IDs and add regression evidence when each decision lands.

## C02 - Conduit upgrades consume the installed lower-tier conduit

Status: implemented locally in CONDUIT_INTERACTION_BATCH_1.md. Build, DataGen
and all 92 server GameTests passed; client review remains deferred.

- An occupied conduit kind may only be upgraded to a higher valid tier.
- Same-tier replacement and downgrading are refused without consuming the held
  item or changing the installed conduit.
- During a successful survival-mode upgrade, the installed lower-tier conduit
  is consumed as an intentional upgrade cost. It is not returned or dropped.
- The successful upgrade consumes the new conduit item under the existing
  survival-item rules. Preserve creative-mode non-consumption of held items.
- Unrelated kinds and existing face settings remain unchanged.
- This policy does not decide whole-bundle break drops, individual-kind removal,
  or transfer-residual recovery. Ask about those separately.

Acceptance must cover an allowed upgrade, a same-tier refusal, a downgrade
refusal, repeated interactions, survival/creative item accounting and unrelated
bundle contents. Tier ordering and valid kind/tier pairs must come from the
existing catalogs, not a newly invented ordering.

The previous recommendation to return the old conduit is superseded by the
owner's explicit choice to consume it. Do not report this approved cost as an
accidental item-loss bug; accidental consumption on refused operations remains
a defect.

## C03 - Normal bundle removal drops individual installed conduits

Status: implemented locally in CONDUIT_INTERACTION_BATCH_1.md, including the
missing pickaxe harvest tag and actual survival break/rebuild regressions.
Explosion recovery remains the legacy shell behavior, not a new design choice.

- Normal removal of a bundle drops each currently installed conduit separately.
- Each dropped conduit retains its installed kind and tier.
- Shared face-mode settings are not preserved in those individual items.
- Do not also drop a duplicate empty bundle or return previously consumed
  lower-tier upgrade inputs.
- This decision covers normal removal only. Explosion behavior, creative-mode
  deletion and individual-lane removal remain separate policies.

Acceptance must cover normal break/rebuild for one to four installed kinds,
correct tier counts, no duplicate drops and no recovery of old upgrade costs.

## C04 - Persist undelivered transport residuals

Status: owner approved temporary residual storage; implementation pending.

- Already extracted resources that cannot be delivered or returned may be
  retained in a transport residual buffer instead of being discarded.
- The buffer persists with the save and retries delivery later. Additive,
  optional save fields are authorized for this purpose; existing IDs and keys
  remain compatible.
- This applies to the item, fluid and energy/strain transport cases presented
  in the decision question, subject to their existing resource semantics.
- Capacity, validation, accounting, retry ordering and throughput limits still
  need an implementation contract. This is not approval for unlimited storage,
  bypassing tier rates or treating heat, FE and SU as interchangeable.
- This decision does not establish atomicity with arbitrary external handlers
  or guarantee correctness against handlers that fabricate resource reports.

Acceptance must cover partial acceptance, failed refunds, retained metadata,
unload/reload, retry without duplication and bounded accounting. The removal
exception is now decided below: intentional conduit removal discards the
associated residuals. Explosion behavior remains a separate policy.

## C05 - Thermal conduits transport genuine heat, not FE

Status: owner approved genuine heat transport and direct migration of existing
thermal conduits; implementation pending.

- THERMAL must represent heat transport, not the current FE transfer with an
  HU/t label.
- The redesigned thermal conduit connects to compatible heat endpoints, not
  FE-only machines. Do not silently interchange FE, heat, SU or research FloPS.
- This approves the functional direction, not an invented heat API or a required
  third-party dependency. Inspect actual existing producers, consumers and
  supported integration contracts before selecting the implementation.
- Existing thermal conduits may migrate directly to genuine heat transport.
  Retain their installed kind/tier and face settings; existing connections to
  FE-only endpoints disconnect. Do not replace them with electrical conduits.
- Back up the save before applying this behavior-changing upgrade. Functional
  approval does not authorize launching a client or modifying player saves now.

Acceptance must demonstrate real heat-source/consumer behavior, appropriate
units and rejection of FE-only endpoints. A legacy-save fixture must retain the
thermal tier and face settings while disconnecting FE-only neighbors; no free
replacement electrical conduit or silent FE-to-heat conversion is introduced.

## R01 - Restrict wireless configuration to the owner and administrators

Status: recommended policy accepted by the owner; implemented locally in
WIRELESS_ACCESS_BATCH_1.md, with build and 75 server GameTests passing.

- Only the device owner and authorized server administrators may modify
  wireless request amounts, receiver priority, standby and related settings.
- An ordinary configuration request never changes the device owner, including
  a request from an administrator or one with an invalid action.
- Other nearby players cannot obtain ownership by sending configuration packets.
- Preserve existing loaded-position, component-type and distance checks. Validate
  actions and authorization before applying any mutation.
- Initial ownership assignment, explicit ownership transfer and sharing/team
  features are not silently decided by permission to edit configuration.

Acceptance must cover owner, administrator and other-player requests, closed or
wrong menus, invalid actions, and distant/unloaded targets. Rejected requests
must change neither configuration nor owner. Implementation evidence is in
WIRELESS_ACCESS_BATCH_1.md; live two-player/operator-list acceptance is deferred.

## C18 - Allow individual conduit-kind removal

Status: owner accepted individual removal; implementation pending.

- A player may remove one installed conduit kind without dismantling the other
  kinds in that bundle.
- Return the removed conduit at its currently installed tier. Do not recover
  lower-tier items previously consumed as upgrade costs.
- Preserve remaining installed conduits and existing shared face settings.
- The exact selection/control interaction and handling of the final empty bundle
  require an implementation contract, not an undocumented destructive wrench mode.
- The subsequently approved removal exception below allows discarding residuals
  associated with the removed conduit. Preserve remaining kinds and their buffers.

Acceptance must cover each installed kind, tier-correct returns, unaffected
neighboring kinds/settings and no duplicate or historical-upgrade returns.

## C04 removal exception - Discard residuals when intentionally dismantling

Status: owner explicitly chose loss of stored residuals on intentional removal;
implementation pending.

- Normal intentional removal does not return buffered resources. Discard the
  residuals belonging to the removed conduit kind or removed whole bundle.
- Return installed conduit items under C03/C18. Do not create a residual-recovery
  item, refund resources elsewhere or require buffers to be empty before removal.
- Removing one kind must not discard residuals belonging to kinds left installed.
- Runtime backpressure, failed deliveries, save/reload and ordinary chunk unload
  still retain residuals under C04. This exception is not permission to void
  resources during normal operation or when saving the world.
- Whole-bundle explosion and creative-deletion policies are not decided here.

Tests must distinguish intentional removal from unload/reload, verify target-kind
buffer clearing and unaffected remaining kinds, and prevent old residual data
from reappearing after replacement or reload.

## C15 - Reset fractional item-transfer timing on split or merge

Status: owner chose reset, not the previous keep-on-node recommendation;
implementation pending.

- An actual network split or merge resets the affected item network's fractional
  transfer timing, which has not yet accumulated a complete item transfer.
- This is transport timing, not stored item count. Do not delete buffered items,
  fluid, energy or other resource stocks when resetting the timer.
- Clear relevant affected-node remainder state so a later controller election
  cannot revive pre-change fractional timing from an inactive member.
- Ordinary rediscovery, unchanged ticks, saving and loading without an actual
  topology change must not repeatedly reset the timer or prevent low-rate flow.
- Retain minimum-position controller election and existing rate calculations.

Acceptance must cover split, merge, re-election, low-rate recovery and inactive
member remainder state, while proving that actual stock and residual buffers
are unchanged by timer reset. This intentionally supersedes keeping the old
fractional timing through a topology change.

## P02 power loss - Reset ordinary processing progress

Status: owner chose progress reset on power failure for ordinary industrial
processing; broader interruption policy remains partially undecided.

- When ordinary processing cannot continue because power is insufficient,
  reset its accumulated processing progress rather than pausing it.
- When power returns, processing starts again from zero. Previously consumed
  energy is not refunded.
- This decision does not authorize extra ingredient/fluid loss or output
  duplication; preserve the prepared internal resource-completion contract.
- Machines with explicit instability, interruption loss or other special domain
  behavior retain their separately specified rules; do not flatten them into
  this ordinary-machine policy.
- Output blockage, missing inputs, recipe changes and unload/reload behavior
  are not automatically decided by this power-loss choice.

Acceptance must cover a partially progressed ordinary batch, insufficient
power, zero progress after interruption and restart with fresh progress after
power recovery, with no energy refund or unintended stock mutation.

## P02 blocked outputs - Pause ordinary processing

Status: owner chose pause on blocked outputs for ordinary processing;
implementation pending.

- When an ordinary batch is blocked only because its item/fluid output capacity
  is full, retain its accumulated progress instead of resetting it.
- Resume after sufficient output space is available. While blocked, do not
  advance progress, charge additional processing energy or commit batch inputs.
- Previously spent energy is not refunded. This pause does not override the
  separately approved power-loss reset: if power also fails, that reset applies.
- Preserve special domain costs and standby/burn rules where separately defined;
  this is not a universal rewrite of kiln, infuser or generator behavior.
- Missing-input, changed-recipe and unload/reload policies still need their own
  contracts; retaining progress must not allow an unrelated recipe to inherit it.

Acceptance must cover full item outputs, full/tag-incompatible fluid outputs,
unchanged progress/stock while blocked and exact completion after space is freed.
Include the combined power-loss case to prevent output blocking from bypassing
its approved reset rule.

## P02 missing inputs - Reset ordinary processing progress

Status: owner chose reset on missing required inputs for ordinary processing;
implementation pending.

- If required item inputs or input fluids become insufficient during ordinary
  processing, reset accumulated progress rather than waiting with retained work.
- After replenishment, processing starts from zero. Previously consumed energy
  is not refunded; do not additionally destroy remaining ingredients or fluids.
- This is separate from output-capacity-only blockage, which pauses under the
  preceding decision. Missing inputs still reset progress if outputs are also full.
- Preserve explicitly special domain interruption/failure behavior. This decision
  does not authorize transferring progress to a different recipe.

Acceptance must cover item and fluid shortages introduced mid-batch, replenishment,
combined output blockage and no unintended stock mutation during reset. Recipe
selection/identity across valid recipe changes remains a separate decision.

## P01 - Lock the active recipe until completion or explicit cancellation

Status: owner chose recipe locking rather than automatic switch/reset;
implementation pending.

- Once an ordinary batch starts, retain its specific recipe identity until that
  batch completes or is explicitly cancelled. Do not automatically switch to a
  different valid recipe after the inputs change.
- Power loss and missing required inputs still reset processing progress under
  P02, but do not by themselves release the recipe lock. Replenishment resumes
  the same locked recipe from zero.
- Output-capacity-only blockage retains both progress and recipe lock.
- A manual cancel ends the active batch/lock and discards its processing progress;
  previously spent energy is not refunded. Do not additionally delete remaining
  input stock under this cancellation rule.
- Keep lock identity through save/reload using a compatible optional identity
  field; this is not approval to rename existing IDs or save keys. Characterize
  legacy progress without an identity and datapack-removed/changed recipes before
  selecting the migration/reload fallback.
- The cancel action needs a valid server-side menu/permission contract. Starting
  another recipe must never inherit the locked batch's progress.

Acceptance must cover changed valid inputs, temporary shortages, power loss,
output blockage, completion, explicit cancel and reload. Verify that the locked
recipe stays selected until the allowed release, that each interruption resets
or retains only the approved state, and that no unrelated recipe receives work.

## P03 - Adopt the reference-backed automation direction

Status: owner accepted the approach and selected the same logistics preset for
new and legacy ordinary machines. The complete-system directive below records
the source-backed energy baseline; implementation remains pending.

- Configure supported resources independently by machine face, with INPUT,
  OUTPUT, BOTH and DISABLED modes where applicable.
- Enforce both face permissions and slot roles. BOTH is not permission to drain
  ordinary input slots or insert into output slots.
- Preserve manual GUI rules and separate fuel/catalyst/container semantics.
- Keep active pull/push controls independent of passive pipe access; the reviewed
  proposal starts those active controls disabled, not implicitly enabled by IO.
- Reference architectural patterns from the inspected Minecraft 1.20.1 sources;
  do not copy entire upstream frameworks or change the pinned UltraTech platform.
- The owner's general agreement was not blanket approval of unasked details.
  Subsequent entries now specify new/legacy logistics and the source-backed
  energy baseline. Unsupported resource types still require explicit contracts.

The evidence and bounded acceptance matrix are in
MACHINE_AUTOMATION_REFERENCE_REVIEW.md. No automation production change has
been made merely by recording this direction.

## P03 new-machine preset - Left input and right output

Status: owner chose the explicit left-input/right-output preset;
implementation pending.

- Newly placed ordinary industrial machines default supported item/fluid access
  to input on the left and output on the right. Other logistics faces are disabled.
- Left/right refer to the machine front-view convention used by its configuration
  UI, not fixed world compass directions. Keep that convention consistent when
  rotating the machine and displaying its face configuration.
- Players may subsequently configure supported faces. Slot-role protections still
  apply, including in BOTH mode; this is not permission for arbitrary slot access.
- Energy configuration is independent and is not decided by this logistics preset.
- Retain separately specified special fuel/catalyst/container rules. Unsupported
  resource types do not gain capabilities just to satisfy the generic preset.
- The subsequent legacy decision below applies this logistics preset to old
  ordinary machines as well. Migrate once, not on every subsequent load.

Acceptance must cover all supported orientations, initial UI/configuration parity,
save/reload and per-resource role enforcement. Active transport controls remain
separate from passive side permissions.

## P03 legacy initialization - Use the same left-input/right-output preset

Status: owner chose uniform new/legacy logistics behavior and accepted reconnecting
existing factories; implementation pending.

- Previously placed ordinary industrial machines migrate to the same supported
  item/fluid default: left input, right output, other logistics faces disabled.
- Do not preserve the old all-side item/bottom-fluid routing as an implicit legacy
  exception. Slot-role protection applies to the migrated machines too.
- Perform initialization once for an eligible legacy configuration. Do not reset
  player-edited valid face settings on every reload or later startup.
- Keep existing inventory, fluid contents and processing data intact. This choice
  changes automation routing, not ingredient ownership or registered machine IDs.
- Use the same documented front-view/rotation convention for both old and new
  machines. Back up saves and explain that old factories may need reconnection.
- This migration applies to ordinary logistics. The complete-system directive
  below supplies the ordinary FE-consumer baseline; special generator, heat, SU,
  multiblock and domain-port behavior is not inferred from logistics settings.

Acceptance must cover legacy initialization, stable subsequent reloads, player
reconfiguration, preserved resources, rotated machines and intended rejection of
old-side access after migration.

## P03 complete-system directive - Follow a coherent reference lifecycle

Status: owner requested full, coherent reference borrowing rather than continued
piecemeal engineering-default questions; implementation pending.

- Trace the entire machine IO chain: profile, relative faces, slot roles, active
  transfer, UI, validated server actions, copy/settings transfer, persistence,
  initial/live synchronization, cache invalidation and reload.
- Use the pinned Minecraft 1.20.1 Mekanism configurable-machine lifecycle as the
  primary architectural reference, critically cross-checked with Thermal/EnderIO.
  This is an engineering reference choice, not an assertion that the owner named
  Mekanism as the only acceptable implementation.
- Retain explicit owner choices, especially left-input/right-output logistics for
  new and legacy ordinary machines and one-time migration preserving later edits.
- The inspected ordinary Mekanism consumer composes an independent energy input
  configuration covering all faces. Use six-face FE input for equivalent ordinary
  UltraTech consumers as a source-backed engineering baseline, not as a separately
  claimed explicit answer to the preceding unanswered binary question.
- Do not grant consumers energy output or infer generator/heat/SU behavior.
- Resolve source-backed engineering details without repeatedly polling the owner.
  Continue asking one at a time for genuine gameplay, compatibility or rights
  decisions that source inspection cannot resolve.
- Borrow a complete functional architecture, not third-party assets/code wholesale,
  unneeded dependencies, upstream omissions or fake unsupported capabilities.

See MACHINE_AUTOMATION_REFERENCE_REVIEW.md for the complete trace and per-layer
acceptance contract. Existing game-review restrictions remain in force.

## P02 unload/restart - Preserve recipe lock and processing progress

Status: owner chose to preserve processing state across chunk unload and server
shutdown/restart; implementation and verification pending.

- Save and restore the active recipe identity/lock and accumulated processing
  progress. Unload or shutdown alone is not a power-loss event or cancellation.
- Do not grant catch-up progress or output for unloaded/offline time.
- After load, validate actual power, required inputs, output capacity and recipe
  validity before processing. Power/input failures still reset progress under P02;
  output-capacity-only blockage still pauses. Keep the active lock under P01.
- Inventories, fluid/energy stocks and transport residuals retain their separately
  defined persistence rules. Do not confuse unload with intentional dismantling,
  which has an approved residual-loss exception.
- A player disconnect alone does not imply that a still-loaded server machine
  stops or unloads. Do not add an owner-online gate through this decision.

Acceptance must cover mid-batch NBT/reload, actual unload/reload and restart,
no offline catch-up, valid resume, blocked-output pause, and post-load power/input
reset without unintended stock changes or transfer to another recipe.

## R01 ownership baseline - Preserve existing placement assignment

Status: owner directed use of same-purpose references instead of another binary
ownership poll. Existing local placement behavior is confirmed and retained;
the bounded repair is implemented and headless-verified. See
WIRELESS_ACCESS_BATCH_1.md for exact scope, commands and residual risk.

- WirelessPowerBlock.setPlacedBy already assigns the placing server player.
  Preserve that behavior rather than inventing first-view or first-use claiming.
- The identified defects are later reassignment by createMenu and the request/
  receiver config packets. Remove those ownership side effects as part of the
  complete owner/admin configuration boundary previously approved.
- Flux Networks 1.20.1 separately records device placement ownership and network
  access roles. Powah 1.20.1 resolves wireless energy by stored owner UUID; its
  stored-owner re-placement policy differs. Do not pretend all peers are identical.
- This is a source-backed engineering baseline, not a fabricated explicit owner
  answer to the unanswered placement-versus-claiming question.
- Keep existing valid saved ownership and UUID-keyed accounts. Ordinary viewing,
  configuration and admin overrides cannot select another player's energy account.
- Do not automatically assign a missing legacy UUID to the next viewer; inspect
  those cases and use controlled repair rather than guessing ownership.

See WIRELESS_OWNERSHIP_REFERENCE_REVIEW.md for pinned peer sources, local method
locations, the complete mutating-entry-point surface and acceptance cases.

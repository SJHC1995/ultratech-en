# P03: machine automation reference review

Review date: 2026-12-07, Asia/Taipei.
Status: owner requested a coherent whole-system reference rather than piecemeal
feature selection. The complete-system contract below supersedes pending
engineering-default questions. Implementation remains pending.
No production code, dependencies, generated resources or saves changed.

## Version and evidence boundary

The inspected upstream snapshots all declare Minecraft 1.20.1:

| Project | Branch inspected | Pinned commit |
| --- | --- | --- |
| Mekanism | 1.20.x | `96c736241e308a9cf1c73f7dcfa9aa221ea559d3` |
| Thermal Core | 1.20.1 | `5892f3303cbedb19064b364e383531d1351d73f2` |
| CoFH Core | 1.20.1 | `e39610bbdadc3309b3b353a672cf3a6ded90b4ac` |
| EnderIO | 1.20.1 | `18ee1b17bf6879298e911fff751204b07f2e4228` |

Their source and build mappings are not drop-in UltraTech APIs. UltraTech stays
on Forge 47.4.4, Java 17 and Parchment 2023.06.26-1.20.1. No newer-version search
excerpt, changelog or memory of an older release is substituted for these files.
Temporary downloaded reference files and the URL manifest are under ignored
`tmp/automation-reference/`; they are not imported into the mod or distributed.

## What the sources actually show

### Mekanism: resource-specific side configuration and slot roles

`TileComponentConfig` holds configuration per transmission type. Its side-change
path invalidates the affected capabilities, saves configuration and notifies
the appropriate consumers. `ConfigHolder` translates world faces through the
machine orientation and invalidates cached side information after orientation
or configuration changes. Separate input/output slot classes constrain external
automation independently from selecting a face mode. Auto-ejection is managed
by a separate component rather than implied by every accessible output face.

Relevant primary sources:

- [Configuration component](https://github.com/mekanism/Mekanism/blob/96c736241e308a9cf1c73f7dcfa9aa221ea559d3/src/main/java/mekanism/common/tile/component/TileComponentConfig.java).
- [Directional holder](https://github.com/mekanism/Mekanism/blob/96c736241e308a9cf1c73f7dcfa9aa221ea559d3/src/main/java/mekanism/common/capabilities/holder/ConfigHolder.java).
- [Input slot](https://github.com/mekanism/Mekanism/blob/96c736241e308a9cf1c73f7dcfa9aa221ea559d3/src/main/java/mekanism/common/inventory/slot/InputInventorySlot.java),
  [output slot](https://github.com/mekanism/Mekanism/blob/96c736241e308a9cf1c73f7dcfa9aa221ea559d3/src/main/java/mekanism/common/inventory/slot/OutputInventorySlot.java).
- [Ejector](https://github.com/mekanism/Mekanism/blob/96c736241e308a9cf1c73f7dcfa9aa221ea559d3/src/main/java/mekanism/common/tile/component/TileComponentEjector.java).

### Thermal: distinct handler views and independent transfer controls

`Reconfigurable4WayBlockEntity` selects input, output or combined item/fluid
capabilities from its face configuration. It maintains different views and
invalidates replaced handlers. Active input/output transfer is separately gated
by `TransferControlModule`; a face mode alone is not the whole transport policy.
Its orientation update rotates side settings. CoFH's inventory wrappers provide
operation-level insertion/extraction checks, not just decorative face colors.
Feature availability and defaults depend on the machine; do not claim every
Thermal machine begins with the same configuration.

- [Reconfigurable machine base](https://github.com/CoFH/ThermalCore/blob/5892f3303cbedb19064b364e383531d1351d73f2/src/main/java/cofh/thermal/lib/common/block/entity/Reconfigurable4WayBlockEntity.java).
- [IO handler](https://github.com/CoFH/CoFHCore/blob/e39610bbdadc3309b3b353a672cf3a6ded90b4ac/src/main/java/cofh/lib/common/inventory/IOItemHandler.java),
  [restriction wrapper](https://github.com/CoFH/CoFHCore/blob/e39610bbdadc3309b3b353a672cf3a6ded90b4ac/src/main/java/cofh/lib/common/inventory/ItemHandlerRestrictionWrapper.java).
- [Configuration states](https://github.com/CoFH/CoFHCore/blob/e39610bbdadc3309b3b353a672cf3a6ded90b4ac/src/main/java/cofh/lib/api/control/IReconfigurable.java).

### EnderIO: slot layout and side mode both gate automation

`MachineInventory.Wrapped` checks the slot layout and the selected side mode
before external insertion/extraction. `MachineInventoryLayout` separately
describes GUI access, so external restrictions need not prevent manual recovery.
`IOMode` distinguishes passive accessibility from active push/pull: its NONE
mode permits external IO without forcing transfers; DISABLED is the closed
mode. Do not copy enum labels without their semantics. `IOConfig` handles
orientation and side-change notifications, while inventory capabilities have
side-specific cache invalidation.

- [Machine inventory](https://github.com/Team-EnderIO/EnderIO/blob/18ee1b17bf6879298e911fff751204b07f2e4228/src/machines/java/com/enderio/machines/common/io/item/MachineInventory.java).
- [Slot layout](https://github.com/Team-EnderIO/EnderIO/blob/18ee1b17bf6879298e911fff751204b07f2e4228/src/machines/java/com/enderio/machines/common/io/item/MachineInventoryLayout.java).
- [IO modes](https://github.com/Team-EnderIO/EnderIO/blob/18ee1b17bf6879298e911fff751204b07f2e4228/src/api/java/com/enderio/api/io/IOMode.java),
  [side configuration](https://github.com/Team-EnderIO/EnderIO/blob/18ee1b17bf6879298e911fff751204b07f2e4228/src/machines/java/com/enderio/machines/common/io/IOConfig.java).

## Local UltraTech findings

Owner: `src/main/java/com/halfsword/ultratech/blockentity/IndustrialProcessMachineBlockEntity.java`.

- The backing `ItemStackHandler.isItemValid` already rejects insertion into
  output slots and applies a fuel check to the primitive-kiln fuel slot.
  It is inaccurate to call the current inventory completely unrestricted.
- `getCapability` nevertheless returns the same `lazyItems` for every queried
  side. There is no external extraction override preventing input-slot removal.
- Fluids currently select output only for DOWN and input for other directions;
  that is a fixed routing convention, not a player-configurable resource map.
- Capability creation/removal exists in `onLoad`/`invalidateCaps`, but per-resource
  face edits and their cache/update lifecycle are not implemented here.
- `SideModeBlockEntity` already defines DISABLED, INPUT, OUTPUT and BOTH. Its
  existing bundle semantics remain untouched by this machine-automation proposal.
- Existing multiblock controllers use `RangedWrapper`, and the port block entity
  has a delegating item handler. Reuse appropriate range/delegation concepts
  after checking consumers. A ranged view alone does not forbid extraction
  from its input slots; it is not the complete permission solution.

Nearest local sources to read before implementation:

- `src/main/java/com/halfsword/ultratech/blockentity/SideModeBlockEntity.java`
- `src/main/java/com/halfsword/ultratech/blockentity/PlantMultiblockControllerBlockEntity.java`
- `src/main/java/com/halfsword/ultratech/blockentity/MultiblockPortBlockEntity.java`
- `src/main/java/com/halfsword/ultratech/menu/BaseMachineContainer.java`

## Reference-backed direction - accepted in principle

Use the resource separation of Mekanism, operation/slot gating demonstrated in
EnderIO and Thermal, and independently controlled active transfer. Do not import
their class trees, registries, copyrighted implementation or assets wholesale.

1. Provide a six-face configuration panel relative to machine orientation.
   Keep material faces distinct from energy faces: disabling item access must
   not accidentally disable the independently configured energy input.
2. For supported item/fluid resources, expose INPUT, OUTPUT, BOTH and DISABLED.
   BOTH permits the approved input and output operations on the same face; it
   never grants arbitrary access to every slot.
3. Ordinary input slots accept valid inputs but cannot be drained by external
   automation. Output slots permit extraction, not external insertion. Retain
   the GUI's manual slot rules and special fuel/catalyst/container behavior.
4. Keep automatic pull and automatic push separate from passive access. Proposed
   default: active transfer off until enabled. Pipes may still insert/extract
   through permitted faces when those machine-driven switches are off.
5. Keep processing/internal stock mutation separate from public capability views.
   Explicitly test null-side access rather than treating it as an unrestricted
   public shortcut. The inspected mods differ in their internal/null contracts.
6. Persist configuration, synchronize its UI and invalidate/refresh affected
   capability views and neighbors on a change or rotation. Cached old handlers
   must not retain privileges after a face is disabled.
7. The owner selected left input/right output for supported item/fluid access on
   new ordinary machines, with other logistics faces disabled and energy separate.
   Special families retain their explicit contracts. The owner also approved
   one-time legacy initialization to this layout, accepting reconnection of old
   factories. Preserve later player edits; energy defaults remain independent.
8. Bind UI edits to validated server-side menu/position/action handling. Keep
   existing registries, staged content, saved keys, FE/SU/heat/FloPS boundaries
   and the previously approved interruption/recipe-lock policies.

Energy-generating, heat, gas, multiblock and special-domain machines need their
own supported modes. A consuming machine must not gain energy export simply
because its item face supports BOTH. This is not approval to add fictional
capabilities for unsupported resources.

## Bounded implementation and acceptance

Start with one ordinary machine family and keep existing private processing
helpers and GUI slot rules. Add a small permission owner and capability views,
not a universal machine superclass. Move further families only with their own
fuel/catalyst/container and compatibility cases.

Required tests before accepting an implementation:

- Every face and supported mode crossed with input/output/special slot roles.
- A combined face cannot extract ordinary inputs or insert into outputs.
- Manual recovery still follows existing GUI rules; internal completion works.
- Items and fluids can use the same physical face independently of energy.
- Active transfer off versus on, with passive pipe access unchanged.
- Mode changes/rotation invalidate cached views; stale wrappers cannot act.
- Initial load, configuration sync, save/reload and legacy presets.
- Full targets, partial acceptance, NBT and the approved residual/removal rules.
- Existing recipe-lock, power-loss reset, missing-input reset and blocked-output
  pause behavior remain separate and intact.

Build and server regressions are required for later code work; DataGen runs if
new language/model/registration data is introduced. Client review remains deferred
by the owner and must not be claimed from server tests. This source-review task
only checks reference availability, version declarations and ASCII documentation.

## Complete-system contract following the owner's clarification

The primary structural reference is now Mekanism's complete configurable-machine
IO lifecycle at the pinned 1.20.1 commit above. Thermal and EnderIO remain useful
comparisons, not three unrelated frameworks to splice together. Complete means
that each supported function closes the UI, authority, capability, execution,
persistence, synchronization and invalidation chain. It does not mean importing
all Mekanism features, assets, dependencies or its entire machine inheritance tree.

### Verified extension of the source trace

- [Electric-machine composition](https://github.com/mekanism/Mekanism/blob/96c736241e308a9cf1c73f7dcfa9aa221ea559d3/src/main/java/mekanism/common/tile/prefab/TileEntityElectricMachine.java)
  composes item/energy configuration with the ejector and independently creates
  its energy input configuration. Combined with the input-config builder, this
  establishes all-face energy input for this ordinary consuming-machine example.
- [Configuration state and defaults](https://github.com/mekanism/Mekanism/blob/96c736241e308a9cf1c73f7dcfa9aa221ea559d3/src/main/java/mekanism/common/tile/component/config/ConfigInfo.java)
  distinguish supported roles, allowed faces and auto-ejection state. Its item
  defaults are not identical to the owner's left/right-only logistics preset;
  retain that deliberate UltraTech difference.
- [Side configuration UI](https://github.com/mekanism/Mekanism/blob/96c736241e308a9cf1c73f7dcfa9aa221ea559d3/src/main/java/mekanism/client/gui/element/window/GuiSideConfiguration.java)
  exposes resource tabs, relative-face buttons, supported-mode feedback,
  auto-eject and clear-side controls, with GUI-specific state tracking.
- [Proxy item access](https://github.com/mekanism/Mekanism/blob/96c736241e308a9cf1c73f7dcfa9aa221ea559d3/src/main/java/mekanism/common/capabilities/proxy/ProxyItemHandler.java)
  illustrates guarded operation views over an owned inventory. Preserve the
  operation checks when an external mod retains a handler reference.
- [Configurable-machine composition](https://github.com/mekanism/Mekanism/blob/96c736241e308a9cf1c73f7dcfa9aa221ea559d3/src/main/java/mekanism/common/tile/prefab/TileEntityConfigurableMachine.java)
  includes configuration transfer plus ejector lifecycle. Treat configuration
  copying as a supported interaction with compatibility checks, not raw NBT overwrite.
- [Configuration update handling](https://github.com/mekanism/Mekanism/blob/96c736241e308a9cf1c73f7dcfa9aa221ea559d3/src/main/java/mekanism/common/network/to_server/PacketConfigurationUpdate.java)
  supplies an action/state flow reference. Inspection of that handler alone is
  not proof of a complete menu/authorization boundary. UltraTech must retain its
  own validated menu, target, distance, supported-mode and permission checks.

The trace also read RelativeSide, BasicInventorySlot and the configuration
component's persistence/update-tag/GUI-sync paths. The temporary manifest is
`tmp/automation-reference/mekanism-io-lifecycle-sources.json`.

### Required layers: no decorative or half-connected features

| Layer | UltraTech implementation requirement | Acceptance boundary |
| --- | --- | --- |
| Per-machine profile | Declare only genuinely supported resources and container roles. Keep fuel, catalysts and empty-container recovery explicit. | Unsupported capabilities never appear just to fill UI tabs. |
| Relative geometry | Front/back/left/right/top/bottom share one orientation mapping for UI, wrappers, ejection and overlays. | All supported rotations preserve the same physical meaning. |
| Face configuration | Independent configuration per supported resource, with input/output/combined/disabled roles as appropriate. | Disabling items does not silently alter independent energy access. |
| Slot/container roles | External access checks both the face and target container role. Internal processing and GUI recovery remain separate. | Combined access cannot drain ordinary inputs or insert into outputs. |
| Active movement | Implement real ejection through permitted output faces with bounded accounting, independent of passive access. | A toggle changes actual behavior, not just its label; full/partial endpoints cannot void resources. |
| Configuration UI | Resource tabs, six-face diagram, mode feedback, ejection toggle, clear/reset controls and unsupported-state explanations. | Each control changes the validated server state and displays the returned state. |
| Config transfer | Copy/paste only a compatible profile/settings set through an appropriate existing tool/menu interaction. | Reject unsupported modes and do not copy stock, progress, ownership or resource balances. |
| Persistence | Store resource settings and active-transfer flags under compatible optional data. Apply approved legacy initialization once. | Subsequent reloads retain player edits and do not rerun migration. |
| Initial and live sync | Distinguish persistent configuration, world-facing render state and menu-only flags. | Fresh load, open/edit/close/reopen and multiple observers agree. |
| Capability lifecycle | Correctly invalidate/rebuild affected views and notify neighbors on face/profile/orientation changes. | Previously cached handlers cannot keep bypassing a closed face. |
| Bounded execution | Respect rate limits, resource identity/NBT and approved residual/removal rules; avoid repeated graph/framework work. | Measurements and conservation tests, not invented performance claims. |
| Authority and reload | Validate packet action, actual menu/target, distance, loaded state and applicable permissions; handle removed/changed data. | Rejected edits mutate nothing; no ownership reassignment through configuration. |

### Engineering baseline versus explicit owner choices

- Keep the owner's new/legacy ordinary-machine item/fluid preset: left input,
  right output, other logistics faces disabled. Do not claim this is Mekanism's
  exact item default.
- For ordinary FE-consuming machines, use independent six-face FE input as the
  reference-backed engineering baseline. Do not ask the owner to choose it again
  as though the inspected reference provided no answer. This grants no output
  capability to consumers and says nothing about generators, SU or heat devices.
- Generic active ejection begins off unless an existing machine-specific contract
  explicitly requires it. Passive pipe access remains independent.
- Mekanism's ejector is not evidence that ordinary Mekanism machines actively
  pull inputs. Any retained UltraTech active-pull control is the separately
  identified Thermal-inspired extension: it needs real execution/tests, otherwise
  mark it unsupported rather than display a working-looking no-op toggle.
- Preserve the approved recipe lock, power/input progress reset, output-only
  pause, conduit upgrade costs and removal/residual rules. Reference borrowing
  does not silently replace those UltraTech gameplay decisions.
- Color/strict-routing features require a corresponding real transport contract.
  Do not expose upstream-specific chemical tanks, energy-item slots, filters or
  channel controls for containers/protocols that UltraTech does not implement.
  Document applicability; completeness is not an excuse to fabricate capabilities.

### Delivery rule

Implement the coherent system in reviewable commits, but accept a machine family
only when all applicable rows above are connected and tested. An isolated helper,
UI mockup, copied enum or successful compile is not a complete IO implementation.
Do not introduce a second registration/network framework or a mandatory Mekanism
dependency. Add development tests, preserve existing regressions, regenerate only
affected data, and keep the owner's deferred client-review boundary explicit.

This section is the implementation contract, not a claim that these layers are
already implemented. No additional production changes were made by this review.

# Machine GUI - Read-only Review

Date: 2026-12-09

## Boundary

The user requested inspection first. No gameplay code, menu, screen, registry,
recipe, generated resource or packet was changed during this review. This
document records source findings against the previous real-client screenshot,
not a new GUI implementation or another completed client test.

Environment checker: exit 0, Minecraft 1.20.1 / Forge 47.4.4 / Java 17 /
Parchment 2023.06.26-1.20.1. The active checkout is `C:/ultratech-en`.

## Confirmed findings

### G1: Background texture dimensions do not match the blit overload

`BaseMachineScreen.renderBg` draws `textures/gui/machine_base.png` using the
six-integer `GuiGraphics.blit` overload. The generated PNG is 176x166.

The owning mapped Forge 47.4.4 runtime class was inspected with `javap`.
That overload supplies texture dimensions 256 and 256 internally. It therefore
does not map the complete 176x166 PNG to the requested panel. At UV origin zero,
the requested region covers roughly the first 121x108 source pixels, enlarged
to the panel. This explains the distorted/cut-off panel independently of style.

Do not fix this by manually stretching the generated PNG. Fix the owning
draw contract and regenerate only if its DataGen source changes.

### G2: One baked slot pattern cannot represent the actual menus

`ModMachineGuiTextureProvider` bakes two 3x3 grids at x=24 and x=132,
y=26, pitch=18. The final right-hand frame begins at x=168 and extends to
x=186 on a 176-wide image, so the generator itself clips that frame.
It draws no player-inventory/hotbar slot grid.

Actual menus differ:

| Menu family | Actual machine-slot arrangement |
| --- | --- |
| Industrial process | Three inputs at x=30 and three outputs at x=122, y=26/48/70. Primitive kiln is a separate layout with two offscreen reserved output slots. |
| Stage | Up to nine input slots through `addInputGrid`; player slots are added first, unlike several other families. |
| Steam turbine | No machine item slots; only player inventory. A baked machine-item grid is misleading. |
| Concept | Two inputs at x=26 and two outputs at x=134. |
| Superconducting factory | Two inputs at x=26 and two outputs at x=134. |
| Cosmic megamachine | Six inputs in a 3x2 grid and four outputs in a 2x2 grid. |
| Sci-fi megastructure | Six inputs in a 3x2 grid and four outputs in a 2x2 grid. |

Seven screen classes directly extend `BaseMachineScreen`. This is seven screen
families, not seven individual machines. Do not change the base panel while
testing only the electrolyzer. Decorative slot frames should follow actual
visible `Slot` coordinates, excluding intentional offscreen reserved slots.
Do not reorder menu slots: shift-click logic depends on existing index ranges.

### G3: Industrial-process machine and player regions overlap

The third input/output slots start at y=70 and occupy 16 pixels, ending at
y=86. Standard player inventory starts at y=84. The last machine row therefore
overlaps the first player row vertically.

The player inventory label starts at y=72; the output-fluid meter is at
y=75..81. This matches the visible label/meter collision in the client frame.
Fixing UV sampling alone cannot repair this geometry.

### G4: The electrolyzer hides its two different output fluids

Owning recipe source and generated JSON agree:

- Input: 500 mB `minecraft:water`.
- Outputs: 330 mB `ultratech:chlor_alkali_hydrogen` and
  165 mB `ultratech:electrochemical_oxygen`.
- 150 FE/t, 200 processing ticks.
- No item ingredients or item results in this recipe.

The common item handler nevertheless exposes three inputs and three outputs.
Those are real shared inventory slots, not six recipe ingredients for this
particular machine. Do not invent catalysts or canister requirements to fill
the empty-looking interface.

`FluidTankArray` allocates three 4000 mB tanks for each direction on this
machine. `ContainerData` entries 4..7 expose only aggregate input/output
amounts and capacities. Existing screen tooltips cannot identify individual
stored fluids or distinguish hydrogen saturation from oxygen saturation.

The inspected block entity has no custom `getUpdateTag`, `getUpdatePacket` or
`sendBlockUpdated` implementation carrying these identities, and the menu has
no per-tank fluid snapshot. A detailed fluid display needs server-authoritative
per-tank identity/amount/capacity synchronization, not client-side guesses.
Do not assume a fixed tank index always contains hydrogen or oxygen, or label
arbitrary tank contents as water merely because the selected recipe uses water.

### G5: Shared screen subclasses have special instruments

Industrial process screens include primitive-kiln, cryogenic, microwave,
radiological, water-treatment, catalyst and pneumatic branches. Some have
multiple text lines above the bars. Stage screens have low-stage, unique
generator and compute/FloPS-specific rendering. Turbines expose SU output,
RPM, pressure and temperature, not a generic FE-consumer panel.

Preserve these units and semantic branches. Reusing a neutral frame is useful;
forcing every instrument into one fixed dashboard is not.

## Recommended bounded sequence, not implemented here

1. Correct texture sampling and separate neutral panel decoration from real
   slot-frame drawing. Check all seven screen families for regressions.
2. Give industrial-process screens a non-overlapping layout shared by their
   menu coordinates, visible widgets and tooltip hit boxes. Preserve the
   primitive kiln's distinct layout and existing inventory indices.
3. Add real per-tank synchronization and fluid identity/amount displays as a
   separate behavior change. For the electrolyzer, visibly distinguish water,
   hydrogen and oxygen without changing the recipe or storage contract.
4. Check empty/filled/blocked conditions, item tooltips, shift-click, GUI
   scaling and long titles in an actual client. Only then approve the layout.

No new build/runData/runClient was executed for this documentation-only review.
Previous screenshots remain under
`tmp/conduit-client-audit/electrolyzer-whole-bb-r1/client/`.

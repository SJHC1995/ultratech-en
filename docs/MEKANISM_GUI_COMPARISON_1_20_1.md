# Electrolyzer GUI - Mekanism Reference and Refinement Gap

Date: 2026-12-09

## Scope and honesty boundary

The user considers the current single-machine GUI less refined than Mekanism.
That criticism is justified: the UltraTech pilot proves layout and live data,
not a finished component/interaction language. No superiority claim is made.

This is a read-only comparison of the current UltraTech screen with pinned
Mekanism `v1.20.1-10.4.16.80` source. It is not a new side-by-side Minecraft
visual test. No Mekanism asset or implementation was installed or copied.
The existing user-review client was not interrupted for this review.

## Primary references

- [Separator screen](https://raw.githubusercontent.com/mekanism/Mekanism/v1.20.1-10.4.16.80/src/main/java/mekanism/client/gui/machine/GuiElectrolyticSeparator.java)
- [Gauge layers](https://raw.githubusercontent.com/mekanism/Mekanism/v1.20.1-10.4.16.80/src/main/java/mekanism/client/gui/element/gauge/GuiGauge.java)
- [Fluid gauge](https://raw.githubusercontent.com/mekanism/Mekanism/v1.20.1-10.4.16.80/src/main/java/mekanism/client/gui/element/gauge/GuiFluidGauge.java)
- [Configuration tabs](https://raw.githubusercontent.com/mekanism/Mekanism/v1.20.1-10.4.16.80/src/main/java/mekanism/client/gui/GuiConfigurableTile.java)

## What the reference actually implements

| Aspect | Pinned Mekanism evidence | Current UltraTech difference |
| --- | --- | --- |
| Tank rendering | `GuiGauge` composes a textured frame, sprite contents, tint, overlay and conditional warning layer. `GuiFluidGauge` obtains the actual fluid's still sprite. | `drawTank` fills fixed-color rectangles with a bright top line and a few ticks. It does not render the real fluid sprite. |
| Process diagram | The separator adds `ProgressType.BI`, alongside its input and two gas output gauges. | A single straight arrow sits between three independently drawn wells; the split process is not communicated by the diagram. |
| Error locality | Separate left/right output warning suppliers and an input-gauge warning are wired to actual recipe errors. Energy has its own warning conditions. | A single header status reports the aggregate result; the affected tank is not individually diagnosed or highlighted. |
| Functional layering | An energy tab, inherited side/transporter configuration tabs and actual gas-mode buttons extend the main view. | Information is mostly static lines and a long tank tooltip. There is no equivalent backing configuration behavior to expose. |
| Recipe discovery | The progress widget has `.jeiCategory(tile)`. | The arrow currently provides only a progress/duration tooltip. A real JEI action would need UltraTech-side integration. |
| Slot handling | The separator enables dynamic slots. | Slot frames now follow real slots, which is correct, but the common six-slot item buffer remains visually prominent even though this recipe uses no items. |

The difference is not merely a darker palette or additional bevel lines. It is
component construction, information hierarchy, process semantics and actions
that have real backing behavior.

## Proposed next bounded visual pass

1. Replace flat fluid fills with the actual UltraTech/vanilla fluid atlas
   sprite and tint, clipped to a clear recessed gauge. Author the frame/overlay
   language specifically for UltraTech; do not lift Mekanism PNGs.
2. Replace the straight progress arrow with an original one-input/two-output
   process indicator driven by actual progress. Stopped machines must not show
   fabricated continuous processing motion.
3. Refine border weights, shared alignment, instrument scale and foreground
   contrast. Reduce dead space rather than equating a bigger panel with polish.
4. Move repetitive recipe descriptions to a focused hover/info surface, while
   retaining the primary amounts, energy and actionable fault information.
5. Give all six shared inventory slots a quieter but readable treatment. Do
   not silently delete, disable or hide a populated slot to make a screenshot
   cleaner. Any collapsible layout needs a real inventory/hit-box contract.

These steps should first apply only to the electrolyzer and should preserve
the already verified live tank synchronization and menu index order.

## Functional work that must not be faked as decoration

- Per-output error highlighting requires authoritative detail about which
  recipe insertion failed. The current aggregate blocked flag is insufficient.
  A full-looking occupied tank group can still have an empty shared reserve,
  so color must not be inferred from the gauge percentage alone.
- UltraTech's current process machine exposes fluid output on DOWN and input
  on other sides. It does not already provide Mekanism's complete configurable
  side/transporter/dump-mode backend. Do not draw inert gear, eject or dump
  buttons to pretend those capabilities exist.
- Mekanism's gas gauges use its chemical API. UltraTech's two products are
  currently stored through Forge fluid handlers. Borrow interaction principles,
  not incompatible classes or an undeclared gas-system migration.
- A clickable recipe entry must connect to a real UltraTech JEI category.
  Unsupported actions must be omitted rather than simulated.

## Review gates

After a visual implementation: DataGen/build where applicable, then native
client inspection of empty, running, input-missing, unpowered and separately
blocked-output cases; tooltip placement; real slot interactions; GUI scales;
and unaffected non-electrolyzer menu behavior. Keep the earlier screenshot
and failed-test history. Do not relabel the functional pilot as polished art.

This comparison changed documentation only. No new gameplay implementation,
build, DataGen run or client launch was performed. The skill environment check
passed; wider game validation remains work for the next implemented pass.

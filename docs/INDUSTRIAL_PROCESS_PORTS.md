# Industrial UI R2 - process ports

Minecraft 1.20.1 / Forge 47.4.4 / Java 17. Update both peers: these
menus synchronize additional fields with vanilla container data.

## Scope

The pilot covers the electroplating tank, water electrolyzer,
electrodialyzer and uranium gas centrifuge. It does not modify general
machine recipes, the FE interface, unsided maintenance access, the tank
wrench contract or the gas and item networks.

Open I/O on the left. Directions are world faces, not relative to the
player. If the panel cannot fit, increase the window width or reduce GUI
scale. Items and Fluids have independent settings. Click a row to cycle:

- Default: original passive sided behavior. No active movement.
- Input: accept inserts/fills only.
- Output: allow extraction of products only. No input-slot extraction.
- Closed: no sided capability for the selected medium.

The plating tank has no liquid exhaust. Its fluid tab skips Output and
hides Auto push. On other machines a side configured for fluid output
exposes the output tanks, regardless of the default bottom outlet.
Set the old outlet to Closed as well if exclusive routing is needed.

## Automation

Auto pull and Auto push are per medium and initially off. Each needs at
least one explicit Input or Output respectively. Passive neighbors can
still initiate their own transfers. Pull accepts an ingredient used by a
recipe for this machine; it does not select a recipe or balance a batch.
Each direction of transfer has a machine-wide budget of one item and
50 mB per 20 ticks. Only loaded adjacent blocks are queried.

Signal is machine-wide: Ignore, High (signal required), Low (signal
forbidden). A redstone pause keeps progress, stops local automation
and stops work FE consumption. Passive ports and charging remain live.
Ordinary starvation and power-loss behavior is unchanged.

Example: on the Items tab set West to Input and East to Output. Enable
both switches. Place a barrel with eligible blanks west of the plating
tank and an empty barrel east. Supply power and electrolyte separately.

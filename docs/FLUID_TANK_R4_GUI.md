# Basic fluid tank GUI R4

Client-only revision of BasicFluidTankScreen, 2026-12-12. All other tier
screens, tank behavior, button IDs, menu data and R3 world graphics are
unchanged. The 176x174 panel retains the inventory layout and uses existing
translation keys. No new language, recipe, model or texture assets.

The title plate carries a droplet and tier. Fluid and status share one line;
stored amount, capacity and percent share the next. Positive amounts below
one percent use <1%. The sight glass retains the 52-pixel scale. Blue input
and amber output have separate 12-segment meters and live numbers. Bars
saturate at the nominal transfer rate, not the numbers. When a label is too
wide the value can use compact B/t; hover the flow row for exact mB/t.
Hover or focus a side for the direction and mode in the left panel.

## Verification

Local evidence: tmp/fluid-tank-r4/. Build and isolated runClient exited 0;
runClient reused compiled classes and preflighted resources. No runData was
needed. The resource preflight covered 22,329 entries. The jar passed CRC
and contained the screen classes without gametest fixtures.

- half.png: closed tab, zero active face targets. scale-2/3/4.png: six face
  targets, 72-pixel JEI exclusion and 36 inventory slots at each scale.
- face.png and changed.png: Tab and Enter changed North from Input to
  Output without changing another face.
- level-0/1/8000/15999/16000.png: gauge readings 0/2/26/51/52 pixels;
  sealed.png and coolant.png exercise the state and fluid changes.
- gui-fill.png and gui-drain.png: two active tanks measured 500 mB/t in
  the corresponding direction. JSON samples precede the screenshot, so
  stored amounts may change between the two observations.
- No separate multiplayer or replacement-font test. The optional automation
  mod logged its existing mixin minVersion message.

Integrated server tests:

- r2compassretainsallsixserverids passed! (97ms)
- r2panelfitsnormalminimumlogicalwindow passed! (23ms)
- tankmetercountscommittedtransfers passed! (175ms)
- tankpartialrejectionkeepstag passed! (75ms)
- tankmodepacketwhileempty passed! (30ms)
- tankmotionisbounded passed! (23ms)
- gaugeneverreportsfalsefull passed! (22ms)
- worldgaugehashonestendpoints passed! (17ms)
- worldgaugeplanesarevisibleandoutward passed! (26ms)
- worldgaugepacketneedsnoopenmenu passed! (21ms)
- alltierssurvivesignedmenuwire passed! (57ms)
- cubeshapehasrealrecessesandsixflushseats passed! (23ms)
- r2panelgapsareinsideonlywhilevisible passed! (31ms)

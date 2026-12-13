# Conduit Bundle inventory and The One Probe R1

Date: 2026-12-09

## Scope

This implements the independent first batch from the external review: a readable
canonical item icon and read-only TOP contents information. It does not implement
the proposed gas geometry redesign or change transport, drops, pick-block,
collision, installed NBT, progression or world model caches.

Target: Minecraft 1.20.1, Forge 47.4.4, Java 17, Parchment 2023.06.26-1.20.1;
TOP 1.20.1-10.0.1-3. The actual checkout is `C:/ultratech-en`.

## Confirmed failure chain

The original generated `models/item/conduit_bundle.json` inherited the dynamic
block model. Without `ConduitVisualState` in ModelData, that renderer intentionally
selects the empty mounting clip. Its small world-space silhouette is unsuitable
as an inventory icon. This is not established as a TOP overlay scaling defect.

Before editing, the actual client showed the same thin sliver in both its hotbar
and the TOP header for a single installed gas conduit. Corrected baseline:
`tmp/conduit-top-r1/baseline/single-gas-top-corrected.png`.
The first fixture camera fell below the platform before the platform existed;
its sky-facing frame is retained but excluded from visual acceptance. The view
was corrected in the owned disposable save before the baseline was accepted.

TOP's local API and default-provider bytecode were inspected, rather than
assuming signatures from another version. The existing water-wheel display
override remains unchanged. This batch adds no conduit header override.

## Implementation

- `ModBlockStateProvider`: generate the bundle item as `minecraft:item/generated`
  with `ultratech:item/conduit_bundle`, independent of the world block model.
- `ModStageFiveTextureProvider`: author a neutral 32 x 32 fastening-clamp icon
  using the existing pixel-art DataGen path. It has no installed-kind or powered
  implication, no text, no antialiasing and a transparent background.
- `TheOneProbeCompat`: extend the existing normal information provider. Empty
  bundles add no contents. Single bundles show the actual installed item and its
  translated tier/kind name. Mixed bundles show a bounded count and icon row in
  normal mode; extended/debug modes show at most four named rows.
- `ModLanguageProvider`: generate the English installed-count component.
- `ConduitProbeGameTests`: exercise the registered provider through a recording
  TOP API adapter with real server-owned bundles and registry items. Verify all
  three modes, empty/single/four-kind layouts, stable catalog order, missing block
  entity handling, no picked-stack dependence and unchanged saved state.

Installed identities are taken from the bundle's existing plain catalog-item
enumeration. The provider does not extract, drop, consume or modify these items.
No contents are reconstructed from client-supplied pick-stack NBT.

The normal TOP block name, UltraTech attribution and mining-tool lines are left
to the default provider. There is no global HUD scaling, hidden icon, new item
registry, NBT item-model override or phantom installed cable in the empty world.

## Validation

- Explicit Java 17 environment gate passed.
- `runData --offline --no-daemon --console plain`: exit 0, 1m 18s.
- `build --offline --no-daemon --console plain`: exit 0, 5m 9s.
- Packaged-resource check passed: independent generated item model, new PNG,
  current language component and excluded development fixtures.
- PNG check passed: 32 x 32 RGBA, alpha values only 0/255, visible bounds
  [3,3]..[28,29]. Main resources contain no overriding copy of this model/icon.
- `runClient` successfully compiled the latest dev test and opened the owned save.
  It remains open, so no exit code is claimed for that persistent invocation.
- `verify-conduit-top-client.py --disposable-world-confirmed` exited 0: the two
  new provider tests and two existing conduit-kind/save-schema regressions passed.
  Actual messages are retained in `verified/test-*.json`.
- Two actual client resource reloads completed. Their completion/failure data
  and post-reload screenshots are retained in `verified/reload-*.json` and PNGs.
- The extended-mode follow-up exited 0. It used a real held TOP probe plus the
  actual Shift key, because the owned test configuration requires a probe for
  extended data. No TOP configuration was changed. The probe stayed in the test
  hotbar, Shift was released, and bundle selection was restored afterward.
  The reusable capture script now includes that follow-up as well.

## Actual client acceptance

The empty, single and mixed normal-mode captures were inspected, as was the
four-name extended view. The header now shows a full clamp icon in all cases;
the same icon is readable in the hotbar and held-item view. The name, UltraTech
attribution and Pickaxe harvest line remain visible. Empty bundles do not gain
invented contents. A single steel gas conduit is named correctly, while the
four-kind extended case lists Wooden Item, Copper Electric, Copper Fluid and
Steel Gas Conduit. No raw translation key or visible text overlap was observed.

The new provider tests passed in 100 ms and 22 ms. The kind-mismatch regression
passed in 34 ms; the existing side-mode persistence regression also passed.
The test adapter checks data assembly only; native screenshots provide the
separate rendering evidence. It is not presented as a TOP renderer mock passing
for visual acceptance.

Representative native frames:

- `verified/empty-normal.png`
- `verified/single-normal.png`
- `verified/mixed-normal.png`
- `verified/mixed-extended.png`
- `verified/final-single-normal.png`

The `*-top-panel.png` companions are crops only, with no resized or redrawn
pixels. Full frames remain available. World-source hashes still match the
pre-change record. The client is left facing the single installed gas bundle.

The audit directory is `tmp/conduit-top-r1/`. The normal development client was
closed gracefully before rebuilding. The only save used is the owned
`Copper-Cable-Visual-Audit` under `tmp/conduit-client-audit/game`.
New audit-only empty, single and four-kind bundles are at [120,64,14],
[122,64,14] and [124,64,14], away from the earlier processing fixture.

## Gas-model follow-up is deliberately separate

The review correctly calls out the 8-pixel hub against a 1.5-pixel arm and the
need to audit machine port seats. Its numerical geometry proposal is not yet a
safe all-bundle contract:

- Existing lane centers are only 3 pixels apart in several face projections.
  A blanket 4-pixel pipe width can overlap neighboring kinds.
- The actual coordinate conversion for `rectangle` is X=(axis,v,u),
  Y=(u,axis,v), Z=(u,v,axis). Thus GAS {8,11} has X-arm (y,z)=(11,8),
  Y-arm (x,z)=(8,11), Z-arm (x,y)=(8,11). The review's X-axis mapping was
  reversed. These lines still do not share one routing center, but the repair
  must use the real conversion.
- A true octagonal prism needs non-axis-aligned faces; the current shared
  geometry builder emits axis-aligned boxes. A stepped profile or a deliberate
  baked-mesh extension must be chosen, with matching physical shape behavior.
- Endpoint masks currently merge external sockets and tier/mixed transitions.
  Distinguishing them is real render-state work, not just a new texture.
- Changing every recessed machine surface or copying the opt-in centered copper
  study as a global contract is not part of this small TOP patch.

World geometry, snapshot, transport and drop source hashes are retained in
`baseline/unchanged-world-files.json` and checked for equality. No world model
is redesigned here. Dedicated-server and no-TOP runtime checks are separate
acceptance surfaces; no commit, push or publication is performed.

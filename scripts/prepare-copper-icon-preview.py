"""Import the reviewed icon into the isolated preview pack, never production.

Minecraft 1.20.1 generates item edge geometry from alpha == 0, not the
fragment shader's visibility threshold. Faint alpha residue must not become
an invisible solid span. The import preserves RGB and builds boundary-local
side quads: vanilla merged spans can sample outside a stair-stepped silhouette.
"""
from __future__ import annotations

from collections import Counter
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
AUDIT = ROOT / "tmp/copper-icon-sample-r1"


def cutout_alpha(image: Image.Image, threshold: int = 128) -> Image.Image:
    if not 1 <= threshold <= 255:
        raise ValueError("Alpha threshold must be in [1, 255]")
    result = image.convert("RGBA").copy()
    result.putalpha(result.getchannel("A").point(
        lambda value: 255 if value >= threshold else 0))
    return result


def extruded_model(image: Image.Image) -> dict:
    """Extrude solid texels with opaque UV samples on every face.

    A full-image front quad can still recede from the sides after atlas UV
    shrinking. Pixel-local front/back faces share the side vertices exactly.
    """
    if image.size != (32, 32):
        raise ValueError("The reviewed preview is exactly 32 by 32 pixels")
    alpha = image.getchannel("A")
    if set(alpha.getdata()) - {0, 255}:
        raise ValueError("Side geometry requires binary alpha")
    elements = []
    for y in range(32):
        for x in range(32):
            if alpha.getpixel((x, y)) == 0:
                continue
            sample = {"uv": [x / 2 + 0.125, y / 2 + 0.125,
                             x / 2 + 0.375, y / 2 + 0.375],
                      "texture": "#layer0"}
            faces = {"north": dict(sample), "south": dict(sample)}
            for direction, dx, dy in [("west", -1, 0), ("east", 1, 0),
                                       ("up", 0, -1), ("down", 0, 1)]:
                nx, ny = x + dx, y + dy
                if 0 <= nx < 32 and 0 <= ny < 32 and alpha.getpixel((nx, ny)):
                    continue
                # Sample the interior quarter of one opaque texel, not its
                # alpha boundary. Adjacent edges share exact half-unit vertices.
                faces[direction] = dict(sample)
            if faces:
                elements.append({"from": [x / 2, 15.5 - y / 2, 7.5],
                                 "to": [x / 2 + 0.5, 16 - y / 2, 8.5],
                                 "faces": faces})
    # Same transforms as Minecraft 1.20.1 item/generated; no generated parent,
    # which would replace these explicit elements with the vanilla spans.
    return {"ambientocclusion": False, "gui_light": "front",
            "textures": {"layer0": "ultratech_icon_preview:item/copper_electric_conduit",
                         "particle": "ultratech_icon_preview:item/copper_electric_conduit"},
            "display": {
                "ground": {"translation": [0, 2, 0], "scale": [0.5] * 3},
                "head": {"rotation": [0, 180, 0], "translation": [0, 13, 7]},
                "thirdperson_righthand": {"translation": [0, 3, 1], "scale": [0.55] * 3},
                "firstperson_righthand": {"rotation": [0, -90, 25],
                    "translation": [1.13, 3.2, 1.13], "scale": [0.68] * 3},
                "fixed": {"rotation": [0, 180, 0]}}, "elements": elements}


def main() -> None:
    manifest = json.loads((AUDIT / "preview-manifest.json").read_text())
    source = Path(manifest["source"])
    pack = Path(manifest["pack"]).resolve()
    allowed = (ROOT / "tmp/conduit-client-audit/game/resourcepacks/copper-icon-sample-r1").resolve()
    if pack != allowed:
        raise ValueError("Only the isolated preview pack may be updated")
    with Image.open(source) as image:
        sampled = image.convert("RGBA").resize((32, 32), Image.Resampling.NEAREST)
    cleaned = cutout_alpha(sampled)
    before = Counter(sampled.getchannel("A").getdata())
    after = Counter(cleaned.getchannel("A").getdata())
    assert set(after) == {0, 255}
    assert sampled.convert("RGB").tobytes() == cleaned.convert("RGB").tobytes()
    # An opaque perimeter would indicate a flattened background, not a sprite.
    assert cleaned.getpixel((0, 0))[3] == 0
    targets = [AUDIT / "copper_electric_conduit_32.png", pack /
               "assets/ultratech_icon_preview/textures/item/copper_electric_conduit.png"]
    for target in targets:
        if target.exists():
            backup = AUDIT / (target.stem + "-before-alpha-fix.png")
            if not backup.exists():
                backup.write_bytes(target.read_bytes())
        cleaned.save(target, "PNG")
    model = extruded_model(cleaned)
    model_target = pack / "assets/ultratech/models/item/copper_electric_conduit.json"
    model_backup = AUDIT / "model-before-side-fix.json"
    if not model_backup.exists():
        model_backup.write_bytes(model_target.read_bytes())
    model_target.write_text(json.dumps(model, indent=2) + "\n", encoding="ascii")
    report = {"source": str(source), "threshold": 128, "size": [32, 32],
              "alpha_before": dict(sorted(before.items())),
              "alpha_after": dict(sorted(after.items())),
              "rgb_unchanged": True, "production_assets_modified": False,
              "outputs": [str(p) for p in targets] + [str(model_target)],
              "model_elements": len(model["elements"]),
              "boundary_quads": sum(len(e["faces"]) - 2 for e in model["elements"]),
              "total_quads": sum(len(e["faces"]) for e in model["elements"])}
    (AUDIT / "alpha-fix-report.json").write_text(
        json.dumps(report, indent=2) + "\n", encoding="ascii")
    print(json.dumps(report, indent=2))


if __name__ == "__main__":
    main()

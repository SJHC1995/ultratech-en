#!/usr/bin/env python3
"""Generate dedicated 10-frame strips for every Endgame Tech creative-tab item.

Frame 0 is a byte-for-byte copy of the authored 32x32 texture. Frames 1-9
preserve that silhouette and alpha mask while adding only crisp per-pixel
series/form effects. This makes the terminal tab feel alive without replacing
the recognisable component shapes with generic animated icons.
"""

from __future__ import annotations

import hashlib
import json
import math
import re
from pathlib import Path

from PIL import Image


FRAME_SIZE = 32
FRAME_COUNT = 10
ROOT = Path(__file__).resolve().parents[1]
CATALOG = ROOT / "src/main/java/com/halfsword/ultratech/content/EndgameTechMaterial.java"
TEXTURE_DIR = ROOT / "src/main/resources/assets/ultratech/textures/item"
ALLOY_TEXTURE_DIR = TEXTURE_DIR / "alloy"
OUTPUT_DIR = TEXTURE_DIR / "endgame_animated"
AUDIT_DIR = ROOT / "tmp/texture_audit/endgame-tech-animation-2026-08-03"
SERIES_COLORS = {
    "shadow": ((255, 54, 147), (120, 35, 210)),
    "quantum": ((236, 255, 255), (44, 213, 255)),
    "spacetime": ((255, 239, 151), (255, 108, 203)),
    "singularity": ((247, 249, 255), (132, 88, 255)),
    "cosmic": ((255, 223, 112), (69, 162, 255)),
    "nihility": ((255, 255, 255), (177, 202, 255)),
}
SINGULARITY_ALLOY_COMPONENTS = (
    "singularity_alloy_ingot",
    "singularity_alloy_plate",
    "singularity_alloy_rod",
    "singularity_alloy_gear",
    "singularity_alloy_ring",
    "singularity_alloy_screw",
    "singularity_alloy_wire",
    "singularity_alloy_cable",
    "singularity_alloy_casing",
)
ITEM_PATTERN = re.compile(
    r'material\("(?P<id>endgame_(?P<series>shadow|quantum|spacetime|cosmic|nihility)_[a-z_]+)"'
)


def blend(pixel: tuple[int, int, int, int], color: tuple[int, int, int], amount: float) -> tuple[int, int, int, int]:
    amount = max(0.0, min(1.0, amount))
    red, green, blue, alpha = pixel
    return (
        round(red * (1.0 - amount) + color[0] * amount),
        round(green * (1.0 - amount) + color[1] * amount),
        round(blue * (1.0 - amount) + color[2] * amount),
        alpha,
    )


def lerp(first: tuple[int, int, int], second: tuple[int, int, int], amount: float) -> tuple[int, int, int]:
    amount = max(0.0, min(1.0, amount))
    return tuple(round(left * (1.0 - amount) + right * amount) for left, right in zip(first, second))


def energy(frame_index: int) -> float:
    linear = frame_index / (FRAME_COUNT - 1)
    return linear * linear * (3.0 - 2.0 * linear)


def visible_positions(image: Image.Image) -> list[tuple[int, int]]:
    pixels = image.load()
    return [(x, y) for y in range(FRAME_SIZE) for x in range(FRAME_SIZE) if pixels[x, y][3] > 0]


def regrade_singularity_component(source: Image.Image) -> Image.Image:
    """Normalize every singularity component to the dark ingot's visual family.

    The original components were authored from a pale lavender palette while
    the canonical singularity ingot is almost black with sparse violet
    emission.  Using those two bases in the same creative-tab family made the
    material read as two unrelated alloys.  Preserve each component silhouette
    but move its metal surface to the ingot's graphite/indigo range before the
    animated collapse particles are applied.
    """

    result = source.copy()
    pixels = result.load()
    for y in range(FRAME_SIZE):
        for x in range(FRAME_SIZE):
            red, green, blue, alpha = pixels[x, y]
            if alpha == 0:
                continue
            luminance = (red * 0.2126 + green * 0.7152 + blue * 0.0722) / 255.0
            edge = any(
                nx < 0
                or nx >= FRAME_SIZE
                or ny < 0
                or ny >= FRAME_SIZE
                or pixels[nx, ny][3] == 0
                for nx, ny in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1))
            )
            grain = ((x * 13 + y * 7) % 5) - 2
            if edge:
                color = (13 + max(grain, 0), 16 + max(grain, 0), 33 + max(grain, 0) * 2)
            elif luminance > 0.78:
                # Retain only a subdued cold-metal bevel; this is not a second
                # pale alloy surface.
                color = (31 + grain, 33 + grain, 66 + grain * 2)
            elif luminance > 0.42:
                color = (12 + grain, 14 + grain, 34 + grain * 2)
            else:
                color = (5 + max(grain, 0), 6 + max(grain, 0), 17 + max(grain, 0))
            pixels[x, y] = (*color, alpha)
    return result


def nearest(positions: list[tuple[int, int]], x: float, y: float) -> tuple[int, int]:
    return min(positions, key=lambda position: (position[0] - x) ** 2 + (position[1] - y) ** 2)


def item_form(item_id: str, series: str) -> str:
    if series == "singularity":
        return item_id.removeprefix("singularity_alloy_")
    prefix = f"endgame_{series}_"
    return item_id.removeprefix(prefix)


def add_particle(
        pixels,
        positions: list[tuple[int, int]],
        desired_x: float,
        desired_y: float,
        core: tuple[int, int, int],
        tail: tuple[int, int, int],
        phase: float,
) -> None:
    x, y = nearest(positions, desired_x, desired_y)
    # Preserve the source silhouette exactly.  Some authored icons use
    # semi-transparent antialiased edge pixels, so forcing alpha to 255 here
    # would make their animation frames shimmer at the contour.
    pixels[x, y] = (*core, pixels[x, y][3])
    tail_x, tail_y = nearest(positions, x - math.cos(phase), y - math.sin(phase))
    pixels[tail_x, tail_y] = blend(pixels[tail_x, tail_y], tail, 0.58)


def apply_shadow(pixels, positions: list[tuple[int, int]], frame_index: int, power: float) -> None:
    for branch, direction in enumerate(((0.95, -0.42), (-0.72, -0.50), (0.48, 0.92))):
        length = 2 + round(power * 10)
        for step in range(length):
            x, y = nearest(
                positions,
                16 + direction[0] * step + math.sin(frame_index + step * 1.7 + branch) * 0.7,
                16 + direction[1] * step + math.cos(frame_index * 0.8 + step) * 0.7,
            )
            pixels[x, y] = blend(pixels[x, y], (255, 60, 151), 0.35 + power * 0.58)


def apply_quantum(pixels, positions: list[tuple[int, int]], frame_index: int, power: float) -> None:
    for index in range(2 + round(power * 7)):
        phase = frame_index * 0.71 + index * 1.97
        add_particle(
            pixels,
            positions,
            16 + math.cos(phase) * (4 + index % 4 * 2.2),
            16 + math.sin(phase * 1.31) * (3 + index % 3 * 2.4),
            (247, 255, 255),
            (45, 209, 255),
            phase,
        )


def apply_spacetime(pixels, positions: list[tuple[int, int]], frame_index: int, power: float) -> None:
    # Temporal points blink between displaced coordinates. They imply a
    # distorted lattice without ever drawing a visible grid or scanline.
    for index in range(2 + round(power * 6)):
        phase = frame_index * 0.49 + index * 2.67
        add_particle(
            pixels,
            positions,
            16 + math.cos(phase) * (3 + (index % 4) * 2.4),
            16 + math.sin(phase * 1.53) * (3 + ((index + 1) % 3) * 2.8),
            (255, 239, 166),
            (255, 109, 207),
            phase,
        )


def apply_singularity(pixels, positions: list[tuple[int, int]], frame_index: int, power: float) -> None:
    """Create a visibly unstable collapse without rings, stripes, or a generic sweep.

    Each component gets three short, jagged fracture fragments and a changing
    cloud of incoming violet-white particles.  The fragments never connect
    into a complete circle: they are broken bits of a gravitational lens
    collapsing toward the core, so even a tiny screw or cable still reads as
    its own industrial part rather than as a reskinned purple icon.
    """

    core_x = 15.5 + math.sin(frame_index * 0.73) * 0.8
    core_y = 15.5 + math.cos(frame_index * 0.57) * 0.6
    rifts = (
        ((5.0, 22.0), (0.91, -0.48), 0.17),
        ((26.5, 8.0), (-0.82, 0.57), 1.91),
        ((22.0, 27.0), (-0.59, -0.81), 3.67),
    )
    visible_rift_steps = 1 + round(power * 4)
    for rift_index, ((origin_x, origin_y), (direction_x, direction_y), phase) in enumerate(rifts):
        for step in range(visible_rift_steps):
            # Short, discontinuous angular fragments: deliberately not a
            # continuous diagonal line or a decorative stripe.
            if (frame_index + step + rift_index) % 3 == 1:
                continue
            jitter_x = math.sin(frame_index * 1.23 + step * 1.79 + phase) * 1.05
            jitter_y = math.cos(frame_index * 1.41 + step * 1.37 + phase) * 0.85
            x, y = nearest(
                positions,
                origin_x + direction_x * step * 2.15 + jitter_x,
                origin_y + direction_y * step * 2.15 + jitter_y,
            )
            strength = 0.32 + power * 0.56
            rift_color = (82, 35, 162) if (step + frame_index) % 2 else (180, 126, 255)
            pixels[x, y] = blend(pixels[x, y], rift_color, strength)
            # An occasional side spark creates a crack fork, not a ring.
            if step > 0 and (step + frame_index + rift_index) % 4 == 0:
                fork_x, fork_y = nearest(
                    positions,
                    x - direction_y * 1.6,
                    y + direction_x * 1.6,
                )
                pixels[fork_x, fork_y] = blend(pixels[fork_x, fork_y], (221, 200, 255), 0.42 + power * 0.28)

    mote_count = 3 + round(power * 10)
    for index in range(mote_count):
        stream_index = (index * 2 + frame_index) % len(rifts)
        (start_x, start_y), (normal_x, normal_y), phase_offset = rifts[stream_index]
        # Staggered travel creates a dense in-fall at the peak and a clean
        # release on the ping-pong return.  The noise is deterministic and
        # asymmetric, avoiding regular bands around the core.
        travel = (frame_index * 0.21 + index * 0.173 + stream_index * 0.29) % 1.0
        curve = math.sin(frame_index * 1.31 + index * 2.03 + phase_offset) * (1.1 + power * 2.3)
        desired_x = start_x * (1.0 - travel) + core_x * travel + normal_x * curve
        desired_y = start_y * (1.0 - travel) + core_y * travel + normal_y * curve
        phase = frame_index * 0.69 + index * 2.41
        core = (255, 255, 255) if (index + frame_index) % 3 == 0 else (185, 137, 255)
        add_particle(pixels, positions, desired_x, desired_y, core, (79, 34, 164), phase)

    # The collapse centre jitters as an irregular cluster; it is explicitly
    # not a circular halo.  Dark pixels at the centre help the bright motes
    # read as depth rather than flat purple noise.
    for offset_index, (offset_x, offset_y) in enumerate(((0, 0), (1, 0), (0, 1), (-1, 1), (1, -1))):
        if offset_index == 0 or (frame_index + offset_index) % 2 == 0:
            x, y = nearest(positions, core_x + offset_x, core_y + offset_y)
            if offset_index == 0:
                pixels[x, y] = blend(pixels[x, y], (30, 12, 62), 0.44 + power * 0.30)
            else:
                pixels[x, y] = blend(pixels[x, y], (250, 249, 255), 0.26 + power * 0.44)


def apply_cosmic(pixels, positions: list[tuple[int, int]], frame_index: int, power: float) -> None:
    for index in range(1 + round(power * 6)):
        phase = frame_index * 0.56 + index * 2.39
        add_particle(
            pixels,
            positions,
            6 + (frame_index * 2.4 + index * 7.1) % 21,
            8 + math.sin(phase) * 5 + (index % 4) * 3.0,
            (255, 244, 182),
            (70, 158, 255),
            phase,
        )


def apply_nihility(pixels, positions: list[tuple[int, int]], frame_index: int, power: float) -> None:
    # Separate condensation motes materialise and dissolve; there is no
    # travelling front or band across the icon.
    for index in range(2 + round(power * 5)):
        phase = frame_index * 0.62 + index * 2.1
        add_particle(
            pixels,
            positions,
            16 + math.cos(phase) * (5 + index * 1.6),
            16 + math.sin(phase * 1.42) * (3 + index),
            (255, 255, 255),
            (178, 204, 255),
            phase,
        )


def apply_form_particles(
        pixels,
        positions: list[tuple[int, int]],
        form: str,
        frame_index: int,
        power: float,
        primary: tuple[int, int, int],
        secondary: tuple[int, int, int],
) -> None:
    """Add sparse shape-bound motes rather than a full-surface sweep."""

    seed = sum(ord(character) for character in form)
    extra = 1 if form in {"casing", "frame", "circuit_board", "coil"} else 0
    for index in range(1 + extra + round(power * (2 + extra))):
        phase = frame_index * 0.66 + index * 2.29 + seed * 0.11
        desired_x = 16 + math.cos(phase * 1.13) * (3 + ((seed + index * 3) % 7))
        desired_y = 16 + math.sin(phase * 0.91) * (2 + ((seed + index * 5) % 6))
        add_particle(pixels, positions, desired_x, desired_y, primary, secondary, phase)


def animate(base: Image.Image, series: str, form: str, frame_index: int) -> Image.Image:
    if frame_index == 0:
        return base.copy()
    result = base.copy()
    pixels = result.load()
    positions = visible_positions(result)
    power = energy(frame_index)
    primary, secondary = SERIES_COLORS[series]
    apply_form_particles(pixels, positions, form, frame_index, power, primary, secondary)

    if series == "shadow":
        apply_shadow(pixels, positions, frame_index, power)
    elif series == "quantum":
        apply_quantum(pixels, positions, frame_index, power)
    elif series == "spacetime":
        apply_spacetime(pixels, positions, frame_index, power)
    elif series == "singularity":
        apply_singularity(pixels, positions, frame_index, power)
    elif series == "cosmic":
        apply_cosmic(pixels, positions, frame_index, power)
    elif series == "nihility":
        apply_nihility(pixels, positions, frame_index, power)
    return result


def load_catalog() -> list[tuple[str, str]]:
    entries = [(match.group("id"), match.group("series")) for match in ITEM_PATTERN.finditer(CATALOG.read_text(encoding="utf-8"))]
    if len(entries) != 45:
        raise AssertionError(f"Expected 45 terminal creative-tab materials, found {len(entries)}")
    return [*entries, *((item_id, "singularity") for item_id in SINGULARITY_ALLOY_COMPONENTS)]


def write_metadata(path: Path) -> None:
    path.write_text(
        json.dumps(
            {"animation": {"frametime": 2, "interpolate": False, "frames": [*range(10), *range(8, 0, -1)]}},
            ensure_ascii=False,
            indent=2,
        ) + "\n",
        encoding="utf-8",
    )


def make_preview(frames: list[Image.Image], destination: Path) -> None:
    preview = Image.new("RGBA", (FRAME_SIZE * 5, FRAME_SIZE * 2), (27, 31, 40, 255))
    for index, frame in enumerate(frames):
        preview.alpha_composite(frame, ((index % 5) * FRAME_SIZE, (index // 5) * FRAME_SIZE))
    preview.resize((FRAME_SIZE * 10, FRAME_SIZE * 4), Image.Resampling.NEAREST).save(destination)


def main() -> int:
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    AUDIT_DIR.mkdir(parents=True, exist_ok=True)
    manifest: list[dict[str, object]] = []
    for item_id, series in load_catalog():
        # The authored black ingot base is the canonical singularity-alloy
        # appearance.  Do not rebuild its creative-tab version from the
        # unrelated pale component texture.
        source = (
            ALLOY_TEXTURE_DIR / "singularity_alloy_base.png"
            if item_id == "singularity_alloy_ingot"
            else TEXTURE_DIR / f"{item_id}.png"
        )
        if not source.exists():
            raise FileNotFoundError(f"Missing endgame source texture: {source}")
        with Image.open(source) as loaded:
            base = loaded.convert("RGBA")
        if base.size != (FRAME_SIZE, FRAME_SIZE):
            raise AssertionError(f"{source} must be 32x32, got {base.size}")
        if series == "singularity" and item_id != "singularity_alloy_ingot":
            base = regrade_singularity_component(base)
        frames = [animate(base, series, item_form(item_id, series), index) for index in range(FRAME_COUNT)]
        if frames[0].tobytes() != base.tobytes():
            raise AssertionError(f"{item_id} frame 0 was altered")
        strip = Image.new("RGBA", (FRAME_SIZE, FRAME_SIZE * FRAME_COUNT), (0, 0, 0, 0))
        for index, frame in enumerate(frames):
            # Do not alpha-composite frames onto the transparent canvas:
            # compositing alters RGB values on semi-transparent edge pixels.
            # A direct paste keeps frame 0 byte-identical to the authored
            # source icon and keeps every following frame's hard alpha mask.
            strip.paste(frame, (0, index * FRAME_SIZE))
        output = OUTPUT_DIR / f"{item_id}_animated.png"
        strip.save(output, "PNG")
        if Image.open(output).size != (FRAME_SIZE, FRAME_SIZE * FRAME_COUNT):
            raise AssertionError(f"{output} was not saved as 32x320")
        write_metadata(Path(f"{output}.mcmeta"))
        make_preview(frames, AUDIT_DIR / f"{item_id}_preview.png")
        manifest.append(
            {
                "id": item_id,
                "series": series,
                "source": source.name,
                "animation": output.name,
                "sha256": hashlib.sha256(output.read_bytes()).hexdigest(),
                "frames": FRAME_COUNT,
            }
        )
    (AUDIT_DIR / "manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    (AUDIT_DIR / "files.txt").write_text("\n".join(record["animation"] for record in manifest) + "\n", encoding="utf-8")
    print(f"Generated {len(manifest)} Endgame Tech strips in {OUTPUT_DIR}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

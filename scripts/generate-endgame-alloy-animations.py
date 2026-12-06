#!/usr/bin/env python3
"""Build deterministic 10-frame vertical animations for UltraTech endgame alloys.

The script intentionally starts from MCP-generated 32x32 base frames.  Frame 0
is copied without alteration; frames 1-9 apply only nearest-neighbour,
per-pixel changes so the exported PNGs retain a crisp Minecraft texture style.

Usage:
    python scripts/generate-endgame-alloy-animations.py

Optional arguments:
    --input-dir <directory containing *_base.png>
    --output-dir <directory for *_animated.png>
    --list-file <output material list>
    --audit-dir <directory for non-versioned frame previews and manifest>
"""

from __future__ import annotations

import argparse
import colorsys
import hashlib
import json
import math
import random
from dataclasses import dataclass
from pathlib import Path
from typing import Iterable

from PIL import Image


FRAME_SIZE = 32
FRAME_COUNT = 10
MATERIAL_IDS = (
    "shadow_alloy",
    "quantum_alloy",
    "spacetime_alloy",
    "singularity_alloy",
    "void_alloy",
    "cosmic_alloy",
    "nihility_alloy",
    "endgame_shadow",
    "endgame_quantum",
    "endgame_spacetime",
    "endgame_nihility",
)
STAR_MATERIALS = {"quantum_alloy", "endgame_quantum"}
CRACK_MATERIALS = {"shadow_alloy", "void_alloy"}
GRID_MATERIALS = {"spacetime_alloy", "endgame_spacetime"}
EDGE_BREATH_MATERIALS = {
    "nihility_alloy",
    "endgame_nihility",
    "endgame_shadow",
}
ENERGY_COLORS = {
    "shadow_alloy": (181, 82, 255),
    "quantum_alloy": (220, 250, 255),
    "spacetime_alloy": (255, 231, 123),
    "singularity_alloy": (235, 240, 255),
    "void_alloy": (198, 72, 255),
    "cosmic_alloy": (82, 176, 255),
    "nihility_alloy": (238, 244, 255),
    "endgame_shadow": (255, 67, 145),
    "endgame_quantum": (199, 255, 255),
    "endgame_spacetime": (255, 237, 151),
    "endgame_nihility": (215, 226, 255),
}
FLOW_COLORS = {
    # Each profile is deliberately high contrast.  These are not soft
    # post-processing gradients: the colours are snapped into hard, moving
    # pixel bands to evoke the alive-metal / infinity-ingot read at 32 px.
    "shadow_alloy": ((229, 92, 255), (111, 38, 205)),
    "quantum_alloy": ((255, 255, 255), (45, 212, 255)),
    "spacetime_alloy": ((255, 239, 132), (255, 155, 35)),
    "singularity_alloy": ((255, 255, 255), (112, 78, 255)),
    "void_alloy": ((255, 66, 239), (103, 12, 157)),
    "cosmic_alloy": ((94, 152, 255), (255, 240, 126)),
    "nihility_alloy": ((255, 255, 255), (172, 195, 255)),
    "endgame_shadow": ((255, 43, 138), (181, 11, 78)),
    "endgame_quantum": ((255, 255, 255), (1, 177, 255)),
    "endgame_spacetime": ((255, 247, 167), (188, 116, 255)),
    "endgame_nihility": ((255, 255, 255), (177, 216, 255)),
}


@dataclass(frozen=True)
class OutputRecord:
    material_id: str
    base_file: str
    animated_file: str
    animation_metadata_file: str
    base_sha256: str
    animated_sha256: str
    width: int
    height: int
    frame_count: int


def parse_args() -> argparse.Namespace:
    project_root = Path(__file__).resolve().parents[1]
    default_texture_dir = (
        project_root
        / "src"
        / "main"
        / "resources"
        / "assets"
        / "ultratech"
        / "textures"
        / "item"
        / "alloy"
    )
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--input-dir", type=Path, default=default_texture_dir)
    parser.add_argument("--output-dir", type=Path, default=default_texture_dir)
    parser.add_argument(
        "--list-file",
        type=Path,
        default=default_texture_dir / "material_animated_list.txt",
    )
    parser.add_argument(
        "--audit-dir",
        type=Path,
        default=project_root / "tmp" / "texture_audit" / "endgame_alloy_animation_2026-08-03" / "frames",
    )
    parser.add_argument(
        "--write-frame-previews",
        action="store_true",
        help="Write transient individual animation frames to --audit-dir for review.",
    )
    return parser.parse_args()


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for block in iter(lambda: handle.read(1 << 16), b""):
            digest.update(block)
    return digest.hexdigest()


def assert_base_image(path: Path) -> Image.Image:
    if not path.is_file():
        raise FileNotFoundError(f"Missing required MCP base frame: {path}")
    with Image.open(path) as opened:
        image = opened.convert("RGBA")
    if image.size != (FRAME_SIZE, FRAME_SIZE):
        raise ValueError(
            f"{path.name} must be {FRAME_SIZE}x{FRAME_SIZE}, got {image.width}x{image.height}"
        )
    if image.getchannel("A").getextrema()[0] >= 255:
        raise ValueError(f"{path.name} has no transparent pixels; transparent item texture expected")
    return image


def hue_brightness_shift(image: Image.Image, frame_index: int) -> Image.Image:
    """Apply a small cyclic HLS and brightness shift without interpolation."""

    phase = math.sin((frame_index / FRAME_COUNT) * math.tau)
    hue_delta = phase * (2.0 / 360.0)
    # Every non-zero frame must visibly differ from frame 0.  Keep the change
    # inside the requested +2% to +8% brightness envelope while using a cyclic
    # waveform, instead of allowing the old sine-only expression to land back
    # on an unchanged integer RGB value in mid-cycle.
    light_factor = 1.02 + ((phase + 1.0) / 2.0) * 0.06
    result = image.copy()
    pixels = result.load()
    for y in range(FRAME_SIZE):
        for x in range(FRAME_SIZE):
            red, green, blue, alpha = pixels[x, y]
            if alpha == 0:
                continue
            hue, lightness, saturation = colorsys.rgb_to_hls(red / 255, green / 255, blue / 255)
            shifted_lightness = max(0.0, min(1.0, lightness * light_factor))
            shifted_hue = (hue + hue_delta) % 1.0
            shifted_rgb = colorsys.hls_to_rgb(shifted_hue, shifted_lightness, saturation)
            pixels[x, y] = (
                round(shifted_rgb[0] * 255),
                round(shifted_rgb[1] * 255),
                round(shifted_rgb[2] * 255),
                alpha,
            )
    return result


def is_bright_pixel(pixel: tuple[int, int, int, int]) -> bool:
    red, green, blue, alpha = pixel
    return alpha > 0 and max(red, green, blue) >= 220 and (red + green + blue) / 3 >= 185


def shift_highlights(image: Image.Image, frame_index: int, *, cyan_only: bool = False) -> Image.Image:
    """Move bright star/highlight pixels on a deterministic 1-3 px loop."""

    offset_x = ((frame_index * 2) % 5) - 2
    offset_y = ((frame_index * 3) % 5) - 2
    source = image.copy()
    result = image.copy()
    source_pixels = source.load()
    result_pixels = result.load()
    bright_positions: list[tuple[int, int, tuple[int, int, int, int]]] = []
    for y in range(FRAME_SIZE):
        for x in range(FRAME_SIZE):
            pixel = source_pixels[x, y]
            if not is_bright_pixel(pixel):
                continue
            if cyan_only and pixel[2] < pixel[0]:
                continue
            bright_positions.append((x, y, pixel))
    for x, y, pixel in bright_positions:
        result_pixels[x, y] = (pixel[0] // 2, pixel[1] // 2, pixel[2] // 2, pixel[3])
        target_x = max(0, min(FRAME_SIZE - 1, x + offset_x))
        target_y = max(0, min(FRAME_SIZE - 1, y + offset_y))
        result_pixels[target_x, target_y] = pixel
    return result


def add_singularity_pulse(image: Image.Image, frame_index: int) -> Image.Image:
    """Keep the original core semantics while adding a one-pixel breathing halo."""

    result = image.copy()
    pixels = result.load()
    pulse = (math.sin((frame_index / FRAME_COUNT) * math.tau) + 1.0) / 2.0
    core_x = 16 + (1 if frame_index in {3, 4} else -1 if frame_index in {8, 9} else 0)
    core_y = 16 + (1 if frame_index in {5, 6} else 0)
    pixels[core_x, core_y] = (255, 255, 255, 255)
    if pulse > 0.55:
        for offset_x, offset_y in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            x, y = core_x + offset_x, core_y + offset_y
            if 0 <= x < FRAME_SIZE and 0 <= y < FRAME_SIZE and pixels[x, y][3] > 0:
                pixels[x, y] = (180, 185, 255, 255)
    return result


def shift_accent_color(
    image: Image.Image,
    frame_index: int,
    *,
    predicate,
    target_offset: tuple[int, int],
) -> Image.Image:
    """Gently displace only identified accent pixels; no blur or resampling."""

    source = image.copy()
    result = image.copy()
    source_pixels = source.load()
    result_pixels = result.load()
    dx, dy = target_offset
    if frame_index % 2:
        dx, dy = -dx, -dy
    for y in range(FRAME_SIZE):
        for x in range(FRAME_SIZE):
            pixel = source_pixels[x, y]
            if not predicate(pixel):
                continue
            result_pixels[x, y] = (pixel[0] // 2, pixel[1] // 2, pixel[2] // 2, pixel[3])
            tx, ty = x + dx, y + dy
            if 0 <= tx < FRAME_SIZE and 0 <= ty < FRAME_SIZE:
                result_pixels[tx, ty] = pixel
    return result


def apply_edge_alpha_breath(image: Image.Image, frame_index: int) -> Image.Image:
    """Vary only pixels adjacent to transparency, preserving hard pixel edges."""

    result = image.copy()
    pixels = result.load()
    phase = (math.sin((frame_index / FRAME_COUNT) * math.tau) + 1.0) / 2.0
    multiplier = 0.80 + phase * 0.20
    for y in range(FRAME_SIZE):
        for x in range(FRAME_SIZE):
            red, green, blue, alpha = pixels[x, y]
            if alpha == 0:
                continue
            has_transparent_neighbor = any(
                not (0 <= nx < FRAME_SIZE and 0 <= ny < FRAME_SIZE)
                or pixels[nx, ny][3] == 0
                for nx, ny in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1))
            )
            if has_transparent_neighbor:
                pixels[x, y] = (red, green, blue, max(1, round(alpha * multiplier)))
    return result


def ensure_visible_frame_delta(image: Image.Image, frame_index: int) -> Image.Image:
    """Guarantee that every animated frame has a real, pixel-art-safe motion cue.

    Providers can emit large flat regions whose RGB values round back to the
    same bytes after a small HLS transform.  A single in-silhouette specular
    pixel is therefore stepped by 3-11 levels.  It is deliberately tiny,
    nearest-neighbour and deterministic: a readable flicker rather than a
    blurred post-processing artifact.
    """

    result = image.copy()
    pixels = result.load()
    visible_positions = [
        (x, y)
        for y in range(FRAME_SIZE)
        for x in range(FRAME_SIZE)
        if pixels[x, y][3] > 0
    ]
    if not visible_positions:
        return result
    x, y = min(visible_positions, key=lambda point: (point[0] - 16) ** 2 + (point[1] - 16) ** 2)
    red, green, blue, alpha = pixels[x, y]
    delta = 2 + frame_index
    if (red + green + blue) / 3 < 236:
        pixels[x, y] = (
            min(255, red + delta),
            min(255, green + delta),
            min(255, blue + delta),
            alpha,
        )
    else:
        pixels[x, y] = (
            max(0, red - delta),
            max(0, green - delta),
            max(0, blue - delta),
            alpha,
        )
    return result


def blend_to_energy(
    pixel: tuple[int, int, int, int],
    energy: tuple[int, int, int],
    strength: float,
) -> tuple[int, int, int, int]:
    """Blend a visible texel toward an emissive accent without smoothing pixels."""

    red, green, blue, alpha = pixel
    return (
        round(red * (1.0 - strength) + energy[0] * strength),
        round(green * (1.0 - strength) + energy[1] * strength),
        round(blue * (1.0 - strength) + energy[2] * strength),
        alpha,
    )


def lerp_color(
    start: tuple[int, int, int],
    end: tuple[int, int, int],
    factor: float,
) -> tuple[int, int, int]:
    factor = max(0.0, min(1.0, factor))
    return tuple(round(left * (1.0 - factor) + right * factor) for left, right in zip(start, end))


def frame_energy_level(frame_index: int) -> float:
    """Return a smooth 0->1 build-up across frames 0-9.

    The generated `.mcmeta` plays the strip forward and then backward, so this
    gives the requested gradual charge-up, peak energy state, and controlled
    cooldown rather than a hard loop reset.
    """

    linear = frame_index / (FRAME_COUNT - 1)
    return linear * linear * (3.0 - 2.0 * linear)


def is_outer_edge(pixels, x: int, y: int) -> bool:
    return any(
        not (0 <= nx < FRAME_SIZE and 0 <= ny < FRAME_SIZE)
        or pixels[nx, ny][3] == 0
        for nx, ny in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1))
    )


def apply_travelling_energy_sweep(
    image: Image.Image,
    material_id: str,
    frame_index: int,
) -> Image.Image:
    """Apply one coherent, high-contrast diagonal energy ribbon.

    A single four-to-six-pixel band moves across the whole ingot and reverses
    through the `.mcmeta` ping-pong list.  It intentionally avoids a noisy
    all-over sparkle pattern: this should read as liquid high-energy metal,
    not as television static.
    """

    result = image.copy()
    pixels = result.load()
    energy, secondary = FLOW_COLORS[material_id]
    intensity = frame_energy_level(frame_index)
    # x*3-y*2 spans roughly -62..93 over a 32px icon.  Moving the head from
    # -64 to +98 lets the ribbon sweep cleanly from one side of the ingot to
    # the other, with no modulo-induced repeated stripes.
    head = -64 + frame_index * 18
    core_width = 1.0 + intensity * 2.5
    tail_width = 4.0 + intensity * 5.0
    for y in range(FRAME_SIZE):
        for x in range(FRAME_SIZE):
            pixel = pixels[x, y]
            if pixel[3] == 0:
                continue
            diagonal_position = x * 3 - y * 2
            distance = abs(diagonal_position - head)
            if distance > tail_width:
                continue
            # This is a face-only colour ramp, not antialiasing: the item
            # silhouette remains sharp while the energy inside it develops a
            # visible moving blue/purple/gold gradient.
            falloff = 1.0 - distance / (tail_width + 0.01)
            wave = (math.sin((diagonal_position - head) * 0.9 + frame_index * 0.7) + 1.0) / 2.0
            gradient_color = lerp_color(secondary, energy, wave)
            core_bonus = 0.30 if distance <= core_width else 0.0
            strength = min(0.96, (0.28 + 0.62 * falloff + core_bonus) * intensity)
            pixels[x, y] = blend_to_energy(pixel, gradient_color, strength)
    return result


def apply_travelling_rim_glint(
    image: Image.Image,
    material_id: str,
    frame_index: int,
) -> Image.Image:
    """Run a compact bright segment around the silhouette edge every frame."""

    result = image.copy()
    pixels = result.load()
    energy = ENERGY_COLORS[material_id]
    intensity = frame_energy_level(frame_index)
    if intensity <= 0:
        return result
    marker = (frame_index * 5) % 17
    for y in range(FRAME_SIZE):
        for x in range(FRAME_SIZE):
            pixel = pixels[x, y]
            if pixel[3] == 0 or not is_outer_edge(pixels, x, y):
                continue
            if ((x * 2 + y * 3) - marker) % 17 in {0, 1}:
                pixels[x, y] = blend_to_energy(pixel, energy, 0.35 + intensity * 0.60)
    return result


def apply_infinity_palette_flow(
    image: Image.Image,
    material_id: str,
    frame_index: int,
) -> Image.Image:
    """Drive unmistakable animated metal ribbons across the forged body.

    The previous sweep read as a small icon flicker because it blended one
    quiet diagonal.  This pass draws two narrow, discontinuous moving ribbons
    plus a trailing hot line.  All pixels remain nearest-neighbour hard colour
    blocks, but the pattern visibly travels across the ingot in every frame.
    """

    result = image.copy()
    pixels = result.load()
    hot, secondary = FLOW_COLORS[material_id]
    period = 19
    phase = (frame_index * 5) % period
    # Later materials receive a slightly denser energy weave without making
    # the ordinary late-game alloys unreadably busy.
    intense = material_id.startswith("endgame_") or material_id in {
        "quantum_alloy",
        "singularity_alloy",
        "cosmic_alloy",
    }
    for y in range(FRAME_SIZE):
        for x in range(FRAME_SIZE):
            pixel = pixels[x, y]
            if pixel[3] == 0:
                continue
            wave = (x * 2 + y * 5 + phase) % period
            counter_wave = (x * 5 - y * 2 + phase * 2) % period
            if wave in {0, 1}:
                pixels[x, y] = (*hot, pixel[3])
            elif wave == 2:
                pixels[x, y] = (*secondary, pixel[3])
            elif intense and counter_wave == 0:
                pixels[x, y] = (*hot, pixel[3])
            elif intense and counter_wave == 1:
                pixels[x, y] = (*secondary, pixel[3])
    return result


def apply_orbiting_spark_particles(
    image: Image.Image,
    material_id: str,
    frame_index: int,
) -> Image.Image:
    """Create a gradually denser particle stream that moves through the ingot."""

    result = image.copy()
    pixels = result.load()
    visible = [(x, y) for y in range(FRAME_SIZE) for x in range(FRAME_SIZE) if pixels[x, y][3] > 0]
    if not visible:
        return result
    intensity = frame_energy_level(frame_index)
    if intensity <= 0:
        return result
    hot, secondary = FLOW_COLORS[material_id]
    count = max(1, round(1 + intensity * (7 if material_id.startswith("endgame_") else 5)))
    for index in range(count):
        # A deterministic diagonal trajectory produces a visible particle
        # flow instead of random noise.  Snap the desired point to the
        # nearest opaque ingot texel, preserving the original silhouette.
        travel = frame_index * 3.4 + index * 5.1
        desired_x = 3 + (travel % 25)
        desired_y = 24 - ((travel * 0.55 + index * 2.0) % 15)
        x, y = min(visible, key=lambda point: (point[0] - desired_x) ** 2 + (point[1] - desired_y) ** 2)
        particle_color = lerp_color(secondary, hot, (index + 1) / (count + 1))
        pixels[x, y] = (*particle_color, 255)
        # A faint one-pixel tail tells the eye which way the particle stream
        # is travelling; no blur or alpha-softened halo is used.
        tail_x, tail_y = x - 1, y + 1
        if 0 <= tail_x < FRAME_SIZE and 0 <= tail_y < FRAME_SIZE and pixels[tail_x, tail_y][3] > 0:
            pixels[tail_x, tail_y] = blend_to_energy(pixels[tail_x, tail_y], secondary, 0.50 * intensity)
    return result


def apply_singularity_orbit(image: Image.Image, frame_index: int) -> Image.Image:
    """Orbit a one-pixel white core and a faint companion pulse inside the ingot."""

    result = image.copy()
    pixels = result.load()
    ring = (
        (17, 14), (18, 15), (18, 17), (17, 18), (15, 18),
        (14, 17), (14, 15), (15, 14), (16, 13), (19, 16),
    )
    core_x, core_y = ring[frame_index % len(ring)]
    if pixels[core_x, core_y][3] > 0:
        pixels[core_x, core_y] = (255, 255, 255, 255)
    companion_x, companion_y = ring[(frame_index + 5) % len(ring)]
    if pixels[companion_x, companion_y][3] > 0:
        pixels[companion_x, companion_y] = (152, 170, 255, 255)
    return result


def visible_positions(image: Image.Image) -> list[tuple[int, int]]:
    pixels = image.load()
    return [(x, y) for y in range(FRAME_SIZE) for x in range(FRAME_SIZE) if pixels[x, y][3] > 0]


def nearest_visible(
    positions: list[tuple[int, int]],
    desired_x: float,
    desired_y: float,
) -> tuple[int, int]:
    return min(positions, key=lambda point: (point[0] - desired_x) ** 2 + (point[1] - desired_y) ** 2)


def add_particle(
    pixels,
    positions: list[tuple[int, int]],
    desired_x: float,
    desired_y: float,
    core: tuple[int, int, int],
    trail: tuple[int, int, int],
) -> None:
    x, y = nearest_visible(positions, desired_x, desired_y)
    pixels[x, y] = (*core, 255)
    for tail_x, tail_y in ((x - 1, y + 1), (x - 2, y + 1)):
        if 0 <= tail_x < FRAME_SIZE and 0 <= tail_y < FRAME_SIZE and pixels[tail_x, tail_y][3] > 0:
            pixels[tail_x, tail_y] = blend_to_energy(pixels[tail_x, tail_y], trail, 0.62)


def material_shadow_effect(image: Image.Image, frame_index: int) -> Image.Image:
    """Cracks wake up from the core, then push violet sparks through the metal."""

    result = image.copy()
    pixels = result.load()
    intensity = frame_energy_level(frame_index)
    for y in range(FRAME_SIZE):
        for x in range(FRAME_SIZE):
            pixel = pixels[x, y]
            if pixel[3] == 0 or not purple_crack(pixel):
                continue
            pulse = (math.sin(frame_index * 1.4 + x * 0.8 - y * 0.55) + 1.0) / 2.0
            pixels[x, y] = blend_to_energy(pixel, (231, 83, 255), 0.18 + 0.76 * intensity * pulse)
    positions = visible_positions(result)
    for index in range(max(1, round(intensity * 4))):
        add_particle(
            pixels,
            positions,
            7 + frame_index * 1.8 + index * 4.2,
            23 - frame_index * 0.75 - index * 2.0,
            (255, 214, 255),
            (166, 48, 255),
        )
    return result


def material_quantum_effect(image: Image.Image, frame_index: int) -> Image.Image:
    """A blue-white phase field sweeps under independently orbiting quantum motes."""

    result = image.copy()
    pixels = result.load()
    intensity = frame_energy_level(frame_index)
    positions = visible_positions(result)
    # This alloy gets a unique phase-interference gradient.  Unlike a generic
    # sweep, its bands are driven by two offset wave fields, which makes the
    # surface appear to bend light as the motes orbit above it.
    for x, y in positions:
        pixel = pixels[x, y]
        primary_wave = (math.sin(x * 0.72 + y * 0.54 - frame_index * 1.12) + 1.0) / 2.0
        secondary_wave = (math.sin(x * 0.31 - y * 1.08 + frame_index * 0.68) + 1.0) / 2.0
        interference = primary_wave * secondary_wave
        if interference > 0.48:
            phase_color = lerp_color((29, 154, 255), (244, 255, 255), (interference - 0.48) / 0.52)
            pixels[x, y] = blend_to_energy(pixel, phase_color, intensity * 0.68)
    base_stars = [
        (x, y)
        for y in range(FRAME_SIZE)
        for x in range(FRAME_SIZE)
        if is_bright_pixel(pixels[x, y])
    ]
    for index, (x, y) in enumerate(base_stars):
        pixels[x, y] = blend_to_energy(pixels[x, y], (87, 151, 229), 0.55)
        target_x = x + round(math.sin(frame_index * 0.95 + index) * (1 + intensity * 2))
        target_y = y + round(math.cos(frame_index * 0.80 + index * 1.7) * (1 + intensity * 2))
        target_x, target_y = nearest_visible(positions, target_x, target_y)
        pixels[target_x, target_y] = (255, 255, 255, 255)
    for index in range(max(1, round(intensity * 7))):
        angle = frame_index * 0.82 + index * 1.26
        add_particle(
            pixels,
            positions,
            16 + math.cos(angle) * (6 + index),
            16 + math.sin(angle * 1.3) * 5,
            (245, 255, 255),
            (45, 188, 255),
        )
    return result


def material_spacetime_effect(image: Image.Image, frame_index: int) -> Image.Image:
    """A time-lattice scans one direction while gold intersections flash in sequence."""

    result = image.copy()
    pixels = result.load()
    intensity = frame_energy_level(frame_index)
    for y in range(FRAME_SIZE):
        for x in range(FRAME_SIZE):
            pixel = pixels[x, y]
            if pixel[3] == 0 or not gold_grid(pixel):
                continue
            scan = (x + y * 2 + frame_index * 3) % 11
            strength = intensity * (0.90 if scan in {0, 1} else 0.32 if scan == 2 else 0.0)
            if strength:
                pixels[x, y] = blend_to_energy(pixel, (255, 238, 133), strength)
    positions = visible_positions(result)
    for index in range(max(1, round(intensity * 3))):
        add_particle(
            pixels,
            positions,
            5 + (frame_index * 2.7 + index * 8) % 22,
            10 + (frame_index * 1.4 + index * 5) % 12,
            (255, 255, 201),
            (255, 171, 35),
        )
    return result


def material_singularity_effect(image: Image.Image, frame_index: int) -> Image.Image:
    """Drive broken gravitational in-fall with rifts and motes, never stripes."""

    result = image.copy()
    pixels = result.load()
    intensity = frame_energy_level(frame_index)
    positions = visible_positions(result)
    center_x = 15.5 + math.sin(frame_index * 0.85) * 0.75
    center_y = 16.0 + math.cos(frame_index * 0.63) * 0.60
    rifts = (
        ((4.5, 22.5), (0.90, -0.49), 0.23),
        ((27.0, 7.0), (-0.83, 0.56), 1.97),
        ((21.5, 28.5), (-0.61, -0.79), 3.81),
    )
    for rift_index, ((origin_x, origin_y), (direction_x, direction_y), phase) in enumerate(rifts):
        for step in range(1 + round(intensity * 4)):
            if (frame_index + step + rift_index) % 3 == 1:
                continue
            x, y = nearest_visible(
                positions,
                origin_x + direction_x * step * 2.15 + math.sin(frame_index * 1.19 + step * 1.83 + phase) * 1.0,
                origin_y + direction_y * step * 2.15 + math.cos(frame_index * 1.37 + step * 1.31 + phase) * 0.8,
            )
            pixels[x, y] = blend_to_energy(
                pixels[x, y],
                (177, 126, 255) if (step + frame_index) % 2 else (79, 33, 160),
                0.34 + intensity * 0.55,
            )
    particle_count = 4 + round(intensity * 10)
    for index in range(particle_count):
        stream_index = (frame_index + index * 2) % len(rifts)
        (start_x, start_y), (normal_x, normal_y), phase = rifts[stream_index]
        travel = (frame_index * 0.21 + index * 0.173 + stream_index * 0.29) % 1.0
        wobble = math.sin(frame_index * 1.31 + index * 2.03 + phase) * (1.1 + intensity * 2.2)
        desired_x = start_x * (1.0 - travel) + center_x * travel + normal_x * wobble
        desired_y = start_y * (1.0 - travel) + center_y * travel + normal_y * wobble
        x, y = nearest_visible(positions, desired_x, desired_y)
        core = (255, 255, 255) if (index + frame_index) % 3 == 0 else (187, 139, 255)
        pixels[x, y] = (*core, 255)
        if (index + frame_index) % 3 == 0:
            tail_x, tail_y = nearest_visible(positions, x - normal_x, y - normal_y)
            pixels[tail_x, tail_y] = blend_to_energy(pixels[tail_x, tail_y], (76, 32, 158), 0.56)
    for offset_index, (offset_x, offset_y) in enumerate(((0, 0), (1, 0), (0, 1), (-1, 1), (1, -1))):
        if offset_index == 0 or (frame_index + offset_index) % 2 == 0:
            core_x, core_y = nearest_visible(positions, center_x + offset_x, center_y + offset_y)
            color = (28, 10, 60) if offset_index == 0 else (248, 247, 255)
            pixels[core_x, core_y] = blend_to_energy(
                pixels[core_x, core_y],
                color,
                (0.42 + intensity * 0.31) if offset_index == 0 else (0.26 + intensity * 0.43),
            )
    return result


def material_void_effect(image: Image.Image, frame_index: int) -> Image.Image:
    """Three growing rifts split the surface and throw small purple fragments."""

    result = image.copy()
    pixels = result.load()
    intensity = frame_energy_level(frame_index)
    branches = ((16, 17, 1.0, -0.55), (16, 17, -0.82, -0.42), (16, 17, 0.42, 0.92))
    for origin_x, origin_y, direction_x, direction_y in branches:
        length = 3 + intensity * 13
        for step in range(round(length)):
            wobble = math.sin(step * 1.6 + frame_index * 1.4) * 1.2
            x = round(origin_x + direction_x * step + wobble)
            y = round(origin_y + direction_y * step + math.cos(step + frame_index) * 0.8)
            if 0 <= x < FRAME_SIZE and 0 <= y < FRAME_SIZE and pixels[x, y][3] > 0:
                pixels[x, y] = (21, 8, 32, pixels[x, y][3])
                for nx, ny in ((x + 1, y), (x, y + 1)):
                    if 0 <= nx < FRAME_SIZE and 0 <= ny < FRAME_SIZE and pixels[nx, ny][3] > 0:
                        pixels[nx, ny] = blend_to_energy(pixels[nx, ny], (189, 43, 255), 0.45 + intensity * 0.38)
    positions = visible_positions(result)
    for index in range(max(1, round(intensity * 4))):
        add_particle(
            pixels,
            positions,
            15 + math.cos(frame_index + index * 2.1) * (4 + index * 2),
            16 + math.sin(frame_index * 0.7 + index) * 5,
            (245, 153, 255),
            (120, 24, 191),
        )
    return result


def material_cosmic_effect(image: Image.Image, frame_index: int) -> Image.Image:
    """The nebula patch flows over the gold and emits a rotating star stream."""

    result = image.copy()
    pixels = result.load()
    intensity = frame_energy_level(frame_index)
    positions = visible_positions(result)
    blue_pixels = [
        (x, y, pixels[x, y])
        for y in range(FRAME_SIZE)
        for x in range(FRAME_SIZE)
        if cosmic_patch(pixels[x, y])
    ]
    for index, (x, y, pixel) in enumerate(blue_pixels):
        pixels[x, y] = blend_to_energy(pixel, (34, 96, 185), 0.55)
        target_x, target_y = nearest_visible(
            positions,
            x + math.sin(frame_index * 0.75 + index) * (1 + intensity * 2),
            y + math.cos(frame_index * 0.60 + index) * (1 + intensity * 2),
        )
        pixels[target_x, target_y] = (103, 185, 255, 255)
    for index in range(max(1, round(intensity * 5))):
        angle = frame_index * 0.62 + index * 1.15
        add_particle(
            pixels,
            positions,
            15 + math.cos(angle) * 9,
            16 + math.sin(angle * 1.4) * 5,
            (255, 249, 194),
            (69, 144, 255),
        )
    return result


def material_nihility_effect(image: Image.Image, frame_index: int) -> Image.Image:
    """A diagonal materialisation front pulls silver motes into white matter."""

    result = apply_edge_alpha_breath(image, frame_index)
    pixels = result.load()
    intensity = frame_energy_level(frame_index)
    positions = visible_positions(result)
    front = -8 + frame_index * 5.1
    for x, y in positions:
        pixel = pixels[x, y]
        coordinate = x * 1.15 + y * 0.42
        distance = abs(coordinate - front)
        if distance < 7:
            ramp = 1.0 - distance / 7.0
            phase_color = lerp_color((120, 160, 255), (255, 255, 255), ramp)
            pixels[x, y] = blend_to_energy(pixel, phase_color, intensity * (0.30 + ramp * 0.62))
        # At peak charge, the outer rim briefly breaks into visible silver
        # motes.  It is a purposeful dissolution front, not random holes.
        if intensity > 0.55 and is_outer_edge(pixels, x, y) and 0 < coordinate - front < 3:
            pixels[x, y] = (pixel[0], pixel[1], pixel[2], max(96, round(pixel[3] * (1.0 - intensity * 0.40))))
    for index in range(max(1, round(intensity * 8))):
        add_particle(
            pixels,
            positions,
            2 + front * 0.55 + index * 2.7,
            25 - index * 1.85 - frame_index * 0.60,
            (255, 255, 255),
            (126, 170, 255),
        )
    return result


def material_endgame_shadow_effect(image: Image.Image, frame_index: int) -> Image.Image:
    """A branching red-violet fracture network charges the endgame shadow ingot."""

    result = image.copy()
    pixels = result.load()
    intensity = frame_energy_level(frame_index)
    positions = visible_positions(result)
    fracture_specs = (
        # origin x/y, drift x/y, phase: the three routes are deliberately
        # jagged and offset, so they read as damage propagation rather than
        # parallel decorative stripes.
        (7.0, 9.0, 0.95, 0.62, 0.0),
        (22.0, 9.0, -0.72, 0.83, 1.9),
        (12.0, 22.0, 0.88, -0.70, 3.7),
    )
    for origin_x, origin_y, drift_x, drift_y, phase in fracture_specs:
        length = max(2, round(2 + intensity * 14))
        for step in range(length):
            jag_x = math.sin(step * 1.71 + frame_index * 1.08 + phase) * 1.15
            jag_y = math.cos(step * 1.33 + frame_index * 0.86 + phase) * 0.95
            x = round(origin_x + drift_x * step + jag_x)
            y = round(origin_y + drift_y * step + jag_y)
            if not (0 <= x < FRAME_SIZE and 0 <= y < FRAME_SIZE) or pixels[x, y][3] == 0:
                continue
            pulse = (math.sin(frame_index * 1.45 + step * 0.92 + phase) + 1.0) / 2.0
            pixels[x, y] = lerp_color((185, 22, 87), (255, 176, 224), pulse)
            for nx, ny in ((x + 1, y), (x, y - 1), (x - 1, y + 1)):
                if 0 <= nx < FRAME_SIZE and 0 <= ny < FRAME_SIZE and pixels[nx, ny][3] > 0:
                    pixels[nx, ny] = blend_to_energy(pixels[nx, ny], (236, 33, 119), 0.32 + intensity * 0.35)
            # Every fourth segment forks briefly, giving the crack network a
            # natural shattered-metal read instead of a clean line graphic.
            if step > 3 and step % 4 == 0:
                fork_x = x + round(-drift_y * 2 + math.sin(phase + frame_index))
                fork_y = y + round(drift_x * 2 + math.cos(phase + frame_index))
                if 0 <= fork_x < FRAME_SIZE and 0 <= fork_y < FRAME_SIZE and pixels[fork_x, fork_y][3] > 0:
                    pixels[fork_x, fork_y] = (255, 99, 179, 255)
    # A restrained perimeter glow follows the fracture charge without forming
    # a ring or a bar across the item.
    for y in range(FRAME_SIZE):
        for x in range(FRAME_SIZE):
            if pixels[x, y][3] > 0 and is_outer_edge(pixels, x, y):
                edge_pulse = (math.sin(frame_index * 1.12 + x * 0.55 + y * 0.72) + 1.0) / 2.0
                if edge_pulse > 0.73:
                    pixels[x, y] = blend_to_energy(pixels[x, y], (220, 38, 117), intensity * 0.48)
    for index in range(max(1, round(intensity * 5))):
        add_particle(
            pixels,
            positions,
            8 + frame_index * 1.65 + index * 3.1,
            19 - frame_index * 0.68 - index * 2.0,
            (255, 220, 244),
            (238, 31, 117),
        )
    return result


def draw_clipped_lightning(
    pixels,
    start: tuple[int, int],
    end: tuple[int, int],
    color: tuple[int, int, int],
) -> None:
    x0, y0 = start
    x1, y1 = end
    dx, dy = abs(x1 - x0), -abs(y1 - y0)
    step_x, step_y = (1 if x0 < x1 else -1), (1 if y0 < y1 else -1)
    error = dx + dy
    while True:
        if 0 <= x0 < FRAME_SIZE and 0 <= y0 < FRAME_SIZE and pixels[x0, y0][3] > 0:
            pixels[x0, y0] = (*color, 255)
        if (x0, y0) == (x1, y1):
            break
        twice_error = 2 * error
        if twice_error >= dy:
            error += dy
            x0 += step_x
        if twice_error <= dx:
            error += dx
            y0 += step_y


def material_endgame_quantum_effect(image: Image.Image, frame_index: int) -> Image.Image:
    """A cyan plasma arc grows segment by segment across the superconductive ingot."""

    result = image.copy()
    pixels = result.load()
    intensity = frame_energy_level(frame_index)
    points = [
        (4, 22),
        (8, 16 + round(math.sin(frame_index) * 2)),
        (13, 19 + round(math.cos(frame_index * 1.2) * 2)),
        (18, 12 + round(math.sin(frame_index * 0.8) * 2)),
        (24, 15 + round(math.cos(frame_index * 0.9) * 2)),
        (28, 9),
    ]
    active_segments = min(len(points) - 1, max(1, round(1 + intensity * (len(points) - 2))))
    for index in range(active_segments):
        draw_clipped_lightning(
            pixels,
            points[index],
            points[index + 1],
            (255, 255, 255) if index % 2 == 0 else (57, 215, 255),
        )
    positions = visible_positions(result)
    for index in range(max(1, round(intensity * 6))):
        add_particle(
            pixels,
            positions,
            5 + frame_index * 2.1 + index * 3.5,
            22 - frame_index * 1.15 - index * 1.4,
            (238, 255, 255),
            (9, 176, 255),
        )
    return result


def material_endgame_spacetime_effect(image: Image.Image, frame_index: int) -> Image.Image:
    """A pale-gold temporal grid locks in row by row and flashes its intersections."""

    result = image.copy()
    pixels = result.load()
    intensity = frame_energy_level(frame_index)
    unlocked_rows = max(1, round(1 + intensity * 5))
    for y in range(FRAME_SIZE):
        for x in range(FRAME_SIZE):
            if pixels[x, y][3] == 0:
                continue
            row = (y + frame_index) % 6
            column = (x * 2 - frame_index) % 7
            if row < unlocked_rows and (column == 0 or row == 0):
                color = (255, 250, 197) if column == 0 and row == 0 else (224, 183, 255)
                pixels[x, y] = blend_to_energy(pixels[x, y], color, 0.38 + intensity * 0.48)
    return result


def material_endgame_nihility_effect(image: Image.Image, frame_index: int) -> Image.Image:
    """A creation-state material forms from silver motes toward a white solid core."""

    result = apply_edge_alpha_breath(image, frame_index)
    pixels = result.load()
    intensity = frame_energy_level(frame_index)
    positions = visible_positions(result)
    for y in range(FRAME_SIZE):
        for x in range(FRAME_SIZE):
            if pixels[x, y][3] == 0:
                continue
            distance = math.hypot(x - 16, y - 16)
            if distance > 7 + intensity * 6:
                pixels[x, y] = blend_to_energy(pixels[x, y], (159, 186, 240), 0.22 + intensity * 0.38)
            elif (x * 3 + y + frame_index * 4) % 13 == 0:
                pixels[x, y] = (255, 255, 255, pixels[x, y][3])
    for index in range(max(1, round(intensity * 7))):
        angle = frame_index * 0.72 + index * 0.91
        add_particle(
            pixels,
            positions,
            16 + math.cos(angle) * (11 - intensity * 5),
            16 + math.sin(angle * 1.25) * (8 - intensity * 3),
            (255, 255, 255),
            (169, 205, 255),
        )
    return result


def cosmic_patch(pixel: tuple[int, int, int, int]) -> bool:
    red, green, blue, alpha = pixel
    return alpha > 0 and blue > red * 1.20 and blue > green * 1.08


def purple_crack(pixel: tuple[int, int, int, int]) -> bool:
    red, green, blue, alpha = pixel
    return alpha > 0 and blue > green * 1.18 and red > green * 1.05 and max(red, blue) > 65


def gold_grid(pixel: tuple[int, int, int, int]) -> bool:
    red, green, blue, alpha = pixel
    return alpha > 0 and red > 150 and green > 115 and green > blue * 1.25


def make_frame(material_id: str, base: Image.Image, frame_index: int) -> Image.Image:
    """Return one deterministic animation frame; frame zero remains byte-identical."""

    if frame_index == 0:
        return base.copy()
    effects = {
        "shadow_alloy": material_shadow_effect,
        "quantum_alloy": material_quantum_effect,
        "spacetime_alloy": material_spacetime_effect,
        "singularity_alloy": material_singularity_effect,
        "void_alloy": material_void_effect,
        "cosmic_alloy": material_cosmic_effect,
        "nihility_alloy": material_nihility_effect,
        "endgame_shadow": material_endgame_shadow_effect,
        "endgame_quantum": material_endgame_quantum_effect,
        "endgame_spacetime": material_endgame_spacetime_effect,
        "endgame_nihility": material_endgame_nihility_effect,
    }
    return effects[material_id](base.copy(), frame_index)


def save_animation(
    material_id: str,
    base: Image.Image,
    output_dir: Path,
    audit_dir: Path,
    write_frame_previews: bool,
) -> Path:
    frames = [make_frame(material_id, base, index) for index in range(FRAME_COUNT)]
    if frames[0].tobytes() != base.tobytes():
        raise AssertionError(f"{material_id}: frame 0 must remain unchanged")
    for index, frame in enumerate(frames):
        if frame.size != (FRAME_SIZE, FRAME_SIZE):
            raise AssertionError(f"{material_id}: frame {index} is not {FRAME_SIZE}x{FRAME_SIZE}")
        if write_frame_previews:
            frame_dir = audit_dir / material_id
            frame_dir.mkdir(parents=True, exist_ok=True)
            frame.save(frame_dir / f"{material_id}_frame_{index}.png", "PNG")
    canvas = Image.new("RGBA", (FRAME_SIZE, FRAME_SIZE * FRAME_COUNT), (0, 0, 0, 0))
    for index, frame in enumerate(frames):
        canvas.paste(frame, (0, FRAME_SIZE * index))
    if canvas.size != (FRAME_SIZE, FRAME_SIZE * FRAME_COUNT):
        raise AssertionError(f"{material_id}: invalid animation strip dimensions")
    output = output_dir / f"{material_id}_animated.png"
    canvas.save(output, "PNG")
    return output


def write_animation_metadata(animated_path: Path) -> Path:
    """Write a ping-pong loop so the bright sweep does not jump from frame 9 to 0.

    Minecraft reads this sidecar automatically whenever a future client/model
    consumer binds the corresponding PNG.  It does not itself bind unreferenced
    textures; that boundary remains explicit in the implementation notes.
    """

    frames = [*range(FRAME_COUNT), *range(FRAME_COUNT - 2, 0, -1)]
    metadata_path = Path(f"{animated_path}.mcmeta")
    metadata_path.write_text(
        json.dumps(
            {
                "animation": {
                    "frametime": 2,
                    "interpolate": False,
                    "frames": frames,
                }
            },
            ensure_ascii=False,
            indent=2,
        )
        + "\n",
        encoding="utf-8",
    )
    return metadata_path


def write_list(records: Iterable[OutputRecord], list_file: Path) -> None:
    rows = [
        "# UltraTech endgame alloy animation assets",
        "# Generated from MCP-reviewed 32x32 base frames; each animated PNG is 10 vertical 32x32 frames.",
    ]
    for record in records:
        rows.append(
            f"{record.material_id}\t{record.base_file}\t{record.animated_file}\t{record.animation_metadata_file}\t"
            f"{record.width}x{record.height}\tframes={record.frame_count}\t"
            f"base_sha256={record.base_sha256}\tanimated_sha256={record.animated_sha256}"
        )
    list_file.parent.mkdir(parents=True, exist_ok=True)
    list_file.write_text("\n".join(rows) + "\n", encoding="utf-8")


def main() -> int:
    args = parse_args()
    args.input_dir.mkdir(parents=True, exist_ok=True)
    args.output_dir.mkdir(parents=True, exist_ok=True)
    if args.write_frame_previews:
        args.audit_dir.mkdir(parents=True, exist_ok=True)

    records: list[OutputRecord] = []
    for material_id in MATERIAL_IDS:
        base_path = args.input_dir / f"{material_id}_base.png"
        base = assert_base_image(base_path)
        animated_path = save_animation(
            material_id,
            base,
            args.output_dir,
            args.audit_dir,
            args.write_frame_previews,
        )
        metadata_path = write_animation_metadata(animated_path)
        with Image.open(animated_path) as animation:
            if animation.size != (FRAME_SIZE, FRAME_SIZE * FRAME_COUNT):
                raise AssertionError(f"{animated_path.name} did not save at 32x320")
        records.append(
            OutputRecord(
                material_id=material_id,
                base_file=base_path.name,
                animated_file=animated_path.name,
                animation_metadata_file=metadata_path.name,
                base_sha256=sha256(base_path),
                animated_sha256=sha256(animated_path),
                width=FRAME_SIZE,
                height=FRAME_SIZE * FRAME_COUNT,
                frame_count=FRAME_COUNT,
            )
        )
    write_list(records, args.list_file)
    manifest = {
        "generator": Path(__file__).name,
        "frame_size": FRAME_SIZE,
        "frame_count": FRAME_COUNT,
        "materials": [record.__dict__ for record in records],
    }
    args.audit_dir.mkdir(parents=True, exist_ok=True)
    (args.audit_dir / "animation_manifest.json").write_text(
        json.dumps(manifest, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    print(f"Generated {len(records)} animation strips in {args.output_dir}")
    print(f"Wrote list: {args.list_file}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

#!/usr/bin/env python3
"""Build the runtime-effective UltraTech item/block texture rework manifest.

Main resources override generated resources at the same relative path.  The
manifest is intentionally written below ``tmp/`` by default because it contains
large, reproducible audit data rather than source assets.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import math
import re
from collections import Counter, defaultdict
from datetime import date
from pathlib import Path
from typing import Any, Iterable

from PIL import Image


# The August 3 terminal-material animation pass added 67 runtime-visible item
# assets (animated strips plus their retained base frames).  The August 4
# singularity-alloy component pass then added nine dedicated 10-frame item
# strips. Keep this count in sync with the effective merged main/generated
# tree so a real asset addition is surfaced deliberately rather than forcing
# every later manifest build to use --no-count-assert.
EXPECTED_EFFECTIVE_TEXTURES = 10_487
BATCH_SIZE = 25
DEFAULT_LEDGER_PATH = Path("docs/texture-rework/accepted-batches.json")
BASELINE_ACCEPTED = {
    f"item/{name}.png"
    for name in (
        "advanced_blank_wafer",
        "advanced_compute_processor",
        "advanced_etched_wafer",
        "basic_blank_wafer",
        "basic_compute_processor",
        "basic_etched_wafer",
        "blank_knowledge_book",
        "cosmic_blank_wafer",
        "cosmic_compute_processor",
        "cosmic_etched_wafer",
        "deep_space_comm_array",
        "deep_space_navigation_array",
        "deep_space_radiator",
        "elite_blank_wafer",
        "elite_compute_processor",
        "elite_etched_wafer",
        "interstellar_trade_data",
        "low_temperature_maintenance_module",
        "nanocrystalline_magnetic_core",
        "planet_reset_seal",
        "planetary_probe",
        "planetary_rover",
        "research_data_stage_1",
        "research_data_stage_16",
        "research_data_stage_30",
    )
}

CATEGORY_ORDER = (
    "01_materials_ores",
    "02_circuits_research",
    "03_chemistry_fluids",
    "04_mechanical_components",
    "05_biological_industry",
    "06_space_endgame",
    "07_standard_blocks",
    "08_industrial_machine_faces",
    "09_stage_machine_faces",
    "10_special_layout",
)

UV_NAME_PATTERN = re.compile(
    r"(?:water_?wheel|wind_?mill|wind_?wheel|rotor|propeller|turbine_blade|obj_texture)",
    re.IGNORECASE,
)
STAGE_MACHINE_PATTERN = re.compile(
    r"(?:stage_|water_?wheel|wind_?mill|boiler|steam_turbine|stirling|combustion_engine|"
    r"photovoltaic|substation|fission|fusion|cosmic_gateway|genesis_core)",
    re.IGNORECASE,
)
MACHINE_FACE_PATTERN = re.compile(r"(?:_side|_front|_back|_top|_bottom|_active)$", re.IGNORECASE)


def iter_strings(value: Any) -> Iterable[str]:
    if isinstance(value, str):
        yield value
    elif isinstance(value, list):
        for child in value:
            yield from iter_strings(child)
    elif isinstance(value, dict):
        for child in value.values():
            yield from iter_strings(child)


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def image_hashes(path: Path) -> tuple[str, str]:
    with Image.open(path) as image:
        grayscale = image.convert("RGBA")
        background = Image.new("RGBA", grayscale.size, (255, 255, 255, 255))
        background.alpha_composite(grayscale)
        mono = background.convert("L")
        average_sample = mono.resize((8, 8), Image.Resampling.LANCZOS)
        pixels = list(average_sample.getdata())
        average = sum(pixels) / len(pixels)
        average_bits = "".join("1" if pixel >= average else "0" for pixel in pixels)
        difference_sample = mono.resize((9, 8), Image.Resampling.LANCZOS)
        difference_pixels = list(difference_sample.getdata())
        difference_bits = []
        for row in range(8):
            offset = row * 9
            difference_bits.extend(
                "1" if difference_pixels[offset + column] > difference_pixels[offset + column + 1] else "0"
                for column in range(8)
            )
    return f"{int(average_bits, 2):016x}", f"{int(''.join(difference_bits), 2):016x}"


def effective_files(root: Path, relative_root: Path, suffixes: tuple[str, ...]) -> dict[str, tuple[str, Path]]:
    result: dict[str, tuple[str, Path]] = {}
    sources = (
        ("generated", root / "src/generated/resources" / relative_root),
        ("main", root / "src/main/resources" / relative_root),
    )
    for source_name, source_root in sources:
        if not source_root.is_dir():
            continue
        for path in source_root.rglob("*"):
            if path.is_file() and path.suffix.lower() in suffixes:
                result[path.relative_to(source_root).as_posix()] = (source_name, path)
    return result


def normalize_texture_reference(value: str) -> str | None:
    reference = value.strip().replace("\\", "/")
    if reference.startswith("#"):
        return None
    if ":" in reference:
        namespace, reference = reference.split(":", 1)
        if namespace != "ultratech":
            return None
    reference = reference.removesuffix(".png")
    if reference.startswith("textures/"):
        reference = reference[len("textures/") :]
    if reference.startswith(("item/", "block/")):
        return f"{reference}.png"
    return None


def build_consumers(root: Path, texture_keys: set[str]) -> tuple[dict[str, list[str]], set[str]]:
    json_files = effective_files(root, Path("assets/ultratech"), (".json",))
    consumers: dict[str, set[str]] = defaultdict(set)
    uv_bound: set[str] = set()
    for relative, (_, path) in json_files.items():
        if not (relative.startswith("models/") or relative.startswith("blockstates/")):
            continue
        try:
            payload = json.loads(path.read_text(encoding="utf-8"))
        except (OSError, UnicodeDecodeError, json.JSONDecodeError):
            continue
        serialized = json.dumps(payload, ensure_ascii=False).lower()
        is_obj_model = '"loader"' in serialized and "obj" in serialized
        for value in iter_strings(payload):
            texture = normalize_texture_reference(value)
            if texture in texture_keys:
                consumers[texture].add(relative)
                if is_obj_model:
                    uv_bound.add(texture)

    # A same-name model remains a valid consumer even when its texture is inherited
    # through a generated parent model and therefore not repeated as a literal.
    for texture in texture_keys:
        kind, name = texture[:-4].split("/", 1)
        same_name_model = f"models/{kind}/{name}.json"
        if same_name_model in json_files:
            consumers[texture].add(same_name_model)

    return {key: sorted(values) for key, values in consumers.items()}, uv_bound


def build_runtime_fluid_consumers(root: Path, texture_keys: set[str]) -> dict[str, list[str]]:
    """Resolve Forge fluid still/flow sprites that have no blockstate model.

    Fluid textures are consumed by ``IndustrialFluid`` registration and
    ``FluidType`` properties at runtime, so a model-only scan falsely marks
    every ``block/fluid/*_(still|flow).png`` resource as orphaned. Keep this
    evidence explicit instead of granting a blanket exception: each detected
    fluid ID points at the Java content definition that registers it.
    """
    consumers: dict[str, set[str]] = defaultdict(set)
    content_root = root / "src" / "main" / "java" / "com" / "halfsword" / "ultratech" / "content"
    if not content_root.is_dir():
        return {}
    fluid_call = re.compile(
        r"(?:\bfluid|\bairFluid|\bwaterFluid|\bcatalystFluid|new\s+IndustrialFluid)"
        r"\s*\(\s*\"(?P<id>[a-z0-9_]+)\"",
        re.DOTALL,
    )
    for path in content_root.glob("*.java"):
        text = path.read_text(encoding="utf-8")
        relative = path.relative_to(root / "src" / "main" / "java").as_posix()
        for match in fluid_call.finditer(text):
            fluid_id = match.group("id")
            for variant in ("still", "flow"):
                texture = f"block/fluid/{fluid_id}_{variant}.png"
                if texture in texture_keys:
                    consumers[texture].add(f"runtime_fluid/{relative}")
    return {key: sorted(values) for key, values in consumers.items()}


def classify_asset_kind(relative: str, path: Path, width: int, height: int, uv_from_model: bool) -> str:
    mcmeta = Path(f"{path}.mcmeta")
    if mcmeta.is_file() or width != height:
        return "animated_strip"
    if uv_from_model or UV_NAME_PATTERN.search(relative):
        return "uv_bound"
    return "standard_32"


def classify_category(relative: str, asset_kind: str) -> str:
    lowered = relative.lower()
    stem = Path(lowered).stem
    if asset_kind != "standard_32":
        return "10_special_layout"
    if lowered.startswith("block/"):
        if STAGE_MACHINE_PATTERN.search(stem):
            return "09_stage_machine_faces"
        if MACHINE_FACE_PATTERN.search(stem) or any(
            token in stem
            for token in ("machine", "assembler", "furnace", "reactor", "separator", "compressor", "mixer", "mill")
        ):
            return "08_industrial_machine_faces"
        return "07_standard_blocks"
    if any(
        token in stem
        for token in (
            "wafer", "circuit", "processor", "chip", "research", "knowledge", "memory", "data",
            "sensor", "logic", "compute", "cpu", "gpu", "npu", "qpu", "ram", "nic", "tcp", "ucc", "crypto",
        )
    ):
        return "02_circuits_research"
    if any(
        token in stem
        for token in (
            "chemical", "acid", "oxide", "hydroxide", "chloride", "sulfate", "nitrate", "slurry",
            "solution", "fluid", "gas", "oil", "fuel", "coolant", "bucket", "tank", "pipe", "pump",
        )
    ):
        return "03_chemistry_fluids"
    if any(
        token in stem
        for token in (
            "gear", "shaft", "bearing", "bolt", "screw", "ring", "washer", "spring", "casing",
            "frame", "coil", "magnet", "motor", "piston", "valve", "rotor", "wire", "cable",
            "connector", "mechanical", "transmission",
        )
    ):
        return "04_mechanical_components"
    if any(
        token in stem
        for token in (
            "seed", "crop", "plant", "berry", "food", "meal", "biomass", "bio_", "wood", "fiber",
            "cotton", "starch", "cellulose", "protein", "packag",
        )
    ):
        return "05_biological_industry"
    if any(
        token in stem
        for token in (
            "space", "planet", "stellar", "cosmic", "lunar", "martian", "asteroid", "probe", "rover",
            "satellite", "rocket", "quantum", "singularity", "genesis", "infinite", "endgame", "antimatter",
        )
    ):
        return "06_space_endgame"
    return "01_materials_ores"


def load_acceptance_ledger(root: Path, ledger_path: Path | None) -> dict[str, dict[str, Any]]:
    """Return accepted resource metadata keyed by full UltraTech resource id."""
    path = ledger_path or root / DEFAULT_LEDGER_PATH
    if not path.is_absolute():
        path = root / path
    accepted: dict[str, dict[str, Any]] = {}
    if path.is_file():
        payload = json.loads(path.read_text(encoding="utf-8"))
        for batch in payload.get("batches", []):
            status = str(batch.get("status", "accepted"))
            if status not in {"accepted", "protected", "orphaned"}:
                raise RuntimeError(
                    f"Unknown texture-rework ledger status {status!r} in batch "
                    f"{batch.get('batch_id', 'unknown')!r}."
                )
            for index, resource_id in enumerate(batch.get("resources", []), 1):
                accepted[str(resource_id)] = {
                    "batch_id": str(batch.get("batch_id", "accepted-unknown")),
                    "batch_slot": index,
                    "note": str(batch.get("acceptance_note", "")),
                    "status": status,
                }
    for index, relative in enumerate(BASELINE_ACCEPTED_SORTED, 1):
        accepted.setdefault(
            f"ultratech:{relative[:-4]}",
            {
                "batch_id": "baseline-000",
                "batch_slot": index,
                "note": "2026-07-25 bordered 5x5 GPT sheet; source and 25 tiles OCR-reviewed.",
                "status": "accepted",
            },
        )
    return accepted


def build_manifest(root: Path, expected_count: int | None, ledger_path: Path | None = None) -> dict[str, Any]:
    texture_files: dict[str, tuple[str, Path]] = {}
    for source_name, source_root in (
        ("generated", root / "src/generated/resources/assets/ultratech/textures"),
        ("main", root / "src/main/resources/assets/ultratech/textures"),
    ):
        if not source_root.is_dir():
            continue
        for kind in ("item", "block"):
            kind_root = source_root / kind
            if not kind_root.is_dir():
                continue
            for path in kind_root.rglob("*.png"):
                relative = path.relative_to(source_root).as_posix()
                texture_files[relative] = (source_name, path)

    if expected_count is not None and len(texture_files) != expected_count:
        raise RuntimeError(
            f"Effective item/block texture count drifted: expected {expected_count:,}, found {len(texture_files):,}."
        )

    consumers, uv_from_models = build_consumers(root, set(texture_files))
    for texture, runtime_consumers in build_runtime_fluid_consumers(root, set(texture_files)).items():
        consumers.setdefault(texture, []).extend(
            consumer for consumer in runtime_consumers if consumer not in consumers[texture]
        )
        consumers[texture].sort()
    accepted_resources = load_acceptance_ledger(root, ledger_path)
    entries: list[dict[str, Any]] = []
    for relative, (source_name, path) in texture_files.items():
        with Image.open(path) as image:
            width, height = image.size
        average_hash, difference_hash = image_hashes(path)
        asset_kind = classify_asset_kind(relative, path, width, height, relative in uv_from_models)
        category = classify_category(relative, asset_kind)
        resource_id = f"ultratech:{relative[:-4]}"
        acceptance = accepted_resources.get(resource_id)
        entries.append(
            {
                "resource_id": resource_id,
                "texture_path": relative,
                "source": source_name,
                "source_path": str(path.resolve()),
                "width": width,
                "height": height,
                "sha256": sha256(path),
                "average_hash": average_hash,
                "perceptual_hash": difference_hash,
                "consumers": consumers.get(relative, []),
                "consumer_status": "referenced" if consumers.get(relative) else "unresolved",
                "asset_kind": asset_kind,
                "category": category,
                "batch_id": acceptance["batch_id"] if acceptance else "",
                "batch_slot": acceptance["batch_slot"] if acceptance else None,
                "status": acceptance["status"] if acceptance else "pending",
                "acceptance_note": acceptance["note"] if acceptance else "",
            }
        )

    entries.sort(key=lambda entry: (CATEGORY_ORDER.index(entry["category"]), entry["texture_path"]))
    pending = [entry for entry in entries if entry["status"] == "pending"]
    for index, entry in enumerate(pending):
        batch = index // BATCH_SIZE + 1
        entry["batch_id"] = f"rework-{batch:04d}"
        entry["batch_slot"] = index % BATCH_SIZE + 1

    category_counts = Counter(entry["category"] for entry in entries)
    kind_counts = Counter(entry["asset_kind"] for entry in entries)
    status_counts = Counter(entry["status"] for entry in entries)
    source_counts = Counter(entry["source"] for entry in entries)
    return {
        "schema_version": 1,
        "generated_on": date.today().isoformat(),
        "root": str(root.resolve()),
        "precedence": ["main", "generated"],
        "scope": ["assets/ultratech/textures/item", "assets/ultratech/textures/block"],
        "batch_size": BATCH_SIZE,
        "summary": {
            "effective_total": len(entries),
            "accepted": status_counts["accepted"],
            "protected": status_counts["protected"],
            "orphaned": status_counts["orphaned"],
            "pending": status_counts["pending"],
            "pending_batches": math.ceil(status_counts["pending"] / BATCH_SIZE),
            "sources": dict(sorted(source_counts.items())),
            "asset_kinds": dict(sorted(kind_counts.items())),
            "categories": {category: category_counts[category] for category in CATEGORY_ORDER},
            "unresolved_consumers": sum(entry["consumer_status"] == "unresolved" for entry in entries),
        },
        "entries": entries,
    }


BASELINE_ACCEPTED_SORTED = sorted(BASELINE_ACCEPTED)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument(
        "--output",
        type=Path,
        default=Path("tmp/texture_rework/effective_manifest.json"),
    )
    parser.add_argument("--expected-count", type=int, default=EXPECTED_EFFECTIVE_TEXTURES)
    parser.add_argument("--no-count-assert", action="store_true")
    parser.add_argument(
        "--ledger",
        type=Path,
        default=DEFAULT_LEDGER_PATH,
        help="Accepted-batch ledger relative to the project root.",
    )
    arguments = parser.parse_args()

    root = arguments.root.resolve()
    output = arguments.output
    if not output.is_absolute():
        output = root / output
    manifest = build_manifest(
        root,
        None if arguments.no_count_assert else arguments.expected_count,
        arguments.ledger,
    )
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(manifest, ensure_ascii=False, indent=2), encoding="utf-8")
    summary = manifest["summary"]
    print(f"Manifest: {output}")
    print(
        f"Effective={summary['effective_total']:,} accepted={summary['accepted']:,} "
        f"protected={summary['protected']:,} orphaned={summary['orphaned']:,} "
        f"pending={summary['pending']:,} "
        f"batches={summary['pending_batches']:,}"
    )
    print(f"Asset kinds: {json.dumps(summary['asset_kinds'], ensure_ascii=False)}")
    print(f"Unresolved consumers: {summary['unresolved_consumers']:,}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

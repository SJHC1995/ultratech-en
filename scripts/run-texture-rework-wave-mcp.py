#!/usr/bin/env python3
"""Submit a planned 10-sheet texture-rework wave through the local MCP bridge.

The script only creates auditable source sheets and their MCP audit artifacts.
It never imports textures or records accepted batches: every sheet still needs
the required visual/OCR review before it can enter the source-controlled
ledger.
"""
from __future__ import annotations

import argparse
import json
import sys
import time
from datetime import datetime
from pathlib import Path
from typing import Any

import requests


DEFAULT_STYLE = (
    "UltraTech hard industrial Minecraft pixel art. Opaque 32-pixel full-cube "
    "tank faces. Every cell must be an edge-to-edge opaque industrial vessel "
    "with a common graphite-steel pressure frame, bolted corner posts, "
    "inspection window and lower pipe manifold. Distinguish each fluid only "
    "through liquid color, visible fill level, bubble/particle behavior and "
    "a tiny non-text color marker; do not use letters, digits, symbols, "
    "labels, watermarks, logos, UI, empty cells, transparent checkerboards, "
    "or decorative stripes. {cell_requirement} in a strict 5 by 5 sheet with "
    "one-pixel neutral dark borders. Sharp nearest-neighbor "
    "pixels only: no antialiasing, blur, soft shading, or subjects crossing "
    "a border."
)


def rpc_call(url: str, payload: dict[str, Any], timeout_seconds: int) -> dict[str, Any]:
    response = requests.post(
        url,
        json=payload,
        headers={"MCP-Protocol-Version": "2026-07-28"},
        timeout=(15, timeout_seconds),
    )
    response.raise_for_status()
    result = response.json()
    if "error" in result:
        raise RuntimeError(json.dumps(result["error"], ensure_ascii=False))
    return result


def extract_tool_payload(response: dict[str, Any]) -> dict[str, Any]:
    result = response.get("result") or {}
    if result.get("isError"):
        message = "\n".join(
            str(part.get("text", ""))
            for part in result.get("content", [])
            if part.get("type") == "text"
        ).strip()
        raise RuntimeError(message or "MCP tool call returned an error.")
    structured = result.get("structuredContent")
    if isinstance(structured, dict):
        return structured
    for content in result.get("content", []):
        if content.get("type") == "text":
            text = content.get("text", "")
            try:
                return json.loads(text)
            except json.JSONDecodeError as exception:
                raise RuntimeError(f"MCP returned non-JSON tool content: {text}") from exception
    raise RuntimeError("MCP tool response does not include structured content.")


def write_json(path: Path, data: Any) -> None:
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")


def uniform_style_for(populated_count: int) -> str:
    if populated_count == 25:
        requirement = "Exactly twenty-five complete cells"
    else:
        empty = 25 - populated_count
        requirement = (
            f"Exactly {populated_count} complete populated cells; reserve the final "
            f"{empty} cell(s) as truly empty dark-bordered cells with no subject"
        )
    return DEFAULT_STYLE.format(cell_requirement=requirement)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--wave", type=Path, required=True)
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--bridge", default="http://127.0.0.1:8763")
    parser.add_argument("--timeout-seconds", type=int, default=720)
    parser.add_argument(
        "--prefix",
        default="",
        help="Audit directory prefix. Defaults to <wave>-mcp-<today> so different waves never collide.",
    )
    parser.add_argument(
        "--uniform-style",
        default="",
        help="Optional full direct-sheet style override for a semantically mixed batch.",
    )
    arguments = parser.parse_args()

    root = arguments.root.resolve()
    wave_path = arguments.wave if arguments.wave.is_absolute() else root / arguments.wave
    wave = json.loads(wave_path.read_text(encoding="utf-8"))
    prefix = arguments.prefix or f"{wave.get('wave', wave_path.stem)}-mcp-{datetime.now():%Y%m%d}"
    bridge = arguments.bridge.rstrip("/")
    health = requests.get(f"{bridge}/health", timeout=15).json()
    if health.get("status") != "ok":
        raise RuntimeError(f"Local MCP bridge is not healthy: {health}")

    run_log: list[dict[str, Any]] = []
    for sheet in wave["sheets"]:
        sheet_number = int(sheet["sheet"])
        targets = sheet["targets"]
        batch_id = f"{prefix}-{sheet_number:02}"
        output_dir = root / "tmp" / "texture_audit" / batch_id
        output_dir.mkdir(parents=True, exist_ok=True)
        target_ids = [target["resource_id"] for target in targets]
        request_arguments = {
            "target_resource_ids": target_ids,
            "transparent_background": False,
            "manifest_path": str(root / "tmp" / "texture_rework" / "effective_manifest.json"),
            "uniform_style": arguments.uniform_style or uniform_style_for(len(targets)),
            "ocr_threshold": 0.50,
            "cell_border": True,
            "quality": "medium",
            "ocr_required": True,
            "style": "MC style",
            "model": "gpt-image-2",
            "approved_palette_variant_groups": sheet["approved_palette_variant_groups"],
            "mode": "image",
            "direct_sheet": True,
            "prompts": [target["description"] for target in targets],
            "output_dir": str(output_dir),
            "texture_size": 32,
            "template_mode": sheet["template_mode"],
            "columns": 5,
            "gap": 4,
            "background": "#16191f",
            "border": True,
        }
        request = {
            "jsonrpc": "2.0",
            "id": 15_700 + sheet_number,
            "method": "tools/call",
            "params": {"name": "generate_grid", "arguments": request_arguments},
        }
        write_json(output_dir / "mcp_request.json", request)
        print(f"[{datetime.now().isoformat(timespec='seconds')}] submitting {batch_id}", flush=True)
        response = rpc_call(f"{bridge}/mcp", request, arguments.timeout_seconds)
        write_json(output_dir / "mcp_generation_response.json", response)
        payload = extract_tool_payload(response)
        run_log.append(
            {
                "batch_id": batch_id,
                "sheet": sheet_number,
                "status": payload.get("status"),
                "accepted": payload.get("accepted"),
                "output_dir": str(output_dir),
                "time": datetime.now().isoformat(timespec="seconds"),
            }
        )
        print(
            f"[{datetime.now().isoformat(timespec='seconds')}] {batch_id}: "
            f"{payload.get('status')} accepted={payload.get('accepted')}",
            flush=True,
        )
        if payload.get("status") not in {"accepted", "review_required"}:
            raise RuntimeError(f"{batch_id} failed: {json.dumps(payload, ensure_ascii=False)}")
        time.sleep(1.0)

    output = root / "tmp" / "texture_audit" / f"{prefix}-run.json"
    write_json(output, {"wave": str(wave_path), "run": run_log})
    print(f"Completed {len(run_log)} sheets. Run log: {output}", flush=True)
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as exception:  # noqa: BLE001
        print(f"ERROR: {exception}", file=sys.stderr, flush=True)
        raise

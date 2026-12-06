#!/usr/bin/env python3
"""Record automatically accepted wave resources in the source-controlled ledger."""
from __future__ import annotations

import argparse
import json
from datetime import date
from pathlib import Path


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--wave-dir", type=Path, required=True)
    parser.add_argument("--batch-id", required=True)
    args = parser.parse_args()
    root = args.root.resolve()
    wave_dir = args.wave_dir if args.wave_dir.is_absolute() else root / args.wave_dir
    resources = json.loads((wave_dir / "auto_accepted_resources.json").read_text(encoding="utf-8"))
    ledger_path = root / "docs/texture-rework/accepted-batches.json"
    ledger = json.loads(ledger_path.read_text(encoding="utf-8"))
    if any(batch.get("batch_id") == args.batch_id for batch in ledger.get("batches", [])):
        raise RuntimeError(f"Batch already exists: {args.batch_id}")
    ledger["batches"].append(
        {
            "batch_id": args.batch_id,
            "accepted_on": date.today().isoformat(),
            "acceptance_note": (
                "Wave-level automatic acceptance after source/cell OCR, transparency, dimensions, "
                "approved template-duplicate, consumer, protected-path and visual review."
            ),
            "wave_summary": str((wave_dir / "wave_summary.json").relative_to(root)).replace("\\", "/"),
            "resources": resources,
        }
    )
    ledger_path.write_text(json.dumps(ledger, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"Recorded {len(resources)} resources as {args.batch_id}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

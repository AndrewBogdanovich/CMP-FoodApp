"""Print catalog health JSON for the Agent SDK / CLI."""

from __future__ import annotations

import json
import sys
from pathlib import Path

from openpyxl import load_workbook

from .xlsx_io import load_archive, load_products


def main(argv: list[str] | None = None) -> int:
    args = argv if argv is not None else sys.argv[1:]
    path = Path(args[0] if args else "").expanduser()
    if not str(path):
        root = Path(__file__).resolve().parents[3]
        path = root / "external_resources" / "products.xlsx"

    products = load_products(path)
    archive = load_archive(path)
    meta: dict[str, str] = {}
    if path.is_file():
        wb = load_workbook(path, read_only=True, data_only=True)
        if "meta" in wb.sheetnames:
            rows = wb["meta"].iter_rows(values_only=True)
            next(rows, None)
            for row in rows:
                if row and row[0]:
                    meta[str(row[0])] = "" if row[1] is None else str(row[1])

    payload = {
        "xlsx": str(path),
        "exists": path.is_file(),
        "product_count": len(products),
        "archive_count": len(archive),
        "missing_nutrition": sum(1 for p in products if not p.get("kcal")),
        "missing_barcode": sum(1 for p in products if not p.get("barcode")),
        "missing_brand": sum(1 for p in products if not p.get("brand")),
        "meta": meta,
    }
    print(json.dumps(payload, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

"""Read/write products.xlsx."""

from __future__ import annotations

from pathlib import Path
from typing import Any

from openpyxl import Workbook, load_workbook
from openpyxl.cell.cell import ILLEGAL_CHARACTERS_RE

from .schema import ARCHIVE_EXTRA_COLUMNS, PRODUCT_COLUMNS


def _clean_cell(value: Any) -> str:
    if value is None:
        return ""
    text = value if isinstance(value, str) else str(value)
    return ILLEGAL_CHARACTERS_RE.sub("", text)


def _row_to_dict(header: list[str], values: tuple[Any, ...]) -> dict[str, str]:
    out: dict[str, str] = {column: "" for column in PRODUCT_COLUMNS}
    for idx, name in enumerate(header):
        key = (name or "").strip()
        if not key or idx >= len(values):
            continue
        value = values[idx]
        if value is None:
            continue
        out[key] = str(value).strip() if not isinstance(value, str) else value.strip()
    return out


def load_products(path: Path) -> list[dict[str, str]]:
    if not path.is_file():
        return []
    wb = load_workbook(path, read_only=True, data_only=True)
    if "products" not in wb.sheetnames:
        ws = wb[wb.sheetnames[0]]
    else:
        ws = wb["products"]
    rows = ws.iter_rows(values_only=True)
    try:
        header = [str(c).strip() if c is not None else "" for c in next(rows)]
    except StopIteration:
        return []
    products: list[dict[str, str]] = []
    for values in rows:
        if values is None or all(v is None or str(v).strip() == "" for v in values):
            continue
        row = _row_to_dict(header, values)
        if not row.get("source_key") and not row.get("name"):
            continue
        products.append(row)
    return products


def load_meta(path: Path) -> dict[str, str]:
    if not path.is_file():
        return {}
    wb = load_workbook(path, read_only=True, data_only=True)
    if "meta" not in wb.sheetnames:
        return {}
    rows = wb["meta"].iter_rows(values_only=True)
    next(rows, None)
    meta: dict[str, str] = {}
    for row in rows:
        if row and row[0]:
            meta[str(row[0])] = "" if row[1] is None else str(row[1])
    return meta


def load_archive(path: Path) -> list[dict[str, str]]:
    if not path.is_file():
        return []
    wb = load_workbook(path, read_only=True, data_only=True)
    if "archive" not in wb.sheetnames:
        return []
    ws = wb["archive"]
    rows = ws.iter_rows(values_only=True)
    try:
        header = [str(c).strip() if c is not None else "" for c in next(rows)]
    except StopIteration:
        return []
    archive: list[dict[str, str]] = []
    for values in rows:
        if values is None or all(v is None or str(v).strip() == "" for v in values):
            continue
        row = _row_to_dict(header, values)
        for extra in ARCHIVE_EXTRA_COLUMNS:
            if extra in header:
                idx = header.index(extra)
                if idx < len(values) and values[idx] is not None:
                    row[extra] = str(values[idx]).strip()
        archive.append(row)
    return archive


def save_workbook(
    path: Path,
    products: list[dict[str, str]],
    archive: list[dict[str, str]] | None = None,
    meta: dict[str, str] | None = None,
) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    wb = Workbook()
    ws = wb.active
    ws.title = "products"
    ws.append(PRODUCT_COLUMNS)
    for product in products:
        ws.append([_clean_cell(product.get(column, "")) for column in PRODUCT_COLUMNS])

    arch = wb.create_sheet("archive")
    arch_cols = PRODUCT_COLUMNS + ARCHIVE_EXTRA_COLUMNS
    arch.append(arch_cols)
    for row in archive or []:
        arch.append([_clean_cell(row.get(column, "")) for column in arch_cols])

    meta_ws = wb.create_sheet("meta")
    meta_ws.append(["key", "value"])
    payload = {
        "schema_version": "1",
        "primary_source": "edostavka",
        "ttl_days": "60",
        **(meta or {}),
    }
    for key, value in payload.items():
        meta_ws.append([_clean_cell(key), _clean_cell(value)])

    wb.save(path)

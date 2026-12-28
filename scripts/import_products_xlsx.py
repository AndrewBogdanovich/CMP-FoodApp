#!/usr/bin/env python3
"""Import external_resources/products.xlsx into the JSON catalog seed.

Source of truth: external_resources/products.xlsx
Workflow: edit/replace the xlsx → run this script → rebuild the app.

Mapped columns: name, category, source_key?, brand?, kcal?, protein_g?,
fat_g?, carbs_g?, net_weight_g?, volume_ml?, price_byn?, pack_text?, image_url?.
All other columns are ignored.

Usage:
  python3 scripts/import_products_xlsx.py \\
    --input external_resources/products.xlsx \\
    --output core/data/src/commonMain/composeResources/files/products_catalog_seed.json
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from datetime import date
from pathlib import Path

try:
    import openpyxl
except ImportError:
    print("Missing dependency: pip install openpyxl", file=sys.stderr)
    sys.exit(1)

WHITESPACE = re.compile(r"\s+")
VERSION_RE = re.compile(r'const val VERSION: String = "([^"]+)"')

OPTIONAL_COLUMNS = (
    "brand",
    "kcal",
    "protein_g",
    "fat_g",
    "carbs_g",
    "net_weight_g",
    "volume_ml",
    "price_byn",
    "pack_text",
    "image_url",
)

JSON_RELATIVE = Path(
    "core/data/src/commonMain/composeResources/files/products_catalog_seed.json"
)
SEED_RELATIVE = Path(
    "core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductsCatalogSeed.kt"
)


def normalize(value: str) -> str:
    return WHITESPACE.sub(" ", value.strip())


def optional_str(value: object) -> str | None:
    if value is None:
        return None
    text = normalize(str(value))
    return text or None


def source_key(category: str, name: str, explicit: str | None) -> str:
    if explicit:
        return normalize(explicit)
    return f"{normalize(category)}|{normalize(name)}"


def load_products(path: Path) -> list[dict]:
    wb = openpyxl.load_workbook(path, read_only=True, data_only=True)
    ws = wb[wb.sheetnames[0]]
    rows = ws.iter_rows(values_only=True)
    header = [str(c).strip().lower() if c is not None else "" for c in next(rows)]
    col = {name: idx for idx, name in enumerate(header)}
    for required in ("name", "category"):
        if required not in col:
            raise SystemExit(f"Missing required column {required!r} in header {header!r}")

    by_key: dict[str, dict] = {}
    for row in rows:
        if not row or all(c is None or str(c).strip() == "" for c in row):
            continue

        def cell(key: str) -> object:
            idx = col.get(key)
            if idx is None or idx >= len(row):
                return None
            return row[idx]

        name = normalize(str(cell("name") or ""))
        category = normalize(str(cell("category") or ""))
        if not name or not category:
            print(f"Skipping row with blank name/category: {row!r}", file=sys.stderr)
            continue
        explicit = cell("source_key")
        explicit_key = normalize(str(explicit)) if explicit not in (None, "") else None
        key = source_key(category, name, explicit_key)
        if key in by_key:
            print(f"Duplicate source_key (last wins): {key}", file=sys.stderr)

        product = {
            "sourceKey": key,
            "name": name,
            "category": category,
            "brand": optional_str(cell("brand")),
            "kcal": optional_str(cell("kcal")),
            "proteinG": optional_str(cell("protein_g")),
            "fatG": optional_str(cell("fat_g")),
            "carbsG": optional_str(cell("carbs_g")),
            "netWeightG": optional_str(cell("net_weight_g")),
            "volumeMl": optional_str(cell("volume_ml")),
            "priceByn": optional_str(cell("price_byn")),
            "packText": optional_str(cell("pack_text")),
            "imageUrl": optional_str(cell("image_url")),
        }
        by_key[key] = product
    return list(by_key.values())


def kotlin_string(value: str) -> str:
    return json.dumps(value, ensure_ascii=False)


def emit_json(version: str, products: list[dict]) -> str:
    return (
        json.dumps(
            {"version": version, "products": products},
            ensure_ascii=False,
            indent=2,
        )
        + "\n"
    )


def emit_kotlin_reader(version: str) -> str:
    return (
        "package com.pp.food.app.data.product\n"
        "\n"
        "import foodapp.core.data.generated.resources.Res\n"
        "import kotlinx.serialization.Serializable\n"
        "import kotlinx.serialization.json.Json\n"
        "\n"
        "/**\n"
        " * Catalog version marker. Product rows live in\n"
        " * composeResources/files/products_catalog_seed.json, published by\n"
        " * scripts/import_products_xlsx.py.\n"
        " */\n"
        "internal object ProductsCatalogSeed {\n"
        f"    const val VERSION: String = {kotlin_string(version)}\n"
        "\n"
        "    suspend fun catalog(): SeedProductCatalog {\n"
        '        val payload = Res.readBytes("files/products_catalog_seed.json").decodeToString()\n'
        "        val catalog = json.decodeFromString<SeedProductCatalog>(payload)\n"
        "        require(catalog.version == VERSION) {\n"
        '            "JSON catalog version ${catalog.version} does not match $VERSION"\n'
        "        }\n"
        "        require(catalog.products.isNotEmpty()) {\n"
        '            "JSON catalog has no products"\n'
        "        }\n"
        "        return catalog\n"
        "    }\n"
        "\n"
        "    private val json = Json { ignoreUnknownKeys = true }\n"
        "}\n"
        "\n"
        "@Serializable\n"
        "internal data class SeedProductCatalog(\n"
        "    val version: String,\n"
        "    val products: List<SeedProduct>,\n"
        ")\n"
        "\n"
        "@Serializable\n"
        "internal data class SeedProduct(\n"
        "    val sourceKey: String,\n"
        "    val name: String,\n"
        "    val category: String,\n"
        "    val brand: String? = null,\n"
        "    val kcal: String? = null,\n"
        "    val proteinG: String? = null,\n"
        "    val fatG: String? = null,\n"
        "    val carbsG: String? = null,\n"
        "    val netWeightG: String? = null,\n"
        "    val volumeMl: String? = null,\n"
        "    val priceByn: String? = null,\n"
        "    val packText: String? = null,\n"
        "    val imageUrl: String? = null,\n"
        ")\n"
    )


def read_kotlin_version(path: Path) -> str | None:
    if not path.is_file():
        return None
    match = VERSION_RE.search(path.read_text(encoding="utf-8"))
    return match.group(1) if match else None


def write_kotlin_version(path: Path, version: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    if path.is_file():
        text = path.read_text(encoding="utf-8")
        if "PAYLOAD" not in text and VERSION_RE.search(text):
            updated = VERSION_RE.sub(
                f"const val VERSION: String = {kotlin_string(version)}",
                text,
            )
            path.write_text(updated, encoding="utf-8")
            return
    path.write_text(emit_kotlin_reader(version), encoding="utf-8")


def read_json_catalog(path: Path) -> tuple[str | None, list[dict]]:
    if not path.is_file():
        return None, []
    payload = json.loads(path.read_text(encoding="utf-8"))
    version = payload.get("version")
    if isinstance(version, str) and not version.strip():
        version = None
    return version, list(payload.get("products") or [])


def canonical_products(products: list[dict]) -> str:
    ordered = sorted(products, key=lambda product: product.get("sourceKey", ""))
    return json.dumps(ordered, ensure_ascii=False, sort_keys=True)


def next_catalog_version(current: str | None, today: date | None = None) -> str:
    today = today or date.today()
    prefix = today.isoformat()
    if current and current.startswith(prefix + "."):
        suffix = current[len(prefix) + 1 :]
        number = int(suffix) if suffix.isdigit() else 0
        return f"{prefix}.{number + 1}"
    return f"{prefix}.1"


def resolve_outputs(output: Path, repo_root: Path) -> tuple[Path, Path]:
    if output.suffix == ".kt":
        return repo_root / JSON_RELATIVE, output
    if output.suffix == ".json":
        return output, repo_root / SEED_RELATIVE
    raise SystemExit(f"Unsupported output path: {output}")


def publish_catalog(
    *,
    xlsx_path: Path,
    seed_path: Path,
    json_path: Path,
    today: date | None = None,
    version: str | None = None,
) -> dict[str, object]:
    products = load_products(xlsx_path)
    if not products:
        raise SystemExit(f"No products parsed from {xlsx_path}")

    json_version, current_products = read_json_catalog(json_path)
    kotlin_version = read_kotlin_version(seed_path)
    current_version = json_version or kotlin_version
    rows_match = canonical_products(products) == canonical_products(current_products)
    both_exist = json_path.is_file() and seed_path.is_file()
    kotlin_has_payload = seed_path.is_file() and "PAYLOAD" in seed_path.read_text(encoding="utf-8")

    if version is None and rows_match and both_exist and not kotlin_has_payload:
        resolved_version = current_version or next_catalog_version(None, today)
        if kotlin_version != resolved_version:
            write_kotlin_version(seed_path, resolved_version)
        changed = False
    else:
        resolved_version = version or next_catalog_version(current_version, today)
        json_path.parent.mkdir(parents=True, exist_ok=True)
        json_path.write_text(emit_json(resolved_version, products), encoding="utf-8")
        write_kotlin_version(seed_path, resolved_version)
        changed = True

    return {
        "ok": True,
        "changed": changed,
        "version": resolved_version,
        "previous_version": current_version,
        "product_count": len(products),
        "seed": str(json_path),
        "xlsx": str(xlsx_path),
    }


def main() -> None:
    repo_root = Path(__file__).resolve().parents[1]
    parser = argparse.ArgumentParser(
        description=(
            "Convert products.xlsx into products_catalog_seed.json for offline SQLDelight seeding. "
            "Replace external_resources/products.xlsx and re-run to refresh the catalog. "
            "Imports name/category/source_key plus optional brand/KBJU/pack/price/image_url fields."
        ),
    )
    parser.add_argument(
        "--input",
        type=Path,
        default=Path("external_resources/products.xlsx"),
        help="Path to products.xlsx (source of truth)",
    )
    parser.add_argument(
        "--output",
        type=Path,
        default=JSON_RELATIVE,
        help="Output JSON catalog file. A ProductsCatalogSeed.kt path still updates VERSION.",
    )
    parser.add_argument(
        "--version",
        type=str,
        default=None,
        help="Seed VERSION string (default: keep or bump YYYY-MM-DD.N)",
    )
    args = parser.parse_args()

    if not args.input.is_file():
        raise SystemExit(f"Input not found: {args.input}")

    json_path, seed_path = resolve_outputs(args.output, repo_root)
    result = publish_catalog(
        xlsx_path=args.input,
        seed_path=seed_path,
        json_path=json_path,
        version=args.version,
    )
    print(
        f"Wrote {result['product_count']} products → {json_path} "
        f"(VERSION={result['version']}, changed={result['changed']})"
    )


if __name__ == "__main__":
    main()

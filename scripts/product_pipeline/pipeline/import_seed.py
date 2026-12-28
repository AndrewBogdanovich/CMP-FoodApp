"""Publish products.xlsx into the app catalog seed.

The app database is SQLDelight. ProductCatalogSeeder reloads it on the next
launch when ProductsCatalogSeed.VERSION changes. This stage writes the JSON
catalog and updates that VERSION marker.
"""

from __future__ import annotations

import importlib.util
from datetime import date
from pathlib import Path

SEED_RELATIVE = Path(
    "core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductsCatalogSeed.kt"
)
JSON_RELATIVE = Path(
    "core/data/src/commonMain/composeResources/files/products_catalog_seed.json"
)

_IMPORTER = None


def _import_script():
    global _IMPORTER
    if _IMPORTER is not None:
        return _IMPORTER
    path = Path(__file__).resolve().parents[2] / "import_products_xlsx.py"
    spec = importlib.util.spec_from_file_location("import_products_xlsx", path)
    if spec is None or spec.loader is None:
        raise RuntimeError(f"Cannot load {path}")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    _IMPORTER = module
    return module


def _canonical(products: list[dict]) -> str:
    return _import_script().canonical_products(products)


def read_seed(path: Path) -> tuple[str | None, list[dict]]:
    return _import_script().read_json_catalog(path)


def next_version(current: str | None, today: date | None = None) -> str:
    return _import_script().next_catalog_version(current, today)


def publish_seed(
    *,
    xlsx_path: Path,
    seed_path: Path,
    repo_root: Path,
    today: date | None = None,
    json_path: Path | None = None,
) -> dict[str, object]:
    importer = _import_script()
    return importer.publish_catalog(
        xlsx_path=xlsx_path,
        seed_path=seed_path,
        json_path=json_path or (repo_root / JSON_RELATIVE),
        today=today,
    )

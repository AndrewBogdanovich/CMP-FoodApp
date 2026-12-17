"""Publish products.xlsx into the app catalog seed.

The app database is SQLDelight. ProductCatalogSeeder reloads it on the next
launch when ProductsCatalogSeed.VERSION changes. This stage writes that seed.
"""

from __future__ import annotations

import importlib.util
import json
import re
from datetime import date
from pathlib import Path

VERSION_RE = re.compile(r'const val VERSION: String = "([^"]+)"')
SEED_RELATIVE = Path(
    "core/data/src/commonMain/kotlin/com/pp/food/app/data/product/ProductsCatalogSeed.kt"
)


def _import_script(repo_root: Path):
    path = repo_root / "scripts" / "import_products_xlsx.py"
    spec = importlib.util.spec_from_file_location("import_products_xlsx", path)
    if spec is None or spec.loader is None:
        raise RuntimeError(f"Cannot load {path}")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def _canonical(products: list[dict]) -> str:
    ordered = sorted(products, key=lambda product: product.get("sourceKey", ""))
    return json.dumps(ordered, ensure_ascii=False, sort_keys=True)


def read_seed(path: Path) -> tuple[str | None, list[dict]]:
    if not path.is_file():
        return None, []
    text = path.read_text(encoding="utf-8")
    match = VERSION_RE.search(text)
    version = match.group(1) if match else None
    start = text.find('{"version"')
    end = text.rfind('"""')
    if start < 0 or end <= start:
        return version, []
    payload = json.loads(text[start:end].strip())
    return version, list(payload.get("products") or [])


def next_version(current: str | None, today: date | None = None) -> str:
    today = today or date.today()
    prefix = today.isoformat()
    if current and current.startswith(prefix + "."):
        suffix = current[len(prefix) + 1 :]
        number = int(suffix) if suffix.isdigit() else 0
        return f"{prefix}.{number + 1}"
    return f"{prefix}.1"


def publish_seed(
    *,
    xlsx_path: Path,
    seed_path: Path,
    repo_root: Path,
    today: date | None = None,
) -> dict[str, object]:
    importer = _import_script(repo_root)
    products = importer.load_products(xlsx_path)
    if not products:
        raise SystemExit(f"No products parsed from {xlsx_path}")

    current_version, current_products = read_seed(seed_path)
    changed = _canonical(products) != _canonical(current_products)
    version = next_version(current_version, today) if changed else (current_version or next_version(None, today))
    if changed or not seed_path.is_file():
        seed_path.parent.mkdir(parents=True, exist_ok=True)
        seed_path.write_text(importer.emit_kotlin(version, products), encoding="utf-8")

    return {
        "ok": True,
        "changed": changed,
        "version": version,
        "previous_version": current_version,
        "product_count": len(products),
        "seed": str(seed_path),
        "xlsx": str(xlsx_path),
    }

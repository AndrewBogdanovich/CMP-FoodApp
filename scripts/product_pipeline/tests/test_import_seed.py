import json
import sys
import tempfile
import unittest
from datetime import date
from pathlib import Path

from openpyxl import Workbook

PIPELINE_ROOT = Path(__file__).resolve().parents[1]
if str(PIPELINE_ROOT) not in sys.path:
    sys.path.insert(0, str(PIPELINE_ROOT))

from pipeline.import_seed import (  # noqa: E402
    JSON_RELATIVE,
    SEED_RELATIVE,
    _canonical,
    next_version,
    publish_seed,
    read_seed,
)

PRODUCT_A = {
    "sourceKey": "dairy|Milk",
    "name": "Milk",
    "category": "dairy",
    "brand": None,
    "kcal": None,
    "proteinG": None,
    "fatG": None,
    "carbsG": None,
    "netWeightG": None,
    "volumeMl": None,
    "priceByn": None,
    "packText": None,
    "imageUrl": None,
}
PRODUCT_B = {
    **PRODUCT_A,
    "sourceKey": "bakery|Bread",
    "name": "Bread",
    "category": "bakery",
}


def _write_xlsx(path: Path, products: list[dict]) -> None:
    workbook = Workbook()
    sheet = workbook.active
    sheet.append(
        [
            "name",
            "category",
            "source_key",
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
        ]
    )
    for product in products:
        sheet.append(
            [
                product["name"],
                product["category"],
                product["sourceKey"],
                product["brand"],
                product["kcal"],
                product["proteinG"],
                product["fatG"],
                product["carbsG"],
                product["netWeightG"],
                product["volumeMl"],
                product["priceByn"],
                product["packText"],
                product["imageUrl"],
            ]
        )
    path.parent.mkdir(parents=True, exist_ok=True)
    workbook.save(path)


def _write_json(path: Path, version: str, products: list[dict]) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(
        json.dumps({"version": version, "products": products}, ensure_ascii=False, indent=2)
        + "\n",
        encoding="utf-8",
    )


def _write_kotlin_version(path: Path, version: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(
        "package com.pp.food.app.data.product\n\n"
        "internal object ProductsCatalogSeed {\n"
        f'    const val VERSION: String = "{version}"\n'
        "}\n",
        encoding="utf-8",
    )


class ImportSeedTest(unittest.TestCase):
    def test_next_version_increments_same_day(self) -> None:
        today = date(2026, 12, 9)
        self.assertEqual(next_version("2026-12-09.3", today), "2026-12-09.4")

    def test_next_version_starts_a_new_day(self) -> None:
        self.assertEqual(next_version("2026-12-09.3", date(2026, 12, 10)), "2026-12-10.1")
        self.assertEqual(next_version(None, date(2026, 12, 9)), "2026-12-09.1")

    def test_canonical_ignores_order(self) -> None:
        left = [{"sourceKey": "b", "name": "B"}, {"sourceKey": "a", "name": "A"}]
        right = [{"name": "A", "sourceKey": "a"}, {"name": "B", "sourceKey": "b"}]
        self.assertEqual(_canonical(left), _canonical(right))

    def test_read_seed_reads_json_catalog(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            json_path = Path(tmp) / "products_catalog_seed.json"
            _write_json(json_path, "2026-12-09.4", [PRODUCT_A])
            version, products = read_seed(json_path)
            self.assertEqual(version, "2026-12-09.4")
            self.assertEqual(_canonical(products), _canonical([PRODUCT_A]))

    def test_unchanged_products_keep_json_and_version(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            repo_root = Path(tmp)
            xlsx_path = repo_root / "products.xlsx"
            json_path = repo_root / JSON_RELATIVE
            seed_path = repo_root / SEED_RELATIVE
            _write_xlsx(xlsx_path, [PRODUCT_A])
            _write_json(json_path, "2026-12-09.4", [PRODUCT_A])
            _write_kotlin_version(seed_path, "2026-12-09.4")
            before_json = json_path.read_text(encoding="utf-8")
            before_kotlin = seed_path.read_text(encoding="utf-8")

            result = publish_seed(
                xlsx_path=xlsx_path,
                seed_path=seed_path,
                repo_root=repo_root,
                today=date(2026, 12, 28),
            )

            self.assertFalse(result["changed"])
            self.assertEqual(result["version"], "2026-12-09.4")
            self.assertEqual(json_path.read_text(encoding="utf-8"), before_json)
            self.assertEqual(seed_path.read_text(encoding="utf-8"), before_kotlin)
            payload = json.loads(json_path.read_text(encoding="utf-8"))
            self.assertEqual(payload["version"], "2026-12-09.4")
            self.assertIn('const val VERSION: String = "2026-12-09.4"', seed_path.read_text(encoding="utf-8"))

    def test_changed_products_bump_version_and_rewrite_json(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            repo_root = Path(tmp)
            xlsx_path = repo_root / "products.xlsx"
            json_path = repo_root / JSON_RELATIVE
            seed_path = repo_root / SEED_RELATIVE
            _write_xlsx(xlsx_path, [PRODUCT_A, PRODUCT_B])
            _write_json(json_path, "2026-12-09.4", [PRODUCT_A])
            _write_kotlin_version(seed_path, "2026-12-09.4")

            result = publish_seed(
                xlsx_path=xlsx_path,
                seed_path=seed_path,
                repo_root=repo_root,
                today=date(2026, 12, 28),
            )

            self.assertTrue(result["changed"])
            self.assertEqual(result["version"], "2026-12-28.1")
            payload = json.loads(json_path.read_text(encoding="utf-8"))
            self.assertEqual(payload["version"], "2026-12-28.1")
            self.assertEqual(_canonical(payload["products"]), _canonical([PRODUCT_A, PRODUCT_B]))
            kotlin = seed_path.read_text(encoding="utf-8")
            self.assertIn('const val VERSION: String = "2026-12-28.1"', kotlin)
            self.assertNotIn("PAYLOAD", kotlin)
            self.assertNotIn("dairy|Milk", kotlin)

    def test_empty_spreadsheet_does_not_replace_json(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            repo_root = Path(tmp)
            xlsx_path = repo_root / "products.xlsx"
            json_path = repo_root / JSON_RELATIVE
            seed_path = repo_root / SEED_RELATIVE
            _write_xlsx(xlsx_path, [])
            _write_json(json_path, "2026-12-09.4", [PRODUCT_A])
            _write_kotlin_version(seed_path, "2026-12-09.4")
            before_json = json_path.read_text(encoding="utf-8")
            before_kotlin = seed_path.read_text(encoding="utf-8")

            with self.assertRaises(SystemExit):
                publish_seed(
                    xlsx_path=xlsx_path,
                    seed_path=seed_path,
                    repo_root=repo_root,
                    today=date(2026, 12, 28),
                )

            self.assertEqual(json_path.read_text(encoding="utf-8"), before_json)
            self.assertEqual(seed_path.read_text(encoding="utf-8"), before_kotlin)

    def test_missing_json_writes_json_and_new_version(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            repo_root = Path(tmp)
            xlsx_path = repo_root / "products.xlsx"
            json_path = repo_root / JSON_RELATIVE
            seed_path = repo_root / SEED_RELATIVE
            _write_xlsx(xlsx_path, [PRODUCT_A])
            _write_kotlin_version(seed_path, "2026-12-09.4")

            result = publish_seed(
                xlsx_path=xlsx_path,
                seed_path=seed_path,
                repo_root=repo_root,
                today=date(2026, 12, 28),
            )

            self.assertTrue(json_path.is_file())
            payload = json.loads(json_path.read_text(encoding="utf-8"))
            self.assertEqual(payload["version"], result["version"])
            self.assertEqual(_canonical(payload["products"]), _canonical([PRODUCT_A]))
            kotlin = seed_path.read_text(encoding="utf-8")
            self.assertIn(f'const val VERSION: String = "{result["version"]}"', kotlin)
            self.assertNotIn("PAYLOAD", kotlin)
            self.assertNotIn("dairy|Milk", kotlin)

    def test_seed_override_does_not_write_products_into_kotlin(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            repo_root = Path(tmp)
            xlsx_path = repo_root / "products.xlsx"
            json_path = repo_root / JSON_RELATIVE
            seed_path = repo_root / "override" / "ProductsCatalogSeed.kt"
            _write_xlsx(xlsx_path, [PRODUCT_A, PRODUCT_B])
            _write_json(json_path, "2026-12-09.4", [PRODUCT_A])
            _write_kotlin_version(seed_path, "2026-12-09.4")

            publish_seed(
                xlsx_path=xlsx_path,
                seed_path=seed_path,
                repo_root=repo_root,
                today=date(2026, 12, 28),
            )

            kotlin = seed_path.read_text(encoding="utf-8")
            self.assertNotIn("PAYLOAD", kotlin)
            self.assertNotIn("dairy|Milk", kotlin)
            self.assertNotIn("bakery|Bread", kotlin)
            payload = json.loads(json_path.read_text(encoding="utf-8"))
            self.assertEqual(_canonical(payload["products"]), _canonical([PRODUCT_A, PRODUCT_B]))


if __name__ == "__main__":
    unittest.main()

"""Canonical XLSX columns for the product catalog."""

from __future__ import annotations

PRODUCT_COLUMNS: list[str] = [
    "source_key",
    "barcode",
    "external_id",
    "source",
    "name",
    "brand",
    "manufacturer",
    "importer",
    "country_of_origin",
    "category",
    "subcategory",
    "category_path",
    "category_id",
    "net_weight_g",
    "volume_ml",
    "unit",
    "pack_text",
    "sold_by_weight",
    "kcal",
    "protein_g",
    "fat_g",
    "carbs_g",
    "sugar_g",
    "fiber_g",
    "salt_g",
    "ingredients_text",
    "allergens",
    "description",
    "storage_conditions",
    "image_url",
    "product_url",
    "price_byn",
    "is_available",
    "created_at",
    "last_seen_at",
    "last_enriched_at",
    "enrichment_status",
    "seen_in_places",
    "manual_override",
    "notes",
]

ARCHIVE_EXTRA_COLUMNS: list[str] = ["archived_at", "archive_reason"]

PROTECTED_FROM_SCRAPE: frozenset[str] = frozenset(
    {
        "created_at",
        "manual_override",
        "notes",
        # last_seen_at / seen_in_places are merge-managed
    }
)

MANUAL_OVERRIDE_FIELDS: frozenset[str] = frozenset(
    {
        "name",
        "brand",
        "manufacturer",
        "category",
        "subcategory",
        "kcal",
        "protein_g",
        "fat_g",
        "carbs_g",
        "sugar_g",
        "fiber_g",
        "salt_g",
        "ingredients_text",
        "allergens",
        "barcode",
    }
)

TTL_DAYS_DEFAULT = 60
SOURCE_EDOSTAVKA = "edostavka"

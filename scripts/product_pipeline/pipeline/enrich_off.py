"""Enrich rows via Open Food Facts (barcode or search)."""

from __future__ import annotations

import time
from typing import Any, Callable

import requests

from .normalize import normalize_text, parse_kcal, utc_now_iso

OFF_PRODUCT = "https://world.openfoodfacts.org/api/v2/product/{code}.json"
OFF_SEARCH = "https://world.openfoodfacts.org/cgi/search.pl"
USER_AGENT = "FoodAppProductPipeline/0.1 (personal-use; local catalog)"

ProgressCb = Callable[[str], None]


def _get(session: requests.Session, url: str, params: dict[str, Any] | None = None) -> dict[str, Any]:
    resp = session.get(url, params=params, timeout=40)
    resp.raise_for_status()
    return resp.json()


def _fill(row: dict[str, str], field: str, value: Any) -> None:
    if normalize_text(row.get(field)):
        return
    text = normalize_text(value)
    if text:
        row[field] = text


def apply_off_product(row: dict[str, str], product: dict[str, Any]) -> bool:
    changed = False
    before = dict(row)
    nutriments = product.get("nutriments") or {}
    _fill(row, "barcode", product.get("code"))
    _fill(row, "brand", product.get("brands"))
    _fill(row, "ingredients_text", product.get("ingredients_text_ru") or product.get("ingredients_text"))
    _fill(row, "allergens", product.get("allergens_tags") or product.get("allergens"))
    _fill(row, "image_url", product.get("image_front_url") or product.get("image_url"))
    _fill(row, "country_of_origin", product.get("countries"))

    kcal = nutriments.get("energy-kcal_100g") or nutriments.get("energy-kcal")
    if kcal is None and nutriments.get("energy_100g"):
        # kJ → kcal rough
        try:
            kcal = float(nutriments["energy_100g"]) / 4.184
        except (TypeError, ValueError):
            kcal = None
    _fill(row, "kcal", kcal)
    _fill(row, "protein_g", nutriments.get("proteins_100g"))
    _fill(row, "fat_g", nutriments.get("fat_100g"))
    _fill(row, "carbs_g", nutriments.get("carbohydrates_100g"))
    _fill(row, "sugar_g", nutriments.get("sugars_100g"))
    _fill(row, "fiber_g", nutriments.get("fiber_100g"))
    _fill(row, "salt_g", nutriments.get("salt_100g"))

    if row != before:
        changed = True
        row["last_enriched_at"] = utc_now_iso()
        status = normalize_text(row.get("enrichment_status")) or "scraped"
        if "off" not in status:
            row["enrichment_status"] = f"{status}+off"
        # Upgrade source_key to ean when barcode appears.
        code = normalize_text(row.get("barcode"))
        if code and not normalize_text(row.get("source_key")).startswith("ean|"):
            row["source_key"] = f"ean|{code}"
    return changed


def enrich_rows(
    rows: list[dict[str, str]],
    *,
    delay_s: float = 0.6,
    use_search: bool = True,
    limit: int | None = None,
    max_consecutive_failures: int = 25,
    progress: ProgressCb | None = None,
) -> dict[str, int]:
    session = requests.Session()
    session.headers.update({"User-Agent": USER_AGENT})
    stats = {
        "barcode_hits": 0,
        "search_hits": 0,
        "misses": 0,
        "changed": 0,
        "aborted_circuit": 0,
    }
    processed = 0
    consecutive_failures = 0

    for row in rows:
        needs = not all(
            normalize_text(row.get(field))
            for field in ("kcal", "protein_g", "fat_g", "carbs_g", "ingredients_text", "brand")
        )
        if not needs:
            continue
        processed += 1
        if limit is not None and processed > limit:
            break

        barcode = normalize_text(row.get("barcode"))
        product = None
        request_failed = False
        if barcode:
            try:
                payload = _get(session, OFF_PRODUCT.format(code=barcode))
                if payload.get("status") == 1:
                    product = payload.get("product") or {}
                    stats["barcode_hits"] += 1
            except Exception as exc:  # noqa: BLE001
                request_failed = True
                if progress:
                    progress(f"OFF barcode error {barcode}: {exc}")

        if product is None and use_search:
            query = " ".join(
                part
                for part in (row.get("brand"), row.get("name"))
                if normalize_text(part)
            )
            if query:
                try:
                    payload = _get(
                        session,
                        OFF_SEARCH,
                        {
                            "search_terms": query,
                            "search_simple": 1,
                            "action": "process",
                            "json": 1,
                            "page_size": 1,
                            "fields": "code,product_name,brands,ingredients_text,ingredients_text_ru,"
                            "nutriments,image_front_url,image_url,allergens,countries",
                        },
                    )
                    products = payload.get("products") or []
                    if products:
                        product = products[0]
                        stats["search_hits"] += 1
                        if not barcode and product.get("code"):
                            row["barcode"] = str(product["code"])
                    request_failed = False
                except Exception as exc:  # noqa: BLE001
                    request_failed = True
                    if progress:
                        progress(f"OFF search error '{query}': {exc}")

        if product:
            consecutive_failures = 0
            if apply_off_product(row, product):
                stats["changed"] += 1
        else:
            stats["misses"] += 1
            if request_failed:
                consecutive_failures += 1
            else:
                consecutive_failures = 0

        # Keep kcal parse consistent if OFF returned energy text somehow.
        if row.get("kcal") and "ккал" in str(row["kcal"]).lower():
            parsed = parse_kcal(row["kcal"])
            if parsed is not None:
                row["kcal"] = str(parsed)

        time.sleep(delay_s)
        if progress and processed % 20 == 0:
            progress(f"OFF enriched {processed} candidates stats={stats}")

        if consecutive_failures >= max_consecutive_failures:
            stats["aborted_circuit"] = 1
            if progress:
                progress(
                    f"OFF circuit breaker: {consecutive_failures} consecutive failures — "
                    "skipping remaining enrichment (retry later with enrich)"
                )
            break

    return stats

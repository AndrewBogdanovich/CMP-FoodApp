"""Heuristic + optional LLM enrichment for brand/manufacturer/category cleanup."""

from __future__ import annotations

import json
import os
import re
from typing import Any, Callable

import requests

from .normalize import guess_brand, normalize_text, utc_now_iso

ProgressCb = Callable[[str], None]

CATEGORY_ALIASES = {
    "молоко": "Молочные продукты",
    "йогурт": "Молочные продукты",
    "кефир": "Молочные продукты",
    "творог": "Молочные продукты",
    "сыр": "Молочные продукты",
    "хлеб": "Хлеб и выпечка",
    "батон": "Хлеб и выпечка",
    "колбаса": "Мясо и колбасы",
    "сосиски": "Мясо и колбасы",
    "курица": "Мясо и птица",
    "рыба": "Рыба и морепродукты",
    "сок": "Напитки",
    "вода": "Напитки",
    "чай": "Чай и кофе",
    "кофе": "Чай и кофе",
    "шоколад": "Сладости",
    "печенье": "Сладости",
    "чипсы": "Снеки",
    "макарон": "Бакалея",
    "крупа": "Бакалея",
    "рис": "Бакалея",
    "масло": "Масла и соусы",
}


def heuristic_enrich(row: dict[str, str]) -> bool:
    changed = False
    name = normalize_text(row.get("name"))
    if not normalize_text(row.get("brand")):
        brand = guess_brand(name, "")
        if brand:
            row["brand"] = brand
            changed = True

    if not normalize_text(row.get("category")):
        lower = name.lower()
        for needle, category in CATEGORY_ALIASES.items():
            if needle in lower:
                row["category"] = category
                changed = True
                break

    # Split "Brand — Product" / "Brand. Product"
    if name and not normalize_text(row.get("brand")):
        for sep in (" — ", " - ", ". "):
            if sep in name:
                left, right = name.split(sep, 1)
                if 1 < len(left) <= 40 and right:
                    row["brand"] = left.strip()
                    changed = True
                    break

    if changed:
        status = normalize_text(row.get("enrichment_status")) or "scraped"
        if "heuristic" not in status:
            row["enrichment_status"] = f"{status}+heuristic"
        row["last_enriched_at"] = utc_now_iso()
    return changed


def _openai_compatible_complete(prompt: str) -> dict[str, Any] | None:
    base = os.environ.get("PRODUCT_PIPELINE_LLM_BASE_URL", "").rstrip("/")
    api_key = os.environ.get("PRODUCT_PIPELINE_LLM_API_KEY", "")
    model = os.environ.get("PRODUCT_PIPELINE_LLM_MODEL", "gpt-4o-mini")
    if not base or not api_key:
        return None
    resp = requests.post(
        f"{base}/chat/completions",
        headers={
            "Authorization": f"Bearer {api_key}",
            "Content-Type": "application/json",
        },
        json={
            "model": model,
            "temperature": 0,
            "response_format": {"type": "json_object"},
            "messages": [
                {
                    "role": "system",
                    "content": (
                        "Extract grocery product metadata as JSON with keys: "
                        "brand, manufacturer, category, subcategory. "
                        "Use empty string when unknown. Reply JSON only."
                    ),
                },
                {"role": "user", "content": prompt},
            ],
        },
        timeout=60,
    )
    resp.raise_for_status()
    content = resp.json()["choices"][0]["message"]["content"]
    return json.loads(content)


def llm_enrich_row(row: dict[str, str]) -> bool:
    needs = any(not normalize_text(row.get(field)) for field in ("brand", "manufacturer", "category"))
    if not needs:
        return False
    prompt = (
        f"name={row.get('name')}\n"
        f"brand={row.get('brand')}\n"
        f"manufacturer={row.get('manufacturer')}\n"
        f"category_path={row.get('category_path')}\n"
        f"description={row.get('description')}\n"
    )
    data = _openai_compatible_complete(prompt)
    if not data:
        return False
    changed = False
    for field in ("brand", "manufacturer", "category", "subcategory"):
        value = normalize_text(data.get(field))
        if value and not normalize_text(row.get(field)):
            row[field] = value
            changed = True
    if changed:
        status = normalize_text(row.get("enrichment_status")) or "scraped"
        if "llm" not in status:
            row["enrichment_status"] = f"{status}+llm"
        row["last_enriched_at"] = utc_now_iso()
    return changed


def enrich_rows(
    rows: list[dict[str, str]],
    *,
    use_llm: bool = False,
    limit: int | None = None,
    progress: ProgressCb | None = None,
) -> dict[str, int]:
    stats = {"heuristic": 0, "llm": 0}
    count = 0
    for row in rows:
        count += 1
        if limit is not None and count > limit:
            break
        if heuristic_enrich(row):
            stats["heuristic"] += 1
        if use_llm and llm_enrich_row(row):
            stats["llm"] += 1
        if progress and count % 100 == 0:
            progress(f"LLM/heuristic processed {count} stats={stats}")
    return stats


def parse_bool_env(name: str, default: bool = False) -> bool:
    raw = os.environ.get(name)
    if raw is None:
        return default
    return raw.strip().lower() in {"1", "true", "yes", "y", "on"}

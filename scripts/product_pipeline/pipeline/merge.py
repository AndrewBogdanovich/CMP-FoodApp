"""Merge scraped rows into the catalog with override protection."""

from __future__ import annotations

from .non_food import non_food_reason
from .normalize import normalize_text, utc_now_iso
from .schema import MANUAL_OVERRIDE_FIELDS


def _merge_places(existing: str, incoming: str) -> str:
    places = set()
    for blob in (existing, incoming):
        for part in (blob or "").split("|"):
            part = part.strip()
            if part:
                places.add(part)
    return "|".join(sorted(places))


def _is_manual(row: dict[str, str]) -> bool:
    return normalize_text(row.get("manual_override")).lower() in {"1", "true", "yes", "y"}


def merge_rows(
    existing_rows: list[dict[str, str]],
    incoming_rows: list[dict[str, str]],
) -> tuple[list[dict[str, str]], dict[str, int]]:
    by_key: dict[str, dict[str, str]] = {}
    for row in existing_rows:
        key = normalize_text(row.get("source_key"))
        if key:
            by_key[key] = dict(row)

    stats = {"inserted": 0, "updated": 0, "skipped_blank": 0, "skipped_non_food": 0}

    for incoming in incoming_rows:
        key = normalize_text(incoming.get("source_key"))
        if not key:
            stats["skipped_blank"] += 1
            continue
        if non_food_reason(incoming):
            stats["skipped_non_food"] += 1
            continue
        current = by_key.get(key)
        if current is None:
            # Prefer barcode key remapping: if same external_id exists under edostavka|id, upgrade.
            external_id = normalize_text(incoming.get("external_id"))
            legacy_key = f"edostavka|{external_id}" if external_id else ""
            if legacy_key and legacy_key in by_key and key.startswith("ean|"):
                current = by_key.pop(legacy_key)
                current["source_key"] = key
            else:
                by_key[key] = dict(incoming)
                stats["inserted"] += 1
                continue

        manual = _is_manual(current)
        merged = dict(current)
        for field, value in incoming.items():
            if field in {"created_at", "notes", "manual_override"}:
                continue
            if field == "last_seen_at":
                merged[field] = value or merged.get(field, "")
                continue
            if field == "seen_in_places":
                merged[field] = _merge_places(merged.get(field, ""), value)
                continue
            if manual and field in MANUAL_OVERRIDE_FIELDS and normalize_text(current.get(field)):
                continue
            if normalize_text(value):
                # Fill empties always; overwrite non-manual scrape fields.
                if not normalize_text(merged.get(field)) or not manual:
                    merged[field] = value
        if not normalize_text(merged.get("created_at")):
            merged["created_at"] = incoming.get("created_at") or utc_now_iso()
        by_key[key] = merged
        stats["updated"] += 1

    products = sorted(by_key.values(), key=lambda r: (r.get("category", ""), r.get("name", ""), r.get("source_key", "")))
    return products, stats

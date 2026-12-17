"""Rules for rows that are not food for eating.

Ready meals («Еда от Шефа»), the whole «Детские товары» root, household
chemicals, and napkins are dropped.
"""

from __future__ import annotations

from .normalize import normalize_text, utc_now_iso

READY_MEAL_CATEGORIES = frozenset({"еда от шефа"})
CHILD_CATEGORIES = frozenset({"детские товары"})
CHILD_NON_FOOD_SUBCATEGORIES = frozenset(
    {
        "детская гигиена",
        "игрушки для детей",
    }
)
PATH_NEEDLES = ("бытовая химия", "хозтовар", "салфет")
NAME_NEEDLES = ("салфет", "подгуз", "стиральн")


def non_food_reason(row: dict[str, str]) -> str | None:
    category = normalize_text(row.get("category")).lower()
    subcategory = normalize_text(row.get("subcategory")).lower()
    path = normalize_text(row.get("category_path")).lower()
    name = normalize_text(row.get("name")).lower()
    blob = " > ".join(part for part in (category, subcategory, path) if part)

    if category in READY_MEAL_CATEGORIES or path.startswith("еда от шефа"):
        return "ready_meal"
    if category in CHILD_CATEGORIES or path.startswith("детские товары"):
        return "child_category"
    if subcategory in CHILD_NON_FOOD_SUBCATEGORIES:
        return "child_non_food"
    if any(needle in blob for needle in PATH_NEEDLES):
        return "household"
    if any(needle in name for needle in NAME_NEEDLES):
        return "non_food_name"
    return None


def partition_non_food(
    products: list[dict[str, str]],
    archive: list[dict[str, str]],
    *,
    sample_limit: int = 8,
) -> tuple[list[dict[str, str]], list[dict[str, str]], dict[str, object]]:
    kept: list[dict[str, str]] = []
    dropped: list[dict[str, str]] = []
    by_reason: dict[str, int] = {}
    samples: list[dict[str, str]] = []
    stamp = utc_now_iso()

    for row in products:
        reason = non_food_reason(row)
        if reason is None:
            kept.append(row)
            continue
        by_reason[reason] = by_reason.get(reason, 0) + 1
        if len(samples) < sample_limit:
            samples.append(
                {
                    "name": row.get("name", ""),
                    "category": row.get("category", ""),
                    "subcategory": row.get("subcategory", ""),
                    "reason": reason,
                    "source_key": row.get("source_key", ""),
                }
            )
        archived = dict(row)
        archived["archived_at"] = stamp
        archived["archive_reason"] = reason
        dropped.append(archived)

    report: dict[str, object] = {
        "removed": len(dropped),
        "remaining": len(kept),
        "by_reason": by_reason,
        "samples": samples,
    }
    return kept, archive + dropped, report

"""Discover products from e-dostavka category listings + product cards."""

from __future__ import annotations

import json
from pathlib import Path
from typing import Any, Callable

from .client import EdostavkaClient
from .non_food import non_food_reason
from .normalize import (
    filter_roots,
    normalize_text,
    product_to_row,
    utc_now_iso,
)


ProgressCb = Callable[[str], None]


def _log(cb: ProgressCb | None, message: str) -> None:
    if cb:
        cb(message)
    else:
        print(message)


def load_json(path: Path) -> dict[str, Any]:
    return json.loads(path.read_text(encoding="utf-8"))


def discover_products(
    client: EdostavkaClient,
    *,
    categories_config: Path,
    place_id: str = "default",
    category_mode: str = "food",
    max_categories: int | None = None,
    max_products: int | None = None,
    fetch_details: bool = True,
    raw_dir: Path | None = None,
    progress: ProgressCb | None = None,
) -> list[dict[str, str]]:
    client.ensure_session()
    roots = client.fetch_categories()
    cfg = load_json(categories_config)
    include = set(cfg.get("include_root_ids") or []) if category_mode == "food" else None
    exclude = set(cfg.get("exclude_root_ids") or [])
    selected_roots = filter_roots(roots, include, exclude)
    # Crawl top-level (or selected) categories — they already aggregate child assortment.
    category_jobs: list[tuple[int, str]] = []
    for root in selected_roots:
        cid = int(root.get("categoryListId") or 0)
        name = normalize_text(root.get("categoryListName"))
        if cid:
            category_jobs.append((cid, name))
    if max_categories is not None:
        category_jobs = category_jobs[:max_categories]

    _log(
        progress,
        f"buildId={client.build_id} roots={len(selected_roots)} "
        f"crawl_categories={len(category_jobs)} place={place_id}",
    )

    by_external: dict[str, dict[str, Any]] = {}
    now = utc_now_iso()

    for index, (category_id, path) in enumerate(category_jobs, start=1):
        page = 1
        page_amount = 1
        while page <= page_amount:
            listing = client.fetch_category_page(category_id, page)
            page_amount = int(listing.get("pageAmount") or 1)
            products = listing.get("products") or []
            _log(
                progress,
                f"[{index}/{len(category_jobs)}] cat={category_id} page={page}/{page_amount} "
                f"items={len(products)} path={path}",
            )
            for product in products:
                external_id = str(product.get("productId") or "")
                if not external_id:
                    continue
                # Keep richest listing payload; breadcrumb often empty on listing.
                if external_id not in by_external:
                    enriched = dict(product)
                    if not enriched.get("breadCrumbs"):
                        enriched["breadCrumbs"] = [
                            {
                                "categoryListId": category_id,
                                "categoryListName": path,
                                "categories": [],
                            }
                        ]
                    by_external[external_id] = enriched
                if max_products is not None and len(by_external) >= max_products:
                    break
            if max_products is not None and len(by_external) >= max_products:
                break
            page += 1
        if max_products is not None and len(by_external) >= max_products:
            break

    _log(progress, f"unique listing products={len(by_external)}")

    rows: list[dict[str, str]] = []
    skipped_non_food = 0
    for i, (external_id, listing_product) in enumerate(by_external.items(), start=1):
        product = listing_product
        if fetch_details:
            try:
                product = client.fetch_product(int(external_id))
            except Exception as exc:  # noqa: BLE001 — continue sync on single-card failures
                _log(progress, f"detail failed id={external_id}: {exc}")
        if raw_dir is not None:
            raw_dir.mkdir(parents=True, exist_ok=True)
            (raw_dir / f"{external_id}.json").write_text(
                json.dumps(product, ensure_ascii=False),
                encoding="utf-8",
            )
        row = product_to_row(product, place_id=place_id, now=now)
        if non_food_reason(row):
            skipped_non_food += 1
        else:
            rows.append(row)
        if i % 25 == 0 or i == len(by_external):
            _log(progress, f"normalized {i}/{len(by_external)} kept={len(rows)} skipped_non_food={skipped_non_food}")

    return rows

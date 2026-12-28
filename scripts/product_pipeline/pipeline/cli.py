"""CLI entrypoints for the product catalog pipeline."""

from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path

from .client import EdostavkaClient
from .discover import discover_products
from .enrich_llm import enrich_rows as enrich_llm_rows
from .enrich_off import enrich_rows as enrich_off_rows
from .import_seed import SEED_RELATIVE, publish_seed
from .merge import merge_rows
from .non_food import partition_non_food
from .normalize import utc_now_iso
from .prune import prune_stale
from .schema import TTL_DAYS_DEFAULT
from .xlsx_io import load_archive, load_meta, load_products, save_workbook

ROOT = Path(__file__).resolve().parents[1]
REPO_ROOT = ROOT.parents[1]
DEFAULT_XLSX = REPO_ROOT / "external_resources" / "products.xlsx"
DEFAULT_CATEGORIES = ROOT / "config" / "categories_food.json"
DEFAULT_PLACES = ROOT / "config" / "places_by.json"
DEFAULT_RAW = ROOT / "raw"


def _progress(message: str) -> None:
    print(message, flush=True)


def cmd_sync(args: argparse.Namespace) -> int:
    xlsx_path = Path(args.xlsx)
    places_cfg = json.loads(Path(args.places).read_text(encoding="utf-8"))
    places = places_cfg.get("places") or [{"id": "default"}]
    if args.place:
        places = [p for p in places if p.get("id") == args.place]
        if not places:
            raise SystemExit(f"Unknown place id: {args.place}")
    if args.places_limit is not None:
        places = places[: args.places_limit]

    existing = load_products(xlsx_path)
    archive = load_archive(xlsx_path)
    client = EdostavkaClient(delay_s=args.delay)

    all_incoming: list[dict[str, str]] = []
    # v1: SSR session has no per-address warehouse switch yet.
    # We still iterate configured places so seen_in_places accumulates ids,
    # but only the first place performs network discovery unless --force-all-places.
    discovered_once = False
    cached_rows: list[dict[str, str]] = []

    for place in places:
        place_id = place.get("id") or "default"
        _progress(f"=== place {place_id} ({place.get('city', '')}) ===")
        if discovered_once and not args.force_all_places:
            tagged = []
            for row in cached_rows:
                copy = dict(row)
                copy["seen_in_places"] = place_id
                tagged.append(copy)
            all_incoming.extend(tagged)
            _progress(
                "reused default assortment (address-session adapter not wired; "
                "pass --force-all-places only if an address adapter is added)"
            )
            continue

        rows = discover_products(
            client,
            categories_config=Path(args.categories),
            place_id=place_id,
            category_mode=args.category_mode,
            max_categories=args.max_categories,
            max_products=args.max_products,
            fetch_details=not args.listing_only,
            raw_dir=Path(args.raw_dir) if args.save_raw else None,
            progress=_progress,
        )
        cached_rows = rows
        discovered_once = True
        all_incoming.extend(rows)

    products, merge_stats = merge_rows(existing, all_incoming)
    _progress(f"merge: {merge_stats}")

    if not args.skip_off:
        off_stats = enrich_off_rows(
            products,
            delay_s=args.off_delay,
            use_search=not args.off_barcode_only,
            limit=args.enrich_limit,
            progress=_progress,
        )
        _progress(f"openfoodfacts: {off_stats}")

    llm_stats = enrich_llm_rows(
        products,
        use_llm=args.use_llm,
        limit=args.enrich_limit,
        progress=_progress,
    )
    _progress(f"heuristic/llm: {llm_stats}")

    products, archive, removed = prune_stale(products, archive, ttl_days=args.ttl_days)
    _progress(f"prune removed={removed} remaining={len(products)} archive={len(archive)}")

    save_workbook(
        xlsx_path,
        products,
        archive,
        meta={
            "last_sync_at": utc_now_iso(),
            "last_sync_places": "|".join(p.get("id", "") for p in places),
            "row_count": str(len(products)),
        },
    )
    _progress(f"wrote {xlsx_path}")
    return 0


def cmd_enrich(args: argparse.Namespace) -> int:
    xlsx_path = Path(args.xlsx)
    products = load_products(xlsx_path)
    archive = load_archive(xlsx_path)
    if not args.skip_off:
        stats = enrich_off_rows(
            products,
            delay_s=args.off_delay,
            use_search=not args.off_barcode_only,
            limit=args.enrich_limit,
            progress=_progress,
        )
        _progress(f"openfoodfacts: {stats}")
    llm_stats = enrich_llm_rows(
        products,
        use_llm=args.use_llm,
        limit=args.enrich_limit,
        progress=_progress,
    )
    _progress(f"heuristic/llm: {llm_stats}")
    save_workbook(xlsx_path, products, archive, meta={"last_enriched_at": utc_now_iso()})
    _progress(f"wrote {xlsx_path}")
    return 0


def cmd_prune(args: argparse.Namespace) -> int:
    xlsx_path = Path(args.xlsx)
    products = load_products(xlsx_path)
    archive = load_archive(xlsx_path)
    products, archive, removed = prune_stale(products, archive, ttl_days=args.ttl_days)
    save_workbook(xlsx_path, products, archive, meta={"last_prune_at": utc_now_iso()})
    _progress(f"removed={removed} remaining={len(products)} -> {xlsx_path}")
    return 0


def cmd_drop_nonfood(args: argparse.Namespace) -> int:
    xlsx_path = Path(args.xlsx)
    products = load_products(xlsx_path)
    archive = load_archive(xlsx_path)
    kept, archive, report = partition_non_food(
        products,
        archive,
        sample_limit=args.sample_limit,
    )
    applied = bool(args.apply)
    if applied:
        meta = load_meta(xlsx_path)
        meta["last_drop_non_food_at"] = utc_now_iso()
        meta["last_drop_non_food_removed"] = str(report["removed"])
        save_workbook(xlsx_path, kept, archive, meta=meta)
    payload = {
        "ok": True,
        "applied": applied,
        "xlsx": str(xlsx_path),
        **report,
    }
    print(json.dumps(payload, ensure_ascii=False))
    return 0


def cmd_import_seed(args: argparse.Namespace) -> int:
    xlsx_path = Path(args.xlsx)
    seed_path = Path(args.seed) if args.seed else REPO_ROOT / SEED_RELATIVE
    payload = publish_seed(xlsx_path=xlsx_path, seed_path=seed_path, repo_root=REPO_ROOT)
    print(json.dumps(payload, ensure_ascii=False))
    return 0


def cmd_status(args: argparse.Namespace) -> int:
    from .status import main as status_main

    return status_main([str(Path(args.xlsx))])


def cmd_init_xlsx(args: argparse.Namespace) -> int:
    path = Path(args.xlsx)
    if path.exists() and not args.force:
        raise SystemExit(f"Refusing to overwrite existing file: {path} (pass --force)")
    save_workbook(path, [], [], meta={"initialized_at": utc_now_iso()})
    _progress(f"initialized {path}")
    return 0


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        prog="product_pipeline",
        description="Personal-use e-dostavka → products.xlsx catalog pipeline",
    )
    sub = parser.add_subparsers(dest="command", required=True)

    sync = sub.add_parser("sync", help="Discover + merge + enrich + prune")
    sync.add_argument("--xlsx", default=str(DEFAULT_XLSX))
    sync.add_argument("--categories", default=str(DEFAULT_CATEGORIES))
    sync.add_argument("--places", default=str(DEFAULT_PLACES))
    sync.add_argument("--place", default=None, help="Run a single place id")
    sync.add_argument("--places-limit", type=int, default=None)
    sync.add_argument("--force-all-places", action="store_true")
    sync.add_argument("--category-mode", choices=["food", "all"], default="food")
    sync.add_argument("--max-categories", type=int, default=None)
    sync.add_argument("--max-products", type=int, default=None)
    sync.add_argument("--listing-only", action="store_true")
    sync.add_argument("--delay", type=float, default=0.35)
    sync.add_argument("--save-raw", action="store_true")
    sync.add_argument("--raw-dir", default=str(DEFAULT_RAW))
    sync.add_argument("--skip-off", action="store_true")
    sync.add_argument("--off-barcode-only", action="store_true")
    sync.add_argument("--off-delay", type=float, default=0.6)
    sync.add_argument("--use-llm", action="store_true")
    sync.add_argument("--enrich-limit", type=int, default=None)
    sync.add_argument("--ttl-days", type=int, default=TTL_DAYS_DEFAULT)
    sync.set_defaults(func=cmd_sync)

    enrich = sub.add_parser("enrich", help="Enrich existing xlsx only")
    enrich.add_argument("--xlsx", default=str(DEFAULT_XLSX))
    enrich.add_argument("--skip-off", action="store_true")
    enrich.add_argument("--off-barcode-only", action="store_true")
    enrich.add_argument("--off-delay", type=float, default=0.6)
    enrich.add_argument("--use-llm", action="store_true")
    enrich.add_argument("--enrich-limit", type=int, default=None)
    enrich.set_defaults(func=cmd_enrich)

    prune = sub.add_parser("prune", help="Archive stale rows")
    prune.add_argument("--xlsx", default=str(DEFAULT_XLSX))
    prune.add_argument("--ttl-days", type=int, default=TTL_DAYS_DEFAULT)
    prune.set_defaults(func=cmd_prune)

    drop = sub.add_parser(
        "drop-nonfood",
        help="Archive ready meals, the whole children's-goods root, household chemicals, and napkins",
    )
    drop.add_argument("--xlsx", default=str(DEFAULT_XLSX))
    drop.add_argument(
        "--apply",
        action="store_true",
        help="Write the archive. Without this flag the command only reports matches.",
    )
    drop.add_argument("--sample-limit", type=int, default=8)
    drop.set_defaults(func=cmd_drop_nonfood)

    init = sub.add_parser("init-xlsx", help="Create empty products.xlsx schema")
    init.add_argument("--xlsx", default=str(DEFAULT_XLSX))
    init.add_argument("--force", action="store_true")
    init.set_defaults(func=cmd_init_xlsx)

    publish = sub.add_parser(
        "import-seed",
        help="Write products.xlsx into products_catalog_seed.json so the app database reloads",
    )
    publish.add_argument("--xlsx", default=str(DEFAULT_XLSX))
    publish.add_argument(
        "--seed",
        default=None,
        help="Override the ProductsCatalogSeed.kt VERSION path. Product rows still go to the JSON catalog.",
    )
    publish.set_defaults(func=cmd_import_seed)

    status = sub.add_parser("status", help="Print catalog health JSON")
    status.add_argument("--xlsx", default=str(DEFAULT_XLSX))
    status.set_defaults(func=cmd_status)

    return parser


def main(argv: list[str] | None = None) -> int:
    parser = build_parser()
    args = parser.parse_args(argv)
    return args.func(args)


if __name__ == "__main__":
    sys.exit(main())

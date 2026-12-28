# Product catalog pipeline — algorithm

Personal-use only. Source of truth for the Food App catalog: `external_resources/products.xlsx`.

## Decisions

| Decision | Choice |
|----------|--------|
| Primary source | e-dostavka.by (Евроопт delivery) |
| Coverage | 6 oblast centers (Минск, Брест, Витебск, Гродно, Гомель, Могилёв); v1 SSR collect once |
| Stable id | `ean\|{barcode}` else `edostavka\|{productId}` |
| Runtime | Python CLI core + Agent SDK orchestrator |
| Enrichment | Open Food Facts + heuristics + optional LLM |
| Stale TTL | 60 days without `last_seen_at` → archive sheet |

## Stages

1. **CONFIG** — load places, food category roots, TTL, xlsx path.
2. **SESSION** — hit `edostavka.by/` to obtain cookies + Next.js `buildId`.
3. **DISCOVER**
   - `GET /_next/data/{buildId}/categories.json`
   - filter food roots → leaf categories
   - paginate `category/{id}.json?id=&page=`
   - for each unique `productId`, fetch `product/{id}.json`
4. **NORMALIZE** — flatten to schema columns (brand, manufacturer, КБЖУ, pack, urls…).
5. **MERGE** — upsert by `source_key`; never clobber `manual_override=1` fields; union `seen_in_places`. Incoming rows that are not food for eating are skipped.
6. **ENRICH**
   - Open Food Facts by barcode, else name/brand search (fill blanks only)
   - heuristics for brand/category
   - optional OpenAI-compatible LLM (`PRODUCT_PIPELINE_LLM_*`)
7. **PRUNE** — move rows with `last_seen_at` older than 60 days to `archive`.
8. **DROP NON-FOOD** — `drop-nonfood` moves ready meals («Еда от Шефа»), the whole «Детские товары» root, household chemicals, napkins, diapers, and laundry products to `archive`. Without `--apply` it only prints a JSON preview. Sync will not insert these rows again. «Еда от Шефа» (4974) and «Детские товары» (5045) are not crawled.
9. **EXPORT** — write `products.xlsx`.
10. **APP DATABASE** — `import-seed` writes `products_catalog_seed.json` from the spreadsheet and updates `ProductsCatalogSeed.VERSION`. `ProductCatalogSeeder` reloads SQLDelight on the next app launch when `VERSION` changes. The command leaves the JSON file and version untouched when the product rows already match.

## Address / multi-place note

Private `/api/v2/*` endpoints return 403 without full browser auth. SSR `_next/data` works and returns a default assortment. Places config is ready; when an address-session adapter exists, `--force-all-places` can re-crawl per warehouse. Until then, place iteration tags `seen_in_places` without re-downloading.

## Rate limits

Default delays: ~0.35s e-dostavka, ~0.6s Open Food Facts. Be polite; this is personal use.

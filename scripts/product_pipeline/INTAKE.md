## Intake Brief: product-catalog-pipeline

### Problem
Нужна накапливаемая база продуктов, реально доступных к покупке в Евроопте (через e-dostavka), с КБЖУ/брендом/категориями для фильтрации в Food App.

### Goals
- Собирать и дополнять `external_resources/products.xlsx`
- Стабильный id: barcode → иначе e-dostavka productId
- Timestamps + prune после 60 дней без синка
- Enrichment: карточка магазина → Open Food Facts → heuristics/LLM
- CLI + Agent SDK оркестратор

### Non-goals (v1)
- Публичный API / коммерческий реселл данных
- Полноценный per-warehouse crawl (adapter later)
- Автоматический импорт в app seed без ручного `import_products_xlsx.py`
- Парсинг Яндекс Еды как primary

### User stories
- As a developer, I want to periodically sync assortment, so that the app catalog stays current.
- As a developer, I want rich columns, so that mapping into domain models is straightforward.

### Happy path
1. Запуск `python3 run.py sync` (или агент `runPipeline`)
2. Merge в xlsx + enrichment
3. Prune stale
4. Опционально `import_products_xlsx.py`

### Edge cases / errors
- JS challenge / 403 → curl cookie jar + `hg-security`
- Missing barcode → OFF search by name/brand (best-effort)
- `manual_override=1` fields not overwritten

### Data & persistence
- SoT: `external_resources/products.xlsx` (sheets: products, archive, meta)
- Raw optional: `scripts/product_pipeline/raw/*.json`

### Open questions
- Address-session adapter for true multi-city assortment diffs
- Extending app `Product` domain beyond name/category when ready

### Suggested /speckit-specify prompt
Specify feature `product-catalog-pipeline`: offline authoring pipeline that syncs e-dostavka grocery products into `external_resources/products.xlsx` with barcode-first keys, nutrition enrichment via Open Food Facts, 60-day prune, and Agent SDK orchestration; app seed import remains the existing Python script; personal use only.

# Product catalog pipeline

Collects grocery products from **e-dostavka.by** into `external_resources/products.xlsx`, enriches gaps, and archives stale SKUs.

## Setup

```bash
cd scripts/product_pipeline
python3 -m pip install -r requirements.txt
```

## Commands

Smoke test (few categories / products):

```bash
python3 -m pipeline.cli sync \
  --max-categories 2 \
  --max-products 15 \
  --places-limit 1 \
  --skip-off
```

Full food sync (long-running):

```bash
python3 -m pipeline.cli sync --use-llm
```

Enrich / prune only:

```bash
python3 -m pipeline.cli enrich --use-llm
python3 -m pipeline.cli prune --ttl-days 60
python3 -m pipeline.cli drop-nonfood
python3 -m pipeline.cli drop-nonfood --apply
python3 -m pipeline.cli import-seed
```

Push into the app JSON catalog after the spreadsheet looks good:

```bash
python3 -m pipeline.cli import-seed
python3 scripts/import_products_xlsx.py
```

Both commands write `core/data/src/commonMain/composeResources/files/products_catalog_seed.json` and update `ProductsCatalogSeed.VERSION`. They leave the file and version unchanged when the product rows already match.

## Optional LLM

```bash
export PRODUCT_PIPELINE_LLM_BASE_URL="https://api.openai.com/v1"
export PRODUCT_PIPELINE_LLM_API_KEY="..."
export PRODUCT_PIPELINE_LLM_MODEL="gpt-4o-mini"
python3 -m pipeline.cli sync --use-llm
```

## Agent orchestrator

Sibling Agent SDK project (outside this Gradle monorepo):  
`../product-catalog-pipeline` — wraps these CLI commands as tools.

See `ALGORITHM.md` for the full stage list.

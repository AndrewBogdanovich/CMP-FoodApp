# Research: Product Catalog JSON Seed

## 1. Where the published catalog lives

**Decision**: Publish the product catalog as one JSON file at `core/data/src/commonMain/composeResources/files/products_catalog_seed.json`. `ProductsCatalogSeed` reads that file. The generated Kotlin source no longer contains the product list.

**Rationale**: The user asked for a `.json` file that publishing updates and the seed class reads. The current payload is already JSON; it is only wrapped in a Kotlin raw string. Moving that payload into a file removes the multi-megabyte source line that breaks editor analysis. `:core:data` already owns `ProductCatalogSeeder`, so the file stays in that module.

**Alternatives considered**:
- Keep JSON inside `ProductsCatalogSeed.kt` and split the string across short lines — rejected: the catalog would still live in source, and publishing would still rewrite Kotlin.
- Put the JSON only under `external_resources/` — rejected: the app build would not ship it.
- Duplicate the file as Android assets and an iOS bundle copy — rejected: two packaging paths, and the iOS app currently embeds a static `ComposeApp` framework with no extra resource copy phase.

## 2. How Android and iOS load the file

**Decision**: Enable Compose Multiplatform resources on `:core:data` and read the file with `Res.readBytes("files/products_catalog_seed.json")`. Add `compose.components.resources` only. Do not add Compose UI, screens, or `:core:ui` to `:core:data`.

**Rationale**: The project already uses Compose Multiplatform 1.11.1 and `embedAndSignAppleFrameworkForXcode`. Compose resources package `composeResources/files` into the Android app and into the iOS framework/app bundle, including library modules. `Res.readBytes` is the documented way to load a raw file from common code. `:core:data` today has no resource reader.

**Alternatives considered**:
- `expect`/`actual` file IO — rejected: still needs separate Android asset and iOS bundle packaging.
- Read the JSON in `:composeApp` and pass bytes into the seeder — rejected: catalog loading would leave `:core:data`, and Koin wiring would grow for no product change.
- Add a new file library — rejected: constitution stack change, unnecessary.

## 3. Catalog version check without reading the whole file

**Decision**: Keep a small generated `ProductsCatalogSeed.VERSION` in Kotlin. The JSON file also stores `version`. Publishing writes both. The seeder still compares `meta.products_catalog_version` to `VERSION` and reads the JSON only when the version changed. If the JSON `version` does not match `VERSION`, seeding fails.

**Rationale**: Today a normal launch compares one string and does not decode ~7k products. Reading a 3 MB file on every launch would be a regression. The JSON remains the product payload; the Kotlin constant is only the cheap version marker.

**Alternatives considered**:
- Store the version only in JSON — rejected: every launch would parse the full catalog.
- Store the version only in Kotlin — rejected: the published JSON would not be self-describing.

## 4. Publishing workflow

**Decision**: `scripts/import_products_xlsx.py` and `pipeline.cli import-seed` write the JSON file and update `ProductsCatalogSeed.VERSION`. They keep the current rules: spreadsheet is source of truth, version bumps only when product rows change, empty spreadsheet does not replace a good catalog. `import-seed` reads the current catalog from the JSON file, not from a Kotlin string.

**Rationale**: The pipeline already compares canonical product rows and skips a rewrite when nothing changed. Only the output artifact changes.

**Alternatives considered**:
- Hand-edit the JSON as the source of truth — rejected by the spec.
- Pretty-print with one field per line — rejected: the file would grow several times for little gain. UTF-8 JSON with `indent=2` is enough to open and inspect.

## 5. Failure behavior

**Decision**: A missing, empty, or unreadable JSON file, a JSON parse error, or a version mismatch throws into the existing `ProductCatalogSeeder` catch and becomes `ProductRepositoryException.SeedFailed` with the current message «Не удалось загрузить каталог продуктов».

**Rationale**: Spec FR-011 keeps the current catalog-load failure. The seeder already maps any exception in that block to `SeedFailed`.

**Alternatives considered**:
- Fall back to the old embedded string — rejected: that would keep the hardcoded catalog.
- Show a new error screen — rejected: catalog UI is out of scope.

## 6. Recipe seed and tests

**Decision**: Leave `RecipesCatalogSeed` unchanged. Add a small Kotlin parse test for the product JSON shape. Update the Python import-seed tests to read and write the JSON file. Keep Android and iOS launch checks in quickstart.

**Rationale**: Recipe loading is out of scope. The current product seed has no Kotlin unit test because the payload lived in a generated string. A fixture parse test covers the new file contract without loading the full catalog in commonTest resource setup.

**Alternatives considered**:
- Move recipes to JSON in the same change — rejected by the spec.
- No automated test — rejected: publishing and parse rules are easy to get wrong.

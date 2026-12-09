# Contract: Navigation (007 Product Catalog Detail)

## Routes

| Route | Stack | Args | Screen |
|-------|-------|------|--------|
| `catalog` | Catalog tab | — | Existing store home (entry to products) |
| `catalog/products` | Catalog tab | — | `ProductCatalogScreen` |
| `catalog/products/{productId}` | Catalog tab | `Long` | `ProductDetailScreen` |
| `product/{productId}` | Home tab | `Long` | Same `ProductDetailScreen` (from recipe picker) |

Helpers (illustrative): `Routes.PRODUCT_CATALOG`, `Routes.productDetail(id)`, `Routes.catalogProductDetail(id)`.

## Flows

### Standalone catalog

1. Catalog tab → Catalog home → open «Продукты» (or equivalent) → `catalog/products`.
2. Row detail control → `catalog/products/{id}`.
3. Back → list (filter/query preserved in `ProductCatalogStore` via ViewModel scope tied to back stack entry when practical).

### From recipe picker

1. Home → recipe create/edit → product picker sheet visible.
2. Row detail control → navigate `product/{id}` on Home stack (editor remains under detail).
3. Back → editor; picker visibility follows editor state (`showProductPicker` should remain true so sheet still shows).

## Callbacks

- `CatalogHomeScreen`: `onOpenProductCatalog: () -> Unit`
- `ProductCatalogScreen`: `onOpenProduct: (Long) -> Unit`, `onBack`
- `ProductDetailScreen`: `onBack`
- `RecipeEditorScreen` / picker: `onOpenProductDetail: (Long) -> Unit`

## Non-goals

- Deep links / app links in v1
- Opening detail by `source_key` (id only)
- Shared route between tabs via single Activity-wide graph (duplicate composable registration is OK)

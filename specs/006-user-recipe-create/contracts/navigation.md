# Contract: Navigation (User Recipe Create)

**Extends**: `specs/005-design-system-shell/contracts/navigation.md` (Home tab)

## Home tab routes

| Route | Screen | Notes |
|-------|--------|-------|
| `recipes` (start) | HomeScreen | App-bar **add** → create; chips include «Мои» |
| `recipeDetail/{recipeId}` | RecipeDetailScreen | If `isUser`: edit + delete actions |
| `recipeCreate` | RecipeEditorScreen | `recipeId` absent / create mode |
| `recipeEdit/{recipeId}` | RecipeEditorScreen | Prefill; pop on unknown/non-user id |

## Flows

1. **Create**: `recipes` → `recipeCreate` → save success → pop to `recipes` (optionally with «Мои» selected — presentation choice; default: leave filter as user left it, list refreshes via Flow).
2. **Edit**: `recipeDetail` → `recipeEdit/{id}` → save → pop to detail (or pop to list); detail must show updated data.
3. **Delete**: confirm on detail → delete → pop to `recipes`.
4. **Product picker**: modal bottom sheet **on** editor route — not a separate nav destination.
5. **Cancel/back** on editor without save: pop; no persist.

## Non-goals

- Deep links / share URLs for personal recipes in v1
- Moving editor under Catalog or Settings tabs

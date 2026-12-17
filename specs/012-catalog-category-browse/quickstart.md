# Quickstart: Catalog Category Browse

Proves [spec.md](./spec.md) against [contracts/catalog-browse.md](./contracts/catalog-browse.md). Chain marks stay the FOODA-13 behavior; this pass checks that they still appear on the new surfaces.

## Prerequisites

- Repo root
- Android: debug install on a device or emulator
- iOS: `iosApp/iosApp.xcodeproj`, scheme `iosApp`, arm64 simulator
- The reference catalog seeded
- One active delivery address, and a way to clear it

There is no new automated test. Do not treat `ChainOfferMatchTest` as this feature’s gate.

## Browse is the Catalog tab

1. Open **Каталог**.
2. Expect **Продукты** immediately: a search field, a card for every category, no back control, and no row of category chips.
3. Under the cards, expect the same categories. Each has **Все** and one horizontal row of at most 10 products.
4. Open a card, go back, then open **Все** for the same category. Expect the same products, titled with the category name, including products past the tenth when the category has more than 10.

Pass when both entries reach that grid and a category with products is missing from neither the cards nor the sections.

## Search

1. On **Продукты**, type a name that exists. Expect the cards and rows to be replaced by a product grid. A name that exists in two categories can show both.
2. Clear the search. Expect the cards and rows back.
3. Open a category, type a name that exists only in another category. Expect «Ничего не найдено».
4. Type a name from this category, open a product, and go back. Expect the same category search. Go back again and expect the root unchanged.

Pass when root search is cross-category and category search is not.

## Detail, marks, address

1. With an address, open a product from a preview row and from a grid. Expect the existing detail and back on the screen that opened it.
2. Expect Евроопт and Евроопт Супер on a visible preview tile, a visible grid tile, and detail. While a check is unfinished, none of them say «есть».
3. Clear the address. Browse and search still open. Expect no «есть», and a prompt that switches to the **Адрес** tab.
4. On iOS, open a category whose name contains a space or a comma, then a product, then back to the grid and back to **Продукты**. Expect no pop straight off the catalog root.

Pass when steps 1–3 hold on both platforms. Step 4 is the iOS route check.

## Neighbors

1. Open the recipe editor picker. Expect rows without Евроопт or Евроопт Супер.
2. After only browsing **Каталог**, confirm the app did not ask for a store.

Pass when the picker is unchanged and Catalog stores no chosen store.

# Quickstart: Catalog Chain Availability

Proves [spec.md](./spec.md) against [contracts/catalog-navigation.md](./contracts/catalog-navigation.md) and [contracts/chain-availability.md](./contracts/chain-availability.md).

## Prerequisites

- Repo root
- Android: debug install on a device or emulator
- iOS: `iosApp/iosApp.xcodeproj`, scheme `iosApp`, arm64 simulator
- A delivery address in the Minsk area, and a way to activate a second address outside that coverage (or clear the active address)
- The reference catalog already seeded

## Automated

Name-match rules only:

```bash
./gradlew :core:data:testDebugUnitTest
```

Pass when `ChainOfferMatchTest` passes: equal name with `available` true → available; equal name with `available` false → unavailable; no hits → unavailable; failed request → unknown; hits with other names only → unknown; whitespace and case do not change a match.

## List is the Catalog tab

1. Open **Каталог**.
2. Expect the **Продукты** list immediately: search field and category chips, no store cards, no back control.
3. Search and pick a category. Expect the same reference products as before.
4. Open a product and go back. Expect the same search and category.

Pass when step 2 happens in one tab action and no store list can be found.

## Marks follow the address

1. With no active address, open **Каталог**. Expect products, zero «есть» marks, and a prompt that leads to the **Адрес** tab.
2. Activate a Minsk-area address. Return to **Каталог**. Expect Евроопт and Евроопт Супер on a visible row, each «есть», «нет», or «неизвестно». The product names stay visible while marks are still loading, and none say «есть» before the check finishes.
3. Open that product. Expect the same two marks.
4. Change the active address to one outside coverage. Return to the list and to the open detail. Expect marks for the new address, and no mix of the previous address. The set of reference products for the current search does not change.
5. If a check fails, expect the products to remain, the failed chain to say «неизвестно», and a retry that does not blank the list.

Pass when steps 1–4 hold on both platforms. Step 5 when a failure can be produced.

## Neighbors stay put

1. Open the recipe editor picker. Expect rows without Евроопт or Евроопт Супер. Select and clear a product without opening **Каталог**.
2. After only browsing **Каталог**, confirm the app did not ask for a store and ordering flows were not part of this pass.

Pass when the picker is unchanged and Catalog never stores a chosen store.

# Quickstart: Open Catalog Products on iOS

Proves [spec.md](./spec.md) SC-001…SC-004 against the route contract in [contracts/catalog-navigation.md](./contracts/catalog-navigation.md). No new data setup. The local product catalog is already seeded.

## Prerequisites

- Repo root, Apple Silicon, Xcode with an arm64 simulator
- Open `iosApp/iosApp.xcodeproj`, scheme `iosApp`, and Run
- Android non-regression: a debug install on an emulator or device

## iOS

1. Launch the app and open the **Каталог** tab.
2. Tap **Продукты** («Справочник для рецептов»).
3. Expect the **Продукты** list to stay on screen (search field visible). The Catalog home must not remain in front, and the app must not crash.
4. Go back. Expect the Catalog home.
5. Tap **Продукты** again. Expect the same list.
6. Switch to another tab, return to **Каталог**, tap **Продукты** again. Expect the list.
7. If the list is empty or shows «Ничего не найдено», the **Продукты** title and back control are still visible.
8. From the Catalog home, tap one store card (Евроопт or Евроопт Super). Expect that store screen, then back to the Catalog home.

Pass when steps 3, 5, and 6 show the product list, step 4 returns home, and step 8 still opens a store.

## Android

1. Open **Каталог** → **Продукты**. Expect the product list.
2. Open one store card. Expect that store.

Pass when both still open. No Android-only route branch is required.

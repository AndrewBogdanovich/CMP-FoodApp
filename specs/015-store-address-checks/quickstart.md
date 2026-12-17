# Quickstart: Active Delivery Address Check

Proves [contracts/active-delivery-address.md](./contracts/active-delivery-address.md). No selected store is added.

## Automated

From the repository root:

```bash
./gradlew :core:domain:testDebugUnitTest --tests com.pp.food.app.domain.address.ObserveActiveDeliveryAddressTest
```

Expect the test to pass. It collects one flow that emits null, then an address, then null, and the use case yields those three values in order. The fake repository fails if the use case calls any method other than `observeActive()`.

## Device

Android and iOS. Airplane mode on for the last trial. Do not add a store picker. Home is the «Рецепты» tab. Its address line is the use case result.

1. Fresh install. Open «Рецепты». Expect no address line.
2. On «Адрес», save an address the app already accepts. Return to «Рецепты» without killing the app. Expect the same line the address list shows, including «корпус» when the address has one.
3. Make a different saved address active. Return to «Рецепты». Expect the new line.
4. Delete or clear until no address is active. Return to «Рецепты». Expect no address line.
5. Save an address, kill the app, open it again. Expect that same line on «Рецепты».
6. Turn the network off. Open «Рецепты». Expect the current line or the empty state immediately, with no connection wait.

Leaving «Рецепты» disposes that screen. The in-place emission is the unit test, not step 3. Step 3 checks that a new visit sees the new address without a process restart.

## Not in this check

- Choosing Евроопт or Евроопт Супер.
- The «Заказать продукты» button.
- Product detail chain marks.
- Editing the address form rules.

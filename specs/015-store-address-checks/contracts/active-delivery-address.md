# Contract: Active delivery address

The check from [data-model.md](../data-model.md). No HTTP route. No new table.

## Use case

```kotlin
class ObserveActiveDeliveryAddress(
    private val addresses: DeliveryAddressRepository,
) : UseCase {
    operator fun invoke(): Flow<DeliveryAddress?> = addresses.observeActive()
}
```

Package: `com.pp.food.app.domain.address`.

Rules:

- `null` means no active address. The check failed.
- A non-null value is the active `DeliveryAddress`. The caller shows `displayLine()` and does not query the repository again for that line.
- Emissions follow `observeActive()`. The use case does not debounce, cache, or drop null.
- The use case does not call `observeAll`, `count`, `saveAsActive`, `setActive`, or `delete`.
- There is no `suspend operator fun invoke()`. A one-shot read is `invoke().first()` at the call site.
- There is no second use case for a selected store in this feature.

## Binding

In `dataModule`, next to the repository binding:

```kotlin
factory { ObserveActiveDeliveryAddress(get()) }
```

`:core:domain` does not reference Koin. Features that only need this question depend on the use case, not on `DeliveryAddressRepository`.

## Who calls it

| Caller | This feature |
|---|---|
| `HomeStore` | Collects `invoke()` in `observeActiveAddress()`. Replaces the repository dependency. Screen code does not call it |
| `AddressListStore`, `AddressPickerStore` | Unchanged. They edit the address list through the repository |
| `ProductDetailStore` | Unchanged. It reads coordinates for chain marks through the repository |
| Composables | Must not call the use case or the repository |

`HomeStore.State.currentAddressLine` remains `address?.displayLine()`. `hasActiveAddress` remains `address != null`.

## Out of this contract

Issue #13: selected store. Issue #2: the «Заказать продукты» button, stubs, and tab changes. Network. A new address form.

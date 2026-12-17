# Research: Active Delivery Address Check

## 1. What the check returns

**Decision**: `ObserveActiveDeliveryAddress.invoke()` returns `Flow<DeliveryAddress?>` from `DeliveryAddressRepository.observeActive()`, with no mapping and no extra read.

**Rationale**: The repository already emits the active row, or null when none is active. `displayLine()` is already on `DeliveryAddress`. A present value is both the pass and the header data. A second repository call is not needed.

**Alternatives considered**: A use case that returns only `String?` would hide the address from a later screen that needs coordinates. A new repository method would duplicate `observeActive()`. A suspend function beside the flow would be the twin the issue forbids. Call sites that need one value use `invoke().first()`.

## 2. Where the type and the binding live

**Decision**: The class is `com.pp.food.app.domain.address.ObserveActiveDeliveryAddress`, implements the existing `UseCase` marker, and takes `DeliveryAddressRepository` in its constructor. `dataModule` registers `factory { ObserveActiveDeliveryAddress(get()) }`. Domain does not reference Koin.

**Rationale**: Domain stays pure Kotlin. A stateless use case is a factory, matching the issue. `dataModule` already binds `DeliveryAddressRepository` as a `single`, so the factory can take `get()`.

**Alternatives considered**: A `single` would also work and is unnecessary. Putting the class in `:core:data` would make features depend on data to call it. An object with a static method cannot be injected per feature Store.

## 3. Validation and storage

**Decision**: This feature does not validate city, street, or house and does not write. `saveAsActive` already rejects a blank city, street, or house. Unknown or missing active rows stay null from `selectActive()`.

**Rationale**: Re-checking fields on read would disagree with an address the app already treats as active. There is no new key and no network client on this path. `observeActive()` is a SQLDelight flow.

**Alternatives considered**: Filtering the flow when city or street is blank would change the meaning of “active”. Caching the latest address inside the use case would be a second copy. The Store that collects the flow holds the latest line in its own state, which is replaced on the next emission.

## 4. Which Store switches

**Decision**: `HomeStore` / `HomeStoreFactory` take `ObserveActiveDeliveryAddress` instead of `DeliveryAddressRepository`. `observeActiveAddress()` collects `invoke()`. State fields `currentAddressLine` and `hasActiveAddress` stay. `HomeScreen` is unchanged.

**Rationale**: Home is the screen that already asks only “what is the active address?” and shows `displayLine()`. Routing that question through the use case makes the manual check exercise this feature. `factoryOf(::HomeStoreFactory)` keeps working once the use case is in Koin, so `HomeModule` is not edited.

**Alternatives considered**: Leaving Home on the repository would ship a use case with no screen, so the quickstart could not show the answer. Moving `AddressListStore` and `AddressPickerStore` off the repository would block save, list, and delete. Moving `ProductDetailStore` off the repository would mix this check with chain marks: that Store needs latitude and longitude for availability, which is a different question. Both stay on `DeliveryAddressRepository`.

## 5. Same-session updates

**Decision**: The use case does not conflate or debounce. A collector that stays subscribed sees the next emission. The unit test emits null, then an address, then null, on one flow.

**Rationale**: Switching the bottom tab disposes the recipe `NavHost`, so Home cannot stay on screen while the person edits an address. The device check is: change the address, return to Home without killing the process, and see the new line. Restart is a separate trial. The in-place emission is the unit test, not a new always-visible screen.

**Alternatives considered**: A process-wide `stateIn` would keep a copy for every feature and is not required. A debug overlay would be a new screen.

## 6. Selected store

**Decision**: No store type, preference key, or catalog action in this feature.

**Rationale**: Issue #13 owns remembering Евроопт or Евроопт Супер and the still-undecided way to choose one. Catalog browsing does not select a store.

**Alternatives considered**: Keeping the original combined issue would put an unusable store check in this plan. A stub `ObserveSelectedStore` that always returns null would be a fake API for issue #2.

## 7. Test home

**Decision**: Add `commonTest` to `:core:domain` with `kotlin("test")` only. Do not add `kotlinx-coroutines-test`. The test uses `runBlocking` and a fake `DeliveryAddressRepository` whose other methods fail.

**Rationale**: `:core:domain` has no test source set today. Coroutines core, already on `commonMain`, is enough to collect a `MutableStateFlow`. The fake fails if the use case calls `observeAll`, `count`, `saveAsActive`, `setActive`, or `delete`.

**Alternatives considered**: A `:core:data` test would need SQLDelight to prove a one-line wrapper. Skipping the test would leave the pass-through unchecked. A new catalog alias for `coroutines-test` is unused machinery.

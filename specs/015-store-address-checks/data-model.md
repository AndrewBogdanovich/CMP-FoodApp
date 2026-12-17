# Data Model: Active Delivery Address Check

No new type and no new table. The check reads the active delivery address that already exists.

## Active delivery address

The existing `DeliveryAddress` in `core/domain/.../address/DeliveryAddress.kt`.

| Field | Meaning |
|---|---|
| `id` | Existing row id |
| `city`, `street`, `house` | Required when the address was saved. Not checked again by this feature |
| `building` | Optional. Included in `displayLine()` only when non-blank |
| `latitude`, `longitude` | Existing coordinates. This feature does not geocode |
| `isActive` | The repository’s active row is the one this check returns |
| `createdAtEpochMs` | Unchanged |

`displayLine()` stays `"$city, $street, $house"` plus `", корпус $building"` when the building is non-blank. This feature does not change that function.

## Absence

No active row is `null`. A fresh install has no row. Clearing or deleting the active address until none remains is `null`. This feature does not invent an empty address object.

## Transitions

This feature does not add transitions. They stay on `DeliveryAddressRepository`:

| Action | Check result |
|---|---|
| Fresh install | `null` |
| `saveAsActive` / `setActive` | That address |
| Active address deleted and another was not made active | `null` |
| App restart | Whatever `observeActive()` emits after startup |

`saveAsActive` still rejects a blank city, street, or house before a row exists. This check does not repeat that rejection.

## What is not a field

Selected store is not an entity here. Chain availability is not an entity here. The home screen’s `currentAddressLine` is presentation state copied from `displayLine()`, not a stored copy.

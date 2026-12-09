# Quickstart / Manual Test: Picker Search Cursor

## 1. Product picker (P1)

1. Open recipe create/edit → open product picker sheet.
2. Focus Search; type ~20 characters.
3. Move caret mid-string; insert and delete characters.
4. Change a category chip while still focused in Search.
5. Tap outside the field (list/empty area) or Done — keyboard should hide.
6. **Expect**: zero unexpected caret jumps during 2–4; dismiss still works in 5.

## 2. Product catalog (P2)

1. Open full product catalog from the app.
2. Repeat typing + mid-string edit from §1.
3. **Expect**: stable caret (no regression).

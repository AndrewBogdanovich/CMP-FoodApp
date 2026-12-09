# Quickstart: Validate User Recipe Create

Use after `/speckit-implement` for `006-user-recipe-create`.

## Prerequisites

- Product seed available (fixture or real `external_resources/products.xlsx` imported)
- Recipe catalog seeded (004) so culinary categories exist
- Android emulator/device and/or iOS Simulator
- JDK on `PATH` / `/usr/libexec/java_home`

## 1. Create personal recipe

1. Open Home (recipes list)
2. Tap app-bar add
3. Enter title; leave description empty or fill
4. Pick a culinary category from the list
5. Open product sheet → filter category and/or search → select ≥1 product
6. Add ≥1 cooking step
7. Save

**Expect**: Return to list; with «Мои» selected, recipe visible; same recipe under its culinary chip and «Все категории».

## 2. Detail without nutrition requirement

Open the personal recipe.

**Expect**: Title, description (if any), category, products, numbered steps; no requirement to show КБЖУ for this recipe.

## 3. Edit

From detail → edit → change title and steps → save.

**Expect**: Detail shows updates.

## 4. Delete

From detail → delete → confirm.

**Expect**: Back on list; recipe absent from «Мои» / category / all. Cancel confirm leaves recipe intact.

## 5. Validation

Try save with empty title or no products or no steps.

**Expect**: Save blocked; missing parts indicated.

## 6. Product sheet empty / search miss

Search a nonsense string.

**Expect**: Empty state in sheet; form products unchanged.

## 7. Seeder isolation (engineering)

1. Create a personal recipe  
2. Bump/re-run recipe catalog seed and/or product seed (same or new version as appropriate)  
3. Relaunch app  

**Expect**: Personal recipe still present; product list not duplicated for same version; catalog re-seed did not remove the user recipe.

## 8. Platforms

Repeat §1–4 on Android and iOS.

## Mapping to success criteria

| Criterion | Section |
|-----------|---------|
| SC-001 | §1 |
| SC-002 | §1 chips |
| SC-003 | §5 |
| SC-004 | §1 product sheet |
| SC-005 | §3 |
| SC-006 | §4 |
| SC-007 | §7 |
| SC-008 | §8 |
| SC-009 | §2 |

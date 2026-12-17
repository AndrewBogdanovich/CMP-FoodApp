import unittest

from pipeline.non_food import non_food_reason, partition_non_food


def row(category: str, subcategory: str = "", name: str = "Товар", path: str = "") -> dict[str, str]:
    return {
        "category": category,
        "subcategory": subcategory,
        "category_path": path or " > ".join(part for part in (category, subcategory) if part),
        "name": name,
        "source_key": "ean|1",
    }


class NonFoodRulesTest(unittest.TestCase):
    def test_ready_meals_drop(self) -> None:
        self.assertEqual(non_food_reason(row("Еда от Шефа", "Готовые блюда от Шефа")), "ready_meal")

    def test_child_hygiene_and_toys_drop(self) -> None:
        self.assertEqual(
            non_food_reason(row("Детские товары", "Детская гигиена", "Влажные салфетки")),
            "child_category",
        )
        self.assertEqual(
            non_food_reason(row("Детские товары", "Игрушки для детей", "Кубик")),
            "child_category",
        )
        self.assertEqual(
            non_food_reason(row("Прочее", "Детская гигиена", "Влажные салфетки")),
            "child_non_food",
        )

    def test_child_category_drops_including_baby_food(self) -> None:
        self.assertEqual(
            non_food_reason(row("Детские товары", "Консервы, пюре", "Пюре яблочное")),
            "child_category",
        )
        self.assertEqual(
            non_food_reason(row("Детские товары", "Смеси, каши", "Каша молочная")),
            "child_category",
        )
        self.assertIsNone(non_food_reason(row("Молоко, яйца", "Молоко", "Молоко 3.2%")))

    def test_household_and_name_leaks_drop(self) -> None:
        self.assertEqual(non_food_reason(row("Бытовая химия", "Порошки")), "household")
        self.assertEqual(
            non_food_reason(row("Молоко, яйца", "Молоко", "Влажные салфетки Senso")),
            "non_food_name",
        )

    def test_food_lookalikes_stay(self) -> None:
        self.assertIsNone(non_food_reason(row("Кофе, чай", "Другие горячие напитки", "Какао-порошок")))
        self.assertIsNone(non_food_reason(row("Рыба, морепродукты", "Рыба готовая", "Сельдь")))
        self.assertIsNone(
            non_food_reason(row("Масло, консервация, соусы", "Готовые салаты, полуфабрикаты"))
        )

    def test_partition_archives_only_matches(self) -> None:
        products = [
            row("Еда от Шефа", "Готовые блюда от Шефа", "Суп"),
            row("Молоко, яйца", "Молоко", "Молоко"),
        ]
        kept, archive, report = partition_non_food(products, [], sample_limit=5)
        self.assertEqual(len(kept), 1)
        self.assertEqual(len(archive), 1)
        self.assertEqual(archive[0]["archive_reason"], "ready_meal")
        self.assertEqual(report["removed"], 1)
        self.assertEqual(report["remaining"], 1)


if __name__ == "__main__":
    unittest.main()

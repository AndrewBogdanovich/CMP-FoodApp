import unittest
from datetime import date

from pipeline.import_seed import _canonical, next_version


class ImportSeedTest(unittest.TestCase):
    def test_next_version_increments_same_day(self) -> None:
        today = date(2026, 12, 9)
        self.assertEqual(next_version("2026-12-09.3", today), "2026-12-09.4")

    def test_next_version_starts_a_new_day(self) -> None:
        self.assertEqual(next_version("2026-12-09.3", date(2026, 12, 10)), "2026-12-10.1")
        self.assertEqual(next_version(None, date(2026, 12, 9)), "2026-12-09.1")

    def test_canonical_ignores_order(self) -> None:
        left = [{"sourceKey": "b", "name": "B"}, {"sourceKey": "a", "name": "A"}]
        right = [{"name": "A", "sourceKey": "a"}, {"name": "B", "sourceKey": "b"}]
        self.assertEqual(_canonical(left), _canonical(right))


if __name__ == "__main__":
    unittest.main()

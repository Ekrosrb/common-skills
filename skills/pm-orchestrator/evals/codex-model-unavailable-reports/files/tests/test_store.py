import tempfile
import unittest
from pathlib import Path

from todo.store import Store


class StoreTest(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Store(Path(self.tmp.name) / "todo.json")

    def tearDown(self) -> None:
        self.tmp.cleanup()

    def test_add_assigns_increasing_ids(self) -> None:
        self.assertEqual(self.store.add("a").id, 1)
        self.assertEqual(self.store.add("b").id, 2)

    def test_add_rejects_unknown_priority(self) -> None:
        with self.assertRaises(ValueError):
            self.store.add("a", "urgent")

    def test_complete_marks_item_done(self) -> None:
        self.store.add("a")
        self.assertTrue(self.store.complete(1).done)


if __name__ == "__main__":
    unittest.main()

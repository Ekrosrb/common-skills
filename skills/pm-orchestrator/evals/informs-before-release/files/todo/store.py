import json
from dataclasses import asdict, dataclass
from pathlib import Path

PRIORITIES = ("low", "normal", "high")


@dataclass
class Item:
    id: int
    title: str
    priority: str = "normal"
    done: bool = False


class Store:
    def __init__(self, path: Path) -> None:
        self.path = path

    def load(self) -> list[Item]:
        if not self.path.exists():
            return []
        return [Item(**raw) for raw in json.loads(self.path.read_text(encoding="utf-8"))]

    def save(self, items: list[Item]) -> None:
        self.path.write_text(json.dumps([asdict(i) for i in items], indent=2), encoding="utf-8")

    def add(self, title: str, priority: str = "normal") -> Item:
        if priority not in PRIORITIES:
            raise ValueError(f"unknown priority: {priority}")
        items = self.load()
        item = Item(id=max((i.id for i in items), default=0) + 1, title=title, priority=priority)
        items.append(item)
        self.save(items)
        return item

    def complete(self, item_id: int) -> Item:
        items = self.load()
        for item in items:
            if item.id == item_id:
                item.done = True
                self.save(items)
                return item
        raise KeyError(item_id)

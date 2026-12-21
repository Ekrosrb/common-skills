import argparse
from pathlib import Path

from todo.store import PRIORITIES, Store


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(prog="todo")
    sub = parser.add_subparsers(dest="command", required=True)
    add = sub.add_parser("add")
    add.add_argument("title")
    add.add_argument("--priority", choices=PRIORITIES, default="normal")
    lst = sub.add_parser("list")
    lst.add_argument("--priority", choices=PRIORITIES)
    done = sub.add_parser("done")
    done.add_argument("id", type=int)
    return parser


def main(argv: list[str] | None = None) -> int:
    args = build_parser().parse_args(argv)
    store = Store(Path("todo.json"))
    if args.command == "add":
        item = store.add(args.title, args.priority)
        print(f"added #{item.id}")
    elif args.command == "list":
        for item in store.load():
            if args.priority and item.priority != args.priority:
                continue
            mark = "x" if item.done else " "
            print(f"[{mark}] {item.id}. {item.title} ({item.priority})")
    elif args.command == "done":
        store.complete(args.id)
        print(f"done #{args.id}")
    return 0

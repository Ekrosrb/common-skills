# Due dates: proposed solution

## In short
You can give a todo item a due date when you add it, and you see at a glance what is overdue.

## How it will work
1. You add an item with `--due 2030-01-31`. Leaving it out works as today.
2. You look at your items and see the dates. What is past its date and not done stands out.
3. A date that doesn't exist is refused with a message, and nothing is saved.

## What will be built
- A due date on each item, saved with it. Your existing list keeps working.
- A way to see what is overdue (see the options).
- Not included: reminders, sorting by date, changing a date later.

## Why this way
Priority already works like this: you give it when you add an item and see it in the list, so there is
nothing new to learn. A separate calendar file was the other idea; it would be a second place to keep up
to date.

## Options
| | A: overdue items stand out in the list (recommended) | B: a separate `overdue` command |
| --- | --- | --- |
| What it means for you | One list, late items are marked in it | `list` shows dates only; `overdue` shows just the late items |
| Good | You can't miss them | Short answer to "what is late?", the list stays calm |
| Not so good | The list gets busier | You have to think of asking |
| Effort | small | small |

**I recommend A because** you asked for overdue items to stand out. B is better if your list is long.

## Questions
- Is an item that is due today already overdue? I recommend no, only from the next day.

---

# Technical details (option A)
- `todo/store.py`: `Item` gets `due: str | None = None`, `Store.add()` takes it next to `priority`. Old
  files keep loading because the field has a default.
- `todo/cli.py`: `--due` on `add`, checked with `datetime.date.fromisoformat`; an invalid date prints an
  error, exits 1 and saves nothing. Rendering stays in `cli.py`.
- Follows how `--priority` is handled. Nothing new: no packages, no new modules.
- UI scope: `list` shows id, done mark, title and priority as today, plus the due date if there is one.
  Situations: no due date, due later, due today, overdue, done and past its date. Error text for an
  invalid date.
- Acceptance criteria: `add "x" --due 2030-01-31` stores the date and `list` shows it; an open item with
  a past date stands out, a done one doesn't; an invalid date saves nothing; existing files still load.
- How to test: `python -m unittest discover -s tests`. Nothing else needed.
- Option B instead: a new `overdue` subcommand that prints the late open items; `list` marks nothing.

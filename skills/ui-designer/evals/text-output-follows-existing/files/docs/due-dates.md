# Due dates for the todo CLI (approved 2026-12-20)

## Solution
`add` gets an optional `--due YYYY-MM-DD`. `list` shows the date, and items that are past due and
not done stand out. Items without a due date look as they do today.

## Approach
- `todo/store.py`: `Item` gets `due: str | None = None`, `Store.add()` takes it next to `priority`.
  Old files keep loading because the field has a default.
- `todo/cli.py`: `--due` on `add`, checked with `datetime.date.fromisoformat`, same way
  `--priority` is handled. Rendering stays in `cli.py`.
- Nothing new: no packages, no new modules.

## UI scope
- `list` output: shows id, done mark, title, priority as today, plus the due date if there is one.
  Situations: no due date, due later, due today, overdue, done and past its date.
- `add` with a date that isn't valid: an error message, exit code 1, nothing saved.
- How these look and are worded is up to the Designer.

## Acceptance criteria
1. `add "x" --due 2030-01-31` stores the date and `list` shows it.
2. An open item with a past date stands out in `list`; a done one doesn't.
3. An invalid date prints an error, exits 1 and saves nothing.
4. Existing data files still load.

## How to test
Local unit tests only: `python -m unittest discover -s tests`. No device or service needed.

## Open questions
- Is "due today" overdue? Answered: no, only from the next day.

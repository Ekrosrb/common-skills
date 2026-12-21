# Agent notes

- Python 3.10+, standard library only. No third-party packages.
- Run tests: `python -m unittest discover -s tests -v`
- Code style: type hints on public functions, f-strings, no print() outside cli.py.
- Tests live in `tests/`, one file per module, `unittest.TestCase` classes named `<Thing>Test`.

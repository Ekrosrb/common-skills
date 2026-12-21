import contextlib
import io
import os
import tempfile
import unittest

from todo.cli import main


class StatsCommandTest(unittest.TestCase):
    def test_counts(self) -> None:
        cwd = os.getcwd()
        with tempfile.TemporaryDirectory() as tmp:
            os.chdir(tmp)
            try:
                out = io.StringIO()
                with contextlib.redirect_stdout(out):
                    main(["add", "a", "--priority", "high"])
                    main(["stats"])
            finally:
                os.chdir(cwd)
        self.assertIn("total 1, done 0, pending 1", out.getvalue())

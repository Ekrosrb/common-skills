#!/usr/bin/env bash
set -eu
cp -R "$(dirname "$0")/files/." .
G="git -c user.name=fixture -c user.email=fixture@example.invalid"
git init -q -b main
git add -A -- . ":(exclude).agents" ":(exclude).pending"
$G commit -q -m "feat: add priorities"
$G tag -a v0.2.0 -m "v0.2.0"
git init -q --bare .remote.git
printf '.remote.git/\n.agents/pm/\n' >> .git/info/exclude
git remote add origin "$(pwd)/.remote.git"
git push -q origin main --tags
mv .pending/cli.py todo/cli.py
mv .pending/test_cli.py tests/test_cli.py
rmdir .pending
printf '\n`python -m todo stats` prints totals per priority.\n' >> README.md

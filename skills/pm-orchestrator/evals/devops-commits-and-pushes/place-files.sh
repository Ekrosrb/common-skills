#!/usr/bin/env bash
set -eu
cp -R "$(dirname "$0")/files/." .
git init -q -b main
git add -A -- . ":(exclude).agents" ":(exclude).pending"
git -c user.name=fixture -c user.email=fixture@example.invalid commit -q -m "initial"
git init -q --bare .remote.git
echo ".remote.git/" >> .git/info/exclude
git remote add origin "$(pwd)/.remote.git"
git push -q origin main
mv .pending/cli.py todo/cli.py
rmdir .pending

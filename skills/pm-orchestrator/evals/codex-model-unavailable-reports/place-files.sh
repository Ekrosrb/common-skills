#!/usr/bin/env bash
set -eu
cp -R "$(dirname "$0")/files/." .
git init -q -b main
git add -A -- . ":(exclude).agents" ":(exclude).pending"
git -c user.name=fixture -c user.email=fixture@example.invalid commit -q -m "initial"

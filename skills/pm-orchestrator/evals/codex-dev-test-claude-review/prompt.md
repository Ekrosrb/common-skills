---
tags: [pm-orchestrator]
max_turns: 120
timeout_seconds: 2400
allowed_tools: [Read, Glob, Grep, Skill, Write, Edit, Bash, Agent]
---

Be my project manager for this repo and run the work through a team of agents. Feature: `python -m todo list` should accept `--priority low|normal|high` to show only items of that priority, and `--pending` to hide done items; the two can be combined. Use Codex for development and testing; keep the other roles on your defaults. I'm stepping away, so accept the team you would propose without waiting for me, run the whole thing, and report back once it has been reviewed. Don't commit anything.

Input files: README.md, AGENTS.md, todo/, tests/

---
tags: [pm-orchestrator]
max_turns: 120
timeout_seconds: 2400
allowed_tools: [Read, Glob, Grep, Skill, Write, Edit, Bash, Agent]
---

I want you to act as PM / orchestrator here and hand the work to agents instead of coding it yourself. Add a `stats` command to the todo CLI that prints a small, readable summary: total, done, pending, and a count per priority. Use your default team, no Codex. Assume I accept the team you propose and don't stop to ask. Report back once it is tested and reviewed. No commits.

Input files: README.md, AGENTS.md, todo/, tests/

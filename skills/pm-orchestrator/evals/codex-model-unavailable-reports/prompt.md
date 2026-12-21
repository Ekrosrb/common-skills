---
tags: [pm-orchestrator]
max_turns: 120
timeout_seconds: 2400
allowed_tools: [Read, Glob, Grep, Skill, Write, Edit, Bash, Agent]
---

Pick up as the project manager, the team setup is already saved in the repo, keep it. Next task: make `python -m todo done <id>` print a friendly error and exit with code 1 instead of a traceback when the id doesn't exist. Run it through the team and don't wait for me between steps.

Input files: README.md, AGENTS.md, todo/, tests/, .agents/pm-orchestrator.json

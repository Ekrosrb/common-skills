# common-skills

Reusable skills for AI coding agents, kept in one place and installed into any project with
standard tools. Skills follow the [Agent Skills](https://agentskills.io) format
(`skills/<name>/SKILL.md`), so they work with any agent that reads it: Claude Code, Codex,
Cursor, Gemini CLI, GitHub Copilot, OpenCode and others.

## Skills

| Skill | What it does |
| --- | --- |
| [space-init](skills/space-init/SKILL.md) | Session bootstrap. Loads standing rules: terse communication, do only what was asked, dedicated tools over shell commands, mcp-document-service as memory (optional), comment style. Run it at the start of a session or after a context compaction. |
| [service-map](skills/service-map/SKILL.md) | Maps one microservice into mcp-document-service: a short service doc, an index doc per set of related services, and relations between them. Lets agents understand a multi-service system without reading every repo. |
| [pm-orchestrator](skills/pm-orchestrator/SKILL.md) | Turns the session into a project manager for a team of agents: Architect, UI/UX Designer, Developer, Tester, Reviewer, DevOps. The Architect explains the solution in plain words, with the reasons and, where there is a real choice, options. You approve it, then the design, before anything is built. Before testing and shipping it asks you for whatever that needs, on any stack. Claude can run roles on Codex through the `codex` CLI. Doesn't need mcp-document-service. |
| [ui-designer](skills/ui-designer/SKILL.md) | Draws the UI of an already decided solution in [OpenPencil](https://github.com/open-pencil/open-pencil) through its MCP server, reusing the product's existing screens, components and tokens. Keeps the current design apart from proposals and merges a proposal once the feature is finished. Design only, no architecture or code. Used by the Designer role of `pm-orchestrator`, and works on its own. |

`space-init` and `service-map` use [mcp-document-service](https://github.com/Ekrosrb/mcp-document-service) as shared
memory. `service-map` needs it connected as an MCP server; `space-init` works without it
and warns that memory tools are unavailable. Install both. `service-map` reads its session rules from `space-init`, and `space-init` refers
to the docs that `service-map` builds.

`pm-orchestrator` briefs its Designer with `ui-designer`, so install both if your work has a UI. `ui-designer`
needs the OpenPencil desktop app and its MCP server (`npm install -g @open-pencil/mcp`, command
`openpencil-mcp`), with your project folder added in the app under Settings → MCP → MCP folders.

## Install

### npx skills (recommended)

[skills](https://github.com/vercel-labs/skills) CLI. Needs Node.js 22.20+.

```bash
npx skills add Ekrosrb/common-skills
```

Installs into the current project. The main copy goes to `.agents/skills/`, which Codex,
Cursor, Gemini CLI, GitHub Copilot, OpenCode, Amp, Cline and others read. Agents with their
own folder get a symlink, for example `.claude/skills/` for Claude Code.

Options:

- `--list`: show the skills without installing.
- `--skill space-init`: install one skill.
- `-a claude-code -a codex`: only these agents.
- `-g`: install for the user (`~/.agents/skills/`, `~/.claude/skills/`, ...) instead of the project.
- `--copy`: copy instead of symlink.
- `-y`: no prompts.

```bash
npx skills update
```

```bash
npx skills remove space-init service-map
```

### openskills

[openskills](https://github.com/numman-ali/openskills) CLI. Needs Node.js 20.6+.

```bash
npx openskills install Ekrosrb/common-skills --universal
```

```bash
npx openskills sync
```

```bash
npx openskills update
```

```bash
npx openskills remove space-init
```

- `--universal` installs into `.agent/skills/` (singular `.agent`). Without it the skills go
  to `.claude/skills/`. Use `--global` to install into `~/.claude/skills/`.
- `sync` lists the installed skills in `AGENTS.md`, so agents without native skill support
  can find them.

### Claude Code plugin marketplace

The repo is also a Claude Code marketplace (`.claude-plugin/marketplace.json`). Each skill is
a plugin.

```bash
claude plugin marketplace add Ekrosrb/common-skills
```

```bash
claude plugin install space-init@common-skills
```

```bash
claude plugin install service-map@common-skills
```

```bash
claude plugin install pm-orchestrator@common-skills
```

```bash
claude plugin install ui-designer@common-skills
```

Inside a session: `/plugin marketplace add Ekrosrb/common-skills`, then `/plugin`.

### Manual

Clone the repo and copy or symlink the skill folders into the agent's skills folder:

- `.agents/skills/` (project) or `~/.agents/skills/` (user): Codex, and most agents through
  npx skills.
- `.claude/skills/` (project) or `~/.claude/skills/` (user): Claude Code.

```bash
git clone https://github.com/Ekrosrb/common-skills.git
```

```bash
mkdir -p .agents/skills && cp -r common-skills/skills/* .agents/skills/
```

## Layout

```text
skills/
  space-init/
    SKILL.md
    references/      rule files, one per area
  service-map/
    SKILL.md
    references/      doc templates, code discovery steps
  pm-orchestrator/
    SKILL.md
    references/      role briefs, the Architect's report format, readiness checks, running Codex agents from Claude
    evals/           test cases for `claude plugin eval`
  ui-designer/
    SKILL.md
    references/      working with the OpenPencil MCP server
    evals/           test cases; the one tagged `needs-openpencil` needs the app running
.claude-plugin/
  marketplace.json   Claude Code marketplace
```

To add a skill, create `skills/<name>/SKILL.md`. `name` in its frontmatter must match the
folder name. For the Claude Code marketplace, also add an entry to
`.claude-plugin/marketplace.json`.

Keep the frontmatter portable: only `name`, `description`, `license`, `compatibility`,
`metadata` and `allowed-tools`. Claude Code accepts more fields (`when_to_use`,
`disable-model-invocation`, ...), but claude.ai uploads and the Skills API reject a skill
that has them. `description` is at most 1024 characters, `compatibility` at most 500.
Keep `SKILL.md` under 500 lines and put the most important instructions near the top:
after a context compaction Claude Code re-attaches only the first 5,000 tokens of a skill.

Check a change before pushing, with
[skills-ref](https://github.com/agentskills/agentskills/tree/main/skills-ref) and the Claude
Code CLI:

```bash
skills-ref validate skills/space-init
```

```bash
claude plugin validate .
```

## License

[Apache 2.0](LICENSE)

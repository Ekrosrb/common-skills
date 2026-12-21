# Running Codex agents from Claude

How a Claude manager runs a role on OpenAI Codex through the `codex` CLI. Everything here was
run and checked with codex-cli 0.179.0 on Windows 11, from Git Bash and from PowerShell 5.1,
logged in with a ChatGPT account. Flags change between Codex versions: if one is rejected,
read `codex exec --help` and adapt rather than guessing.

## Contents

1. Check it is available
2. Models and defaults
3. Sandbox per role
4. Running a task
5. Designer: reaching OpenPencil
6. Reading the result
7. Follow-ups (resume)
8. Errors

## 1. Check it is available

```bash
codex --version
codex login status
```

`login status` prints `Logged in using ChatGPT` (or an API key line) when ready. Anything
else, or a missing command: Codex is unavailable. Tell the user at setup and offer only
native agents. Don't run `codex login` yourself.

## 2. Models and defaults

The user's default model and reasoning effort are in `~/.codex/config.toml` (`model = ...`,
`model_reasoning_effort = ...`). The models the account can use are cached in
`~/.codex/models_cache.json` (`models[]`, each with `slug`, `display_name`, `visibility`,
`priority`, `supported_reasoning_levels`). Offer the ones with `visibility: "list"`, by
`priority` (lower first).

The file is UTF-8; read it as such or Python on Windows fails with a decode error:

```bash
python -c "import json,os;d=json.load(open(os.path.expanduser('~/.codex/models_cache.json'),encoding='utf-8'));print('\n'.join(f\"{m['slug']}  ({m.get('default_reasoning_level')})\" for m in sorted(d['models'],key=lambda m:m.get('priority',99)) if m.get('visibility')=='list'))"
```

```powershell
(Get-Content "$HOME\.codex\models_cache.json" -Raw -Encoding UTF8 | ConvertFrom-Json).models | Where-Object visibility -eq 'list' | Sort-Object priority | Select-Object slug, default_reasoning_level
```

If the cache is missing or its shape changed, offer the configured default model and let the
user type another name. Model names change often; never hardcode a list into the team file
beyond what the user picked.

Reasoning effort is set per call with `-c model_reasoning_effort=<low|medium|high|xhigh|max>`.
Check the model's `supported_reasoning_levels` before offering higher levels.

## 3. Sandbox per role

| Role | Sandbox flags | Why |
| --- | --- | --- |
| Architect, Reviewer | `-s read-only -c approval_policy=never` | Read and think; output is the final message |
| UI/UX Designer | `-s read-only -c approval_policy=never` plus the OpenPencil flags in section 5; `-s workspace-write` only if the user chose mockups as files instead of OpenPencil | Draws through the MCP server, which runs outside the sandbox |
| Developer, Tester | `-s workspace-write -c approval_policy=never` | Edit files and run local commands in the repo |
| DevOps | `--dangerously-bypass-approvals-and-sandbox` | Push, PRs and releases need network and git credentials |

Why `approval_policy=never`: `codex exec` runs with nobody to answer, and it rejects any
approval request at once. Saying `never` up front makes Codex work inside its sandbox instead
of asking and failing.

Network: `workspace-write` blocks it. On Windows, adding
`-c sandbox_workspace_write.network_access=true` was not enough in testing: connections got
through but TLS failed (`schannel: no credentials available`). So a Developer or Tester task
that needs the network (installing packages, calling an API) fails under `workspace-write`.
Prefer to have dependencies installed before the brief, or have DevOps install them. If the
role really needs network, ask the user before giving that role full access.

`workspace-write` treats `.agents/` as read-only: a Codex agent cannot write its own handoff
file there. That's fine, since `-o` is written by the CLI, not the sandbox. Just don't ask a
Codex agent to write into `.agents/`, and don't point its temp or output folders there.

Windows: the sandbox runs commands as a separate, restricted user. Plain files and folders in
the repo work, but anything that creates owner-only folders fails with "permission denied". The
common case is Python 3.13+ `tempfile.mkdtemp()` / `TemporaryDirectory()`, which many test
suites use. Pointing `TMP` somewhere else does not help. So a Codex Tester can write such tests
but cannot run them. Then you run the suite yourself, outside the sandbox (that's a check, not
the Tester's job), and say so in the report. If the user wants the Tester to run them, it needs
full access, which needs the user's OK.

Outside a git repository, add `--skip-git-repo-check`.

## 4. Running a task

Write the brief to a file and pass it on stdin (`-` as the prompt). A file avoids quoting
problems with long, multi-line briefs on both shells, and leaves a record. It also avoids a
hang: if stdin is open and nothing is piped, `codex exec` waits for more input ("Close stdin
to start the turn"). If you ever pass the prompt as an argument instead, close stdin
(`< /dev/null` in bash).

Per task, inside `.agents/pm/<task-slug>/`:

- `<role>-brief.md`: the brief you wrote.
- `<role>.md`: the agent's final message (written by `-o`). This is the handoff file for the
  next role.
- `<role>.jsonl`: the event log (`--json`). First line holds the session id.

Bash:

```bash
D=.agents/pm/<task-slug>
codex exec --json -m <model> -c model_reasoning_effort=<effort> \
  -s workspace-write -c approval_policy=never -C "<repo root>" \
  -o "$D/developer.md" - < "$D/developer-brief.md" > "$D/developer.jsonl" 2> "$D/developer.err"
echo "exit=$?"
```

PowerShell:

```powershell
$D = ".agents\pm\<task-slug>"
Get-Content "$D\developer-brief.md" -Raw | codex exec --json -m <model> -c model_reasoning_effort=<effort> -s workspace-write -c approval_policy=never -C "<repo root>" -o "$D\developer.md" - > "$D\developer.jsonl" 2>$null
"exit=$LASTEXITCODE"
```

In PowerShell 5.1, redirecting a native command's stderr to a file wraps every line in an
error record and writes UTF-16, so drop stderr there; the `.jsonl` log carries the errors.

Duration: a small read-only question took 7-10 s; real implementation tasks take minutes,
sometimes tens of minutes. In Claude Code, run anything bigger than a quick question as a
background command (`run_in_background`) and wait for its completion notice instead of
polling. Foreground commands are cut off at 10 minutes.

Several Codex agents can run at once (separate sessions), but the rule on writers still
holds: never two writing agents on overlapping files. `--worktree` runs a session in its own
git worktree if you need real isolation; you then have to bring the branch back, which is
DevOps work.

## 5. Designer: reaching OpenPencil

Two things stand between a Codex agent and OpenPencil: the MCP server has to be configured for
Codex (Claude's MCP settings don't carry over), and its tools have to be pre-approved, because
`approval_policy=never` rejects every tool that changes something with `MCP tool call requires
approval, but approval policy is never`. Read-only tools work without that, so a designer can look
connected and then fail at its first drawing step.

Pass both for this call only; the user's `~/.codex/config.toml` stays as it is:

```bash
codex exec --json -m <model> -c model_reasoning_effort=<effort> \
  -s read-only -c approval_policy=never \
  -c 'mcp_servers.open-pencil.command="openpencil-mcp"' \
  -c 'mcp_servers.open-pencil.default_tools_approval_mode="approve"' \
  -C "<repo root>" -o "$D/designer.md" - < "$D/designer-brief.md" > "$D/designer.jsonl" 2> "$D/designer.err"
```

The approval covers only this server's tools, and only for this run; the shell sandbox stays
read-only. Leave out the `command` line if `codex mcp list` already shows an `open-pencil` server.
Checked with codex-cli 0.179 and @open-pencil/mcp 0.18.0 on Windows from Git Bash: creating a
document, rendering, exporting an image and closing all worked under `-s read-only`.

PowerShell 5.1 strips the inner double quotes when it calls a native program, so escape them in
both flags (checked):
`-c 'mcp_servers.open-pencil.command=\"openpencil-mcp\"'`.

File access is OpenPencil's, not Codex's: see the OpenPencil part of `readiness.md`. Images the
agent exports with a `path` are written by OpenPencil, so they can go into the project even though
the sandbox is read-only.

## 6. Reading the result

1. **Exit code.** `0` means the session ran, not that the task succeeded. `1` means Codex
   itself failed (auth, model, config): go to section 8.
2. **Final message.** Read `<role>.md` and find the report contract (`STATUS:` ...). That is
   the task's outcome. A missing contract means the agent went off-script: read the message
   and decide.
3. **Events, when something looks wrong.** Useful lines in `<role>.jsonl`:
   - `{"type":"thread.started","thread_id":"..."}`: session id for follow-ups.
   - `{"type":"error",...}` and `{"type":"turn.failed","error":{"message":...}}`: failures.
   - `{"type":"turn.completed","usage":{...}}`: token usage, worth noting in reports.
4. **Check the claim** against `git status` / `git diff` as the main skill says.

## 7. Follow-ups (resume)

Resume for fix rounds, and for the second document of the Architect and the Designer: write that one with
`-o "$D/approved-solution.md"` or `-o "$D/approved-design.md"`, so the proposal stays as it was shown.

To send a fix list back to the same Codex agent, resume its session so it keeps its context:

```bash
codex exec resume --json <thread_id> -c sandbox_mode=workspace-write -c approval_policy=never \
  -o "$D/developer-r2.md" - < "$D/developer-fix-brief.md" > "$D/developer-r2.jsonl" 2> "$D/developer-r2.err"
```

```powershell
Get-Content "$D\developer-fix-brief.md" -Raw | codex exec resume --json <thread_id> -c sandbox_mode=workspace-write -c approval_policy=never -o "$D\developer-r2.md" - > "$D\developer-r2.jsonl" 2>$null
```

`resume` does **not** keep the sandbox: without the `-c sandbox_mode=...` it comes back
read-only and the agent reports it can't edit anything. It has no `-s` flag, so pass the
role's sandbox as `-c sandbox_mode=<read-only|workspace-write>` plus `-c approval_policy=never`
every time (DevOps: `--dangerously-bypass-approvals-and-sandbox`; Designer: the two `mcp_servers`
flags from section 5 as well). It also has no `-C`, so run
it from the repo root. It does take `-m`, `-o`, `--json`.

Resuming beats a fresh run for fix rounds: the agent already knows the code it wrote. Start
fresh when the role changes or the session went badly.

## 8. Errors

| Symptom | Meaning | Do |
| --- | --- | --- |
| `codex: command not found` | CLI not installed or not on PATH | Report; offer native agents |
| `login status` not logged in; 401 | Auth | Report; the user logs in |
| `The '<model>' model is not supported when using Codex with a ChatGPT account.` (exit 1) | Model not available to this account | Report; offer models from the cache |
| Usage or rate limit message | Quota | Report; offer to move the role to another provider |
| `Not inside a trusted directory` / git repo check | Ran outside a git repo | Add `--skip-git-repo-check` and rerun |
| Agent says a command was blocked or rejected | Sandbox too tight for the task | Don't escalate on your own; report, or ask the user to approve more access for that role |
| `MCP tool call requires approval, but approval policy is never` | OpenPencil tools not pre-approved | Add the approval flag from section 5 and resume |
| No exit after a long time | Hung or very long task | Check the `.jsonl` for recent events; stop it if nothing moves, report |

Auth, model and quota failures are the user's to fix. Stop that role's tasks, say which role,
model and command, quote the error, and continue with work that doesn't depend on it.

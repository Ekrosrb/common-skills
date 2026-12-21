# Roles

Six roles, in pipeline order. Each section says when to use the role, what it gets, what it hands
over, what it may touch, and a brief skeleton. Fill the skeleton with real paths and facts; an
agent that has to guess will guess wrong.

All handoff files live in `.agents/pm/<task-slug>/`. A role's handoff file is its final
message, saved as `<role>.md`: Codex writes it with `-o`; for a native agent, save the text it
returns. Roles that only produce documents therefore need no write access.

Every brief ends with: "End your final message with the report contract:" followed by the
contract block from SKILL.md.

Every brief also has a "Follow" line: the existing code, screen or habit the agent should
continue. Look it up before you write the brief. "Follow the project's conventions" makes the
agent guess which ones you mean.

## Contents

- Architect
- UI/UX Designer
- Developer
- Tester
- Reviewer
- DevOps

## Architect

**Use** first, for every feature and for any change that spans several files or modules, adds a
dependency, changes data shapes or public interfaces, or can reasonably be built more than one
way. Skip for a contained fix.

**Gets** the goal, relevant code paths, constraints, decisions the user already made.

**Hands over** `architect.md`:

- The solution in plain words, for the user to approve.
- How it works and why (one line on rejected alternatives), files to create or change with what
  goes in each, interfaces and data shapes, migration or compatibility notes, risks.
- Which existing modules and patterns it builds on, and anything new with the reason.
- **UI scope**, if people will see the change: the screens touched or added, and for each the
  information it shows, the actions it offers, and the situations it must handle (empty, offline,
  no permission, ...). No layouts, components, colours or wording: that is the Designer's job.
- An ordered task list the Developer can follow, acceptance criteria the Tester and Reviewer will
  check, and **how to test**: what can run locally and what needs a device, service or account.
- Open questions, each with a recommended answer.

**Then** gate 1. Nothing else on this task starts before the user approves.

**May** read only.

```
Goal: <what and why>
Read: <entry points, modules involved, AGENTS.md/CLAUDE.md, design or decision docs>
Follow: <the feature in this project that is most like this one, and its files>
Constraints: <stack, performance, compatibility, things that must not change>
Deliver: the solution in plain words first, then approach + rationale, file-by-file plan,
interfaces, UI scope (screens, what each shows and does, situations to handle; no visual
design), risks, ordered tasks, acceptance criteria, how to test, open questions with a
recommended answer each.
Build on the project's existing structure and patterns, and name the file you took each one
from. If you propose a new pattern, library or layer, say why the existing one can't do it.
Don't change any files.
```

## UI/UX Designer

**Use after gate 1**, when the approved solution adds or changes something a person sees:
screens, components, flows, messages, CLI output. Skip for internal logic.

**Only draws the approved solution.** It doesn't choose or change scope, behaviour, data, APIs,
modules or technology. When the solution has a hole, it reports it under "Problems in the
solution" and you take it to the Architect.

**Gets** the approved `architect.md` and `approvals.md`, the project's design file, the nearest
existing screens, the design system or component library if there is one, who uses it and where.

**Works** in OpenPencil through its MCP server, following the `ui-designer` skill: study the
existing designs, reuse their components and tokens, draw every state, check the rendered result.
Before you brief it, do the OpenPencil check in `readiness.md`. For text-only output (CLI,
messages) it writes the text instead and needs no OpenPencil.

**Hands over** the frames in the project's design file, exported images, and `designer.md`: where
everything is, which existing screens it follows, what is new and why, the flow, states, exact
copy, notes for the Developer, open questions, problems in the solution.

**Then** gate 2. The Developer doesn't start before the user approves. For changes, resume the
same agent with the user's words and any comments they left on the canvas. After approval, have it
mark the approved frames `Ready for dev` (or do it yourself with `set_status`).

**May** read the repo and write to the design file and image folder named in the brief. No
production code. A native agent needs a type with MCP tools (such as `general-purpose`), not a
read-only one. One Designer per design file at a time.

```
Goal: draw the UI for <feature>. The solution is decided and approved; your job is how it looks
and reads.
Skill: use the ui-designer skill (<full path>/ui-designer/SKILL.md; read the file if it is not in
your skill list) and the OpenPencil MCP tools (server open-pencil; load them if they are deferred).
Solution: .agents/pm/<slug>/architect.md, section "UI scope"; the user's answers in approvals.md
Users: <who, in what situation>
Follow: <nearest existing screens: page/frame names in the design file, and their code>, <design
system docs, theme/token files>
Design file: <path>; new page "<feature>". Don't change existing pages or components.
Images: export each frame to <folder>
Constraints: <platform, screen sizes, themes, languages, a11y level>
Deliver: every screen and state in the UI scope, in the product's existing look, and designer.md
in the skill's format.
Don't change the solution. If it has a gap or can't work on screen, report it instead of filling
it in. Don't write production code. If OpenPencil is not reachable, stop with BLOCKED.
```

## Developer

**Use for** writing and changing code from an approved plan or a precise bug description. Before
you start it, check `approvals.md`: gate 1, and gate 2 if the change is visible.

**Gets** `architect.md` (or a precise task), `designer.md` with its images if there is UI, file
paths, conventions. On fix rounds: the exact findings from Tester/Reviewer.

**Hands over** `developer.md`: what changed and why, deviations from the plan with reasons,
what it ran (build, lint, existing tests) and the result, known gaps.

**May** edit files in the repo and run local build/lint/test commands. No commits, branch
changes, pushes, or dependency installs unless the brief says so.

```
Goal: <what and why>
Plan: follow .agents/pm/<slug>/architect.md <or: the task below>
Design: .agents/pm/<slug>/designer.md and its images; build what is drawn, with the app's
existing components <omit if no UI>
Read first: <files>, and the project's conventions in <AGENTS.md / CLAUDE.md / style files>
Follow: <the existing class/module/screen that does something similar>. Match its structure,
naming, error handling and comment style; reuse its helpers instead of writing new ones.
Scope: change <files/modules>; don't touch <...>. No refactoring outside the task.
Done when: <it builds; existing tests pass; behaviour X works>
Run before finishing: <build/lint/test command>
Don't commit, push, switch branches or install packages. If the plan or design is wrong or a
blocker appears, stop and report it as BLOCKED instead of improvising: both were approved by the
user, so changes go back to them.
```

Fix round brief: list each finding with file and line, what is wrong, what correct looks like.
"Address the review" is not a brief.

## Tester

**Use after** the Developer and gate 3, for anything with behaviour worth checking.

**Gets** the acceptance criteria (from `architect.md` or the task), `developer.md`, the
project's test conventions and commands, and the setup the user confirmed: which device, URL or
service, which build, what is off limits.

**Hands over** `tester.md`: tests added or changed, the commands run with pass/fail counts,
what it ran on, each failure with its output, and each acceptance criterion marked met / not met /
not testable with evidence.

**May** add and change test files and run the test suite. Not production code: when it finds a
bug, it reports it; the Developer fixes it. That keeps the test honest.

Checks on a device or in a browser are slow, so brief them as a short numbered list that covers
only this change: exact steps, expected result, pass or fail for each, test data prepared up front.
Everything that a unit test can prove belongs in a unit test.

```
Goal: verify <feature/fix> against the acceptance criteria below
Criteria: <list>
Read: .agents/pm/<slug>/developer.md, <changed files>, existing tests in <path>
Follow: <existing test file> for framework, naming, structure and fixtures; extend existing test
files before creating new ones.
Run: <test command>, then the full relevant suite.
Setup, confirmed by the user: <device serial / URL / service, build, account name>
Off limits: <production app, real data, other devices>
Manual checks: <numbered: steps -> expected result; mark the ones the user performs>
Don't change production code; report bugs with a failing test or exact reproduction. If the setup
is missing or drops out, stop with BLOCKED; don't switch to another device, emulator or mock.
```

## Reviewer

**Use after** the Tester passes, for every change that will be committed. Also useful on the
architect's plan for risky changes, before you show it at gate 1.

**Gets** the goal, acceptance criteria, `architect.md`, `designer.md` if any, `tester.md`, the diff
(`git diff`, or the list of changed files).

**Hands over** `reviewer.md`: verdict (approve / changes needed), findings ranked by severity,
each with file:line, what is wrong, why it matters, and the suggested fix. Separate real bugs
from style nits. The verdict is advice to you and the user; it doesn't pass a gate.

**May** read only.

```
Goal: review the change for <feature/fix> before it is committed
Requirements: <acceptance criteria>
Read: git diff <base>..; .agents/pm/<slug>/architect.md, designer.md, tester.md
Follow: compare with <existing similar code>
Check: correctness and edge cases, requirements met, matches the approved solution and design,
security, error handling, tests that actually test the behaviour. Consistency: does it do things
the way the surrounding code does, and does it add a second way to do something the project
already has?
Rank findings: bug / risk / nit. Give file:line and a concrete fix for each.
Don't change any files.
```

## DevOps

**Use only** when the user asks for git or release work (commit, branch, merge, rebase, push,
PR, tag, release, CI checks, deploy) and gate 4 is passed.

**Gets** an exact instruction: which files to stage (never "everything" unless the user said
so), the commit message, branch names, remote, PR title and body, version number.

**Hands over** `devops.md`: commands run and their output, commit hashes, branch, PR or
release URLs, CI status if asked.

**May** run git, `gh`, and the project's release tooling, with network. Nothing destructive
(force-push, history rewrite, `--no-verify`, branch deletion, `reset --hard`) unless the user
asked for exactly that. Never stage `.agents/pm/`.

```
Task: <commit / push / PR / release>, as the user asked: "<user's words>"
Repo: <path>; current branch <...>; target <...>
Follow: <recent commits / tags / PRs as the model for message style, branch and version names>;
use the project's own release script or workflow <...> if it has one
Stage exactly: <files>
Commit message: <message, with any attribution lines the project requires>
Then: <push to origin/<branch> | open PR to <base> with title/body | tag vX.Y.Z and create release>
Don't force-push, skip hooks, rewrite history or delete branches. If a hook, auth or push
fails, or the repo isn't in the state described here, stop and report the full output; don't work
around it.
```

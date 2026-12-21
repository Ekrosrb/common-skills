# Roles

Six roles, in pipeline order. Each section says when to use the role, what it gets, what it hands
over, what it may touch, and a brief skeleton. Fill the skeleton with real paths and facts; an
agent that has to guess will guess wrong.

All handoff files live in `.agents/pm/<task-slug>/`. A role's handoff file is its final
message, saved as `<role>.md`: Codex writes it with `-o`; for a native agent, save the text it
returns. The Architect and the Designer each write two, one after the other: a proposal for the user
(`architect.md`, `designer.md`) and, once approved, a short file for the agents
(`approved-solution.md`, `approved-design.md`). Roles that only produce documents therefore need no write access.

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

**Hands over**, in the formats of `solution-report.md`:

1. `architect.md`, the proposal. Its first page is for the user, a client who may not code: what they
   get, how it will work, what will be built and, always, why this way. Options with a recommendation
   only when there is a real choice. The technical details come after it: approach, files, interfaces,
   patterns used, UI scope, tasks, acceptance criteria, how to test.
2. `approved-solution.md`, after the user has chosen: the chosen version only, for the other agents.

**UI scope** says which screens are touched or added, and for each the information it shows, the
actions it offers and the situations it must handle (empty, offline, no permission, ...). No layouts,
components, colours or wording: that is the Designer's job.

**Then** gate 1. Nothing else on this task starts before the user approves. For the second file, resume
the same agent with the user's words.

**May** read only; you save what it returns.

```
Goal: <what and why, in the user's words>
Read: <entry points, modules involved, AGENTS.md/CLAUDE.md, design or decision docs>
Follow: <the feature in this project that is most like this one, and its files>
Constraints: <stack, performance, compatibility, things that must not change>
Deliver: architect.md in the format of <full path>/pm-orchestrator/references/solution-report.md
(read it first). The first page is for a client who doesn't code: plain words, no file or class
names, and a reason they can check for why this way. Options only if there are really
different ways to do what was asked and the choice depends on the user; most contained features have
none. If there are, say which you recommend and why. Technical details
after the first page. Leave looks and wording open, in the text and in the options: a Designer
decides those next.
Build on the project's existing structure and patterns, and name the file you took each one
from. If you propose a new pattern, library or layer, say why the existing one can't do it.
Don't change any files.
```

After the user has chosen:

```
The user approved your proposal: "<their words>". Option: <name>. Answers: <...>
Deliver: approved-solution.md in the format of solution-report.md: the chosen version only, complete
enough to design, build and test from. If working it out changes something the user was told, say so
first.
```

## UI/UX Designer

**Use after gate 1**, when the approved solution adds or changes something a person sees:
screens, components, flows, messages, CLI output. Skip for internal logic.

**Only draws the approved solution.** It doesn't choose or change scope, behaviour, data, APIs,
modules or technology. When the solution has a hole, it reports it under "Questions and gaps" and
you take it to the Architect.

**Gets** `approved-solution.md`, the project's design file, the nearest
existing screens, the design system or component library if there is one, who uses it and where.

**Works** in OpenPencil through its MCP server, following the `ui-designer` skill: study the
existing designs, reuse their components and tokens, draw every state, check the rendered result.
The current design stays as it is; the feature is drawn as a proposal on its own page. Before you
brief it, do the OpenPencil check in `readiness.md`. For text-only output (CLI, messages) it writes
the text instead and needs no OpenPencil.

**Hands over**:

1. The proposal in the project's design file, exported images (today and proposed), and `designer.md`.
   Its first page is for the user, like the Architect's: what changes, why it looks this way, options
   with a recommendation only when there is a real choice, new elements, questions.
2. `approved-design.md`, after the user has chosen: the chosen version only, for the Developer, Tester
   and Reviewer, with its frames marked `Ready for dev`.
3. Later, the merge into the current state (below).

**Then** gate 2. The Developer doesn't start before the user approves. For changes, resume the
same agent with the user's words and any comments they left on the canvas.

**May** read the repo and write to the design file and image folder named in the brief. No
production code. A native agent needs a type with MCP tools (such as `general-purpose`), not a
read-only one. One Designer per design file at a time.

```
Goal: draw the UI for <feature>. The solution is decided and approved; your job is how it looks
and reads.
Skill: use the ui-designer skill (<full path>/ui-designer/SKILL.md; read the file if it is not in
your skill list) and the OpenPencil MCP tools (server open-pencil; load them if they are deferred).
Solution: .agents/pm/<slug>/approved-solution.md, section "UI scope"
Users: <who, in what situation>
Follow: <nearest existing screens: page/frame names in the design file, and their code>, <design
system docs, theme/token files>
Design file: <path>; current state on <pages>; draw on a new page "Proposed: <feature>". Don't
change the current pages or components.
Images: export each frame, and today's version of each changed screen, to <folder>
Constraints: <platform, screen sizes, themes, languages, a11y level>
Deliver: every screen and state in the UI scope, in the product's existing look, and designer.md
in the skill's format. First page for a client: plain words, and why it looks this way. Options only
for a real choice, with your recommendation.
Don't change the solution. If it has a gap or can't work on screen, report it instead of filling
it in. Don't write production code. If OpenPencil is not reachable, stop with BLOCKED.
```

After the user has chosen:

```
The user approved the design: "<their words>". Option: <name>. Changes: <...>
Deliver: the chosen version complete (every state), frames marked Ready for dev, versions not chosen
set aside, and approved-design.md in the skill's format.
```

**Merging into the current state.** Once the feature is built, tested and reviewed and the user has
accepted the result, resume the Designer (or brief a new one). Nothing to merge for text-only output:
there the program itself is the current state.

```
Goal: merge the finished feature into the current design. The user accepted the result: "<words>".
Skill: ui-designer, section "Merge into the current state"
Design file: <path>; proposal page "Proposed: <feature>"; current state on <pages>
Design: .agents/pm/<slug>/approved-design.md
Built differently from the design: <deviations the user accepted, from developer.md, or "nothing">
Deliver: current pages that show the product as it is now, images of the changed ones, and what you
changed.
```

## Developer

**Use for** writing and changing code from an approved plan or a precise bug description. Before
you start it, check `approvals.md`: gate 1, and gate 2 if the change is visible.

**Gets** `approved-solution.md` (or a precise task), `approved-design.md` with its images if there is
UI, file paths, conventions. Not the proposals: they hold options the user turned down. On fix rounds: the exact findings from Tester/Reviewer.

**Hands over** `developer.md`: what changed and why, deviations from the plan with reasons,
what it ran (build, lint, existing tests) and the result, known gaps.

**May** edit files in the repo and run local build/lint/test commands. No commits, branch
changes, pushes, or dependency installs unless the brief says so.

```
Goal: <what and why>
Plan: follow .agents/pm/<slug>/approved-solution.md <or: the task below>
Design: .agents/pm/<slug>/approved-design.md and its images; build what is drawn, with the app's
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

**Gets** the acceptance criteria (from `approved-solution.md` or the task), `developer.md`, the
project's test conventions and commands, and the setup the user confirmed: what to run it on, which
services, data and accounts to use, what is off limits.

**Hands over** `tester.md`: tests added or changed, the commands run with pass/fail counts,
what it ran on, each failure with its output, and each acceptance criterion marked met / not met /
not testable with evidence.

**May** add and change test files and run the test suite. Not production code: when it finds a
bug, it reports it; the Developer fixes it. That keeps the test honest.

Checks outside the test suite (on a device, in a browser, against a real service) are slow, so brief
them as a short numbered list that covers only this change: exact steps, expected result, pass or fail for each, test data prepared up front.
Everything that a unit test can prove belongs in a unit test.

```
Goal: verify <feature/fix> against the acceptance criteria below
Criteria: <list>
Read: .agents/pm/<slug>/developer.md, <changed files>, existing tests in <path>
Follow: <existing test file> for framework, naming, structure and fixtures; extend existing test
files before creating new ones.
Run: <test command>, then the full relevant suite.
Setup, confirmed by the user: <exactly what to use: device, URL, service, database, build, account>
Off limits: <production, real data, anything else the user named>
Manual checks: <numbered: steps -> expected result; mark the ones the user performs>
Don't change production code; report bugs with a failing test or exact reproduction. If the setup
is missing or drops out, stop with BLOCKED; don't switch to a substitute (another device, a mock,
another environment).
```

## Reviewer

**Use after** the Tester passes, for every change that will be committed. Also useful on the
architect's plan for risky changes, before you show it at gate 1.

**Gets** the goal, `approved-solution.md`, `approved-design.md` if any, `tester.md`, the diff
(`git diff`, or the list of changed files).

**Hands over** `reviewer.md`: verdict (approve / changes needed), findings ranked by severity,
each with file:line, what is wrong, why it matters, and the suggested fix. Separate real bugs
from style nits. The verdict is advice to you and the user; it doesn't pass a gate.

**May** read only.

```
Goal: review the change for <feature/fix> before it is committed
Requirements: <acceptance criteria>
Read: git diff <base>..; .agents/pm/<slug>/approved-solution.md, approved-design.md, tester.md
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

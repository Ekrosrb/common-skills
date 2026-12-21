# Roles

Six roles. Each section says when to use the role, what it gets, what it hands over, what it
may touch, and a brief skeleton. Fill the skeleton with real paths and facts; an agent that
has to guess will guess wrong.

All handoff files live in `.agents/pm/<task-slug>/`. A role's handoff file is its final
message, saved as `<role>.md`: Codex writes it with `-o`; for a native agent, save the text it
returns. Roles that only produce documents therefore need no write access.

Every brief ends with: "End your final message with the report contract:" followed by the
contract block from SKILL.md.

## Contents

- UI/UX Designer
- Architect
- Developer
- Tester
- Reviewer
- DevOps

## UI/UX Designer

**Use when** the task adds or changes something a person sees or uses: screens, components,
flows, CLI output, error messages, API ergonomics for humans. Skip for internal logic.

**Gets** the goal, who uses it, the existing UI code or screenshots, the project's design
system or component library if there is one.

**Hands over** `designer.md`: user flow, screen/component list with states (empty, loading,
error, success), layout notes, exact copy for labels and errors, accessibility notes, which
existing components to reuse. Prototype files only if the brief asks.

**May** read the repo. Write only if the brief asks for prototype files.

```
Goal: <what the user should be able to do, and why>
Users: <who, in what situation>
Read: <paths to existing UI, design tokens, component library, similar screens>
Constraints: <platform, framework, design system, a11y level>
Deliver: user flow, components and their states, copy, reuse of existing components.
Don't write production code. Don't change files<, except prototypes in ...>.
```

## Architect

**Use when** the change spans several files or modules, adds a dependency, changes data
shapes or public interfaces, or when there is more than one reasonable way to build it. Skip
for a contained fix.

**Gets** the goal, the designer's handoff if any, relevant code paths, constraints.

**Hands over** `architect.md`: chosen approach and why (one line on rejected alternatives),
files to create or change with what goes in each, interfaces and data shapes, migration or
compatibility notes, risks, and an ordered task list the Developer can follow. Acceptance
criteria the Tester and Reviewer will check.

**May** read only.

```
Goal: <what and why>
Read: <entry points, modules involved, designer.md if any, AGENTS.md/CLAUDE.md>
Constraints: <stack, performance, compatibility, things that must not change>
Deliver: approach + rationale, file-by-file plan, interfaces, risks, ordered tasks,
acceptance criteria. Follow the project's existing patterns; name the file you copied a
pattern from.
Don't change any files.
```

## Developer

**Use for** writing and changing code from a plan or a precise bug description.

**Gets** `architect.md` (or a precise task), `designer.md` if any, file paths, conventions.
On fix rounds: the exact findings from Tester/Reviewer.

**Hands over** `developer.md`: what changed and why, deviations from the plan with reasons,
what it ran (build, lint, existing tests) and the result, known gaps.

**May** edit files in the repo and run local build/lint/test commands. No commits, branch
changes, pushes, or dependency installs unless the brief says so.

```
Goal: <what and why>
Plan: follow .agents/pm/<slug>/architect.md <or: the task below>
Read first: <files>, and the project's conventions in <AGENTS.md / CLAUDE.md / style files>
Scope: change <files/modules>; don't touch <...>
Done when: <it builds; existing tests pass; behaviour X works>
Run before finishing: <build/lint/test command>
Don't commit, push, switch branches or install packages. If the plan is wrong or a blocker
appears, stop and report it as BLOCKED instead of improvising a different design.
```

Fix round brief: list each finding with file and line, what is wrong, what correct looks like.
"Address the review" is not a brief.

## Tester

**Use after** the Developer, for anything with behaviour worth checking.

**Gets** the acceptance criteria (from `architect.md` or the task), `developer.md`, the
project's test conventions and commands.

**Hands over** `tester.md`: tests added or changed, the commands run with pass/fail counts,
each failure with its output, and each acceptance criterion marked met / not met / not
testable with evidence.

**May** add and change test files and run the test suite. Not production code: when it finds a
bug, it reports it; the Developer fixes it. That keeps the test honest.

```
Goal: verify <feature/fix> against the acceptance criteria below
Criteria: <list>
Read: .agents/pm/<slug>/developer.md, <changed files>, existing tests in <path>
Follow the project's existing test framework, naming and structure; extend existing test
files before creating new ones.
Run: <test command>, then the full relevant suite.
Don't change production code; report bugs with a failing test or exact reproduction.
```

## Reviewer

**Use after** the Tester passes, for every change that will be committed. Also useful on the
architect's plan for risky changes, before any code exists.

**Gets** the goal, acceptance criteria, `architect.md`, `tester.md`, the diff (`git diff`, or
the list of changed files).

**Hands over** `reviewer.md`: verdict (approve / changes needed), findings ranked by severity,
each with file:line, what is wrong, why it matters, and the suggested fix. Separate real bugs
from style nits.

**May** read only.

```
Goal: review the change for <feature/fix> before it is committed
Requirements: <acceptance criteria>
Read: git diff <base>..; .agents/pm/<slug>/architect.md, tester.md
Check: correctness and edge cases, requirements met, security, error handling, consistency
with the project's conventions, tests that actually test the behaviour.
Rank findings: bug / risk / nit. Give file:line and a concrete fix for each.
Don't change any files.
```

## DevOps

**Use only** when the user asks for git or release work: commit, branch, merge, rebase, push,
PR, tag, release, CI checks, deploy.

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
Stage exactly: <files>
Commit message: <message, with any attribution lines the project requires>
Then: <push to origin/<branch> | open PR to <base> with title/body | tag vX.Y.Z and create release>
Don't force-push, skip hooks, rewrite history or delete branches. If a hook, auth or push
fails, stop and report the full error; don't work around it.
```

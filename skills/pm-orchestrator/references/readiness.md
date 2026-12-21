# Readiness: design, testing, shipping

Three steps depend on something outside the repo: an app that has to be open, a device or service that
has to be reachable, an account that has to be ready. Agents can't arrange those, and an agent that
starts without them burns a long run or, worse, quietly tests something else. So you find out what
is needed, ask the user, check, and only then start the agent.

The pattern is the same each time:

1. **Work out** what this step needs: the `setup` entry in the team file, the project's docs, what
   the change touches, and what the Architect wrote under "How to test".
2. **Ask** in one message: what you are about to do, what you need from them, what you will touch.
3. **Wait** for their answer.
4. **Check** with a read-only command that it is really there. If it isn't, say what you see and
   wait again.
5. **Remember** the answer in `setup` in `.agents/pm-orchestrator.json`, and write the gate in
   `approvals.md`.

Don't replace what the user named with something easier (a mock for the real service, an emulator for
the real device, an HTML page for OpenPencil) unless they agree. The result would answer a
different question than the one they asked.

## Contents

- Before design: OpenPencil
- Before testing
- Before shipping

## Before design: OpenPencil

The Designer draws in OpenPencil through its MCP server, following the `ui-designer` skill. Check
this while you prepare gate 1, so any setup goes into the same message as the solution.

1. **Skill.** Find `ui-designer`: in your skill list, or as `../ui-designer/SKILL.md` next to this
   skill's folder. Put its name and full path in the brief, since agents may not have it in their
   own list. Not installed: tell the user (it is in the same repository as this skill). The
   Designer section in `roles.md` is enough to work with if they don't want it.
2. **Connection.** Call the server's `list_documents`. An empty list is fine; it means connected.
3. **Files.** Find the project's design file (`setup.design`, or search for `*.fig`, `*.pen`) and
   `open_document` it. See which pages show the current state, and which are proposals of other work. If there is none, ask the user where a new one should live; offer
   `design/<app>.fig`.

| What you see | What to ask the user |
| --- | --- |
| No OpenPencil tools at all | Install the server (`npm install -g @open-pencil/mcp`) and add it to this agent as the stdio server `openpencil-mcp`, then restart the session |
| `OpenPencil app is not connected` | Start the OpenPencil desktop app |
| `Path is outside the allowed root` or `forbidden path` | In OpenPencil, Settings → MCP → MCP folders: add this project's folder, restart the MCP server there, reconnect. Without the trust switch the app asks about each file in its own window, so they need to be at the computer |
| Permission denied by your own host | Allow the `open-pencil` tools for this session |

Don't change these settings for them. If they would rather not use OpenPencil this time, offer the
alternatives (mockups in the project's own UI code, a written spec) and let them choose.

For a Designer on Codex, `codex.md` has the extra flags it needs to reach OpenPencil.

A change people read but that has no screen (CLI output, log or error text) needs no OpenPencil:
the Designer writes it as text.

## Before testing

This is the same for every stack, and for work that isn't code: a migration is tested by a run on a
copy, a document by checking its facts against the sources. Don't look for the project in a list.
Work the needs out from the change, what the Architect wrote under "How to test", and the project's
own docs, scripts and CI, by answering five questions:

1. **What does it run on?** This machine, a container, a browser, a device, a board, a cluster, a
   particular OS or version.
2. **What does it talk to?** Databases, queues, other services, third-party APIs, a VPN.
3. **What does it need to start with?** Test data, accounts, roles, licences, credentials, a model or a
   dataset.
4. **What must not be touched, and what does a run cost?** Production, real people's data or money,
   messages that would really be sent, an installed app, shared environments, paid calls.
5. **What can only a person do or judge?** Approve a login prompt, press a button, watch the hardware,
   say whether it feels right. And how long do they need to be around?

Whatever you can start and check yourself (a local test suite, a container the project starts with
one command) is not a question for the user. Ask for everything else in one message.

The first time in a project, also ask how the user tests, even if you think you know: projects differ
in ways the repo doesn't show. Make a proposal so that the answer can be "yes":

> Development is done. Before I start testing, I need a few things from you.
> **My plan:** <what runs here, then the numbered checks that need the setup>
> **From you:** <each thing to connect, start, provide or decide>
> **I won't touch:** <production, real data, ...>
> Tell me when it's ready, or if you test this project another way.

Later runs ask for what `setup.testing` says, by name. The question stays, because devices get
unplugged and services get stopped.

If the project really needs nothing (a library with a local test suite) and the user has said so
once, then say in one line that testing starts and go on.

When the user says ready, look before you start the Tester, with something that only reads: list the
connected devices, open the URL, ask the service for its status, run a harmless query, print which
environment the config points at. Some examples, by no means a full list:

| Change is in | The user may have to | Check (read-only) |
| --- | --- | --- |
| Backend, jobs, integrations | Start a database or queue, open the VPN, give sandbox credentials | The port or health URL answers; the config points at the sandbox, not production |
| Web app | Start the backend, give a test login, name the browsers that matter | The URL answers |
| Mobile app | Connect and unlock a device, or start an emulator or simulator | `adb devices`, `xcrun devicectl list devices`: the expected one is listed and authorised |
| Data, ML | Give a sample or a copy, a warehouse role, GPU time | A small read query works; row counts are what you expect |
| Infrastructure | Name an account or workspace that may be changed | Who you are logged in as, and a plan or dry run |
| Hardware, embedded | Connect and power it, make it safe, watch it during the test | The tool that talks to it lists it |
| Desktop app, game, plugin | Give the host app, its version or licence, a display and input devices | The host starts and reports the version |

Test builds, databases and accounts go next to the real ones, not over them. Steps only the user can
do go into the Tester's list as steps the user performs, agreed beforehand.

Then give the Tester the exact setup: which device, address, build, database or environment, accounts
by name (never paste secrets into a brief), what is off limits.

If the setup disappears mid-run, the Tester stops with `BLOCKED` and you ask again. Report what was
tested on what: "unit tests passed; not run against the sandbox" is a different result from "passed".

## Before shipping

After the report, shipping waits for the user to ask. Then tell them what is about to happen, so the
yes is to something concrete:

> Ready to release 1.4.0. DevOps would:
> 1. commit these 6 files on `dev` as `feat: archive recipes`
> 2. push and open a PR to `main` (visible to everyone with repo access)
> 3. after you merge, tag `v1.4.0`, which starts the release workflow
> Tests and review passed; <what was not tested>.
> I need from you: <a merge, a login, a password you type yourself, a time that suits>. Ready?

Include, when they apply:

- Files, commit message, branch, remote, version, environment. Follow the project's habits: look at
  `git log`, existing tags, branch names, the release workflow and docs before proposing.
- Who sees it and whether it can be undone. A local commit can; a published release or a database
  migration mostly can't.
- What is not tested or was found and left.
- What the user has to provide or do: a login, VPN, hardware key, a target machine, a merge, a time
  when users are away. Work it out the way you did for testing: what does this step run on, talk to,
  need, risk, and leave to a person?
- The design file, if the finished design was just merged into the current state.

The user's own message can already be the go when it leaves nothing open: "commit this as `feat(list):
filter by priority` and push to origin main". Say in a line what you are sending to DevOps and
proceed. If it leaves something open ("release it"), or the working tree holds more than they
probably expect, show the plan first. Deploying to production and publishing a release always get
their own go, right before they happen.

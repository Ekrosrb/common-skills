# Readiness: design, testing, shipping

Three steps depend on something outside the repo: an app that has to be open, a phone that has to
be plugged in, an account that has to be ready. Agents can't arrange those, and an agent that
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

Don't replace what the user named with something easier (an emulator for their phone, a mock for
the real service, an HTML page for OpenPencil) unless they agree. The result would answer a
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
   `open_document` it. If there is none, ask the user where a new one should live; offer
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

The first time in a project, ask how the user tests, even if you think you know. Projects differ in
ways the repo doesn't show: a real phone instead of an emulator, a staging server behind a VPN, a
test account, an app on the phone that must not be touched. Make a proposal so that the answer can
be "yes":

> Development is done. Before I start testing: what do you want to test on?
> My suggestion: unit tests here, then these 4 checks on your phone: ...
> For that I need the phone connected by USB, unlocked, with USB debugging on.
> I'd install the debug build next to your real app and leave that one alone.
> Tell me when it's connected, or if you'd rather do it another way.

Later runs ask for what `setup.testing` says, by name. The question stays, because devices get
unplugged and servers get stopped.

If the project really needs nothing (a library with a local test suite) and the user has said so
once, then say in one line that testing starts and go on.

| Change is in | The user may have to | Check before starting (read-only) |
| --- | --- | --- |
| Android app | Connect and unlock the phone, accept the USB debugging prompt, or start an emulator | `adb devices` shows the expected device as `device`, not `unauthorized` or `offline`. Several listed: ask which one, then use `-s <serial>` |
| iOS app | Connect and trust the device, or name a simulator; signing | `xcrun devicectl list devices`, `xcrun simctl list devices booted` |
| Web app | Start the backend, give a test login, name the browsers that matter | The URL answers |
| Backend, jobs | Start Docker, a database or queue; VPN | The container is healthy, the port answers |
| External service | Provide sandbox credentials, accept that calls cost money or send real messages | Config points at the sandbox, not production |
| Hardware, printers, sensors | Connect and power it; watch it during the test | The tool that talks to it lists it |

Settle these with the user in the same message when they apply:

- **What must not be touched**: the installed production app, real data, a shared environment. Test
  builds go next to the real app, not over it.
- **What only a person can do**: camera and gallery pickers, biometrics, payment sheets, judging
  whether something feels right. Agree on who does it and when, and pass it to the Tester as steps
  the user performs.
- **How long it takes** and whether they need to stay nearby.

Then give the Tester the exact setup: device serial or URL, build to install, accounts by name
(never paste secrets into a brief), what is off limits.

If the setup disappears mid-run, the Tester stops with `BLOCKED` and you ask again. Report what was
tested on what: "unit tests passed; not run on a phone" is a different result from "passed".

## Before shipping

After the report, shipping waits for the user to ask. Then tell them what is about to happen, so the
yes is to something concrete:

> Ready to release 1.4.0. DevOps would:
> 1. commit these 6 files on `dev` as `feat: archive recipes`
> 2. push and open a PR to `main` (visible to everyone with repo access)
> 3. after you merge, tag `v1.4.0`, which starts the release workflow
> Tests and review passed; the camera flow was not tested on a phone.
> I need from you: the merge, and the signing key password when the build asks. Ready?

Include, when they apply:

- Files, commit message, branch, remote, version, environment. Follow the project's habits: look at
  `git log`, existing tags, branch names, the release workflow and docs before proposing.
- Who sees it and whether it can be undone. A local commit can; a published release or a database
  migration mostly can't.
- What is not tested or was found and left.
- What the user has to provide or do: a login, VPN, hardware key, a device to install on, a merge, a
  time when users are away.

The user's own message can already be the go when it leaves nothing open: "commit this as `feat(list):
filter by priority` and push to origin main". Say in a line what you are sending to DevOps and
proceed. If it leaves something open ("release it"), or the working tree holds more than they
probably expect, show the plan first. Deploying to production and publishing a release always get
their own go, right before they happen.

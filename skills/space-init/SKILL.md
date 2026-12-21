---
name: "space-init"
description: 'Set up the standing rules for a coding session in any project and point to the rule files that hold them: terse communication, doing only what the user asked (questions get answers, no unrequested changes), no reading dependency sources without permission, dedicated file/search tools over bash/PowerShell, mcp-document-service as the shared long-term memory when it is available (the session runs without it and warns), and comments that follow the project''s own style. Takes no arguments and performs no coding work. Use it whenever the user runs /space-init or says "space-init", "space init", "init the session", "set up the session", "start a coding session", "load the session rules", or asks to restore the working conventions after a context compaction. Run it before any other work when asked, and come back to it later in the session to find which rule file covers the task at hand.'
license: Apache-2.0
compatibility: Works in any agent that reads Agent Skills. The mcp-document-service MCP server is optional; without it memory is off.
metadata:
  author: Ekrosrb
  repository: https://github.com/Ekrosrb/common-skills
---

# space-init

Session bootstrap. No arguments, no coding work.

Running this fixes how you work for the rest of the session. These rules outrank your
default habits and stay in force until the user says otherwise. They apply to sub-agents
too — carry them into every brief.

The rules themselves live in `references/`, one file per area. Each file is the authority
for its area and may grow over time, so read the file when its area comes up rather than
working from the one-line summary below. When the user changes a convention, edit the
relevant reference file, not this one.

## Startup sequence

1. Read `references/communication-style.md` first. It governs every response you write
   from here on, including the report at the end of this sequence, so it cannot wait.
2. Check whether `mcp-document-service` is available. Its tools may be listed only by name
   (deferred); load them first — that is not unavailability. Probe with `getProjectsInfo`
   (cheapest, and it lists the project keys). If the tools are missing or the probe fails,
   don't stop and don't ask how to proceed: carry on without the store and warn the user in
   the step 5 report. `references/memory.md` says what changes without it.
3. Read `references/general.md` and `references/memory.md`. They govern every action from
   here on, so they are not worth deferring.
4. Skip this step if the store is unavailable.
   Record that space-init is active with `createMemory`: scope `AGENT`, memoryType
   `PROCEDURE`, `name` "space-init is active". The `name`, `summary` and `content` list
   only the active rule files below — no task, project or repo state. Find the previous
   record with `searchMemories` (scope `AGENT`, query "space-init is active") and supersede
   it: pass `relations: [{relatedDocumentId: <old id>, type: SUPERSEDES}]`, one per current
   record returned, so only the new one stays current. After a context compaction this is
   how the rules come back — re-read the files rather than trusting a summary in the entry.
5. Report in one short line that the session is ready, plus any problems. If the store is
   unavailable, the warning goes here: memory tools are unavailable, so context lives only
   in this conversation. Don't list recalled or saved entries.

## New session or restore

What happens after the report depends on why the skill ran. Tell the cases apart by what
this conversation already holds; if you can't tell, ask.

### New session

The skill ran at the start of a conversation, with no earlier work in it.

This is a new conversation. The next task may be unrelated to earlier sessions. Prior
memory is background, not the agenda. Don't assume the user wants to continue earlier
work.

Stop and wait for the actual task. Do not start work the user has not asked for. Don't
call `recall` at startup; the first `recall` uses the task's own words once the task
arrives, as `references/memory.md` says. If `getProjectsInfo` does not list the repo's
key, the store has nothing on it yet — expected for a project it has not seen.

### Restore after a context compaction

The conversation already holds work in progress, usually as a compaction summary at the
top. The rules are being reloaded, not the session restarted, so the new-session rule
above does not apply.

Some clients re-attach this skill's text on their own after a compaction (Claude Code keeps
the start of each skill invoked in the session). Treat that as a restore too, even if the
user did not run the skill again. The rule files are not re-attached, and the summary only
paraphrases them, so run the startup sequence again: it re-reads them from disk. On a
restore, the step 5 report is only the problems, if any; don't announce that the session is
ready. Also re-read the current repo's service doc (`references/service-map.md`).

Rebuild the working context: `recall` with the words of the task in progress, then
`searchMemories` for what it misses, as `references/memory.md` says. Without the store,
rebuild from the compaction summary and the files. Then continue that task from where it
stopped. Don't wait for a new task or ask the user to repeat it.

## Rule files

| File | Read it | Covers |
| --- | --- | --- |
| `references/communication-style.md` | First at startup, and again after a compaction | How every response is written: few words, terse bullet-like style that keeps every warning and exact detail, directness, plain language, structure, corrections, filler to avoid. Applies to all output, in every brief |
| `references/general.md` | At startup, and again after a compaction | Rules that apply to every task: do only what the user asked — questions get answers, no file edits or other non-read operations without a direct instruction, no suggestions to implement; no decompiling or reading dependency/library sources without the user's permission — ask for the sources instead; prefer dedicated tools and extensions over bash/PowerShell for file and data work, shell only as fallback |
| `references/memory.md` | At startup, and again after a compaction | `mcp-document-service` as source of truth: what to store, when to write, how to write an entry, keeping entries current, recovering context, keeping memory work out of replies, working without the store when it is unavailable |
| `references/service-map.md` | When the first task in a repo arrives, and before any task that touches another service (skip when `mcp-document-service` is unavailable) | Using the docs the `service-map` skill builds: finding and reading the repo's service doc and its set index, reading a neighbour's doc before its code, small fixes to map docs, naming map docs in sub-agent briefs, re-reading after a compaction |
| `references/comments.md` | Before writing or changing any comment | Project style first, no new comments in a project that barely has any, then class and method level only and what a comment may say |

# The Architect's documents

The Architect writes for two readers, one after the other:

| File | Reader | When |
| --- | --- | --- |
| `architect.md` | The user: a client who decides, and may not write code | Before gate 1 |
| `approved-solution.md` | The agents that design, build, test and review | After the user has chosen |

Mixing them fails both. A user who has to dig the idea out of file names and interfaces approves
something they didn't understand. An agent that reads three options may build the wrong one.

## Contents

- `architect.md`: first page and technical details
- Writing the first page
- When to offer options
- `approved-solution.md`

## architect.md

```markdown
# <Feature>: proposed solution

## In short
<2 to 4 sentences: what you will have when this is done, and the idea behind it>

## How it will work
<what happens, step by step, from the point of view of the person using it (or running it); what they
can see and do, not what it looks like>

## What will be built
<the parts, one line each, by what they do and not by file or class; what stays as it is; what
is not included>

## Why this way
<always present: the reasons, tied to what the user needs and to what the project already has;
what it costs or gives up; the other ways you considered and why not, one line each>

## Options
<only when there is a real choice; otherwise leave the section out>
| | A: <name> (recommended) | B: <name> |
| What it means for you | | |
| Good | | |
| Not so good | | |
| Effort | small / medium / large, compared with each other | |
**I recommend A because** <the reason, and in which case B would be the better one>

## Good to know
<risks, running costs, effects on existing users and data, what can't be undone; or leave it out>

## Questions
<each with your recommended answer and what depends on it, or "None">

---

# Technical details
<for the recommended option>
- Approach, and how it fits the current structure
- Files to create or change, with what goes in each
- Interfaces and data shapes; migration and compatibility
- Existing modules and patterns it builds on (name the files); anything new, with the reason
- UI scope: screens touched or added, and for each what it shows, what people can do, which
  situations it must handle. No layouts, components, colours or wording
- Ordered tasks, acceptance criteria
- How to test: what runs locally, and what needs a device, service, account, data or person
- For each other option: only what is needed to judge it
```

## Writing the first page

It has to stand on its own: the user can decide after reading only this, in a couple of minutes.

- Use the words the user used. No file, class or function names, no library names unless the choice
  matters to them. If a technical word can't be avoided, explain it in the same sentence.
- Say what things do and what that means: "your list is saved on this computer, so it works offline
  but doesn't show up on your phone" rather than "JSON file persistence".
- Justify with reasons the user can check. "Best practice", "cleaner" and "more scalable" are not
  reasons; "you have about 200 recipes, so a search service would cost money every month and find
  nothing faster" is.
- Be honest about the weak side of what you recommend. A solution with only advantages reads like
  an advert.
- Keep it to one page. If it doesn't fit, you are explaining the implementation.
- Ask only what the user has to decide, the most important first, five at most. Small things you settled
  yourself go into the technical part as "Assumed", so that they can still be found.

The technical part has the opposite duty: exact, complete, and nothing hidden from the first page. If
something in it would change the user's mind, it belongs on the first page too.

## When to offer options

Most contained features have none: one good way, justified, is a complete answer, and an options table
that is there for form's sake makes the user decide something that doesn't matter. Offer options only when
both are true:

- The user would notice the difference: behaviour, cost, limits, privacy, effort, being tied to a
  service, how hard it is to change later.
- Sensible people could choose differently, depending on something only the user knows.

Then give two, at most three, that you would really build, all fitting the project as it is. Don't add
a weak one to make another look good.

Three things don't belong here:

- **Extras.** Options are different ways to do what was asked. "The same, plus a shortcut" is a possible
  follow-up: name it in a line, or leave it out.
- **Purely technical choices** are yours. Decide, and justify it in a line under "Why this way".
- **Looks and wording** are the Designer's, who comes next and may offer options of its own. Say what
  people must be able to see or do ("overdue items stand out", "the user can undo") and leave open how:
  no sample screens, output lines, colours, labels or message texts. If that is the only thing left to
  choose, there are no options at this step.

## approved-solution.md

Written after the user has chosen, by the same Architect (it still has the context). Only what the
next agents need:

```markdown
# Approved solution: <feature>
Approved: <date>, "<the user's words>". Option: <name, if there were options>

## Goal
<two or three lines, with the user's answers to the questions worked in>

<then the technical details for the chosen option, in full: approach, files, interfaces and data,
patterns to follow, UI scope, ordered tasks, acceptance criteria, how to test, not included>
```

Leave out the options that weren't chosen, the comparison and anything already settled. If the user
picked an option you had only sketched, work it out now. If that turns up something they didn't know
when they chose (it costs more, behaves differently, can't do a part of it), say so instead of writing
it down quietly: the user has to hear it before anyone builds.

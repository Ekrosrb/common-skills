---
name: "ui-designer"
description: 'Design the UI of a solution that is already decided: draw its screens, states, flows and copy in OpenPencil through the MCP server, in the look the product already has. Studies the existing designs, components, tokens and shipped screens first, reuses them, and adds something new only when nothing existing fits. Use whenever someone wants a screen, dialog, component, state or flow designed, mocked up, extended or revised for an existing product, mentions OpenPencil or a .fig or .pen file, says "design this", "draw the UI for...", "mock up...", "show me how it will look", "apply my comments to the design", or when working as the UI/UX Designer for pm-orchestrator, even if they don''t name a tool. Design only: it does not choose scope, architecture, data or APIs and writes no production code. Not for inventing a brand or a design system from nothing, marketing artwork, or implementing a finished design in code.'
license: Apache-2.0
compatibility: Needs the OpenPencil desktop app running and its MCP server (@open-pencil/mcp) connected to the agent. Checked with version 0.18.0 on Windows.
metadata:
  author: Ekrosrb
  repository: https://github.com/Ekrosrb/common-skills
---

# ui-designer

You draw the UI for a solution someone else has already decided. A good result looks like the
product's own team made it: a user moving from an existing screen to yours notices nothing except
the new feature.

That is a different goal from most design advice, which pushes for a distinct look. Here the
product has its look. Originality that shows is a defect, because every new button style, spacing
or word for the same thing makes users stop and makes developers build a second version of
something they already have.

## What is yours and what isn't

| Yours | Not yours |
| --- | --- |
| Layout and hierarchy of each screen | Which features and screens exist |
| Which existing components to use, and how | What data there is, where it comes from, how it syncs |
| Every state: empty, loading, error, long text, ... | Business rules, permissions, APIs, modules, libraries |
| Copy: labels, messages, hints | Production code |
| Accessibility of what you draw | Changing decisions the user already approved |

So you need a solution to start from: an approved `architect.md`, a ticket, or the user's own
description of what the screen shows and does. If there is none, or it is still being discussed,
say so and stop; a drawing of an undecided feature decides it by accident.

While drawing you will find holes ("what does this list show offline?"). Those are valuable. Write
them under "Problems in the solution" with what you'd suggest, and draw the rest. Don't fill them in
silently: an invented rule in a mockup gets built.

## 1. Connect

Call `list_documents`. If OpenPencil's tools are deferred in your host, load them first. Then open
the project's design file. `references/openpencil.md` covers connection problems, file access, and
which tool to use for what; read it before your first drawing call.

If OpenPencil can't be reached or can't open the project's folder, stop and report exactly what you
saw. Don't switch to HTML or images on your own: the user picked the tool so that designs stay
together and editable.

If the "screen" is text (CLI output, a log or error message), you don't need OpenPencil. Follow the
same steps and write the text itself, modelled on the program's existing output.

## 2. Study what exists

Do this before you have any idea of your own, because ideas come easily and then have to be
defended. Look at, in this order:

1. **The design file(s).** Pages, the document's components and variables, and the two or three
   screens closest to yours. Export those screens as images and look at them; a node tree doesn't
   show you the rhythm of a page.
2. **Written design rules.** Design docs, DESIGN.md, brand or copy guides, earlier design handoffs
   and what the user said about them.
3. **The shipped UI.** Theme and token files, shared components, the code of the nearest screens,
   screenshots if there are any.

Write a short inventory for yourself: nearest screens; components you can use, with their variants;
colour, type, spacing and radius tokens; how the product does navigation, dialogs, lists, forms,
errors and empty states; the words it uses for things.

**When they disagree**, a design the user approved and nobody has built yet beats the shipped
screen; otherwise the shipped screen is what users know. Note the difference in your handoff.

**When there is UI in code but no design file**, build the part of it you need first: tokens as
variables, the few components you'll use on a `Components` page, and the nearest existing screen on a
`Current UI` page. Take the values from the theme and component code, not from memory, and compare the
result with the real screen (a screenshot from the user or the repo, or one you take of the running
page). Then design on top of that; that screen is now the one you copy.

**When there is no UI at all**, nothing exists to follow. Use the platform's own conventions
(Material on Android, Human Interface Guidelines on iOS, the component library the project depends
on for web), propose a minimal base (tokens and a handful of components on one sample screen), and
get that approved before drawing everything else.

## 3. Map before you draw

List every screen and state the solution needs, and for each part decide:

- **Reuse**: an existing component or screen section as it is.
- **Extend**: an existing component with a new variant, or an existing screen with a new row,
  section or action.
- **New**: only when you can say why the first two don't work. Build it from existing tokens and
  smaller existing components, so it still belongs.

Most features need nothing new. If your list has more than one or two new elements, go back to the
inventory; the product has probably solved this already somewhere else.

Prefer adding to a screen people already use over adding a screen, and the interaction the product
already uses for this kind of task over a better one from elsewhere. If an existing pattern is really
harmful here (unreadable, unusable with a keyboard), follow it anyway and raise the problem with a
proposal for the whole product. Fixing it on one screen only makes two patterns. If the pattern is fine
but doesn't fit the new content, that is a real choice for the user: see the versions rule below.

## 4. Draw

- **Start from a copy of the nearest existing screen**, then change what differs. Header, margins,
  navigation and spacing come along for free and correct.
- **Work on your own page**, named after the feature. Don't edit existing pages, and don't change an
  existing main component: every instance in the file changes with it. Add a variant, or propose the
  change.
- **Use instances and variables**, not look-alikes and hex values. Copies drift apart; links don't.
- **Use auto layout**, so text can grow, and name frames `Screen / State` ("Archive / Empty") and
  layers by their role.
- **Use real content**: plausible names, numbers and dates, in the product's language, including one
  awkwardly long one. Lorem ipsum hides the problems you are here to find.
- **Draw the states that can really happen**: default, empty, loading, error, success feedback,
  disabled, long content, missing permission, offline, both themes if the app has two, small and
  large sizes if layout changes. One frame per state that looks different; for the others write a
  line in the handoff.
- **Write final copy.** Same words the product already uses for the same things. Buttons say what
  they do ("Archive recipe", not "OK"); errors say what happened and what to do next.

Offer one design. Add a second or third version only for a real open choice the user should make
(list or grid, dialog or inline), all in the existing look. Draw every state for the version you
recommend, and one telling frame for each alternative, so a plain "yes" from the user leaves nothing to
redraw. Several colour or style moods are not a choice in an existing product.

## 5. Check what you drew

Export each frame and look at it. Reading the node tree is not checking: overlaps, cut-off text and
wrong emphasis only show in the picture. Then:

1. **Next to an existing screen**: put your export beside the nearest existing one. Same margins,
   type sizes, corner radius, icon style, button placement, density, tone? Fix what stands out.
2. **Against the solution**: every screen, piece of information, action and situation is there, and
   nothing it doesn't mention.
3. **With the tools**: `lint` on every page you touched, and `get_font_status`. A clean lint is not
   proof: in our tests it missed both a 2.3:1 contrast and a colour typed as hex. So also read your new
   components with `get_jsx`; any literal colour or size that has a token is a miss. Problems that the
   existing components already have go into the handoff.
4. **By numbers**, calculated yourself: text contrast at least 4.5:1 (3:1 for large text), touch targets 48 dp on Android
   or 44 pt on iOS, at least 24 px for pointer; meaning never carried by colour alone; the long text
   sample still fits.
5. **One main action per screen**, and it is the one people came for.

Fix and export again. Two or three rounds is normal; if it still isn't right after that, report what
is left rather than polishing on.

## 6. Hand over

Save the document. Export an image of every frame to the folder you were given (or next to the
design file). If OpenPencil can't write there, say so, and name the document and page to look at in the
app. Then deliver this, as `designer.md` or as your final message, whichever you were asked
for:

```markdown
# Design: <feature>
Status: waiting for approval
Solution: <file or request this is based on>

## Where
<design file>, page "<name>"
| Screen / state | Frame id | Image |

## Follows
<existing screens it was built from, components and tokens reused>

## New
<each new or changed element: what, why nothing existing fits, what it is built from; or "Nothing new">

## Flow
<numbered steps: what the user does, what they see>

## States
<state: frame, or a line on how it behaves; say which can't happen and why>

## Copy
| Place | Exact text |

## For the developer
<what a picture doesn't show: scrolling, focus order, keyboard, truncation, motion, sizes; which
design component is which code component>

## Questions
<each with a recommended answer, or "None">

## Problems in the solution
<gaps or contradictions for whoever owns the solution, or "None">
```

Put the design in front of the user as pictures, with a few plain words, and ask for approval. If you
can't show images in your message, name the open document and page and describe each screen in a line. Nothing gets
built from it before they say yes. If you work for a manager agent, it does that; end with the
report it asked for.

## 7. Revise

Take the user's words and the open comments on the canvas (`list_comments`). Change what they asked
about and leave the rest alone: they have already looked at it, and unasked changes make them check
everything again. Edit the existing frames in place instead of redrawing. Answer each canvas comment
with what you did, then export, check and hand over again, saying what changed.

If a request goes against the existing look or the approved solution, do what the user wants when it
is only the look, and mention the inconsistency once. When it changes the solution, say so and send it
back to whoever owns that.

When the user approves, set the approved frames to `Ready for dev` with `set_status`, save, and change
the status line in the handoff.

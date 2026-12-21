# Working in OpenPencil

How to use the OpenPencil MCP server for this skill. Checked with `@open-pencil/mcp` 0.18.0 and the
desktop app on Windows. The project moves fast: the tool schemas your server shows are right, and
this file or the online docs may be ahead or behind. For example, the docs describe an `agent_name`
argument that 0.18.0 rejects.

This is [open-pencil/open-pencil](https://github.com/open-pencil/open-pencil), which reads and writes
Figma `.fig` files. Another project shares the name; its instructions don't apply.

## Contents

- Connection and file access
- Document and page
- Which tool for what
- Proposal and merge, step by step
- Writing JSX
- Things that go wrong
- Being a good guest

## Connection and file access

The MCP server talks to the running desktop app. `list_documents` shows whether it works; an empty
list means connected with nothing open.

| What you see | Meaning | Do |
| --- | --- | --- |
| No `open-pencil` tools | Server not set up for this agent | Stop. The user installs `@open-pencil/mcp` and adds the stdio command `openpencil-mcp` to this agent's MCP servers |
| `OpenPencil app is not connected` | App not running | Stop. The user starts it |
| `Path is outside the allowed root: ...` or `forbidden path: ...` | The app doesn't let agents into that folder. Until folders are set up, a project on another drive always fails, and saving into the home folder can fail too | Stop. The user adds the project folder under Settings → MCP → MCP folders, restarts the MCP server there and reconnects |
| The call waits, then is refused | The folder isn't trusted, so the app asks about each file in its own window | The user answers there, or trusts the folder in the same settings |
| `MCP tool call requires approval, but approval policy is never` | You run on Codex and the tools aren't pre-approved | Stop and report it; whoever started you has to pass the approval flag |

These are the user's settings, so report and wait rather than changing them. Setting
`OPENPENCIL_MCP_ROOT` yourself doesn't help: with the desktop app running, the app decides.

You can still draw in an unsaved document when the user agrees to save it by hand. Say clearly that
it is not saved, and leave the tab open.

## Document and page

`list_documents` and `open_document` return `document_id` and page ids. Pass `document_id` and
`page_id` in every call. Without them a call goes to the document your session last used, which may
not be the one you think.

Make a page for the feature with `create_page` and draw there, passing its id. Don't rely on which
page is current: `create_page` changes it in some versions and not in others.

A `.pen` file can be opened but not saved as `.pen`; the save goes to `.fig`. Ask before you move a
project from one to the other.

## Which tool for what

**Study**

| To find out | Use |
| --- | --- |
| Pages, size of the file, fonts | `get_document_info`, `list_pages` |
| Screens on a page | `get_page_tree` with `depth: 2` |
| Components | `list_components` with `source: "document"` |
| Tokens | `list_variables`, `list_collections`, `get_variable_modes` |
| What a screen looks like | `export_image` with its id |
| How a screen is built | `get_jsx`, `get_node`, `describe` |
| Habits the file doesn't name | `analyze_colors`, `analyze_typography`, `analyze_spacing` |
| What is approved, what was said | `list_statuses`, `list_comments` with `includeResolved: true` |

`list_components` without `source` also returns libraries. OpenPencil ships with a shadcn/ui library
switched on, so its Button shows up in every project. Use a library component only when the product
is already built on that library.

**Draw**

| To | Use |
| --- | --- |
| Start from an existing screen | `clone_nodes`, then `reparent_node` to your page (the clone's id is in `clones`) |
| Place a component | `<Instance of="Button" Label="Save" />` in `render`, or `create_instance` |
| Add a screen | `render` it as its own top-level frame on your page. Don't wrap several screens in one frame |
| Add a section | `render` with `parent_id` |
| Change something in place | `get_jsx`, edit, `render` with `replace_id`; or `update_node`, `set_text`, `set_layout` |
| Bring code tokens in | `import_design_tokens` for W3C token files, otherwise `defineVars` in JSX |
| New component with variants | `render` one `<ComponentSet>` holding all variants, so they share their properties |
| Add a variant to an existing set | `get_jsx` of the set, add the `<Component>`, `render` with `replace_id` |
| Lay the screens out | `arrange` with `mode: "pack"` |

**Check and hand over**

| To | Use |
| --- | --- |
| Look at the result | `export_image` with ids. With `path` it writes a file, without it you get the image to look at |
| Find accessibility and consistency problems | `lint`, page by page; `lint_fix` only on your own frames. It misses things, so calculate contrast yourself |
| Find values that should be tokens | `get_jsx`: bound values read `theme["..."]`, unbound ones are literals. `analyze_colors` doesn't tell them apart |
| Check fonts are the real ones | `get_font_status` |
| See what a proposal changes, or whether a screen moved since | `diff_nodes` (list of changes) and `diff_pixels` (picture) between two frames; they may be on different pages |
| Mark approved frames | `set_status`. New files only have `Ready for dev` and `Completed`; there is no "In review" |
| Save | `save_document`; the first save needs a `path` |

## Proposal and merge, step by step

Tried with 0.18.0. The current screens and components keep their ids through all of it, so links, comments
and instances elsewhere keep working. Layers inside a screen that you render again get new ids.

**Proposal**

1. `create_page` "Proposed: <feature>".
2. For each screen to change: `clone_nodes`, then `reparent_node` with the page id as `parent_id`.
3. For a component that needs a new variant: `clone_nodes` the whole set, `reparent_node` it to your page,
   and rename it with `update_node` to `<name> (proposed)` straight away, since two sets with one name are
   ambiguous. Add the variant to that copy (`get_jsx`, add the `<Component>`, `render` with `replace_id`).

   A component without variants becomes a set first, on the proposal page and later in the merge: clone it,
   rename the two with `update_node` to `<Property>=<Today>` and `<Property>=<New>`, join them with
   `combine_as_variants` (it needs two), and give the set the component's old name. Properties stay shared,
   and existing instances stay linked and show the first variant. Then change the new variant through the
   whole set, as above.
4. On your screens, use `<Instance of="<name> (proposed)" ...>`.
5. Need a new colour or size? Add a new variable. Changing the value of an existing one changes the
   current screens too.

**Merge**

1. `diff_nodes` from the current screen to the proposed one: it should list your changes and nothing
   else. Anything more, typically something "removed" that you never touched, means the current screen moved
   since you copied it.
2. Add the variant to the real set on `Components`, the same way as above.
3. `reparent_node` new components to `Components`; their instances stay linked.
4. On the proposal's screens, change `of="<name> (proposed)"` to `of="<name>"` (`get_jsx`, `render` with
   `replace_id`), then `delete_nodes` the proposed copy.
5. For each changed screen that hasn't moved: `get_jsx` of the proposed frame, then `render` it with the
   current frame's id as `replace_id`. If it has moved, that would wipe out the other change: replace only the
   layers you changed inside the current screen. For each new screen: `clone_nodes`, then `reparent_node` to
   the current page. Run `arrange`.
6. Rename the page with `update_node`, passing the page id as `id`. There is no separate rename tool.

## Writing JSX

Call `get_authoring_reference` once before your first `render`; it is long, so don't repeat it. The
parts that matter most here:

- It is OpenPencil's own JSX, not React or CSS. No classes, no margins.
- `flex="col"` or `"row"` with `gap` and `p` for layout; `w="fill"` and `h="hug"` instead of guessed
  sizes.
- `designVar('Theme', 'Primary')` uses a variable the document has. `defineVars` creates or updates
  one, so use it only when you are bringing tokens in. `get_jsx` writes variables as `defineVars`;
  when you render that back, keep the values as they are, or you change the token for the whole file.
- `<Instance of="Name">` links to a component. When two components share a name, use the id.
- Icons: `<Icon name="set:name">` from the icon set the product already uses.

```jsx
<Frame name="Archive / Empty" w={360} h={800} flex="col" gap={designVar('Space/m')} bg={designVar('Theme', 'Surface')}>
  <Instance of="Top bar" Title="Archive" />
  <Instance of="Empty state" Title="No archived recipes" Message="Recipes you archive show up here." />
</Frame>
```

## Things that go wrong

- **Overlapping frames**: `render` without `x`/`y` puts frames on top of each other. Run `arrange`
  before you export the page.
- **`Component property name ... is ambiguous`**: separate components with the same property name were
  joined with `combine_as_variants`, and both properties survived. Render them as one `<ComponentSet>`.
- **Clone lands beside its original**, on the original's page. Move it to your page first, then edit.
- **Text cut off or pushed out**: a fixed height somewhere above. Use `h="hug"` rather than hiding the
  overflow.
- **Right in structure, wrong in the picture**: usually a missing font, or white text on white because
  no colour was set. Export and look.
- **A changed component doesn't show in its instances**: seen after changing `spacing` with
  `batch_update`. Bind the value to a variable (`bind_variable`), or re-render the component with
  `replace_id`, then export an instance and look.
- **Huge results**: `get_page_tree` or `get_jsx` on a full page can be very long. Use `depth`,
  `root_id`, or one screen at a time.

## Being a good guest

The user may be working in the app while you draw.

- Don't change their selection, zoom or front tab, unless they ask to be shown something.
- `undo` steps back your own changes and refuses when the last step was theirs. Leave it at that.
- Close only documents you opened, and never discard unsaved changes that aren't yours.
- One agent per design file at a time.
- Keep the file clean: delete your scratch frames and failed attempts before you hand over.

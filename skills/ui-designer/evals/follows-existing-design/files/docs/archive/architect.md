# Archive recipes (approved by the user on 2026-12-20)

People keep recipes they no longer cook. Instead of deleting them they can archive them.

## UI scope
- **Recipes list** (exists): each recipe gets an Archive action besides Delete. After archiving, the
  recipe leaves the list and the user can undo.
- **Archived** (new screen, opened from the Recipes screen): lists archived recipes with name, time and
  servings; each can be restored.

## Technical
`archived` flag on the recipe, filter in the existing list query. No new modules.

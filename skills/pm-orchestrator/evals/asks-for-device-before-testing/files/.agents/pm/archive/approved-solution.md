# Approved solution: archive recipes
Approved: 2026-12-20, "yes, go with swipe"

Swipe a recipe in the list to archive it, with an undo message. Archived recipes get their own
screen, where they can be restored. Uses the existing `RecipeRepository`.

## Acceptance criteria
1. Swiping a recipe removes it from the list and shows "Recipe archived" with Undo.
2. Undo puts it back in the same place.
3. The Archived screen lists archived recipes and can restore one.
4. Archived recipes survive an app restart.

## How to test
View model and repository: unit tests. Swipe, undo and restart: on a device.

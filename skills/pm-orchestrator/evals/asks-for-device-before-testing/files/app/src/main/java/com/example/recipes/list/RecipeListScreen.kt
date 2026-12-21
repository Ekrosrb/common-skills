package com.example.recipes.list

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch

@Composable
fun RecipeListScreen(viewModel: RecipeListViewModel) {
    val recipes by viewModel.recipes.collectAsState(emptyList())
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showArchived by remember { mutableStateOf(false) }
    if (showArchived) return ArchivedScreen(viewModel) { showArchived = false }
    LazyColumn {
        item { TextButton(onClick = { showArchived = true }) { Text("Archived") } }
        items(recipes, key = { it.id }) { recipe ->
            val state = rememberSwipeToDismissBoxState()
            LaunchedEffect(state.currentValue) {
                if (state.currentValue != SwipeToDismissBoxValue.Settled) {
                    viewModel.archive(recipe.id)
                    scope.launch {
                        val result = snackbar.showSnackbar("Recipe archived", actionLabel = "Undo")
                        if (result == SnackbarResult.ActionPerformed) viewModel.restore(recipe.id)
                    }
                }
            }
            SwipeToDismissBox(state, backgroundContent = {}) { ListItem({ Text(recipe.title) }) }
        }
    }
    SnackbarHost(snackbar)
}

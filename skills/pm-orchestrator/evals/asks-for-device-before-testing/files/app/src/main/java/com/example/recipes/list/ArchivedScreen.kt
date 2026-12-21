package com.example.recipes.list

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*

@Composable
fun ArchivedScreen(viewModel: RecipeListViewModel, onBack: () -> Unit) {
    val recipes by viewModel.archived.collectAsState(emptyList())
    LazyColumn {
        item { TextButton(onClick = onBack) { Text("Back") } }
        if (recipes.isEmpty()) item { Text("No archived recipes") }
        items(recipes, key = { it.id }) { recipe ->
            ListItem(
                headlineContent = { Text(recipe.title) },
                trailingContent = { TextButton(onClick = { viewModel.restore(recipe.id) }) { Text("Restore") } },
            )
        }
    }
}

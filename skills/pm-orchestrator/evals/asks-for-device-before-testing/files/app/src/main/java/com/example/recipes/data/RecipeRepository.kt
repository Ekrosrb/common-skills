package com.example.recipes.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

data class Recipe(val id: String, val title: String, val archived: Boolean = false)

class RecipeRepository(context: Context) {
    private val store = RecipeStore(context)
    private val recipes = MutableStateFlow(store.load())

    val active = recipes.map { all -> all.filterNot { it.archived } }
    val archived = recipes.map { all -> all.filter { it.archived } }

    fun setArchived(id: String, archived: Boolean) {
        recipes.value = recipes.value.map { if (it.id == id) it.copy(archived = archived) else it }
        store.save(recipes.value)
    }
}

package com.example.recipes.list

import androidx.lifecycle.ViewModel
import com.example.recipes.data.RecipeRepository

class RecipeListViewModel(private val repository: RecipeRepository) : ViewModel() {
    val recipes = repository.active
    val archived = repository.archived

    fun archive(id: String) = repository.setArchived(id, true)
    fun restore(id: String) = repository.setArchived(id, false)
}

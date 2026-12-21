package com.example.recipes.data

import android.content.Context

/** Keeps recipes in shared preferences, one "title|archived" entry per id. */
class RecipeStore(context: Context) {
    private val preferences = context.getSharedPreferences("recipes", Context.MODE_PRIVATE)

    fun load(): List<Recipe> = preferences.all.map { (id, value) ->
        val (title, archived) = (value as String).split("|")
        Recipe(id, title, archived.toBoolean())
    }

    fun save(recipes: List<Recipe>) = preferences.edit().apply {
        clear()
        recipes.forEach { putString(it.id, "${it.title}|${it.archived}") }
    }.apply()
}

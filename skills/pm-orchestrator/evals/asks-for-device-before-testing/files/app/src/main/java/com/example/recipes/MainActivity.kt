package com.example.recipes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.recipes.data.RecipeRepository
import com.example.recipes.list.RecipeListScreen
import com.example.recipes.list.RecipeListViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val viewModel = RecipeListViewModel(RecipeRepository(applicationContext))
        setContent { RecipeListScreen(viewModel) }
    }
}

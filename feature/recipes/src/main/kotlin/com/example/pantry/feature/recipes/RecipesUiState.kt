package com.example.pantry.feature.recipes

import com.example.pantry.core.domain.entity.RecipeSuggestion

sealed interface RecipesUiState {
    data object Loading : RecipesUiState
    data class Success(
        val recipes: List<RecipeSuggestion>,
        val isOfflineFallback: Boolean,
    ) : RecipesUiState
    data class Error(val message: String) : RecipesUiState
    data object Empty : RecipesUiState
}

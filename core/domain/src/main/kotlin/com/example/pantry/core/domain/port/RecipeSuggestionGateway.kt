package com.example.pantry.core.domain.port

import com.example.pantry.core.domain.entity.RecipeSuggestion

/**
 * Driven port (outbound): produces recipe suggestions from a list of available ingredients.
 * Implemented by SmartRecipeSuggestionGateway (composite: TheMealDB + local fallback) in :core:data.
 */
interface RecipeSuggestionGateway {
    /**
     * Suggest recipes that can be made (fully or partially) from [availableIngredients].
     * Results are expected to be ordered by descending match score.
     * Returns an empty list if no suggestions are available.
     */
    suspend fun suggestRecipes(availableIngredients: List<String>): List<RecipeSuggestion>
}

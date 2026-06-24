package com.example.pantry.core.domain.entity

/**
 * A recipe suggestion produced by the RecipeSuggestionGateway.
 * Contains both matched (available) and missing ingredients for display.
 */
data class RecipeSuggestion(
    val id: String,
    val title: String,
    val thumbnailUrl: String?,
    val matchedIngredients: List<String>,
    val missingIngredients: List<String>,
    val instructions: String?,
    val sourceUrl: String?,
) {
    /** Ratio of matched ingredients to total ingredients. Range: 0.0..1.0 */
    val matchScore: Double
        get() {
            val total = matchedIngredients.size + missingIngredients.size
            return if (total == 0) 0.0 else matchedIngredients.size.toDouble() / total
        }
}

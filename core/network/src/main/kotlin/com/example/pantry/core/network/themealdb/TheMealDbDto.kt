package com.example.pantry.core.network.themealdb

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MealFilterResponse(
    @SerialName("meals") val meals: List<MealSummary>? = null,
)

@Serializable
data class MealSummary(
    @SerialName("idMeal") val id: String,
    @SerialName("strMeal") val name: String,
    @SerialName("strMealThumb") val thumbnailUrl: String,
)

@Serializable
data class MealDetailResponse(
    @SerialName("meals") val meals: List<MealDetail>? = null,
)

/**
 * TheMealDB stores ingredients as 20 individual fields (strIngredient1..20).
 * We map them programmatically.
 */
@Serializable
data class MealDetail(
    @SerialName("idMeal") val id: String,
    @SerialName("strMeal") val name: String,
    @SerialName("strMealThumb") val thumbnailUrl: String? = null,
    @SerialName("strInstructions") val instructions: String? = null,
    @SerialName("strSource") val sourceUrl: String? = null,
    @SerialName("strIngredient1") val ingredient1: String? = null,
    @SerialName("strIngredient2") val ingredient2: String? = null,
    @SerialName("strIngredient3") val ingredient3: String? = null,
    @SerialName("strIngredient4") val ingredient4: String? = null,
    @SerialName("strIngredient5") val ingredient5: String? = null,
    @SerialName("strIngredient6") val ingredient6: String? = null,
    @SerialName("strIngredient7") val ingredient7: String? = null,
    @SerialName("strIngredient8") val ingredient8: String? = null,
    @SerialName("strIngredient9") val ingredient9: String? = null,
    @SerialName("strIngredient10") val ingredient10: String? = null,
    @SerialName("strIngredient11") val ingredient11: String? = null,
    @SerialName("strIngredient12") val ingredient12: String? = null,
    @SerialName("strIngredient13") val ingredient13: String? = null,
    @SerialName("strIngredient14") val ingredient14: String? = null,
    @SerialName("strIngredient15") val ingredient15: String? = null,
    @SerialName("strIngredient16") val ingredient16: String? = null,
    @SerialName("strIngredient17") val ingredient17: String? = null,
    @SerialName("strIngredient18") val ingredient18: String? = null,
    @SerialName("strIngredient19") val ingredient19: String? = null,
    @SerialName("strIngredient20") val ingredient20: String? = null,
) {
    /** Returns all non-blank ingredient names as a list. */
    fun allIngredients(): List<String> = listOfNotNull(
        ingredient1, ingredient2, ingredient3, ingredient4, ingredient5,
        ingredient6, ingredient7, ingredient8, ingredient9, ingredient10,
        ingredient11, ingredient12, ingredient13, ingredient14, ingredient15,
        ingredient16, ingredient17, ingredient18, ingredient19, ingredient20,
    ).filter { it.isNotBlank() }
}

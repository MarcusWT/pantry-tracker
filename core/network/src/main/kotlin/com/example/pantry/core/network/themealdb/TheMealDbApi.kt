package com.example.pantry.core.network.themealdb

import retrofit2.http.GET
import retrofit2.http.Query

interface TheMealDbApi {
    /**
     * Filter meals by a single ingredient name.
     * Returns a list of meal summaries (id, name, thumbnail).
     */
    @GET("filter.php")
    suspend fun filterByIngredient(@Query("i") ingredient: String): MealFilterResponse

    /**
     * Fetch full meal detail including ingredients and cooking instructions.
     */
    @GET("lookup.php")
    suspend fun lookupMealById(@Query("i") mealId: String): MealDetailResponse

    companion object {
        const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"
    }
}

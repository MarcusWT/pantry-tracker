package com.example.pantry.core.data.gateway

import android.content.Context
import com.example.pantry.core.domain.entity.RecipeSuggestion
import com.example.pantry.core.domain.port.RecipeSuggestionGateway
import com.example.pantry.core.network.themealdb.MealDetail
import com.example.pantry.core.network.themealdb.TheMealDbApi
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Secondary adapter: implements [RecipeSuggestionGateway] with a two-tier strategy:
 * 1. Primary: TheMealDB API (online)
 * 2. Fallback: Bundled local recipe JSON (offline)
 *
 * Queries the top [MAX_INGREDIENTS_TO_QUERY] ingredients from the pantry list, fetches matching
 * meals, deduplicates by meal ID, then fetches full details for the top results.
 */
class SmartRecipeSuggestionGateway(
    private val api: TheMealDbApi,
    private val context: Context,
    private val dispatcher: CoroutineDispatcher,
) : RecipeSuggestionGateway {

    companion object {
        private const val MAX_INGREDIENTS_TO_QUERY = 5
        private const val MAX_RESULTS = 10
        private const val MIN_MATCH_SCORE = 0.3
    }

    override suspend fun suggestRecipes(availableIngredients: List<String>): List<RecipeSuggestion> =
        withContext(dispatcher) {
            runCatching { fetchFromApi(availableIngredients) }
                .getOrElse { fetchFromLocalFallback(availableIngredients) }
        }

    private suspend fun fetchFromApi(ingredients: List<String>): List<RecipeSuggestion> {
        val queryIngredients = ingredients.take(MAX_INGREDIENTS_TO_QUERY)

        // Fan out: query TheMealDB for each ingredient in parallel
        val mealIdSets = coroutineScope {
            queryIngredients.map { ingredient ->
                async {
                    runCatching {
                        api.filterByIngredient(ingredient).meals?.map { it.id }.orEmpty()
                    }.getOrElse { emptyList() }
                }
            }.awaitAll()
        }

        // Score each meal ID by how many ingredient queries returned it
        val mealScores = mutableMapOf<String, Int>()
        mealIdSets.forEach { ids ->
            ids.forEach { id -> mealScores[id] = (mealScores[id] ?: 0) + 1 }
        }

        // Take top 10 by score for detail lookup
        val topMealIds = mealScores.entries
            .sortedByDescending { it.value }
            .take(MAX_RESULTS)
            .map { it.key }

        // Fetch full details in parallel
        val details = coroutineScope {
            topMealIds.map { mealId ->
                async {
                    runCatching {
                        api.lookupMealById(mealId).meals?.firstOrNull()
                    }.getOrNull()
                }
            }.awaitAll().filterNotNull()
        }

        return details.map { detail ->
            detail.toRecipeSuggestion(ingredients)
        }.filter { it.matchScore >= MIN_MATCH_SCORE }
            .sortedByDescending { it.matchScore }
    }

    private fun fetchFromLocalFallback(ingredients: List<String>): List<RecipeSuggestion> {
        val json = Json { ignoreUnknownKeys = true }
        val raw = context.assets.open("recipes.json").bufferedReader().readText()
        val recipes = json.decodeFromString<List<LocalRecipe>>(raw)

        return recipes
            .map { recipe ->
                val allIngredients = recipe.ingredients.map { it.lowercase() }
                val matched = ingredients.filter { pantryItem ->
                    allIngredients.any { it.contains(pantryItem) || pantryItem.contains(it) }
                }
                val missing = allIngredients.filter { recipeIng ->
                    ingredients.none { it.contains(recipeIng) || recipeIng.contains(it) }
                }
                RecipeSuggestion(
                    id = recipe.id,
                    title = recipe.title,
                    thumbnailUrl = null,
                    matchedIngredients = matched,
                    missingIngredients = missing,
                    instructions = recipe.instructions,
                    sourceUrl = null,
                )
            }
            .filter { it.matchScore >= MIN_MATCH_SCORE }
            .sortedByDescending { it.matchScore }
            .take(MAX_RESULTS)
    }

    private fun MealDetail.toRecipeSuggestion(availableIngredients: List<String>): RecipeSuggestion {
        val allIngredients = allIngredients().map { it.lowercase() }
        val matched = availableIngredients.filter { pantryItem ->
            allIngredients.any { it.contains(pantryItem) || pantryItem.contains(it) }
        }
        val missing = allIngredients.filter { recipeIng ->
            availableIngredients.none { it.contains(recipeIng) || recipeIng.contains(it) }
        }

        return RecipeSuggestion(
            id = id,
            title = name,
            thumbnailUrl = thumbnailUrl,
            matchedIngredients = matched,
            missingIngredients = missing,
            instructions = instructions,
            sourceUrl = sourceUrl,
        )
    }

    @Serializable
    private data class LocalRecipe(
        val id: String,
        val title: String,
        val ingredients: List<String>,
        val instructions: String,
    )
}

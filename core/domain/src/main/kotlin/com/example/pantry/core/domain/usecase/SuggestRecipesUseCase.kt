package com.example.pantry.core.domain.usecase

import com.example.pantry.core.domain.entity.RecipeSuggestion
import com.example.pantry.core.domain.port.PantryItemRepository
import com.example.pantry.core.domain.port.RecipeSuggestionGateway
import kotlinx.coroutines.flow.first
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Use case: fetch recipe suggestions based on current pantry contents.
 * Prioritises ingredients from items that are expiring soon so those are
 * used first in the suggestions query.
 */
class SuggestRecipesUseCase(
    private val pantryRepository: PantryItemRepository,
    private val recipeSuggestionGateway: RecipeSuggestionGateway,
    private val clock: Clock = Clock.System,
) {
    suspend operator fun invoke(): List<RecipeSuggestion> {
        val today: LocalDate = clock.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date

        val allItems = pantryRepository.observeAll().first()

        // Sort ingredients so expiring-soon items appear first (gateway uses first N items)
        val sortedIngredients = allItems
            .sortedWith(
                compareBy(
                    // Items expiring within 3 days get priority
                    { item ->
                        val daysLeft = item.bestBeforeDate?.let {
                            it.toEpochDays() - today.toEpochDays()
                        } ?: Long.MAX_VALUE
                        daysLeft
                    },
                    { it.name }
                )
            )
            .map { it.name.lowercase().trim() }
            .distinct()

        return recipeSuggestionGateway.suggestRecipes(sortedIngredients)
    }
}

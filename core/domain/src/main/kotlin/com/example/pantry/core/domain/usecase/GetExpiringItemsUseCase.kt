package com.example.pantry.core.domain.usecase

import com.example.pantry.core.domain.entity.PantryItem
import com.example.pantry.core.domain.port.PantryItemRepository
import com.example.pantry.core.domain.port.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest

/**
 * Use case: observe items that are expiring within the user's configured warning threshold.
 * The stream automatically updates when either the pantry items or the preference changes.
 */
class GetExpiringItemsUseCase(
    private val pantryRepository: PantryItemRepository,
    private val preferencesRepository: UserPreferencesRepository,
) {
    operator fun invoke(): Flow<List<PantryItem>> =
        preferencesRepository.observeExpiryWarningDays().flatMapLatest { days ->
            pantryRepository.observeExpiringSoon(withinDays = days)
        }
}

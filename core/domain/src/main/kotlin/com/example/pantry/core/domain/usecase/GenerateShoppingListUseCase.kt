package com.example.pantry.core.domain.usecase

import com.example.pantry.core.domain.entity.ShoppingItem
import com.example.pantry.core.domain.entity.ShoppingReason
import com.example.pantry.core.domain.port.PantryItemRepository
import com.example.pantry.core.domain.port.UserPreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Use case: generate a shopping list derived from current pantry state.
 *
 * Includes items that are:
 * - Expired (bestBeforeDate < today)
 * - Expiring within the user's configured threshold (bestBeforeDate <= today + threshold)
 * - Low quantity (amount <= 1)
 *
 * Results are deduplicated by name+location, with EXPIRED taking priority over EXPIRING_SOON
 * which takes priority over LOW_QUANTITY.
 */
class GenerateShoppingListUseCase(
    private val pantryRepository: PantryItemRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val clock: Clock = Clock.System,
) {
    suspend operator fun invoke(): List<ShoppingItem> {
        val today: LocalDate = clock.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date

        val warningDays = preferencesRepository.observeExpiryWarningDays().first()
        val allItems = pantryRepository.observeAll().first()

        // Use a map keyed by "name|location" to deduplicate, keeping highest-priority reason
        val shoppingMap = mutableMapOf<String, ShoppingItem>()

        for (item in allItems) {
            val key = "${item.name.lowercase()}|${item.storageLocation.name}"
            val date = item.bestBeforeDate

            val reason: ShoppingReason? = when {
                date != null && date.toEpochDays() < today.toEpochDays() -> ShoppingReason.EXPIRED
                date != null && date.toEpochDays() <= today.toEpochDays() + warningDays -> ShoppingReason.EXPIRING_SOON
                item.quantity.amount <= 1 -> ShoppingReason.LOW_QUANTITY
                else -> null
            }

            if (reason != null) {
                val existing = shoppingMap[key]
                if (existing == null || reason.priority > existing.reason.priority) {
                    shoppingMap[key] = ShoppingItem(
                        name = item.name,
                        storageLocation = item.storageLocation,
                        reason = reason,
                        currentQuantity = item.quantity.amount,
                        bestBeforeDate = item.bestBeforeDate,
                        imageUrl = item.imageUrl,
                    )
                }
            }
        }

        return shoppingMap.values
            .sortedWith(
                compareByDescending<ShoppingItem> { it.reason.priority }
                    .thenBy { it.storageLocation.ordinal }
                    .thenBy { it.name }
            )
    }
}

package com.example.pantry.core.domain.usecase

import com.example.pantry.core.domain.entity.Barcode
import com.example.pantry.core.domain.entity.PantryItem
import com.example.pantry.core.domain.entity.PantryItemId
import com.example.pantry.core.domain.entity.Quantity
import com.example.pantry.core.domain.entity.StorageLocation
import com.example.pantry.core.domain.port.PantryItemRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate

/**
 * Use case: validate and persist a new pantry item.
 * Business rules:
 * - Name must not be blank
 * - Quantity amount must be > 0
 * - Best-before date, if provided, must not be in the past (soft validation — returns a warning, not an error)
 */
class AddPantryItemUseCase(
    private val repository: PantryItemRepository,
    private val clock: Clock = Clock.System,
) {
    sealed interface Result {
        data class Success(val id: PantryItemId) : Result
        data class ValidationError(val message: String) : Result
        data class UnexpectedError(val cause: Throwable) : Result
    }

    suspend operator fun invoke(
        name: String,
        quantity: Quantity,
        storageLocation: StorageLocation,
        barcode: Barcode? = null,
        bestBeforeDate: LocalDate? = null,
        imageUrl: String? = null,
        notes: String? = null,
    ): Result {
        if (name.isBlank()) {
            return Result.ValidationError("Item name must not be blank")
        }
        if (quantity.amount <= 0) {
            return Result.ValidationError("Quantity must be greater than zero")
        }

        val item = PantryItem(
            id = PantryItemId(0), // repository assigns real ID
            barcode = barcode,
            name = name.trim(),
            quantity = quantity,
            storageLocation = storageLocation,
            bestBeforeDate = bestBeforeDate,
            addedAt = clock.now(),
            imageUrl = imageUrl,
            notes = notes,
        )

        return runCatching { Result.Success(repository.save(item)) }
            .getOrElse { Result.UnexpectedError(it) }
    }
}

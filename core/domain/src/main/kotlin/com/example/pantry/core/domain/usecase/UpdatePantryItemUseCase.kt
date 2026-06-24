package com.example.pantry.core.domain.usecase

import com.example.pantry.core.domain.entity.PantryItem
import com.example.pantry.core.domain.entity.PantryItemId
import com.example.pantry.core.domain.port.PantryItemRepository

/**
 * Use case: update an existing pantry item with new values.
 * Business rules mirror AddPantryItemUseCase: name must not be blank, quantity > 0.
 */
class UpdatePantryItemUseCase(
    private val repository: PantryItemRepository,
) {
    sealed interface Result {
        data object Success : Result
        data class ValidationError(val message: String) : Result
        data class NotFound(val id: PantryItemId) : Result
        data class UnexpectedError(val cause: Throwable) : Result
    }

    suspend operator fun invoke(item: PantryItem): Result {
        if (item.name.isBlank()) {
            return Result.ValidationError("Item name must not be blank")
        }
        if (item.quantity.amount <= 0) {
            return Result.ValidationError("Quantity must be greater than zero")
        }

        val existing = repository.getById(item.id)
            ?: return Result.NotFound(item.id)

        return runCatching {
            repository.update(item.copy(addedAt = existing.addedAt)) // preserve original addedAt
            Result.Success
        }.getOrElse { Result.UnexpectedError(it) }
    }
}

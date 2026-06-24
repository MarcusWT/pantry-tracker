package com.example.pantry.core.domain.usecase

import com.example.pantry.core.domain.entity.PantryItemId
import com.example.pantry.core.domain.port.PantryItemRepository

/** Use case: remove a pantry item by ID. */
class DeletePantryItemUseCase(
    private val repository: PantryItemRepository,
) {
    suspend operator fun invoke(id: PantryItemId) {
        repository.delete(id)
    }
}

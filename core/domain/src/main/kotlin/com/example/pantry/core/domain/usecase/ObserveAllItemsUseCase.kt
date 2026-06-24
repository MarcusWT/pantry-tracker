package com.example.pantry.core.domain.usecase

import com.example.pantry.core.domain.entity.PantryItem
import com.example.pantry.core.domain.port.PantryItemRepository
import kotlinx.coroutines.flow.Flow

/** Use case: observe all pantry items as a reactive stream, sorted by best-before date ascending. */
class ObserveAllItemsUseCase(
    private val repository: PantryItemRepository,
) {
    operator fun invoke(): Flow<List<PantryItem>> = repository.observeAll()
}

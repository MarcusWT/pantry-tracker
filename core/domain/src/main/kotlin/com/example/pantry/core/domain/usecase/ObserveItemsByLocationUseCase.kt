package com.example.pantry.core.domain.usecase

import com.example.pantry.core.domain.entity.PantryItem
import com.example.pantry.core.domain.entity.StorageLocation
import com.example.pantry.core.domain.port.PantryItemRepository
import kotlinx.coroutines.flow.Flow

/** Use case: observe items in a single storage location as a reactive stream. */
class ObserveItemsByLocationUseCase(
    private val repository: PantryItemRepository,
) {
    operator fun invoke(location: StorageLocation): Flow<List<PantryItem>> =
        repository.observeByLocation(location)
}

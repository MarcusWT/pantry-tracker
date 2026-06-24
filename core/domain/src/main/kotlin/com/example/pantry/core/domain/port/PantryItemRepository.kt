package com.example.pantry.core.domain.port

import com.example.pantry.core.domain.entity.PantryItem
import com.example.pantry.core.domain.entity.PantryItemId
import com.example.pantry.core.domain.entity.StorageLocation
import kotlinx.coroutines.flow.Flow

/**
 * Driven port (outbound): defines all persistence operations for pantry items.
 * Implemented by RoomPantryItemRepository in :core:data.
 */
interface PantryItemRepository {
    /** Observe all items across all storage locations, sorted by best-before date ascending (nulls last). */
    fun observeAll(): Flow<List<PantryItem>>

    /** Observe items filtered to a single storage location. */
    fun observeByLocation(location: StorageLocation): Flow<List<PantryItem>>

    /**
     * Observe items whose best-before date is non-null and within [withinDays] days from today.
     * Includes already-expired items (where bestBeforeDate < today).
     */
    fun observeExpiringSoon(withinDays: Int): Flow<List<PantryItem>>

    /** Return a single item by ID, or null if not found. */
    suspend fun getById(id: PantryItemId): PantryItem?

    /**
     * Persist a new item. The [PantryItem.id] value is ignored; the repository
     * assigns a new ID and returns it.
     */
    suspend fun save(item: PantryItem): PantryItemId

    /** Update an existing item. The item must already exist (matched by ID). */
    suspend fun update(item: PantryItem)

    /** Delete an item by its ID. No-op if the ID does not exist. */
    suspend fun delete(id: PantryItemId)
}

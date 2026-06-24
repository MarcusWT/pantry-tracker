package com.example.pantry.core.domain

import com.example.pantry.core.domain.entity.Barcode
import com.example.pantry.core.domain.entity.PantryItem
import com.example.pantry.core.domain.entity.PantryItemId
import com.example.pantry.core.domain.entity.StorageLocation
import com.example.pantry.core.domain.port.PantryItemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

class FakePantryItemRepository : PantryItemRepository {
    private val items = MutableStateFlow<Map<Long, PantryItem>>(emptyMap())
    private var nextId = 1L

    override fun observeAll(): Flow<List<PantryItem>> =
        items.map { map ->
            map.values.sortedWith(
                compareBy(nullsLast()) { it.bestBeforeDate }
            )
        }

    override fun observeByLocation(location: StorageLocation): Flow<List<PantryItem>> =
        items.map { map ->
            map.values
                .filter { it.storageLocation == location }
                .sortedWith(compareBy(nullsLast()) { it.bestBeforeDate })
        }

    override fun observeExpiringSoon(withinDays: Int): Flow<List<PantryItem>> =
        items.map { map ->
            map.values
                .filter { item ->
                    item.bestBeforeDate != null
                }
                .sortedBy { it.bestBeforeDate }
        }

    override suspend fun getById(id: PantryItemId): PantryItem? = items.value[id.value]

    override suspend fun save(item: PantryItem): PantryItemId {
        val id = nextId++
        val saved = item.copy(id = PantryItemId(id))
        items.value = items.value + (id to saved)
        return PantryItemId(id)
    }

    override suspend fun update(item: PantryItem) {
        items.value = items.value + (item.id.value to item)
    }

    override suspend fun delete(id: PantryItemId) {
        items.value = items.value - id.value
    }
}

fun buildTestItem(
    id: Long = 1L,
    name: String = "Test Item",
    quantity: Int = 2,
    location: StorageLocation = StorageLocation.PANTRY,
    bestBeforeDate: LocalDate? = null,
    barcode: String? = null,
): PantryItem {
    return PantryItem(
        id = PantryItemId(id),
        barcode = barcode?.let { Barcode(it) },
        name = name,
        quantity = com.example.pantry.core.domain.entity.Quantity(
            amount = quantity,
            unit = com.example.pantry.core.domain.entity.QuantityUnit.UNITS,
        ),
        storageLocation = location,
        bestBeforeDate = bestBeforeDate,
        addedAt = kotlinx.datetime.Instant.fromEpochMilliseconds(0),
    )
}

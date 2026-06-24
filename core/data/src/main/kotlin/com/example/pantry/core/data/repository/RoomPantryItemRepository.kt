package com.example.pantry.core.data.repository

import com.example.pantry.core.database.EntityMappers
import com.example.pantry.core.database.PantryItemDao
import com.example.pantry.core.domain.entity.PantryItem
import com.example.pantry.core.domain.entity.PantryItemId
import com.example.pantry.core.domain.entity.StorageLocation
import com.example.pantry.core.domain.port.PantryItemRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Secondary adapter: implements the [PantryItemRepository] domain port using Room.
 */
class RoomPantryItemRepository(
    private val dao: PantryItemDao,
    private val dispatcher: CoroutineDispatcher,
    private val clock: Clock = Clock.System,
) : PantryItemRepository {

    override fun observeAll(): Flow<List<PantryItem>> =
        dao.observeAll()
            .map { entities -> entities.map(EntityMappers::toDomain) }
            .flowOn(dispatcher)

    override fun observeByLocation(location: StorageLocation): Flow<List<PantryItem>> =
        dao.observeByLocation(location.name)
            .map { entities -> entities.map(EntityMappers::toDomain) }
            .flowOn(dispatcher)

    override fun observeExpiringSoon(withinDays: Int): Flow<List<PantryItem>> {
        val today: LocalDate = clock.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date
        val cutoffEpochDay = today.toEpochDays().toLong() + withinDays
        return dao.observeExpiringSoon(cutoffEpochDay)
            .map { entities -> entities.map(EntityMappers::toDomain) }
            .flowOn(dispatcher)
    }

    override suspend fun getById(id: PantryItemId): PantryItem? =
        withContext(dispatcher) {
            dao.getById(id.value)?.let(EntityMappers::toDomain)
        }

    override suspend fun save(item: PantryItem): PantryItemId =
        withContext(dispatcher) {
            val generatedId = dao.insert(EntityMappers.toEntity(item).copy(id = 0))
            PantryItemId(generatedId)
        }

    override suspend fun update(item: PantryItem) =
        withContext(dispatcher) {
            dao.update(EntityMappers.toEntity(item))
        }

    override suspend fun delete(id: PantryItemId) =
        withContext(dispatcher) {
            dao.deleteById(id.value)
        }
}

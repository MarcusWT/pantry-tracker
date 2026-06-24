package com.example.pantry.feature.pantrylist

import app.cash.turbine.test
import com.example.pantry.core.domain.entity.Barcode
import com.example.pantry.core.domain.entity.PantryItem
import com.example.pantry.core.domain.entity.PantryItemId
import com.example.pantry.core.domain.entity.Quantity
import com.example.pantry.core.domain.entity.QuantityUnit
import com.example.pantry.core.domain.entity.StorageLocation
import com.example.pantry.core.domain.port.PantryItemRepository
import com.example.pantry.core.domain.port.UserPreferencesRepository
import com.example.pantry.core.domain.usecase.AddPantryItemUseCase
import com.example.pantry.core.domain.usecase.DeletePantryItemUseCase
import com.example.pantry.core.domain.usecase.GetExpiringItemsUseCase
import com.example.pantry.core.domain.usecase.ObserveAllItemsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.Instant
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PantryListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var fakeRepository: FakePantryItemRepositoryForVm
    private lateinit var fakePrefs: FakeUserPreferencesRepositoryForVm
    private lateinit var viewModel: PantryListViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakePantryItemRepositoryForVm()
        fakePrefs = FakeUserPreferencesRepositoryForVm()

        val observeAllItems = ObserveAllItemsUseCase(fakeRepository)
        val getExpiringItems = GetExpiringItemsUseCase(fakeRepository, fakePrefs)
        val deleteItem = DeletePantryItemUseCase(fakeRepository)
        val addItem = AddPantryItemUseCase(fakeRepository)

        viewModel = PantryListViewModel(
            observeAllItems = observeAllItems,
            getExpiringItems = getExpiringItems,
            deleteItem = deleteItem,
            addItem = addItem,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Loading`() {
        val state = viewModel.uiState.value
        assertTrue("Expected Loading, got $state", state is PantryListUiState.Loading)
    }

    @Test
    fun `emits Success state when items flow emits`() = runTest {
        viewModel.uiState.test {
            // Initial emission is Loading
            assertEquals(PantryListUiState.Loading, awaitItem())

            // Add an item to trigger a new emission
            fakeRepository.emitItems(
                listOf(
                    buildPantryItem(id = 1L, name = "Milk", location = StorageLocation.FRIDGE),
                )
            )

            testDispatcher.scheduler.advanceUntilIdle()

            val successState = awaitItem()
            assertTrue("Expected Success, got $successState", successState is PantryListUiState.Success)
            successState as PantryListUiState.Success

            val fridgeItems = successState.itemsByLocation[StorageLocation.FRIDGE]
            assertEquals(1, fridgeItems?.size)
            assertEquals("Milk", fridgeItems?.first()?.name)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `deleteItem triggers DeletePantryItemUseCase`() = runTest {
        // Seed an item
        val item = buildPantryItem(id = 1L, name = "Eggs", location = StorageLocation.PANTRY)
        fakeRepository.emitItems(listOf(item))
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.deleteItem(1L)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue("Item should have been deleted", fakeRepository.getById(PantryItemId(1L)) == null)
    }

    // --- Fakes scoped to this test file ---

    private class FakePantryItemRepositoryForVm : PantryItemRepository {
        private val itemsFlow = MutableStateFlow<List<PantryItem>>(emptyList())
        private val itemsMap = mutableMapOf<Long, PantryItem>()
        private var nextId = 1L

        fun emitItems(items: List<PantryItem>) {
            items.forEach { itemsMap[it.id.value] = it }
            itemsFlow.value = itemsMap.values.toList()
        }

        override fun observeAll(): Flow<List<PantryItem>> = itemsFlow

        override fun observeByLocation(location: StorageLocation): Flow<List<PantryItem>> =
            itemsFlow.map { list -> list.filter { it.storageLocation == location } }

        override fun observeExpiringSoon(withinDays: Int): Flow<List<PantryItem>> =
            itemsFlow.map { list -> list.filter { it.bestBeforeDate != null } }

        override suspend fun getById(id: PantryItemId): PantryItem? = itemsMap[id.value]

        override suspend fun save(item: PantryItem): PantryItemId {
            val id = nextId++
            val saved = item.copy(id = PantryItemId(id))
            itemsMap[id] = saved
            itemsFlow.value = itemsMap.values.toList()
            return PantryItemId(id)
        }

        override suspend fun update(item: PantryItem) {
            itemsMap[item.id.value] = item
            itemsFlow.value = itemsMap.values.toList()
        }

        override suspend fun delete(id: PantryItemId) {
            itemsMap.remove(id.value)
            itemsFlow.value = itemsMap.values.toList()
        }
    }

    private class FakeUserPreferencesRepositoryForVm : UserPreferencesRepository {
        private val warningDays = MutableStateFlow(3)
        private val notificationHour = MutableStateFlow(9)
        private val notificationEnabled = MutableStateFlow(true)

        override fun observeExpiryWarningDays(): Flow<Int> = warningDays
        override fun observeNotificationHour(): Flow<Int> = notificationHour
        override fun observeNotificationEnabled(): Flow<Boolean> = notificationEnabled
        override suspend fun setExpiryWarningDays(days: Int) { warningDays.value = days }
        override suspend fun setNotificationHour(hour: Int) { notificationHour.value = hour }
        override suspend fun setNotificationEnabled(enabled: Boolean) { notificationEnabled.value = enabled }
    }

    private fun buildPantryItem(
        id: Long = 1L,
        name: String = "Test",
        location: StorageLocation = StorageLocation.PANTRY,
    ) = PantryItem(
        id = PantryItemId(id),
        barcode = null,
        name = name,
        quantity = Quantity(amount = 1, unit = QuantityUnit.UNITS),
        storageLocation = location,
        bestBeforeDate = null,
        addedAt = Instant.fromEpochMilliseconds(0),
    )
}

package com.example.pantry.core.domain.usecase

import com.example.pantry.core.domain.FakePantryItemRepository
import com.example.pantry.core.domain.FakeUserPreferencesRepository
import com.example.pantry.core.domain.buildTestItem
import com.example.pantry.core.domain.entity.ShoppingReason
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GenerateShoppingListUseCaseTest {

    private lateinit var pantryRepository: FakePantryItemRepository
    private lateinit var preferencesRepository: FakeUserPreferencesRepository
    private lateinit var useCase: GenerateShoppingListUseCase

    private val today: LocalDate = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date

    @Before
    fun setUp() {
        pantryRepository = FakePantryItemRepository()
        preferencesRepository = FakeUserPreferencesRepository()
        useCase = GenerateShoppingListUseCase(pantryRepository, preferencesRepository)
    }

    @Test
    fun `expired item appears with EXPIRED reason`() = runTest {
        val yesterday = LocalDate(today.year, today.month, today.dayOfMonth - 1)
        pantryRepository.save(buildTestItem(name = "Old Milk", bestBeforeDate = yesterday, quantity = 2))

        val result = useCase()

        assertEquals(1, result.size)
        assertEquals("Old Milk", result[0].name)
        assertEquals(ShoppingReason.EXPIRED, result[0].reason)
    }

    @Test
    fun `item expiring within warning threshold appears with EXPIRING_SOON reason`() = runTest {
        preferencesRepository.setExpiryWarningDays(3)
        val soon = LocalDate(today.year, today.month, today.dayOfMonth + 2)
        pantryRepository.save(buildTestItem(name = "Yoghurt", bestBeforeDate = soon, quantity = 2))

        val result = useCase()

        assertEquals(1, result.size)
        assertEquals(ShoppingReason.EXPIRING_SOON, result[0].reason)
    }

    @Test
    fun `item with quantity 1 appears with LOW_QUANTITY reason`() = runTest {
        pantryRepository.save(buildTestItem(name = "Salt", quantity = 1))

        val result = useCase()

        assertEquals(1, result.size)
        assertEquals(ShoppingReason.LOW_QUANTITY, result[0].reason)
    }

    @Test
    fun `item with sufficient quantity and no expiry does not appear`() = runTest {
        pantryRepository.save(buildTestItem(name = "Pasta", quantity = 5))

        val result = useCase()

        assertTrue(result.isEmpty())
    }

    @Test
    fun `EXPIRED takes priority over LOW_QUANTITY for same item`() = runTest {
        val yesterday = LocalDate(today.year, today.month, today.dayOfMonth - 1)
        pantryRepository.save(buildTestItem(name = "Cheese", bestBeforeDate = yesterday, quantity = 1))

        val result = useCase()

        assertEquals(1, result.size)
        assertEquals(ShoppingReason.EXPIRED, result[0].reason)
    }
}

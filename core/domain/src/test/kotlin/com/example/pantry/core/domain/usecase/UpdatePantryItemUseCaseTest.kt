package com.example.pantry.core.domain.usecase

import com.example.pantry.core.domain.FakePantryItemRepository
import com.example.pantry.core.domain.buildTestItem
import com.example.pantry.core.domain.entity.PantryItemId
import com.example.pantry.core.domain.entity.Quantity
import com.example.pantry.core.domain.entity.QuantityUnit
import com.example.pantry.core.domain.entity.StorageLocation
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UpdatePantryItemUseCaseTest {

    private lateinit var repository: FakePantryItemRepository
    private lateinit var useCase: UpdatePantryItemUseCase

    @Before
    fun setUp() {
        repository = FakePantryItemRepository()
        useCase = UpdatePantryItemUseCase(repository)
    }

    @Test
    fun `updating existing item persists changes`() = runTest {
        val id = repository.save(buildTestItem(name = "Bread", quantity = 2))
        val item = repository.getById(id)!!.copy(
            name = "Sourdough Bread",
            quantity = Quantity(3, QuantityUnit.UNITS),
        )

        val result = useCase(item)

        assertTrue(result is UpdatePantryItemUseCase.Result.Success)
        val updated = repository.getById(id)
        assertEquals("Sourdough Bread", updated?.name)
        assertEquals(3, updated?.quantity?.amount)
    }

    @Test
    fun `updating non-existent item returns NotFound`() = runTest {
        val item = buildTestItem(id = 999L)

        val result = useCase(item)

        assertTrue(result is UpdatePantryItemUseCase.Result.NotFound)
    }

    @Test
    fun `updating with blank name returns ValidationError`() = runTest {
        val id = repository.save(buildTestItem(name = "Eggs"))
        val item = repository.getById(id)!!.copy(name = "")

        val result = useCase(item)

        assertTrue(result is UpdatePantryItemUseCase.Result.ValidationError)
    }

    @Test
    fun `update preserves original addedAt timestamp`() = runTest {
        val id = repository.save(buildTestItem(name = "Butter"))
        val original = repository.getById(id)!!
        val modified = original.copy(name = "Unsalted Butter")

        useCase(modified)

        val updated = repository.getById(id)!!
        assertEquals(original.addedAt, updated.addedAt)
    }
}

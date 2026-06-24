package com.example.pantry.core.domain.usecase

import com.example.pantry.core.domain.FakePantryItemRepository
import com.example.pantry.core.domain.entity.Quantity
import com.example.pantry.core.domain.entity.QuantityUnit
import com.example.pantry.core.domain.entity.StorageLocation
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AddPantryItemUseCaseTest {

    private lateinit var repository: FakePantryItemRepository
    private lateinit var useCase: AddPantryItemUseCase

    @Before
    fun setUp() {
        repository = FakePantryItemRepository()
        useCase = AddPantryItemUseCase(repository)
    }

    @Test
    fun `invoke with valid inputs returns Success with assigned ID`() = runTest {
        val result = useCase(
            name = "Milk",
            quantity = Quantity(2, QuantityUnit.LITRES),
            storageLocation = StorageLocation.FRIDGE,
        )

        assertTrue(result is AddPantryItemUseCase.Result.Success)
        val saved = repository.getById((result as AddPantryItemUseCase.Result.Success).id)
        assertEquals("Milk", saved?.name)
        assertEquals(2, saved?.quantity?.amount)
        assertEquals(StorageLocation.FRIDGE, saved?.storageLocation)
    }

    @Test
    fun `invoke with blank name returns ValidationError`() = runTest {
        val result = useCase(
            name = "   ",
            quantity = Quantity(1, QuantityUnit.UNITS),
            storageLocation = StorageLocation.PANTRY,
        )

        assertTrue(result is AddPantryItemUseCase.Result.ValidationError)
        assertEquals("Item name must not be blank", (result as AddPantryItemUseCase.Result.ValidationError).message)
    }

    @Test
    fun `invoke with zero quantity returns ValidationError`() = runTest {
        val result = useCase(
            name = "Cheese",
            quantity = Quantity(0, QuantityUnit.GRAMS),
            storageLocation = StorageLocation.FRIDGE,
        )

        assertTrue(result is AddPantryItemUseCase.Result.ValidationError)
    }

    @Test
    fun `invoke with negative quantity returns ValidationError`() = runTest {
        val result = useCase(
            name = "Cheese",
            quantity = Quantity(-1, QuantityUnit.GRAMS),
            storageLocation = StorageLocation.FRIDGE,
        )

        assertTrue(result is AddPantryItemUseCase.Result.ValidationError)
    }

    @Test
    fun `invoke trims whitespace from name`() = runTest {
        val result = useCase(
            name = "  Butter  ",
            quantity = Quantity(1, QuantityUnit.UNITS),
            storageLocation = StorageLocation.FRIDGE,
        )

        val saved = repository.getById((result as AddPantryItemUseCase.Result.Success).id)
        assertEquals("Butter", saved?.name)
    }
}

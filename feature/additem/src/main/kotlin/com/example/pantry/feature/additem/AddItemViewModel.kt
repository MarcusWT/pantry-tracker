package com.example.pantry.feature.additem

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pantry.core.domain.entity.Barcode
import com.example.pantry.core.domain.entity.Quantity
import com.example.pantry.core.domain.entity.QuantityUnit
import com.example.pantry.core.domain.entity.StorageLocation
import com.example.pantry.core.domain.usecase.AddPantryItemUseCase
import com.example.pantry.core.domain.usecase.LookupProductUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import javax.inject.Inject

@HiltViewModel
class AddItemViewModel @Inject constructor(
    private val addPantryItemUseCase: AddPantryItemUseCase,
    private val lookupProductUseCase: LookupProductUseCase,
) : ViewModel() {

    var formState: AddItemFormState by mutableStateOf(AddItemFormState())
        private set

    var barcodeScanState: BarcodeScanUiState by mutableStateOf(BarcodeScanUiState.Idle)
        private set

    var saveResult: SaveResult by mutableStateOf(SaveResult.Idle)
        private set

    fun updateName(name: String) {
        formState = formState.copy(name = name, nameError = null)
    }

    fun updateQuantityAmount(amount: String) {
        formState = formState.copy(quantityAmount = amount, quantityError = null)
    }

    fun updateQuantityUnit(unit: QuantityUnit) {
        formState = formState.copy(quantityUnit = unit)
    }

    fun updateStorageLocation(location: StorageLocation) {
        formState = formState.copy(storageLocation = location)
    }

    fun updateBestBeforeDate(date: LocalDate?) {
        formState = formState.copy(bestBeforeDate = date)
    }

    fun updateNotes(notes: String) {
        formState = formState.copy(notes = notes)
    }

    fun onBarcodeDetected(rawBarcode: String) {
        barcodeScanState = BarcodeScanUiState.Loading
        viewModelScope.launch {
            when (val result = lookupProductUseCase(Barcode(rawBarcode))) {
                is LookupProductUseCase.Result.Found -> {
                    val product = result.product
                    barcodeScanState = BarcodeScanUiState.Found(product)
                    formState = formState.copy(
                        name = product.name,
                        imageUrl = product.imageUrl,
                        barcode = rawBarcode,
                        nameError = null,
                    )
                }
                is LookupProductUseCase.Result.NotFound -> {
                    barcodeScanState = BarcodeScanUiState.NotFound
                    formState = formState.copy(barcode = rawBarcode)
                }
                is LookupProductUseCase.Result.Error -> {
                    barcodeScanState = BarcodeScanUiState.Error(result.message)
                }
            }
        }
    }

    fun dismissBarcodeState() {
        barcodeScanState = BarcodeScanUiState.Idle
    }

    fun saveItem() {
        val quantityAmount = formState.quantityAmount.trim().toIntOrNull()

        if (formState.name.isBlank()) {
            formState = formState.copy(nameError = "Item name must not be blank")
            return
        }
        if (quantityAmount == null || quantityAmount <= 0) {
            formState = formState.copy(quantityError = "Quantity must be greater than zero")
            return
        }

        saveResult = SaveResult.Saving
        viewModelScope.launch {
            val result = addPantryItemUseCase(
                name = formState.name,
                quantity = Quantity(amount = quantityAmount, unit = formState.quantityUnit),
                storageLocation = formState.storageLocation,
                barcode = formState.barcode?.let { Barcode(it) },
                bestBeforeDate = formState.bestBeforeDate,
                imageUrl = formState.imageUrl,
                notes = formState.notes,
            )

            saveResult = when (result) {
                is AddPantryItemUseCase.Result.Success -> SaveResult.Saved
                is AddPantryItemUseCase.Result.ValidationError -> {
                    val msg = result.message
                    if (msg.contains("name", ignoreCase = true)) {
                        formState = formState.copy(nameError = msg)
                    } else if (msg.contains("quantity", ignoreCase = true) ||
                        msg.contains("amount", ignoreCase = true)
                    ) {
                        formState = formState.copy(quantityError = msg)
                    }
                    SaveResult.Idle
                }
                is AddPantryItemUseCase.Result.UnexpectedError -> {
                    SaveResult.Error(result.cause.message ?: "An unexpected error occurred")
                }
            }
        }
    }

    fun resetSaveResult() {
        saveResult = SaveResult.Idle
    }
}

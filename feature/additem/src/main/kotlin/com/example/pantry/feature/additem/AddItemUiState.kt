package com.example.pantry.feature.additem

import com.example.pantry.core.domain.entity.Product
import com.example.pantry.core.domain.entity.QuantityUnit
import com.example.pantry.core.domain.entity.StorageLocation
import kotlinx.datetime.LocalDate

data class AddItemFormState(
    val name: String = "",
    val quantityAmount: String = "1",
    val quantityUnit: QuantityUnit = QuantityUnit.UNITS,
    val storageLocation: StorageLocation = StorageLocation.PANTRY,
    val bestBeforeDate: LocalDate? = null,
    val barcode: String? = null,
    val imageUrl: String? = null,
    val notes: String? = "",
    val nameError: String? = null,
    val quantityError: String? = null,
)

sealed interface BarcodeScanUiState {
    data object Idle : BarcodeScanUiState
    data object Scanning : BarcodeScanUiState
    data object Loading : BarcodeScanUiState   // looking up barcode
    data class Found(val product: Product) : BarcodeScanUiState
    data object NotFound : BarcodeScanUiState
    data class Error(val message: String) : BarcodeScanUiState
}

sealed interface SaveResult {
    data object Idle : SaveResult
    data object Saving : SaveResult
    data object Saved : SaveResult
    data class Error(val message: String) : SaveResult
}

package com.example.pantry.feature.pantrylist

import com.example.pantry.core.domain.entity.PantryItem
import com.example.pantry.core.domain.entity.StorageLocation

sealed interface PantryListUiState {
    data object Loading : PantryListUiState
    data class Success(
        val itemsByLocation: Map<StorageLocation, List<PantryItemUiModel>>,
        val expiringCount: Int,
    ) : PantryListUiState
    data class Error(val message: String) : PantryListUiState
}

data class PantryItemUiModel(
    val id: Long,
    val name: String,
    val quantityText: String,       // e.g. "2 units"
    val locationName: String,
    val expiryLabel: String?,       // e.g. "Expires in 2 days", "Expired 1 day ago", null if no date
    val expiryStatus: ExpiryUiStatus,
    val imageUrl: String?,
)

enum class ExpiryUiStatus { EXPIRED, EXPIRING_SOON, OK, UNKNOWN }

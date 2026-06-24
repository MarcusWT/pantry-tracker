package com.example.pantry.feature.shoppinglist

import com.example.pantry.core.domain.entity.ShoppingItem
import com.example.pantry.core.domain.entity.StorageLocation

sealed interface ShoppingListUiState {
    data object Loading : ShoppingListUiState
    data class Success(
        val itemsByLocation: Map<StorageLocation, List<ShoppingItem>>,
        val totalCount: Int,
    ) : ShoppingListUiState
    data class Error(val message: String) : ShoppingListUiState
}

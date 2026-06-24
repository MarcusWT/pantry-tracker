package com.example.pantry.feature.shoppinglist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pantry.core.domain.entity.ShoppingItem
import com.example.pantry.core.domain.entity.ShoppingReason
import com.example.pantry.core.domain.entity.StorageLocation
import com.example.pantry.core.domain.usecase.GenerateShoppingListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShoppingListViewModel @Inject constructor(
    private val generateShoppingListUseCase: GenerateShoppingListUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ShoppingListUiState>(ShoppingListUiState.Loading)
    val uiState: StateFlow<ShoppingListUiState> = _uiState.asStateFlow()

    init {
        loadShoppingList()
    }

    fun loadShoppingList() {
        _uiState.value = ShoppingListUiState.Loading
        viewModelScope.launch {
            try {
                val items = generateShoppingListUseCase()
                val itemsByLocation = items.groupBy { it.storageLocation }
                _uiState.value = ShoppingListUiState.Success(
                    itemsByLocation = itemsByLocation,
                    totalCount = items.size,
                )
            } catch (e: Exception) {
                _uiState.value = ShoppingListUiState.Error(
                    message = e.message ?: "An unexpected error occurred",
                )
            }
        }
    }

    fun refresh() {
        loadShoppingList()
    }

    fun shareShoppingList(items: Map<StorageLocation, List<ShoppingItem>>): String {
        val sb = StringBuilder()
        sb.appendLine("Shopping List — Pantry Tracker")
        items.forEach { (location, locationItems) ->
            sb.appendLine()
            sb.appendLine("${location.name}:")
            locationItems.forEach { item ->
                val reasonLabel = when (item.reason) {
                    ShoppingReason.EXPIRED -> "Expired"
                    ShoppingReason.EXPIRING_SOON -> "Expiring soon"
                    ShoppingReason.LOW_QUANTITY -> "Low quantity"
                }
                sb.appendLine("• ${item.name} ($reasonLabel)")
            }
        }
        return sb.toString().trimEnd()
    }
}

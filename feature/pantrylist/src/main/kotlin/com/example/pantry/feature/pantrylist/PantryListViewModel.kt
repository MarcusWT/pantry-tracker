package com.example.pantry.feature.pantrylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pantry.core.domain.entity.PantryItem
import com.example.pantry.core.domain.entity.PantryItemId
import com.example.pantry.core.domain.entity.StorageLocation
import com.example.pantry.core.domain.usecase.AddPantryItemUseCase
import com.example.pantry.core.domain.usecase.DeletePantryItemUseCase
import com.example.pantry.core.domain.usecase.GetExpiringItemsUseCase
import com.example.pantry.core.domain.usecase.ObserveAllItemsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

@HiltViewModel
class PantryListViewModel @Inject constructor(
    private val observeAllItems: ObserveAllItemsUseCase,
    private val getExpiringItems: GetExpiringItemsUseCase,
    private val deleteItem: DeletePantryItemUseCase,
    private val addItem: AddPantryItemUseCase,
) : ViewModel() {

    private var lastDeletedItem: PantryItem? = null

    val uiState: StateFlow<PantryListUiState> = combine(
        observeAllItems(),
        getExpiringItems(),
    ) { allItems, expiringItems ->
        val today = Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date

        val uiModels: List<Pair<StorageLocation, PantryItemUiModel>> = allItems.map { item ->
            item.storageLocation to item.toUiModel(today)
        }

        val itemsByLocation: Map<StorageLocation, List<PantryItemUiModel>> =
            uiModels.groupBy({ it.first }, { it.second })

        PantryListUiState.Success(
            itemsByLocation = itemsByLocation,
            expiringCount = expiringItems.size,
        ) as PantryListUiState
    }
        .catch { throwable ->
            emit(PantryListUiState.Error(throwable.message ?: "Unknown error"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PantryListUiState.Loading,
        )

    fun deleteItem(id: Long) {
        viewModelScope.launch {
            // Capture full domain entity before deletion for undo support
            val currentItems = observeAllItems().first()
            lastDeletedItem = currentItems.firstOrNull { it.id.value == id }
            deleteItem(PantryItemId(id))
        }
    }

    fun undoDelete() {
        val item = lastDeletedItem ?: return
        lastDeletedItem = null
        viewModelScope.launch {
            addItem(
                name = item.name,
                quantity = item.quantity,
                storageLocation = item.storageLocation,
                barcode = item.barcode,
                bestBeforeDate = item.bestBeforeDate,
                imageUrl = item.imageUrl,
                notes = item.notes,
            )
        }
    }
}

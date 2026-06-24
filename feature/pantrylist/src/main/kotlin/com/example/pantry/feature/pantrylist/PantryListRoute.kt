package com.example.pantry.feature.pantrylist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun PantryListRoute(
    onAddItem: () -> Unit,
    onItemClick: (Long) -> Unit,
) {
    val viewModel: PantryListViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PantryListScreen(
        uiState = uiState,
        onAddItem = onAddItem,
        onItemClick = onItemClick,
        onDeleteItem = { id -> viewModel.deleteItem(id) },
        onUndoDelete = { viewModel.undoDelete() },
    )
}

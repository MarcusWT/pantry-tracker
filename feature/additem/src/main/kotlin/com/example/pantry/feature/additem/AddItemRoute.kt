package com.example.pantry.feature.additem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun AddItemRoute(
    onNavigateBack: () -> Unit,
) {
    val viewModel: AddItemViewModel = hiltViewModel()

    var showScanner by rememberSaveable { mutableStateOf(false) }

    AddItemScreen(
        formState = viewModel.formState,
        barcodeScanState = viewModel.barcodeScanState,
        saveResult = viewModel.saveResult,
        showScanner = showScanner,
        onShowScannerChange = { showScanner = it },
        onUpdateName = viewModel::updateName,
        onUpdateQuantityAmount = viewModel::updateQuantityAmount,
        onUpdateQuantityUnit = viewModel::updateQuantityUnit,
        onUpdateStorageLocation = viewModel::updateStorageLocation,
        onUpdateBestBeforeDate = viewModel::updateBestBeforeDate,
        onUpdateNotes = viewModel::updateNotes,
        onBarcodeScanned = viewModel::onBarcodeDetected,
        onDismissBarcodeState = viewModel::dismissBarcodeState,
        onSave = viewModel::saveItem,
        onNavigateBack = onNavigateBack,
    )
}

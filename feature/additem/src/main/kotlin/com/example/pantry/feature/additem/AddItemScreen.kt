package com.example.pantry.feature.additem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import com.example.pantry.core.domain.entity.QuantityUnit
import com.example.pantry.core.domain.entity.StorageLocation
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemScreen(
    formState: AddItemFormState,
    barcodeScanState: BarcodeScanUiState,
    saveResult: SaveResult,
    showScanner: Boolean,
    onShowScannerChange: (Boolean) -> Unit,
    onUpdateName: (String) -> Unit,
    onUpdateQuantityAmount: (String) -> Unit,
    onUpdateQuantityUnit: (QuantityUnit) -> Unit,
    onUpdateStorageLocation: (StorageLocation) -> Unit,
    onUpdateBestBeforeDate: (LocalDate?) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onBarcodeScanned: (String) -> Unit,
    onDismissBarcodeState: () -> Unit,
    onSave: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(saveResult) {
        if (saveResult is SaveResult.Saved) {
            onNavigateBack()
        }
        if (saveResult is SaveResult.Error) {
            snackbarHostState.showSnackbar(saveResult.message)
        }
    }

    if (showScanner) {
        BarcodeScannerScreen(
            onBarcodeScanned = { barcode ->
                onShowScannerChange(false)
                onBarcodeScanned(barcode)
            },
            onDismiss = { onShowScannerChange(false) },
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Item") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Section 1: Barcode scanner card
            BarcodeSectionCard(
                barcodeScanState = barcodeScanState,
                onTapScan = { onShowScannerChange(true) },
                onDismiss = onDismissBarcodeState,
            )

            // Section 2: Form fields
            FormSection(
                formState = formState,
                saveResult = saveResult,
                onUpdateName = onUpdateName,
                onUpdateQuantityAmount = onUpdateQuantityAmount,
                onUpdateQuantityUnit = onUpdateQuantityUnit,
                onUpdateStorageLocation = onUpdateStorageLocation,
                onUpdateBestBeforeDate = onUpdateBestBeforeDate,
                onUpdateNotes = onUpdateNotes,
                onSave = onSave,
            )
        }
    }
}

@Composable
private fun BarcodeSectionCard(
    barcodeScanState: BarcodeScanUiState,
    onTapScan: () -> Unit,
    onDismiss: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (barcodeScanState) {
                is BarcodeScanUiState.Idle, is BarcodeScanUiState.Scanning -> {
                    Button(onClick = onTapScan) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Tap to scan barcode",
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
                is BarcodeScanUiState.Loading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(32.dp))
                        Text(
                            text = "Looking up product...",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                is BarcodeScanUiState.Found -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Product found:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = barcodeScanState.product.name,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        TextButton(onClick = onTapScan) { Text("Scan again") }
                    }
                }
                is BarcodeScanUiState.NotFound -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Product not found — fill in manually",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = onTapScan) { Text("Scan again") }
                    }
                }
                is BarcodeScanUiState.Error -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = barcodeScanState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                        TextButton(onClick = onDismiss) { Text("Dismiss") }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormSection(
    formState: AddItemFormState,
    saveResult: SaveResult,
    onUpdateName: (String) -> Unit,
    onUpdateQuantityAmount: (String) -> Unit,
    onUpdateQuantityUnit: (QuantityUnit) -> Unit,
    onUpdateStorageLocation: (StorageLocation) -> Unit,
    onUpdateBestBeforeDate: (LocalDate?) -> Unit,
    onUpdateNotes: (String) -> Unit,
    onSave: () -> Unit,
) {
    // Name field
    OutlinedTextField(
        value = formState.name,
        onValueChange = onUpdateName,
        label = { Text("Name *") },
        isError = formState.nameError != null,
        supportingText = formState.nameError?.let { { Text(it) } },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )

    // Quantity row: amount + unit dropdown
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        OutlinedTextField(
            value = formState.quantityAmount,
            onValueChange = onUpdateQuantityAmount,
            label = { Text("Qty *") },
            isError = formState.quantityError != null,
            supportingText = formState.quantityError?.let { { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
        )

        QuantityUnitDropdown(
            selected = formState.quantityUnit,
            onSelect = onUpdateQuantityUnit,
            modifier = Modifier.weight(1.5f),
        )
    }

    // Storage location segmented control
    Text(
        text = "Storage location",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StorageLocation.entries.forEach { location ->
            FilterChip(
                selected = formState.storageLocation == location,
                onClick = { onUpdateStorageLocation(location) },
                label = { Text(location.displayName) },
            )
        }
    }

    // Best-before date picker
    DatePickerButton(
        date = formState.bestBeforeDate,
        onDateSelected = onUpdateBestBeforeDate,
    )

    // Notes field
    OutlinedTextField(
        value = formState.notes.orEmpty(),
        onValueChange = onUpdateNotes,
        label = { Text("Notes (optional)") },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth(),
    )

    Spacer(modifier = Modifier.height(8.dp))

    // Save button
    Button(
        onClick = onSave,
        enabled = saveResult !is SaveResult.Saving,
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (saveResult is SaveResult.Saving) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            Text("Save")
        }
    }
}

@Composable
private fun QuantityUnitDropdown(
    selected: QuantityUnit,
    onSelect: (QuantityUnit) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = selected.displayName,
            onValueChange = {},
            label = { Text("Unit") },
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select unit")
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            QuantityUnit.entries.forEach { unit ->
                DropdownMenuItem(
                    text = { Text(unit.displayName) },
                    onClick = {
                        onSelect(unit)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerButton(
    date: LocalDate?,
    onDateSelected: (LocalDate?) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }

    val dateLabel = date?.let {
        "%02d/%02d/%04d".format(it.dayOfMonth, it.monthNumber, it.year)
    } ?: "No expiry date"

    OutlinedTextField(
        value = dateLabel,
        onValueChange = {},
        label = { Text("Best before date") },
        readOnly = true,
        trailingIcon = {
            if (date != null) {
                TextButton(onClick = { onDateSelected(null) }) { Text("Clear") }
            }
        },
        modifier = Modifier
            .fillMaxWidth(),
        interactionSource = remember { MutableInteractionSource() }.also { source ->
            LaunchedEffect(source) {
                source.interactions.collect {
                    if (it is PressInteraction.Release) {
                        showDialog = true
                    }
                }
            }
        },
    )

    // Fallback tap area since readOnly fields don't fire onClick directly
    // The interactionSource approach above handles it.
    // Provide an explicit button as well for accessibility
    TextButton(
        onClick = { showDialog = true },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = if (date == null) "Pick expiry date" else "Change expiry date",
            style = MaterialTheme.typography.labelMedium,
        )
    }

    if (showDialog) {
        val initialMillis: Long? = date?.let { ld ->
            // Convert LocalDate to epoch millis (UTC midnight)
            val epochDay = ld.toEpochDays().toLong()
            epochDay * 86_400_000L
        }

        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            val localDate = Instant.fromEpochMilliseconds(selectedMillis)
                                .toLocalDateTime(TimeZone.UTC)
                                .date
                            onDateSelected(localDate)
                        }
                        showDialog = false
                    },
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

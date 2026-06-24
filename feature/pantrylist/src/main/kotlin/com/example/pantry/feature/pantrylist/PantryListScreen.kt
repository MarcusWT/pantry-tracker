package com.example.pantry.feature.pantrylist

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.pantry.core.designsystem.component.ErrorScreen
import com.example.pantry.core.designsystem.component.ExpiryStatus
import com.example.pantry.core.designsystem.component.ExpiryStatusChip
import com.example.pantry.core.designsystem.component.LoadingScreen
import com.example.pantry.core.domain.entity.StorageLocation
import kotlinx.coroutines.launch

private val TABS = listOf(
    StorageLocation.FRIDGE,
    StorageLocation.FREEZER,
    StorageLocation.PANTRY,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantryListScreen(
    uiState: PantryListUiState,
    onAddItem: () -> Unit,
    onItemClick: (Long) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onUndoDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Pantry Tracker") },
                actions = {
                    if (uiState is PantryListUiState.Success && uiState.expiringCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge { Text(uiState.expiringCount.toString()) }
                            },
                        ) {
                            // Expiry badge indicator — no icon needed, badge sits in actions area
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddItem) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add item")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when (uiState) {
            is PantryListUiState.Loading -> LoadingScreen(modifier = Modifier.padding(innerPadding))
            is PantryListUiState.Error -> ErrorScreen(
                message = uiState.message,
                modifier = Modifier.padding(innerPadding),
            )
            is PantryListUiState.Success -> {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    TabRow(selectedTabIndex = selectedTabIndex) {
                        TABS.forEachIndexed { index, location ->
                            Tab(
                                selected = selectedTabIndex == index,
                                onClick = { selectedTabIndex = index },
                                text = { Text(location.displayName) },
                            )
                        }
                    }

                    val currentLocation = TABS[selectedTabIndex]
                    val items = uiState.itemsByLocation[currentLocation] ?: emptyList()

                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(
                            items = items,
                            key = { it.id },
                        ) { item ->
                            PantryItemRow(
                                item = item,
                                onItemClick = onItemClick,
                                onDeleteItem = { id ->
                                    onDeleteItem(id)
                                    scope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = "Item deleted",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short,
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            onUndoDelete()
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PantryItemRow(
    item: PantryItemUiModel,
    onItemClick: (Long) -> Unit,
    onDeleteItem: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart ||
                value == SwipeToDismissBoxValue.StartToEnd
            ) {
                onDeleteItem(item.id)
                true
            } else {
                false
            }
        },
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {},
        modifier = modifier,
    ) {
        ListItem(
            headlineContent = { Text(item.name) },
            supportingContent = {
                val supporting = buildString {
                    append(item.quantityText)
                    item.expiryLabel?.let { append(" · $it") }
                }
                Text(supporting)
            },
            trailingContent = {
                val chipStatus = when (item.expiryStatus) {
                    ExpiryUiStatus.EXPIRED -> ExpiryStatus.EXPIRED
                    ExpiryUiStatus.EXPIRING_SOON -> ExpiryStatus.EXPIRING_SOON
                    ExpiryUiStatus.OK -> ExpiryStatus.OK
                    ExpiryUiStatus.UNKNOWN -> null
                }
                val label = item.expiryLabel ?: when (item.expiryStatus) {
                    ExpiryUiStatus.EXPIRED -> "Expired"
                    ExpiryUiStatus.EXPIRING_SOON -> "Expiring soon"
                    ExpiryUiStatus.OK -> "OK"
                    ExpiryUiStatus.UNKNOWN -> null
                }
                if (chipStatus != null && label != null) {
                    ExpiryStatusChip(status = chipStatus, label = label)
                }
            },
        )
    }
}

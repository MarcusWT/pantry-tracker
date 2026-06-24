package com.example.pantry.feature.shoppinglist

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.LocalGroceryStore
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pantry.core.designsystem.component.EmptyScreen
import com.example.pantry.core.designsystem.component.ErrorScreen
import com.example.pantry.core.designsystem.component.ExpiryStatus
import com.example.pantry.core.designsystem.component.ExpiryStatusChip
import com.example.pantry.core.designsystem.component.LoadingScreen
import com.example.pantry.core.domain.entity.ShoppingItem
import com.example.pantry.core.domain.entity.ShoppingReason
import com.example.pantry.core.domain.entity.StorageLocation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(
    uiState: ShoppingListUiState,
    onRefresh: () -> Unit,
    onShare: (String) -> Unit,
) {
    val isRefreshing = uiState is ShoppingListUiState.Loading

    // Derive formatted text for share only when Success state holds items
    val formattedShareText: String? = if (uiState is ShoppingListUiState.Success) {
        buildShareText(uiState.itemsByLocation)
    } else {
        null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Shopping List") },
                actions = {
                    IconButton(
                        onClick = { formattedShareText?.let(onShare) },
                        enabled = formattedShareText != null,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share shopping list",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (uiState) {
                is ShoppingListUiState.Loading -> LoadingScreen()

                is ShoppingListUiState.Error -> ErrorScreen(message = uiState.message)

                is ShoppingListUiState.Success -> {
                    if (uiState.itemsByLocation.isEmpty()) {
                        EmptyScreen(
                            message = "Your pantry is well stocked! Nothing needs buying.",
                        )
                    } else {
                        ShoppingListContent(itemsByLocation = uiState.itemsByLocation)
                    }
                }
            }
        }
    }
}

@Composable
private fun ShoppingListContent(
    itemsByLocation: Map<StorageLocation, List<ShoppingItem>>,
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        itemsByLocation.forEach { (location, locationItems) ->
            stickyHeader(key = location.name) {
                LocationSectionHeader(location = location)
            }
            items(
                items = locationItems,
                key = { "${location.name}|${it.name}" },
            ) { item ->
                ShoppingListItem(item = item)
            }
        }
    }
}

@Composable
private fun LocationSectionHeader(location: StorageLocation) {
    androidx.compose.material3.Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxSize(),
    ) {
        Text(
            text = location.displayName.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun ShoppingListItem(item: ShoppingItem) {
    val locationIcon = when (item.storageLocation) {
        StorageLocation.FRIDGE -> Icons.Outlined.Kitchen
        StorageLocation.FREEZER -> Icons.Outlined.AcUnit
        StorageLocation.PANTRY -> Icons.Outlined.LocalGroceryStore
    }

    val reasonLabel = when (item.reason) {
        ShoppingReason.EXPIRED -> "Expired"
        ShoppingReason.EXPIRING_SOON -> "Expiring soon"
        ShoppingReason.LOW_QUANTITY -> "Running low"
    }

    val chipStatus = when (item.reason) {
        ShoppingReason.EXPIRED -> ExpiryStatus.EXPIRED
        ShoppingReason.EXPIRING_SOON -> ExpiryStatus.EXPIRING_SOON
        ShoppingReason.LOW_QUANTITY -> ExpiryStatus.OK
    }

    ListItem(
        headlineContent = { Text(item.name) },
        supportingContent = { Text(reasonLabel) },
        leadingContent = {
            Icon(
                imageVector = locationIcon,
                contentDescription = item.storageLocation.displayName,
            )
        },
        trailingContent = {
            ExpiryStatusChip(
                status = chipStatus,
                label = reasonLabel,
            )
        },
    )
}

private fun buildShareText(items: Map<StorageLocation, List<ShoppingItem>>): String {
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

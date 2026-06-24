package com.example.pantry.feature.expiry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.pantry.core.designsystem.component.ErrorScreen
import com.example.pantry.core.designsystem.component.LoadingScreen

private val ExpiredRed = Color(0xFFB71C1C)
private val ExpiredRedBackground = Color(0xFFFFEBEE)
private val ExpiringSoonAmber = Color(0xFFE65100)
private val ExpiringSoonAmberBackground = Color(0xFFFFF3E0)

private val WARNING_DAY_OPTIONS = listOf(1, 3, 5, 7)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpiryDashboardScreen(
    uiState: ExpiryUiState,
    onSetNotificationEnabled: (Boolean) -> Unit,
    onSetExpiryWarningDays: (Int) -> Unit,
    onSetNotificationHour: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text("Expiry Dashboard") })
        },
    ) { innerPadding ->
        when (uiState) {
            is ExpiryUiState.Loading -> LoadingScreen(modifier = Modifier.padding(innerPadding))
            is ExpiryUiState.Error -> ErrorScreen(
                message = uiState.message,
                modifier = Modifier.padding(innerPadding),
            )
            is ExpiryUiState.Success -> {
                ExpiryDashboardContent(
                    uiState = uiState,
                    onSetNotificationEnabled = onSetNotificationEnabled,
                    onSetExpiryWarningDays = onSetExpiryWarningDays,
                    onSetNotificationHour = onSetNotificationHour,
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpiryDashboardContent(
    uiState: ExpiryUiState.Success,
    onSetNotificationEnabled: (Boolean) -> Unit,
    onSetExpiryWarningDays: (Int) -> Unit,
    onSetNotificationHour: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showTimePicker by remember { mutableStateOf(false) }

    if (showTimePicker) {
        TimePickerDialog(
            initialHour = uiState.notificationHour,
            onConfirm = { hour ->
                onSetNotificationHour(hour)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false },
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // Empty state
        if (uiState.expiredItems.isEmpty() && uiState.expiringSoonItems.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "All items are fresh!",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Expired section
        if (uiState.expiredItems.isNotEmpty()) {
            stickyHeader {
                SectionHeader(
                    title = "Expired",
                    color = ExpiredRed,
                )
            }
            items(uiState.expiredItems, key = { "expired-${it.id}" }) { item ->
                ExpiryItemCard(
                    item = item,
                    cardBackground = ExpiredRedBackground,
                    textColor = ExpiredRed,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
        }

        // Expiring soon section
        if (uiState.expiringSoonItems.isNotEmpty()) {
            stickyHeader {
                SectionHeader(
                    title = "Expiring Soon",
                    color = ExpiringSoonAmber,
                )
            }
            items(uiState.expiringSoonItems, key = { "expiring-${it.id}" }) { item ->
                ExpiryItemCard(
                    item = item,
                    cardBackground = ExpiringSoonAmberBackground,
                    textColor = ExpiringSoonAmber,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
        }

        // Notifications card
        item {
            Spacer(modifier = Modifier.height(16.dp))
            NotificationsCard(
                notificationEnabled = uiState.notificationEnabled,
                expiryWarningDays = uiState.expiryWarningDays,
                notificationHour = uiState.notificationHour,
                onSetNotificationEnabled = onSetNotificationEnabled,
                onSetExpiryWarningDays = onSetExpiryWarningDays,
                onShowTimePicker = { showTimePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = color,
        )
    }
}

@Composable
private fun ExpiryItemCard(
    item: ExpiryItemUiModel,
    cardBackground: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.locationName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.expiryLabel,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
            )
        }
    }
}

@Composable
private fun NotificationsCard(
    notificationEnabled: Boolean,
    expiryWarningDays: Int,
    notificationHour: Int,
    onSetNotificationEnabled: (Boolean) -> Unit,
    onSetExpiryWarningDays: (Int) -> Unit,
    onShowTimePicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Notifications",
                style = MaterialTheme.typography.titleMedium,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Enable expiry notifications",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Switch(
                    checked = notificationEnabled,
                    onCheckedChange = onSetNotificationEnabled,
                )
            }

            if (notificationEnabled) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Warn me this many days before expiry",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    WARNING_DAY_OPTIONS.forEach { days ->
                        FilterChip(
                            selected = expiryWarningDays == days,
                            onClick = { onSetExpiryWarningDays(days) },
                            label = { Text("$days") },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Notification time",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = formatHour(notificationHour),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = onShowTimePicker) {
                        Text("Change")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initialHour: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = 0,
        is24Hour = false,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(timePickerState.hour) }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        text = {
            TimePicker(state = timePickerState)
        },
    )
}

private fun formatHour(hour: Int): String {
    val h = if (hour == 0) 12 else if (hour > 12) hour - 12 else hour
    val amPm = if (hour < 12) "AM" else "PM"
    return "%d:00 %s".format(h, amPm)
}

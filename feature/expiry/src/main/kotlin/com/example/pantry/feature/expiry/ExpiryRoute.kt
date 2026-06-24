package com.example.pantry.feature.expiry

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ExpiryRoute() {
    val viewModel: ExpiryViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ExpiryDashboardScreen(
        uiState = uiState,
        onSetNotificationEnabled = { enabled -> viewModel.setNotificationEnabled(enabled) },
        onSetExpiryWarningDays = { days -> viewModel.setExpiryWarningDays(days) },
        onSetNotificationHour = { hour -> viewModel.setNotificationHour(hour) },
    )
}

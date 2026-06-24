package com.example.pantry.feature.expiry

sealed interface ExpiryUiState {
    data object Loading : ExpiryUiState
    data class Success(
        val expiredItems: List<ExpiryItemUiModel>,
        val expiringSoonItems: List<ExpiryItemUiModel>,
        val notificationEnabled: Boolean,
        val expiryWarningDays: Int,
        val notificationHour: Int,
    ) : ExpiryUiState
    data class Error(val message: String) : ExpiryUiState
}

data class ExpiryItemUiModel(
    val id: Long,
    val name: String,
    val locationName: String,
    val expiryLabel: String,
    val imageUrl: String?,
)

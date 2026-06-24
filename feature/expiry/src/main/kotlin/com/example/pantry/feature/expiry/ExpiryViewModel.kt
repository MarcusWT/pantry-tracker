package com.example.pantry.feature.expiry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pantry.core.domain.entity.PantryItem
import com.example.pantry.core.domain.port.NotificationScheduler
import com.example.pantry.core.domain.port.UserPreferencesRepository
import com.example.pantry.core.domain.usecase.GetExpiringItemsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

@HiltViewModel
class ExpiryViewModel @Inject constructor(
    private val getExpiringItems: GetExpiringItemsUseCase,
    private val preferencesRepository: UserPreferencesRepository,
    private val notificationScheduler: NotificationScheduler,
) : ViewModel() {

    val uiState: StateFlow<ExpiryUiState> = combine(
        getExpiringItems(),
        preferencesRepository.observeExpiryWarningDays(),
        preferencesRepository.observeNotificationEnabled(),
        preferencesRepository.observeNotificationHour(),
    ) { expiringItems, warningDays, notificationEnabled, notificationHour ->
        val today = Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date

        val (expiredItems, expiringSoonItems) = expiringItems.partition { item ->
            val daysUntil = item.bestBeforeDate
                ?.toEpochDays()
                ?.toLong()
                ?.minus(today.toEpochDays().toLong())
            daysUntil != null && daysUntil < 0
        }

        ExpiryUiState.Success(
            expiredItems = expiredItems.map { it.toExpiryUiModel(today) },
            expiringSoonItems = expiringSoonItems.map { it.toExpiryUiModel(today) },
            notificationEnabled = notificationEnabled,
            expiryWarningDays = warningDays,
            notificationHour = notificationHour,
        ) as ExpiryUiState
    }
        .catch { throwable ->
            emit(ExpiryUiState.Error(throwable.message ?: "Unknown error"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ExpiryUiState.Loading,
        )

    fun setNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationEnabled(enabled)
            if (enabled) {
                val currentState = uiState.value
                val hour = if (currentState is ExpiryUiState.Success) {
                    currentState.notificationHour
                } else {
                    9 // default
                }
                notificationScheduler.scheduleExpiryCheck(hourOfDay = hour)
            } else {
                notificationScheduler.cancelAll()
            }
        }
    }

    fun setExpiryWarningDays(days: Int) {
        viewModelScope.launch {
            preferencesRepository.setExpiryWarningDays(days)
        }
    }

    fun setNotificationHour(hour: Int) {
        viewModelScope.launch {
            preferencesRepository.setNotificationHour(hour)
            notificationScheduler.scheduleExpiryCheck(hourOfDay = hour)
        }
    }

    private fun PantryItem.toExpiryUiModel(today: kotlinx.datetime.LocalDate): ExpiryItemUiModel {
        val daysUntil = bestBeforeDate
            ?.toEpochDays()
            ?.toLong()
            ?.minus(today.toEpochDays().toLong())

        val expiryLabel = when {
            daysUntil == null -> "No expiry date"
            daysUntil < 0 -> {
                val days = -daysUntil
                if (days == 1L) "Expired 1 day ago" else "Expired $days days ago"
            }
            daysUntil == 0L -> "Expires today"
            daysUntil == 1L -> "Expires tomorrow"
            else -> "Expires in $daysUntil days"
        }

        return ExpiryItemUiModel(
            id = id.value,
            name = name,
            locationName = storageLocation.displayName,
            expiryLabel = expiryLabel,
            imageUrl = imageUrl,
        )
    }
}

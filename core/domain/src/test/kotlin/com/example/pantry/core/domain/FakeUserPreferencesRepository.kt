package com.example.pantry.core.domain

import com.example.pantry.core.domain.port.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeUserPreferencesRepository : UserPreferencesRepository {
    private val warningDays = MutableStateFlow(3)
    private val notificationHour = MutableStateFlow(9)
    private val notificationEnabled = MutableStateFlow(true)

    override fun observeExpiryWarningDays(): Flow<Int> = warningDays
    override fun observeNotificationHour(): Flow<Int> = notificationHour
    override fun observeNotificationEnabled(): Flow<Boolean> = notificationEnabled

    override suspend fun setExpiryWarningDays(days: Int) { warningDays.value = days }
    override suspend fun setNotificationHour(hour: Int) { notificationHour.value = hour }
    override suspend fun setNotificationEnabled(enabled: Boolean) { notificationEnabled.value = enabled }
}

package com.example.pantry.core.domain.port

import kotlinx.coroutines.flow.Flow

/**
 * Driven port (outbound): user-configurable preferences for app behaviour.
 * Implemented by DataStoreUserPreferencesRepository in :core:data.
 */
interface UserPreferencesRepository {
    /** Number of days before expiry to start showing alerts. Default: 3. */
    fun observeExpiryWarningDays(): Flow<Int>

    /** Hour of day (0-23) at which the daily notification check fires. Default: 9. */
    fun observeNotificationHour(): Flow<Int>

    /** Whether expiry notifications are enabled at all. Default: true. */
    fun observeNotificationEnabled(): Flow<Boolean>

    suspend fun setExpiryWarningDays(days: Int)
    suspend fun setNotificationHour(hour: Int)
    suspend fun setNotificationEnabled(enabled: Boolean)
}

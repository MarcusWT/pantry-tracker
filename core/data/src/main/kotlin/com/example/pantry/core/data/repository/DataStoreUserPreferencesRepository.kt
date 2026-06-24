package com.example.pantry.core.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.pantry.core.domain.port.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

/**
 * Secondary adapter: implements [UserPreferencesRepository] using Jetpack DataStore (Preferences).
 */
class DataStoreUserPreferencesRepository(
    private val context: Context,
) : UserPreferencesRepository {

    private object Keys {
        val EXPIRY_WARNING_DAYS = intPreferencesKey("expiry_warning_days")
        val NOTIFICATION_HOUR = intPreferencesKey("notification_hour")
        val NOTIFICATION_ENABLED = booleanPreferencesKey("notification_enabled")
    }

    override fun observeExpiryWarningDays(): Flow<Int> =
        context.dataStore.data.map { prefs ->
            prefs[Keys.EXPIRY_WARNING_DAYS] ?: 3
        }

    override fun observeNotificationHour(): Flow<Int> =
        context.dataStore.data.map { prefs ->
            prefs[Keys.NOTIFICATION_HOUR] ?: 9
        }

    override fun observeNotificationEnabled(): Flow<Boolean> =
        context.dataStore.data.map { prefs ->
            prefs[Keys.NOTIFICATION_ENABLED] ?: true
        }

    override suspend fun setExpiryWarningDays(days: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.EXPIRY_WARNING_DAYS] = days
        }
    }

    override suspend fun setNotificationHour(hour: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATION_HOUR] = hour
        }
    }

    override suspend fun setNotificationEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATION_ENABLED] = enabled
        }
    }
}

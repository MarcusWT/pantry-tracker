package com.example.pantry.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.pantry.core.domain.port.NotificationScheduler
import com.example.pantry.core.domain.port.UserPreferencesRepository
import com.example.pantry.core.notifications.ExpiryNotifier
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class PantryApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var notificationScheduler: NotificationScheduler

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    @Inject
    lateinit var expiryNotifier: ExpiryNotifier

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()

        // Set up notification channels (idempotent, safe to call every launch)
        expiryNotifier.createNotificationChannels()

        // Schedule expiry check using the user's configured notification time
        applicationScope.launch {
            val hour = userPreferencesRepository.observeNotificationHour().first()
            val enabled = userPreferencesRepository.observeNotificationEnabled().first()
            if (enabled) {
                notificationScheduler.scheduleExpiryCheck(hourOfDay = hour, minuteOfHour = 0)
            }
        }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}

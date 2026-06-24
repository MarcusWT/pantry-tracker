package com.example.pantry.core.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.pantry.core.domain.entity.PantryItem
import com.example.pantry.core.domain.port.PantryItemRepository
import com.example.pantry.core.domain.port.UserPreferencesRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * WorkManager worker that performs the daily expiry check.
 * Injected via @HiltWorker — requires HiltWorkerFactory to be set in the Application.
 */
@HiltWorker
class ExpiryCheckWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val pantryRepository: PantryItemRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val notifier: ExpiryNotifier,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return runCatching {
            val today: LocalDate = Clock.System.now()
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .date
            val todayEpochDay = today.toEpochDays()

            val warningDays = preferencesRepository.observeExpiryWarningDays().first()
            val allExpiring = pantryRepository.observeExpiringSoon(withinDays = warningDays).first()

            val expired = allExpiring.filter { item ->
                val date = item.bestBeforeDate
                date != null && date.toEpochDays() < todayEpochDay
            }

            val expiringSoon = allExpiring.filter { item ->
                val date = item.bestBeforeDate
                date != null && date.toEpochDays() in todayEpochDay..(todayEpochDay + warningDays)
            }

            if (expired.isNotEmpty()) {
                notifier.showExpiredNotification(expired)
            }
            if (expiringSoon.isNotEmpty()) {
                notifier.showExpiringSoonNotification(expiringSoon)
            }

            Result.success()
        }.getOrElse {
            // Retry up to 3 times on transient failures
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}

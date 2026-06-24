package com.example.pantry.core.notifications

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.pantry.core.domain.port.NotificationScheduler
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import java.util.concurrent.TimeUnit

/**
 * Secondary adapter: implements [NotificationScheduler] using WorkManager PeriodicWork.
 *
 * The worker is registered with a unique name so re-scheduling is idempotent.
 * On time change, the existing work is replaced with a new initial delay.
 */
class WorkManagerNotificationScheduler(
    context: Context,
) : NotificationScheduler {

    private val workManager = WorkManager.getInstance(context)

    companion object {
        const val WORK_NAME = "expiry_check_periodic"
    }

    override fun scheduleExpiryCheck(hourOfDay: Int, minuteOfHour: Int) {
        val initialDelayMillis = calculateInitialDelayMillis(hourOfDay, minuteOfHour)

        val request = PeriodicWorkRequestBuilder<ExpiryCheckWorker>(
            repeatInterval = 1,
            repeatIntervalTimeUnit = TimeUnit.DAYS,
        )
            .setInitialDelay(initialDelayMillis, TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(false) // notifications are important even on low battery
                    .build()
            )
            .addTag(WORK_NAME)
            .build()

        workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE, // replace with new schedule when user changes time
            request,
        )
    }

    override fun cancelAll() {
        workManager.cancelUniqueWork(WORK_NAME)
    }

    /**
     * Calculate milliseconds from now until the next occurrence of [hourOfDay]:[minuteOfHour].
     * If the time has already passed today, schedules for tomorrow.
     */
    private fun calculateInitialDelayMillis(hourOfDay: Int, minuteOfHour: Int): Long {
        val now = Clock.System.now()
        val tz = TimeZone.currentSystemDefault()
        val todayDateTime = now.toLocalDateTime(tz)

        val targetToday = LocalDateTime(
            year = todayDateTime.year,
            monthNumber = todayDateTime.monthNumber,
            dayOfMonth = todayDateTime.dayOfMonth,
            hour = hourOfDay,
            minute = minuteOfHour,
            second = 0,
            nanosecond = 0,
        )

        val targetInstant = targetToday.toInstant(tz)

        return if (targetInstant > now) {
            targetInstant.toEpochMilliseconds() - now.toEpochMilliseconds()
        } else {
            // Schedule for the same time tomorrow
            val tomorrowDateTime = LocalDateTime(
                year = todayDateTime.year,
                monthNumber = todayDateTime.monthNumber,
                dayOfMonth = todayDateTime.dayOfMonth + 1,
                hour = hourOfDay,
                minute = minuteOfHour,
                second = 0,
                nanosecond = 0,
            )
            tomorrowDateTime.toInstant(tz).toEpochMilliseconds() - now.toEpochMilliseconds()
        }
    }
}

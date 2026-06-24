package com.example.pantry.core.domain.port

/**
 * Driven port (outbound): schedules or cancels background expiry check notifications.
 * Implemented by WorkManagerNotificationScheduler in :core:notifications.
 */
interface NotificationScheduler {
    /**
     * Schedule a recurring daily expiry check at the given time.
     * This operation is idempotent — calling it multiple times with the same parameters
     * should not create duplicate scheduled jobs.
     *
     * @param hourOfDay 0-23
     * @param minuteOfHour 0-59
     */
    fun scheduleExpiryCheck(hourOfDay: Int = 9, minuteOfHour: Int = 0)

    /** Cancel all scheduled expiry check jobs. */
    fun cancelAll()
}

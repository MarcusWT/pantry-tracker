package com.example.pantry.core.notifications.di

import android.content.Context
import com.example.pantry.core.domain.port.NotificationScheduler
import com.example.pantry.core.notifications.ExpiryNotifier
import com.example.pantry.core.notifications.WorkManagerNotificationScheduler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NotificationsModule {

    @Provides
    @Singleton
    fun provideExpiryNotifier(@ApplicationContext context: Context): ExpiryNotifier =
        ExpiryNotifier(context)

    @Provides
    @Singleton
    fun provideNotificationScheduler(
        @ApplicationContext context: Context,
    ): NotificationScheduler = WorkManagerNotificationScheduler(context)
}

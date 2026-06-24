package com.example.pantry.core.data.di

import android.content.Context
import androidx.room.Room
import com.example.pantry.core.database.PantryDatabase
import com.example.pantry.core.network.NetworkFactory
import com.example.pantry.core.network.openfoodfacts.OpenFoodFactsApi
import com.example.pantry.core.network.themealdb.TheMealDbApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object InfrastructureModule {

    @Provides
    @Singleton
    fun providePantryDatabase(@ApplicationContext context: Context): PantryDatabase =
        Room.databaseBuilder(
            context,
            PantryDatabase::class.java,
            PantryDatabase.DATABASE_NAME,
        ).build()

    @Provides
    @Singleton
    fun provideOpenFoodFactsApi(): OpenFoodFactsApi =
        NetworkFactory.createOpenFoodFactsApi(enableLogging = false)

    @Provides
    @Singleton
    fun provideTheMealDbApi(): TheMealDbApi =
        NetworkFactory.createTheMealDbApi(enableLogging = false)
}

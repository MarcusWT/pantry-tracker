package com.example.pantry.core.data.di

import android.content.Context
import com.example.pantry.core.data.gateway.OpenFoodFactsGateway
import com.example.pantry.core.data.gateway.SmartRecipeSuggestionGateway
import com.example.pantry.core.data.repository.DataStoreUserPreferencesRepository
import com.example.pantry.core.data.repository.RoomPantryItemRepository
import com.example.pantry.core.database.PantryDatabase
import com.example.pantry.core.domain.port.PantryItemRepository
import com.example.pantry.core.domain.port.ProductLookupGateway
import com.example.pantry.core.domain.port.RecipeSuggestionGateway
import com.example.pantry.core.domain.port.UserPreferencesRepository
import com.example.pantry.core.network.openfoodfacts.OpenFoodFactsApi
import com.example.pantry.core.network.themealdb.TheMealDbApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun providePantryItemRepository(
        database: PantryDatabase,
    ): PantryItemRepository = RoomPantryItemRepository(
        dao = database.pantryItemDao(),
        dispatcher = Dispatchers.IO,
    )

    @Provides
    @Singleton
    fun provideProductLookupGateway(
        api: OpenFoodFactsApi,
    ): ProductLookupGateway = OpenFoodFactsGateway(
        api = api,
        dispatcher = Dispatchers.IO,
    )

    @Provides
    @Singleton
    fun provideRecipeSuggestionGateway(
        api: TheMealDbApi,
        @ApplicationContext context: Context,
    ): RecipeSuggestionGateway = SmartRecipeSuggestionGateway(
        api = api,
        context = context,
        dispatcher = Dispatchers.IO,
    )

    @Provides
    @Singleton
    fun provideUserPreferencesRepository(
        @ApplicationContext context: Context,
    ): UserPreferencesRepository = DataStoreUserPreferencesRepository(context)
}

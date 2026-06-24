package com.example.pantry.core.data.di

import com.example.pantry.core.domain.port.PantryItemRepository
import com.example.pantry.core.domain.port.RecipeSuggestionGateway
import com.example.pantry.core.domain.port.UserPreferencesRepository
import com.example.pantry.core.domain.usecase.AddPantryItemUseCase
import com.example.pantry.core.domain.usecase.DeletePantryItemUseCase
import com.example.pantry.core.domain.usecase.GenerateShoppingListUseCase
import com.example.pantry.core.domain.usecase.GetExpiringItemsUseCase
import com.example.pantry.core.domain.usecase.ObserveAllItemsUseCase
import com.example.pantry.core.domain.usecase.ObserveItemsByLocationUseCase
import com.example.pantry.core.domain.usecase.SuggestRecipesUseCase
import com.example.pantry.core.domain.usecase.UpdatePantryItemUseCase
import com.example.pantry.core.domain.port.ProductLookupGateway
import com.example.pantry.core.domain.usecase.LookupProductUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Provides all domain use cases to the DI graph.
 * Use cases are scoped to Singleton to avoid re-creation on every injection.
 */
@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    @Singleton
    fun provideObserveAllItemsUseCase(
        repository: PantryItemRepository,
    ): ObserveAllItemsUseCase = ObserveAllItemsUseCase(repository)

    @Provides
    @Singleton
    fun provideObserveItemsByLocationUseCase(
        repository: PantryItemRepository,
    ): ObserveItemsByLocationUseCase = ObserveItemsByLocationUseCase(repository)

    @Provides
    @Singleton
    fun provideGetExpiringItemsUseCase(
        pantryRepository: PantryItemRepository,
        preferencesRepository: UserPreferencesRepository,
    ): GetExpiringItemsUseCase = GetExpiringItemsUseCase(pantryRepository, preferencesRepository)

    @Provides
    @Singleton
    fun provideAddPantryItemUseCase(
        repository: PantryItemRepository,
    ): AddPantryItemUseCase = AddPantryItemUseCase(repository)

    @Provides
    @Singleton
    fun provideUpdatePantryItemUseCase(
        repository: PantryItemRepository,
    ): UpdatePantryItemUseCase = UpdatePantryItemUseCase(repository)

    @Provides
    @Singleton
    fun provideDeletePantryItemUseCase(
        repository: PantryItemRepository,
    ): DeletePantryItemUseCase = DeletePantryItemUseCase(repository)

    @Provides
    @Singleton
    fun provideLookupProductUseCase(
        gateway: ProductLookupGateway,
    ): LookupProductUseCase = LookupProductUseCase(gateway)

    @Provides
    @Singleton
    fun provideSuggestRecipesUseCase(
        pantryRepository: PantryItemRepository,
        recipeSuggestionGateway: RecipeSuggestionGateway,
    ): SuggestRecipesUseCase = SuggestRecipesUseCase(pantryRepository, recipeSuggestionGateway)

    @Provides
    @Singleton
    fun provideGenerateShoppingListUseCase(
        pantryRepository: PantryItemRepository,
        preferencesRepository: UserPreferencesRepository,
    ): GenerateShoppingListUseCase = GenerateShoppingListUseCase(pantryRepository, preferencesRepository)
}

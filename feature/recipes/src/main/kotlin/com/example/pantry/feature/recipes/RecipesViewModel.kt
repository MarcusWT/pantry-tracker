package com.example.pantry.feature.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pantry.core.domain.usecase.SuggestRecipesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipesViewModel @Inject constructor(
    private val suggestRecipesUseCase: SuggestRecipesUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RecipesUiState>(RecipesUiState.Loading)
    val uiState: StateFlow<RecipesUiState> = _uiState.asStateFlow()

    init {
        loadRecipes()
    }

    fun loadRecipes() {
        _uiState.value = RecipesUiState.Loading
        viewModelScope.launch {
            try {
                val result = suggestRecipesUseCase()
                _uiState.value = if (result.isEmpty()) {
                    RecipesUiState.Empty
                } else {
                    RecipesUiState.Success(
                        recipes = result,
                        isOfflineFallback = false,
                    )
                }
            } catch (e: Exception) {
                _uiState.value = RecipesUiState.Error(
                    message = e.message ?: "An unexpected error occurred",
                )
            }
        }
    }

    fun refresh() {
        loadRecipes()
    }
}

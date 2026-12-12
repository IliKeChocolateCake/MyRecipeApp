package com.example.myrecipeapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myrecipeapp.data.model.Recipe
import com.example.myrecipeapp.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface UiState {
    object Loading : UiState
    data class Success(
        val recipes: List<Recipe>,        // already filtered by difficulty
        val difficulties: List<String>    // built from the data, not hardcoded
    ) : UiState
    data class Error(val message: String) : UiState
}

class RecipeViewModel(
    private val repo: RecipeRepository = RecipeRepository()
) : ViewModel() {

    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state          // the UI only reads this

    private val _difficulty = MutableStateFlow<String?>(null)   // null = All
    val difficulty: StateFlow<String?> = _difficulty

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    private var allRecipes: List<Recipe> = emptyList()
    // make the query readable (the list screen needs it), but only settable inside
    var query: String? = null
        private set                      // replaces: private var query: String? = null

    fun findById(id: Int): Recipe? = allRecipes.firstOrNull { it.id == id }

    init { load() }

    fun load(refresh: Boolean = false) {
        viewModelScope.launch {
            if (refresh) _isRefreshing.value = true else _state.value = UiState.Loading
            try {
                allRecipes = repo.fetchRecipes(query = query).recipes
                publish()
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Something went wrong")
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    // search calls the API (q parameter)
    fun search(text: String) {
        query = text.trim().ifEmpty { null }
        load()
    }

    // the difficulty filter is client-side: no API call
    fun setDifficulty(level: String?) {
        _difficulty.value = level
        publish()
    }

    private fun publish() {
        val level = _difficulty.value
        _state.value = UiState.Success(
            recipes = if (level == null) allRecipes else allRecipes.filter { it.difficulty == level },
            difficulties = allRecipes.map { it.difficulty }.distinct()
        )
    }
}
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
        val recipes: List<Recipe>,
        val difficulties: List<String>,
        val loadedCount: Int = 0,
        val canLoadMore: Boolean = false,
        val loadMoreError: String? = null
    ) : UiState
    data class Error(val message: String) : UiState
}

class RecipeViewModel(
    private val repo: RecipeRepository = RecipeRepository()
) : ViewModel() {
    private val pageSize = 10
    private var total = 0
    private var isLoadingMore = false
    private var loadMoreError: String? = null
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
                val page = repo.fetchRecipes(query = query, limit = pageSize, skip = 0)
                allRecipes = page.recipes
                total = page.total
                loadMoreError = null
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
            difficulties = allRecipes.map { it.difficulty }.distinct(),
            loadedCount = allRecipes.size,
            canLoadMore = query == null && allRecipes.size < total,
            loadMoreError = loadMoreError
        )
    }

    fun loadMore() {
        if (isLoadingMore || query != null || allRecipes.size >= total) return
        if (_state.value !is UiState.Success) return
        viewModelScope.launch {
            isLoadingMore = true
            loadMoreError = null
            try {
                // skip = how many we already have
                val page = repo.fetchRecipes(limit = pageSize, skip = allRecipes.size)
                allRecipes = (allRecipes + page.recipes).distinctBy { it.id }
                total = page.total
            } catch (e: Exception) {
                loadMoreError = e.message ?: "Couldn't load more recipes"
            } finally {
                isLoadingMore = true
                loadMoreError = null
                publish()          // add this, so the spinner replaces the error text
            }
        }
    }
}
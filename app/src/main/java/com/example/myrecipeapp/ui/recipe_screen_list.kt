package com.example.myrecipeapp.ui
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

import com.example.myrecipeapp.data.model.Recipe
import com.example.myrecipeapp.viewmodel.RecipeViewModel
import com.example.myrecipeapp.viewmodel.UiState

@Composable
fun RecipeListScreen(
    vm: RecipeViewModel,
    onRecipeClick: (Recipe) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by vm.state.collectAsState()
    val selected by vm.difficulty.collectAsState()
    val refreshing by vm.isRefreshing.collectAsState()
    var query by rememberSaveable { mutableStateOf(vm.query ?: "") }

    Column(modifier = modifier.fillMaxSize()) {
        // search runs on submit, not on every keystroke
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search recipes") },
            singleLine = true,
            trailingIcon = {
                if (query.isNotEmpty()) {
                    TextButton(onClick = { query = ""; vm.search("") }) { Text("Clear") }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { vm.search(query) }),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )

        when (val s = state) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }

            is UiState.Error -> Column(
                Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(s.message)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { vm.load() }) { Text("Retry") }
            }

            is UiState.Success -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selected == null,
                            onClick = { vm.setDifficulty(null) },
                            label = { Text("All") }
                        )
                    }
                    items(s.difficulties) { level ->
                        FilterChip(
                            selected = selected == level,
                            onClick = { vm.setDifficulty(level) },
                            label = { Text(level) }
                        )
                    }
                }

                PullToRefreshBox(
                    isRefreshing = refreshing,
                    onRefresh = { vm.load(refresh = true) },
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (s.recipes.isEmpty()) {
                        Box(Modifier.fillMaxSize(), Alignment.Center) {
                            Text("No recipes match.")
                        }
                    } else {
                        val listState = rememberLazyListState()

                        // Trigger loadMore() when scrolled within 3 items of the bottom
                        val shouldLoadMore by remember {
                            derivedStateOf {
                                val totalItems = listState.layoutInfo.totalItemsCount
                                val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                                totalItems > 0 && lastVisibleIndex >= totalItems - 3
                            }
                        }

                        LaunchedEffect(shouldLoadMore) {
                            if (shouldLoadMore) {
                                vm.loadMore()
                            }
                        }

                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(all = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(s.recipes, key = { it.id }) { recipe ->
                                RecipeCard(recipe, onClick = { onRecipeClick(recipe) })
                            }

                            // Optional: show loading indicator at the bottom
                            // (Make sure `isLoadingMore` is on `s` / `UiState.Success` if you use `s.isLoadingMore`)
                            if (s.loadMoreError != null) {
                                item(key = "load_more_error") {
                                    Button(onClick = { vm.loadMore() }) {
                                        Text(s.loadMoreError ?: "Retry")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeCard(recipe: Recipe, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row {
            RecipeImage(url = recipe.image, modifier = Modifier.size(100.dp))
            Column(Modifier.padding(12.dp)) {
                Text(recipe.name, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                Spacer(Modifier.height(4.dp))
                Text("${recipe.cuisine} • ${recipe.difficulty}", style = MaterialTheme.typography.bodySmall)
                Text(
                    "★ ${recipe.rating} • ${recipe.totalTimeMinutes} min",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
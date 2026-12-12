package com.example.myrecipeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myrecipeapp.data.model.Recipe

@Composable
fun RecipeDetailScreen(
    recipe: Recipe,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TextButton(onClick = onBack, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text("← Back")
        }
        RecipeImage(
            url = recipe.image,
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
        )

        Column(Modifier.padding(16.dp)) {
            Text(recipe.name, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text("${recipe.cuisine} • ${recipe.difficulty}", style = MaterialTheme.typography.bodyMedium)
            Text("★ ${recipe.rating} (${recipe.reviewCount} reviews)", style = MaterialTheme.typography.bodyMedium)

            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Fact("Prep", "${recipe.prepTimeMinutes} min")
                Fact("Cook", "${recipe.cookTimeMinutes} min")
                Fact("Serves", "${recipe.servings}")
                Fact("Calories", "${recipe.caloriesPerServing}")
            }

            Spacer(Modifier.height(24.dp))
            SectionTitle("Ingredients")
            recipe.ingredients.forEach {
                Text("• $it", modifier = Modifier.padding(vertical = 2.dp))
            }

            Spacer(Modifier.height(24.dp))
            SectionTitle("Instructions")
            recipe.instructions.forEachIndexed { i, step ->
                Text("${i + 1}. $step", modifier = Modifier.padding(vertical = 4.dp))
            }

            if (recipe.tags.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                Text("Tags: ${recipe.tags.joinToString(" • ")}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun Fact(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 8.dp))
}
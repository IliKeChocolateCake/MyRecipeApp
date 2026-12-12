package com.example.myrecipeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import com.example.myrecipeapp.data.repository.RecipeRepository
import com.example.myrecipeapp.ui.theme.MyRecipeAppTheme
import android.util.Log
import androidx.activity.compose.BackHandler
import kotlinx.coroutines.launch
import androidx.activity.viewModels
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.myrecipeapp.ui.RecipeDetailScreen
import com.example.myrecipeapp.ui.RecipeListScreen
import com.example.myrecipeapp.viewmodel.RecipeViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
class MainActivity : ComponentActivity() {
    private val vm: RecipeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyRecipeAppTheme {
                var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }
                val recipe = selectedId?.let { vm.findById(it) }

                // the phone's back gesture closes the details first
                BackHandler(enabled = recipe != null) { selectedId = null }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (recipe != null) {
                        RecipeDetailScreen(
                            recipe = recipe,
                            onBack = { selectedId = null },
                            modifier = Modifier.padding(innerPadding)
                        )
                    } else {
                        RecipeListScreen(
                            vm = vm,
                            onRecipeClick = { selectedId = it.id },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyRecipeAppTheme {
        Greeting("Android")
    }
}
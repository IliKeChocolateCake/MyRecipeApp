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
import kotlinx.coroutines.launch
import androidx.activity.viewModels
import com.example.myrecipeapp.ui.RecipeListScreen
import com.example.myrecipeapp.viewmodel.RecipeViewModel

class MainActivity : ComponentActivity() {
    private val vm: RecipeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyRecipeAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RecipeListScreen(
                        vm = vm,
                        onRecipeClick = { /* details screen comes next */ },
                        modifier = Modifier.padding(innerPadding)
                    )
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
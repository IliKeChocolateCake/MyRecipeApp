package com.example.myrecipeapp.data.repository
import com.example.myrecipeapp.data.model.Recipe
import com.example.myrecipeapp.data.model.RecipePage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class RecipeRepository {

    // suspend = Kotlin's async. withContext(IO) runs the work off the main thread.
    suspend fun fetchRecipes(
        query: String? = null,
        limit: Int = 10,
        skip: Int = 0
    ): RecipePage = withContext(Dispatchers.IO){
        val address = if (query.isNullOrBlank()) {
            "https://dummyjson.com/recipes?limit=$limit&skip=$skip"
        } else {
            "https://dummyjson.com/recipes/search?q=${URLEncoder.encode(query, "UTF-8")}"
        }

        val conn = URL(address).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000
            if (conn.responseCode != 200) {
                throw IOException("Server error: ${conn.responseCode}")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val array = json.getJSONArray("recipes")
            RecipePage(
                recipes = List(array.length()) { i -> array.getJSONObject(i).toRecipe() },
                total = json.optInt("total", array.length())
            )
        } finally {
            conn.disconnect()
        }
    }
}

private fun JSONArray.toStringList(): List<String> = List(length()) { getString(it) }

private fun JSONObject.toRecipe() = Recipe(
    id = getInt("id"),
    name = getString("name"),
    image = optString("image"),
    difficulty = optString("difficulty"),
    cuisine = optString("cuisine"),
    rating = optDouble("rating", 0.0),
    reviewCount = optInt("reviewCount"),
    prepTimeMinutes = optInt("prepTimeMinutes"),
    cookTimeMinutes = optInt("cookTimeMinutes"),
    servings = optInt("servings"),
    caloriesPerServing = optInt("caloriesPerServing"),
    ingredients = getJSONArray("ingredients").toStringList(),
    instructions = getJSONArray("instructions").toStringList(),
    tags = optJSONArray("tags")?.toStringList() ?: emptyList(),
    mealType = optJSONArray("mealType")?.toStringList() ?: emptyList()
)
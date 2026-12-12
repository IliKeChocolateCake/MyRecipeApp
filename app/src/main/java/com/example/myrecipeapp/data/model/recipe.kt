package com.example.myrecipeapp.data.model

data class Recipe(
    // the fields come from the API response
    val id: Int,
    val name: String,
    val image: String,
    val difficulty: String,
    val cuisine: String,
    val rating: Double,
    val reviewCount: Int,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int,
    val caloriesPerServing: Int,
    val ingredients: List<String>,
    val instructions: List<String>,
    val tags: List<String>,
    val mealType: List<String>
) {
    // computed property: no storage, calculated each time it's read
    val totalTimeMinutes: Int
        get() = prepTimeMinutes + cookTimeMinutes
}

data class RecipePage(
    val recipes: List<Recipe>,
    val total: Int
)
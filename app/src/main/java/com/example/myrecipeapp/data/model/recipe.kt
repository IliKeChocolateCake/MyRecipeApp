package com.example.myrecipeapp.data.model

data class Recipe(

    //the model included parameters inside the API
    val id: Int,
    val name: String,
    val image: String,
    val cuisine: String,
    val rating: Double,
    val reviewCount: Int,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val sevings: Int,
    val caloriesPerServing: Int,
    val ingredients: List<String>,
    val instructions: List<String>,
    val mealTags: List<String>,
    val mealType: List<String>



){
    // computed property: no storage, calculated each time it's read
    val totalTimeMinutes: Int
        get() = prepTimeMinutes + cookTimeMinutes
}
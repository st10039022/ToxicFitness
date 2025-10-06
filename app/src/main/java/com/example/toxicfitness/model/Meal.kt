package com.example.toxicfitness.model

data class Meal(
    val id: String? = null,
    val name: String = "",
    val calories: Double = 0.0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatsG: Double = 0.0,
    val ingredients: List<String> = emptyList()
)

package com.example.toxicfitness.model

data class MealDay(
    val dayName: String = "",
    val meals: List<Meal> = emptyList()
)

package com.example.toxicfitness.model

data class MealPlan(
    val id: String? = null,
    val userId: String = "",
    val name: String = "",
    val dailyCaloriesTarget: Double = 0.0,
    val totalCalories: Double = 0.0,
    val days: List<MealDay> = emptyList(),
    val meals: List<Meal> = emptyList()
)

package com.example.toxicfitness.models

data class Progress(
    val userId: String = "",
    val date: String = "",            // "2025-10-05" format
    val completedWorkouts: Int = 0,
    val totalWorkouts: Int = 0,
    val caloriesConsumed: Double = 0.0,  // optional, for future
    val streak: Int = 0                  // consecutive days
)

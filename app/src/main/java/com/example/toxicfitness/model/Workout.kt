package com.example.toxicfitness.models

data class Workout(
    val id: String? = null,
    val name: String = "",
    val description: String = "",
    val reps: Int = 0,
    val sets: Int = 0,
    val restSeconds: Int = 60,
    val equipment: List<String> = emptyList(),
    val difficulty: String = "medium",
    val completed: Boolean = false,           //track if workout is done
    val date: Long = System.currentTimeMillis() //timestamp of workout
)

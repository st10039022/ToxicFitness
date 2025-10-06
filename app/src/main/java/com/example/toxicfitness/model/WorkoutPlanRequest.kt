package com.example.toxicfitness.models

data class WorkoutPlanRequest(
    val userId: String,
    val goal: String,
    val location: String,
    val difficulty: String
)

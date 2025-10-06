package com.example.toxicfitness.models

data class UserGoal(
    val id: String? = null,                // for backend/MongoDB
    val userId: String = "",
    val name: String = "",
    val age: Int = 0,
    val weight: Double = 0.0,
    val height: Double = 0.0,
    val gender: String = "",
    val goal: String = "",                 // e.g. "Bulking", "Cutting", etc.
    val activityLevel: String = "moderate",
    val preferredLocation: String = "gym",
    val allergies: List<String> = emptyList(),
    val createdAt: String? = null
)

package com.example.toxicfitness.models

import androidx.annotation.Keep

@Keep
data class WorkoutPlan(
    val id: String? = null,          // may be null if API doesn’t return it
    val userId: String = "",
    val goalType: String = "",
    val days: List<WorkoutDay> = emptyList()
)

@Keep
data class WorkoutDay(
    val dayName: String = "",
    val warmup: List<String> = emptyList(),
    val items: List<WorkoutItem> = emptyList(),   // matches API “items”
    val cooldown: List<String> = emptyList()
)

@Keep
data class WorkoutItem(
    val exerciseId: String? = null,
    val name: String = "",
    val sets: Int = 0,
    val reps: String = "",
    val restSeconds: Int = 0
)

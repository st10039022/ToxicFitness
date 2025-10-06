package com.example.toxicfitness.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toxicfitness.models.Workout
import com.example.toxicfitness.repository.Repository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WorkoutViewModel(private val repository: Repository) : ViewModel() {

    private val _workouts = MutableStateFlow<List<Workout>>(emptyList())
    val workouts: StateFlow<List<Workout>> = _workouts

    // Fetch all workouts from Firestore
    fun fetchWorkouts() {
        viewModelScope.launch {
            val workoutList = repository.getWorkouts()
            _workouts.value = workoutList
        }
    }

    // Add a workout and refresh the list
    fun addWorkout(workout: Workout) {
        viewModelScope.launch {
            val success = repository.createWorkout(workout)
            if (success) {
                fetchWorkouts()
            }
        }
    }

    // Delete a workout and refresh the list
    fun removeWorkout(id: String) {
        viewModelScope.launch {
            val deleted = repository.deleteWorkout(id)
            if (deleted) {
                fetchWorkouts()
            }
        }
    }
}

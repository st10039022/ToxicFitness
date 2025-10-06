package com.example.toxicfitness.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toxicfitness.models.UserGoal
import com.example.toxicfitness.repository.Repository
import kotlinx.coroutines.launch

class FitnessGoalsViewModel(private val repository: Repository) : ViewModel() {

    // Save a UserGoal and return success via callback
    fun saveUserGoal(userGoal: UserGoal, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val success = repository.createUserGoal(userGoal)
                onComplete(success)
            } catch (e: Exception) {
                e.printStackTrace()
                onComplete(false)
            }
        }
    }

    // Load the current user's goal
    fun loadUserGoal(onComplete: (UserGoal?) -> Unit) {
        viewModelScope.launch {
            try {
                val userGoal = repository.getUserGoal()
                onComplete(userGoal)
            } catch (e: Exception) {
                e.printStackTrace()
                onComplete(null)
            }
        }
    }
}

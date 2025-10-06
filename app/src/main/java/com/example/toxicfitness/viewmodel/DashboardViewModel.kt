package com.example.toxicfitness.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toxicfitness.model.MealPlan
import com.example.toxicfitness.models.UserGoal
import com.example.toxicfitness.models.Workout
import com.example.toxicfitness.repository.Repository
import kotlinx.coroutines.launch
import java.util.*

class DashboardViewModel(private val repository: Repository) : ViewModel() {

    private val _userGoal = MutableLiveData<UserGoal?>()
    val userGoal: LiveData<UserGoal?> = _userGoal

    private val _workoutsThisWeek = MutableLiveData<List<Workout>>()
    val workoutsThisWeek: LiveData<List<Workout>> = _workoutsThisWeek

    private val _completedWorkoutCount = MutableLiveData<Int>()
    val completedWorkoutCount: LiveData<Int> = _completedWorkoutCount

    private val _mealPlan = MutableLiveData<MealPlan?>()
    val mealPlan: LiveData<MealPlan?> = _mealPlan

    private val _goalsCompletedPercent = MutableLiveData<Int>()
    val goalsCompletedPercent: LiveData<Int> = _goalsCompletedPercent

    // --- Load all dashboard data ---
    fun loadDashboardData() {
        viewModelScope.launch {
            try {
                // Load user goal (from Firestore)
                val goal = repository.getUserGoal()
                _userGoal.value = goal

                // Load workouts (from Firestore)
                val allWorkouts = repository.getWorkouts()
                val thisWeek = allWorkouts.filter { it.isThisWeek() }
                _workoutsThisWeek.value = thisWeek
                _completedWorkoutCount.value = thisWeek.count { it.completed }

                // Compute simple progress percent
                _goalsCompletedPercent.value =
                    if (thisWeek.isEmpty()) 0
                    else ((thisWeek.count { it.completed } * 100.0) / thisWeek.size).toInt()

                // Load meal plan (from Firestore)
                val plan = repository.getMealPlan()
                _mealPlan.value = plan

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

// --- Extension function to check if a workout is from the current week ---
fun Workout.isThisWeek(): Boolean {
    val cal = Calendar.getInstance()
    val currentWeek = cal.get(Calendar.WEEK_OF_YEAR)
    val currentYear = cal.get(Calendar.YEAR)

    cal.timeInMillis = this.date
    val workoutWeek = cal.get(Calendar.WEEK_OF_YEAR)
    val workoutYear = cal.get(Calendar.YEAR)

    return workoutWeek == currentWeek && workoutYear == currentYear
}

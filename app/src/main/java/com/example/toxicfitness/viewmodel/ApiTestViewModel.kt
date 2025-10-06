package com.example.toxicfitness.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toxicfitness.models.UserGoal
import com.example.toxicfitness.repository.Repository
import kotlinx.coroutines.launch

class ApiTestViewModel(private val repository: Repository) : ViewModel() {

    fun testApiConnection(onResult: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val userGoal = UserGoal(
                    userId = "demo123",
                    name = "John Doe",
                    age = 25,
                    weight = 70.0,
                    height = 175.0,
                    gender = "Male",
                    goal = "Bulking",
                    activityLevel = "moderate",
                    preferredLocation = "gym",
                    allergies = emptyList()
                )

                val mealPlan = repository.generateMealPlanFromApi(userGoal)

                if (mealPlan != null) {
                    val result = "API working!\n\nCalories Target: ${mealPlan.dailyCaloriesTarget}\n" +
                            "Days: ${mealPlan.days.size}\nUser: ${mealPlan.userId}"
                    Log.d("ApiTest", result)
                    onResult(result)
                } else {
                    Log.e("ApiTest", "API returned null or error")
                    onResult("API returned null or error")
                }

            } catch (e: Exception) {
                val err = "Error: ${e.message}"
                Log.e("ApiTest", err, e)
                onResult(err)
            }
        }
    }
}

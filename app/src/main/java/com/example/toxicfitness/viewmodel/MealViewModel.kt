package com.example.toxicfitness.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.toxicfitness.model.Meal
import com.example.toxicfitness.repository.Repository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MealViewModel(private val repository: Repository) : ViewModel() {

    // Holds the current list of meals
    private val _meals = MutableStateFlow<List<Meal>>(emptyList())
    val meals: StateFlow<List<Meal>> = _meals

    // Fetch all meals (from API)
    fun fetchMeals() {
        viewModelScope.launch {
            val mealList = repository.getMeals()
            _meals.value = mealList
        }
    }

    // Add a new meal and refresh the list
    fun addMeal(meal: Meal) {
        viewModelScope.launch {
            val created = repository.createMeal(meal)
            if (created) {
                fetchMeals()
            }
        }
    }
}

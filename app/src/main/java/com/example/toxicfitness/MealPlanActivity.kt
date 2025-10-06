package com.example.toxicfitness

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.toxicfitness.model.Meal
import com.example.toxicfitness.model.MealDay
import com.example.toxicfitness.model.MealPlan
import com.example.toxicfitness.repository.Repository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class MealPlanActivity : AppCompatActivity() {

    private lateinit var tvCalories: TextView
    private lateinit var recyclerView: RecyclerView
    private val repository = Repository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_meal_plan)

        tvCalories = findViewById(R.id.tvCalories)
        recyclerView = findViewById(R.id.recyclerMeals)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            tvCalories.text = "No user logged in"
            return
        }

        lifecycleScope.launch {
            try {
                val mealPlan = repository.getMealPlan()
                if (mealPlan != null) {
                    bindMealPlan(mealPlan)
                } else {
                    tvCalories.text = "No meal plan found for this user."
                }
            } catch (e: Exception) {
                tvCalories.text = "Error loading meal plan"
                Log.e("MealPlanActivity", "Error loading meal plan: ${e.message}", e)
            }
        }
    }

    private fun bindMealPlan(mealPlan: MealPlan) {
        tvCalories.text = "Daily Target: ${mealPlan.dailyCaloriesTarget} kcal"
        recyclerView.adapter = DayAdapter(mealPlan.days)
    }

    // -------------------- ADAPTER FOR DAYS --------------------
    class DayAdapter(private val days: List<MealDay>) :
        RecyclerView.Adapter<DayAdapter.DayViewHolder>() {

        inner class DayViewHolder(val view: android.view.View) :
            RecyclerView.ViewHolder(view) {
            val tvDayName: TextView = view.findViewById(R.id.tvDayName)
            val recyclerMeals: RecyclerView = view.findViewById(R.id.recyclerDayMeals)
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): DayViewHolder {
            val view = android.view.LayoutInflater.from(parent.context)
                .inflate(R.layout.item_meal_day, parent, false)
            return DayViewHolder(view)
        }

        override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
            val day = days[position]
            holder.tvDayName.text = " ${day.dayName}"
            holder.recyclerMeals.layoutManager = LinearLayoutManager(holder.view.context)
            holder.recyclerMeals.adapter = MealAdapter(day.meals)
        }

        override fun getItemCount() = days.size
    }

    // -------------------- ADAPTER FOR MEALS --------------------
    class MealAdapter(private val meals: List<Meal>) :
        RecyclerView.Adapter<MealAdapter.MealViewHolder>() {

        inner class MealViewHolder(val view: android.view.View) :
            RecyclerView.ViewHolder(view) {
            val tvName: TextView = view.findViewById(R.id.tvMealName)
            val tvCalories: TextView = view.findViewById(R.id.tvMealCalories)
            val tvMacros: TextView = view.findViewById(R.id.tvMealMacros)
            val tvIngredients: TextView = view.findViewById(R.id.tvMealIngredients)
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): MealViewHolder {
            val view = android.view.LayoutInflater.from(parent.context)
                .inflate(R.layout.item_meal, parent, false)
            return MealViewHolder(view)
        }

        override fun onBindViewHolder(holder: MealViewHolder, position: Int) {
            val meal = meals[position]
            holder.tvName.text = meal.name.ifEmpty { "Unnamed Meal" }
            holder.tvCalories.text = "${meal.calories} kcal"
            holder.tvMacros.text =
                "P: ${meal.proteinG}g | C: ${meal.carbsG}g | F: ${meal.fatsG}g"

            holder.tvIngredients.text = if (meal.ingredients.isNotEmpty()) {
                meal.ingredients.joinToString("\n• ", prefix = "• ")
            } else {
                "No ingredients listed"
            }
        }

        override fun getItemCount() = meals.size
    }
}

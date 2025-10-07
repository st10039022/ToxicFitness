package com.example.toxicfitness

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.toxicfitness.databinding.ActivityMainBinding
import com.example.toxicfitness.models.UserGoal
import com.example.toxicfitness.repository.Repository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val firestore = FirebaseFirestore.getInstance()
    private val repository = Repository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        if (currentUser == null) {
            Toast.makeText(this, "Please log in first.", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // -------------------- NAVIGATION --------------------
        findViewById<ImageButton>(R.id.ProfileBtn).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        binding.cardFitnessGoals.setOnClickListener {
            startActivity(Intent(this, FitnessGoalsActivity::class.java))
        }

        findViewById<ImageView>(R.id.btnNutrition).setOnClickListener {
            startActivity(Intent(this, MealPlanActivity::class.java))
        }

        findViewById<ImageView>(R.id.btnWorkouts).setOnClickListener {
            startActivity(Intent(this, WorkoutPlanActivity::class.java))
        }

        findViewById<ImageButton>(R.id.btnNotifications).setOnClickListener {
            Toast.makeText(this, "Notifications coming soon!", Toast.LENGTH_SHORT).show()
        }

        // Check for meal & workout plans
        checkOrGenerateMealPlan(currentUser.uid)
        checkOrGenerateWorkoutPlan(currentUser.uid)
    }

    // -------------------- MEAL PLAN GENERATION --------------------
    private fun checkOrGenerateMealPlan(userId: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val goalSnapshot = firestore.collection("users")
                    .document(userId)
                    .collection("userGoals")
                    .document("goalData")
                    .get()
                    .await()

                val userGoal = goalSnapshot.toObject(UserGoal::class.java)

                if (userGoal == null) {
                    Log.d("MainActivity", "No user goals found yet. Skipping meal plan generation.")
                    runOnUiThread {
                        Toast.makeText(
                            this@MainActivity,
                            "Welcome! You can set your fitness goals anytime to unlock meal plans.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    return@launch
                }

                val mealSnapshot = firestore.collection("mealPlans")
                    .whereEqualTo("userId", userId)
                    .get()
                    .await()

                if (mealSnapshot.isEmpty) {
                    Log.d("MainActivity", "No meal plan found. Generating via API...")
                    val generatedPlan = repository.generateMealPlanFromApi(userGoal)

                    if (generatedPlan != null) {
                        firestore.collection("mealPlans").document().set(generatedPlan).await()
                        runOnUiThread {
                            Toast.makeText(
                                this@MainActivity,
                                "Your personalized meal plan has been generated!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        runOnUiThread {
                            Toast.makeText(
                                this@MainActivity,
                                "Meal plan generation failed.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                } else {
                    Log.d("MainActivity", "Meal plan already exists.")
                }

            } catch (e: Exception) {
                Log.e("MainActivity", "Error checking/generating meal plan: ${e.message}", e)
            }
        }
    }

    // -------------------- WORKOUT PLAN GENERATION --------------------
    private fun checkOrGenerateWorkoutPlan(userId: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val goalSnapshot = firestore.collection("users")
                    .document(userId)
                    .collection("userGoals")
                    .document("goalData")
                    .get()
                    .await()

                val userGoal = goalSnapshot.toObject(UserGoal::class.java)
                if (userGoal == null) {
                    Log.d("MainActivity", "No user goals found yet. Skipping workout plan generation.")
                    runOnUiThread {
                        Toast.makeText(
                            this@MainActivity,
                            "Set your fitness goals to generate custom workout plans.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return@launch
                }

                // Check if user already has a workout plan stored
                val workoutSnapshot = firestore.collection("users")
                    .document(userId)
                    .collection("workoutPlans")
                    .document("planData")
                    .get()
                    .await()

                if (workoutSnapshot.exists()) {
                    Log.d("MainActivity", "Workout plan already exists.")
                    return@launch
                }

                // Map preferred location + activity level → backend parameters
                val location = when (userGoal.preferredLocation.lowercase()) {
                    "home" -> "home"
                    "gym" -> "gym"
                    else -> "home"
                }
                val difficulty = when (userGoal.activityLevel.lowercase()) {
                    "very active" -> "advanced"
                    "moderately active" -> "intermediate"
                    "lightly active", "sedentary" -> "beginner"
                    else -> "beginner"
                }

                Log.d("MainActivity", "No workout plan found. Generating via API...")

                val generatedPlan = repository.generateWorkoutPlan(
                    goal = userGoal.goal.lowercase(),
                    location = location,
                    difficulty = difficulty
                )

                if (generatedPlan != null) {
                    runOnUiThread {
                        Toast.makeText(
                            this@MainActivity,
                            "Your personalized workout plan has been generated!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    runOnUiThread {
                        Toast.makeText(
                            this@MainActivity,
                            "Workout plan generation failed.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            } catch (e: Exception) {
                Log.e("MainActivity", "Error checking/generating workout plan: ${e.message}", e)
            }
        }
    }
}

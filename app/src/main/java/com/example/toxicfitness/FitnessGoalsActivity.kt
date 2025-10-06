package com.example.toxicfitness

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.toxicfitness.model.MealPlan
import com.example.toxicfitness.models.UserGoal
import com.example.toxicfitness.repository.Repository
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FitnessGoalsActivity : AppCompatActivity() {

    private var selectedGender: String? = null
    private var selectedGoal: String? = null
    private var age = 25
    private var height = 175
    private var weight = 70
    private val repository = Repository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_fitness_goals)

        // -------------------- UI ELEMENTS --------------------
        val etName = findViewById<EditText>(R.id.etName)
        val spinnerActivityLevel = findViewById<Spinner>(R.id.spinnerActivityLevel)
        val spinnerPreferredLocation = findViewById<Spinner>(R.id.spinnerPreferredLocation)
        val etAllergies = findViewById<EditText>(R.id.etAllergies)

        val activityLevels = arrayOf("Sedentary", "Lightly Active", "Moderately Active", "Very Active")
        val locations = arrayOf("Home", "Gym", "Outdoor")

        // -------------------- CUSTOM WHITE SPINNER ADAPTERS --------------------
        val spinnerAdapter = ArrayAdapter(
            this,
            R.layout.spinner_item_dark,
            activityLevels
        )
        spinnerAdapter.setDropDownViewResource(R.layout.spinner_dropdown_dark)
        spinnerActivityLevel.adapter = spinnerAdapter

        val locationAdapter = ArrayAdapter(
            this,
            R.layout.spinner_item_dark,
            locations
        )
        locationAdapter.setDropDownViewResource(R.layout.spinner_dropdown_dark)
        spinnerPreferredLocation.adapter = locationAdapter

        val cardMale = findViewById<MaterialCardView>(R.id.cardMale)
        val cardFemale = findViewById<MaterialCardView>(R.id.cardFemale)
        val cardMuscle = findViewById<MaterialCardView>(R.id.cardMuscle)
        val cardFatLoss = findViewById<MaterialCardView>(R.id.cardFatLoss)

        val agePicker = findViewById<NumberPicker>(R.id.agePicker)
        val heightPicker = findViewById<NumberPicker>(R.id.heightPicker)
        val weightPicker = findViewById<NumberPicker>(R.id.weightPicker)

        val btnContinue = findViewById<MaterialButton>(R.id.btnContinue)

        // -------------------- PICKER SETUP --------------------
        setupPicker(agePicker, 10, 100, age)
        setupPicker(heightPicker, 100, 250, height)
        setupPicker(weightPicker, 30, 200, weight)

        agePicker.setOnValueChangedListener { _, _, newVal -> age = newVal }
        heightPicker.setOnValueChangedListener { _, _, newVal -> height = newVal }
        weightPicker.setOnValueChangedListener { _, _, newVal -> weight = newVal }

        // -------------------- CARD SELECTION --------------------
        cardMale.setOnClickListener { selectGender("Male", cardMale, cardFemale) }
        cardFemale.setOnClickListener { selectGender("Female", cardMale, cardFemale) }
        cardMuscle.setOnClickListener { selectGoal("Bulking", cardMuscle, cardFatLoss) }
        cardFatLoss.setOnClickListener { selectGoal("Cutting", cardMuscle, cardFatLoss) }

        // -------------------- CONTINUE BUTTON --------------------
        btnContinue.setOnClickListener {
            val name = etName.text.toString().trim()
            if (name.isEmpty() || selectedGender == null || selectedGoal == null) {
                Toast.makeText(this, "Please fill in name, gender, and goal", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser == null) {
                Toast.makeText(this, "No authenticated user found.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val activityLevel = spinnerActivityLevel.selectedItem?.toString() ?: "Sedentary"
            val preferredLocationUi = spinnerPreferredLocation.selectedItem?.toString() ?: "Home"
            val preferredLocation = when (preferredLocationUi.lowercase()) {
                "home" -> "home"
                "gym" -> "gym"
                else -> "home" // map "Outdoor" to home/bodyweight for now
            }
            val difficulty = when (activityLevel.lowercase()) {
                "very active" -> "advanced"
                "moderately active" -> "intermediate"
                "lightly active", "sedentary" -> "beginner"
                else -> "beginner"
            }

            val allergies = etAllergies.text.toString()
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            val userGoal = UserGoal(
                userId = currentUser.uid,
                name = name,
                age = age,
                weight = weight.toDouble(),
                height = height.toDouble(),
                gender = selectedGender!!,
                goal = selectedGoal!!,
                activityLevel = activityLevel,
                preferredLocation = preferredLocationUi,
                allergies = allergies
            )

            lifecycleScope.launch(Dispatchers.IO) {
                val goalSaved = repository.createUserGoal(userGoal)

                if (goalSaved) {
                    val mealPlan: MealPlan? = repository.generateMealPlanFromApi(userGoal)
                    val workoutPlan = repository.generateWorkoutPlan(
                        goal = userGoal.goal.lowercase(),
                        location = preferredLocation,     // "home" or "gym"
                        difficulty = difficulty           // "beginner" | "intermediate" | "advanced"
                    )

                    withContext(Dispatchers.Main) {
                        if (mealPlan != null && workoutPlan != null) {
                            Toast.makeText(
                                this@FitnessGoalsActivity,
                                "Plans generated successfully!",
                                Toast.LENGTH_SHORT
                            ).show()
                            startActivity(Intent(this@FitnessGoalsActivity, WorkoutPlanActivity::class.java))
                            finish()
                        } else {
                            Toast.makeText(
                                this@FitnessGoalsActivity,
                                "Failed to generate one or more plans.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@FitnessGoalsActivity,
                            "Failed to save user goal.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    // -------------------- HELPER: Setup Pickers (visible white numbers) --------------------
    private fun setupPicker(picker: NumberPicker, min: Int, max: Int, value: Int) {
        picker.minValue = min
        picker.maxValue = max
        picker.value = value
        picker.textColorCompat(ContextCompat.getColor(this, android.R.color.white))
        picker.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent))
    }

    // -------------------- EXTENSION: Force visible text (no reflection for API 35+) --------------------
    private fun NumberPicker.textColorCompat(color: Int) {
        try {
            for (i in 0 until childCount) {
                val child = getChildAt(i)
                if (child is EditText) {
                    child.setTextColor(color)
                    child.highlightColor = color
                }
            }
        } catch (_: Exception) { }
    }

    // -------------------- SELECTION HELPERS --------------------
    private fun selectGender(gender: String, maleCard: MaterialCardView, femaleCard: MaterialCardView) {
        selectedGender = gender
        maleCard.strokeColor =
            if (gender == "Male") getColor(R.color.teal_200) else getColor(android.R.color.transparent)
        femaleCard.strokeColor =
            if (gender == "Female") getColor(R.color.pink) else getColor(android.R.color.transparent)
        maleCard.strokeWidth = if (gender == "Male") 4 else 0
        femaleCard.strokeWidth = if (gender == "Female") 4 else 0
    }

    private fun selectGoal(goal: String, muscleCard: MaterialCardView, fatLossCard: MaterialCardView) {
        selectedGoal = goal
        muscleCard.strokeColor =
            if (goal == "Bulking") getColor(R.color.lime) else getColor(android.R.color.transparent)
        fatLossCard.strokeColor =
            if (goal == "Cutting") getColor(R.color.lime) else getColor(android.R.color.transparent)
        muscleCard.strokeWidth = if (goal == "Bulking") 4 else 0
        fatLossCard.strokeWidth = if (goal == "Cutting") 4 else 0
    }
}

package com.example.toxicfitness

import android.os.Bundle
import android.widget.NumberPicker
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class FitnessGoalsActivity : AppCompatActivity() {

    private var selectedGender: String? = null
    private var selectedGoal: String? = null
    private var age = 25
    private var height = 175
    private var weight = 70

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_fitness_goals)

        //Gender cards
        val cardMale = findViewById<MaterialCardView>(R.id.cardMale)
        val cardFemale = findViewById<MaterialCardView>(R.id.cardFemale)

        cardMale.setOnClickListener {
            selectedGender = "Male"
            cardMale.setCardBackgroundColor(resources.getColor(R.color.selected_card, null))
            cardFemale.setCardBackgroundColor(resources.getColor(R.color.unselected_card, null))
        }

        cardFemale.setOnClickListener {
            selectedGender = "Female"
            cardFemale.setCardBackgroundColor(resources.getColor(R.color.selected_card, null))
            cardMale.setCardBackgroundColor(resources.getColor(R.color.unselected_card, null))
        }

        //NumberPickers - Age, Height, Weight
        val agePicker = findViewById<NumberPicker>(R.id.agePicker)
        val heightPicker = findViewById<NumberPicker>(R.id.heightPicker)
        val weightPicker = findViewById<NumberPicker>(R.id.weightPicker)

        agePicker.value = age
        heightPicker.value = height
        weightPicker.value = weight

        agePicker.setOnValueChangedListener { _, _, newVal -> age = newVal }
        heightPicker.setOnValueChangedListener { _, _, newVal -> height = newVal }
        weightPicker.setOnValueChangedListener { _, _, newVal -> weight = newVal }

        //Fitness goal cards (Add more later)
        val cardMuscle = findViewById<MaterialCardView>(R.id.cardMuscle)
        val cardFatLoss = findViewById<MaterialCardView>(R.id.cardFatLoss)

        cardMuscle.setOnClickListener {
            selectedGoal = "Muscle Growth"
            cardMuscle.setCardBackgroundColor(resources.getColor(R.color.selected_card, null))
            cardFatLoss.setCardBackgroundColor(resources.getColor(R.color.unselected_card, null))
        }

        cardFatLoss.setOnClickListener {
            selectedGoal = "Fat Loss"
            cardFatLoss.setCardBackgroundColor(resources.getColor(R.color.selected_card, null))
            cardMuscle.setCardBackgroundColor(resources.getColor(R.color.unselected_card, null))
        }

        //Continue button
        val btnContinue = findViewById<MaterialButton>(R.id.btnContinue)
        btnContinue.setOnClickListener {

            //Simple validation
            if (selectedGender == null || selectedGoal == null) {
                android.widget.Toast.makeText(this, "Please select gender and goal", android.widget.Toast.LENGTH_SHORT).show()
            } else {

                //Save to database
                //Example - print to log
                android.util.Log.d("FitnessInfo", "Gender: $selectedGender, Age: $age, Height: $height, Weight: $weight, Goal: $selectedGoal")
            }
        }

    }
}

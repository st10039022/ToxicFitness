package com.example.toxicfitness

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.toxicfitness.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //Navigate to Profile
        binding.ProfileBtn.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        //Fitness Goals card click - Nav to Fitness Goals
        val cardFitnessGoals = findViewById<CardView>(R.id.cardFitnessGoals)
        cardFitnessGoals.setOnClickListener {
            val intent = Intent(this, FitnessGoalsActivity::class.java)
            startActivity(intent)
        }
    }
}

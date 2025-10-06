package com.example.toxicfitness

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.toxicfitness.models.WorkoutDay
import com.example.toxicfitness.models.WorkoutPlan
import com.example.toxicfitness.repository.Repository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class WorkoutPlanActivity : AppCompatActivity() {

    private val repository = Repository()
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvHeader: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workout_plan)

        recyclerView = findViewById(R.id.recyclerWorkoutDays)
        tvHeader = findViewById(R.id.tvWorkoutHeader)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        lifecycleScope.launch {
            try {
                val workoutPlan = repository.getWorkoutPlan()
                if (workoutPlan != null) {
                    bindWorkoutPlan(workoutPlan)
                } else {
                    tvHeader.text = "No workout plan found."
                }
            } catch (e: Exception) {
                Log.e("WorkoutPlanActivity", "Error loading plan: ${e.message}", e)
                Toast.makeText(this@WorkoutPlanActivity, "Failed to load plan.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun bindWorkoutPlan(plan: WorkoutPlan) {
        tvHeader.text = "Goal: ${plan.goalType.uppercase()}"
        recyclerView.adapter = WorkoutDayAdapter(plan.days)
    }

    // -------------------- ADAPTER --------------------
    class WorkoutDayAdapter(private val days: List<WorkoutDay>) :
        RecyclerView.Adapter<WorkoutDayAdapter.DayViewHolder>() {

        inner class DayViewHolder(val view: android.view.View) : RecyclerView.ViewHolder(view) {
            val tvDayName: TextView = view.findViewById(R.id.tvDayName)
            val tvExercises: TextView = view.findViewById(R.id.tvExercises)
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): DayViewHolder {
            val view = android.view.LayoutInflater.from(parent.context)
                .inflate(R.layout.item_workout_day, parent, false)
            return DayViewHolder(view)
        }

        override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
            val day = days[position]

            val warmupText = if (day.warmup.isNotEmpty())
                "🔥 Warmup:\n${day.warmup.joinToString("\n• ", prefix = "• ")}\n\n" else ""

            val itemsText = if (day.items.isNotEmpty())
                "🏋️ Exercises:\n" + day.items.joinToString("\n") { ex ->
                    "• ${ex.name} (${ex.sets}x${ex.reps}, Rest: ${ex.restSeconds}s)"
                } + "\n\n" else ""

            val cooldownText = if (day.cooldown.isNotEmpty())
                "🧘 Cooldown:\n${day.cooldown.joinToString("\n• ", prefix = "• ")}" else ""

            holder.tvDayName.text = day.dayName
            holder.tvExercises.text = warmupText + itemsText + cooldownText
        }

        override fun getItemCount() = days.size
    }
}

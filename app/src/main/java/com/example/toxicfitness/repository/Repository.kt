package com.example.toxicfitness.repository

import android.util.Log
import com.example.toxicfitness.model.Meal
import com.example.toxicfitness.model.MealPlan
import com.example.toxicfitness.models.*
import com.example.toxicfitness.network.RetrofitClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

class Repository {

    private val api = RetrofitClient.apiService
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // -------------------- USER --------------------
    suspend fun saveUserProfile(user: User): Boolean {
        return try {
            val uid = auth.currentUser?.uid ?: return false
            firestore.collection("users").document(uid).set(user).await()
            true
        } catch (e: Exception) {
            Log.e("Repository", "saveUserProfile failed", e)
            false
        }
    }

    suspend fun getUserProfile(): User? {
        return try {
            val uid = auth.currentUser?.uid ?: return null
            val snapshot = firestore.collection("users").document(uid).get().await()
            snapshot.toObject(User::class.java)
        } catch (e: Exception) {
            Log.e("Repository", "getUserProfile failed", e)
            null
        }
    }

    // -------------------- USER GOALS --------------------
    suspend fun createUserGoal(userGoal: UserGoal): Boolean {
        return try {
            val uid = auth.currentUser?.uid ?: return false
            val goalWithUid = userGoal.copy(userId = uid)

            firestore.collection("users")
                .document(uid)
                .collection("userGoals")
                .document("goalData")
                .set(goalWithUid)
                .await()

            true
        } catch (e: Exception) {
            Log.e("Repository", "createUserGoal failed", e)
            false
        }
    }

    suspend fun getUserGoal(): UserGoal? {
        return try {
            val uid = auth.currentUser?.uid ?: return null
            val snapshot = firestore.collection("users")
                .document(uid)
                .collection("userGoals")
                .document("goalData")
                .get()
                .await()
            snapshot.toObject(UserGoal::class.java)
        } catch (e: Exception) {
            Log.e("Repository", "getUserGoal failed", e)
            null
        }
    }

    // -------------------- MEAL PLANS --------------------
    suspend fun saveMealPlan(mealPlan: MealPlan): Boolean {
        return try {
            val uid = auth.currentUser?.uid ?: return false
            val planWithUid = mealPlan.copy(userId = uid)

            firestore.collection("users")
                .document(uid)
                .collection("mealPlans")
                .document("planData")
                .set(planWithUid)
                .await()

            true
        } catch (e: Exception) {
            Log.e("Repository", "saveMealPlan failed", e)
            false
        }
    }

    suspend fun getMealPlan(): MealPlan? {
        return try {
            val uid = auth.currentUser?.uid ?: return null
            val snapshot = firestore.collection("users")
                .document(uid)
                .collection("mealPlans")
                .document("planData")
                .get()
                .await()

            snapshot.toObject(MealPlan::class.java)
        } catch (e: Exception) {
            Log.e("Repository", "getMealPlan failed", e)
            null
        }
    }

    suspend fun generateMealPlanFromApi(userGoal: UserGoal): MealPlan? {
        return try {
            val uid = auth.currentUser?.uid ?: return null
            val goalWithUid = userGoal.copy(userId = uid)

            val generated = api.generateMealPlan(goalWithUid)
            val generatedWithUid = generated.copy(userId = uid)

            saveMealPlan(generatedWithUid)
            generatedWithUid
        } catch (e: Exception) {
            Log.e("Repository", "generateMealPlanFromApi failed", e)
            null
        }
    }

    suspend fun refreshMealPlanFromApi(): MealPlan? {
        return try {
            val uid = auth.currentUser?.uid ?: return null
            val plan = api.getMealPlanByUser(uid)
            val planWithUid = plan.copy(userId = uid)

            saveMealPlan(planWithUid)
            planWithUid
        } catch (e: Exception) {
            Log.e("Repository", "refreshMealPlanFromApi failed", e)
            null
        }
    }

    // -------------------- MEALS --------------------
    suspend fun getMeals(): List<Meal> {
        return try {
            api.getAllMeals()
        } catch (e: Exception) {
            Log.e("Repository", "getMeals failed", e)
            emptyList()
        }
    }

    suspend fun createMeal(meal: Meal): Boolean {
        return try {
            val createdMeal = api.createMeal(meal)
            val uid = auth.currentUser?.uid ?: return false

            firestore.collection("users")
                .document(uid)
                .collection("meals")
                .document(createdMeal.id ?: UUID.randomUUID().toString())
                .set(createdMeal)
                .await()

            true
        } catch (e: Exception) {
            Log.e("Repository", "createMeal failed", e)
            false
        }
    }

    // -------------------- WORKOUTS (simple list, not plans) --------------------
    suspend fun getWorkouts(): List<Workout> {
        return try {
            val uid = auth.currentUser?.uid ?: return emptyList()
            val snapshot = firestore.collection("users")
                .document(uid)
                .collection("workouts")
                .get()
                .await()

            snapshot.toObjects(Workout::class.java)
        } catch (e: Exception) {
            Log.e("Repository", "getWorkouts failed", e)
            emptyList()
        }
    }

    suspend fun createWorkout(workout: Workout): Boolean {
        return try {
            val created = api.createWorkout(workout)
            val uid = auth.currentUser?.uid ?: return false

            firestore.collection("users")
                .document(uid)
                .collection("workouts")
                .document(created.id ?: UUID.randomUUID().toString())
                .set(created)
                .await()

            true
        } catch (e: Exception) {
            Log.e("Repository", "createWorkout failed", e)
            false
        }
    }

    suspend fun deleteWorkout(id: String): Boolean {
        return try {
            api.deleteWorkout(id)
            val uid = auth.currentUser?.uid ?: return false

            firestore.collection("users")
                .document(uid)
                .collection("workouts")
                .document(id)
                .delete()
                .await()

            true
        } catch (e: Exception) {
            Log.e("Repository", "deleteWorkout failed", e)
            false
        }
    }

    // -------------------- WORKOUT PLANS --------------------
    suspend fun generateWorkoutPlan(goal: String, location: String, difficulty: String): WorkoutPlan? {
        return try {
            val uid = auth.currentUser?.uid ?: return null
            val request = WorkoutPlanRequest(
                userId = uid,
                goal = goal,
                location = location,
                difficulty = difficulty
            )

            val plan = api.generateWorkoutPlan(request)
            saveWorkoutPlan(plan)
            plan
        } catch (e: Exception) {
            Log.e("Repository", "generateWorkoutPlan failed", e)
            null
        }
    }

    suspend fun getWorkoutPlan(): WorkoutPlan? {
        return try {
            val uid = auth.currentUser?.uid ?: return null
            val plan = api.getWorkoutPlanByUser(uid)
            saveWorkoutPlan(plan)
            plan
        } catch (e: Exception) {
            Log.e("Repository", "getWorkoutPlan failed", e)
            null
        }
    }

    suspend fun deleteWorkoutPlan(): Boolean {
        return try {
            val uid = auth.currentUser?.uid ?: return false
            api.deleteWorkoutPlan(uid)

            firestore.collection("users")
                .document(uid)
                .collection("workoutPlans")
                .document("planData")
                .delete()
                .await()

            true
        } catch (e: Exception) {
            Log.e("Repository", "deleteWorkoutPlan failed", e)
            false
        }
    }

    private suspend fun saveWorkoutPlan(plan: WorkoutPlan) {
        try {
            val uid = auth.currentUser?.uid ?: return
            firestore.collection("users")
                .document(uid)
                .collection("workoutPlans")
                .document("planData")
                .set(plan)
                .await()
        } catch (e: Exception) {
            Log.e("Repository", "saveWorkoutPlan failed", e)
        }
    }

    // -------------------- PROGRESS TRACKING --------------------
    suspend fun saveProgress(progress: Progress): Boolean {
        return try {
            val uid = auth.currentUser?.uid ?: return false
            val progressWithUid = progress.copy(userId = uid)

            firestore.collection("users")
                .document(uid)
                .collection("progress")
                .document(progress.date)
                .set(progressWithUid)
                .await()

            true
        } catch (e: Exception) {
            Log.e("Repository", "saveProgress failed", e)
            false
        }
    }

    suspend fun getProgress(): List<Progress> {
        return try {
            val uid = auth.currentUser?.uid ?: return emptyList()
            val snapshot = firestore.collection("users")
                .document(uid)
                .collection("progress")
                .get()
                .await()
            snapshot.toObjects(Progress::class.java)
        } catch (e: Exception) {
            Log.e("Repository", "getProgress failed", e)
            emptyList()
        }
    }

    // -------------------- AUTH HELPERS --------------------
    fun getCurrentUserId(): String? = auth.currentUser?.uid

    fun logout() = auth.signOut()
}

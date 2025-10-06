package com.example.toxicfitness.network

import com.example.toxicfitness.model.Meal
import com.example.toxicfitness.model.MealPlan
import com.example.toxicfitness.models.UserGoal
import com.example.toxicfitness.models.Workout
import com.example.toxicfitness.models.WorkoutPlan
import com.example.toxicfitness.models.WorkoutPlanRequest
import retrofit2.http.*

interface ApiService {

    // -------------------- USER GOALS (optional, if backend supports) --------------------
    @GET("UserGoals")
    suspend fun getUserGoals(): List<UserGoal>

    @GET("UserGoals/{id}")
    suspend fun getUserGoalById(@Path("id") id: String): UserGoal

    @POST("UserGoals")
    suspend fun createUserGoal(@Body goal: UserGoal): UserGoal


    // -------------------- WORKOUTS (CRUD) --------------------
    @GET("Workouts")
    suspend fun getAllWorkouts(): List<Workout>

    @GET("Workouts/{id}")
    suspend fun getWorkoutById(@Path("id") id: String): Workout

    @POST("Workouts")
    suspend fun createWorkout(@Body workout: Workout): Workout

    @PUT("Workouts/{id}")
    suspend fun updateWorkout(@Path("id") id: String, @Body workout: Workout): Workout

    @DELETE("Workouts/{id}")
    suspend fun deleteWorkout(@Path("id") id: String)


    // -------------------- MEALS (CRUD) --------------------
    @GET("Meals")
    suspend fun getAllMeals(): List<Meal>

    @POST("Meals")
    suspend fun createMeal(@Body meal: Meal): Meal

    @PUT("Meals/{id}")
    suspend fun updateMeal(@Path("id") id: String, @Body meal: Meal): Meal

    @DELETE("Meals/{id}")
    suspend fun deleteMeal(@Path("id") id: String)


    // -------------------- MEAL PLANS --------------------
    @GET("MealPlans")
    suspend fun getAllMealPlans(): List<MealPlan>

    @GET("MealPlans/{userId}")
    suspend fun getMealPlanByUser(@Path("userId") userId: String): MealPlan

    @POST("MealPlans")
    suspend fun createMealPlan(@Body mealPlan: MealPlan): MealPlan

    @PUT("MealPlans/{userId}")
    suspend fun updateMealPlan(
        @Path("userId") userId: String,
        @Body mealPlan: MealPlan
    ): MealPlan

    @DELETE("MealPlans/{userId}")
    suspend fun deleteMealPlan(@Path("userId") userId: String)

    @POST("MealPlans/generate")
    suspend fun generateMealPlan(@Body goal: UserGoal): MealPlan


    // -------------------- WORKOUT PLANS (NEW) --------------------
    @POST("WorkoutPlans/generate")
    suspend fun generateWorkoutPlan(@Body request: WorkoutPlanRequest): WorkoutPlan

    @GET("WorkoutPlans/{userId}")
    suspend fun getWorkoutPlanByUser(@Path("userId") userId: String): WorkoutPlan

    @DELETE("WorkoutPlans/{userId}")
    suspend fun deleteWorkoutPlan(@Path("userId") userId: String)
}

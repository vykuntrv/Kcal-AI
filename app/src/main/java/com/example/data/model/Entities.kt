package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val age: Int = 28,
    val gender: String = "Male",
    val height: Double = 175.0,
    val currentWeight: Double = 75.0,
    val targetWeight: Double = 70.0,
    val activityLevel: String = "Moderately active",
    val goals: String = "Lose weight",
    val dietaryPreferences: String = "Vegetarian",
    val allergies: String = "",
    val medicalConditions: String = "",
    val foodCulture: String = "North Indian",
    val calorieTarget: Int = 1800,
    val proteinTarget: Int = 85,
    val carbTarget: Int = 225,
    val fatTarget: Int = 60,
    val waterTarget: Int = 2500, // in ml
    val onboardingCompleted: Boolean = false
)

@Entity(tableName = "meal_logs")
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val foodName: String,
    val portionSize: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val category: String, // "Breakfast", "Lunch", "Dinner", "Snack"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amountMl: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "weight_logs")
data class WeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val weight: Double,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "coach_messages")
data class CoachMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val content: String,
    val sender: String, // "USER" or "COACH"
    val timestamp: Long = System.currentTimeMillis()
)

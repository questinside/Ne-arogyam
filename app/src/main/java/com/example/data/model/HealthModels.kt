package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single-user profile
    val encryptedAge: String = "",
    val encryptedHeight: String = "",
    val encryptedWeight: String = "",
    val encryptedGender: String = "",
    val bmiValue: Double = 0.0,
    val encryptedHealthGoals: String = "",
    val encryptedMedicalConditions: String = "",
    val encryptedHealthAnalysis: String = "", // Gemini generated analysis (encrypted!)
    val encryptedMealPlanSuggestions: String = "" // Gemini generated meal plans (encrypted!)
)

@Entity(tableName = "yoga_routine")
data class YogaRoutine(
    @PrimaryKey val id: String, // e.g. "sun_salutation"
    val name: String,
    val description: String,
    val durationMinutes: Int,
    val difficulty: String, // Beginner, Intermediate, Advanced
    val poses: String, // Comma-separated list of poses
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalCompletions: Int = 0,
    val completionPercentage: Double = 0.0,
    val imageUrl: String = "" // Optional asset/photo reference
)

@Entity(tableName = "yoga_log")
data class YogaLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: String,
    val dateString: String, // "YYYY-MM-DD"
    val completedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "food_log")
data class FoodLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mealType: String, // Breakfast, Lunch, Dinner, Snack
    val foodName: String,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val photoBase64: String? = null, // Store food image securely as base64
    val timestamp: Long = System.currentTimeMillis(),
    val dateString: String // "YYYY-MM-DD"
)

@Entity(tableName = "daily_progress")
data class DailyProgress(
    @PrimaryKey val dateString: String, // "YYYY-MM-DD"
    val waterIntakeMl: Int = 0,
    val waterGoalMl: Int = 2000,
    val stepsWalked: Int = 0,
    val stepsGoal: Int = 8000,
    val sleepDurationHours: Double = 0.0,
    val sleepGoalHours: Double = 8.0,
    val sleepQualityScore: Int = 0, // 0 to 100
    val heartRateBpm: Int = 72,
    val activeMinutes: Int = 30
)

@Entity(tableName = "chat_message")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String, // "user" or "ai"
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "alarm_item")
data class AlarmItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String, // e.g., "Morning Sun Salutation"
    val hour: Int,
    val minute: Int,
    val daysOfWeek: String, // Comma-separated e.g. "Mon,Tue,Wed"
    val isEnabled: Boolean = true
)

@Entity(tableName = "unlocked_badge")
data class UnlockedBadge(
    @PrimaryKey val id: String, // badge name, e.g., "ZEN_STREAK_7"
    val title: String,
    val description: String,
    val unlockedTimestamp: Long = System.currentTimeMillis(),
    val iconName: String
)

package com.example.data.repository

import com.example.data.dao.HealthDao
import com.example.data.model.*
import com.example.util.EncryptionHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.*

/**
 * Repository containing all health, fitness, diet and yoga business logic.
 */
class HealthRepository(private val healthDao: HealthDao) {

    // --- Decrypted User Profile for UI Layer ---
    data class DecryptedUserProfile(
        val id: Int = 1,
        val age: String = "",
        val height: String = "",
        val weight: String = "",
        val gender: String = "",
        val bmiValue: Double = 0.0,
        val healthGoals: String = "",
        val medicalConditions: String = "",
        val healthAnalysis: String = "",
        val mealPlanSuggestions: String = ""
    )

    val decryptedUserProfile: Flow<DecryptedUserProfile?> = healthDao.getUserProfile().map { profile ->
        profile?.let {
            DecryptedUserProfile(
                id = it.id,
                age = EncryptionHelper.decrypt(it.encryptedAge),
                height = EncryptionHelper.decrypt(it.encryptedHeight),
                weight = EncryptionHelper.decrypt(it.encryptedWeight),
                gender = EncryptionHelper.decrypt(it.encryptedGender),
                bmiValue = it.bmiValue,
                healthGoals = EncryptionHelper.decrypt(it.encryptedHealthGoals),
                medicalConditions = EncryptionHelper.decrypt(it.encryptedMedicalConditions),
                healthAnalysis = EncryptionHelper.decrypt(it.encryptedHealthAnalysis),
                mealPlanSuggestions = EncryptionHelper.decrypt(it.encryptedMealPlanSuggestions)
            )
        }
    }

    suspend fun saveUserProfile(decrypted: DecryptedUserProfile) {
        val encrypted = UserProfile(
            id = 1,
            encryptedAge = EncryptionHelper.encrypt(decrypted.age),
            encryptedHeight = EncryptionHelper.encrypt(decrypted.height),
            encryptedWeight = EncryptionHelper.encrypt(decrypted.weight),
            encryptedGender = EncryptionHelper.encrypt(decrypted.gender),
            bmiValue = decrypted.bmiValue,
            encryptedHealthGoals = EncryptionHelper.encrypt(decrypted.healthGoals),
            encryptedMedicalConditions = EncryptionHelper.encrypt(decrypted.medicalConditions),
            encryptedHealthAnalysis = EncryptionHelper.encrypt(decrypted.healthAnalysis),
            encryptedMealPlanSuggestions = EncryptionHelper.encrypt(decrypted.mealPlanSuggestions)
        )
        healthDao.insertUserProfile(encrypted)
    }

    // --- Yoga Routines ---
    val allYogaRoutines: Flow<List<YogaRoutine>> = healthDao.getAllYogaRoutines()
    val allDailyProgress: Flow<List<DailyProgress>> = healthDao.getAllDailyProgress()

    suspend fun prepopulateYogaRoutinesIfEmpty() {
        val routines = listOf(
            YogaRoutine(
                id = "sun_salutation",
                name = "Sun Salutation (Surya Namaskar)",
                description = "A powerful sequence of 12 physical postures. Great for warming up, flexibility, and cardiovascular health.",
                durationMinutes = 15,
                difficulty = "Beginner",
                poses = "Prayer Pose, Raised Arms, Hand to Foot, Equestrian, Plank, Eight-Limbed Salute, Cobra, Downward Dog, Equestrian, Hand to Foot, Raised Arms, Prayer Pose",
                imageUrl = "sun_salutation"
            ),
            YogaRoutine(
                id = "warrior_flow",
                name = "Warrior Strength Flow",
                description = "An energizing sequence focusing on balance, core strength, and lower body stamina.",
                durationMinutes = 20,
                difficulty = "Intermediate",
                poses = "Downward Dog, Warrior I, Warrior II, Reverse Warrior, Extended Side Angle, Cobra",
                imageUrl = "warrior_flow"
            ),
            YogaRoutine(
                id = "morning_energizer",
                name = "Gentle Morning Energizer",
                description = "Wake up your joints, stretch your back, and invite clarity to your mind with this gentle flow.",
                durationMinutes = 10,
                difficulty = "Beginner",
                poses = "Child's Pose, Cat-Cow Stretch, Downward Facing Dog, Low Lunge, Mountain Pose",
                imageUrl = "morning_energizer"
            ),
            YogaRoutine(
                id = "core_power",
                name = "Core Power Yoga",
                description = "A high-intensity routine designed to activate and strengthen your absolute core abdominal muscles.",
                durationMinutes = 25,
                difficulty = "Advanced",
                poses = "High Plank, Side Plank Right, Side Plank Left, Boat Pose, Bridge Pose, Crow Pose",
                imageUrl = "core_power"
            )
        )
        // Check if DB is empty
        val existing = healthDao.getYogaRoutineById("sun_salutation")
        if (existing == null) {
            healthDao.insertYogaRoutines(routines)
        }
    }

    suspend fun prepopulateDailyProgressIfEmpty() {
        val existing = healthDao.getAllDailyProgressDirect()
        if (existing.size <= 1) {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val cal = Calendar.getInstance()
            for (i in 0 until 7) {
                val dateStr = sdf.format(cal.time)
                val current = healthDao.getDailyProgressDirect(dateStr)
                if (current == null) {
                    val steps = when (i) {
                        0 -> 7200
                        1 -> 8400
                        2 -> 5300
                        3 -> 9600
                        4 -> 6800
                        5 -> 10200
                        6 -> 4900
                        else -> 8000
                    }
                    val sleep = when (i) {
                        0 -> 7.2
                        1 -> 8.0
                        2 -> 6.5
                        3 -> 7.8
                        4 -> 8.5
                        5 -> 6.8
                        6 -> 7.0
                        else -> 8.0
                    }
                    val sleepQuality = when (i) {
                        0 -> 78
                        1 -> 88
                        2 -> 62
                        3 -> 84
                        4 -> 92
                        5 -> 70
                        6 -> 75
                        else -> 80
                    }
                    val hr = when (i) {
                        0 -> 72
                        1 -> 68
                        2 -> 76
                        3 -> 71
                        4 -> 65
                        5 -> 74
                        6 -> 78
                        else -> 70
                    }
                    val activeMin = when (i) {
                        0 -> 35
                        1 -> 45
                        2 -> 20
                        3 -> 55
                        4 -> 30
                        5 -> 60
                        6 -> 15
                        else -> 30
                    }
                    val water = when (i) {
                        0 -> 1500
                        1 -> 2250
                        2 -> 1000
                        3 -> 2000
                        4 -> 2500
                        5 -> 1800
                        6 -> 1200
                        else -> 2000
                    }
                    healthDao.insertDailyProgress(
                        DailyProgress(
                            dateString = dateStr,
                            stepsWalked = steps,
                            sleepDurationHours = sleep,
                            sleepQualityScore = sleepQuality,
                            heartRateBpm = hr,
                            activeMinutes = activeMin,
                            waterIntakeMl = water
                        )
                    )
                }
                cal.add(Calendar.DAY_OF_YEAR, -1)
            }
        }
    }

    suspend fun completeYogaSession(routineId: String, dateString: String) {
        val existingLog = healthDao.getYogaLogForRoutineAndDate(routineId, dateString)
        if (existingLog == null) {
            // Insert log
            healthDao.insertYogaLog(YogaLog(routineId = routineId, dateString = dateString))
            
            // Recompute Streaks and completion percentage for the routine
            val routine = healthDao.getYogaRoutineById(routineId)
            if (routine != null) {
                val totalCompletions = routine.totalCompletions + 1
                val newCurrentStreak = routine.currentStreak + 1
                val newLongestStreak = maxOf(routine.longestStreak, newCurrentStreak)
                
                // Let's compute a mockup completion percentage based on logs over standard period (say 30 days)
                val compPercent = minOf(100.0, (totalCompletions.toDouble() / 15.0) * 100.0)
                
                healthDao.updateYogaRoutine(
                    routine.copy(
                        currentStreak = newCurrentStreak,
                        longestStreak = newLongestStreak,
                        totalCompletions = totalCompletions,
                        completionPercentage = compPercent
                    )
                )
            }
            // Insert a gamified progress check
            checkAndAwardBadges()
        }
    }

    suspend fun cancelYogaSession(routineId: String, dateString: String) {
        val existingLog = healthDao.getYogaLogForRoutineAndDate(routineId, dateString)
        if (existingLog != null) {
            healthDao.deleteYogaLog(routineId, dateString)
            val routine = healthDao.getYogaRoutineById(routineId)
            if (routine != null) {
                val totalCompletions = maxOf(0, routine.totalCompletions - 1)
                val newCurrentStreak = maxOf(0, routine.currentStreak - 1)
                val compPercent = minOf(100.0, (totalCompletions.toDouble() / 15.0) * 100.0)
                
                healthDao.updateYogaRoutine(
                    routine.copy(
                        currentStreak = newCurrentStreak,
                        totalCompletions = totalCompletions,
                        completionPercentage = compPercent
                    )
                )
            }
        }
    }

    fun getYogaLogsForDate(dateString: String): Flow<List<YogaLog>> = healthDao.getYogaLogsForDate(dateString)

    // --- Food Logs ---
    fun getFoodLogsForDate(dateString: String): Flow<List<FoodLog>> = healthDao.getFoodLogsForDate(dateString)

    suspend fun logFood(foodLog: FoodLog) {
        healthDao.insertFoodLog(foodLog)
        checkAndAwardBadges()
    }

    suspend fun removeFoodLog(id: Long) {
        healthDao.deleteFoodLog(id)
    }

    // --- Daily Progress (Steps & Water) ---
    fun getDailyProgress(dateString: String): Flow<DailyProgress> {
        return healthDao.getDailyProgress(dateString).map { progress ->
            progress ?: DailyProgress(dateString = dateString)
        }
    }

    suspend fun addWater(dateString: String, amountMl: Int) {
        val current = healthDao.getDailyProgressDirect(dateString) ?: DailyProgress(dateString = dateString)
        val updated = current.copy(waterIntakeMl = current.waterIntakeMl + amountMl)
        healthDao.insertDailyProgress(updated)
        checkAndAwardBadges()
    }

    suspend fun setSteps(dateString: String, steps: Int) {
        val current = healthDao.getDailyProgressDirect(dateString) ?: DailyProgress(dateString = dateString)
        val updated = current.copy(stepsWalked = steps)
        healthDao.insertDailyProgress(updated)
        checkAndAwardBadges()
    }

    suspend fun recordSleep(dateString: String, durationHours: Double, qualityScore: Int) {
        val current = healthDao.getDailyProgressDirect(dateString) ?: DailyProgress(dateString = dateString)
        val updated = current.copy(sleepDurationHours = durationHours, sleepQualityScore = qualityScore)
        healthDao.insertDailyProgress(updated)
        checkAndAwardBadges()
    }

    suspend fun recordHeartRateAndActivity(dateString: String, heartRate: Int, activeMinutes: Int) {
        val current = healthDao.getDailyProgressDirect(dateString) ?: DailyProgress(dateString = dateString)
        val updated = current.copy(heartRateBpm = heartRate, activeMinutes = activeMinutes)
        healthDao.insertDailyProgress(updated)
        checkAndAwardBadges()
    }

    // --- Chat Messages ---
    val chatMessages: Flow<List<ChatMessage>> = healthDao.getAllChatMessages()

    suspend fun saveChatMessage(sender: String, text: String) {
        healthDao.insertChatMessage(ChatMessage(sender = sender, messageText = text))
    }

    suspend fun clearChat() = healthDao.clearChatMessages()

    // --- Alarms ---
    val alarms: Flow<List<AlarmItem>> = healthDao.getAllAlarms()

    suspend fun saveAlarm(alarm: AlarmItem) = healthDao.insertAlarm(alarm)
    suspend fun updateAlarm(alarm: AlarmItem) = healthDao.updateAlarm(alarm)
    suspend fun deleteAlarm(alarm: AlarmItem) = healthDao.deleteAlarm(alarm)

    // --- Badges ---
    val unlockedBadges: Flow<List<UnlockedBadge>> = healthDao.getUnlockedBadges()

    private suspend fun checkAndAwardBadges() {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val progress = healthDao.getDailyProgressDirect(todayStr) ?: DailyProgress(dateString = todayStr)
        
        // 1. Water Badge (Hydration Hero)
        if (progress.waterIntakeMl >= progress.waterGoalMl) {
            healthDao.insertUnlockedBadge(
                UnlockedBadge(
                    id = "HYDRATION_HERO",
                    title = "Hydration Hero",
                    description = "Met your daily water intake goal of ${progress.waterGoalMl}ml!",
                    iconName = "water_drop"
                )
            )
        }

        // 2. Steps Badge (Step Champion)
        if (progress.stepsWalked >= progress.stepsGoal) {
            healthDao.insertUnlockedBadge(
                UnlockedBadge(
                    id = "STEP_CHAMPION",
                    title = "Step Champion",
                    description = "Walked over ${progress.stepsGoal} steps today! Excellent cardio.",
                    iconName = "directions_walk"
                )
            )
        }

        // 2b. Sleep Mastery Badge (Sleep Champion)
        if (progress.sleepDurationHours >= progress.sleepGoalHours && progress.sleepDurationHours > 0.0) {
            healthDao.insertUnlockedBadge(
                UnlockedBadge(
                    id = "SLEEP_CHAMPION",
                    title = "Sleep Mastery",
                    description = "Achieved your daily sleep target of ${progress.sleepGoalHours} hours of refreshing rest!",
                    iconName = "sleep"
                )
            )
        }

        // 3. 7-Day Yoga Streak Milestone
        val allYogaLogs = healthDao.getAllYogaLogsDirect()
        val uniqueYogaDates = allYogaLogs.map { it.dateString }.distinct()
        if (uniqueYogaDates.size >= 7) {
            healthDao.insertUnlockedBadge(
                UnlockedBadge(
                    id = "YOGA_STREAK_7",
                    title = "7-Day Yoga Streak",
                    description = "Unlocked by practicing yoga regularly across 7 unique days!",
                    iconName = "star"
                )
            )
        }

        // 4. Perfect Calorie Log Week Milestone
        val allFoodLogs = healthDao.getAllFoodLogsDirect()
        val uniqueFoodDates = allFoodLogs.map { it.dateString }.distinct()
        if (uniqueFoodDates.size >= 7) {
            healthDao.insertUnlockedBadge(
                UnlockedBadge(
                    id = "PERFECT_CALORIE_WEEK",
                    title = "Perfect Calorie Log Week",
                    description = "Excellent consistency! Logged your calorie and dietary intake for 7 unique days.",
                    iconName = "restaurant"
                )
            )
        }

        // 5. First 100% Routine Completion Milestone
        if (allYogaLogs.isNotEmpty()) {
            healthDao.insertUnlockedBadge(
                UnlockedBadge(
                    id = "FIRST_100_COMPLETION",
                    title = "First 100% Routine Completion",
                    description = "Namaste! Completed 100% of a full active yoga routine session.",
                    iconName = "check_circle"
                )
            )
        }

        // 6. Consistent Hydration (3 consecutive days)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        var met3DaysHydration = true
        for (i in 0 until 3) {
            val dateStr = sdf.format(cal.time)
            val prog = healthDao.getDailyProgressDirect(dateStr)
            if (prog == null || prog.waterIntakeMl < prog.waterGoalMl) {
                met3DaysHydration = false
            }
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        if (met3DaysHydration) {
            healthDao.insertUnlockedBadge(
                UnlockedBadge(
                    id = "CONSISTENT_HYDRATION",
                    title = "Consistent Hydration",
                    description = "Successfully met your daily water intake goals for 3 consecutive days!",
                    iconName = "opacity"
                )
            )
        }

        // Legacy First Asana / Yoga Novice
        healthDao.insertUnlockedBadge(
            UnlockedBadge(
                id = "FIRST_ASANA",
                title = "Yoga Novice",
                description = "Completed your first active yoga pose routine!",
                iconName = "self_improvement"
            )
        )
    }

    suspend fun unlockSpecificBadge(badgeId: String, title: String, description: String, icon: String) {
        healthDao.insertUnlockedBadge(
            UnlockedBadge(
                id = badgeId,
                title = title,
                description = description,
                iconName = icon
            )
        )
    }

    suspend fun getAllYogaLogsDirect() = healthDao.getAllYogaLogsDirect()
}

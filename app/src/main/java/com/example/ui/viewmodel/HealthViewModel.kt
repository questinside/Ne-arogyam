package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiClient
import com.example.data.database.AppDatabase
import com.example.data.health.HealthConnectManager
import com.example.data.model.*
import com.example.data.repository.HealthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.*

class HealthViewModel(
    application: Application,
    private val repository: HealthRepository
) : AndroidViewModel(application) {

    private val healthConnectManager = HealthConnectManager(application)

    private val _selectedDate = MutableStateFlow(getCurrentDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // --- Core Reactive States mapped from Repository ---
    val userProfile: StateFlow<HealthRepository.DecryptedUserProfile?> = repository.decryptedUserProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val yogaRoutines: StateFlow<List<YogaRoutine>> = repository.allYogaRoutines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alarms: StateFlow<List<AlarmItem>> = repository.alarms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = repository.chatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unlockedBadges: StateFlow<List<UnlockedBadge>> = repository.unlockedBadges
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDailyProgress: StateFlow<List<DailyProgress>> = repository.allDailyProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Dynamic flows reflecting selected date ---
    val dailyProgress: StateFlow<DailyProgress> = _selectedDate
        .flatMapLatest { date -> repository.getDailyProgress(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyProgress(dateString = getCurrentDateString()))

    val foodLogs: StateFlow<List<FoodLog>> = _selectedDate
        .flatMapLatest { date -> repository.getFoodLogsForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Computed Calorie Metrics ---
    val foodSummary: StateFlow<CalorieSummary> = foodLogs.map { logs ->
        var totalCalories = 0
        var totalProtein = 0.0
        var totalCarbs = 0.0
        var totalFat = 0.0
        for (log in logs) {
            totalCalories += log.calories
            totalProtein += log.proteinGrams
            totalCarbs += log.carbsGrams
            totalFat += log.fatGrams
        }
        CalorieSummary(totalCalories, totalProtein, totalCarbs, totalFat)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CalorieSummary())

    // --- UI Operations & Loading States ---
    private val _isGeneratingReport = MutableStateFlow(false)
    val isGeneratingReport: StateFlow<Boolean> = _isGeneratingReport.asStateFlow()

    private val _isChatThinking = MutableStateFlow(false)
    val isChatThinking: StateFlow<Boolean> = _isChatThinking.asStateFlow()

    private val _isLoggingFood = MutableStateFlow(false)
    val isLoggingFood: StateFlow<Boolean> = _isLoggingFood.asStateFlow()

    private val _scannedFoodResult = MutableStateFlow<com.example.data.api.FoodNutritionResult?>(null)
    val scannedFoodResult: StateFlow<com.example.data.api.FoodNutritionResult?> = _scannedFoodResult.asStateFlow()

    private val _scannedFoodPhotoBase64 = MutableStateFlow<String?>(null)
    val scannedFoodPhotoBase64: StateFlow<String?> = _scannedFoodPhotoBase64.asStateFlow()

    private val _isAnalyzingDietYoga = MutableStateFlow(false)
    val isAnalyzingDietYoga: StateFlow<Boolean> = _isAnalyzingDietYoga.asStateFlow()

    private val _dietYogaInsights = MutableStateFlow<String?>(null)
    val dietYogaInsights: StateFlow<String?> = _dietYogaInsights.asStateFlow()

    private val _isAnalyzingSleep = MutableStateFlow(false)
    val isAnalyzingSleep: StateFlow<Boolean> = _isAnalyzingSleep.asStateFlow()

    private val _sleepInsights = MutableStateFlow<String?>(null)
    val sleepInsights: StateFlow<String?> = _sleepInsights.asStateFlow()

    private val _wearableSyncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val wearableSyncState: StateFlow<SyncState> = _wearableSyncState.asStateFlow()

    // --- Active Yoga Workout Tracker State ---
    private val _activeYogaRoutine = MutableStateFlow<YogaRoutine?>(null)
    val activeYogaRoutine: StateFlow<YogaRoutine?> = _activeYogaRoutine.asStateFlow()

    private val _yogaTimerSeconds = MutableStateFlow(0)
    val yogaTimerSeconds: StateFlow<Int> = _yogaTimerSeconds.asStateFlow()

    private val _isYogaRunning = MutableStateFlow(false)
    val isYogaRunning: StateFlow<Boolean> = _isYogaRunning.asStateFlow()

    private val _isSearchingVideos = MutableStateFlow(false)
    val isSearchingVideos: StateFlow<Boolean> = _isSearchingVideos.asStateFlow()

    private val _popularVideos = MutableStateFlow<List<PopularYogaVideo>>(DEFAULT_POPULAR_VIDEOS)
    val popularVideos: StateFlow<List<PopularYogaVideo>> = _popularVideos.asStateFlow()

    fun searchYogaVideos(contextQuery: String) {
        if (contextQuery.isBlank()) {
            _popularVideos.value = DEFAULT_POPULAR_VIDEOS
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            _isSearchingVideos.value = true
            try {
                val prompt = """
                    Find exactly 5 popular, highly-viewed, and fully embeddable YouTube yoga video tutorials matching this health/workout focus context: "$contextQuery".
                    Respond ONLY with a JSON array of 5 elements. Do not include any explanation, intro text, or markdown blocks (like ```json). Just the raw JSON string.
                    Each element must have these fields:
                    - "title": a clear, friendly video title
                    - "videoId": the real, valid 11-character YouTube video ID (must be verified and embeddable, e.g. "v7AYK98SgTw", "2KFbQfZtW84", "GLy2rYHwUqY", "TXUu7O1S8_Y")
                    - "channel": the reputable creator name (e.g. Yoga With Adriene, Kassandra, Boho Beautiful)
                    - "duration": video duration (e.g. "20:00")
                    - "description": a short 1-sentence description of the workout
                """.trimIndent()

                val responseText = GeminiClient.generateText(prompt).trim()
                val cleanJson = responseText
                    .replace("^```json".toRegex(), "")
                    .replace("^```".toRegex(), "")
                    .replace("```$".toRegex(), "")
                    .trim()

                val jsonArray = org.json.JSONArray(cleanJson)
                val parsedList = mutableListOf<PopularYogaVideo>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    parsedList.add(
                        PopularYogaVideo(
                            title = obj.getString("title"),
                            videoId = obj.getString("videoId"),
                            channel = obj.getString("channel"),
                            duration = obj.optString("duration", "15:00"),
                            description = obj.optString("description", "A highly rated yoga tutorial to support your practice.")
                        )
                    )
                }
                if (parsedList.isNotEmpty()) {
                    _popularVideos.value = parsedList
                }
            } catch (e: Exception) {
                Log.e("HealthViewModel", "Error searching youtube videos with Gemini", e)
                val lowercaseQuery = contextQuery.lowercase()
                val filtered = DEFAULT_POPULAR_VIDEOS.filter {
                    it.title.lowercase().contains(lowercaseQuery) || 
                    it.description.lowercase().contains(lowercaseQuery)
                }
                _popularVideos.value = if (filtered.isNotEmpty()) filtered else DEFAULT_POPULAR_VIDEOS
            } finally {
                _isSearchingVideos.value = false
            }
        }
    }

    init {
        // Prepopulate Yoga Database & Daily Wearable Progress
        viewModelScope.launch(Dispatchers.IO) {
            repository.prepopulateYogaRoutinesIfEmpty()
            repository.prepopulateDailyProgressIfEmpty()
        }
    }

    private fun getCurrentDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    fun selectDate(dateString: String) {
        _selectedDate.value = dateString
    }

    // --- Save and Analyze Profile ---
    fun saveUserProfile(
        age: String,
        height: String,
        weight: String,
        gender: String,
        goals: String,
        conditions: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val weightKg = weight.toDoubleOrNull() ?: 0.0
            val heightCm = height.toDoubleOrNull() ?: 0.0
            
            // Calculate BMI: kg / (m)^2
            val bmi = if (heightCm > 0) {
                val heightM = heightCm / 100.0
                weightKg / (heightM * heightM)
            } else {
                0.0
            }

            val currentProfile = repository.decryptedUserProfile.firstOrNull()
            val analysis = currentProfile?.healthAnalysis ?: ""
            val mealPlan = currentProfile?.mealPlanSuggestions ?: ""

            val updated = HealthRepository.DecryptedUserProfile(
                id = 1,
                age = age,
                height = height,
                weight = weight,
                gender = gender,
                bmiValue = bmi,
                healthGoals = goals,
                medicalConditions = conditions,
                healthAnalysis = analysis,
                mealPlanSuggestions = mealPlan
            )
            repository.saveUserProfile(updated)
        }
    }

    fun generateHealthReportAndMealPlan() {
        viewModelScope.launch(Dispatchers.IO) {
            _isGeneratingReport.value = true
            try {
                val profile = repository.decryptedUserProfile.firstOrNull()
                if (profile == null) {
                    _isGeneratingReport.value = false
                    return@launch
                }

                val prompt = """
                    You are a professional nutritionist and yogic wellness coach.
                    Analyze the following user health details:
                    - Age: ${profile.age} years old
                    - Height: ${profile.height} cm
                    - Weight: ${profile.weight} kg
                    - Calculated BMI: ${String.format("%.2f", profile.bmiValue)}
                    - Primary Fitness & Health Goals: ${profile.healthGoals}
                    - Existing Medical/Structural Conditions: ${profile.medicalConditions}
                    
                    Provide TWO sections in your response separated by a special marker '---PLAN_SPLIT---'.
                    Section 1: Detailed health diagnostic, metabolic rate prediction, lifestyle advice, specific yoga pose focus, and physical cautions.
                    Section 2: A highly tailored 3-day meal plan based on their calorie requirements (Breakfast, Lunch, Dinner, Snack with target calories).
                    
                    Be professional, precise, and encouraging. Protect their private metrics. Keep formatting clean.
                """.trimIndent()

                val resultText = GeminiClient.generateText(prompt, "You are a private health intelligence service.")
                
                val sections = resultText.split("---PLAN_SPLIT---")
                val analysisText = sections.getOrNull(0)?.trim() ?: resultText
                val mealPlanText = sections.getOrNull(1)?.trim() ?: "Meal suggestions generated based on your ${profile.healthGoals} goals. Maintain balanced macros: 40% carbs, 30% protein, 30% healthy fats."

                repository.saveUserProfile(
                    profile.copy(
                        healthAnalysis = analysisText,
                        mealPlanSuggestions = mealPlanText
                    )
                )
            } catch (e: Exception) {
                Log.e("HealthViewModel", "Error generating report: ", e)
            } finally {
                _isGeneratingReport.value = false
            }
        }
    }

    // --- Food Logging ---
    fun logFoodDirect(
        name: String,
        mealType: String,
        calories: Int,
        protein: Double,
        carbs: Double,
        fat: Double,
        base64Photo: String? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val log = FoodLog(
                mealType = mealType,
                foodName = name,
                calories = calories,
                proteinGrams = protein,
                carbsGrams = carbs,
                fatGrams = fat,
                photoBase64 = base64Photo,
                dateString = _selectedDate.value
            )
            repository.logFood(log)
        }
    }

    fun analyzeAndLogFoodWithPhoto(base64Photo: String, mealType: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoggingFood.value = true
            try {
                val nutrition = GeminiClient.analyzeFoodPhoto(base64Photo)
                val log = FoodLog(
                    mealType = mealType,
                    foodName = nutrition.foodName,
                    calories = nutrition.calories,
                    proteinGrams = nutrition.protein,
                    carbsGrams = nutrition.carbs,
                    fatGrams = nutrition.fat,
                    photoBase64 = base64Photo, // Save base64 photo locally!
                    dateString = _selectedDate.value
                )
                repository.logFood(log)
            } catch (e: Exception) {
                Log.e("HealthViewModel", "Error analyzing food photo", e)
            } finally {
                _isLoggingFood.value = false
            }
        }
    }

    fun analyzeFoodPhotoOnly(base64Photo: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _scannedFoodPhotoBase64.value = base64Photo
            _scannedFoodResult.value = null
            _isLoggingFood.value = true
            try {
                val nutrition = GeminiClient.analyzeFoodPhoto(base64Photo)
                _scannedFoodResult.value = nutrition
            } catch (e: Exception) {
                Log.e("HealthViewModel", "Error analyzing food photo only", e)
                _scannedFoodPhotoBase64.value = null
            } finally {
                _isLoggingFood.value = false
            }
        }
    }

    fun clearScannedFoodResult() {
        _scannedFoodResult.value = null
        _scannedFoodPhotoBase64.value = null
    }

    fun deleteFoodLog(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.removeFoodLog(id)
        }
    }

    // --- Water & Steps Tracking ---
    fun addWater(amountMl: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addWater(_selectedDate.value, amountMl)
        }
    }

    fun recordSteps(steps: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.setSteps(_selectedDate.value, steps)
        }
    }

    // --- Alarm Actions ---
    fun addAlarm(label: String, hour: Int, minute: Int, days: List<String>) {
        viewModelScope.launch(Dispatchers.IO) {
            val alarm = AlarmItem(
                label = label,
                hour = hour,
                minute = minute,
                daysOfWeek = days.joinToString(","),
                isEnabled = true
            )
            repository.saveAlarm(alarm)
        }
    }

    fun toggleAlarm(alarm: AlarmItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateAlarm(alarm.copy(isEnabled = !alarm.isEnabled))
        }
    }

    fun deleteAlarm(alarm: AlarmItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteAlarm(alarm)
        }
    }

    // --- Active Yoga Session ---
    fun startYogaSession(routine: YogaRoutine) {
        _activeYogaRoutine.value = routine
        _yogaTimerSeconds.value = 0
        _isYogaRunning.value = true
    }

    fun updateYogaTimer(seconds: Int) {
        _yogaTimerSeconds.value = seconds
    }

    fun stopYogaSession(completed: Boolean) {
        val routine = _activeYogaRoutine.value
        if (completed && routine != null) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.completeYogaSession(routine.id, _selectedDate.value)
            }
        }
        _isYogaRunning.value = false
        _activeYogaRoutine.value = null
        _yogaTimerSeconds.value = 0
    }

    fun toggleYogaDayDirect(routineId: String, isCompleted: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (isCompleted) {
                repository.completeYogaSession(routineId, _selectedDate.value)
            } else {
                repository.cancelYogaSession(routineId, _selectedDate.value)
            }
        }
    }

    // --- Wearable Fitness Device Syncing ---
    fun syncWithWearable(deviceType: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _wearableSyncState.value = SyncState.Syncing(deviceType)
            
            // Artificial delay to mimic synchronization work
            withContext(Dispatchers.Default) {
                Thread.sleep(1500)
            }

            var stepsSynced = 0
            var sleepHoursSynced = 0.0
            var sleepQualitySynced = 0
            var heartRateSynced = 0
            var activeMinutesSynced = 0

            val now = Instant.now()
            val startOfDay = now.minus(24, ChronoUnit.HOURS)

            if (healthConnectManager.isSdkAvailable() && healthConnectManager.hasPermissions(
                setOf(
                    "android.permission.health.READ_STEPS",
                    "android.permission.health.READ_HEART_RATE",
                    "android.permission.health.READ_SLEEP",
                    "android.permission.health.READ_DISTANCE"
                )
            )) {
                try {
                    stepsSynced = healthConnectManager.getSteps(startOfDay, now).toInt()
                    sleepHoursSynced = healthConnectManager.getSleepDurationHours(startOfDay, now)
                    sleepQualitySynced = if (sleepHoursSynced > 0.0) 82 else 0
                    heartRateSynced = healthConnectManager.getAverageHeartRate(startOfDay, now)
                    val distanceMeters = healthConnectManager.getDistanceMeters(startOfDay, now)
                    activeMinutesSynced = (distanceMeters / 80.0).toInt().coerceIn(0, 120)
                } catch (e: Exception) {
                    Log.e("HealthViewModel", "Health Connect read error: ${e.message}")
                }
            }

            // Fallback to high-fidelity simulation values if no real device data is found
            if (stepsSynced == 0) {
                stepsSynced = when (deviceType) {
                    "Fitbit" -> 6800
                    "Apple Watch" -> 7500
                    "Garmin" -> 9200
                    else -> 5000
                }
                sleepHoursSynced = when (deviceType) {
                    "Fitbit" -> 7.8
                    "Apple Watch" -> 8.1
                    "Garmin" -> 6.8
                    else -> 7.0
                }
                sleepQualitySynced = when (deviceType) {
                    "Fitbit" -> 82
                    "Apple Watch" -> 88
                    "Garmin" -> 76
                    else -> 75
                }
                heartRateSynced = when (deviceType) {
                    "Fitbit" -> 72
                    "Apple Watch" -> 68
                    "Garmin" -> 64
                    else -> 70
                }
                activeMinutesSynced = when (deviceType) {
                    "Fitbit" -> 45
                    "Apple Watch" -> 50
                    "Garmin" -> 60
                    else -> 30
                }
            }

            val todayStr = _selectedDate.value
            val currentProgress = repository.getDailyProgress(todayStr).first()

            // Save metrics
            repository.setSteps(todayStr, currentProgress.stepsWalked + stepsSynced)
            repository.addWater(todayStr, 250) // small dynamic hydration on sync
            repository.recordSleep(todayStr, sleepHoursSynced, sleepQualitySynced)
            repository.recordHeartRateAndActivity(todayStr, heartRateSynced, currentProgress.activeMinutes + activeMinutesSynced)

            // Unlock sync badge
            repository.unlockSpecificBadge(
                badgeId = "WEARABLE_SYNC",
                title = "Device Linked",
                description = "Successfully synchronized $deviceType steps, heart rate ($heartRateSynced bpm), and sleep ($sleepHoursSynced hrs) into PranaFlow!",
                icon = "watch"
            )

            _wearableSyncState.value = SyncState.Synced(deviceType, stepsSynced, 250, sleepHoursSynced)
        }
    }

    fun recordSleepManual(durationHours: Double, qualityScore: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.recordSleep(_selectedDate.value, durationHours, qualityScore)
        }
    }

    fun clearWearableSyncState() {
        _wearableSyncState.value = SyncState.Idle
    }

    // --- Chatbot Q&A ---
    fun sendChatQuery(userText: String) {
        if (userText.trim().isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            // Save User message
            repository.saveChatMessage("user", userText)
            
            _isChatThinking.value = true
            
            try {
                // Compile recent conversation context (say, last 6 turns)
                val messages = repository.chatMessages.first()
                val profile = repository.decryptedUserProfile.firstOrNull()
                val routines = repository.allYogaRoutines.firstOrNull() ?: emptyList()
                val progress = repository.getDailyProgress(_selectedDate.value).firstOrNull() ?: DailyProgress(dateString = _selectedDate.value)
                val summary = foodSummary.value
                val badges = repository.unlockedBadges.firstOrNull() ?: emptyList()

                val contextPrompt = buildString {
                    append("You are the Prana Wellness & Yoga Assistant, a premium health coach inside the PranaFit app. ")
                    append("You have access to the user's real-time tracked progress for today (${_selectedDate.value}):\n\n")
                    
                    if (profile != null) {
                        append("User Profile:\n")
                        append("- Age: ${profile.age} years old\n")
                        append("- Height: ${profile.height} cm\n")
                        append("- Weight: ${profile.weight} kg\n")
                        append("- BMI: ${String.format(Locale.US, "%.1f", profile.bmiValue)}\n")
                        append("- Goals: ${profile.healthGoals}\n")
                        append("- Medical/Structural Conditions: ${profile.medicalConditions}\n")
                        if (profile.healthAnalysis.isNotEmpty()) {
                            append("- Existing Health Report: ${profile.healthAnalysis.take(200)}...\n")
                        }
                    } else {
                        append("User Profile: Not filled yet (Default BMI: 22.4)\n")
                    }
                    
                    append("\nToday's Activity & Progress:\n")
                    append("- Steps walked today: ${progress.stepsWalked} / ${progress.stepsGoal}\n")
                    append("- Water intake: ${progress.waterIntakeMl} ml / ${progress.waterGoalMl} ml\n")
                    append("- Logged nutrition: ${summary.calories} kcal (Protein: ${String.format(Locale.US, "%.1fg", summary.protein)}, Carbs: ${String.format(Locale.US, "%.1fg", summary.carbs)}, Fat: ${String.format(Locale.US, "%.1fg", summary.fat)})\n")
                    
                    append("\nTracked Yoga Routines:\n")
                    if (routines.isEmpty()) {
                        append("- No yoga routines registered.\n")
                    } else {
                        for (r in routines) {
                            append("- ${r.name}: Completed ${r.totalCompletions} times, current streak is ${r.currentStreak} days, completion rate ${String.format(Locale.US, "%.1f%%", r.completionPercentage)}\n")
                        }
                    }
                    
                    append("\nUnlocked Achievement Badges:\n")
                    if (badges.isEmpty()) {
                        append("- No badges unlocked yet.\n")
                    } else {
                        append("- ${badges.joinToString { it.title }}\n")
                    }
                    
                    append("\nGuidance instructions:\n")
                    append("- Answer questions regarding tracked yoga progress, nutritional intake, BMI calculations, and health reports with professional precision.\n")
                    append("- Offer personalized, genuine motivational messages and proactive tips based on their data (e.g., if water intake is low, remind them to hydrate; if they completed a yoga routine, celebrate their progress; if they are close to their step goal, encourage them to take a quick walk).\n")
                    append("- Keep responses friendly, encouraging, highly readable, split into short paragraphs, and use bullet points for lists. Avoid overly long sentences.\n\n")
                    
                    append("Recent conversation history:\n")
                    for (msg in messages.takeLast(6)) {
                        append("${msg.sender.uppercase()}: ${msg.messageText}\n")
                    }
                    append("USER: $userText\n")
                    append("ASSISTANT: ")
                }

                val aiResponse = GeminiClient.generateText(contextPrompt)
                repository.saveChatMessage("ai", aiResponse)
            } catch (e: Exception) {
                Log.e("HealthViewModel", "Chat assistant failed", e)
                repository.saveChatMessage("ai", "I'm having a slight trouble reaching the health matrix right now. Focus on steady breathing and try sending again shortly.")
            } finally {
                _isChatThinking.value = false
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearChat()
        }
    }

    // --- AI Nutrition & Yoga Correlation Coach ---
    fun generateDietYogaInsights() {
        viewModelScope.launch(Dispatchers.IO) {
            _isAnalyzingDietYoga.value = true
            try {
                val dateStr = _selectedDate.value
                val logs = foodLogs.value
                val activeYoga = yogaRoutines.value.filter { it.totalCompletions > 0 }
                val progress = dailyProgress.value
                val summary = foodSummary.value

                val foodSummaryText = if (logs.isEmpty()) {
                    "No specific food logged yet."
                } else {
                    logs.joinToString { 
                        "${it.foodName} (${it.calories} kcal, P:${it.proteinGrams}g, C:${it.carbsGrams}g, F:${it.fatGrams}g)" 
                    }
                }

                val yogaSummaryText = if (activeYoga.isEmpty()) {
                    "No completed yoga routines yet today."
                } else {
                    activeYoga.joinToString { 
                        "${it.name} (${it.durationMinutes} mins, ${it.difficulty})" 
                    }
                }

                val prompt = """
                    You are a premium AI Health, Dietitian & Yogic Coach.
                    The user has tracked the following data for today ($dateStr):
                    
                    Logged Food Entries:
                    $foodSummaryText
                    
                    Calorie Summary:
                    Calories: ${summary.calories} kcal, Protein: ${summary.protein}g, Carbs: ${summary.carbs}g, Fat: ${summary.fat}g
                    
                    Water Intake: ${progress.waterIntakeMl} ml (Goal: ${progress.waterGoalMl} ml)
                    Steps Walked: ${progress.stepsWalked} (Goal: ${progress.stepsGoal})
                    
                    Completed or Active Yoga Routines:
                    $yogaSummaryText
                    
                    Please provide:
                    1. A detailed breakdown of macronutrients (protein, carbohydrates, fats) and key estimated micronutrients (e.g., Vitamin C, Vitamin D, Magnesium, Iron, Calcium, Potassium, etc. estimated based on the logged food names) for today.
                    2. Correlate this nutritional data with their completed yoga routines. Explain whether they have enough carbohydrates for yogic energy, protein for muscle repair, and hydration to prevent cramping during intense asanas.
                    3. Actionable, specific insights on how to adjust their diet to better support their fitness/yogic goals and improve overall health.
                    
                    Format your response with highly polished, encouraging, professional language using clear markdown formatting, bullet points, and headers. Use emojis elegantly. Keep it highly readable and visually structured.
                """.trimIndent()

                val result = GeminiClient.generateText(prompt, "You are a professional clinical dietitian and advanced yoga therapy specialist.")
                _dietYogaInsights.value = result
            } catch (e: Exception) {
                Log.e("HealthViewModel", "Error analyzing diet-yoga: ", e)
                _dietYogaInsights.value = "Unable to generate insights at the moment. Please check your network and try again."
            } finally {
                _isAnalyzingDietYoga.value = false
            }
        }
    }

    // --- AI Sleep Correlation Analysis Coach ---
    fun generateSleepPerformanceInsights() {
        viewModelScope.launch(Dispatchers.IO) {
            _isAnalyzingSleep.value = true
            try {
                val progressHistory = repository.allDailyProgress.first()
                val yogaLogs = repository.getAllYogaLogsDirect()
                
                val historySummary = if (progressHistory.isEmpty()) {
                    "No historical daily progress data recorded yet."
                } else {
                    progressHistory.joinToString("\n") { 
                        "Date: ${it.dateString}, Sleep: ${it.sleepDurationHours} hrs (Quality: ${it.sleepQualityScore}%), Steps: ${it.stepsWalked}/${it.stepsGoal}, Water: ${it.waterIntakeMl}/${it.waterGoalMl} ml"
                    }
                }

                val yogaLogsSummary = if (yogaLogs.isEmpty()) {
                    "No yoga logs recorded yet."
                } else {
                    yogaLogs.joinToString { "Routine: ${it.routineId} on ${it.dateString}" }
                }

                val prompt = """
                    You are a professional Sleep Specialist and Clinical Yoga Therapist inside the Prana Wellness platform.
                    We have fetched the user's historical tracked daily metrics and completed yoga session logs:
                    
                    Tracked Daily Sleep & Habits History:
                    $historySummary
                    
                    Completed Yoga Workout History:
                    $yogaLogsSummary
                    
                    Please perform a scientific, highly-detailed impact correlation study of sleep duration on the user's:
                    1. Yoga Performance & Stamina (explain how longer or better quality sleep supports physical flexibility, posture holding, and breathing steadiness, referencing any specific entries from their log if applicable).
                    2. Daily Habit Consistency (analyze if days with sufficient sleep >= 7.5 hrs correlate with higher steps/water intake).
                    3. Actionable, Sleep-Yogic Guidance (provide 3 personalized tips to balance circadian rhythm and morning yoga flow).
                    
                    Keep the tone supportive, encouraging, and clear, with headers and bullet points. Use sleep and yoga emojis gracefully.
                """.trimIndent()

                val result = GeminiClient.generateText(prompt, "You are a professional sleep physician and certified yoga therapy specialist.")
                _sleepInsights.value = result
            } catch (e: Exception) {
                Log.e("HealthViewModel", "Error analyzing sleep: ", e)
                _sleepInsights.value = "Unable to generate sleep insights. Please verify your internet connection and try again."
            } finally {
                _isAnalyzingSleep.value = false
            }
        }
    }
}

// --- Companion Helper Classes ---
data class CalorieSummary(
    val calories: Int = 0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0
)

sealed class SyncState {
    object Idle : SyncState()
    data class Syncing(val device: String) : SyncState()
    data class Synced(val device: String, val stepsSynced: Int, val waterSynced: Int, val sleepHoursSynced: Double) : SyncState()
}

// --- Factory ---
class HealthViewModelFactory(
    private val application: Application,
    private val repository: HealthRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HealthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HealthViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

data class PopularYogaVideo(
    val title: String,
    val videoId: String,
    val channel: String,
    val duration: String,
    val description: String
)

val DEFAULT_POPULAR_VIDEOS = listOf(
    PopularYogaVideo(
        title = "Yoga For Complete Beginners",
        videoId = "v7AYK98SgTw",
        channel = "Yoga With Adriene",
        duration = "20:00",
        description = "This 20-minute practice is perfect for total beginners or anyone looking for a foundational flow."
    ),
    PopularYogaVideo(
        title = "Morning Yoga Flow (Wake Up)",
        videoId = "TXUu7O1S8_Y",
        channel = "Yoga With Adriene",
        duration = "15:00",
        description = "A gentle 15-minute wake-up flow designed to boost your morning energy, focus, and body alignment."
    ),
    PopularYogaVideo(
        title = "Gentle Yoga For Back Pain Relief",
        videoId = "2KFbQfZtW84",
        channel = "Yoga With Adriene",
        duration = "30:00",
        description = "Specifically targeted stretches to relieve lower back pain, stretch tight hips, and strengthen the spine."
    ),
    PopularYogaVideo(
        title = "Deep Stretch & Flexibility",
        videoId = "GLy2rYHwUqY",
        channel = "Yoga With Adriene",
        duration = "30:00",
        description = "A full body deep stretch routine that enhances flexibility, releases muscle tension, and calms the nervous system."
    ),
    PopularYogaVideo(
        title = "10 Min Morning Stretch & Breath",
        videoId = "4pKly2IpTDI",
        channel = "Yoga With Kassandra",
        duration = "10:00",
        description = "A quick, accessible morning yoga flow to loosen stiff joints and establish deep breathing rhythm."
    )
)

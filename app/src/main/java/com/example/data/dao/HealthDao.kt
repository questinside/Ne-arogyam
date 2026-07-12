package com.example.data.dao

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {

    // --- User Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileDirect(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    // --- Yoga Routine ---
    @Query("SELECT * FROM yoga_routine")
    fun getAllYogaRoutines(): Flow<List<YogaRoutine>>

    @Query("SELECT * FROM yoga_routine WHERE id = :id LIMIT 1")
    suspend fun getYogaRoutineById(id: String): YogaRoutine?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertYogaRoutines(routines: List<YogaRoutine>)

    @Update
    suspend fun updateYogaRoutine(routine: YogaRoutine)

    // --- Yoga Log ---
    @Query("SELECT * FROM yoga_log WHERE routineId = :routineId")
    fun getYogaLogsForRoutine(routineId: String): Flow<List<YogaLog>>

    @Query("SELECT * FROM yoga_log WHERE dateString = :dateString")
    fun getYogaLogsForDate(dateString: String): Flow<List<YogaLog>>

    @Query("SELECT * FROM yoga_log WHERE routineId = :routineId AND dateString = :dateString LIMIT 1")
    suspend fun getYogaLogForRoutineAndDate(routineId: String, dateString: String): YogaLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertYogaLog(log: YogaLog)

    @Query("DELETE FROM yoga_log WHERE routineId = :routineId AND dateString = :dateString")
    suspend fun deleteYogaLog(routineId: String, dateString: String)

    // --- Food Log ---
    @Query("SELECT * FROM food_log WHERE dateString = :dateString ORDER BY timestamp DESC")
    fun getFoodLogsForDate(dateString: String): Flow<List<FoodLog>>

    @Query("SELECT * FROM food_log")
    suspend fun getAllFoodLogsDirect(): List<FoodLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodLog(log: FoodLog)

    @Query("DELETE FROM food_log WHERE id = :id")
    suspend fun deleteFoodLog(id: Long)

    @Query("SELECT * FROM yoga_log")
    suspend fun getAllYogaLogsDirect(): List<YogaLog>

    // --- Daily Progress (Steps & Water) ---
    @Query("SELECT * FROM daily_progress")
    fun getAllDailyProgress(): Flow<List<DailyProgress>>

    @Query("SELECT * FROM daily_progress")
    suspend fun getAllDailyProgressDirect(): List<DailyProgress>

    @Query("SELECT * FROM daily_progress WHERE dateString = :dateString LIMIT 1")
    fun getDailyProgress(dateString: String): Flow<DailyProgress?>

    @Query("SELECT * FROM daily_progress WHERE dateString = :dateString LIMIT 1")
    suspend fun getDailyProgressDirect(dateString: String): DailyProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyProgress(progress: DailyProgress)

    // --- Chat Messages ---
    @Query("SELECT * FROM chat_message ORDER BY timestamp ASC")
    fun getAllChatMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)

    @Query("DELETE FROM chat_message")
    suspend fun clearChatMessages()

    // --- Alarms ---
    @Query("SELECT * FROM alarm_item")
    fun getAllAlarms(): Flow<List<AlarmItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarm(alarm: AlarmItem)

    @Update
    suspend fun updateAlarm(alarm: AlarmItem)

    @Delete
    suspend fun deleteAlarm(alarm: AlarmItem)

    // --- Badges ---
    @Query("SELECT * FROM unlocked_badge")
    fun getUnlockedBadges(): Flow<List<UnlockedBadge>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUnlockedBadge(badge: UnlockedBadge)
}

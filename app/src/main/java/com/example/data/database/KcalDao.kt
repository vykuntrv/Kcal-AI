package com.example.data.database

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface KcalDao {

    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfileFlow(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfileEntity)

    // Meal Logs
    @Query("SELECT * FROM meal_logs ORDER BY timestamp DESC")
    fun getAllMealLogsFlow(): Flow<List<MealLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealLog(meal: MealLogEntity)

    @Query("DELETE FROM meal_logs WHERE id = :id")
    suspend fun deleteMealLog(id: Int)

    @Query("DELETE FROM meal_logs")
    suspend fun clearAllMealLogs()

    // Water Logs
    @Query("SELECT * FROM water_logs ORDER BY timestamp DESC")
    fun getAllWaterLogsFlow(): Flow<List<WaterLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(water: WaterLogEntity)

    @Query("DELETE FROM water_logs")
    suspend fun clearAllWaterLogs()

    // Weight Logs
    @Query("SELECT * FROM weight_logs ORDER BY timestamp ASC")
    fun getAllWeightLogsFlow(): Flow<List<WeightLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(weight: WeightLogEntity)

    @Query("DELETE FROM weight_logs")
    suspend fun clearAllWeightLogs()

    // Coach Chat Messages
    @Query("SELECT * FROM coach_messages ORDER BY timestamp ASC")
    fun getCoachMessagesFlow(): Flow<List<CoachMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoachMessage(message: CoachMessageEntity)

    @Query("DELETE FROM coach_messages")
    suspend fun clearCoachMessages()
}

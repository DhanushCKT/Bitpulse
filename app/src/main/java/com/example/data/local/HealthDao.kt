package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {
    @Query("SELECT * FROM daily_health_records ORDER BY timestamp DESC")
    fun getAllDailyRecords(): Flow<List<DailyHealthEntity>>

    @Query("SELECT * FROM daily_health_records WHERE dateString = :dateString LIMIT 1")
    suspend fun getRecordByDate(dateString: String): DailyHealthEntity?

    @Query("SELECT * FROM daily_health_records ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentDailyRecords(limit: Int): Flow<List<DailyHealthEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyRecord(record: DailyHealthEntity)

    @Query("SELECT * FROM workout_records ORDER BY timestamp DESC")
    fun getAllWorkouts(): Flow<List<WorkoutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Query("DELETE FROM workout_records WHERE id = :id")
    suspend fun deleteWorkout(id: Long)

    @Query("SELECT * FROM habit_entries WHERE dateString = :dateString")
    fun getHabitEntriesForDate(dateString: String): Flow<List<HabitEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitEntry(entry: HabitEntryEntity)

    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)
}

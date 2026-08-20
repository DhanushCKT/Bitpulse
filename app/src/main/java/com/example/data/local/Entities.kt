package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_health_records")
data class DailyHealthEntity(
    @PrimaryKey
    val dateString: String, // e.g. "2026-08-20"
    val timestamp: Long = System.currentTimeMillis(),
    val recoveryScore: Int,
    val hrvMs: Int,
    val baselineHrvMs: Int,
    val rhr: Int,
    val baselineRhr: Int,
    val respiratoryRate: Float,
    val skinTempOffset: Float,
    val spO2: Int,
    val dayStrain: Float,
    val optimalStrainMin: Float,
    val optimalStrainMax: Float,
    val sleepScore: Int,
    val sleepNeedMinutes: Int,
    val actualSleepMinutes: Int,
    val deepSleepMinutes: Int,
    val remSleepMinutes: Int,
    val lightSleepMinutes: Int,
    val awakeMinutes: Int,
    val sleepEfficiency: Int,
    val activeCalories: Int,
    val totalCalories: Int,
    val habitTagsJson: String = ""
)

@Entity(tableName = "workout_records")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val activityType: String,
    val durationSeconds: Long,
    val calories: Int,
    val avgHeartRate: Int,
    val maxHeartRate: Int,
    val strainScore: Float,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "habit_entries")
data class HabitEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dateString: String,
    val habitId: String,
    val isCompleted: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sender: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

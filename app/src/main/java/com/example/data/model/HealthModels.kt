package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.RecoveryGreen
import com.example.ui.theme.RecoveryRed
import com.example.ui.theme.RecoveryYellow
import com.example.ui.theme.StrainBlue
import com.example.ui.theme.StrainDeepBlue
import com.example.ui.theme.StrainExtremeRed
import com.example.ui.theme.StrainHighOrange

enum class RecoveryCategory(val label: String, val color: Color, val advice: String) {
    OPTIMAL("Optimal", RecoveryGreen, "Your body is primed for high cardiovascular strain and peak performance."),
    ADEQUATE("Moderate", RecoveryYellow, "Your nervous system is balanced. Maintain moderate intensity training."),
    REST_NEEDED("Low Recovery", RecoveryRed, "Prioritize recovery, restorative sleep, hydration, and light active recovery.")
}

fun getRecoveryCategory(score: Int): RecoveryCategory {
    return when {
        score >= 67 -> RecoveryCategory.OPTIMAL
        score >= 34 -> RecoveryCategory.ADEQUATE
        else -> RecoveryCategory.REST_NEEDED
    }
}

data class BiometricVitals(
    val heartRate: Int = 68,
    val hrvMs: Int = 64,
    val rhr: Int = 52,
    val spO2: Int = 98,
    val skinTempOffset: Float = 0.2f, // in Fahrenheit
    val respiratoryRate: Float = 14.6f, // breaths per minute
    val stressLevel: Int = 28, // 0-100
    val activeCalories: Int = 480,
    val totalCalories: Int = 2150,
    val currentZone: Int = 1, // 1 to 5
    val isRealtimeSensorActive: Boolean = true
)

data class HeartRateZoneInfo(
    val zone: Int,
    val name: String,
    val minBpm: Int,
    val maxBpm: Int,
    val minutesSpent: Int,
    val color: Color
)

fun calculateHrZones(maxHr: Int = 190, z1Min: Int = 42, z2Min: Int = 28, z3Min: Int = 18, z4Min: Int = 12, z5Min: Int = 4): List<HeartRateZoneInfo> {
    return listOf(
        HeartRateZoneInfo(1, "Zone 1 (50-60%)", (maxHr * 0.50).toInt(), (maxHr * 0.60).toInt(), z1Min, Color(0xFF64748B)),
        HeartRateZoneInfo(2, "Zone 2 (60-70%)", (maxHr * 0.60).toInt(), (maxHr * 0.70).toInt(), z2Min, StrainBlue),
        HeartRateZoneInfo(3, "Zone 3 (70-80%)", (maxHr * 0.70).toInt(), (maxHr * 0.80).toInt(), z3Min, StrainDeepBlue),
        HeartRateZoneInfo(4, "Zone 4 (80-90%)", (maxHr * 0.80).toInt(), (maxHr * 0.90).toInt(), z4Min, StrainHighOrange),
        HeartRateZoneInfo(5, "Zone 5 (90-100%)", (maxHr * 0.90).toInt(), maxHr, z5Min, StrainExtremeRed)
    )
}

data class DailyRecoveryState(
    val recoveryScore: Int = 84, // 0 - 100
    val hrvMs: Int = 68,
    val baselineHrvMs: Int = 61,
    val rhr: Int = 51,
    val baselineRhr: Int = 53,
    val respiratoryRate: Float = 14.4f,
    val baselineRespiratoryRate: Float = 14.6f,
    val skinTempOffset: Float = 0.1f,
    val spO2: Int = 99,
    val sleepPerformance: Int = 91,
    val recoveryMessage: String = "HRV is 11% higher than your 30-day baseline. Autonomic nervous system is primed for high output."
)

data class DailyStrainState(
    val dayStrain: Float = 14.8f, // 0.0 to 21.0 Whoop scale
    val optimalTargetMin: Float = 13.0f,
    val optimalTargetMax: Float = 16.5f,
    val activeCalories: Int = 620,
    val totalCalories: Int = 2380,
    val avgHeartRate: Int = 74,
    val maxHeartRate: Int = 176,
    val zones: List<HeartRateZoneInfo> = calculateHrZones()
)

data class DailySleepState(
    val sleepScore: Int = 88,
    val sleepNeedMinutes: Int = 495, // 8h 15m
    val actualSleepMinutes: Int = 452, // 7h 32m
    val timeInBedMinutes: Int = 485,
    val sleepDebtMinutes: Int = 43,
    val deepSleepMinutes: Int = 105, // Slow-wave restorative
    val remSleepMinutes: Int = 112, // Cognitive recovery
    val lightSleepMinutes: Int = 235,
    val awakeMinutes: Int = 33,
    val sleepEfficiency: Int = 93, // %
    val sleepLatencyMinutes: Int = 12,
    val disturbanceCount: Int = 6,
    val consistencyScore: Int = 90
)

enum class WorkoutActivityType(val displayName: String, val iconRes: String, val baseMet: Float) {
    OUTDOOR_RUN("Outdoor Run", "directions_run", 9.8f),
    CYCLING("Cycling", "directions_bike", 8.5f),
    HIIT("HIIT Training", "flash_on", 10.5f),
    STRENGTH("Strength & Power", "fitness_center", 6.0f),
    ZONE2_CARDIO("Zone 2 Base", "favorite", 7.0f),
    RECOVERY_WALK("Recovery Walk", "directions_walk", 3.8f),
    SWIMMING("Swimming", "pool", 8.0f),
    ROWING("Rowing", "rowing", 9.0f),
    BREATHWORK("Breathwork & Zen", "self_improvement", 1.5f)
}

data class WorkoutSessionItem(
    val id: Long = 0,
    val title: String,
    val activityType: WorkoutActivityType,
    val durationSeconds: Long,
    val calories: Int,
    val avgHeartRate: Int,
    val maxHeartRate: Int,
    val strainScore: Float,
    val timestamp: Long = System.currentTimeMillis()
)

data class SmartwatchDevice(
    val id: String,
    val name: String,
    val address: String,
    val rssi: Int = -58,
    val isConnected: Boolean = false,
    val batteryPercent: Int = 86,
    val deviceType: DeviceType = DeviceType.SMARTWATCH,
    val isSimulated: Boolean = false
)

enum class DeviceType(val label: String) {
    SMARTWATCH("Smartwatch"),
    CHEST_STRAP("Heart Rate Strap"),
    FITNESS_BAND("Fitness Band"),
    SMART_RING("Smart Ring")
}

data class HabitItem(
    val id: String,
    val title: String,
    val category: String,
    val isLogged: Boolean,
    val recoveryImpactPercent: Int, // e.g. +7% or -12%
    val icon: String
)

data class AiCoachInsight(
    val id: String = System.currentTimeMillis().toString(),
    val title: String,
    val summary: String,
    val recoveryFocus: String,
    val workoutRecommendation: String,
    val sleepAdvice: String,
    val isAiGenerated: Boolean = true
)

data class ChatMessage(
    val id: String = System.currentTimeMillis().toString(),
    val sender: String, // "user" or "coach"
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

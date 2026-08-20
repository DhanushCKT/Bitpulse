package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiCoachService
import com.example.data.ble.BleHealthManager
import com.example.data.local.DailyHealthEntity
import com.example.data.local.HealthDatabase
import com.example.data.model.AiCoachInsight
import com.example.data.model.BiometricVitals
import com.example.data.model.ChatMessage
import com.example.data.model.DailyRecoveryState
import com.example.data.model.DailySleepState
import com.example.data.model.DailyStrainState
import com.example.data.model.HabitItem
import com.example.data.model.SmartwatchDevice
import com.example.data.model.WorkoutActivityType
import com.example.data.model.WorkoutSessionItem
import com.example.data.repository.HealthRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.random.Random

data class ActiveWorkoutSession(
    val title: String,
    val type: WorkoutActivityType,
    val elapsedSeconds: Long = 0,
    val currentHeartRate: Int = 135,
    val avgHeartRate: Int = 132,
    val maxHeartRate: Int = 145,
    val caloriesBurned: Int = 0,
    val accumulatedStrain: Float = 0.0f,
    val currentZone: Int = 2,
    val isPaused: Boolean = false
)

class HealthViewModel(application: Application) : AndroidViewModel(application) {
    private val database = HealthDatabase.getDatabase(application)
    private val bleManager = BleHealthManager(application)
    private val geminiService = GeminiCoachService()
    private val repository = HealthRepository(database.healthDao(), bleManager, geminiService)

    val liveVitals: StateFlow<BiometricVitals> = repository.liveVitals
    val livePpgWaveform: StateFlow<List<Float>> = repository.livePpgWaveform
    val scannedDevices: StateFlow<List<SmartwatchDevice>> = repository.scannedDevices
    val connectedDevice: StateFlow<SmartwatchDevice?> = repository.connectedDevice
    val isScanning: StateFlow<Boolean> = repository.isScanning

    val recoveryState: StateFlow<DailyRecoveryState> = repository.currentRecovery
    val strainState: StateFlow<DailyStrainState> = repository.currentStrain
    val sleepState: StateFlow<DailySleepState> = repository.currentSleep
    val habits: StateFlow<List<HabitItem>> = repository.habits
    val aiInsight: StateFlow<AiCoachInsight?> = repository.aiInsight

    val workouts: StateFlow<List<WorkoutSessionItem>> = repository.workouts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pastRecords: StateFlow<List<DailyHealthEntity>> = repository.pastHealthRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = repository.chatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeWorkout = MutableStateFlow<ActiveWorkoutSession?>(null)
    val activeWorkout: StateFlow<ActiveWorkoutSession?> = _activeWorkout.asStateFlow()

    private var workoutTickerJob: Job? = null

    fun toggleHabit(habitId: String) {
        repository.toggleHabit(habitId)
    }

    fun refreshAiInsight() {
        repository.refreshAiCoachInsight()
    }

    fun sendCoachMessage(text: String) {
        if (text.isNotBlank()) {
            repository.sendCoachMessage(text)
        }
    }

    fun startBleScan() {
        repository.startBleScan()
    }

    fun stopBleScan() {
        repository.stopBleScan()
    }

    fun connectDevice(device: SmartwatchDevice) {
        repository.connectSmartwatch(device)
    }

    fun disconnectDevice() {
        repository.disconnectSmartwatch()
    }

    fun startWorkout(type: WorkoutActivityType) {
        val targetIntensity = when (type) {
            WorkoutActivityType.OUTDOOR_RUN -> 158
            WorkoutActivityType.HIIT -> 168
            WorkoutActivityType.CYCLING -> 142
            WorkoutActivityType.STRENGTH -> 130
            WorkoutActivityType.ZONE2_CARDIO -> 126
            WorkoutActivityType.SWIMMING -> 148
            WorkoutActivityType.ROWING -> 150
            WorkoutActivityType.RECOVERY_WALK -> 95
            WorkoutActivityType.BREATHWORK -> 62
        }

        repository.setWorkoutActiveTargetHr(targetIntensity)

        _activeWorkout.value = ActiveWorkoutSession(
            title = type.displayName,
            type = type,
            elapsedSeconds = 0,
            currentHeartRate = targetIntensity - 10,
            avgHeartRate = targetIntensity - 10,
            maxHeartRate = targetIntensity - 5,
            caloriesBurned = 0,
            accumulatedStrain = 0.0f,
            currentZone = 2
        )

        startWorkoutTimer(type, targetIntensity)
    }

    private fun startWorkoutTimer(type: WorkoutActivityType, targetHr: Int) {
        workoutTickerJob?.cancel()
        workoutTickerJob = viewModelScope.launch {
            var seconds = 0L
            var hrSum = 0L
            var hrCount = 0L
            var maxHrTracked = 0
            var strain = 0.0f
            var calories = 0.0

            while (isActive) {
                delay(1000)
                val current = _activeWorkout.value ?: break
                if (current.isPaused) continue

                seconds++
                val liveHr = liveVitals.value.heartRate
                hrSum += liveHr
                hrCount++
                val avgHr = (hrSum / hrCount).toInt()
                if (liveHr > maxHrTracked) maxHrTracked = liveHr

                // Calorie & Strain accumulation formula based on HR zone & met
                val zoneMultiplier = when {
                    liveHr < 110 -> 0.001f
                    liveHr < 132 -> 0.003f
                    liveHr < 152 -> 0.007f
                    liveHr < 170 -> 0.014f
                    else -> 0.024f
                }
                strain = min(21.0f, strain + zoneMultiplier)
                calories += (type.baseMet * 0.12) + (liveHr * 0.001)

                _activeWorkout.value = current.copy(
                    elapsedSeconds = seconds,
                    currentHeartRate = liveHr,
                    avgHeartRate = avgHr,
                    maxHeartRate = maxHrTracked,
                    caloriesBurned = calories.toInt(),
                    accumulatedStrain = (strain * 10).toInt() / 10f,
                    currentZone = liveVitals.value.currentZone
                )
            }
        }
    }

    fun pauseResumeWorkout() {
        val current = _activeWorkout.value ?: return
        _activeWorkout.value = current.copy(isPaused = !current.isPaused)
    }

    fun finishWorkout() {
        val current = _activeWorkout.value ?: return
        workoutTickerJob?.cancel()
        workoutTickerJob = null
        repository.setWorkoutActiveTargetHr(null)

        repository.saveCompletedWorkout(
            title = current.title,
            type = current.type,
            durationSec = current.elapsedSeconds,
            calories = current.caloriesBurned,
            avgHr = current.avgHeartRate,
            maxHr = current.maxHeartRate,
            strain = current.accumulatedStrain
        )

        _activeWorkout.value = null
    }

    fun cancelWorkout() {
        workoutTickerJob?.cancel()
        workoutTickerJob = null
        repository.setWorkoutActiveTargetHr(null)
        _activeWorkout.value = null
    }
}

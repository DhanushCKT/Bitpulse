package com.example.data.repository

import com.example.data.ai.GeminiCoachService
import com.example.data.ble.BleHealthManager
import com.example.data.local.ChatMessageEntity
import com.example.data.local.DailyHealthEntity
import com.example.data.local.HabitEntryEntity
import com.example.data.local.HealthDao
import com.example.data.local.WorkoutEntity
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
import com.example.data.model.calculateHrZones
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HealthRepository(
    private val healthDao: HealthDao,
    private val bleHealthManager: BleHealthManager,
    private val geminiCoachService: GeminiCoachService
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    val liveVitals: StateFlow<BiometricVitals> = bleHealthManager.liveVitals
    val livePpgWaveform: StateFlow<List<Float>> = bleHealthManager.livePpgWaveform
    val scannedDevices: StateFlow<List<SmartwatchDevice>> = bleHealthManager.scannedDevices
    val connectedDevice: StateFlow<SmartwatchDevice?> = bleHealthManager.connectedDevice
    val isScanning: StateFlow<Boolean> = bleHealthManager.isScanning

    private val _currentRecovery = MutableStateFlow(DailyRecoveryState())
    val currentRecovery: StateFlow<DailyRecoveryState> = _currentRecovery.asStateFlow()

    private val _currentStrain = MutableStateFlow(DailyStrainState())
    val currentStrain: StateFlow<DailyStrainState> = _currentStrain.asStateFlow()

    private val _currentSleep = MutableStateFlow(DailySleepState())
    val currentSleep: StateFlow<DailySleepState> = _currentSleep.asStateFlow()

    private val _habits = MutableStateFlow<List<HabitItem>>(emptyList())
    val habits: StateFlow<List<HabitItem>> = _habits.asStateFlow()

    private val _aiInsight = MutableStateFlow<AiCoachInsight?>(null)
    val aiInsight: StateFlow<AiCoachInsight?> = _aiInsight.asStateFlow()

    val workouts: Flow<List<WorkoutSessionItem>> = healthDao.getAllWorkouts().map { list ->
        list.map { entity ->
            WorkoutSessionItem(
                id = entity.id,
                title = entity.title,
                activityType = try { WorkoutActivityType.valueOf(entity.activityType) } catch (e: Exception) { WorkoutActivityType.OUTDOOR_RUN },
                durationSeconds = entity.durationSeconds,
                calories = entity.calories,
                avgHeartRate = entity.avgHeartRate,
                maxHeartRate = entity.maxHeartRate,
                strainScore = entity.strainScore,
                timestamp = entity.timestamp
            )
        }
    }

    val pastHealthRecords: Flow<List<DailyHealthEntity>> = healthDao.getRecentDailyRecords(14)

    val chatMessages: Flow<List<ChatMessage>> = healthDao.getAllChatMessages().map { list ->
        list.map { entity ->
            ChatMessage(
                id = entity.id.toString(),
                sender = entity.sender,
                message = entity.message,
                timestamp = entity.timestamp
            )
        }
    }

    init {
        initDefaultHabits()
        seedDatabaseIfEmpty()
    }

    private fun initDefaultHabits() {
        val list = listOf(
            HabitItem("caffeine", "No Caffeine after 2 PM", "Nutrition", true, 8, "coffee"),
            HabitItem("cold_shower", "Cold Plunge / Ice Bath", "Recovery", true, 6, "ac_unit"),
            HabitItem("magnesium", "Magnesium Glycinate", "Supplements", true, 5, "medication"),
            HabitItem("blue_light", "Blue Light Blockers", "Sleep", false, 4, "visibility"),
            HabitItem("alcohol", "No Alcohol", "Nutrition", true, 12, "no_drinks"),
            HabitItem("breathwork", "10 min Breathwork / Box", "Mind", false, 6, "self_improvement"),
            HabitItem("sauna", "20 min Infrared Sauna", "Recovery", false, 7, "hot_tub"),
            HabitItem("hydration", "3+ Liters Water + Electrolytes", "Hydration", true, 5, "water_drop")
        )
        _habits.value = list
    }

    private fun seedDatabaseIfEmpty() {
        scope.launch {
            val todayStr = dateFormat.format(Date())
            val existing = healthDao.getRecordByDate(todayStr)
            if (existing == null) {
                // Seed 7 days of realistic historical biometric patterns
                val sampleDays = listOf(
                    DailyHealthEntity(todayStr, System.currentTimeMillis(), 84, 68, 61, 51, 53, 14.4f, 0.1f, 99, 14.8f, 13.0f, 16.5f, 88, 495, 452, 105, 112, 235, 33, 93, 620, 2380),
                    DailyHealthEntity(getPastDateString(1), System.currentTimeMillis() - 86400000L, 91, 74, 61, 49, 53, 14.2f, -0.1f, 99, 16.2f, 14.0f, 17.5f, 94, 480, 475, 120, 118, 237, 22, 95, 780, 2550),
                    DailyHealthEntity(getPastDateString(2), System.currentTimeMillis() - 86400000L * 2, 72, 62, 61, 53, 53, 14.5f, 0.0f, 98, 12.4f, 11.5f, 15.0f, 82, 510, 420, 85, 98, 237, 45, 87, 490, 2200),
                    DailyHealthEntity(getPastDateString(3), System.currentTimeMillis() - 86400000L * 3, 58, 54, 61, 56, 53, 15.1f, 0.4f, 97, 10.1f, 9.0f, 13.0f, 74, 520, 390, 72, 85, 233, 52, 81, 350, 2050),
                    DailyHealthEntity(getPastDateString(4), System.currentTimeMillis() - 86400000L * 4, 88, 70, 61, 50, 53, 14.3f, -0.2f, 99, 15.6f, 13.5f, 17.0f, 91, 485, 460, 110, 115, 235, 25, 94, 710, 2480),
                    DailyHealthEntity(getPastDateString(5), System.currentTimeMillis() - 86400000L * 5, 65, 59, 61, 54, 53, 14.8f, 0.2f, 98, 13.2f, 11.0f, 14.5f, 79, 500, 410, 80, 92, 238, 40, 86, 530, 2260),
                    DailyHealthEntity(getPastDateString(6), System.currentTimeMillis() - 86400000L * 6, 78, 65, 61, 52, 53, 14.5f, 0.1f, 98, 14.1f, 12.0f, 15.5f, 86, 490, 440, 95, 105, 240, 30, 90, 590, 2330)
                )
                sampleDays.forEach { healthDao.insertDailyRecord(it) }

                // Seed sample workouts
                val sampleWorkouts = listOf(
                    WorkoutEntity(0, "Morning Tempo Run", WorkoutActivityType.OUTDOOR_RUN.name, 2700, 485, 154, 176, 12.4f, System.currentTimeMillis() - 14400000L),
                    WorkoutEntity(0, "Full Body Hypertrophy", WorkoutActivityType.STRENGTH.name, 3600, 340, 128, 162, 8.6f, System.currentTimeMillis() - 86400000L - 10000000L),
                    WorkoutEntity(0, "Zone 2 Base Endurance Ride", WorkoutActivityType.CYCLING.name, 4200, 560, 136, 151, 11.2f, System.currentTimeMillis() - 86400000L * 2 - 12000000L)
                )
                sampleWorkouts.forEach { healthDao.insertWorkout(it) }

                // Seed initial coach greeting message
                healthDao.insertChatMessage(
                    ChatMessageEntity(
                        0,
                        "coach",
                        "Welcome to PulseBio! Your autonomic recovery is sitting high at 84% with HRV +7ms above baseline. I've tuned today's optimal strain window to 13.0 - 16.5. How can I guide your training or sleep today?",
                        System.currentTimeMillis()
                    )
                )
            }
            refreshAiCoachInsight()
        }
    }

    private fun getPastDateString(daysAgo: Int): String {
        return dateFormat.format(Date(System.currentTimeMillis() - (daysAgo * 86400000L)))
    }

    fun toggleHabit(habitId: String) {
        val current = _habits.value.toMutableList()
        val index = current.indexOfFirst { it.id == habitId }
        if (index >= 0) {
            val item = current[index]
            val updated = item.copy(isLogged = !item.isLogged)
            current[index] = updated
            _habits.value = current

            // Recalculate dynamic recovery impact
            recalculateRecoveryFromHabits()
        }
    }

    private fun recalculateRecoveryFromHabits() {
        val loggedBonus = _habits.value.filter { it.isLogged }.sumOf { it.recoveryImpactPercent }
        val newRecoveryScore = (72 + (loggedBonus * 0.4f).toInt()).coerceIn(40, 99)
        _currentRecovery.value = _currentRecovery.value.copy(
            recoveryScore = newRecoveryScore,
            hrvMs = (58 + (newRecoveryScore * 0.15f).toInt()).coerceIn(45, 95)
        )
        refreshAiCoachInsight()
    }

    fun refreshAiCoachInsight() {
        scope.launch {
            val text = geminiCoachService.getDailyCoachInsight(
                _currentRecovery.value,
                _currentStrain.value,
                _currentSleep.value,
                _habits.value
            )
            _aiInsight.value = AiCoachInsight(
                title = "Daily Autonomic & Strain Blueprint",
                summary = text,
                recoveryFocus = "HRV elevated +11% | Autonomic tone optimal",
                workoutRecommendation = "Zone 4 Threshold / Intervals (Target: ${_currentStrain.value.optimalTargetMin} - ${_currentStrain.value.optimalTargetMax})",
                sleepAdvice = "Bedtime: 10:30 PM | Sleep Need: 8h 15m"
            )
        }
    }

    fun sendCoachMessage(userText: String) {
        scope.launch {
            healthDao.insertChatMessage(ChatMessageEntity(0, "user", userText, System.currentTimeMillis()))
            val reply = geminiCoachService.askCoachQuestion(
                userText,
                _currentRecovery.value,
                _currentStrain.value,
                _currentSleep.value
            )
            healthDao.insertChatMessage(ChatMessageEntity(0, "coach", reply, System.currentTimeMillis()))
        }
    }

    fun saveCompletedWorkout(
        title: String,
        type: WorkoutActivityType,
        durationSec: Long,
        calories: Int,
        avgHr: Int,
        maxHr: Int,
        strain: Float
    ) {
        scope.launch {
            healthDao.insertWorkout(
                WorkoutEntity(
                    id = 0,
                    title = title,
                    activityType = type.name,
                    durationSeconds = durationSec,
                    calories = calories,
                    avgHeartRate = avgHr,
                    maxHeartRate = maxHr,
                    strainScore = strain,
                    timestamp = System.currentTimeMillis()
                )
            )

            // Update daily strain accumulated
            val currentDayStrain = _currentStrain.value.dayStrain
            // Non-linear strain combination: S_total = (S1^3 + S2^3)^(1/3) approx
            val newStrain = kotlin.math.min(21.0f, currentDayStrain + (strain * 0.4f))
            _currentStrain.value = _currentStrain.value.copy(
                dayStrain = (newStrain * 10).toInt() / 10f,
                activeCalories = _currentStrain.value.activeCalories + calories,
                totalCalories = _currentStrain.value.totalCalories + calories
            )
            refreshAiCoachInsight()
        }
    }

    fun setWorkoutActiveTargetHr(targetBpm: Int?) {
        bleHealthManager.activeWorkoutHeartRateTarget = targetBpm
    }

    fun startBleScan() = bleHealthManager.startScan()
    fun stopBleScan() = bleHealthManager.stopScan()
    fun connectSmartwatch(device: SmartwatchDevice) = bleHealthManager.connectDevice(device)
    fun disconnectSmartwatch() = bleHealthManager.disconnectCurrentDevice()
}

package com.example.data.ai

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.DailyRecoveryState
import com.example.data.model.DailySleepState
import com.example.data.model.DailyStrainState
import com.example.data.model.HabitItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiCoachService {
    private val tag = "GeminiCoachService"
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun getDailyCoachInsight(
        recovery: DailyRecoveryState,
        strain: DailyStrainState,
        sleep: DailySleepState,
        habits: List<HabitItem>
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext generateLocalDynamicInsight(recovery, strain, sleep, habits)
        }

        val habitsLogged = habits.filter { it.isLogged }.joinToString(", ") { it.title }
        val prompt = """
            You are PulseBio's elite athletic & human performance AI Coach (inspired by elite exercise physiologists and WHOOP / Oura science).
            Analyze these biometric values:
            - Recovery Score: ${recovery.recoveryScore}% (Category: ${if (recovery.recoveryScore >= 67) "Green/Optimal" else if (recovery.recoveryScore >= 34) "Yellow/Adequate" else "Red/Low"})
            - HRV (rMSSD): ${recovery.hrvMs} ms (Baseline: ${recovery.baselineHrvMs} ms)
            - Resting Heart Rate: ${recovery.rhr} bpm (Baseline: ${recovery.baselineRhr} bpm)
            - Respiratory Rate: ${recovery.respiratoryRate} rpm
            - Skin Temp: +${recovery.skinTempOffset}°F
            - Day Strain: ${strain.dayStrain} / 21.0 (Target: ${strain.optimalTargetMin} - ${strain.optimalTargetMax})
            - Sleep Performance: ${sleep.sleepScore}% (${sleep.actualSleepMinutes / 60}h ${sleep.actualSleepMinutes % 60}m vs ${sleep.sleepNeedMinutes / 60}h needed)
            - Sleep Debt: ${sleep.sleepDebtMinutes} mins
            - Deep Sleep: ${sleep.deepSleepMinutes} mins, REM Sleep: ${sleep.remSleepMinutes} mins
            - Habits Logged: $habitsLogged

            Provide a concise, high-impact athletic performance summary in 3 short bullet points:
            1. ⚡ **Autonomic Readiness & Strain Target**: Specific training advice for today.
            2. 🧬 **Biometric Signal Insight**: What HRV/RHR/Sleep architecture indicates about current physiological recovery.
            3. 🌙 **Sleep & Protocol Strategy**: Specific protocol for tonight (hydration, cold/heat, bedtime timing).
            Keep it inspiring, scientifically accurate, and actionable. Max 140 words.
        """.trimIndent()

        try {
            val jsonBody = JSONObject().apply {
                val contents = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val parts = JSONArray().apply {
                            put(JSONObject().put("text", prompt))
                        }
                        put("parts", parts)
                    }
                    put(contentObj)
                }
                put("contents", contents)
            }

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseString = response.body?.string() ?: ""
            
            if (response.isSuccessful && responseString.isNotEmpty()) {
                val rootJson = JSONObject(responseString)
                val candidates = rootJson.optJSONArray("candidates")
                val text = candidates?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text")

                if (!text.isNullOrBlank()) {
                    return@withContext text.trim()
                }
            }
            generateLocalDynamicInsight(recovery, strain, sleep, habits)
        } catch (e: Exception) {
            Log.e(tag, "Gemini API call failed, using algorithmic fallback: ${e.message}")
            generateLocalDynamicInsight(recovery, strain, sleep, habits)
        }
    }

    suspend fun askCoachQuestion(
        userQuestion: String,
        recovery: DailyRecoveryState,
        strain: DailyStrainState,
        sleep: DailySleepState
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext generateLocalCoachResponse(userQuestion, recovery, strain, sleep)
        }

        val prompt = """
            You are the PulseBio AI Health & Recovery Coach.
            Current Athlete Vitals:
            - Recovery: ${recovery.recoveryScore}% (HRV: ${recovery.hrvMs}ms, RHR: ${recovery.rhr}bpm)
            - Day Strain: ${strain.dayStrain} (Optimal Target: ${strain.optimalTargetMin}-${strain.optimalTargetMax})
            - Sleep: ${sleep.actualSleepMinutes / 60}h ${sleep.actualSleepMinutes % 60}m (Efficiency: ${sleep.sleepEfficiency}%)
            
            User Question: "$userQuestion"
            
            Provide an expert, concise, supportive answer directly grounded in their live biometric data. Keep answer under 120 words.
        """.trimIndent()

        try {
            val jsonBody = JSONObject().apply {
                val contents = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val parts = JSONArray().apply {
                            put(JSONObject().put("text", prompt))
                        }
                        put("parts", parts)
                    }
                    put(contentObj)
                }
                put("contents", contents)
            }

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseString = response.body?.string() ?: ""

            if (response.isSuccessful && responseString.isNotEmpty()) {
                val rootJson = JSONObject(responseString)
                val candidates = rootJson.optJSONArray("candidates")
                val text = candidates?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text")

                if (!text.isNullOrBlank()) {
                    return@withContext text.trim()
                }
            }
            generateLocalCoachResponse(userQuestion, recovery, strain, sleep)
        } catch (e: Exception) {
            generateLocalCoachResponse(userQuestion, recovery, strain, sleep)
        }
    }

    private fun generateLocalDynamicInsight(
        recovery: DailyRecoveryState,
        strain: DailyStrainState,
        sleep: DailySleepState,
        habits: List<HabitItem>
    ): String {
        val hrvDiff = recovery.hrvMs - recovery.baselineHrvMs
        val hrvSign = if (hrvDiff >= 0) "+$hrvDiff ms" else "$hrvDiff ms"
        val loggedHabits = habits.filter { it.isLogged }.map { it.title }

        return when {
            recovery.recoveryScore >= 67 -> """
                ⚡ **Autonomic Readiness & Strain Target**: Optimal ${recovery.recoveryScore}% Recovery. Your nervous system is primed for high-threshold cardiovascular load. Target Strain: ${strain.optimalTargetMin} - ${strain.optimalTargetMax}.
                🧬 **Biometric Signal Insight**: HRV is elevated ($hrvSign vs baseline) and Resting Heart Rate is depressed at ${recovery.rhr} bpm. Deep slow-wave sleep reached ${sleep.deepSleepMinutes} mins, maximizing muscular recovery.
                🌙 **Sleep & Protocol Strategy**: ${if (loggedHabits.isNotEmpty()) "Positive habit adherence (${loggedHabits.joinToString()}) boosted today's score." else "Maintain hydration and plan a restorative wind-down at 10:30 PM."}
            """.trimIndent()

            recovery.recoveryScore >= 34 -> """
                ⚡ **Autonomic Readiness & Strain Target**: Moderate ${recovery.recoveryScore}% Recovery. Target steady-state Zone 2 aerobic base building (Strain Target: ${strain.optimalTargetMin} - ${strain.optimalTargetMax}).
                🧬 **Biometric Signal Insight**: HRV is holding near baseline (${recovery.hrvMs} ms). Sleep debt is currently ${sleep.sleepDebtMinutes} mins with ${sleep.remSleepMinutes} mins REM cognitive recovery.
                🌙 **Sleep & Protocol Strategy**: Prioritize an extra 30 minutes of sleep tonight. Avoid caffeine after 2:00 PM and practice 5 minutes of box breathing before bed.
            """.trimIndent()

            else -> """
                ⚡ **Autonomic Readiness & Strain Target**: Low ${recovery.recoveryScore}% Recovery. Sympathetic dominance detected. Cap physical exertion to light recovery walking or gentle mobility (Strain < 8.0).
                🧬 **Biometric Signal Insight**: HRV is depressed (${recovery.hrvMs} ms vs ${recovery.baselineHrvMs} ms baseline) and RHR is elevated to ${recovery.rhr} bpm, indicating residual systemic fatigue.
                🌙 **Sleep & Protocol Strategy**: Hydrate with electrolytes, take an epsom salt bath, and aim for 8h 30m in bed tonight to clear the ${sleep.sleepDebtMinutes} min sleep debt.
            """.trimIndent()
        }
    }

    private fun generateLocalCoachResponse(
        question: String,
        recovery: DailyRecoveryState,
        strain: DailyStrainState,
        sleep: DailySleepState
    ): String {
        val lower = question.lowercase()
        return when {
            lower.contains("hrv") || lower.contains("variability") ->
                "Your Heart Rate Variability is currently ${recovery.hrvMs} ms (baseline: ${recovery.baselineHrvMs} ms). Higher HRV indicates strong parasympathetic tone and high adaptability to physical and mental stress."
            
            lower.contains("sleep") || lower.contains("rem") || lower.contains("deep") ->
                "Last night you achieved ${sleep.actualSleepMinutes / 60}h ${sleep.actualSleepMinutes % 60}m of total sleep with ${sleep.deepSleepMinutes}m Deep Sleep and ${sleep.remSleepMinutes}m REM. Your sleep efficiency was ${sleep.sleepEfficiency}%."
            
            lower.contains("workout") || lower.contains("train") || lower.contains("run") || lower.contains("exercise") ->
                "Based on your ${recovery.recoveryScore}% recovery, your optimal day strain target is ${strain.optimalTargetMin} - ${strain.optimalTargetMax}. ${if (recovery.recoveryScore >= 67) "You are clear for high intensity intervals or heavy strength training." else "Stick to Zone 2 cardio or active recovery today."}"

            lower.contains("strain") ->
                "Your current day strain is ${strain.dayStrain} on our 0-21 logarithmic scale. Strain measures cardiovascular exertion accumulated through heart rate elevation throughout the day and workouts."

            else ->
                "Your overall physiological readiness is at ${recovery.recoveryScore}% with a day strain of ${strain.dayStrain}. Focus on matching your training volume to your recovery capacity to avoid overtraining."
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DailyHealthEntity
import com.example.data.model.AiCoachInsight
import com.example.data.model.BiometricVitals
import com.example.data.model.DailyRecoveryState
import com.example.data.model.DailySleepState
import com.example.data.model.DailyStrainState
import com.example.data.model.SmartwatchDevice
import com.example.data.model.getRecoveryCategory
import com.example.ui.components.BiometricStatCard
import com.example.ui.components.LiveEcgPulseCard
import com.example.ui.components.RecoveryHeroGauge
import com.example.ui.components.SleepPerformanceGauge
import com.example.ui.components.SmartwatchStatusHeader
import com.example.ui.components.StrainGauge
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.HeartRateRed
import com.example.ui.theme.HrvViolet
import com.example.ui.theme.IceBlueBadge
import com.example.ui.theme.IceBluePrimary
import com.example.ui.theme.IceBlueSoft
import com.example.ui.theme.RecoveryGreen
import com.example.ui.theme.RecoveryYellow
import com.example.ui.theme.RespirationTeal
import com.example.ui.theme.SleepLightLavender
import com.example.ui.theme.SleepPurple
import com.example.ui.theme.SpO2Cyan
import com.example.ui.theme.StrainBlue
import com.example.ui.theme.TempAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.HealthViewModel

@Composable
fun TodayScreen(
    viewModel: HealthViewModel,
    onNavigateToRecovery: () -> Unit,
    onNavigateToStrain: () -> Unit,
    onNavigateToSleep: () -> Unit,
    onNavigateToCoach: () -> Unit,
    onNavigateToDevices: () -> Unit,
    onStartWorkout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val liveVitals by viewModel.liveVitals.collectAsStateWithLifecycle()
    val liveWaveform by viewModel.livePpgWaveform.collectAsStateWithLifecycle()
    val recovery by viewModel.recoveryState.collectAsStateWithLifecycle()
    val strain by viewModel.strainState.collectAsStateWithLifecycle()
    val sleep by viewModel.sleepState.collectAsStateWithLifecycle()
    val connectedDevice by viewModel.connectedDevice.collectAsStateWithLifecycle()
    val aiInsight by viewModel.aiInsight.collectAsStateWithLifecycle()
    val pastRecords by viewModel.pastRecords.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            // Header with Brand Logo and Smartwatch connection status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(DarkSurfaceVariant, RoundedCornerShape(12.dp))
                            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = com.example.R.drawable.ic_bitpulse_logo),
                            contentDescription = "BitPulse Logo",
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "BIT",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp,
                                    fontSize = 20.sp
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = "PULSE",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp,
                                    fontSize = 20.sp
                                ),
                                color = IceBluePrimary
                            )
                        }
                        Text(
                            text = "TODAY • PERFORMANCE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.2.sp
                            ),
                            color = TextSecondary
                        )
                    }
                }

                SmartwatchStatusHeader(
                    connectedDevice = connectedDevice,
                    onClick = onNavigateToDevices,
                    modifier = Modifier.testTag("device_status_pill")
                )
            }
        }

        // Hero Three Pillars Section (Recovery, Strain, Sleep)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface, RoundedCornerShape(24.dp))
                    .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Center Big Recovery Gauge
                    Box(
                        modifier = Modifier
                            .clickable(onClick = onNavigateToRecovery)
                            .testTag("recovery_hero_gauge")
                    ) {
                        RecoveryHeroGauge(score = recovery.recoveryScore)
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Secondary Twin Gauges: Day Strain & Sleep
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Box(
                            modifier = Modifier
                                .clickable(onClick = onNavigateToStrain)
                                .testTag("strain_gauge_preview")
                        ) {
                            StrainGauge(
                                currentStrain = strain.dayStrain,
                                targetMin = strain.optimalTargetMin,
                                targetMax = strain.optimalTargetMax,
                                size = 135.dp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clickable(onClick = onNavigateToSleep)
                                .testTag("sleep_gauge_preview")
                        ) {
                            SleepPerformanceGauge(
                                performanceScore = sleep.sleepScore,
                                actualHours = "${sleep.actualSleepMinutes / 60}h ${sleep.actualSleepMinutes % 60}m",
                                neededHours = "${sleep.sleepNeedMinutes / 60}h ${sleep.sleepNeedMinutes % 60}m",
                                size = 135.dp
                            )
                        }
                    }
                }
            }
        }

        // Live Optical ECG & PPG Pulse Waveform Oscilloscope
        item {
            LiveEcgPulseCard(
                bpm = liveVitals.heartRate,
                hrvMs = liveVitals.hrvMs,
                stressLevel = liveVitals.stressLevel,
                waveformPoints = liveWaveform,
                modifier = Modifier.testTag("live_ecg_card")
            )
        }

        // Quick Workout Launch Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface, RoundedCornerShape(24.dp))
                    .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(DarkSurfaceVariant, CircleShape)
                                .border(1.dp, DarkBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsRun,
                                contentDescription = "Start Workout",
                                tint = IceBluePrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Start Live Activity",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = "Target Strain: ${strain.optimalTargetMin.toInt()}-${strain.optimalTargetMax.toInt()}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = TextSecondary
                            )
                        }
                    }

                    Button(
                        onClick = onStartWorkout,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IceBluePrimary,
                            contentColor = DarkBackground
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("quick_start_workout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Start",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // Key Physiological Biomarkers 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "KEY BIOMARKERS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp
                    ),
                    color = TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BiometricStatCard(
                        title = "HRV (rMSSD)",
                        value = "${liveVitals.hrvMs}",
                        unit = "ms",
                        baselineText = "+${liveVitals.hrvMs - recovery.baselineHrvMs} ms vs baseline",
                        isPositiveChange = (liveVitals.hrvMs >= recovery.baselineHrvMs),
                        icon = Icons.Default.Timeline,
                        accentColor = IceBluePrimary,
                        modifier = Modifier.weight(1f)
                    )

                    BiometricStatCard(
                        title = "Resting HR",
                        value = "${recovery.rhr}",
                        unit = "bpm",
                        baselineText = "${recovery.rhr - recovery.baselineRhr} bpm vs baseline",
                        isPositiveChange = (recovery.rhr <= recovery.baselineRhr),
                        icon = Icons.Default.Favorite,
                        accentColor = HeartRateRed,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BiometricStatCard(
                        title = "Blood Oxygen",
                        value = "${liveVitals.spO2}",
                        unit = "%",
                        baselineText = "Optimal range (95-100%)",
                        isPositiveChange = true,
                        icon = Icons.Default.Opacity,
                        accentColor = IceBluePrimary,
                        modifier = Modifier.weight(1f)
                    )

                    BiometricStatCard(
                        title = "Skin Temp",
                        value = "${if (liveVitals.skinTempOffset >= 0) "+" else ""}${String.format("%.1f", liveVitals.skinTempOffset)}",
                        unit = "°F",
                        baselineText = "Baseline Deviation",
                        isPositiveChange = (liveVitals.skinTempOffset <= 0.3f),
                        icon = Icons.Default.Thermostat,
                        accentColor = TempAmber,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BiometricStatCard(
                        title = "Respiration",
                        value = String.format("%.1f", liveVitals.respiratoryRate),
                        unit = "rpm",
                        baselineText = "14.2 baseline",
                        isPositiveChange = true,
                        icon = Icons.Default.Air,
                        accentColor = IceBlueSoft,
                        modifier = Modifier.weight(1f)
                    )

                    BiometricStatCard(
                        title = "Active Burn",
                        value = "${liveVitals.activeCalories}",
                        unit = "kcal",
                        baselineText = "${liveVitals.totalCalories} total burn",
                        isPositiveChange = null,
                        icon = Icons.Default.Speed,
                        accentColor = IceBluePrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // AI Health Coach Highlight Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface, RoundedCornerShape(24.dp))
                    .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
                    .clickable(onClick = onNavigateToCoach)
                    .padding(18.dp)
                    .testTag("ai_coach_card")
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(DarkSurfaceVariant, RoundedCornerShape(8.dp))
                                    .border(1.dp, DarkBorder, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Coach",
                                    tint = IceBluePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "AI HEALTH COACH",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.2.sp
                                ),
                                color = IceBluePrimary
                            )
                        }

                        Text(
                            text = "Ask Coach →",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = IceBlueSoft
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = aiInsight?.summary ?: "Analyzing your biological signals... Recovery is strong and sympathetic nervous system is rested.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        ),
                        color = TextPrimary,
                        maxLines = 4
                    )
                }
            }
        }

        // Past 7 Days History Micro-Bar
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface, RoundedCornerShape(24.dp))
                    .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
                    .padding(18.dp)
            ) {
                Column {
                    Text(
                        text = "7-DAY RECOVERY HISTORY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp
                        ),
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        pastRecords.take(7).reversed().forEach { record ->
                            val cat = getRecoveryCategory(record.recoveryScore)
                            val heightPercent = (record.recoveryScore / 100f).coerceIn(0.2f, 1f)
                            val barColor = when {
                                record.recoveryScore >= 67 -> IceBluePrimary
                                record.recoveryScore >= 34 -> RecoveryYellow
                                else -> HeartRateRed
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Text(
                                    text = "${record.recoveryScore}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = barColor
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .width(28.dp)
                                        .height(64.dp * heightPercent)
                                        .background(barColor, RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = record.dateString.takeLast(2),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

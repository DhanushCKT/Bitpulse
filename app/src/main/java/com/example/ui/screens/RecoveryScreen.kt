package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.getRecoveryCategory
import com.example.ui.components.RecoveryHeroGauge
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.HeartRateRed
import com.example.ui.theme.HrvViolet
import com.example.ui.theme.IceBluePrimary
import com.example.ui.theme.IceBlueSoft
import com.example.ui.theme.RecoveryGreen
import com.example.ui.theme.RecoveryRed
import com.example.ui.theme.RecoveryYellow
import com.example.ui.theme.RespirationTeal
import com.example.ui.theme.SpO2Cyan
import com.example.ui.theme.StrainBlue
import com.example.ui.theme.TempAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.HealthViewModel

@Composable
fun RecoveryScreen(
    viewModel: HealthViewModel,
    modifier: Modifier = Modifier
) {
    val recovery by viewModel.recoveryState.collectAsStateWithLifecycle()
    val liveVitals by viewModel.liveVitals.collectAsStateWithLifecycle()
    val pastRecords by viewModel.pastRecords.collectAsStateWithLifecycle()
    val category = getRecoveryCategory(recovery.recoveryScore)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "RECOVERY ANALYSIS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp
                ),
                color = TextSecondary
            )
            Text(
                text = "Autonomic Nervous Balance",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = TextPrimary
            )
        }

        // Hero Recovery Gauge
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface, RoundedCornerShape(24.dp))
                    .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    RecoveryHeroGauge(score = recovery.recoveryScore, size = 210.dp)

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = category.advice,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        ),
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }

        // 4 Core Physiological Pillars
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "RECOVERY METRICS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp
                    ),
                    color = TextSecondary
                )

                // 1. HRV
                RecoveryMetricRow(
                    title = "Heart Rate Variability (HRV)",
                    current = "${recovery.hrvMs} ms",
                    baseline = "${recovery.baselineHrvMs} ms (30-day baseline)",
                    status = "+${recovery.hrvMs - recovery.baselineHrvMs} ms elevated",
                    isGood = recovery.hrvMs >= recovery.baselineHrvMs,
                    description = "Higher HRV reflects strong parasympathetic tone and physiological adaptability.",
                    icon = Icons.Default.Timeline,
                    tint = IceBluePrimary
                )

                // 2. Resting Heart Rate
                RecoveryMetricRow(
                    title = "Resting Heart Rate (RHR)",
                    current = "${recovery.rhr} bpm",
                    baseline = "${recovery.baselineRhr} bpm (30-day baseline)",
                    status = "${recovery.rhr - recovery.baselineRhr} bpm below baseline",
                    isGood = recovery.rhr <= recovery.baselineRhr,
                    description = "Suppressed resting heart rate indicates cardiovascular recovery and low cardiac strain.",
                    icon = Icons.Default.Favorite,
                    tint = HeartRateRed
                )

                // 3. Respiratory Rate
                RecoveryMetricRow(
                    title = "Respiratory Rate",
                    current = "${recovery.respiratoryRate} rpm",
                    baseline = "${recovery.baselineRespiratoryRate} rpm baseline",
                    status = "Within normal baseline range",
                    isGood = true,
                    description = "Stable nocturnal respiration indicates healthy airway function and no acute respiratory load.",
                    icon = Icons.Default.Air,
                    tint = IceBlueSoft
                )

                // 4. Skin Temperature
                RecoveryMetricRow(
                    title = "Skin Temperature",
                    current = "${if (recovery.skinTempOffset >= 0) "+" else ""}${String.format("%.1f", recovery.skinTempOffset)}°F",
                    baseline = "Normal circadian range (±0.5°F)",
                    status = "Circadian equilibrium",
                    isGood = recovery.skinTempOffset <= 0.4f,
                    description = "Skin temperature tracks recovery status, immune activation, and sleep quality.",
                    icon = Icons.Default.Thermostat,
                    tint = TempAmber
                )
            }
        }

        // 7-Day Recovery Trend Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface, RoundedCornerShape(24.dp))
                    .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "7-DAY RECOVERY PATTERN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.2.sp
                            ),
                            color = TextSecondary
                        )
                        Text(
                            text = "Avg: 77% (Optimal)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = IceBluePrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        pastRecords.take(7).reversed().forEach { record ->
                            val cat = getRecoveryCategory(record.recoveryScore)
                            val heightRatio = (record.recoveryScore / 100f).coerceIn(0.2f, 1f)
                            val barColor = when {
                                record.recoveryScore >= 67 -> IceBluePrimary
                                record.recoveryScore >= 34 -> RecoveryYellow
                                else -> HeartRateRed
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${record.recoveryScore}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = barColor
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .width(32.dp)
                                        .height(90.dp * heightRatio)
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

        // Recommended Protocols for Current State
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface, RoundedCornerShape(24.dp))
                    .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
                    .padding(18.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = IceBluePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Recommended Recovery Protocols",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val protocols = when {
                        recovery.recoveryScore >= 67 -> listOf(
                            "High cardiovascular load or threshold intervals permitted",
                            "Ensure post-workout carbohydrate + electrolyte replenishment",
                            "Maintain 10:30 PM bedtime to preserve autonomic momentum"
                        )
                        recovery.recoveryScore >= 34 -> listOf(
                            "Zone 2 steady-state aerobic base work (keep HR < 135 bpm)",
                            "Take 10 minutes of box breathing or meditation after work",
                            "Supplement with 300mg Magnesium Glycinate before sleep"
                        )
                        else -> listOf(
                            "Active recovery only (easy walk or mobility routine)",
                            "Cold shower / ice plunge (3 mins) to stimulate parasympathetic rebound",
                            "Extend time in bed by +45 minutes to clear accumulated sleep debt"
                        )
                    }

                    protocols.forEach { protocol ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "• ",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = IceBluePrimary
                            )
                            Text(
                                text = protocol,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = TextSecondary
                            )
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

@Composable
fun RecoveryMetricRow(
    title: String,
    current: String,
    baseline: String,
    status: String,
    isGood: Boolean,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkSurface, RoundedCornerShape(24.dp))
            .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
            .padding(16.dp)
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
                            .size(36.dp)
                            .background(DarkSurfaceVariant, CircleShape)
                            .border(1.dp, DarkBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = TextPrimary
                    )
                }

                Text(
                    text = current,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = tint
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = baseline, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = TextSecondary)
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    ),
                    color = if (isGood) IceBluePrimary else RecoveryYellow
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                ),
                color = TextSecondary
            )
        }
    }
}

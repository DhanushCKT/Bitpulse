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
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.SleepPerformanceGauge
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.IceBluePrimary
import com.example.ui.theme.IceBlueSoft
import com.example.ui.theme.RecoveryGreen
import com.example.ui.theme.SleepAwake
import com.example.ui.theme.SleepDeep
import com.example.ui.theme.SleepLight
import com.example.ui.theme.SleepLightLavender
import com.example.ui.theme.SleepPurple
import com.example.ui.theme.SleepRem
import com.example.ui.theme.StrainBlue
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.HealthViewModel

@Composable
fun SleepScreen(
    viewModel: HealthViewModel,
    modifier: Modifier = Modifier
) {
    val sleep by viewModel.sleepState.collectAsStateWithLifecycle()
    val strain by viewModel.strainState.collectAsStateWithLifecycle()

    val actualH = sleep.actualSleepMinutes / 60
    val actualM = sleep.actualSleepMinutes % 60
    val neededH = sleep.sleepNeedMinutes / 60
    val neededM = sleep.sleepNeedMinutes % 60

    val deepH = sleep.deepSleepMinutes / 60
    val deepM = sleep.deepSleepMinutes % 60
    val remH = sleep.remSleepMinutes / 60
    val remM = sleep.remSleepMinutes % 60
    val lightH = sleep.lightSleepMinutes / 60
    val lightM = sleep.lightSleepMinutes % 60

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "SLEEP & RESTORATION",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp
                ),
                color = TextSecondary
            )
            Text(
                text = "Sleep Architecture & Coach",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = TextPrimary
            )
        }

        // Hero Sleep Performance
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface, RoundedCornerShape(24.dp))
                    .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SleepPerformanceGauge(
                        performanceScore = sleep.sleepScore,
                        actualHours = "${actualH}h ${actualM}m",
                        neededHours = "${neededH}h ${neededM}m",
                        size = 190.dp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Achieved ${sleep.sleepScore}% of Sleep Need",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = IceBluePrimary
                    )
                    Text(
                        text = "Time in Bed: ${sleep.timeInBedMinutes / 60}h ${sleep.timeInBedMinutes % 60}m • Efficiency: ${sleep.sleepEfficiency}%",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = TextSecondary
                    )
                }
            }
        }

        // Sleep Need Breakdown Card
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
                            text = "SLEEP NEED CALCULATION",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.sp
                            ),
                            color = TextSecondary
                        )
                        Text(
                            text = "Total ${neededH}h ${neededM}m",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            ),
                            color = IceBluePrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Base Need + Strain addition + Sleep debt
                    SleepNeedComponentRow(
                        title = "Baseline Sleep Need",
                        value = "7h 45m",
                        subtitle = "Individual biological foundation",
                        tint = TextPrimary
                    )

                    SleepNeedComponentRow(
                        title = "Day Strain Demand (+${String.format("%.1f", strain.dayStrain)})",
                        value = "+25m",
                        subtitle = "Muscular & cardiovascular repair",
                        tint = IceBluePrimary
                    )

                    SleepNeedComponentRow(
                        title = "Accumulated Sleep Debt",
                        value = "+${sleep.sleepDebtMinutes}m",
                        subtitle = "Past 3-day sleep deficit recovery",
                        tint = SleepAwake
                    )
                }
            }
        }

        // Sleep Stages Breakdown (Hypnogram)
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
                        text = "SLEEP STAGES & HYPNOGRAM",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        ),
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Multi-color segmented stage bar
                    val totalSleepTrack = sleep.deepSleepMinutes + sleep.remSleepMinutes + sleep.lightSleepMinutes + sleep.awakeMinutes
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(DarkBorder)
                    ) {
                        Box(modifier = Modifier.weight(sleep.deepSleepMinutes.toFloat() / totalSleepTrack).height(14.dp).background(SleepDeep))
                        Box(modifier = Modifier.weight(sleep.remSleepMinutes.toFloat() / totalSleepTrack).height(14.dp).background(SleepRem))
                        Box(modifier = Modifier.weight(sleep.lightSleepMinutes.toFloat() / totalSleepTrack).height(14.dp).background(SleepLight))
                        Box(modifier = Modifier.weight(sleep.awakeMinutes.toFloat() / totalSleepTrack).height(14.dp).background(SleepAwake))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stages Legend Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SleepStageStatCard(
                            title = "Deep Sleep",
                            duration = "${deepH}h ${deepM}m",
                            percent = "${(sleep.deepSleepMinutes * 100) / totalSleepTrack}%",
                            color = SleepDeep,
                            note = "Physical repair",
                            modifier = Modifier.weight(1f)
                        )
                        SleepStageStatCard(
                            title = "REM Sleep",
                            duration = "${remH}h ${remM}m",
                            percent = "${(sleep.remSleepMinutes * 100) / totalSleepTrack}%",
                            color = SleepRem,
                            note = "Cognitive memory",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SleepStageStatCard(
                            title = "Light Sleep",
                            duration = "${lightH}h ${lightM}m",
                            percent = "${(sleep.lightSleepMinutes * 100) / totalSleepTrack}%",
                            color = SleepLight,
                            note = "Core rest",
                            modifier = Modifier.weight(1f)
                        )
                        SleepStageStatCard(
                            title = "Awake",
                            duration = "${sleep.awakeMinutes}m",
                            percent = "${(sleep.awakeMinutes * 100) / totalSleepTrack}%",
                            color = SleepAwake,
                            note = "${sleep.disturbanceCount} wakes",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Sleep Coach Recommendation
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
                            imageVector = Icons.Default.Bedtime,
                            contentDescription = null,
                            tint = IceBluePrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Tonight's Sleep Coach Schedule",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Target In Bed", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = TextSecondary)
                            Text(text = "10:30 PM", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 15.sp), color = IceBluePrimary)
                        }
                        Column {
                            Text(text = "Target Wake Up", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = TextSecondary)
                            Text(text = "6:45 AM", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 15.sp), color = TextPrimary)
                        }
                        Column {
                            Text(text = "Sleep Consistency", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = TextSecondary)
                            Text(text = "${sleep.consistencyScore}%", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 15.sp), color = IceBluePrimary)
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
fun SleepNeedComponentRow(
    title: String,
    value: String,
    subtitle: String,
    tint: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = title, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp), color = TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = TextSecondary)
        }
        Text(text = value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp), color = tint)
    }
}

@Composable
fun SleepStageStatCard(
    title: String,
    duration: String,
    percent: String,
    color: Color,
    note: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(DarkSurfaceVariant, RoundedCornerShape(16.dp))
            .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = title, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = TextSecondary)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(text = duration, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp), color = TextPrimary)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "($percent)", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = color)
            }
            Text(text = note, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = TextSecondary)
        }
    }
}

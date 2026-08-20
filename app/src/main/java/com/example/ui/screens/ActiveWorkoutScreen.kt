package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.LiveEcgPulseCard
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.HeartRateRed
import com.example.ui.theme.IceBlueBadge
import com.example.ui.theme.IceBluePrimary
import com.example.ui.theme.IceBlueSoft
import com.example.ui.theme.RecoveryGreen
import com.example.ui.theme.RecoveryRed
import com.example.ui.theme.RecoveryYellow
import com.example.ui.theme.StrainBlue
import com.example.ui.theme.StrainDeepBlue
import com.example.ui.theme.StrainExtremeRed
import com.example.ui.theme.StrainHighOrange
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.HealthViewModel

@Composable
fun ActiveWorkoutScreen(
    viewModel: HealthViewModel,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeWorkout by viewModel.activeWorkout.collectAsStateWithLifecycle()
    val liveWaveform by viewModel.livePpgWaveform.collectAsStateWithLifecycle()

    if (activeWorkout == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = onFinish,
                colors = ButtonDefaults.buttonColors(
                    containerColor = IceBluePrimary,
                    contentColor = DarkBackground
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Return to Dashboard", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }
        return
    }

    val workout = activeWorkout!!

    val zoneColor = when (workout.currentZone) {
        1 -> IceBlueSoft
        2 -> IceBluePrimary
        3 -> RecoveryYellow
        4 -> StrainHighOrange
        else -> StrainExtremeRed
    }

    val zoneName = when (workout.currentZone) {
        1 -> "ZONE 1 • ACTIVE REST"
        2 -> "ZONE 2 • AEROBIC BASE"
        3 -> "ZONE 3 • TEMPO AEROBIC"
        4 -> "ZONE 4 • THRESHOLD"
        else -> "ZONE 5 • ANAEROBIC PEAK"
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse_heart")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val hours = workout.elapsedSeconds / 3600
    val minutes = (workout.elapsedSeconds % 3600) / 60
    val seconds = workout.elapsedSeconds % 60
    val timeFormatted = if (hours > 0) {
        String.format("%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Header
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.cancelWorkout(); onFinish() }) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Cancel", tint = TextSecondary)
                }

                Text(
                    text = workout.title.uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    ),
                    color = TextPrimary
                )

                Box(
                    modifier = Modifier
                        .background(DarkSurfaceVariant, RoundedCornerShape(10.dp))
                        .border(1.dp, zoneColor, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "LIVE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = zoneColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = timeFormatted,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 44.sp,
                    letterSpacing = 1.sp
                ),
                color = TextPrimary
            )

            Text(
                text = zoneName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    fontSize = 11.sp
                ),
                color = zoneColor
            )
        }

        // Center Live Heart Rate Radar
        Box(
            modifier = Modifier.size(230.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .scale(pulseScale)
                    .background(zoneColor.copy(alpha = 0.12f), CircleShape)
            )

            Box(
                modifier = Modifier
                    .size(175.dp)
                    .background(DarkSurface, CircleShape)
                    .border(1.dp, DarkBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Heart",
                        tint = zoneColor,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${workout.currentHeartRate}",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 48.sp
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = "BPM",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = TextSecondary
                    )
                }
            }
        }

        // In-Workout Stats Grid (Strain, Calories, Avg HR, Max HR)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WorkoutStatMetricBox(
                title = "STRAIN",
                value = String.format("%.1f", workout.accumulatedStrain),
                unit = "/ 21.0",
                color = IceBluePrimary,
                modifier = Modifier.weight(1f)
            )

            WorkoutStatMetricBox(
                title = "CALORIES",
                value = "${workout.caloriesBurned}",
                unit = "kcal",
                color = IceBlueSoft,
                modifier = Modifier.weight(1f)
            )

            WorkoutStatMetricBox(
                title = "AVG / MAX",
                value = "${workout.avgHeartRate}",
                unit = "/ ${workout.maxHeartRate}",
                color = HeartRateRed,
                modifier = Modifier.weight(1f)
            )
        }

        // Optical Waveform Mini Card
        LiveEcgPulseCard(
            bpm = workout.currentHeartRate,
            hrvMs = 64,
            stressLevel = 45,
            waveformPoints = liveWaveform,
            modifier = Modifier.fillMaxWidth()
        )

        // Workout Control Actions (Pause / Finish)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { viewModel.pauseResumeWorkout() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkSurfaceVariant,
                    contentColor = TextPrimary
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                    .testTag("workout_pause_button")
            ) {
                Icon(
                    imageVector = if (workout.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = null,
                    tint = TextPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (workout.isPaused) "Resume" else "Pause",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            Button(
                onClick = {
                    viewModel.finishWorkout()
                    onFinish()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = IceBluePrimary,
                    contentColor = DarkBackground
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("workout_finish_button")
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Finish",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
fun WorkoutStatMetricBox(
    title: String,
    value: String,
    unit: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(DarkSurface, RoundedCornerShape(20.dp))
            .border(1.dp, DarkBorder, RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                ),
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = color
                )
                Text(
                    text = " $unit",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

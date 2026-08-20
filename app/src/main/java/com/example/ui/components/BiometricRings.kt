package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.getRecoveryCategory
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.IceBluePrimary
import com.example.ui.theme.IceBlueSoft
import com.example.ui.theme.RecoveryGreen
import com.example.ui.theme.RecoveryRed
import com.example.ui.theme.RecoveryYellow
import com.example.ui.theme.SleepLightLavender
import com.example.ui.theme.SleepPurple
import com.example.ui.theme.StrainBlue
import com.example.ui.theme.StrainDeepBlue
import com.example.ui.theme.StrainExtremeRed
import com.example.ui.theme.StrainHighOrange
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun RecoveryHeroGauge(
    score: Int,
    modifier: Modifier = Modifier,
    size: Dp = 210.dp,
    strokeWidth: Dp = 12.dp
) {
    val category = getRecoveryCategory(score)
    val animatedSweep by animateFloatAsState(
        targetValue = (score / 100f) * 270f,
        animationSpec = tween(durationMillis = 1100),
        label = "recovery_sweep"
    )

    val activeColor = when {
        score >= 67 -> IceBluePrimary
        score >= 34 -> RecoveryYellow
        else -> RecoveryRed
    }

    Box(
        modifier = modifier
            .size(size)
            .background(DarkSurface, CircleShape)
            .border(2.dp, DarkBorder, CircleShape)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            val canvasSize = this.size.width
            val strokePx = strokeWidth.toPx()
            val arcSize = Size(canvasSize - strokePx, canvasSize - strokePx)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)

            // Background Track Arc (270 degrees)
            drawArc(
                color = DarkBorder,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Active Progress Arc
            if (animatedSweep > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to activeColor.copy(alpha = 0.6f),
                        0.75f to activeColor,
                        center = Offset(canvasSize / 2f, canvasSize / 2f)
                    ),
                    startAngle = 135f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "RECOVERY",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                ),
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$score",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-1.5).sp
                    ),
                    color = TextPrimary
                )
                Text(
                    text = "%",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = activeColor,
                    modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .background(DarkSurfaceVariant, RoundedCornerShape(16.dp))
                    .border(1.dp, DarkBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = category.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = activeColor
                )
            }
        }
    }
}

@Composable
fun StrainGauge(
    currentStrain: Float,
    targetMin: Float,
    targetMax: Float,
    modifier: Modifier = Modifier,
    size: Dp = 150.dp,
    strokeWidth: Dp = 10.dp
) {
    val strainRatio = (currentStrain / 21.0f).coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = strainRatio * 270f,
        animationSpec = tween(durationMillis = 1000),
        label = "strain_sweep"
    )

    val strainColor = when {
        currentStrain >= 18f -> StrainExtremeRed
        currentStrain >= 14f -> StrainHighOrange
        else -> IceBluePrimary
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val canvasSize = this.size.width
            val strokePx = strokeWidth.toPx()
            val arcSize = Size(canvasSize - strokePx, canvasSize - strokePx)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)

            // Background Track
            drawArc(
                color = DarkBorder,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Target bracket range highlight
            val targetStartAngle = 135f + (targetMin / 21f * 270f)
            val targetSweep = ((targetMax - targetMin) / 21f * 270f)
            drawArc(
                color = IceBlueSoft.copy(alpha = 0.2f),
                startAngle = targetStartAngle,
                sweepAngle = targetSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx + 4f, cap = StrokeCap.Butt)
            )

            // Active Strain Arc
            drawArc(
                brush = Brush.linearGradient(listOf(IceBlueSoft, strainColor)),
                startAngle = 135f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "DAY STRAIN",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp
                ),
                color = TextSecondary
            )
            Text(
                text = String.format("%.1f", currentStrain),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = TextPrimary
            )
            Text(
                text = "Target ${targetMin.toInt()}-${targetMax.toInt()}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = IceBlueSoft
            )
        }
    }
}

@Composable
fun SleepPerformanceGauge(
    performanceScore: Int,
    actualHours: String,
    neededHours: String,
    modifier: Modifier = Modifier,
    size: Dp = 150.dp,
    strokeWidth: Dp = 10.dp
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (performanceScore / 100f).coerceIn(0f, 1f) * 270f,
        animationSpec = tween(durationMillis = 1000),
        label = "sleep_sweep"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val canvasSize = this.size.width
            val strokePx = strokeWidth.toPx()
            val arcSize = Size(canvasSize - strokePx, canvasSize - strokePx)
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)

            // Track
            drawArc(
                color = DarkBorder,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Sleep Arc
            drawArc(
                brush = Brush.linearGradient(listOf(IceBlueSoft, IceBluePrimary)),
                startAngle = 135f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "SLEEP PERF",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp
                ),
                color = TextSecondary
            )
            Text(
                text = "$performanceScore%",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = TextPrimary
            )
            Text(
                text = "$actualHours / $neededHours",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = IceBluePrimary
            )
        }
    }
}


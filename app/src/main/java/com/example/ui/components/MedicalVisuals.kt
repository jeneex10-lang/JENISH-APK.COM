package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.HospitalBedEntity
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberContainer
import com.example.ui.theme.EmergencyCoral
import com.example.ui.theme.EmergencyCoralContainer
import com.example.ui.theme.HealthyEmerald
import com.example.ui.theme.HealthyEmeraldContainer
import com.example.ui.theme.MedicalCobalt
import com.example.ui.theme.OnCautionAmberContainer
import com.example.ui.theme.OnEmergencyCoralContainer
import com.example.ui.theme.OnHealthyEmeraldContainer
import kotlin.math.exp
import kotlin.math.pow

@Composable
fun LiveEcgWaveformCanvas(
    heartRateBpm: Int,
    waveColor: Color,
    modifier: Modifier = Modifier
) {
    val cycleDurationMs = ((60_000f / heartRateBpm.coerceIn(40, 180)) * 2.5f).toInt().coerceIn(850, 3200)
    val transition = rememberInfiniteTransition(label = "ecg_sweep")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ecg_phase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val baseline = h * 0.56f

        // Subtle oscilloscope grid
        val gridColor = Color.White.copy(alpha = 0.08f)
        val gridStepsX = 12
        val gridStepsY = 4
        for (i in 1 until gridStepsX) {
            val x = w * i / gridStepsX
            drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
        }
        for (j in 1 until gridStepsY) {
            val y = h * j / gridStepsY
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
        }

        // Realistic synthetic P-QRS-T cardiac waveform
        val path = Path()
        val samples = 140
        val cyclesVisible = (heartRateBpm / 38f).coerceIn(1.6f, 4.2f)

        for (i in 0..samples) {
            val nx = i.toFloat() / samples
            val x = nx * w
            val t = ((nx * cyclesVisible + phase) % 1f)
            val ecgVal = ecgPulseSample(t)
            val y = baseline - ecgVal * (h * 0.42f)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        // Outer glow stroke
        drawPath(
            path = path,
            color = waveColor.copy(alpha = 0.28f),
            style = Stroke(width = 9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Sharp trace
        drawPath(
            path = path,
            color = waveColor,
            style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Glowing tracer head
        val headX = w * 0.96f
        val headT = ((0.96f * cyclesVisible + phase) % 1f)
        val headY = baseline - ecgPulseSample(headT) * (h * 0.42f)
        drawCircle(color = waveColor.copy(alpha = 0.35f), radius = 11f, center = Offset(headX, headY))
        drawCircle(color = Color.White, radius = 4.5f, center = Offset(headX, headY))
    }
}

private fun ecgPulseSample(t: Float): Float {
    // Gaussian synthesis for P, Q, R, S, T waves in one normalized cardiac cycle [0, 1)
    fun gauss(center: Float, width: Float, amp: Float): Float {
        val d = (t - center) / width
        return amp * exp(-0.5f * d.pow(2))
    }
    return gauss(0.18f, 0.032f, 0.16f) + // P wave
        gauss(0.30f, 0.012f, -0.18f) +   // Q dip
        gauss(0.33f, 0.014f, 1.00f) +    // R spike
        gauss(0.365f, 0.014f, -0.32f) +  // S dip
        gauss(0.55f, 0.055f, 0.28f)      // T wave
}

@Composable
fun RiskBadge(
    riskLevel: String,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (riskLevel) {
        "CRITICAL" -> EmergencyCoral to Color.White
        "HIGH" -> EmergencyCoralContainer to OnEmergencyCoralContainer
        "MEDIUM" -> CautionAmberContainer to OnCautionAmberContainer
        else -> HealthyEmeraldContainer to OnHealthyEmeraldContainer
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Text(
            text = riskLevel,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun StatusPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun WardOccupancyChart(
    beds: List<HospitalBedEntity>,
    modifier: Modifier = Modifier
) {
    val wards = listOf("Emergency ICU", "Cardiology", "Pediatrics", "General Ward")
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        wards.forEach { ward ->
            val wardBeds = beds.filter { it.wardName == ward }
            val total = wardBeds.size.coerceAtLeast(1)
            val occupied = wardBeds.count { it.status == "OCCUPIED" || it.status == "CRITICAL" }
            val critical = wardBeds.count { it.status == "CRITICAL" }
            val fraction = occupied.toFloat() / total.toFloat()
            val barColor = when {
                critical > 0 -> EmergencyCoral
                fraction >= 0.75f -> CautionAmber
                else -> MedicalCobalt
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ward,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$occupied / $total",
                        style = MaterialTheme.typography.labelLarge,
                        color = barColor
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction.coerceIn(0.06f, 1f))
                            .height(9.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(barColor)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
    }
}

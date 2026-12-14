package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.AppLanguage
import com.example.ui.HospitalUiState
import com.example.ui.LocalizedCopy
import com.example.ui.TriageDraft
import com.example.ui.components.LiveEcgWaveformCanvas
import com.example.ui.components.RiskBadge
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.EmergencyCoral
import com.example.ui.theme.HealthyEmerald
import com.example.ui.theme.MedicalCobalt
import com.example.ui.theme.MintPulse
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TriageLabScreen(
    state: HospitalUiState,
    copy: LocalizedCopy,
    onUpdateDraft: ((TriageDraft) -> TriageDraft) -> Unit,
    onApplyPreset: (String) -> Unit,
    onAdmitToWard: () -> Unit,
    onIssueToken: () -> Unit,
    onSaveOnly: () -> Unit,
    modifier: Modifier = Modifier
) {
    val draft = state.triageDraft
    val assessment = draft.assessment

    val riskAccent = when (assessment.riskLevel) {
        "CRITICAL" -> EmergencyCoral
        "HIGH" -> Color(0xFFEA580C)
        "MEDIUM" -> CautionAmber
        else -> HealthyEmerald
    }

    val waveColor = when (assessment.riskLevel) {
        "CRITICAL" -> Color(0xFFFF6B6B)
        "HIGH" -> Color(0xFFFFB74D)
        "MEDIUM" -> Color(0xFFFDE047)
        else -> Color(0xFF4ADE80)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = copy.triageTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = copy.triageSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Judge Demo Quick Presets
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetChipButton(
                    label = copy.presetHealthy,
                    dotColor = HealthyEmerald,
                    onClick = { onApplyPreset("HEALTHY") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("preset_healthy_btn")
                )
                PresetChipButton(
                    label = copy.presetFever,
                    dotColor = CautionAmber,
                    onClick = { onApplyPreset("FEVER") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("preset_fever_btn")
                )
                PresetChipButton(
                    label = copy.presetCritical,
                    dotColor = EmergencyCoral,
                    onClick = { onApplyPreset("CRITICAL") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("preset_critical_btn")
                )
            }
        }

        // Live Clinical Oscilloscope & ECG Monitor
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF061B20)),
                border = BorderStroke(1.dp, waveColor.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = waveColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = copy.liveEcgLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFB5E3E6)
                            )
                        }
                        RiskBadge(riskLevel = assessment.riskLevel)
                    }

                    LiveEcgWaveformCanvas(
                        heartRateBpm = draft.heartRate,
                        waveColor = waveColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(106.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF031115))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MonitorMetric("BPM", "${draft.heartRate}", waveColor)
                        MonitorMetric("SpO2", "${draft.spo2}%", Color(0xFF38BDF8))
                        MonitorMetric("BP", "${draft.systolicBp}", Color(0xFFC084FC))
                        MonitorMetric("TEMP", String.format(Locale.US, "%.1f°C", draft.temperatureC), Color(0xFFFBBF24))
                    }
                }
            }
        }

        // Computed NEWS2 Score & Clinical Routing Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, riskAccent.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("news2_result_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = copy.news2ScoreTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${copy.recommendedWardLabel}: ${assessment.recommendedWard}",
                                style = MaterialTheme.typography.labelLarge,
                                color = riskAccent
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(riskAccent, riskAccent.copy(alpha = 0.78f))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${assessment.totalScore}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                        }
                    }

                    Text(
                        text = if (state.language == AppLanguage.GU) assessment.responseGu else assessment.responseEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Point breakdown pills
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ScoreBreakdownChip("RR", assessment.respScore)
                        ScoreBreakdownChip("SpO2", assessment.spo2Score)
                        ScoreBreakdownChip("BP", assessment.bpScore)
                        ScoreBreakdownChip("HR", assessment.pulseScore)
                        ScoreBreakdownChip("Temp", assessment.tempScore)
                        ScoreBreakdownChip("ACVPU", assessment.consciousnessScore)
                    }

                    // Primary clinical actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onAdmitToWard,
                            colors = ButtonDefaults.buttonColors(containerColor = riskAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("triage_admit_button")
                        ) {
                            Icon(Icons.Filled.Hotel, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(copy.admitToWardBtn, maxLines = 1)
                        }

                        FilledTonalButton(
                            onClick = onIssueToken,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("triage_issue_token_button")
                        ) {
                            Icon(Icons.Filled.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(copy.issueTokenBtn, maxLines = 1)
                        }
                    }

                    OutlinedButton(
                        onClick = onSaveOnly,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("triage_save_vitals_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(copy.saveOnlyBtn)
                    }
                }
            }
        }

        // Patient & Interactive Vitals Sliders Form
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = draft.patientName,
                            onValueChange = { v -> onUpdateDraft { it.copy(patientName = v) } },
                            label = { Text(copy.patientNameLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.7f)
                                .testTag("triage_patient_name_input")
                        )
                        OutlinedTextField(
                            value = draft.ageText,
                            onValueChange = { v ->
                                val filtered = v.filter { it.isDigit() }.take(3)
                                onUpdateDraft { it.copy(ageText = filtered) }
                            },
                            label = { Text(copy.ageLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("triage_patient_age_input")
                        )
                    }

                    VitalSliderRow(
                        label = copy.heartRateLabel,
                        valueText = "${draft.heartRate} BPM",
                        value = draft.heartRate.toFloat(),
                        range = 35f..160f,
                        accent = EmergencyCoral,
                        onValueChange = { v -> onUpdateDraft { it.copy(heartRate = v.roundToInt()) } }
                    )

                    VitalSliderRow(
                        label = copy.spo2Label,
                        valueText = "${draft.spo2}%",
                        value = draft.spo2.toFloat(),
                        range = 80f..100f,
                        accent = MedicalCobalt,
                        onValueChange = { v -> onUpdateDraft { it.copy(spo2 = v.roundToInt()) } }
                    )

                    VitalSliderRow(
                        label = copy.tempLabel,
                        valueText = String.format(Locale.US, "%.1f °C", draft.temperatureC),
                        value = draft.temperatureC,
                        range = 34.5f..41.0f,
                        accent = CautionAmber,
                        onValueChange = { v ->
                            val rounded = (v * 10f).roundToInt() / 10f
                            onUpdateDraft { it.copy(temperatureC = rounded) }
                        }
                    )

                    VitalSliderRow(
                        label = copy.bpLabel,
                        valueText = "${draft.systolicBp} mmHg",
                        value = draft.systolicBp.toFloat(),
                        range = 75f..225f,
                        accent = MintPulse,
                        onValueChange = { v -> onUpdateDraft { it.copy(systolicBp = v.roundToInt()) } }
                    )

                    VitalSliderRow(
                        label = copy.respLabel,
                        valueText = "${draft.respRate} /min",
                        value = draft.respRate.toFloat(),
                        range = 6f..34f,
                        accent = HealthyEmerald,
                        onValueChange = { v -> onUpdateDraft { it.copy(respRate = v.roundToInt()) } }
                    )

                    Text(
                        text = copy.consciousnessLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("ALERT", "CONFUSION", "VOICE", "PAIN", "UNRESPONSIVE").forEach { level ->
                            FilterChip(
                                selected = draft.consciousness == level,
                                onClick = { onUpdateDraft { it.copy(consciousness = level) } },
                                label = { Text(level) },
                                modifier = Modifier.testTag("consciousness_${level.lowercase()}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetChipButton(
    label: String,
    dotColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MonitorMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF93C5C9)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun ScoreBreakdownChip(label: String, points: Int) {
    val bg = when (points) {
        3 -> EmergencyCoral.copy(alpha = 0.16f)
        2 -> CautionAmber.copy(alpha = 0.18f)
        1 -> MedicalCobalt.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = when (points) {
        3 -> EmergencyCoral
        2 -> CautionAmber
        1 -> MedicalCobalt
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = "$label: +$points",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun VitalSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                color = accent
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent
            )
        )
    }
}

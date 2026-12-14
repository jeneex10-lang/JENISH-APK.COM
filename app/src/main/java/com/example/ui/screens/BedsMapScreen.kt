package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HospitalBedEntity
import com.example.ui.HospitalUiState
import com.example.ui.LocalizedCopy
import com.example.ui.components.StatusPill
import com.example.ui.components.WardOccupancyChart
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberContainer
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.EmergencyCoral
import com.example.ui.theme.EmergencyCoralContainer
import com.example.ui.theme.HealthyEmerald
import com.example.ui.theme.HealthyEmeraldContainer
import com.example.ui.theme.MedicalCobalt
import com.example.ui.theme.OnCautionAmberContainer
import com.example.ui.theme.OnCobaltContainer
import com.example.ui.theme.OnEmergencyCoralContainer
import com.example.ui.theme.OnHealthyEmeraldContainer
import kotlin.math.roundToInt

@Composable
fun BedsMapScreen(
    state: HospitalUiState,
    copy: LocalizedCopy,
    onSelectWard: (String) -> Unit,
    onAdmitPatient: (HospitalBedEntity, String, Int, String, Int) -> Unit,
    onDischargeBed: (HospitalBedEntity) -> Unit,
    onMarkBedReady: (HospitalBedEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeBed by remember { mutableStateOf<HospitalBedEntity?>(null) }

    val wards = listOf("ALL", "Emergency ICU", "Cardiology", "Pediatrics", "General Ward")
    val filteredBeds = remember(state.beds, state.selectedWardFilter) {
        if (state.selectedWardFilter == "ALL") state.beds
        else state.beds.filter { it.wardName == state.selectedWardFilter }
    }
    val bedRows = remember(filteredBeds) { filteredBeds.chunked(2) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = copy.bedsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = copy.bedsSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Ward Capacity Summary Chart
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = copy.wardOccupancyTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    WardOccupancyChart(beds = state.beds)
                }
            }
        }

        // Ward Filter Pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(wards) { ward ->
                    FilterChip(
                        selected = state.selectedWardFilter == ward,
                        onClick = { onSelectWard(ward) },
                        label = { Text(if (ward == "ALL") copy.allWards else ward) },
                        modifier = Modifier.testTag("ward_filter_${ward.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }

        // 2-Column Smart Bed Floor Map
        items(bedRows) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { bed ->
                    BedTileCard(
                        bed = bed,
                        copy = copy,
                        onClick = { activeBed = bed },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bed_tile_${bed.bedCode.lowercase()}")
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }

    // Bed Detail / Admit / Sanitize Dialog
    activeBed?.let { bed ->
        BedActionDialog(
            bed = bed,
            copy = copy,
            onDismiss = { activeBed = null },
            onAdmit = { name, age, condition, score ->
                onAdmitPatient(bed, name, age, condition, score)
                activeBed = null
            },
            onDischarge = {
                onDischargeBed(bed)
                activeBed = null
            },
            onMarkReady = {
                onMarkBedReady(bed)
                activeBed = null
            }
        )
    }
}

@Composable
private fun BedTileCard(
    bed: HospitalBedEntity,
    copy: LocalizedCopy,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (accent, pillBg, pillFg, statusLabel) = when (bed.status) {
        "CRITICAL" -> Quad(EmergencyCoral, EmergencyCoralContainer, OnEmergencyCoralContainer, copy.statusCritical)
        "OCCUPIED" -> Quad(MedicalCobalt, CobaltContainer, OnCobaltContainer, copy.statusOccupied)
        "SANITIZING" -> Quad(CautionAmber, CautionAmberContainer, OnCautionAmberContainer, copy.statusSanitizing)
        else -> Quad(HealthyEmerald, HealthyEmeraldContainer, OnHealthyEmeraldContainer, copy.statusAvailable)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.3.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = bed.bedCode,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = if (bed.status == "SANITIZING") Icons.Filled.CleaningServices else Icons.Filled.Hotel,
                    contentDescription = stringResource(R.string.cd_bed_tile),
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = bed.wardName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            StatusPill(
                label = statusLabel,
                containerColor = pillBg,
                contentColor = pillFg
            )

            if (bed.status == "OCCUPIED" || bed.status == "CRITICAL") {
                Text(
                    text = "${bed.patientName} (${bed.patientAge}y)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "NEWS2: ${bed.news2Score}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    if (bed.oxygenFlowLpm > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Air,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = " ${bed.oxygenFlowLpm}L/m",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = if (bed.status == "AVAILABLE") "Tap to admit patient" else "UV-C cycle active",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private data class Quad(val a: Color, val b: Color, val c: Color, val d: String)

@Composable
private fun BedActionDialog(
    bed: HospitalBedEntity,
    copy: LocalizedCopy,
    onDismiss: () -> Unit,
    onAdmit: (String, Int, String, Int) -> Unit,
    onDischarge: () -> Unit,
    onMarkReady: () -> Unit
) {
    var patientName by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("45") }
    var condition by remember { mutableStateOf("") }
    var scoreSlider by remember { mutableFloatStateOf(if (bed.wardName == "Emergency ICU") 7f else 3f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${bed.bedCode} • ${bed.wardName}",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            when (bed.status) {
                "AVAILABLE" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(copy.admitPatientTitle, style = MaterialTheme.typography.bodyMedium)
                        OutlinedTextField(
                            value = patientName,
                            onValueChange = { patientName = it },
                            label = { Text(copy.patientNameLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bed_admit_name_input")
                        )
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it.filter(Char::isDigit).take(3) },
                            label = { Text(copy.ageLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = condition,
                            onValueChange = { condition = it },
                            label = { Text("Diagnosis / Symptoms") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Initial NEWS2 Score: ${scoreSlider.roundToInt()}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = scoreSlider,
                            onValueChange = { scoreSlider = it },
                            valueRange = 0f..14f
                        )
                    }
                }
                "SANITIZING" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Automated UV-C disinfection and linen sterilization in progress. Mark ready once verified by nursing staff.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "${bed.patientName} (${bed.patientAge} yrs)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = bed.conditionSummary.ifBlank { "Under clinical observation" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "NEWS2 Score: ${bed.news2Score}   •   O2 Flow: ${bed.oxygenFlowLpm} L/min",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        },
        confirmButton = {
            when (bed.status) {
                "AVAILABLE" -> {
                    Button(
                        onClick = {
                            val name = patientName.ifBlank { "Admitted Patient" }
                            val age = ageText.toIntOrNull()?.coerceIn(1, 120) ?: 40
                            val cond = condition.ifBlank { "Clinical Observation" }
                            onAdmit(name, age, cond, scoreSlider.roundToInt())
                        },
                        modifier = Modifier.testTag("confirm_bed_admit_button")
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(copy.admitPatientTitle)
                    }
                }
                "SANITIZING" -> {
                    Button(
                        onClick = onMarkReady,
                        colors = ButtonDefaults.buttonColors(containerColor = HealthyEmerald),
                        modifier = Modifier.testTag("confirm_bed_ready_button")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(copy.markReadyBtn)
                    }
                }
                else -> {
                    Button(
                        onClick = onDischarge,
                        colors = ButtonDefaults.buttonColors(containerColor = CautionAmber),
                        modifier = Modifier.testTag("confirm_bed_discharge_button")
                    ) {
                        Text(copy.dischargeBtn)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

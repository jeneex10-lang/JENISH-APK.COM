package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BloodUnitEntity
import com.example.domain.ClinicalScienceEngine
import com.example.domain.FirstAidProtocol
import com.example.ui.AppLanguage
import com.example.ui.HospitalUiState
import com.example.ui.LocalizedCopy
import com.example.ui.components.StatusPill
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.EmergencyCoral
import com.example.ui.theme.EmergencyCoralContainer
import com.example.ui.theme.HealthyEmerald
import com.example.ui.theme.HealthyEmeraldContainer
import com.example.ui.theme.MedicalCobalt
import com.example.ui.theme.MintPulse
import com.example.ui.theme.OnEmergencyCoralContainer
import com.example.ui.theme.OnHealthyEmeraldContainer
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun LifeBankScreen(
    state: HospitalUiState,
    copy: LocalizedCopy,
    onSelectBloodGroup: (String) -> Unit,
    onAdjustBloodStock: (BloodUnitEntity, Int) -> Unit,
    onRefillOxygen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val compatibleDonors = remember(state.selectedRecipientBloodGroup) {
        ClinicalScienceEngine.compatibleDonorsFor(state.selectedRecipientBloodGroup)
    }
    val bloodRows = remember(state.bloodInventory) { state.bloodInventory.chunked(2) }
    var expandedProtocolId by remember { mutableStateOf<String?>("cpr") }
    var isCprRunning by remember { mutableStateOf(false) }
    var cprBeatCount by remember { mutableIntStateOf(0) }
    var cprPulseUp by remember { mutableStateOf(false) }

    // Scientifically timed 110 BPM CPR compression rhythm (545 ms per beat)
    LaunchedEffect(isCprRunning) {
        if (!isCprRunning) {
            cprPulseUp = false
            return@LaunchedEffect
        }
        while (isCprRunning) {
            cprPulseUp = true
            cprBeatCount += 1
            delay(220)
            cprPulseUp = false
            delay(325)
        }
    }

    val pulseScale by animateFloatAsState(
        targetValue = if (cprPulseUp) 1.18f else 0.96f,
        animationSpec = tween(durationMillis = 160),
        label = "cpr_pulse_scale"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = copy.lifeBankTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = copy.lifeBankSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Central Liquid Oxygen Autonomy Monitor Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, MintPulse.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("oxygen_monitor_card")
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MintPulse.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Air, contentDescription = null, tint = MintPulse)
                            }
                            Column {
                                Text(
                                    text = copy.oxygenMonitorTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${state.oxygenReserveLiters} L available • ${state.activeOxygenFlowLpm} L/min ICU flow",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = String.format(Locale.US, "%.1f hrs", state.oxygenHoursRemaining),
                            style = MaterialTheme.typography.titleLarge,
                            color = MintPulse
                        )
                    }

                    LinearProgressIndicator(
                        progress = { state.oxygenTankPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = MintPulse,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = copy.oxygenFormulaLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onRefillOxygen,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("refill_oxygen_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("100%")
                        }
                    }
                }
            }
        }

        // Blood Bank & Interactive Compatibility Matrix
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Bloodtype, contentDescription = null, tint = EmergencyCoral)
                    Text(
                        text = copy.bloodBankTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = copy.bloodMatrixTip,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Surface(
                color = HealthyEmeraldContainer.copy(alpha = 0.75f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${copy.compatibleDonorsLabel} (${state.selectedRecipientBloodGroup}):",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnHealthyEmeraldContainer
                    )
                    Text(
                        text = compatibleDonors.joinToString("  •  "),
                        style = MaterialTheme.typography.titleMedium,
                        color = OnHealthyEmeraldContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        items(bloodRows) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { unit ->
                    val isSelected = unit.bloodGroup == state.selectedRecipientBloodGroup
                    val isCompatible = unit.bloodGroup in compatibleDonors
                    val isLow = unit.unitsAvailable < unit.minThreshold

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            width = if (isSelected || isCompatible) 1.8.dp else 1.dp,
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                isCompatible -> HealthyEmerald
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectBloodGroup(unit.bloodGroup) }
                            .testTag("blood_card_${unit.bloodGroup.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = unit.bloodGroup,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = EmergencyCoral,
                                    fontWeight = FontWeight.Bold
                                )
                                when {
                                    isLow -> StatusPill("LOW", EmergencyCoralContainer, OnEmergencyCoralContainer)
                                    isCompatible -> StatusPill("SAFE", HealthyEmeraldContainer, OnHealthyEmeraldContainer)
                                    else -> Unit
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilledTonalIconButton(
                                    onClick = { onAdjustBloodStock(unit, -1) },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .testTag("blood_minus_${unit.bloodGroup.lowercase()}")
                                ) {
                                    Icon(
                                        Icons.Filled.Remove,
                                        contentDescription = stringResource(R.string.cd_decrease_stock),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${unit.unitsAvailable}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "units",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                FilledTonalIconButton(
                                    onClick = { onAdjustBloodStock(unit, +1) },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .testTag("blood_plus_${unit.bloodGroup.lowercase()}")
                                ) {
                                    Icon(
                                        Icons.Filled.Add,
                                        contentDescription = stringResource(R.string.cd_increase_stock),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        // First-Aid & CPR Science Protocols
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                Icon(Icons.Filled.HealthAndSafety, contentDescription = null, tint = MedicalCobalt)
                Text(
                    text = copy.firstAidTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        items(ClinicalScienceEngine.firstAidProtocols, key = { it.id }) { protocol ->
            FirstAidProtocolCard(
                protocol = protocol,
                language = state.language,
                copy = copy,
                isExpanded = expandedProtocolId == protocol.id,
                onToggleExpand = {
                    expandedProtocolId = if (expandedProtocolId == protocol.id) null else protocol.id
                },
                isCprRunning = isCprRunning,
                cprBeatCount = cprBeatCount,
                pulseScale = pulseScale,
                onToggleCpr = {
                    if (!isCprRunning) cprBeatCount = 0
                    isCprRunning = !isCprRunning
                }
            )
        }
    }
}

@Composable
private fun FirstAidProtocolCard(
    protocol: FirstAidProtocol,
    language: AppLanguage,
    copy: LocalizedCopy,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    isCprRunning: Boolean,
    cprBeatCount: Int,
    pulseScale: Float,
    onToggleCpr: () -> Unit
) {
    val title = if (language == AppLanguage.GU) protocol.titleGu else protocol.titleEn
    val summary = if (language == AppLanguage.GU) protocol.summaryGu else protocol.summaryEn
    val steps = if (language == AppLanguage.GU) protocol.stepsGu else protocol.stepsEn
    val goldenWindow = if (language == AppLanguage.GU) protocol.goldenWindowGu else protocol.goldenWindowEn

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (protocol.isCpr) EmergencyCoral.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand)
            .testTag("first_aid_card_${protocol.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = goldenWindow,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (protocol.isCpr) EmergencyCoral else CautionAmber,
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    if (protocol.isCpr) {
                        Surface(
                            color = EmergencyCoralContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .scale(pulseScale)
                                        .clip(CircleShape)
                                        .background(if (isCprRunning) EmergencyCoral else EmergencyCoral.copy(alpha = 0.65f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Favorite,
                                        contentDescription = stringResource(R.string.cd_cpr_metronome),
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isCprRunning) "PUSH! Count: $cprBeatCount" else "110 BPM CPR Guide",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = OnEmergencyCoralContainer
                                    )
                                    Text(
                                        text = "AHA Standard: 100-120/min",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnEmergencyCoralContainer.copy(alpha = 0.85f)
                                    )
                                }
                                Button(
                                    onClick = onToggleCpr,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyCoral),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("cpr_metronome_button")
                                ) {
                                    Text(if (isCprRunning) copy.stopCprGuide else copy.startCprGuide)
                                }
                            }
                        }
                    }

                    steps.forEachIndexed { i, step ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${i + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

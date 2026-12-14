package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.outlined.Bloodtype
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.screens.BedsMapScreen
import com.example.ui.screens.CommandDashboardScreen
import com.example.ui.screens.LifeBankScreen
import com.example.ui.screens.OpdQueueScreen
import com.example.ui.screens.TriageLabScreen
import com.example.ui.theme.ArogyaPulseTheme

private data class NavItemSpec(
    val tab: HospitalTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArogyaPulseApp(
    viewModel: HospitalViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val copy = remember(state.language) { copyFor(state.language) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.feedbackBanner) {
        val message = state.feedbackBanner
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearFeedback()
        }
    }

    BackHandler(enabled = state.activeTab != HospitalTab.COMMAND) {
        viewModel.selectTab(HospitalTab.COMMAND)
    }

    val navItems = remember(copy) {
        listOf(
            NavItemSpec(HospitalTab.COMMAND, copy.navCommand, Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_command"),
            NavItemSpec(HospitalTab.TRIAGE, copy.navTriage, Icons.Filled.MonitorHeart, Icons.Outlined.MonitorHeart, "nav_triage"),
            NavItemSpec(HospitalTab.BEDS, copy.navBeds, Icons.Filled.Hotel, Icons.Outlined.Hotel, "nav_beds"),
            NavItemSpec(HospitalTab.OPD, copy.navOpd, Icons.Filled.ConfirmationNumber, Icons.Outlined.ConfirmationNumber, "nav_opd"),
            NavItemSpec(HospitalTab.LIFEBANK, copy.navLifeBank, Icons.Filled.Bloodtype, Icons.Outlined.Bloodtype, "nav_lifebank")
        )
    }

    ArogyaPulseTheme(darkTheme = state.isDarkTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 640.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalHospital,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = copy.appTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = copy.appSubtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        actions = {
                            // Bilingual EN / ગુજરાતી Toggle Pill
                            Surface(
                                onClick = viewModel::toggleLanguage,
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .testTag("language_toggle_button")
                            ) {
                                Text(
                                    text = if (state.language == AppLanguage.EN) "ગુજરાતી" else "English",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }

                            IconButton(
                                onClick = viewModel::toggleDarkTheme,
                                modifier = Modifier.testTag("theme_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (state.isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = stringResource(R.string.cd_toggle_language)
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            navItems.forEach { item ->
                                val selected = state.activeTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            navItems.forEach { item ->
                                val selected = state.activeTab == item.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label, maxLines = 1) },
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxSize()
                        ) {
                            when (state.activeTab) {
                                HospitalTab.COMMAND -> CommandDashboardScreen(
                                    state = state,
                                    copy = copy,
                                    onNavigateTab = viewModel::selectTab,
                                    onToggleCodeBlue = viewModel::toggleCodeBlue
                                )
                                HospitalTab.TRIAGE -> TriageLabScreen(
                                    state = state,
                                    copy = copy,
                                    onUpdateDraft = viewModel::updateTriageDraft,
                                    onApplyPreset = viewModel::applyTriagePreset,
                                    onAdmitToWard = viewModel::admitFromTriage,
                                    onIssueToken = viewModel::issueTokenFromTriage,
                                    onSaveOnly = viewModel::saveTriageOnly
                                )
                                HospitalTab.BEDS -> BedsMapScreen(
                                    state = state,
                                    copy = copy,
                                    onSelectWard = viewModel::selectWardFilter,
                                    onAdmitPatient = viewModel::admitPatientToSpecificBed,
                                    onDischargeBed = viewModel::dischargeBed,
                                    onMarkBedReady = viewModel::markBedReady
                                )
                                HospitalTab.OPD -> OpdQueueScreen(
                                    state = state,
                                    copy = copy,
                                    onCallNext = viewModel::callNextOpdPatient,
                                    onCompleteToken = viewModel::completeOpdToken,
                                    onRegisterToken = viewModel::registerOpdToken
                                )
                                HospitalTab.LIFEBANK -> LifeBankScreen(
                                    state = state,
                                    copy = copy,
                                    onSelectBloodGroup = viewModel::selectRecipientBloodGroup,
                                    onAdjustBloodStock = viewModel::adjustBloodStock,
                                    onRefillOxygen = viewModel::refillOxygenTank
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

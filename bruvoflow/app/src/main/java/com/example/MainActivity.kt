package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.RoleMode
import com.example.ui.components.BruvoBottomNavBar
import com.example.ui.components.BruvoTopAppBar
import com.example.ui.components.NotificationDrawerModal
import com.example.ui.components.SimulationToolbar
import com.example.ui.screens.AiHealthAssistantScreen
import com.example.ui.screens.ClinicTerminalScreen
import com.example.ui.screens.MedicineTrackerScreen
import com.example.ui.screens.PatientDashboardScreen
import com.example.ui.theme.BruvoFlowTheme
import com.example.ui.theme.BruvoVoidBg
import com.example.viewmodel.AppNavTab
import com.example.viewmodel.BruvoFlowViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BruvoFlowTheme {
                BruvoFlowApp()
            }
        }
    }
}

@Composable
fun BruvoFlowApp(
    viewModel: BruvoFlowViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by remember { mutableStateOf(AppNavTab.QUEUE) }

    // When role is toggled from top bar, sync navigation tab accordingly
    val onRoleToggle: (RoleMode) -> Unit = { newRole ->
        viewModel.onSwitchRole(newRole)
        if (newRole == RoleMode.CLINIC_TERMINAL) {
            currentTab = AppNavTab.TERMINAL
        } else if (currentTab == AppNavTab.TERMINAL) {
            currentTab = AppNavTab.QUEUE
        }
    }

    val onTabSelect: (AppNavTab) -> Unit = { tab ->
        currentTab = tab
        if (tab == AppNavTab.TERMINAL && state.currentRole != RoleMode.CLINIC_TERMINAL) {
            viewModel.onSwitchRole(RoleMode.CLINIC_TERMINAL)
        } else if (tab != AppNavTab.TERMINAL && state.currentRole == RoleMode.CLINIC_TERMINAL) {
            viewModel.onSwitchRole(RoleMode.PATIENT)
        }
    }

    BackHandler(enabled = currentTab != AppNavTab.QUEUE) {
        currentTab = AppNavTab.QUEUE
        if (state.currentRole != RoleMode.PATIENT) {
            viewModel.onSwitchRole(RoleMode.PATIENT)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BruvoVoidBg,
        topBar = {
            Column {
                BruvoTopAppBar(
                    currentRole = state.currentRole,
                    unreadNotificationCount = state.notifications.count { !it.isRead },
                    isSimulationOpen = state.isSimulationBarExpanded,
                    onRoleToggle = onRoleToggle,
                    onOpenNotifications = { viewModel.onToggleNotificationDrawer(true) },
                    onToggleSimulation = { viewModel.onToggleSimulationBar() }
                )

                SimulationToolbar(
                    isExpanded = state.isSimulationBarExpanded,
                    onAdvanceToken = { viewModel.onAdvanceToken() },
                    onBroadcastDelay = { viewModel.onBroadcastDelay(10) },
                    onTriggerTurnAlert = { viewModel.onTriggerTurnAlert() },
                    onTriggerRefillAlert = { viewModel.onTriggerRefillAlert() }
                )
            }
        },
        bottomBar = {
            BruvoBottomNavBar(
                currentTab = currentTab,
                onTabSelected = onTabSelect
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BruvoVoidBg)
                .padding(innerPadding)
        ) {
            Crossfade(targetState = currentTab, label = "screen_crossfade") { tab ->
                when (tab) {
                    AppNavTab.QUEUE -> {
                        PatientDashboardScreen(
                            state = state,
                            onNavigateToAssistant = { currentTab = AppNavTab.ASSISTANT },
                            onNavigateToMedicines = { currentTab = AppNavTab.MEDICINES },
                            onNavigateToTerminal = { onTabSelect(AppNavTab.TERMINAL) }
                        )
                    }
                    AppNavTab.MEDICINES -> {
                        MedicineTrackerScreen(
                            state = state,
                            onMarkTaken = { id, taken -> viewModel.onMarkMedicineTaken(id, taken) },
                            onBookFollowUp = { medName -> viewModel.onBookFollowUpToken(medName) }
                        )
                    }
                    AppNavTab.ASSISTANT -> {
                        AiHealthAssistantScreen(
                            state = state,
                            onSendMessage = { query -> viewModel.onAskAi(query) }
                        )
                    }
                    AppNavTab.TERMINAL -> {
                        ClinicTerminalScreen(
                            state = state,
                            onCallNext = { viewModel.onAdvanceToken() },
                            onCallPatient = { token -> viewModel.onCallPatient(token) },
                            onCompleteVisit = { token -> viewModel.onCompleteVisit(token) },
                            onBroadcastDelay = { mins -> viewModel.onBroadcastDelay(mins) },
                            onAddWalkIn = { name, demo, complaint ->
                                viewModel.onAddWalkIn(name, demo, complaint)
                            }
                        )
                    }
                }
            }

            // Centralized Notification Drawer / Slide-in Sheet
            NotificationDrawerModal(
                isOpen = state.isNotificationDrawerOpen,
                notifications = state.notifications,
                onClose = { viewModel.onToggleNotificationDrawer(false) },
                onMarkRead = { id -> viewModel.onMarkNotificationRead(id) },
                onMarkAllRead = { viewModel.onMarkAllNotificationsRead() }
            )
        }
    }
}

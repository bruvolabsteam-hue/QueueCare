package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.NotificationItem
import com.example.model.RoleMode
import com.example.repository.BruvoFlowRepository
import com.example.repository.BruvoFlowRepositoryImpl
import com.example.repository.BruvoFlowState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppNavTab {
    QUEUE,
    MEDICINES,
    ASSISTANT,
    TERMINAL
}

class BruvoFlowViewModel(
    private val repository: BruvoFlowRepository = BruvoFlowRepositoryImpl()
) : ViewModel() {

    val uiState: StateFlow<BruvoFlowState> = repository.state.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BruvoFlowState()
    )

    fun onSwitchRole(role: RoleMode) {
        repository.switchRole(role)
    }

    fun onToggleNotificationDrawer(open: Boolean) {
        repository.toggleNotificationDrawer(open)
    }

    fun onToggleSimulationBar() {
        repository.toggleSimulationBar()
    }

    fun onAdvanceToken() {
        repository.advanceToken()
    }

    fun onCallPatient(tokenNumber: Int) {
        repository.callPatient(tokenNumber)
    }

    fun onCompleteVisit(tokenNumber: Int) {
        repository.completeVisit(tokenNumber)
    }

    fun onBroadcastDelay(minutes: Int) {
        repository.broadcastDelay(minutes)
    }

    fun onAddWalkIn(name: String, ageGender: String, complaint: String) {
        repository.addWalkInToken(name, ageGender, complaint)
    }

    fun onMarkMedicineTaken(id: String, taken: Boolean) {
        repository.markMedicineTaken(id, taken)
    }

    fun onBookFollowUpToken(medicineName: String) {
        repository.bookFollowUpToken(medicineName)
    }

    fun onMarkNotificationRead(id: String) {
        repository.markNotificationRead(id)
    }

    fun onMarkAllNotificationsRead() {
        repository.markAllNotificationsRead()
    }

    fun onSendNotification(notification: NotificationItem) {
        repository.sendNotification(notification)
    }

    fun onAskAi(question: String) {
        repository.askAiAssistant(question)
    }

    fun onTriggerTurnAlert() {
        repository.triggerTurnAlert()
    }

    fun onTriggerRefillAlert() {
        repository.triggerRefillAlert()
    }
}

package com.example.model

enum class RoleMode {
    PATIENT,
    CLINIC_TERMINAL
}

enum class QueueStatus {
    WAITING,
    ARRIVING,
    IN_LOUNGE,
    IN_CONSULTATION,
    COMPLETED
}

data class QueuePatient(
    val tokenNumber: Int,
    val name: String,
    val demographics: String,
    val phone: String,
    val chiefComplaint: String,
    val doctor: String,
    val cabin: String,
    val scheduledTime: String,
    val status: QueueStatus,
    val vitals: String,
    val waitTimeMinutes: Int,
    val aiNote: String? = null,
    val isCurrentUser: Boolean = false
)

enum class TimingPhase {
    MORNING,
    AFTERNOON,
    NIGHT
}

data class MedicineItem(
    val id: String,
    val name: String,
    val dosage: String,
    val timing: TimingPhase,
    val timingLabel: String,
    val instructions: String,
    val daysRemaining: Int,
    val pillsLeft: Int,
    val isTakenToday: Boolean,
    val isLowStock: Boolean
)

enum class NotificationCategory {
    QUEUE,
    MEDICINE,
    DELAY,
    AI_SYSTEM
}

data class NotificationItem(
    val id: String,
    val title: String,
    val description: String,
    val timestamp: String,
    val category: NotificationCategory,
    val isRead: Boolean = false
)

enum class CallStatus {
    CONFIRMED,
    FULFILLED,
    ESCALATED
}

data class AiCallActivity(
    val id: String,
    val callerNumber: String,
    val intent: String,
    val summary: String,
    val timestamp: String,
    val duration: String,
    val status: CallStatus,
    val assignedToken: Int? = null,
    val priority: String? = null
)

enum class MessageSender {
    USER,
    AI
}

data class ChatMessage(
    val id: String,
    val sender: MessageSender,
    val text: String,
    val timestamp: String,
    val bulletPoints: List<String> = emptyList(),
    val disclaimer: String? = null
)

data class BloodSugarRecord(
    val month: String,
    val value: Int,
    val status: String,
    val isOptimal: Boolean
)

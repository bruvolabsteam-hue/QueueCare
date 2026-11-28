package com.example.repository

import com.example.model.AiCallActivity
import com.example.model.BloodSugarRecord
import com.example.model.CallStatus
import com.example.model.ChatMessage
import com.example.model.MedicineItem
import com.example.model.MessageSender
import com.example.model.NotificationCategory
import com.example.model.NotificationItem
import com.example.model.QueuePatient
import com.example.model.QueueStatus
import com.example.model.RoleMode
import com.example.model.TimingPhase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class BruvoFlowState(
    val currentRole: RoleMode = RoleMode.PATIENT,
    val userToken: Int = 14,
    val currentServingToken: Int = 11,
    val currentServingPatient: QueuePatient? = null,
    val queueList: List<QueuePatient> = emptyList(),
    val completedPatients: List<QueuePatient> = emptyList(),
    val doctorName: String = "Dr. K. Sharma",
    val cabinName: String = "Cabin 3",
    val estimatedWaitMinutes: Int = 18,
    val doctorDelayMinutes: Int = 0,
    val isTurnAlertActive: Boolean = false,
    val medicines: List<MedicineItem> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val callActivities: List<AiCallActivity> = emptyList(),
    val bloodSugarTrends: List<BloodSugarRecord> = emptyList(),
    val chatMessages: List<ChatMessage> = emptyList(),
    val isNotificationDrawerOpen: Boolean = false,
    val isSimulationBarExpanded: Boolean = true
)

interface BruvoFlowRepository {
    val state: StateFlow<BruvoFlowState>

    fun switchRole(role: RoleMode)
    fun toggleNotificationDrawer(open: Boolean)
    fun toggleSimulationBar()
    fun advanceToken()
    fun callPatient(tokenNumber: Int)
    fun completeVisit(tokenNumber: Int)
    fun broadcastDelay(minutes: Int)
    fun addWalkInToken(patientName: String, ageGender: String, complaint: String)
    fun markMedicineTaken(id: String, taken: Boolean)
    fun bookFollowUpToken(medicineName: String)
    fun markNotificationRead(id: String)
    fun markAllNotificationsRead()
    fun sendNotification(notification: NotificationItem)
    fun askAiAssistant(question: String)
    fun triggerTurnAlert()
    fun triggerRefillAlert()
}

class BruvoFlowRepositoryImpl : BruvoFlowRepository {

    private val initialServingPatient = QueuePatient(
        tokenNumber = 11,
        name = "Vikram Hegde",
        demographics = "45M",
        phone = "+91 98••• ••210",
        chiefComplaint = "Hypertension review & Routine ECG check",
        doctor = "Dr. K. Sharma",
        cabin = "Cabin 3",
        scheduledTime = "10:15 AM",
        status = QueueStatus.IN_CONSULTATION,
        vitals = "BP 130/85 • Sugar 164 mg/dL • 98.4°F",
        waitTimeMinutes = 0
    )

    private val initialQueue = listOf(
        QueuePatient(
            tokenNumber = 12,
            name = "Pooja Nayak",
            demographics = "32F",
            phone = "+91 97••• ••844",
            chiefComplaint = "Fever & Throat Irritation (Day 3)",
            doctor = "Dr. K. Sharma",
            cabin = "Cabin 3",
            scheduledTime = "10:30 AM",
            status = QueueStatus.IN_LOUNGE,
            vitals = "BP 118/78 • Pulse 74 bpm • SpO2 99%",
            waitTimeMinutes = 6
        ),
        QueuePatient(
            tokenNumber = 13,
            name = "Mohammed Zaid",
            demographics = "28M",
            phone = "+91 81••• ••312",
            chiefComplaint = "Follow-up: Right Ankle Sprain Check",
            doctor = "Dr. K. Sharma",
            cabin = "Cabin 3",
            scheduledTime = "10:45 AM",
            status = QueueStatus.ARRIVING,
            vitals = "Vitals Pending • X-Ray on File",
            waitTimeMinutes = 12,
            aiNote = "Confirmed parking at Basement 2. Walking up."
        ),
        QueuePatient(
            tokenNumber = 14,
            name = "Rahul Sharma",
            demographics = "29M",
            phone = "+91 99••• ••650",
            chiefComplaint = "Glycemic check & CBC blood panel review",
            doctor = "Dr. K. Sharma",
            cabin = "Cabin 3",
            scheduledTime = "11:00 AM",
            status = QueueStatus.WAITING,
            vitals = "BP 120/80 • SpO2 98% • Fasting 10hr",
            waitTimeMinutes = 18,
            isCurrentUser = true
        ),
        QueuePatient(
            tokenNumber = 15,
            name = "Sunita Patil",
            demographics = "42F",
            phone = "+91 94••• ••189",
            chiefComplaint = "Acute cold, headache & dry cough",
            doctor = "Dr. Priya Rao",
            cabin = "Cabin 1",
            scheduledTime = "11:15 AM",
            status = QueueStatus.WAITING,
            vitals = "BP 122/82 • SpO2 97%",
            waitTimeMinutes = 26
        )
    )

    private val initialCompleted = listOf(
        QueuePatient(
            tokenNumber = 10,
            name = "Ananya Rao",
            demographics = "38F",
            phone = "+91 96••• ••410",
            chiefComplaint = "Seasonal Allergies",
            doctor = "Dr. K. Sharma",
            cabin = "Cabin 3",
            scheduledTime = "10:00 AM",
            status = QueueStatus.COMPLETED,
            vitals = "BP 115/75",
            waitTimeMinutes = 0
        )
    )

    private val initialMedicines = listOf(
        MedicineItem(
            id = "med_1",
            name = "Metformin 850mg",
            dosage = "1 Tablet • Oral",
            timing = TimingPhase.MORNING,
            timingLabel = "Morning (8:00 AM)",
            instructions = "Take with or right after breakfast",
            daysRemaining = 12,
            pillsLeft = 24,
            isTakenToday = true,
            isLowStock = false
        ),
        MedicineItem(
            id = "med_2",
            name = "Amoxicillin 500mg",
            dosage = "1 Capsule • Oral",
            timing = TimingPhase.AFTERNOON,
            timingLabel = "Afternoon (1:30 PM)",
            instructions = "Take after lunch with full glass of water",
            daysRemaining = 2,
            pillsLeft = 4,
            isTakenToday = false,
            isLowStock = true
        ),
        MedicineItem(
            id = "med_3",
            name = "Pantoprazole 40mg",
            dosage = "1 Tablet • Oral",
            timing = TimingPhase.MORNING,
            timingLabel = "Morning (7:30 AM)",
            instructions = "Empty stomach 30 mins before breakfast",
            daysRemaining = 15,
            pillsLeft = 15,
            isTakenToday = true,
            isLowStock = false
        ),
        MedicineItem(
            id = "med_4",
            name = "Atorvastatin 20mg",
            dosage = "1 Tablet • Oral",
            timing = TimingPhase.NIGHT,
            timingLabel = "Night (9:30 PM)",
            instructions = "Take before bed; avoid grapefruit",
            daysRemaining = 22,
            pillsLeft = 22,
            isTakenToday = false,
            isLowStock = false
        )
    )

    private val initialNotifications = listOf(
        NotificationItem(
            id = "notif_1",
            title = "Queue Update: Token #11 Inside",
            description = "Dr. Sharma has begun consultation with Token #11. You have 3 tokens ahead (~18 mins).",
            timestamp = "5m ago",
            category = NotificationCategory.QUEUE,
            isRead = false
        ),
        NotificationItem(
            id = "notif_2",
            title = "Medicine Reminder: Amoxicillin 500mg",
            description = "Time to take your afternoon dose after lunch. Only 4 pills left in your strip.",
            timestamp = "25m ago",
            category = NotificationCategory.MEDICINE,
            isRead = false
        ),
        NotificationItem(
            id = "notif_3",
            title = "Doctor Delay Alert",
            description = "Dr. Sharma's clinic running with standard pace. Emergency triage resolved.",
            timestamp = "1h ago",
            category = NotificationCategory.DELAY,
            isRead = false
        )
    )

    private val initialCallActivities = listOf(
        AiCallActivity(
            id = "call_1",
            callerNumber = "+91 94••••1890",
            intent = "Booking Slot for acute cold & dry cough",
            summary = "Patient reported mild intermittent fever. Auto-confirmed Token #15 with Dr. Rao and dispatched WhatsApp token.",
            timestamp = "10:32 AM",
            duration = "1m 24s",
            status = CallStatus.CONFIRMED,
            assignedToken = 15
        ),
        AiCallActivity(
            id = "call_2",
            callerNumber = "+91 98••••4412",
            intent = "Report Query • Fasting Blood Sugar",
            summary = "Provided 12-hour preparation protocol for tomorrow's FBS & lipid blood draw. PDF dispatched.",
            timestamp = "10:14 AM",
            duration = "54s",
            status = CallStatus.FULFILLED
        ),
        AiCallActivity(
            id = "call_3",
            callerNumber = "+91 88••••9021",
            intent = "Emergency Triage Triggered",
            summary = "Chest pain keywords detected in telemetry. Immediately redirected to Desk Extension #1. Handled in 4s.",
            timestamp = "09:48 AM",
            duration = "28s",
            status = CallStatus.ESCALATED,
            priority = "High"
        )
    )

    private val initialBloodSugarRecords = listOf(
        BloodSugarRecord("Jun 2026", 128, "Elevated", false),
        BloodSugarRecord("Jul 2026", 118, "Borderline", false),
        BloodSugarRecord("Aug 2026", 102, "Near Optimal", true)
    )

    private val initialChatMessages = listOf(
        ChatMessage(
            id = "msg_1",
            sender = MessageSender.USER,
            text = "Tell my sugar level from past two months in simple words.",
            timestamp = "10:41 AM"
        ),
        ChatMessage(
            id = "msg_2",
            sender = MessageSender.AI,
            text = "Great news, Rahul! Your fasting blood sugar has shown consistent, healthy improvement over the last two months.",
            timestamp = "10:42 AM",
            bulletPoints = listOf(
                "August 2026 (102 mg/dL): Safely within near-normal zone. That is a 14% drop from last month.",
                "July 2026 (118 mg/dL): Was slightly elevated above optimal thresholds, trending borderline.",
                "Key Lifestyle Driver: Consistent 30-min morning walks and reduced refined carbs logged in your habits."
            ),
            disclaimer = "Informational summary only. Consult Dr. Sharma for formal diagnosis or medication updates."
        )
    )

    private val _state = MutableStateFlow(
        BruvoFlowState(
            currentServingPatient = initialServingPatient,
            queueList = initialQueue,
            completedPatients = initialCompleted,
            medicines = initialMedicines,
            notifications = initialNotifications,
            callActivities = initialCallActivities,
            bloodSugarTrends = initialBloodSugarRecords,
            chatMessages = initialChatMessages
        )
    )

    override val state: StateFlow<BruvoFlowState> = _state.asStateFlow()

    override fun switchRole(role: RoleMode) {
        _state.update { it.copy(currentRole = role) }
    }

    override fun toggleNotificationDrawer(open: Boolean) {
        _state.update { it.copy(isNotificationDrawerOpen = open) }
    }

    override fun toggleSimulationBar() {
        _state.update { it.copy(isSimulationBarExpanded = !it.isSimulationBarExpanded) }
    }

    override fun advanceToken() {
        _state.update { current ->
            if (current.queueList.isEmpty()) return@update current
            val nextPatient = current.queueList.first()
            val remainingQueue = current.queueList.drop(1)
            val updatedCompleted = listOfNotNull(current.currentServingPatient) + current.completedPatients

            val newServing = nextPatient.copy(status = QueueStatus.IN_CONSULTATION)
            val newEstimatedWait = maxOf(0, (current.userToken - newServing.tokenNumber) * 6)
            val turnAlert = (current.userToken - newServing.tokenNumber) in 1..2

            val newNotif = NotificationItem(
                id = "notif_${System.currentTimeMillis()}",
                title = "Token #$newServing.tokenNumber Called Into Cabin",
                description = "Currently serving Token #${newServing.tokenNumber} (${newServing.name}). Your turn is in approx. ${newEstimatedWait}m.",
                timestamp = "Just now",
                category = NotificationCategory.QUEUE,
                isRead = false
            )

            current.copy(
                currentServingToken = newServing.tokenNumber,
                currentServingPatient = newServing,
                queueList = remainingQueue,
                completedPatients = updatedCompleted,
                estimatedWaitMinutes = newEstimatedWait,
                isTurnAlertActive = turnAlert,
                notifications = listOf(newNotif) + current.notifications
            )
        }
    }

    override fun callPatient(tokenNumber: Int) {
        _state.update { current ->
            val target = current.queueList.find { it.tokenNumber == tokenNumber } ?: return@update current
            val remaining = current.queueList.filterNot { it.tokenNumber == tokenNumber }
            val updatedCompleted = listOfNotNull(current.currentServingPatient) + current.completedPatients

            val newServing = target.copy(status = QueueStatus.IN_CONSULTATION)
            val newEstimatedWait = maxOf(0, (current.userToken - newServing.tokenNumber) * 6)
            val turnAlert = (current.userToken - newServing.tokenNumber) in 1..2

            current.copy(
                currentServingToken = newServing.tokenNumber,
                currentServingPatient = newServing,
                queueList = remaining,
                completedPatients = updatedCompleted,
                estimatedWaitMinutes = newEstimatedWait,
                isTurnAlertActive = turnAlert
            )
        }
    }

    override fun completeVisit(tokenNumber: Int) {
        _state.update { current ->
            val completed = current.currentServingPatient?.copy(status = QueueStatus.COMPLETED)
            val updatedCompleted = listOfNotNull(completed) + current.completedPatients

            if (current.queueList.isNotEmpty()) {
                val next = current.queueList.first().copy(status = QueueStatus.IN_CONSULTATION)
                val remaining = current.queueList.drop(1)
                val newEstimatedWait = maxOf(0, (current.userToken - next.tokenNumber) * 6)
                val turnAlert = (current.userToken - next.tokenNumber) in 1..2

                current.copy(
                    currentServingToken = next.tokenNumber,
                    currentServingPatient = next,
                    queueList = remaining,
                    completedPatients = updatedCompleted,
                    estimatedWaitMinutes = newEstimatedWait,
                    isTurnAlertActive = turnAlert
                )
            } else {
                current.copy(
                    currentServingPatient = null,
                    completedPatients = updatedCompleted,
                    estimatedWaitMinutes = 0,
                    isTurnAlertActive = false
                )
            }
        }
    }

    override fun broadcastDelay(minutes: Int) {
        _state.update { current ->
            val newDelay = current.doctorDelayMinutes + minutes
            val newWait = current.estimatedWaitMinutes + minutes

            val notif = NotificationItem(
                id = "delay_${System.currentTimeMillis()}",
                title = "Doctor Delay Update (+${minutes}m)",
                description = "${current.doctorName} is running ${newDelay}m delayed due to detailed clinical consultation.",
                timestamp = "Just now",
                category = NotificationCategory.DELAY,
                isRead = false
            )

            current.copy(
                doctorDelayMinutes = newDelay,
                estimatedWaitMinutes = newWait,
                notifications = listOf(notif) + current.notifications
            )
        }
    }

    override fun addWalkInToken(patientName: String, ageGender: String, complaint: String) {
        _state.update { current ->
            val maxToken = maxOf(
                current.userToken,
                current.currentServingToken,
                current.queueList.maxOfOrNull { it.tokenNumber } ?: 0
            )
            val newToken = maxToken + 1

            val newPatient = QueuePatient(
                tokenNumber = newToken,
                name = patientName.ifBlank { "Walk-in Patient" },
                demographics = ageGender.ifBlank { "30M" },
                phone = "+91 91••• ••000",
                chiefComplaint = complaint.ifBlank { "General physician consultation" },
                doctor = current.doctorName,
                cabin = current.cabinName,
                scheduledTime = "Walk-in",
                status = QueueStatus.IN_LOUNGE,
                vitals = "Checked-in at Reception Desk",
                waitTimeMinutes = (newToken - current.currentServingToken) * 6
            )

            val newCallLog = AiCallActivity(
                id = "walkin_${System.currentTimeMillis()}",
                callerNumber = "Desk Kiosk Terminal",
                intent = "Walk-in Token Generation",
                summary = "Generated Token #$newToken for $patientName ($complaint).",
                timestamp = "Just now",
                duration = "Direct",
                status = CallStatus.CONFIRMED,
                assignedToken = newToken
            )

            current.copy(
                queueList = current.queueList + newPatient,
                callActivities = listOf(newCallLog) + current.callActivities
            )
        }
    }

    override fun markMedicineTaken(id: String, taken: Boolean) {
        _state.update { current ->
            val updated = current.medicines.map { med ->
                if (med.id == id) {
                    val newPills = if (taken && !med.isTakenToday) maxOf(0, med.pillsLeft - 1) else med.pillsLeft
                    med.copy(
                        isTakenToday = taken,
                        pillsLeft = newPills,
                        isLowStock = newPills <= 4
                    )
                } else med
            }
            current.copy(medicines = updated)
        }
    }

    override fun bookFollowUpToken(medicineName: String) {
        _state.update { current ->
            val notif = NotificationItem(
                id = "followup_${System.currentTimeMillis()}",
                title = "Refill Appointment Token Booked",
                description = "Follow-up consultation for $medicineName prescription renewal has been auto-queued.",
                timestamp = "Just now",
                category = NotificationCategory.QUEUE,
                isRead = false
            )
            current.copy(
                notifications = listOf(notif) + current.notifications
            )
        }
    }

    override fun markNotificationRead(id: String) {
        _state.update { current ->
            val updated = current.notifications.map {
                if (it.id == id) it.copy(isRead = true) else it
            }
            current.copy(notifications = updated)
        }
    }

    override fun markAllNotificationsRead() {
        _state.update { current ->
            val updated = current.notifications.map { it.copy(isRead = true) }
            current.copy(notifications = updated)
        }
    }

    override fun sendNotification(notification: NotificationItem) {
        _state.update { current ->
            current.copy(notifications = listOf(notification) + current.notifications)
        }
    }

    override fun askAiAssistant(question: String) {
        val userMsg = ChatMessage(
            id = "user_${System.currentTimeMillis()}",
            sender = MessageSender.USER,
            text = question,
            timestamp = "Just now"
        )

        val lower = question.lowercase()
        val (aiReply, bullets) = when {
            "food" in lower || "avoid" in lower || "diet" in lower -> {
                Pair(
                    "Based on your glycemic trend (102 mg/dL), here is doctor-curated dietary guidance:",
                    listOf(
                        "Limit refined carbohydrates (white bread, instant noodles, sodas).",
                        "Incorporate soluble fiber: oats, chia seeds, and legumes to stabilize post-meal glucose spikes.",
                        "Maintain adequate hydration with 2.5–3L water daily."
                    )
                )
            }
            "hba1c" in lower || "test" in lower -> {
                Pair(
                    "HbA1c measures average blood sugar over the past 2 to 3 months:",
                    listOf(
                        "Normal Range: Below 5.7%",
                        "Prediabetes: 5.7% to 6.4%",
                        "Your Previous Level: 7.2% (Trending downwards in recent lab analyses)."
                    )
                )
            }
            "amoxicillin" in lower || "interaction" in lower || "medicine" in lower -> {
                Pair(
                    "Medication Guidance for Amoxicillin & Metformin:",
                    listOf(
                        "No known direct contraindication between Amoxicillin 500mg and Metformin 850mg.",
                        "Take Amoxicillin with meals to prevent mild gastrointestinal upset.",
                        "Complete the full prescribed 5-day antibiotic course even if feeling better."
                    )
                )
            }
            else -> {
                Pair(
                    "Dr. Sharma's AI Assistant analysis for: \"$question\"",
                    listOf(
                        "Your vitals and medication adherence are currently in optimal control.",
                        "Fasting blood sugar has decreased 20% over 3 months.",
                        "All reports are synced with the OPD desk for your upcoming consultation."
                    )
                )
            }
        }

        val aiMsg = ChatMessage(
            id = "ai_${System.currentTimeMillis()}",
            sender = MessageSender.AI,
            text = aiReply,
            timestamp = "Just now",
            bulletPoints = bullets,
            disclaimer = "Informational summary only. Consult Dr. Sharma for formal diagnosis or medication updates."
        )

        _state.update { current ->
            current.copy(chatMessages = current.chatMessages + userMsg + aiMsg)
        }
    }

    override fun triggerTurnAlert() {
        _state.update { current ->
            val notif = NotificationItem(
                id = "turn_${System.currentTimeMillis()}",
                title = "🚨 It's Your Turn Soon!",
                description = "It's your turn in 2 patients — please head to Consultation Room 2 (${current.doctorName}).",
                timestamp = "Just now",
                category = NotificationCategory.QUEUE,
                isRead = false
            )
            current.copy(
                isTurnAlertActive = true,
                currentServingToken = maxOf(1, current.userToken - 2),
                estimatedWaitMinutes = 4,
                notifications = listOf(notif) + current.notifications
            )
        }
    }

    override fun triggerRefillAlert() {
        _state.update { current ->
            val notif = NotificationItem(
                id = "refill_${System.currentTimeMillis()}",
                title = "💊 Low Stock Alert: Amoxicillin 500mg",
                description = "Only 2 days (4 pills) remaining. Please book a follow-up token to renew prescription.",
                timestamp = "Just now",
                category = NotificationCategory.MEDICINE,
                isRead = false
            )
            current.copy(
                notifications = listOf(notif) + current.notifications
            )
        }
    }
}

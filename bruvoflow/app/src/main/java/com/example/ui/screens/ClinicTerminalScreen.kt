package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AiCallActivity
import com.example.model.CallStatus
import com.example.model.QueuePatient
import com.example.model.QueueStatus
import com.example.repository.BruvoFlowState
import com.example.ui.theme.BruvoAmber
import com.example.ui.theme.BruvoBorder
import com.example.ui.theme.BruvoCardSurface
import com.example.ui.theme.BruvoCardSurfaceElevated
import com.example.ui.theme.BruvoErrorRed
import com.example.ui.theme.BruvoOnPrimary
import com.example.ui.theme.BruvoPrimaryTeal
import com.example.ui.theme.BruvoSecondaryCyan
import com.example.ui.theme.BruvoTextMuted
import com.example.ui.theme.BruvoTextWhite
import com.example.ui.theme.BruvoVoidBg

@Composable
fun ClinicTerminalScreen(
    state: BruvoFlowState,
    onCallNext: () -> Unit,
    onCallPatient: (Int) -> Unit,
    onCompleteVisit: (Int) -> Unit,
    onBroadcastDelay: (Int) -> Unit,
    onAddWalkIn: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showWalkInDialog by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("All") }

    val filteredQueue = when (selectedFilter) {
        "Checked In" -> state.queueList.filter { it.status == QueueStatus.IN_LOUNGE }
        "En Route" -> state.queueList.filter { it.status == QueueStatus.ARRIVING }
        else -> state.queueList
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Clinic Node Header Strip
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(BruvoCardSurface)
                        .border(1.dp, BruvoBorder, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(BruvoPrimaryTeal.copy(alpha = 0.15f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalHospital,
                                contentDescription = null,
                                tint = BruvoPrimaryTeal,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "City Care Clinic • Mangaluru",
                                color = BruvoTextWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Duty: ${state.doctorName} (${state.cabinName})",
                                color = BruvoTextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(BruvoPrimaryTeal.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "AI Voice Bot: Active",
                            color = BruvoPrimaryTeal,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Operational Metrics Row (3 Cards)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricCard(
                        title = "Today's Appts",
                        value = "42",
                        badge = "+6 walk-ins",
                        badgeColor = BruvoPrimaryTeal,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "In-Clinic",
                        value = "${state.queueList.size + (if (state.currentServingPatient != null) 1 else 0)}",
                        badge = "3 in triage",
                        badgeColor = BruvoSecondaryCyan,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Avg. Wait",
                        value = "${state.estimatedWaitMinutes}m",
                        badge = "-3m vs yest",
                        badgeColor = BruvoPrimaryTeal,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // NOW SERVING SECTION
            item {
                Text(
                    text = "NOW SERVING",
                    color = BruvoPrimaryTeal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            item {
                val serving = state.currentServingPatient
                if (serving != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(BruvoCardSurface)
                            .border(1.5.dp, BruvoPrimaryTeal, RoundedCornerShape(20.dp))
                            .padding(16.dp)
                            .testTag("terminal_now_serving_card")
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Token Square
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(BruvoPrimaryTeal)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "TOKEN",
                                                color = BruvoOnPrimary,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${serving.tokenNumber}",
                                                color = BruvoOnPrimary,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = serving.name,
                                                color = BruvoTextWhite,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(BruvoCardSurfaceElevated)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = serving.demographics,
                                                    color = BruvoTextMuted,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Text(
                                            text = serving.phone,
                                            color = BruvoTextMuted,
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(BruvoPrimaryTeal.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "In Consultation",
                                        color = BruvoPrimaryTeal,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Vitals pill strip
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BruvoCardSurfaceElevated)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MonitorHeart,
                                    contentDescription = null,
                                    tint = BruvoPrimaryTeal,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = serving.vitals,
                                    color = BruvoTextWhite,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Chief complaint
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BruvoVoidBg)
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "CHIEF COMPLAINT",
                                        color = BruvoTextMuted,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = serving.chiefComplaint,
                                        color = BruvoTextWhite,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Terminal Action Controls: Complete Visit & Prescribe, Reports, Call Next
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onCompleteVisit(serving.tokenNumber) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BruvoPrimaryTeal,
                                        contentColor = BruvoOnPrimary
                                    ),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .height(44.dp)
                                        .testTag("btn_complete_visit")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = BruvoOnPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Complete Visit",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Button(
                                    onClick = onCallNext,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BruvoCardSurfaceElevated,
                                        contentColor = BruvoTextWhite
                                    ),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .border(1.dp, BruvoBorder, CircleShape)
                                        .testTag("btn_call_next_token")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SkipNext,
                                        contentDescription = null,
                                        tint = BruvoPrimaryTeal,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Call Next",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(BruvoCardSurface)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No active consultation. Click Call Next to start.",
                            color = BruvoTextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // WAITING ROOM SECTION & FILTER TABS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "WAITING ROOM (${state.queueList.size})",
                        color = BruvoTextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterPill(
                            label = "All",
                            isSelected = selectedFilter == "All",
                            onClick = { selectedFilter = "All" }
                        )
                        FilterPill(
                            label = "In Lounge",
                            isSelected = selectedFilter == "Checked In",
                            onClick = { selectedFilter = "Checked In" }
                        )
                        FilterPill(
                            label = "En Route",
                            isSelected = selectedFilter == "En Route",
                            onClick = { selectedFilter = "En Route" }
                        )
                    }
                }
            }

            // Waiting Room Patients List
            items(filteredQueue, key = { it.tokenNumber }) { patient ->
                WaitingPatientCard(
                    patient = patient,
                    onCallIntoCabin = { onCallPatient(patient.tokenNumber) },
                    onDelay = { onBroadcastDelay(10) }
                )
            }

            // AI RECEPTIONIST LIVE ACTIVITY STREAM
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.HeadsetMic,
                            contentDescription = null,
                            tint = BruvoPrimaryTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AI Receptionist Live Telemetry",
                            color = BruvoTextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Auto-triage ON",
                        color = BruvoPrimaryTeal,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Call Activity Cards
            items(state.callActivities, key = { it.id }) { call ->
                AiCallActivityCard(call)
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Floating Action Button for Manual Walk-In Token
        FloatingActionButton(
            onClick = { showWalkInDialog = true },
            containerColor = BruvoPrimaryTeal,
            contentColor = BruvoOnPrimary,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("fab_walk_in_token")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Manual Walk-in Token"
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Walk-in Token",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Walk-in Token Creation Modal Dialog
        if (showWalkInDialog) {
            var patientName by remember { mutableStateOf("") }
            var ageGender by remember { mutableStateOf("30M") }
            var chiefComplaint by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showWalkInDialog = false },
                containerColor = BruvoCardSurface,
                title = {
                    Text(
                        text = "Generate Walk-In Token",
                        color = BruvoTextWhite,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Auto-assign token slot to duty doctor queue",
                            color = BruvoTextMuted,
                            fontSize = 12.sp
                        )

                        OutlinedTextField(
                            value = patientName,
                            onValueChange = { patientName = it },
                            label = { Text("Patient Full Name") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = BruvoTextWhite,
                                unfocusedTextColor = BruvoTextWhite,
                                focusedBorderColor = BruvoPrimaryTeal,
                                unfocusedBorderColor = BruvoBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = ageGender,
                            onValueChange = { ageGender = it },
                            label = { Text("Age & Gender (e.g. 35F)") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = BruvoTextWhite,
                                unfocusedTextColor = BruvoTextWhite,
                                focusedBorderColor = BruvoPrimaryTeal,
                                unfocusedBorderColor = BruvoBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = chiefComplaint,
                            onValueChange = { chiefComplaint = it },
                            label = { Text("Chief Complaint / Symptom") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = BruvoTextWhite,
                                unfocusedTextColor = BruvoTextWhite,
                                focusedBorderColor = BruvoPrimaryTeal,
                                unfocusedBorderColor = BruvoBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onAddWalkIn(patientName, ageGender, chiefComplaint)
                            showWalkInDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BruvoPrimaryTeal,
                            contentColor = BruvoOnPrimary
                        )
                    ) {
                        Text("Assign Token")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showWalkInDialog = false }) {
                        Text("Cancel", color = BruvoTextMuted)
                    }
                }
            )
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    badge: String,
    badgeColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(BruvoCardSurface)
            .border(1.dp, BruvoBorder, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Text(
            text = title,
            color = BruvoTextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            color = BruvoTextWhite,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = badge,
            color = badgeColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun FilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (isSelected) BruvoPrimaryTeal else BruvoCardSurfaceElevated
            )
            .border(
                1.dp,
                if (isSelected) BruvoPrimaryTeal else BruvoBorder,
                CircleShape
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = if (isSelected) BruvoVoidBg else BruvoTextMuted,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun WaitingPatientCard(
    patient: QueuePatient,
    onCallIntoCabin: () -> Unit,
    onDelay: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BruvoCardSurface)
            .border(
                1.dp,
                if (patient.isCurrentUser) BruvoPrimaryTeal.copy(alpha = 0.6f) else BruvoBorder,
                RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(BruvoCardSurfaceElevated)
                        .border(1.dp, BruvoBorder, RoundedCornerShape(10.dp))
                ) {
                    Text(
                        text = "#${patient.tokenNumber}",
                        color = BruvoPrimaryTeal,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = patient.name,
                            color = BruvoTextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = patient.demographics,
                            color = BruvoTextMuted,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = "${patient.phone} • Sched: ${patient.scheduledTime}",
                        color = BruvoTextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        when (patient.status) {
                            QueueStatus.ARRIVING -> BruvoAmber.copy(alpha = 0.2f)
                            QueueStatus.IN_LOUNGE -> BruvoPrimaryTeal.copy(alpha = 0.2f)
                            else -> BruvoCardSurfaceElevated
                        }
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = when (patient.status) {
                        QueueStatus.ARRIVING -> "Arriving (10m)"
                        QueueStatus.IN_LOUNGE -> "In Lounge"
                        else -> "Scheduled"
                    },
                    color = when (patient.status) {
                        QueueStatus.ARRIVING -> BruvoAmber
                        QueueStatus.IN_LOUNGE -> BruvoPrimaryTeal
                        else -> BruvoTextMuted
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = patient.chiefComplaint,
            color = BruvoTextWhite,
            fontSize = 12.sp
        )

        patient.aiNote?.let { note ->
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(BruvoCardSurfaceElevated)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.SmartToy,
                    contentDescription = null,
                    tint = BruvoPrimaryTeal,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "AI Voice Log: $note",
                    color = BruvoTextWhite,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Action Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onCallIntoCabin,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BruvoPrimaryTeal.copy(alpha = 0.2f),
                    contentColor = BruvoPrimaryTeal
                ),
                shape = CircleShape,
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .border(1.dp, BruvoPrimaryTeal.copy(alpha = 0.4f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.MeetingRoom,
                    contentDescription = null,
                    tint = BruvoPrimaryTeal,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Call into Cabin", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onDelay,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BruvoCardSurfaceElevated,
                    contentColor = BruvoAmber
                ),
                shape = CircleShape,
                modifier = Modifier
                    .height(38.dp)
                    .border(1.dp, BruvoBorder, CircleShape)
            ) {
                Text(text = "+10m Delay", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun AiCallActivityCard(call: AiCallActivity) {
    val (statusColor, badgeLabel) = when (call.status) {
        CallStatus.CONFIRMED -> Pair(BruvoPrimaryTeal, "Automated Booking • Confirmed")
        CallStatus.FULFILLED -> Pair(BruvoSecondaryCyan, "Report Query • Fulfilled")
        CallStatus.ESCALATED -> Pair(BruvoErrorRed, "Immediate Desk Handoff")
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BruvoCardSurface)
            .border(
                1.dp,
                if (call.status == CallStatus.ESCALATED) BruvoErrorRed.copy(alpha = 0.5f) else BruvoBorder,
                RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badgeLabel,
                    color = statusColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "${call.timestamp} (${call.duration})",
                color = BruvoTextMuted,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "${call.callerNumber} • ${call.intent}",
            color = BruvoTextWhite,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(BruvoCardSurfaceElevated)
                .padding(8.dp)
        ) {
            Text(
                text = call.summary,
                color = BruvoTextMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}

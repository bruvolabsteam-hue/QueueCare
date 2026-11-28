package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
fun PatientDashboardScreen(
    state: BruvoFlowState,
    onNavigateToAssistant: () -> Unit,
    onNavigateToMedicines: () -> Unit,
    onNavigateToTerminal: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Patient Header Greeting
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Hello, Rahul",
                        color = BruvoTextWhite,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "👋", fontSize = 18.sp)
                }
                Text(
                    text = "Here is your live clinic visit status for today",
                    color = BruvoTextMuted,
                    fontSize = 13.sp
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(BruvoCardSurfaceElevated)
                    .border(1.dp, BruvoBorder, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = BruvoPrimaryTeal,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Mangaluru",
                        color = BruvoPrimaryTeal,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Dynamic Turn Alert Banner (when within 2 tokens or manually triggered)
        val isTurnClose = state.isTurnAlertActive || (state.userToken - state.currentServingToken in 1..2)
        AnimatedVisibility(
            visible = isTurnClose,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF004D3C), Color(0xFF00382B))
                        )
                    )
                    .border(1.5.dp, BruvoPrimaryTeal, RoundedCornerShape(16.dp))
                    .padding(14.dp)
                    .testTag("dynamic_turn_alert_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BruvoPrimaryTeal)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = BruvoOnPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CALL NEXT ALERT",
                            color = BruvoPrimaryTeal,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "It's your turn in ${state.userToken - state.currentServingToken} patient${if (state.userToken - state.currentServingToken > 1) "s" else ""} — please head to Consultation Room 2",
                            color = BruvoTextWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // Live OPD Queue Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(BruvoCardSurface)
                .border(1.dp, BruvoBorder, RoundedCornerShape(22.dp))
                .testTag("live_queue_hero_card")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Top Header Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BruvoCardSurfaceElevated)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ACTIVE APPOINTMENT",
                        color = BruvoPrimaryTeal,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(BruvoVoidBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(BruvoPrimaryTeal)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "LIVE QUEUE",
                            color = BruvoTextWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(modifier = Modifier.padding(18.dp)) {
                    // Clinic & Doctor Details
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = "City Care Clinic",
                                color = BruvoTextWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${state.doctorName} • General Physician",
                                color = BruvoTextMuted,
                                fontSize = 13.sp
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(BruvoPrimaryTeal.copy(alpha = 0.15f))
                                .border(1.dp, BruvoPrimaryTeal.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = state.cabinName,
                                color = BruvoPrimaryTeal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Token Comparison Box
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(BruvoCardSurfaceElevated)
                            .border(1.dp, BruvoBorder, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // User Token
                        Column {
                            Text(
                                text = "YOUR TOKEN",
                                color = BruvoTextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Token #${state.userToken}",
                                color = BruvoTextWhite,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Divider
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(44.dp)
                                .background(BruvoBorder)
                        )

                        // Currently Serving
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "CURRENTLY SERVING",
                                color = BruvoTextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .clip(CircleShape)
                                    .background(BruvoPrimaryTeal)
                                    .padding(horizontal = 14.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "#${state.currentServingToken}",
                                    color = BruvoOnPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Metrics Strip: Ahead Count + Approx Wait Time
                    val tokensAhead = maxOf(0, state.userToken - state.currentServingToken)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(BruvoCardSurfaceElevated)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = null,
                                tint = BruvoPrimaryTeal,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "$tokensAhead tokens ahead",
                                color = BruvoTextWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(BruvoCardSurfaceElevated)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = BruvoAmber,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Approx. ${state.estimatedWaitMinutes} mins left",
                                color = BruvoTextWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4-Stage Queue Progress Bar
                    val progressFraction = when {
                        state.currentServingToken >= state.userToken -> 1.0f
                        tokensAhead == 1 -> 0.75f
                        tokensAhead == 2 -> 0.50f
                        else -> 0.25f
                    }

                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(BruvoBorder)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressFraction)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(BruvoPrimaryTeal)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Registration",
                                color = if (progressFraction >= 0.25f) BruvoPrimaryTeal else BruvoTextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Triage",
                                color = if (progressFraction >= 0.50f) BruvoPrimaryTeal else BruvoTextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Doctor Cabin",
                                color = if (progressFraction >= 0.75f) BruvoPrimaryTeal else BruvoTextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Pharmacy Rx",
                                color = if (progressFraction >= 1.0f) BruvoPrimaryTeal else BruvoTextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Action Row inside Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { /* Simulated directions */ },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BruvoCardSurfaceElevated,
                                contentColor = BruvoTextWhite
                            ),
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .border(1.dp, BruvoBorder, CircleShape)
                                .testTag("btn_directions")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Directions,
                                contentDescription = null,
                                tint = BruvoSecondaryCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Directions", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = onNavigateToAssistant,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BruvoPrimaryTeal,
                                contentColor = BruvoOnPrimary
                            ),
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("btn_ai_reception")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SmartToy,
                                contentDescription = null,
                                tint = BruvoOnPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Ask AI Desk", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Quick Actions Grid (4 Items)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionTile(
                title = "Book Visit",
                icon = Icons.Default.CalendarMonth,
                tint = BruvoPrimaryTeal,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToTerminal
            )
            QuickActionTile(
                title = "Lab Reports",
                icon = Icons.Default.Description,
                tint = BruvoSecondaryCyan,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToAssistant
            )
            QuickActionTile(
                title = "Rx Meds",
                icon = Icons.Default.Medication,
                tint = BruvoAmber,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToMedicines
            )
            QuickActionTile(
                title = "AI Health",
                icon = Icons.Default.Psychology,
                tint = BruvoPrimaryTeal,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToAssistant
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Registered Vitals Mini Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BruvoCardSurface)
                .border(1.dp, BruvoBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(BruvoPrimaryTeal.copy(alpha = 0.15f))
                ) {
                    Icon(
                        imageVector = Icons.Default.MonitorHeart,
                        contentDescription = null,
                        tint = BruvoPrimaryTeal,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Registered Clinical Vitals",
                        color = BruvoTextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "BP: 120/80 • SpO2: 98% • Pulse: 72 bpm",
                        color = BruvoTextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(BruvoPrimaryTeal.copy(alpha = 0.2f))
                    .border(1.dp, BruvoPrimaryTeal.copy(alpha = 0.5f), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = BruvoPrimaryTeal,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "Optimal",
                        color = BruvoPrimaryTeal,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Recent Clinics Visited
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Clinics Visited",
                color = BruvoTextWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "See All",
                color = BruvoPrimaryTeal,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Horizontal Clinics Carousel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ClinicHistoryCard(
                clinicName = "City Care Clinic",
                doctorName = "Dr. Sharma (General Physician)",
                diagnosis = "Seasonal Flu Follow-up",
                date = "12 Aug 2026",
                tagColor = BruvoPrimaryTeal
            )
            ClinicHistoryCard(
                clinicName = "Mangalore Neuro & Spine",
                doctorName = "Dr. Priya Rao (Specialist)",
                diagnosis = "Ergonomic Checkup & Posture",
                date = "28 Jun 2026",
                tagColor = BruvoSecondaryCyan
            )
            ClinicHistoryCard(
                clinicName = "Care Diagnostics Lab",
                doctorName = "Pathology Desk",
                diagnosis = "Complete Blood Count & FBS",
                date = "05 Jun 2026",
                tagColor = BruvoAmber
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(BruvoCardSurface)
            .border(1.dp, BruvoBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 14.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.15f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            color = BruvoTextWhite,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ClinicHistoryCard(
    clinicName: String,
    doctorName: String,
    diagnosis: String,
    date: String,
    tagColor: Color
) {
    Column(
        modifier = Modifier
            .width(260.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(BruvoCardSurface)
            .border(1.dp, BruvoBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LocalHospital,
                contentDescription = null,
                tint = tagColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = date,
                color = BruvoTextMuted,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = clinicName,
            color = BruvoTextWhite,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = doctorName,
            color = BruvoTextMuted,
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(BruvoCardSurfaceElevated)
                .padding(8.dp)
        ) {
            Column {
                Text(
                    text = "DIAGNOSIS",
                    color = BruvoTextMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = diagnosis,
                    color = BruvoTextWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

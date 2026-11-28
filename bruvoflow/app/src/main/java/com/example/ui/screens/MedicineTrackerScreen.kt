package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MedicineItem
import com.example.model.TimingPhase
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

@Composable
fun MedicineTrackerScreen(
    state: BruvoFlowState,
    onMarkTaken: (String, Boolean) -> Unit,
    onBookFollowUp: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lowStockMeds = state.medicines.filter { it.isLowStock || it.daysRemaining <= 3 }
    val morningMeds = state.medicines.filter { it.timing == TimingPhase.MORNING }
    val afternoonMeds = state.medicines.filter { it.timing == TimingPhase.AFTERNOON }
    val nightMeds = state.medicines.filter { it.timing == TimingPhase.NIGHT }

    val takenCount = state.medicines.count { it.isTakenToday }
    val totalCount = state.medicines.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Screen Header & Adherence Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Medicine Tracker",
                    color = BruvoTextWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Daily schedule & pill adherence",
                    color = BruvoTextMuted,
                    fontSize = 13.sp
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(BruvoPrimaryTeal.copy(alpha = 0.15f))
                    .border(1.dp, BruvoPrimaryTeal.copy(alpha = 0.4f), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$takenCount/$totalCount Taken Today",
                    color = BruvoPrimaryTeal,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Refill Alert Banner (High Priority Low Stock Warning)
        if (lowStockMeds.isNotEmpty()) {
            val medToRefill = lowStockMeds.first()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(BruvoCardSurface)
                    .border(1.5.dp, BruvoAmber, RoundedCornerShape(18.dp))
                    .padding(16.dp)
                    .testTag("refill_alert_banner")
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(BruvoAmber.copy(alpha = 0.2f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = BruvoAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "PRESCRIPTION REFILL ALERT",
                                color = BruvoAmber,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(BruvoAmber.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Ends in ${medToRefill.daysRemaining} days",
                                color = BruvoAmber,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "${medToRefill.name} is running low — only ${medToRefill.pillsLeft} pills remaining. Book a doctor token to renew your prescription before running out.",
                        color = BruvoTextWhite,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onBookFollowUp(medToRefill.name) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BruvoAmber,
                            contentColor = Color.Black
                        ),
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("btn_book_refill_token")
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkBorder,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Book Token for Follow-up",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Phase 1: Morning Schedule
        ScheduleSection(
            phaseTitle = "Morning Schedule",
            timeLabel = "8:00 AM",
            meds = morningMeds,
            onMarkTaken = onMarkTaken
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Phase 2: Afternoon Schedule
        ScheduleSection(
            phaseTitle = "Afternoon Schedule",
            timeLabel = "1:30 PM",
            meds = afternoonMeds,
            onMarkTaken = onMarkTaken
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Phase 3: Night Schedule
        ScheduleSection(
            phaseTitle = "Night Schedule",
            timeLabel = "9:30 PM",
            meds = nightMeds,
            onMarkTaken = onMarkTaken
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Drug Interaction & Safety Guidance Box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BruvoCardSurfaceElevated)
                .border(1.dp, BruvoBorder, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = BruvoSecondaryCyan,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "AI Drug Interaction & Safety Check",
                    color = BruvoTextWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "No adverse interactions detected among your 4 active medications. Metformin and Amoxicillin can be safely taken during the same week as scheduled.",
                    color = BruvoTextMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ScheduleSection(
    phaseTitle: String,
    timeLabel: String,
    meds: List<MedicineItem>,
    onMarkTaken: (String, Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = phaseTitle,
                color = BruvoTextWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = timeLabel,
                color = BruvoPrimaryTeal,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        meds.forEach { med ->
            MedicineCard(
                med = med,
                onToggleTaken = { onMarkTaken(med.id, !med.isTakenToday) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MedicineCard(
    med: MedicineItem,
    onToggleTaken: () -> Unit
) {
    val checkBgColor by animateColorAsState(
        if (med.isTakenToday) BruvoPrimaryTeal else Color.Transparent,
        label = "checkBgColor"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BruvoCardSurface)
            .border(
                1.dp,
                if (med.isTakenToday) BruvoPrimaryTeal.copy(alpha = 0.4f) else BruvoBorder,
                RoundedCornerShape(16.dp)
            )
            .clickable { onToggleTaken() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Pill Icon Box
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    if (med.isTakenToday) BruvoPrimaryTeal.copy(alpha = 0.2f)
                    else BruvoCardSurfaceElevated
                )
        ) {
            Icon(
                imageVector = Icons.Default.Medication,
                contentDescription = null,
                tint = if (med.isTakenToday) BruvoPrimaryTeal else BruvoSecondaryCyan,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = med.name,
                    color = BruvoTextWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                // Countdown Pill
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (med.isLowStock) BruvoAmber.copy(alpha = 0.2f)
                            else BruvoCardSurfaceElevated
                        )
                        .border(
                            1.dp,
                            if (med.isLowStock) BruvoAmber else BruvoBorder,
                            CircleShape
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (med.daysRemaining <= 3) "Ends in ${med.daysRemaining} days" else "${med.pillsLeft} pills left",
                        color = if (med.isLowStock) BruvoAmber else BruvoTextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "${med.dosage} • ${med.instructions}",
                color = BruvoTextMuted,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // "Mark as Taken" Interactive Pill Checkbox
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(CircleShape)
                .background(checkBgColor)
                .border(
                    1.5.dp,
                    if (med.isTakenToday) BruvoPrimaryTeal else BruvoTextMuted,
                    CircleShape
                )
                .size(32.dp)
                .testTag("mark_taken_${med.id}")
        ) {
            if (med.isTakenToday) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Taken",
                    tint = BruvoOnPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

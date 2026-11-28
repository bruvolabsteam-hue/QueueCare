package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.model.RoleMode
import com.example.ui.theme.BruvoBorder
import com.example.ui.theme.BruvoBorderGlow
import com.example.ui.theme.BruvoCardSurface
import com.example.ui.theme.BruvoCardSurfaceElevated
import com.example.ui.theme.BruvoOnPrimary
import com.example.ui.theme.BruvoPrimaryTeal
import com.example.ui.theme.BruvoTextMuted
import com.example.ui.theme.BruvoTextWhite
import com.example.ui.theme.BruvoVoidBg

@Composable
fun BruvoTopAppBar(
    currentRole: RoleMode,
    unreadNotificationCount: Int,
    isSimulationOpen: Boolean,
    onRoleToggle: (RoleMode) -> Unit,
    onOpenNotifications: () -> Unit,
    onToggleSimulation: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = BruvoVoidBg.copy(alpha = 0.95f),
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Main Top Bar Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand Emblem & Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onRoleToggle(if (currentRole == RoleMode.PATIENT) RoleMode.CLINIC_TERMINAL else RoleMode.PATIENT) }
                ) {
                    // Glowing Brand Emblem
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(BruvoCardSurfaceElevated, BruvoCardSurface)
                                )
                            )
                            .border(1.dp, BruvoBorderGlow, RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            text = "B",
                            color = BruvoPrimaryTeal,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "BRUVO",
                                color = BruvoTextWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "FLOW",
                                color = BruvoPrimaryTeal,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                        Text(
                            text = if (currentRole == RoleMode.PATIENT) "Patient Health Desk" else "Superadmin Terminal",
                            color = BruvoTextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Action Buttons: Sim Tool + Notification Bell
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Simulation Toolbar Toggle Pill
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (isSimulationOpen) BruvoPrimaryTeal.copy(alpha = 0.2f)
                                else BruvoCardSurfaceElevated
                            )
                            .border(
                                1.dp,
                                if (isSimulationOpen) BruvoPrimaryTeal else BruvoBorder,
                                CircleShape
                            )
                            .clickable { onToggleSimulation() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("simulation_toggle_btn")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Science,
                                contentDescription = "Simulate Queue",
                                tint = if (isSimulationOpen) BruvoPrimaryTeal else BruvoTextMuted,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Sim",
                                color = if (isSimulationOpen) BruvoPrimaryTeal else BruvoTextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Notification Bell Button with Badge
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(BruvoCardSurfaceElevated)
                            .border(1.dp, BruvoBorder, CircleShape)
                            .clickable { onOpenNotifications() }
                            .testTag("notification_bell_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = if (unreadNotificationCount > 0) BruvoPrimaryTeal else BruvoTextWhite,
                            modifier = Modifier.size(20.dp)
                        )

                        if (unreadNotificationCount > 0) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 2.dp, end = 2.dp)
                                    .size(17.dp)
                                    .clip(CircleShape)
                                    .background(BruvoPrimaryTeal)
                            ) {
                                Text(
                                    text = unreadNotificationCount.toString(),
                                    color = BruvoOnPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Dual Role Toggle Pill Bar: [ 👤 Patient ⇄ 🏥 Clinic Terminal ]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(BruvoCardSurface)
                    .border(1.dp, BruvoBorder, CircleShape)
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Patient Pill
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(
                            if (currentRole == RoleMode.PATIENT) BruvoPrimaryTeal
                            else Color.Transparent
                        )
                        .clickable { onRoleToggle(RoleMode.PATIENT) }
                        .padding(vertical = 7.dp)
                        .testTag("role_patient_pill")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = if (currentRole == RoleMode.PATIENT) BruvoOnPrimary else BruvoTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Patient View",
                            color = if (currentRole == RoleMode.PATIENT) BruvoOnPrimary else BruvoTextMuted,
                            fontSize = 12.sp,
                            fontWeight = if (currentRole == RoleMode.PATIENT) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }

                // Clinic Terminal Pill
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(
                            if (currentRole == RoleMode.CLINIC_TERMINAL) BruvoPrimaryTeal
                            else Color.Transparent
                        )
                        .clickable { onRoleToggle(RoleMode.CLINIC_TERMINAL) }
                        .padding(vertical = 7.dp)
                        .testTag("role_terminal_pill")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = if (currentRole == RoleMode.CLINIC_TERMINAL) BruvoOnPrimary else BruvoTextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Clinic Terminal",
                            color = if (currentRole == RoleMode.CLINIC_TERMINAL) BruvoOnPrimary else BruvoTextMuted,
                            fontSize = 12.sp,
                            fontWeight = if (currentRole == RoleMode.CLINIC_TERMINAL) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

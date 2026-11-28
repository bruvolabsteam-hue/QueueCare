package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BruvoAmber
import com.example.ui.theme.BruvoBorder
import com.example.ui.theme.BruvoCardSurface
import com.example.ui.theme.BruvoCardSurfaceElevated
import com.example.ui.theme.BruvoErrorRed
import com.example.ui.theme.BruvoPrimaryTeal
import com.example.ui.theme.BruvoSecondaryCyan
import com.example.ui.theme.BruvoTextMuted
import com.example.ui.theme.BruvoTextWhite

@Composable
fun SimulationToolbar(
    isExpanded: Boolean,
    onAdvanceToken: () -> Unit,
    onBroadcastDelay: () -> Unit,
    onTriggerTurnAlert: () -> Unit,
    onTriggerRefillAlert: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isExpanded,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(BruvoCardSurface)
                .border(1.dp, BruvoBorder, RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(BruvoPrimaryTeal)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LIVE QUEUE SIMULATOR",
                        color = BruvoPrimaryTeal,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
                Text(
                    text = "Syncs with Notifications",
                    color = BruvoTextMuted,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Triggers Scrollable Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Advance Token
                SimActionChip(
                    label = "+1 Advance Token",
                    icon = Icons.Default.SkipNext,
                    accentColor = BruvoPrimaryTeal,
                    onClick = onAdvanceToken,
                    tag = "sim_advance_token"
                )

                // Broadcast Delay
                SimActionChip(
                    label = "Delay +10m",
                    icon = Icons.Default.HourglassTop,
                    accentColor = BruvoAmber,
                    onClick = onBroadcastDelay,
                    tag = "sim_broadcast_delay"
                )

                // Trigger Turn Alert
                SimActionChip(
                    label = "Alert: You're Next",
                    icon = Icons.Default.NotificationsActive,
                    accentColor = BruvoErrorRed,
                    onClick = onTriggerTurnAlert,
                    tag = "sim_turn_alert"
                )

                // Trigger Refill Alert
                SimActionChip(
                    label = "Refill Alert",
                    icon = Icons.Default.Medication,
                    accentColor = BruvoSecondaryCyan,
                    onClick = onTriggerRefillAlert,
                    tag = "sim_refill_alert"
                )
            }
        }
    }
}

@Composable
private fun SimActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .background(BruvoCardSurfaceElevated)
            .border(1.dp, accentColor.copy(alpha = 0.5f), CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = BruvoTextWhite,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.model.NotificationCategory
import com.example.model.NotificationItem
import com.example.ui.theme.BruvoAmber
import com.example.ui.theme.BruvoBorder
import com.example.ui.theme.BruvoCardSurface
import com.example.ui.theme.BruvoCardSurfaceElevated
import com.example.ui.theme.BruvoErrorRed
import com.example.ui.theme.BruvoPrimaryTeal
import com.example.ui.theme.BruvoSecondaryCyan
import com.example.ui.theme.BruvoTextMuted
import com.example.ui.theme.BruvoTextWhite
import com.example.ui.theme.BruvoVoidBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationDrawerModal(
    isOpen: Boolean,
    notifications: List<NotificationItem>,
    onClose: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isOpen) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember { mutableStateOf<NotificationCategory?>(null) }

    val filteredList = if (selectedCategory == null) {
        notifications
    } else {
        notifications.filter { it.category == selectedCategory }
    }

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = sheetState,
        containerColor = BruvoVoidBg,
        tonalElevation = 8.dp,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(BruvoBorder)
            )
        }
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Notification Center",
                        color = BruvoTextWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(BruvoPrimaryTeal.copy(alpha = 0.2f))
                            .border(1.dp, BruvoPrimaryTeal.copy(alpha = 0.5f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${notifications.count { !it.isRead }} new",
                            color = BruvoPrimaryTeal,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Mark all read",
                        color = BruvoPrimaryTeal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onMarkAllRead() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("mark_all_notifications_read")
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Notifications",
                            tint = BruvoTextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Filter Chips Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryPill(
                    label = "All (${notifications.size})",
                    isSelected = selectedCategory == null,
                    onClick = { selectedCategory = null }
                )
                CategoryPill(
                    label = "Queue (${notifications.count { it.category == NotificationCategory.QUEUE }})",
                    isSelected = selectedCategory == NotificationCategory.QUEUE,
                    onClick = { selectedCategory = NotificationCategory.QUEUE }
                )
                CategoryPill(
                    label = "Medicines (${notifications.count { it.category == NotificationCategory.MEDICINE }})",
                    isSelected = selectedCategory == NotificationCategory.MEDICINE,
                    onClick = { selectedCategory = NotificationCategory.MEDICINE }
                )
                CategoryPill(
                    label = "Delays (${notifications.count { it.category == NotificationCategory.DELAY }})",
                    isSelected = selectedCategory == NotificationCategory.DELAY,
                    onClick = { selectedCategory = NotificationCategory.DELAY }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = null,
                            tint = BruvoTextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "All caught up!",
                            color = BruvoTextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "No pending notifications in this category",
                            color = BruvoTextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredList, key = { it.id }) { item ->
                        NotificationCard(
                            item = item,
                            onClick = { onMarkRead(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryPill(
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
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (isSelected) BruvoVoidBg else BruvoTextWhite,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun NotificationCard(
    item: NotificationItem,
    onClick: () -> Unit
) {
    val (icon, tintColor, badgeText) = when (item.category) {
        NotificationCategory.QUEUE -> Triple(Icons.Default.NotificationsActive, BruvoPrimaryTeal, "QUEUE ALERT")
        NotificationCategory.MEDICINE -> Triple(Icons.Default.Medication, BruvoSecondaryCyan, "MEDICINE")
        NotificationCategory.DELAY -> Triple(Icons.Default.HourglassBottom, BruvoAmber, "DOCTOR DELAY")
        NotificationCategory.AI_SYSTEM -> Triple(Icons.Default.SmartToy, BruvoPrimaryTeal, "AI TELE-TRIAGE")
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (item.isRead) BruvoCardSurface.copy(alpha = 0.6f) else BruvoCardSurface)
            .border(
                1.dp,
                if (!item.isRead) tintColor.copy(alpha = 0.4f) else BruvoBorder,
                RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Icon Bubble
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(tintColor.copy(alpha = 0.15f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tintColor,
                modifier = Modifier.size(20.dp)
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
                    text = badgeText,
                    color = tintColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = item.timestamp,
                    color = BruvoTextMuted,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = item.title,
                color = BruvoTextWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = item.description,
                color = BruvoTextMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }

        if (!item.isRead) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(tintColor)
                    .align(Alignment.CenterVertically)
            )
        }
    }
}

package com.example.ui.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BruvoBorder
import com.example.ui.theme.BruvoOnPrimary
import com.example.ui.theme.BruvoPrimaryTeal
import com.example.ui.theme.BruvoTextMuted
import com.example.ui.theme.BruvoVoidBg
import com.example.viewmodel.AppNavTab

@Composable
fun BruvoBottomNavBar(
    currentTab: AppNavTab,
    onTabSelected: (AppNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = BruvoVoidBg.copy(alpha = 0.95f),
        modifier = modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = BruvoBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            NavTabItem(
                label = "Queue",
                icon = Icons.Default.FormatListNumbered,
                isSelected = currentTab == AppNavTab.QUEUE,
                onClick = { onTabSelected(AppNavTab.QUEUE) },
                tag = "nav_tab_queue"
            )

            NavTabItem(
                label = "Medicines",
                icon = Icons.Default.Medication,
                isSelected = currentTab == AppNavTab.MEDICINES,
                onClick = { onTabSelected(AppNavTab.MEDICINES) },
                tag = "nav_tab_medicines"
            )

            NavTabItem(
                label = "AI Assistant",
                icon = Icons.Default.AutoAwesome,
                isSelected = currentTab == AppNavTab.ASSISTANT,
                onClick = { onTabSelected(AppNavTab.ASSISTANT) },
                tag = "nav_tab_assistant"
            )

            NavTabItem(
                label = "Clinic Desk",
                icon = Icons.Default.LocalHospital,
                isSelected = currentTab == AppNavTab.TERMINAL,
                onClick = { onTabSelected(AppNavTab.TERMINAL) },
                tag = "nav_tab_terminal"
            )
        }
    }
}

@Composable
private fun NavTabItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag(tag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(if (isSelected) 34.dp else 28.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) BruvoPrimaryTeal.copy(alpha = 0.18f)
                        else androidx.compose.ui.graphics.Color.Transparent
                    )
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isSelected) BruvoPrimaryTeal else BruvoTextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = if (isSelected) BruvoPrimaryTeal else BruvoTextMuted,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

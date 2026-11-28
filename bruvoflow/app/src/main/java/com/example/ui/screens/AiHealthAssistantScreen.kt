package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChatMessage
import com.example.model.MessageSender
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
fun AiHealthAssistantScreen(
    state: BruvoFlowState,
    onSendMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var promptInput by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var isAudioSpeaking by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    LaunchedEffect(state.chatMessages.size) {
        if (state.chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(state.chatMessages.size + 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        // Top Context Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(BruvoCardSurfaceElevated)
                    .border(1.dp, BruvoBorder, CircleShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = null,
                        tint = BruvoPrimaryTeal,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Apollo Diagnostics • Aug 2026",
                        color = BruvoTextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(BruvoPrimaryTeal.copy(alpha = 0.15f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = BruvoPrimaryTeal,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Lab Verified",
                        color = BruvoPrimaryTeal,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Chat & Trends Lazy Column
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Item 1: Fasting Blood Sugar 3-Month Trend Visualizer Card
            item {
                FastingBloodSugarTrendCard()
            }

            // Item 2: Lab range verified chip
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(BruvoCardSurfaceElevated)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Today, 10:42 AM • Analysis verified against Apollo Lab standard range",
                            color = BruvoTextMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            // Chat Messages
            items(state.chatMessages, key = { it.id }) { msg ->
                if (msg.sender == MessageSender.USER) {
                    UserMessageBubble(msg)
                } else {
                    AiMessageCard(
                        msg = msg,
                        isSpeaking = isAudioSpeaking,
                        onToggleSpeak = { isAudioSpeaking = !isAudioSpeaking }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Quick Suggestion Chips Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SuggestionChip(
                text = "What food should I avoid?",
                onClick = { onSendMessage("What food should I avoid?") }
            )
            SuggestionChip(
                text = "Explain HbA1c",
                onClick = { onSendMessage("Explain HbA1c") }
            )
            SuggestionChip(
                text = "Amoxicillin & Metformin safety",
                onClick = { onSendMessage("Is Amoxicillin safe with Metformin?") }
            )
            SuggestionChip(
                text = "Share with Doctor",
                onClick = { onSendMessage("Please generate a summary to share with Dr. Sharma") }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Prompt Input Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(BruvoCardSurface)
                .border(1.dp, BruvoBorder, CircleShape)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Attachment Icon
            IconButton(
                onClick = { /* simulated attach */ },
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AttachFile,
                    contentDescription = "Attach Report",
                    tint = BruvoTextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Input TextField
            OutlinedTextField(
                value = promptInput,
                onValueChange = { promptInput = it },
                placeholder = {
                    Text(
                        text = "Ask anything about your reports...",
                        color = BruvoTextMuted,
                        fontSize = 13.sp
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_prompt_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = BruvoTextWhite,
                    unfocusedTextColor = BruvoTextWhite,
                    cursorColor = BruvoPrimaryTeal
                ),
                singleLine = true
            )

            // Mic Button (with pulse indicator if listening)
            IconButton(
                onClick = { isListening = !isListening },
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isListening) BruvoPrimaryTeal.copy(alpha = 0.25f) else Color.Transparent)
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Default.GraphicEq else Icons.Default.Mic,
                    contentDescription = "Voice Query",
                    tint = if (isListening) BruvoPrimaryTeal else BruvoTextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Submit Button
            IconButton(
                onClick = {
                    if (promptInput.isNotBlank()) {
                        onSendMessage(promptInput.trim())
                        promptInput = ""
                    }
                },
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(BruvoPrimaryTeal)
                    .testTag("ai_send_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = "Send",
                    tint = BruvoOnPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun FastingBloodSugarTrendCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(BruvoCardSurface)
            .border(1.dp, BruvoBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
            .testTag("fbs_trend_chart_card")
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Fasting Blood Sugar (FBS)",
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
                                text = "3-Mo Trend",
                                color = BruvoSecondaryCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = "Serum Glucose • Fasting 10 hrs",
                        color = BruvoTextMuted,
                        fontSize = 11.sp
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BruvoPrimaryTeal.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TrendingDown,
                            contentDescription = null,
                            tint = BruvoPrimaryTeal,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Improving (-20%)",
                            color = BruvoPrimaryTeal,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3 Month Stat Progression Tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MonthStatTile(
                    month = "Jun 2026",
                    value = "128",
                    status = "Elevated",
                    statusColor = BruvoErrorRed,
                    modifier = Modifier.weight(1f)
                )
                MonthStatTile(
                    month = "Jul 2026",
                    value = "118",
                    status = "Borderline",
                    statusColor = BruvoAmber,
                    modifier = Modifier.weight(1f)
                )
                MonthStatTile(
                    month = "Aug 2026",
                    value = "102",
                    status = "Near Optimal",
                    statusColor = BruvoPrimaryTeal,
                    modifier = Modifier.weight(1f),
                    isHighlighted = true
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Canvas Chart Rendering Curve with Dotted Target and Glow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Dotted Reference Line at y = 80 (Target 99 mg/dL)
                    val targetY = h * 0.75f
                    drawLine(
                        color = Color(0xFF3A4B5A),
                        start = Offset(0f, targetY),
                        end = Offset(w, targetY),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )

                    // Coordinates for the 3 points: Jun, Jul, Aug
                    val p1 = Offset(w * 0.12f, h * 0.22f) // 128
                    val p2 = Offset(w * 0.50f, h * 0.45f) // 118
                    val p3 = Offset(w * 0.88f, h * 0.72f) // 102

                    // Smooth Curved Path
                    val curvePath = Path().apply {
                        moveTo(p1.x, p1.y)
                        cubicTo(
                            (p1.x + p2.x) / 2, p1.y,
                            (p1.x + p2.x) / 2, p2.y,
                            p2.x, p2.y
                        )
                        cubicTo(
                            (p2.x + p3.x) / 2, p2.y,
                            (p2.x + p3.x) / 2, p3.y,
                            p3.x, p3.y
                        )
                    }

                    // Shaded gradient under curve
                    val fillPath = Path().apply {
                        addPath(curvePath)
                        lineTo(p3.x, h)
                        lineTo(p1.x, h)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                BruvoPrimaryTeal.copy(alpha = 0.35f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = h
                        )
                    )

                    // Main Stroke Line
                    drawPath(
                        path = curvePath,
                        color = BruvoPrimaryTeal,
                        style = Stroke(width = 7f)
                    )

                    // Point 1 (Jun - Red ring)
                    drawCircle(color = BruvoErrorRed, radius = 8f, center = p1)
                    drawCircle(color = BruvoVoidBg, radius = 4f, center = p1)

                    // Point 2 (Jul - Amber ring)
                    drawCircle(color = BruvoAmber, radius = 8f, center = p2)
                    drawCircle(color = BruvoVoidBg, radius = 4f, center = p2)

                    // Point 3 (Aug - Teal active glow ring)
                    drawCircle(color = BruvoPrimaryTeal.copy(alpha = 0.3f), radius = 18f, center = p3)
                    drawCircle(color = BruvoPrimaryTeal, radius = 10f, center = p3)
                    drawCircle(color = Color.White, radius = 4f, center = p3)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Normal Range Footnote
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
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
                        text = "Normal reference: 70 - 99 mg/dL",
                        color = BruvoTextMuted,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = "Safe Direction",
                    color = BruvoPrimaryTeal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun MonthStatTile(
    month: String,
    value: String,
    status: String,
    statusColor: Color,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isHighlighted) BruvoPrimaryTeal.copy(alpha = 0.15f)
                else BruvoCardSurfaceElevated
            )
            .border(
                1.dp,
                if (isHighlighted) BruvoPrimaryTeal.copy(alpha = 0.5f) else BruvoBorder,
                RoundedCornerShape(12.dp)
            )
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = month,
            color = BruvoTextMuted,
            fontSize = 10.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = statusColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = status,
            color = statusColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun UserMessageBubble(msg: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                .background(BruvoCardSurfaceElevated)
                .border(1.dp, BruvoBorder, RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                .padding(14.dp)
        ) {
            Column {
                Text(
                    text = msg.text,
                    color = BruvoTextWhite,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = msg.timestamp,
                    color = BruvoTextMuted,
                    fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
private fun AiMessageCard(
    msg: ChatMessage,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // AI Avatar
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(BruvoPrimaryTeal)
        ) {
            Icon(
                imageVector = Icons.Default.Science,
                contentDescription = null,
                tint = BruvoOnPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                .background(BruvoCardSurface)
                .border(1.dp, BruvoBorder, RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "ClinicAI Assistant",
                            color = BruvoTextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(BruvoPrimaryTeal.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "CLINICAL AI",
                                color = BruvoPrimaryTeal,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleSpeak,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.GraphicEq else Icons.Default.VolumeUp,
                            contentDescription = "Speak",
                            tint = if (isSpeaking) BruvoPrimaryTeal else BruvoTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = msg.text,
                    color = BruvoTextWhite,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )

                if (msg.bulletPoints.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    msg.bulletPoints.forEach { point ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BruvoCardSurfaceElevated)
                                .padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = BruvoPrimaryTeal,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = point,
                                color = BruvoTextWhite,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }

                msg.disclaimer?.let { disc ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(BruvoAmber.copy(alpha = 0.1f))
                            .border(1.dp, BruvoAmber.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = BruvoAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = disc,
                            color = BruvoAmber,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionChip(
    text: String,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(CircleShape)
            .background(BruvoCardSurfaceElevated)
            .border(1.dp, BruvoBorder, CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = BruvoSecondaryCyan,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

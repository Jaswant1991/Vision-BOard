package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.FormatUtils
import com.example.model.ChatMessage
import com.example.ui.theme.*

@Composable
fun AiCoachScreen(
    isHindi: Boolean,
    activeYear: Int = FormatUtils.currentYear(),
    messages: List<ChatMessage>,
    streamingText: String?,
    isLoading: Boolean,
    errorMessage: String?,
    onSendMessage: (String) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = remember(isHindi, activeYear) {
        if (isHindi) {
            listOf(
                "मेरा $activeYear का Personal Manifesto बनाओ।",
                "मैं अपनी Salary से Saving कैसे बढ़ाऊं?",
                "मेरे Financial Goal का Monthly Action Plan बनाओ।",
                "मेरी Daily Routine बेहतर बनाओ।",
                "मेरे Pending Goals और अगले कदम बताओ।",
                "मुझे Discipline बनाने में मदद करो।"
            )
        } else {
            listOf(
                "Create my $activeYear Personal Manifesto.",
                "How can I increase my monthly ₹ savings?",
                "Build a Monthly Action Plan for my Financial Goal.",
                "Optimize my Morning & Evening Daily Routine.",
                "Review my pending goals and suggest next steps.",
                "Help me build daily habit discipline."
            )
        }
    }

    LaunchedEffect(messages.size, streamingText) {
        val total = messages.size + (if (streamingText != null) 1 else 0)
        if (total > 0) listState.animateScrollToItem(total - 1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ai_coach_screen")
    ) {
        Surface(
            color = DeepNavy,
            contentColor = SoftWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.SmartToy, contentDescription = null, tint = LuxuryGoldBright)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("My Dream Life AI Coach", style = MaterialTheme.typography.titleMedium, color = LuxuryGoldBright)
                    Text(
                        if (isHindi) "$activeYear स्मार्ट गोल, फाइनेंस और अनुशासन मार्गदर्शक" else "$activeYear SMART Goal, Habit & Financial Planning Assistant",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        // Quick Prompt Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickPrompts.forEach { prompt ->
                SuggestionChip(
                    onClick = { onSendMessage(prompt) },
                    label = { Text(prompt, maxLines = 1) },
                    enabled = !isLoading
                )
            }
        }

        if (errorMessage != null) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubble(isUser = msg.isUser, text = msg.text)
            }
            if (isLoading && streamingText != null) {
                item(key = "streaming") {
                    ChatBubble(
                        isUser = false,
                        text = streamingText.ifBlank { if (isHindi) "विचार कर रहा हूं..." else "Thinking..." }
                    )
                }
            }
        }

        Surface(tonalElevation = 3.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text(if (isHindi) "AI Coach से पूछें..." else "Ask My Dream Life AI Coach...") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_coach_input"),
                    maxLines = 3
                )
                FilledIconButton(
                    onClick = {
                        val txt = inputText
                        inputText = ""
                        onSendMessage(txt)
                    },
                    enabled = inputText.isNotBlank() && !isLoading,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_coach_send")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(isUser: Boolean, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

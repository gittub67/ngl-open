package com.nglopen.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nglopen.app.model.AnonymousMessage
import com.nglopen.app.util.StoryCardRenderer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    state: NglUiState,
    onRefresh: () -> Unit,
    onOpenMessage: (AnonymousMessage) -> Unit,
    onCloseMessage: () -> Unit,
    onSaveReply: (String, String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onBlockSender: (String) -> Unit
) {
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Inbox (${state.messages.size})",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                )
                Text(
                    text = "${state.unreadCount} unread • Unlimited & Hints Free",
                    fontSize = 12.sp,
                    color = Color(0xFFEC4899),
                    fontWeight = FontWeight.SemiBold
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh Inbox")
            }
        }

        if (state.messages.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("💌", fontSize = 48.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("No messages yet", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Share your link on Play tab or send a test message!", color = Color(0xFF6B7280))
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.messages, key = { it.id }) { msg ->
                    InboxEnvelopeCard(message = msg, onClick = { onOpenMessage(msg) })
                }
            }
        }
    }

    val selected = state.selectedMessage
    if (selected != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var replyDraft by remember(selected.id) { mutableStateOf(selected.replyText) }
        var showHints by remember(selected.id) { mutableStateOf(false) }

        ModalBottomSheet(
            onDismissRequest = onCloseMessage,
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Anonymous Message", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    IconButton(onClick = onCloseMessage) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                // Q&A Card Preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(state.selectedTheme.startColor),
                                    Color(state.selectedTheme.endColor)
                                )
                            )
                        )
                        .padding(16.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = selected.promptText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFEC4899)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = selected.text,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111827)
                            )
                        }
                    }
                }

                // Free Unlimited "Who Sent This?" Hints
                Button(
                    onClick = { showHints = !showHints },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (showHints) "Hide Sender Hints" else "Who Sent This? (Free Hint)",
                        fontWeight = FontWeight.Bold
                    )
                }

                if (showHints) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F3FF))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Sender Hints (Unlocked Free)", fontWeight = FontWeight.Bold, color = Color(0xFF5B21B6))
                            Text("Device: ${selected.hints.device}")
                            Text("OS: ${selected.hints.os}")
                            Text("Client/App: ${selected.hints.browser}")
                            Text("Approx. Region: ${selected.hints.region}")
                            Text("Timezone: ${selected.hints.timezone}")
                            Text("Sender ID: #${selected.hints.senderHash}")
                            val timeStr = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                                .format(Date(selected.createdAt))
                            Text("Received: $timeStr")
                        }
                    }
                }

                // Reply & Share to Story
                OutlinedTextField(
                    value = replyDraft,
                    onValueChange = {
                        replyDraft = it
                        onSaveReply(selected.id, it)
                    },
                    label = { Text("Your reply (for Story card)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    maxLines = 3
                )

                Button(
                    onClick = {
                        StoryCardRenderer.renderAndShareReplyCard(
                            context = context,
                            promptText = selected.promptText,
                            questionText = selected.text,
                            replyText = replyDraft,
                            theme = state.selectedTheme
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Share Reply to Story", fontWeight = FontWeight.Bold)
                }

                // Safety Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onBlockSender(selected.hints.senderHash) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Block Sender")
                    }
                    OutlinedButton(
                        onClick = { onDeleteMessage(selected.id) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Delete")
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun InboxEnvelopeCard(
    message: AnonymousMessage,
    onClick: () -> Unit
) {
    val bgBrush = if (!message.isRead) {
        Brush.linearGradient(listOf(Color(0xFFEC4899), Color(0xFFF97316)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFF3F4F6), Color(0xFFE5E7EB)))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bgBrush)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        if (!message.isRead) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("💌", fontSize = 36.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Tap to open!",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = message.text,
                    color = Color(0xFF111827),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "#${message.hints.senderHash} • Hint ready",
                    color = Color(0xFF6B7280),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

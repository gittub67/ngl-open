package com.nglopen.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nglopen.app.data.PromptCatalog
import com.nglopen.app.model.CardTheme
import com.nglopen.app.model.GamePrompt
import com.nglopen.app.util.StoryCardRenderer

@Composable
fun PlayScreen(
    state: NglUiState,
    onSelectGame: (GamePrompt) -> Unit,
    onCustomPromptChange: (String) -> Unit,
    onRollDice: () -> Unit,
    onSelectTheme: (CardTheme) -> Unit,
    onSimulateFriendSend: (String) -> Unit
) {
    val context = LocalContext.current
    var testMessage by remember { mutableStateOf("") }
    val gradient = Brush.linearGradient(
        listOf(
            Color(state.selectedTheme.startColor),
            Color(state.selectedTheme.midColor),
            Color(state.selectedTheme.endColor)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Unlocked Game Modes Strip
        Text(
            text = "All Games Unlocked (Free)",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Color(0xFF374151)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PromptCatalog.games.forEach { game ->
                val selected = game.id == state.selectedGame.id
                AssistChip(
                    onClick = { onSelectGame(game) },
                    label = { Text("${game.emoji} ${game.id.replace('-', ' ')}") },
                    border = if (selected) {
                        androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFEC4899))
                    } else null
                )
            }
        }

        // Main Prompt Card (NGL Play Card)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(gradient)
                .padding(18.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(state.profile.avatarEmoji, fontSize = 24.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "@${state.profile.username}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF111827)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = state.customPromptText,
                        onValueChange = onCustomPromptChange,
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        maxLines = 3
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${state.selectedGame.emoji} ${state.selectedGame.badge}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFEC4899)
                        )
                        IconButton(onClick = onRollDice) {
                            Icon(
                                imageVector = Icons.Default.Casino,
                                contentDescription = "Random prompt",
                                tint = Color(0xFF111827)
                            )
                        }
                    }
                }
            }
        }

        // Theme Picker
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Theme:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            PromptCatalog.themes.forEach { theme ->
                val active = theme.id == state.selectedTheme.id
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(theme.startColor), Color(theme.endColor))
                            )
                        )
                        .border(
                            width = if (active) 2.5.dp else 0.dp,
                            color = if (active) Color(0xFF111827) else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { onSelectTheme(theme) }
                )
            }
        }

        // Step 1: Copy Link
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Step 1: Copy your link",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = state.shareLink,
                    fontSize = 13.sp,
                    color = Color(0xFF6B7280)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("NGL Link", state.shareLink))
                        Toast.makeText(context, "Link copied!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Copy Link", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Step 2: Share Story Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Step 2: Share to ${state.profile.platform} Story",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        StoryCardRenderer.renderAndSharePromptCard(
                            context = context,
                            username = state.profile.username,
                            avatarEmoji = state.profile.avatarEmoji,
                            promptText = state.customPromptText,
                            linkUrl = state.shareLink,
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
                    Text("Share Story Card", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Quick In-App Test Simulator
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Test Mode: Simulate Friend Message",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = testMessage,
                    onValueChange = { testMessage = it },
                    placeholder = { Text(state.selectedGame.sampleQuestions.firstOrNull() ?: "Type a test message...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            testMessage = state.selectedGame.sampleQuestions.randomOrNull() ?: "hey!"
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text("Sample")
                    }
                    Button(
                        onClick = {
                            if (testMessage.isNotBlank()) {
                                onSimulateFriendSend(testMessage)
                                testMessage = ""
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111827))
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Send Test")
                    }
                }
            }
        }
    }
}

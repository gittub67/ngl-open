package com.nglopen.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: NglUiState,
    onAddHiddenWord: (String) -> Unit,
    onRemoveHiddenWord: (String) -> Unit,
    onUnblockSender: (String) -> Unit,
    onSaveServerConfig: (serverUrl: String, offlineMode: Boolean) -> Unit
) {
    var wordInput by remember { mutableStateOf("") }
    var serverInput by remember(state.profile.serverUrl) { mutableStateOf(state.profile.serverUrl) }
    var offlineToggle by remember(state.profile.offlineMode) { mutableStateOf(state.profile.offlineMode) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Unlocked Status Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF2F8))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "NGL Open • All Features Unlocked",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = Color(0xFFBE185D)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Unlimited inbox, all Pro game modes, unlimited sender hints, and custom themes are 100% free with no subscriptions or paywalls.",
                    fontSize = 13.sp,
                    color = Color(0xFF831843)
                )
            }
        }

        // Backend / Offline Mode Settings
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Backend & Sync", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Offline / Demo Mode", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Use local storage & simulator without a running server",
                            fontSize = 12.sp,
                            color = Color(0xFF6B7280)
                        )
                    }
                    Switch(
                        checked = offlineToggle,
                        onCheckedChange = {
                            offlineToggle = it
                            onSaveServerConfig(serverInput, it)
                        }
                    )
                }

                OutlinedTextField(
                    value = serverInput,
                    onValueChange = { serverInput = it },
                    label = { Text("Self-hosted backend URL") },
                    placeholder = { Text("https://ngl-open-backend.onrender.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Button(
                    onClick = { onSaveServerConfig(serverInput, offlineToggle) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111827))
                ) {
                    Text("Save & Sync", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Hidden Words Filter
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Hidden Words Filter", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    text = "Messages containing any of these words are automatically hidden from your inbox.",
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = wordInput,
                        onValueChange = { wordInput = it },
                        label = { Text("Add word or phrase") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    IconButton(onClick = {
                        if (wordInput.isNotBlank()) {
                            onAddHiddenWord(wordInput)
                            wordInput = ""
                        }
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Add word")
                    }
                }
                if (state.profile.hiddenWords.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.profile.hiddenWords.forEach { word ->
                            InputChip(
                                selected = false,
                                onClick = { onRemoveHiddenWord(word) },
                                label = { Text(word) },
                                trailingIcon = {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        // Blocked Senders
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Blocked Senders (${state.profile.blockedSenders.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                if (state.profile.blockedSenders.isEmpty()) {
                    Text("No blocked senders.", fontSize = 13.sp, color = Color(0xFF6B7280))
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.profile.blockedSenders.forEach { hash ->
                            InputChip(
                                selected = false,
                                onClick = { onUnblockSender(hash) },
                                label = { Text("Unblock #$hash") },
                                trailingIcon = {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Unblock",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

package com.nglopen.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nglopen.app.ui.InboxScreen
import com.nglopen.app.ui.NglViewModel
import com.nglopen.app.ui.OnboardingScreen
import com.nglopen.app.ui.PlayScreen
import com.nglopen.app.ui.SettingsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                NglOpenApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NglOpenApp(vm: NglViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusBanner) {
        val msg = state.statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearBanner()
        }
    }

    if (state.profile.username.isBlank()) {
        OnboardingScreen(onComplete = vm::completeOnboarding)
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                        Text(
                            text = "${state.profile.avatarEmoji} @${state.profile.username}",
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "PRO UNLOCKED • UNLIMITED",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFEC4899),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Play") },
                    label = { Text("Play") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (state.unreadCount > 0) {
                                    Badge { Text("${state.unreadCount}") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Email, contentDescription = "Inbox")
                        }
                    },
                    label = { Text("Inbox") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Shield, contentDescription = "Safety") },
                    label = { Text("Safety") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> PlayScreen(
                    state = state,
                    onSelectGame = vm::selectGame,
                    onCustomPromptChange = vm::updateCustomPrompt,
                    onRollDice = vm::rollDicePrompt,
                    onSelectTheme = vm::selectTheme,
                    onSimulateFriendSend = vm::simulateFriendMessage
                )
                1 -> InboxScreen(
                    state = state,
                    onRefresh = vm::refreshInbox,
                    onOpenMessage = vm::openMessage,
                    onCloseMessage = vm::closeMessageDetail,
                    onSaveReply = vm::saveReply,
                    onDeleteMessage = vm::deleteMessage,
                    onBlockSender = vm::blockSender
                )
                2 -> SettingsScreen(
                    state = state,
                    onAddHiddenWord = vm::addHiddenWord,
                    onRemoveHiddenWord = vm::removeHiddenWord,
                    onUnblockSender = vm::unblockSender,
                    onSaveServerConfig = vm::updateServerConfig
                )
            }
        }
    }
}

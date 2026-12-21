package com.nglopen.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nglopen.app.model.AppThemeMode
import com.nglopen.app.ui.InboxScreen
import com.nglopen.app.ui.NglViewModel
import com.nglopen.app.ui.OnboardingScreen
import com.nglopen.app.ui.PlayScreen
import com.nglopen.app.ui.SafetyScreen
import com.nglopen.app.ui.SettingsScreen
import com.nglopen.app.util.DisplayRefreshHelper
import kotlinx.coroutines.launch

private val LightColors = lightColorScheme(
    primary = Color(0xFFEC4899),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFDF2F8),
    onPrimaryContainer = Color(0xFF831843),
    secondary = Color(0xFFF97316),
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF3F4F6),
    onSurface = Color(0xFF111827),
    onSurfaceVariant = Color(0xFF4B5563)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFF472B6),
    onPrimary = Color(0xFF111827),
    primaryContainer = Color(0xFF500724),
    onPrimaryContainer = Color(0xFFFCE7F3),
    secondary = Color(0xFFFB923C),
    background = Color(0xFF0B0F19),
    surface = Color(0xFF111827),
    surfaceVariant = Color(0xFF1F2937),
    onSurface = Color(0xFFF9FAFB),
    onSurfaceVariant = Color(0xFF9CA3AF)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: NglViewModel = viewModel()
            val state by vm.uiState.collectAsState()
            val isDark = when (state.profile.themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    }
                )
            }

            val activity = LocalContext.current as? Activity
            LaunchedEffect(state.profile.targetFps) {
                if (activity != null) {
                    DisplayRefreshHelper.applyPreferredFps(activity, state.profile.targetFps)
                }
            }

            MaterialTheme(colorScheme = if (isDark) DarkColors else LightColors) {
                NglOpenApp(vm)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NglOpenApp(vm: NglViewModel) {
    val state by vm.uiState.collectAsState()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })
    val scope = rememberCoroutineScope()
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
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${state.profile.avatarEmoji} @${state.profile.username}",
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "PRO UNLOCKED • ${state.profile.targetFps} FPS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                val tabs = listOf(
                    Triple(0, "Play", Icons.Default.PlayArrow),
                    Triple(1, "Inbox", Icons.Default.Email),
                    Triple(2, "Safety", Icons.Default.Shield),
                    Triple(3, "Settings", Icons.Default.Settings)
                )
                tabs.forEach { (index, label, icon) ->
                    NavigationBarItem(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = index,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        },
                        icon = {
                            if (index == 1) {
                                BadgedBox(
                                    badge = {
                                        if (state.unreadCount > 0) {
                                            Badge { Text("${state.unreadCount}") }
                                        }
                                    }
                                ) {
                                    Icon(icon, contentDescription = label)
                                }
                            } else {
                                Icon(icon, contentDescription = label)
                            }
                        },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 2,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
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
                    2 -> SafetyScreen(
                        state = state,
                        onAddHiddenWord = vm::addHiddenWord,
                        onRemoveHiddenWord = vm::removeHiddenWord,
                        onUnblockSender = vm::unblockSender
                    )
                    3 -> SettingsScreen(
                        state = state,
                        onSelectThemeMode = vm::setThemeMode,
                        onSelectTargetFps = vm::setTargetFps,
                        onSaveServerConfig = vm::updateServerConfig
                    )
                }
            }
        }
    }
}

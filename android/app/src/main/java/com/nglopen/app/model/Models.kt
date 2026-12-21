package com.nglopen.app.model

data class GamePrompt(
    val id: String,
    val title: String,
    val emoji: String,
    val badge: String,
    val sampleQuestions: List<String>
)

data class CardTheme(
    val id: String,
    val name: String,
    val startColor: Long,
    val midColor: Long,
    val endColor: Long
)

data class SenderHints(
    val senderHash: String,
    val device: String,
    val os: String,
    val browser: String,
    val timezone: String,
    val region: String
)

data class AnonymousMessage(
    val id: String,
    val gameId: String,
    val promptText: String,
    val text: String,
    val isRead: Boolean,
    val createdAt: Long,
    val hints: SenderHints,
    val replyText: String = ""
)

enum class AppThemeMode {
    SYSTEM, LIGHT, DARK
}

data class UserProfile(
    val username: String = "",
    val avatarEmoji: String = "😎",
    val platform: String = "Instagram",
    val serverUrl: String = "https://ngl-open-backend.onrender.com",
    val offlineMode: Boolean = false,
    val hiddenWords: List<String> = emptyList(),
    val blockedSenders: List<String> = emptyList(),
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val targetFps: Int = 120
)

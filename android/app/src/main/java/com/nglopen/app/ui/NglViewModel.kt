package com.nglopen.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nglopen.app.data.NglRepository
import com.nglopen.app.data.PromptCatalog
import com.nglopen.app.model.AnonymousMessage
import com.nglopen.app.model.AppThemeMode
import com.nglopen.app.model.CardTheme
import com.nglopen.app.model.GamePrompt
import com.nglopen.app.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NglUiState(
    val profile: UserProfile = UserProfile(),
    val selectedGame: GamePrompt = PromptCatalog.games.first(),
    val customPromptText: String = PromptCatalog.games.first().title,
    val selectedTheme: CardTheme = PromptCatalog.themes.first(),
    val messages: List<AnonymousMessage> = emptyList(),
    val selectedMessage: AnonymousMessage? = null,
    val isSyncing: Boolean = false,
    val statusBanner: String? = null
) {
    val shareLink: String
        get() {
            val handle = profile.username.ifBlank { "yourname" }
            val base = profile.serverUrl.trimEnd('/')
            return "$base/$handle/${selectedGame.id}"
        }

    val unreadCount: Int
        get() = messages.count { !it.isRead }
}

class NglViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = NglRepository(application)

    private val _uiState = MutableStateFlow(
        NglUiState(
            profile = repo.loadProfile(),
            messages = repo.filterLocal(repo.loadLocalMessages(), repo.loadProfile())
        )
    )
    val uiState: StateFlow<NglUiState> = _uiState.asStateFlow()

    init {
        refreshInbox()
    }

    fun completeOnboarding(username: String, avatarEmoji: String, platform: String) {
        val cleaned = username.trim().lowercase().removePrefix("@").replace(Regex("[^a-z0-9._-]"), "")
        if (cleaned.isBlank()) return
        val updated = _uiState.value.profile.copy(
            username = cleaned,
            avatarEmoji = avatarEmoji,
            platform = platform
        )
        repo.saveProfile(updated)
        _uiState.update { it.copy(profile = updated) }
        viewModelScope.launch {
            repo.syncProfileToServer(updated)
            refreshInbox()
        }
    }

    fun selectGame(game: GamePrompt) {
        _uiState.update {
            it.copy(selectedGame = game, customPromptText = game.title)
        }
    }

    fun updateCustomPrompt(text: String) {
        _uiState.update { it.copy(customPromptText = text) }
    }

    fun rollDicePrompt() {
        val randomGame = PromptCatalog.games.random()
        _uiState.update {
            it.copy(selectedGame = randomGame, customPromptText = randomGame.title)
        }
    }

    fun selectTheme(theme: CardTheme) {
        _uiState.update { it.copy(selectedTheme = theme) }
    }

    fun refreshInbox() {
        val profile = _uiState.value.profile
        if (profile.username.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, statusBanner = null) }
            val result = repo.fetchInbox(profile)
            result.onSuccess { list ->
                _uiState.update { it.copy(messages = list, isSyncing = false) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        statusBanner = "Sync failed (${err.message ?: "offline"}) — showing local inbox"
                    )
                }
            }
        }
    }

    fun openMessage(message: AnonymousMessage) {
        _uiState.update { state ->
            val updatedList = state.messages.map {
                if (it.id == message.id) it.copy(isRead = true) else it
            }
            state.copy(
                messages = updatedList,
                selectedMessage = message.copy(isRead = true)
            )
        }
        viewModelScope.launch {
            repo.markRead(_uiState.value.profile, message.id)
        }
    }

    fun closeMessageDetail() {
        _uiState.update { it.copy(selectedMessage = null) }
    }

    fun saveReply(messageId: String, replyText: String) {
        val updated = _uiState.value.messages.map {
            if (it.id == messageId) it.copy(replyText = replyText) else it
        }
        repo.saveLocalMessages(updated)
        _uiState.update {
            it.copy(
                messages = updated,
                selectedMessage = it.selectedMessage?.copy(replyText = replyText)
            )
        }
    }

    fun deleteMessage(messageId: String) {
        val updated = _uiState.value.messages.filterNot { it.id == messageId }
        _uiState.update { it.copy(messages = updated, selectedMessage = null) }
        viewModelScope.launch {
            repo.deleteMessage(_uiState.value.profile, messageId)
        }
    }

    fun blockSender(senderHash: String) {
        val profile = _uiState.value.profile
        if (senderHash in profile.blockedSenders) return
        val updatedProfile = profile.copy(blockedSenders = profile.blockedSenders + senderHash)
        repo.saveProfile(updatedProfile)
        val filtered = repo.filterLocal(_uiState.value.messages, updatedProfile)
        _uiState.update {
            it.copy(
                profile = updatedProfile,
                messages = filtered,
                selectedMessage = null,
                statusBanner = "Blocked sender #$senderHash"
            )
        }
        viewModelScope.launch {
            repo.blockSender(updatedProfile, senderHash)
        }
    }

    fun unblockSender(senderHash: String) {
        val profile = _uiState.value.profile
        val updatedProfile = profile.copy(blockedSenders = profile.blockedSenders - senderHash)
        repo.saveProfile(updatedProfile)
        _uiState.update { it.copy(profile = updatedProfile) }
        viewModelScope.launch {
            repo.unblockSender(updatedProfile, senderHash)
            refreshInbox()
        }
    }

    fun addHiddenWord(word: String) {
        val clean = word.trim().lowercase()
        if (clean.isBlank()) return
        val profile = _uiState.value.profile
        if (clean in profile.hiddenWords) return
        val updatedProfile = profile.copy(hiddenWords = profile.hiddenWords + clean)
        repo.saveProfile(updatedProfile)
        val filtered = repo.filterLocal(_uiState.value.messages, updatedProfile)
        _uiState.update { it.copy(profile = updatedProfile, messages = filtered) }
        viewModelScope.launch {
            repo.syncProfileToServer(updatedProfile)
        }
    }

    fun removeHiddenWord(word: String) {
        val profile = _uiState.value.profile
        val updatedProfile = profile.copy(hiddenWords = profile.hiddenWords - word)
        repo.saveProfile(updatedProfile)
        _uiState.update { it.copy(profile = updatedProfile) }
        viewModelScope.launch {
            repo.syncProfileToServer(updatedProfile)
            refreshInbox()
        }
    }

    fun updateServerConfig(serverUrl: String, offlineMode: Boolean) {
        val updated = _uiState.value.profile.copy(
            serverUrl = serverUrl.trim().trimEnd('/'),
            offlineMode = offlineMode
        )
        repo.saveProfile(updated)
        _uiState.update { it.copy(profile = updated, statusBanner = null) }
        viewModelScope.launch {
            repo.syncProfileToServer(updated)
            refreshInbox()
        }
    }

    fun simulateFriendMessage(text: String) {
        val state = _uiState.value
        val trimmed = text.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            repo.sendAnonymousMessage(
                profile = state.profile,
                gameId = state.selectedGame.id,
                promptText = state.customPromptText,
                text = trimmed
            )
            refreshInbox()
            _uiState.update { it.copy(statusBanner = "New anonymous message delivered to Inbox!") }
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        val updated = _uiState.value.profile.copy(themeMode = mode)
        repo.saveProfile(updated)
        _uiState.update { it.copy(profile = updated) }
    }

    fun setTargetFps(fps: Int) {
        val updated = _uiState.value.profile.copy(targetFps = fps)
        repo.saveProfile(updated)
        _uiState.update {
            it.copy(
                profile = updated,
                statusBanner = "Display refresh target set to ${fps} FPS"
            )
        }
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }
}

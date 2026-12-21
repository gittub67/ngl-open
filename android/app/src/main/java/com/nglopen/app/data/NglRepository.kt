package com.nglopen.app.data

import android.content.Context
import com.nglopen.app.model.AnonymousMessage
import com.nglopen.app.model.AppThemeMode
import com.nglopen.app.model.SenderHints
import com.nglopen.app.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit

class NglRepository(context: Context) {
    private val prefs = context.getSharedPreferences("ngl_open_prefs", Context.MODE_PRIVATE)
    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    fun loadProfile(): UserProfile {
        val raw = prefs.getString("profile", null) ?: return UserProfile()
        return try {
            val obj = JSONObject(raw)
            val themeName = obj.optString("themeMode", AppThemeMode.SYSTEM.name)
            val parsedTheme = runCatching { AppThemeMode.valueOf(themeName) }.getOrDefault(AppThemeMode.SYSTEM)
            UserProfile(
                username = obj.optString("username", ""),
                avatarEmoji = obj.optString("avatarEmoji", "😎"),
                platform = obj.optString("platform", "Instagram"),
                serverUrl = obj.optString("serverUrl", "https://ngl-open-backend.onrender.com"),
                offlineMode = obj.optBoolean("offlineMode", false),
                hiddenWords = obj.optJSONArray("hiddenWords").toStringList(),
                blockedSenders = obj.optJSONArray("blockedSenders").toStringList(),
                themeMode = parsedTheme,
                targetFps = obj.optInt("targetFps", 120)
            )
        } catch (_: Exception) {
            UserProfile()
        }
    }

    fun saveProfile(profile: UserProfile) {
        val obj = JSONObject().apply {
            put("username", profile.username)
            put("avatarEmoji", profile.avatarEmoji)
            put("platform", profile.platform)
            put("serverUrl", profile.serverUrl.trimEnd('/'))
            put("offlineMode", profile.offlineMode)
            put("hiddenWords", JSONArray(profile.hiddenWords))
            put("blockedSenders", JSONArray(profile.blockedSenders))
            put("themeMode", profile.themeMode.name)
            put("targetFps", profile.targetFps)
        }
        prefs.edit().putString("profile", obj.toString()).apply()
    }

    fun loadLocalMessages(): List<AnonymousMessage> {
        val raw = prefs.getString("messages", null)
        if (raw == null) {
            val seeded = seedDemoMessages()
            saveLocalMessages(seeded)
            return seeded
        }
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i -> arr.getJSONObject(i).toMessage() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveLocalMessages(messages: List<AnonymousMessage>) {
        val arr = JSONArray()
        messages.forEach { arr.put(it.toJson()) }
        prefs.edit().putString("messages", arr.toString()).apply()
    }

    suspend fun syncProfileToServer(profile: UserProfile): Result<Unit> = withContext(Dispatchers.IO) {
        if (profile.offlineMode || profile.username.isBlank()) return@withContext Result.success(Unit)
        runCatching {
            val bodyObj = JSONObject().apply {
                put("avatarEmoji", profile.avatarEmoji)
                put("platform", profile.platform)
                put("hiddenWords", JSONArray(profile.hiddenWords))
            }
            val req = Request.Builder()
                .url("${profile.serverUrl.trimEnd('/')}/api/users/${profile.username}/profile")
                .put(bodyObj.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Server returned ${resp.code}")
            }
        }
    }

    suspend fun fetchInbox(profile: UserProfile): Result<List<AnonymousMessage>> = withContext(Dispatchers.IO) {
        if (profile.offlineMode || profile.username.isBlank()) {
            return@withContext Result.success(filterLocal(loadLocalMessages(), profile))
        }
        runCatching {
            val req = Request.Builder()
                .url("${profile.serverUrl.trimEnd('/')}/api/inbox/${profile.username}")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Server returned ${resp.code}")
                val body = resp.body?.string() ?: "{}"
                val root = JSONObject(body)
                val arr = root.optJSONArray("messages") ?: JSONArray()
                val localReplies = loadLocalMessages().associate { it.id to it.replyText }
                val list = (0 until arr.length()).map { i ->
                    val msg = arr.getJSONObject(i).toMessage()
                    msg.copy(replyText = localReplies[msg.id] ?: msg.replyText)
                }
                saveLocalMessages(list)
                list
            }
        }
    }

    suspend fun sendAnonymousMessage(
        profile: UserProfile,
        gameId: String,
        promptText: String,
        text: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (profile.offlineMode) {
            val newMsg = AnonymousMessage(
                id = UUID.randomUUID().toString(),
                gameId = gameId,
                promptText = promptText,
                text = text,
                isRead = false,
                createdAt = System.currentTimeMillis(),
                hints = SenderHints(
                    senderHash = UUID.randomUUID().toString().take(8),
                    device = listOf("Pixel 8", "iPhone 15 Pro", "Galaxy S24", "OnePlus 12").random(),
                    os = listOf("Android 15", "iOS 18.1", "Android 14").random(),
                    browser = listOf("Instagram In-App", "Chrome Mobile", "Safari").random(),
                    timezone = java.util.TimeZone.getDefault().id,
                    region = listOf("Mumbai, IN", "Bengaluru, IN", "Delhi, IN", "Local Simulator").random()
                )
            )
            val updated = listOf(newMsg) + loadLocalMessages()
            saveLocalMessages(updated)
            return@withContext Result.success(Unit)
        }

        runCatching {
            val payload = JSONObject().apply {
                put("recipient", profile.username)
                put("gameId", gameId)
                put("promptText", promptText)
                put("text", text)
                put("timezone", java.util.TimeZone.getDefault().id)
            }
            val req = Request.Builder()
                .url("${profile.serverUrl.trimEnd('/')}/api/messages")
                .post(payload.toString().toRequestBody(jsonMedia))
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Server returned ${resp.code}")
            }
        }
    }

    suspend fun markRead(profile: UserProfile, messageId: String) = withContext(Dispatchers.IO) {
        val updated = loadLocalMessages().map {
            if (it.id == messageId) it.copy(isRead = true) else it
        }
        saveLocalMessages(updated)

        if (!profile.offlineMode) {
            runCatching {
                val req = Request.Builder()
                    .url("${profile.serverUrl.trimEnd('/')}/api/messages/$messageId/read")
                    .patch("{}".toRequestBody(jsonMedia))
                    .build()
                client.newCall(req).execute().close()
            }
        }
    }

    suspend fun deleteMessage(profile: UserProfile, messageId: String) = withContext(Dispatchers.IO) {
        val updated = loadLocalMessages().filterNot { it.id == messageId }
        saveLocalMessages(updated)

        if (!profile.offlineMode) {
            runCatching {
                val req = Request.Builder()
                    .url("${profile.serverUrl.trimEnd('/')}/api/messages/$messageId")
                    .delete()
                    .build()
                client.newCall(req).execute().close()
            }
        }
    }

    suspend fun blockSender(profile: UserProfile, senderHash: String) = withContext(Dispatchers.IO) {
        if (!profile.offlineMode && profile.username.isNotBlank()) {
            runCatching {
                val payload = JSONObject().apply { put("senderHash", senderHash) }
                val req = Request.Builder()
                    .url("${profile.serverUrl.trimEnd('/')}/api/users/${profile.username}/block")
                    .post(payload.toString().toRequestBody(jsonMedia))
                    .build()
                client.newCall(req).execute().close()
            }
        }
    }

    suspend fun unblockSender(profile: UserProfile, senderHash: String) = withContext(Dispatchers.IO) {
        if (!profile.offlineMode && profile.username.isNotBlank()) {
            runCatching {
                val req = Request.Builder()
                    .url("${profile.serverUrl.trimEnd('/')}/api/users/${profile.username}/block/$senderHash")
                    .delete()
                    .build()
                client.newCall(req).execute().close()
            }
        }
    }

    fun filterLocal(messages: List<AnonymousMessage>, profile: UserProfile): List<AnonymousMessage> {
        val blocked = profile.blockedSenders.toSet()
        val hidden = profile.hiddenWords.map { it.lowercase() }
        return messages
            .filterNot { it.hints.senderHash in blocked }
            .filterNot { msg -> hidden.any { w -> msg.text.lowercase().contains(w) } }
            .sortedByDescending { it.createdAt }
    }

    private fun seedDemoMessages(): List<AnonymousMessage> {
        val now = System.currentTimeMillis()
        return listOf(
            AnonymousMessage(
                id = "demo-1",
                gameId = "ask-me-anything",
                promptText = "send me anonymous messages!",
                text = "honestly your vibe is immaculate, drop your playlist pls 🔥",
                isRead = false,
                createdAt = now - 1000L * 60 * 14,
                hints = SenderHints(
                    senderHash = "a8f19c22",
                    device = "iPhone 15 Pro",
                    os = "iOS 18.1",
                    browser = "Instagram In-App",
                    timezone = "Asia/Kolkata",
                    region = "Mumbai, IN"
                )
            ),
            AnonymousMessage(
                id = "demo-2",
                gameId = "three-words",
                promptText = "3 words to describe me",
                text = "chaotic, hilarious, loyal",
                isRead = false,
                createdAt = now - 1000L * 60 * 52,
                hints = SenderHints(
                    senderHash = "d42e77b1",
                    device = "Pixel 8",
                    os = "Android 15",
                    browser = "Chrome Mobile",
                    timezone = "Asia/Kolkata",
                    region = "Bengaluru, IN"
                )
            ),
            AnonymousMessage(
                id = "demo-3",
                gameId = "confessions",
                promptText = "tell me a secret / confession",
                text = "i actually looked forward to seeing your story every day lol",
                isRead = true,
                createdAt = now - 1000L * 60 * 60 * 4,
                hints = SenderHints(
                    senderHash = "91bc04fe",
                    device = "Galaxy S24",
                    os = "Android 14",
                    browser = "Snapchat In-App",
                    timezone = "Asia/Kolkata",
                    region = "Delhi, IN"
                ),
                replyText = "wait who is this 👀"
            )
        )
    }

    private fun JSONObject.toMessage(): AnonymousMessage {
        val h = optJSONObject("hints") ?: JSONObject()
        return AnonymousMessage(
            id = optString("id", UUID.randomUUID().toString()),
            gameId = optString("gameId", "ask-me-anything"),
            promptText = optString("promptText", "send me anonymous messages!"),
            text = optString("text", ""),
            isRead = optBoolean("isRead", false),
            createdAt = optLong("createdAt", System.currentTimeMillis()),
            hints = SenderHints(
                senderHash = h.optString("senderHash", "unknown"),
                device = h.optString("device", "Unknown Device"),
                os = h.optString("os", "Unknown OS"),
                browser = h.optString("browser", "Web Browser"),
                timezone = h.optString("timezone", "Unknown"),
                region = h.optString("region", "Unknown")
            ),
            replyText = optString("replyText", "")
        )
    }

    private fun AnonymousMessage.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("gameId", gameId)
        put("promptText", promptText)
        put("text", text)
        put("isRead", isRead)
        put("createdAt", createdAt)
        put("replyText", replyText)
        put("hints", JSONObject().apply {
            put("senderHash", hints.senderHash)
            put("device", hints.device)
            put("os", hints.os)
            put("browser", hints.browser)
            put("timezone", hints.timezone)
            put("region", hints.region)
        })
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { optString(it).takeIf { s -> s.isNotBlank() } }
    }
}

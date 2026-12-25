package io.hirotaka.discordbotclient.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class DiscordApiException(
    val statusCode: Int,
    override val message: String,
    val discordCode: Int = 0,
) : IOException(message)

class DiscordApi(
    private val httpClient: OkHttpClient = defaultHttpClient(),
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
        explicitNulls = false
    }

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun getMe(token: String): DiscordUser =
        getJson(token, "/users/@me")

    suspend fun getGuilds(token: String): List<DiscordGuild> =
        getJson(token, "/users/@me/guilds?with_counts=true")

    suspend fun getGuildChannels(token: String, guildId: String): List<DiscordChannel> =
        getJson(token, "/guilds/$guildId/channels")

    suspend fun getGuildRoles(token: String, guildId: String): List<DiscordRole> =
        getJson(token, "/guilds/$guildId/roles")

    suspend fun getGuildMembers(token: String, guildId: String, limit: Int = 100): List<DiscordGuildMember> =
        getJson(token, "/guilds/$guildId/members?limit=$limit")

    suspend fun getGuildMember(token: String, guildId: String, userId: String): DiscordGuildMember =
        getJson(token, "/guilds/$guildId/members/$userId")

    suspend fun getGuildEmojis(token: String, guildId: String): List<DiscordEmoji> =
        getJson(token, "/guilds/$guildId/emojis")

    suspend fun getChannelMessages(
        token: String,
        channelId: String,
        limit: Int = 50,
        before: String? = null,
    ): List<DiscordMessage> {
        val query = buildString {
            append("?limit=").append(limit.coerceIn(1, 100))
            if (!before.isNullOrBlank()) append("&before=").append(before)
        }
        return getJson(token, "/channels/$channelId/messages$query")
    }

    suspend fun getPinnedMessages(token: String, channelId: String): List<DiscordMessage> =
        getJson(token, "/channels/$channelId/pins")

    suspend fun sendMessage(
        token: String,
        channelId: String,
        content: String? = null,
        embeds: List<DiscordEmbed>? = null,
        replyToMessageId: String? = null,
        guildId: String? = null,
    ): DiscordMessage {
        val ref = replyToMessageId?.let {
            DiscordMessageReference(messageId = it, channelId = channelId, guildId = guildId)
        }
        val body = SendMessageRequest(
            content = content?.takeIf { it.isNotEmpty() },
            embeds = embeds?.takeIf { it.isNotEmpty() },
            messageReference = ref,
        )
        return postJson(token, "/channels/$channelId/messages", json.encodeToString(body))
    }

    suspend fun editMessage(
        token: String,
        channelId: String,
        messageId: String,
        content: String,
    ): DiscordMessage {
        val body = json.encodeToString(EditMessageRequest(content = content))
        return requestJson(token, "PATCH", "/channels/$channelId/messages/$messageId", body)
    }

    suspend fun deleteMessage(
        token: String,
        channelId: String,
        messageId: String,
    ) {
        executeEmpty(token, "DELETE", "/channels/$channelId/messages/$messageId")
    }

    suspend fun addReaction(
        token: String,
        channelId: String,
        messageId: String,
        emojiApiKey: String,
    ) {
        val encoded = URLEncoder.encode(emojiApiKey, "UTF-8").replace("+", "%20")
        executeEmpty(token, "PUT", "/channels/$channelId/messages/$messageId/reactions/$encoded/@me")
    }

    suspend fun removeOwnReaction(
        token: String,
        channelId: String,
        messageId: String,
        emojiApiKey: String,
    ) {
        val encoded = URLEncoder.encode(emojiApiKey, "UTF-8").replace("+", "%20")
        executeEmpty(token, "DELETE", "/channels/$channelId/messages/$messageId/reactions/$encoded/@me")
    }

    suspend fun triggerTyping(token: String, channelId: String) {
        try {
            executeEmpty(token, "POST", "/channels/$channelId/typing", "{}")
        } catch (_: Exception) {
            // Typing indicator failure is non-fatal
        }
    }

    suspend fun createDmChannel(token: String, userId: String): DiscordChannel {
        val body = json.encodeToString(CreateDmRequest(recipientId = userId.trim()))
        return postJson(token, "/users/@me/channels", body)
    }

    private suspend inline fun <reified T> getJson(token: String, path: String): T {
        val raw = executeWithRetry(token, "GET", path, null)
        return json.decodeFromString(raw)
    }

    private suspend inline fun <reified T> postJson(token: String, path: String, body: String): T {
        val raw = executeWithRetry(token, "POST", path, body)
        return json.decodeFromString(raw)
    }

    private suspend inline fun <reified T> requestJson(
        token: String,
        method: String,
        path: String,
        body: String?,
    ): T {
        val raw = executeWithRetry(token, method, path, body)
        return json.decodeFromString(raw)
    }

    private suspend fun executeEmpty(
        token: String,
        method: String,
        path: String,
        body: String? = null,
    ) {
        executeWithRetry(token, method, path, body)
    }

    private suspend fun executeWithRetry(
        rawToken: String,
        method: String,
        path: String,
        jsonBody: String?,
        attempt: Int = 0,
    ): String = withContext(Dispatchers.IO) {
        val token = normalizeBotToken(rawToken)
        if (token.isBlank()) {
            throw DiscordApiException(401, "Bot token is empty.")
        }

        val reqBody = when (method) {
            "POST", "PATCH", "PUT" -> (jsonBody ?: "").toRequestBody(jsonMediaType)
            else -> null
        }

        val request = Request.Builder()
            .url("$DISCORD_API_BASE$path")
            .header("Authorization", "Bot $token")
            .header("User-Agent", DISCORD_USER_AGENT)
            .header("Accept", "application/json")
            .method(method, reqBody)
            .build()

        httpClient.newCall(request).execute().use { response ->
            val bodyString = response.body?.string().orEmpty()
            if (response.isSuccessful) {
                return@withContext bodyString
            }

            if (response.code == 429 && attempt < 2) {
                val parsed = runCatching {
                    json.decodeFromString<DiscordApiErrorBody>(bodyString)
                }.getOrNull()
                val waitMs = ((parsed?.retryAfter ?: 1.0) * 1000).toLong().coerceIn(250L, 6000L)
                delay(waitMs)
                return@withContext executeWithRetry(rawToken, method, path, jsonBody, attempt + 1)
            }

            val parsedError = runCatching {
                json.decodeFromString<DiscordApiErrorBody>(bodyString)
            }.getOrNull()

            val friendlyMessage = when (response.code) {
                401 -> "Invalid bot token. Double-check your token in the Discord Developer Portal."
                403 -> parsedError?.message?.takeIf { it.isNotBlank() }
                    ?: "Missing permissions for this action."
                404 -> parsedError?.message?.takeIf { it.isNotBlank() } ?: "Resource not found."
                429 -> "Rate limited by Discord. Please wait a moment and try again."
                in 500..599 -> "Discord servers are having issues (${response.code})."
                else -> parsedError?.message?.takeIf { it.isNotBlank() }
                    ?: "Request failed (HTTP ${response.code})."
            }

            throw DiscordApiException(
                statusCode = response.code,
                message = friendlyMessage,
                discordCode = parsedError?.code ?: 0,
            )
        }
    }

    companion object {
        fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }
}

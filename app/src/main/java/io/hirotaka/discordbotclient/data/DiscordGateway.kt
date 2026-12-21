package io.hirotaka.discordbotclient.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.int
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit
import kotlin.math.min
import kotlin.random.Random

enum class GatewayConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    RECONNECTING,
}

sealed interface GatewayEvent {
    data class Ready(val user: DiscordUser, val sessionId: String, val guildIds: List<String>) : GatewayEvent
    data class GuildCreate(val snapshot: GuildSnapshot) : GatewayEvent
    data class GuildUpdate(val guild: DiscordGuild) : GatewayEvent
    data class GuildDelete(val guildId: String) : GatewayEvent
    data class ChannelUpsert(val channel: DiscordChannel) : GatewayEvent
    data class ChannelDelete(val channelId: String, val guildId: String?) : GatewayEvent
    data class MessageCreate(val message: DiscordMessage) : GatewayEvent
    data class MessageUpdate(val messageId: String, val channelId: String, val content: String?, val editedTimestamp: String?, val embeds: List<DiscordEmbed>?) : GatewayEvent
    data class MessageDelete(val messageId: String, val channelId: String) : GatewayEvent
    data class ReactionAdd(val channelId: String, val messageId: String, val userId: String, val emoji: DiscordEmoji) : GatewayEvent
    data class ReactionRemove(val channelId: String, val messageId: String, val userId: String, val emoji: DiscordEmoji) : GatewayEvent
    data class TypingStart(val channelId: String, val userId: String, val username: String?) : GatewayEvent
    data class PresenceUpdate(val guildId: String, val userId: String, val presence: DiscordPresence) : GatewayEvent
    data class MemberUpsert(val guildId: String, val member: DiscordGuildMember) : GatewayEvent
    data class MemberRemove(val guildId: String, val userId: String) : GatewayEvent
    data class DisallowedIntentsFallback(val message: String) : GatewayEvent
    data class FatalAuthError(val message: String) : GatewayEvent
}

class DiscordGateway(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(25, TimeUnit.SECONDS)
        .build(),
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _events = MutableSharedFlow<GatewayEvent>(extraBufferCapacity = 256)
    val events: SharedFlow<GatewayEvent> = _events.asSharedFlow()

    private val _connectionState = MutableStateFlow(GatewayConnectionState.DISCONNECTED)
    val connectionState: StateFlow<GatewayConnectionState> = _connectionState.asStateFlow()

    private val _latencyMs = MutableStateFlow<Long?>(null)
    val latencyMs: StateFlow<Long?> = _latencyMs.asStateFlow()

    private val _usingPrivilegedIntents = MutableStateFlow(true)
    val usingPrivilegedIntents: StateFlow<Boolean> = _usingPrivilegedIntents.asStateFlow()

    private var activeToken: String? = null
    private var webSocket: WebSocket? = null
    private var heartbeatJob: Job? = null
    private var reconnectJob: Job? = null
    private var lastSequence: Int? = null
    private var sessionId: String? = null
    private var resumeGatewayUrl: String? = null
    private var lastHeartbeatSentAt: Long = 0L
    private var heartbeatAcked: Boolean = true
    private var shouldReconnect: Boolean = false
    private var reconnectAttempts: Int = 0
    private var wantPrivilegedIntents: Boolean = true
    private var fellBackFromPrivileged: Boolean = false

    private var currentStatus: String = BotStatusOptions.ONLINE
    private var currentActivityType: Int = ActivityTypeOptions.PLAYING
    private var currentActivityText: String = ""

    fun connect(
        rawToken: String,
        usePrivilegedIntents: Boolean = true,
        status: String = BotStatusOptions.ONLINE,
        activityType: Int = ActivityTypeOptions.PLAYING,
        activityText: String = "",
    ) {
        val token = normalizeBotToken(rawToken)
        if (token.isBlank()) return

        disconnect()
        activeToken = token
        wantPrivilegedIntents = usePrivilegedIntents
        fellBackFromPrivileged = false
        _usingPrivilegedIntents.value = usePrivilegedIntents
        currentStatus = status
        currentActivityType = activityType
        currentActivityText = activityText
        shouldReconnect = true
        reconnectAttempts = 0
        lastSequence = null
        sessionId = null
        resumeGatewayUrl = null

        openSocket(isResume = false)
    }

    fun disconnect() {
        shouldReconnect = false
        reconnectJob?.cancel()
        reconnectJob = null
        heartbeatJob?.cancel()
        heartbeatJob = null
        webSocket?.close(1000, "Client disconnecting")
        webSocket = null
        _connectionState.value = GatewayConnectionState.DISCONNECTED
        _latencyMs.value = null
    }

    fun updatePresence(status: String, activityType: Int, activityText: String) {
        currentStatus = status
        currentActivityType = activityType
        currentActivityText = activityText
        val payload = buildJsonObject {
            put("op", 3)
            put("d", buildPresenceJson())
        }
        sendJson(payload)
    }

    private fun openSocket(isResume: Boolean) {
        if (!shouldReconnect) return
        heartbeatJob?.cancel()
        _connectionState.value = if (isResume || reconnectAttempts > 0) {
            GatewayConnectionState.RECONNECTING
        } else {
            GatewayConnectionState.CONNECTING
        }

        val url = if (isResume && !resumeGatewayUrl.isNullOrBlank()) {
            val base = resumeGatewayUrl!!.trimEnd('/')
            if (base.contains("?")) base else "$base/?v=10&encoding=json"
        } else {
            DISCORD_GATEWAY_URL
        }

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", DISCORD_USER_AGENT)
            .build()

        webSocket = httpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onMessage(webSocket: WebSocket, text: String) {
                if (this@DiscordGateway.webSocket !== webSocket) return
                handleRawPayload(text, isResume)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (this@DiscordGateway.webSocket !== webSocket) return
                handleSocketClosed(code, reason)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (this@DiscordGateway.webSocket !== webSocket) return
                handleSocketClosed(1006, t.message ?: "Connection failure")
            }
        })
    }

    private fun handleRawPayload(text: String, attemptResume: Boolean) {
        val payload = runCatching { json.decodeFromString<RawGatewayPayload>(text) }.getOrNull() ?: return
        payload.s?.let { lastSequence = it }

        when (payload.op) {
            10 -> { // Hello
                val intervalMs = payload.d?.jsonObject?.get("heartbeat_interval")?.jsonPrimitive?.longOrNull ?: 41250L
                startHeartbeat(intervalMs)
                if (attemptResume && !sessionId.isNullOrBlank() && lastSequence != null) {
                    sendResume()
                } else {
                    sendIdentify()
                }
            }
            11 -> { // Heartbeat ACK
                heartbeatAcked = true
                if (lastHeartbeatSentAt > 0L) {
                    _latencyMs.value = (System.currentTimeMillis() - lastHeartbeatSentAt).coerceAtLeast(1L)
                }
            }
            1 -> sendHeartbeat()
            7 -> { // Reconnect requested by Discord
                webSocket?.close(4000, "Reconnect requested")
            }
            9 -> { // Invalid Session
                val resumable = payload.d?.jsonPrimitive?.content == "true"
                if (!resumable) {
                    sessionId = null
                    lastSequence = null
                }
                scheduleReconnect(isResume = resumable, baseDelayMs = Random.nextLong(1000, 3500))
            }
            0 -> { // Dispatch
                val eventName = payload.t ?: return
                val data = payload.d as? JsonObject ?: return
                scope.launch {
                    handleDispatch(eventName, data)
                }
            }
        }
    }

    private suspend fun handleDispatch(eventName: String, d: JsonObject) {
        when (eventName) {
            "READY" -> {
                reconnectAttempts = 0
                _connectionState.value = GatewayConnectionState.CONNECTED
                sessionId = d["session_id"]?.jsonPrimitive?.content
                resumeGatewayUrl = d["resume_gateway_url"]?.jsonPrimitive?.content
                val userObj = d["user"]?.let { runCatching { json.decodeFromJsonElement<DiscordUser>(it) }.getOrNull() }
                val guildIds = (d["guilds"] as? JsonArray)?.mapNotNull {
                    it.jsonObject["id"]?.jsonPrimitive?.content
                }.orEmpty()
                if (userObj != null) {
                    _events.emit(GatewayEvent.Ready(userObj, sessionId.orEmpty(), guildIds))
                }
            }

            "RESUMED" -> {
                reconnectAttempts = 0
                _connectionState.value = GatewayConnectionState.CONNECTED
            }

            "GUILD_CREATE" -> {
                val guild = runCatching { json.decodeFromJsonElement<DiscordGuild>(d) }.getOrNull() ?: return
                val channels = (d["channels"] as? JsonArray)?.mapNotNull { elem ->
                    runCatching {
                        json.decodeFromJsonElement<DiscordChannel>(elem).let {
                            if (it.guildId == null) it.copy(guildId = guild.id) else it
                        }
                    }.getOrNull()
                }.orEmpty()
                val threads = (d["threads"] as? JsonArray)?.mapNotNull { elem ->
                    runCatching {
                        json.decodeFromJsonElement<DiscordChannel>(elem).let {
                            if (it.guildId == null) it.copy(guildId = guild.id) else it
                        }
                    }.getOrNull()
                }.orEmpty()
                val roles = (d["roles"] as? JsonArray)?.mapNotNull {
                    runCatching { json.decodeFromJsonElement<DiscordRole>(it) }.getOrNull()
                }.orEmpty()
                val membersMap = buildMap<String, DiscordGuildMember> {
                    (d["members"] as? JsonArray)?.forEach { elem ->
                        val m = runCatching { json.decodeFromJsonElement<DiscordGuildMember>(elem) }.getOrNull()
                        val uid = m?.user?.id
                        if (m != null && uid != null) put(uid, m)
                    }
                }
                val presencesMap = buildMap<String, DiscordPresence> {
                    (d["presences"] as? JsonArray)?.forEach { elem ->
                        val obj = elem.jsonObject
                        val uid = obj["user"]?.jsonObject?.get("id")?.jsonPrimitive?.content ?: return@forEach
                        val status = obj["status"]?.jsonPrimitive?.content ?: "offline"
                        val acts = (obj["activities"] as? JsonArray)?.mapNotNull {
                            runCatching { json.decodeFromJsonElement<DiscordActivity>(it) }.getOrNull()
                        }.orEmpty()
                        put(uid, DiscordPresence(status = status, activities = acts))
                    }
                }
                val emojis = (d["emojis"] as? JsonArray)?.mapNotNull {
                    runCatching { json.decodeFromJsonElement<DiscordEmoji>(it) }.getOrNull()
                }.orEmpty()

                _events.emit(
                    GatewayEvent.GuildCreate(
                        GuildSnapshot(
                            guild = guild,
                            channels = channels + threads,
                            roles = roles,
                            members = membersMap,
                            presences = presencesMap,
                            emojis = emojis,
                        )
                    )
                )
            }

            "GUILD_UPDATE" -> {
                val guild = runCatching { json.decodeFromJsonElement<DiscordGuild>(d) }.getOrNull() ?: return
                _events.emit(GatewayEvent.GuildUpdate(guild))
            }

            "GUILD_DELETE" -> {
                val id = d["id"]?.jsonPrimitive?.content ?: return
                _events.emit(GatewayEvent.GuildDelete(id))
            }

            "CHANNEL_CREATE", "CHANNEL_UPDATE", "THREAD_CREATE", "THREAD_UPDATE" -> {
                val ch = runCatching { json.decodeFromJsonElement<DiscordChannel>(d) }.getOrNull() ?: return
                _events.emit(GatewayEvent.ChannelUpsert(ch))
            }

            "CHANNEL_DELETE", "THREAD_DELETE" -> {
                val id = d["id"]?.jsonPrimitive?.content ?: return
                val gid = d["guild_id"]?.takeIf { it !is JsonNull }?.jsonPrimitive?.content
                _events.emit(GatewayEvent.ChannelDelete(id, gid))
            }

            "MESSAGE_CREATE" -> {
                val msg = runCatching { json.decodeFromJsonElement<DiscordMessage>(d) }.getOrNull() ?: return
                _events.emit(GatewayEvent.MessageCreate(msg))
            }

            "MESSAGE_UPDATE" -> {
                val id = d["id"]?.jsonPrimitive?.content ?: return
                val chId = d["channel_id"]?.jsonPrimitive?.content ?: return
                val content = d["content"]?.takeIf { it !is JsonNull }?.jsonPrimitive?.content
                val edited = d["edited_timestamp"]?.takeIf { it !is JsonNull }?.jsonPrimitive?.content
                val embeds = (d["embeds"] as? JsonArray)?.mapNotNull {
                    runCatching { json.decodeFromJsonElement<DiscordEmbed>(it) }.getOrNull()
                }
                _events.emit(GatewayEvent.MessageUpdate(id, chId, content, edited, embeds))
            }

            "MESSAGE_DELETE" -> {
                val id = d["id"]?.jsonPrimitive?.content ?: return
                val chId = d["channel_id"]?.jsonPrimitive?.content ?: return
                _events.emit(GatewayEvent.MessageDelete(id, chId))
            }

            "MESSAGE_REACTION_ADD" -> {
                val chId = d["channel_id"]?.jsonPrimitive?.content ?: return
                val msgId = d["message_id"]?.jsonPrimitive?.content ?: return
                val userId = d["user_id"]?.jsonPrimitive?.content ?: return
                val emoji = d["emoji"]?.let { runCatching { json.decodeFromJsonElement<DiscordEmoji>(it) }.getOrNull() } ?: return
                _events.emit(GatewayEvent.ReactionAdd(chId, msgId, userId, emoji))
            }

            "MESSAGE_REACTION_REMOVE" -> {
                val chId = d["channel_id"]?.jsonPrimitive?.content ?: return
                val msgId = d["message_id"]?.jsonPrimitive?.content ?: return
                val userId = d["user_id"]?.jsonPrimitive?.content ?: return
                val emoji = d["emoji"]?.let { runCatching { json.decodeFromJsonElement<DiscordEmoji>(it) }.getOrNull() } ?: return
                _events.emit(GatewayEvent.ReactionRemove(chId, msgId, userId, emoji))
            }

            "TYPING_START" -> {
                val chId = d["channel_id"]?.jsonPrimitive?.content ?: return
                val userId = d["user_id"]?.jsonPrimitive?.content ?: return
                val memberObj = d["member"]?.jsonObject
                val username = memberObj?.get("nick")?.takeIf { it !is JsonNull }?.jsonPrimitive?.content
                    ?: memberObj?.get("user")?.jsonObject?.get("global_name")?.takeIf { it !is JsonNull }?.jsonPrimitive?.content
                    ?: memberObj?.get("user")?.jsonObject?.get("username")?.jsonPrimitive?.content
                _events.emit(GatewayEvent.TypingStart(chId, userId, username))
            }

            "PRESENCE_UPDATE" -> {
                val gid = d["guild_id"]?.takeIf { it !is JsonNull }?.jsonPrimitive?.content ?: return
                val uid = d["user"]?.jsonObject?.get("id")?.jsonPrimitive?.content ?: return
                val status = d["status"]?.jsonPrimitive?.content ?: "offline"
                val acts = (d["activities"] as? JsonArray)?.mapNotNull {
                    runCatching { json.decodeFromJsonElement<DiscordActivity>(it) }.getOrNull()
                }.orEmpty()
                _events.emit(GatewayEvent.PresenceUpdate(gid, uid, DiscordPresence(status, acts)))
            }

            "GUILD_MEMBER_ADD", "GUILD_MEMBER_UPDATE" -> {
                val gid = d["guild_id"]?.takeIf { it !is JsonNull }?.jsonPrimitive?.content ?: return
                val member = runCatching { json.decodeFromJsonElement<DiscordGuildMember>(d) }.getOrNull() ?: return
                _events.emit(GatewayEvent.MemberUpsert(gid, member))
            }

            "GUILD_MEMBER_REMOVE" -> {
                val gid = d["guild_id"]?.takeIf { it !is JsonNull }?.jsonPrimitive?.content ?: return
                val uid = d["user"]?.jsonObject?.get("id")?.jsonPrimitive?.content ?: return
                _events.emit(GatewayEvent.MemberRemove(gid, uid))
            }
        }
    }

    private fun handleSocketClosed(code: Int, reason: String) {
        heartbeatJob?.cancel()
        webSocket = null
        if (!shouldReconnect) {
            _connectionState.value = GatewayConnectionState.DISCONNECTED
            return
        }

        when (code) {
            4004 -> {
                shouldReconnect = false
                _connectionState.value = GatewayConnectionState.DISCONNECTED
                scope.launch {
                    _events.emit(GatewayEvent.FatalAuthError("Authentication failed (4004): invalid bot token."))
                }
            }
            4014 -> {
                // Privileged intent(s) not enabled in Developer Portal -> automatically retry with basic intents
                if (wantPrivilegedIntents && !fellBackFromPrivileged) {
                    fellBackFromPrivileged = true
                    _usingPrivilegedIntents.value = false
                    sessionId = null
                    lastSequence = null
                    scope.launch {
                        _events.emit(
                            GatewayEvent.DisallowedIntentsFallback(
                                "Privileged intents are disabled in Discord Developer Portal. Connected in basic mode — enable Message Content & Server Members intents for full message text and member lists."
                            )
                        )
                    }
                    scheduleReconnect(isResume = false, baseDelayMs = 600L)
                } else {
                    shouldReconnect = false
                    _connectionState.value = GatewayConnectionState.DISCONNECTED
                    scope.launch {
                        _events.emit(GatewayEvent.FatalAuthError("Gateway rejected intents (4014). Check Developer Portal settings."))
                    }
                }
            }
            4010, 4011, 4012, 4013 -> {
                shouldReconnect = false
                _connectionState.value = GatewayConnectionState.DISCONNECTED
                scope.launch {
                    _events.emit(GatewayEvent.FatalAuthError("Gateway closed ($code): $reason"))
                }
            }
            else -> {
                val resumable = code !in setOf(4007, 4009) && !sessionId.isNullOrBlank() && lastSequence != null
                if (!resumable) {
                    sessionId = null
                    lastSequence = null
                }
                scheduleReconnect(isResume = resumable)
            }
        }
    }

    private fun scheduleReconnect(isResume: Boolean, baseDelayMs: Long? = null) {
        if (!shouldReconnect) return
        reconnectJob?.cancel()
        reconnectAttempts = (reconnectAttempts + 1).coerceAtMost(8)
        val waitMs = baseDelayMs ?: min(20000L, 1200L * (1L shl min(reconnectAttempts, 4)))
        _connectionState.value = GatewayConnectionState.RECONNECTING
        reconnectJob = scope.launch {
            delay(waitMs)
            openSocket(isResume)
        }
    }

    private fun startHeartbeat(intervalMs: Long) {
        heartbeatJob?.cancel()
        heartbeatAcked = true
        heartbeatJob = scope.launch {
            delay((intervalMs * Random.nextDouble(0.2, 0.7)).toLong())
            while (isActive && shouldReconnect) {
                if (!heartbeatAcked) {
                    webSocket?.close(4000, "Heartbeat timeout")
                    break
                }
                sendHeartbeat()
                delay(intervalMs)
            }
        }
    }

    private fun sendHeartbeat() {
        heartbeatAcked = false
        lastHeartbeatSentAt = System.currentTimeMillis()
        val seqElement: JsonElement = lastSequence?.let { JsonPrimitive(it) } ?: JsonNull
        sendJson(
            buildJsonObject {
                put("op", 1)
                put("d", seqElement)
            }
        )
    }

    private fun sendIdentify() {
        val token = activeToken ?: return
        val intents = if (wantPrivilegedIntents && !fellBackFromPrivileged) {
            DiscordIntents.FULL_BOT_INTENTS
        } else {
            DiscordIntents.BASIC_NON_PRIVILEGED_INTENTS
        }
        val payload = buildJsonObject {
            put("op", 2)
            put("d", buildJsonObject {
                put("token", token)
                put("intents", intents)
                put("properties", buildJsonObject {
                    put("os", "android")
                    put("browser", "DiscordBotClient")
                    put("device", "DiscordBotClient")
                })
                put("presence", buildPresenceJson())
            })
        }
        sendJson(payload)
    }

    private fun sendResume() {
        val token = activeToken ?: return
        val sid = sessionId ?: run { sendIdentify(); return }
        val seq = lastSequence ?: run { sendIdentify(); return }
        val payload = buildJsonObject {
            put("op", 6)
            put("d", buildJsonObject {
                put("token", token)
                put("session_id", sid)
                put("seq", seq)
            })
        }
        sendJson(payload)
    }

    private fun buildPresenceJson(): JsonObject = buildJsonObject {
        put("since", JsonNull)
        put("status", currentStatus)
        put("afk", false)
        put("activities", buildJsonArray {
            val text = currentActivityText.trim()
            if (text.isNotEmpty()) {
                add(buildJsonObject {
                    if (currentActivityType == ActivityTypeOptions.CUSTOM) {
                        put("name", "Custom Status")
                        put("type", ActivityTypeOptions.CUSTOM)
                        put("state", text)
                    } else {
                        put("name", text)
                        put("type", currentActivityType)
                    }
                })
            }
        })
    }

    private fun sendJson(obj: JsonObject) {
        webSocket?.send(obj.toString())
    }
}

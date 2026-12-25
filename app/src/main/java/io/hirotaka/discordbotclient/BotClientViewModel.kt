package io.hirotaka.discordbotclient

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.hirotaka.discordbotclient.data.ActivityTypeOptions
import io.hirotaka.discordbotclient.data.BotStatusOptions
import io.hirotaka.discordbotclient.data.ChannelType
import io.hirotaka.discordbotclient.data.DiscordApi
import io.hirotaka.discordbotclient.data.DiscordApiException
import io.hirotaka.discordbotclient.data.DiscordChannel
import io.hirotaka.discordbotclient.data.DiscordEmbed
import io.hirotaka.discordbotclient.data.DiscordEmoji
import io.hirotaka.discordbotclient.data.DiscordGateway
import io.hirotaka.discordbotclient.data.DiscordGuild
import io.hirotaka.discordbotclient.data.DiscordGuildMember
import io.hirotaka.discordbotclient.data.DiscordMentionHelper
import io.hirotaka.discordbotclient.data.DiscordMessage
import io.hirotaka.discordbotclient.data.DiscordPermissions
import io.hirotaka.discordbotclient.data.DiscordPresence
import io.hirotaka.discordbotclient.data.DiscordReaction
import io.hirotaka.discordbotclient.data.DiscordUser
import io.hirotaka.discordbotclient.data.GatewayConnectionState
import io.hirotaka.discordbotclient.data.GatewayEvent
import io.hirotaka.discordbotclient.data.GuildSnapshot
import io.hirotaka.discordbotclient.data.SavedBotAccount
import io.hirotaka.discordbotclient.data.SavedDmEntry
import io.hirotaka.discordbotclient.data.TokenStore
import io.hirotaka.discordbotclient.data.normalizeBotToken
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    LOADING,
    LOGIN,
    HOME,
}

data class TypingEntry(
    val userId: String,
    val displayName: String,
    val expiresAtMs: Long,
)

data class BotUiState(
    val screen: AppScreen = AppScreen.LOADING,
    val loadingStatus: String = "Starting up...",
    val savedBots: List<SavedBotAccount> = emptyList(),
    val isLoggingIn: Boolean = false,
    val loginError: String? = null,
    val currentUser: DiscordUser? = null,
    val activeToken: String = "",
    val connectionState: GatewayConnectionState = GatewayConnectionState.DISCONNECTED,
    val latencyMs: Long? = null,
    val usePrivilegedIntents: Boolean = true,
    val intentsWarning: String? = null,
    val botStatus: String = BotStatusOptions.ONLINE,
    val botActivityType: Int = ActivityTypeOptions.PLAYING,
    val botActivityText: String = "",
    val guilds: Map<String, GuildSnapshot> = emptyMap(),
    val guildOrder: List<String> = emptyList(),
    val dmChannels: List<SavedDmEntry> = emptyList(),
    val isHomeSelected: Boolean = false,
    val selectedGuildId: String? = null,
    val selectedChannelId: String? = null,
    val messagesByChannel: Map<String, List<DiscordMessage>> = emptyMap(),
    val isLoadingMessages: Boolean = false,
    val isLoadingOlder: Boolean = false,
    val hasMoreByChannel: Map<String, Boolean> = emptyMap(),
    val isSendingMessage: Boolean = false,
    val pinnedMessages: List<DiscordMessage> = emptyList(),
    val isLoadingPins: Boolean = false,
    val unreadChannelIds: Set<String> = emptySet(),
    val typingByChannel: Map<String, List<TypingEntry>> = emptyMap(),
    val replyingTo: DiscordMessage? = null,
    val editingMessage: DiscordMessage? = null,
    val collapsedCategoryIds: Set<String> = emptySet(),
    val bannerMessage: String? = null,
    val errorMessage: String? = null,
    val isMembersUnavailable: Boolean = false,
) {
    val activeGuild: GuildSnapshot?
        get() = selectedGuildId?.let { guilds[it] }

    val activeChannel: DiscordChannel?
        get() {
            val chId = selectedChannelId ?: return null
            if (isHomeSelected) {
                val dm = dmChannels.firstOrNull { it.channelId == chId } ?: return null
                return DiscordChannel(
                    id = dm.channelId,
                    type = ChannelType.DM,
                    name = dm.recipientName,
                    recipients = listOf(
                        DiscordUser(
                            id = dm.recipientId,
                            username = dm.recipientName,
                            bot = dm.isBot,
                        )
                    ),
                )
            }
            return activeGuild?.channels?.firstOrNull { it.id == chId }
        }

    val activeMessages: List<DiscordMessage>
        get() = selectedChannelId?.let { messagesByChannel[it] }.orEmpty()

    val activeTypers: List<TypingEntry>
        get() = selectedChannelId?.let { typingByChannel[it] }.orEmpty()
            .filter { it.userId != currentUser?.id && it.expiresAtMs > System.currentTimeMillis() }

    val hasMoreActiveMessages: Boolean
        get() = selectedChannelId?.let { hasMoreByChannel[it] } ?: true

    val canSendInActiveChannel: Boolean
        get() {
            val ch = activeChannel ?: return false
            if (isHomeSelected || ch.isDm) return true
            return DiscordPermissions.canSendMessages(currentUser?.id, activeGuild, ch)
        }

    val canReadActiveChannelHistory: Boolean
        get() {
            val ch = activeChannel ?: return true
            if (isHomeSelected || ch.isDm) return true
            return DiscordPermissions.canReadHistory(currentUser?.id, activeGuild, ch)
        }
}

class BotClientViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenStore = TokenStore(application)
    private val api = DiscordApi()
    private val gateway = DiscordGateway()

    private val _uiState = MutableStateFlow(
        BotUiState(
            savedBots = tokenStore.getSavedBots(),
            usePrivilegedIntents = tokenStore.getUsePrivilegedIntents(),
            botStatus = tokenStore.getSavedStatus(),
            botActivityType = tokenStore.getSavedActivityType(),
            botActivityText = tokenStore.getSavedActivityText(),
        )
    )
    val uiState: StateFlow<BotUiState> = _uiState.asStateFlow()

    private var lastTypingSentMs: Long = 0L

    init {
        observeGateway()
        startTypingPruner()
        bootstrap()
    }

    private fun bootstrap() {
        viewModelScope.launch {
            _uiState.update { it.copy(loadingStatus = "Starting up...") }
            val activeBot = tokenStore.getActiveBot()
            if (activeBot == null) {
                delay(1150L)
                _uiState.update {
                    it.copy(
                        screen = AppScreen.LOGIN,
                        savedBots = tokenStore.getSavedBots(),
                    )
                }
            } else {
                _uiState.update { it.copy(loadingStatus = "Authenticating ${activeBot.username}...") }
                performLogin(activeBot.token, rememberBot = true, isAutoBoot = true)
            }
        }
    }

    private fun observeGateway() {
        viewModelScope.launch {
            gateway.connectionState.collect { conn ->
                _uiState.update { it.copy(connectionState = conn) }
            }
        }
        viewModelScope.launch {
            gateway.latencyMs.collect { ping ->
                _uiState.update { it.copy(latencyMs = ping) }
            }
        }
        viewModelScope.launch {
            gateway.events.collect { event ->
                handleGatewayEvent(event)
            }
        }
    }

    private fun startTypingPruner() {
        viewModelScope.launch {
            while (true) {
                delay(2000L)
                val now = System.currentTimeMillis()
                _uiState.update { state ->
                    if (state.typingByChannel.isEmpty()) return@update state
                    val pruned = state.typingByChannel.mapValues { (_, list) ->
                        list.filter { it.expiresAtMs > now }
                    }.filterValues { it.isNotEmpty() }
                    if (pruned == state.typingByChannel) state else state.copy(typingByChannel = pruned)
                }
            }
        }
    }

    fun loginWithToken(rawToken: String, rememberBot: Boolean) {
        val cleaned = normalizeBotToken(rawToken)
        if (cleaned.isBlank()) {
            _uiState.update { it.copy(loginError = "Please paste a valid Discord bot token.") }
            return
        }
        viewModelScope.launch {
            performLogin(cleaned, rememberBot = rememberBot, isAutoBoot = false)
        }
    }

    fun loginWithSavedBot(account: SavedBotAccount) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    screen = AppScreen.LOADING,
                    loadingStatus = "Connecting as ${account.username}...",
                    loginError = null,
                )
            }
            performLogin(account.token, rememberBot = true, isAutoBoot = true)
        }
    }

    fun removeSavedBot(botId: String) {
        tokenStore.removeBot(botId)
        _uiState.update { it.copy(savedBots = tokenStore.getSavedBots()) }
    }

    fun clearLoginError() {
        _uiState.update { it.copy(loginError = null) }
    }

    private suspend fun performLogin(token: String, rememberBot: Boolean, isAutoBoot: Boolean) {
        _uiState.update {
            it.copy(
                isLoggingIn = true,
                loginError = null,
                loadingStatus = if (isAutoBoot) "Connecting to Discord..." else it.loadingStatus,
            )
        }

        try {
            val user = api.getMe(token)
            if (!user.bot) {
                throw DiscordApiException(
                    401,
                    "This token does not belong to a Bot account. Use a Bot token from the Discord Developer Portal.",
                )
            }

            if (rememberBot) {
                tokenStore.saveBot(
                    SavedBotAccount(
                        id = user.id,
                        username = user.username,
                        discriminator = user.discriminator,
                        avatarUrl = user.avatarUrl(128),
                        token = token,
                    )
                )
                tokenStore.setActiveBotId(user.id)
            }

            _uiState.update { it.copy(loadingStatus = "Syncing servers & channels...") }
            val restGuilds = runCatching { api.getGuilds(token) }.getOrDefault(emptyList())
            val initialGuildMap = restGuilds.associate { it.id to GuildSnapshot(guild = it) }
            val initialOrder = restGuilds.map { it.id }
            val savedDms = tokenStore.getSavedDms(user.id)

            val firstGuildId = initialOrder.firstOrNull()
            _uiState.update {
                it.copy(
                    screen = AppScreen.HOME,
                    isLoggingIn = false,
                    loginError = null,
                    currentUser = user,
                    activeToken = token,
                    savedBots = tokenStore.getSavedBots(),
                    guilds = initialGuildMap,
                    guildOrder = initialOrder,
                    dmChannels = savedDms,
                    isHomeSelected = firstGuildId == null,
                    selectedGuildId = firstGuildId,
                    selectedChannelId = null,
                    messagesByChannel = emptyMap(),
                    unreadChannelIds = emptySet(),
                    intentsWarning = null,
                    isMembersUnavailable = false,
                )
            }

            gateway.connect(
                rawToken = token,
                usePrivilegedIntents = _uiState.value.usePrivilegedIntents,
                status = _uiState.value.botStatus,
                activityType = _uiState.value.botActivityType,
                activityText = _uiState.value.botActivityText,
            )

            if (firstGuildId != null) {
                loadGuildDetails(firstGuildId, autoSelectChannel = true)
            } else if (savedDms.isNotEmpty()) {
                selectDmChannel(savedDms.first().channelId)
            }
        } catch (e: Exception) {
            if (isAutoBoot) {
                tokenStore.setActiveBotId(null)
            }
            _uiState.update {
                it.copy(
                    screen = AppScreen.LOGIN,
                    isLoggingIn = false,
                    loginError = e.message ?: "Failed to connect with that bot token.",
                )
            }
        }
    }

    fun logout() {
        gateway.disconnect()
        tokenStore.setActiveBotId(null)
        _uiState.update {
            BotUiState(
                screen = AppScreen.LOGIN,
                savedBots = tokenStore.getSavedBots(),
                usePrivilegedIntents = tokenStore.getUsePrivilegedIntents(),
                botStatus = tokenStore.getSavedStatus(),
                botActivityType = tokenStore.getSavedActivityType(),
                botActivityText = tokenStore.getSavedActivityText(),
            )
        }
    }

    fun selectHome() {
        val firstDm = _uiState.value.dmChannels.firstOrNull()?.channelId
        _uiState.update {
            it.copy(
                isHomeSelected = true,
                selectedGuildId = null,
                selectedChannelId = firstDm,
                replyingTo = null,
                editingMessage = null,
            )
        }
        if (firstDm != null) {
            loadMessages(firstDm)
        }
    }

    fun selectGuild(guildId: String) {
        if (_uiState.value.selectedGuildId == guildId && !_uiState.value.isHomeSelected) return
        val snap = _uiState.value.guilds[guildId]
        val existingChannels = snap?.channels.orEmpty()
        val firstText = pickDefaultChannel(existingChannels, _uiState.value.currentUser?.id, snap)
        _uiState.update {
            it.copy(
                isHomeSelected = false,
                selectedGuildId = guildId,
                selectedChannelId = firstText?.id,
                replyingTo = null,
                editingMessage = null,
                isMembersUnavailable = false,
            )
        }
        if (existingChannels.isEmpty()) {
            viewModelScope.launch { loadGuildDetails(guildId, autoSelectChannel = true) }
        } else {
            if (firstText != null) {
                loadMessages(firstText.id)
                markChannelRead(firstText.id)
            }
            // Ensure roles/members are fetched lazily if not populated
            if (snap != null && (snap.roles.isEmpty() || snap.members.size < 2)) {
                viewModelScope.launch { loadGuildMembersAndRoles(guildId) }
            }
        }
    }

    fun selectChannel(channelId: String) {
        _uiState.update {
            it.copy(
                selectedChannelId = channelId,
                replyingTo = null,
                editingMessage = null,
            )
        }
        markChannelRead(channelId)
        loadMessages(channelId)
    }

    fun selectDmChannel(channelId: String) {
        _uiState.update {
            it.copy(
                isHomeSelected = true,
                selectedGuildId = null,
                selectedChannelId = channelId,
                replyingTo = null,
                editingMessage = null,
            )
        }
        markChannelRead(channelId)
        loadMessages(channelId)
    }

    fun openDmWithUser(userId: String, onDone: ((Boolean, String?) -> Unit)? = null) {
        val cleanedId = userId.trim()
        if (cleanedId.isBlank() || !cleanedId.all { it.isDigit() }) {
            onDone?.invoke(false, "Please enter a valid numeric Discord User ID.")
            return
        }
        val token = _uiState.value.activeToken
        val botId = _uiState.value.currentUser?.id ?: return
        viewModelScope.launch {
            try {
                val dm = api.createDmChannel(token, cleanedId)
                val recipient = dm.recipients.firstOrNull()
                val entry = SavedDmEntry(
                    channelId = dm.id,
                    recipientId = recipient?.id ?: cleanedId,
                    recipientName = recipient?.displayName ?: "User $cleanedId",
                    recipientAvatarUrl = recipient?.avatarUrl(128)
                        ?: "https://cdn.discordapp.com/embed/avatars/0.png",
                    isBot = recipient?.bot == true,
                )
                tokenStore.saveDm(botId, entry)
                _uiState.update {
                    it.copy(
                        dmChannels = tokenStore.getSavedDms(botId),
                        isHomeSelected = true,
                        selectedGuildId = null,
                        selectedChannelId = dm.id,
                        replyingTo = null,
                        editingMessage = null,
                    )
                }
                loadMessages(dm.id)
                onDone?.invoke(true, null)
            } catch (e: Exception) {
                onDone?.invoke(false, e.message ?: "Could not open DM with that user.")
            }
        }
    }

    fun toggleCategoryCollapsed(categoryId: String) {
        _uiState.update { state ->
            val next = if (categoryId in state.collapsedCategoryIds) {
                state.collapsedCategoryIds - categoryId
            } else {
                state.collapsedCategoryIds + categoryId
            }
            state.copy(collapsedCategoryIds = next)
        }
    }

    private suspend fun loadGuildDetails(guildId: String, autoSelectChannel: Boolean) {
        val token = _uiState.value.activeToken
        if (token.isBlank()) return
        val botId = _uiState.value.currentUser?.id
        try {
            val channels = runCatching { api.getGuildChannels(token, guildId) }.getOrDefault(emptyList())
            val roles = runCatching { api.getGuildRoles(token, guildId) }.getOrDefault(emptyList())
            val emojis = runCatching { api.getGuildEmojis(token, guildId) }.getOrDefault(emptyList())

            var membersUnavailable = false
            val membersList = try {
                api.getGuildMembers(token, guildId, 100)
            } catch (e: DiscordApiException) {
                if (e.statusCode == 403) membersUnavailable = true
                emptyList()
            } catch (_: Exception) {
                emptyList()
            }

            // Always ensure bot's own member entry is present for permission calculation
            val selfMember = if (botId != null && membersList.none { it.user?.id == botId }) {
                runCatching { api.getGuildMember(token, guildId, botId) }.getOrNull()
            } else null

            _uiState.update { state ->
                val currentSnap = state.guilds[guildId] ?: return@update state
                val mergedMembers = currentSnap.members.toMutableMap().apply {
                    membersList.forEach { m -> m.user?.id?.let { uid -> put(uid, m) } }
                    if (botId != null && selfMember != null) {
                        put(botId, selfMember)
                    }
                }
                val updatedSnap = currentSnap.copy(
                    channels = if (channels.isNotEmpty()) channels else currentSnap.channels,
                    roles = if (roles.isNotEmpty()) roles else currentSnap.roles,
                    members = mergedMembers,
                    emojis = if (emojis.isNotEmpty()) emojis else currentSnap.emojis,
                )
                val shouldSelect = autoSelectChannel && state.selectedGuildId == guildId && state.selectedChannelId == null
                val nextChannelId = if (shouldSelect) {
                    pickDefaultChannel(updatedSnap.channels, botId, updatedSnap)?.id
                } else state.selectedChannelId
                state.copy(
                    guilds = state.guilds + (guildId to updatedSnap),
                    selectedChannelId = nextChannelId,
                    isMembersUnavailable = if (state.selectedGuildId == guildId) membersUnavailable else state.isMembersUnavailable,
                )
            }

            val selectedId = _uiState.value.selectedChannelId
            if (autoSelectChannel && _uiState.value.selectedGuildId == guildId && selectedId != null) {
                loadMessages(selectedId)
                markChannelRead(selectedId)
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(errorMessage = e.message) }
        }
    }

    private suspend fun loadGuildMembersAndRoles(guildId: String) {
        val token = _uiState.value.activeToken
        if (token.isBlank()) return
        val botId = _uiState.value.currentUser?.id
        val roles = runCatching { api.getGuildRoles(token, guildId) }.getOrNull()
        var unavailable = false
        val members = try {
            api.getGuildMembers(token, guildId, 100)
        } catch (e: DiscordApiException) {
            if (e.statusCode == 403) unavailable = true
            null
        } catch (_: Exception) {
            null
        }
        val selfMember = if (botId != null && members?.none { it.user?.id == botId } != false) {
            runCatching { api.getGuildMember(token, guildId, botId) }.getOrNull()
        } else null
        _uiState.update { state ->
            val snap = state.guilds[guildId] ?: return@update state
            val merged = snap.members.toMutableMap().apply {
                members?.forEach { m -> m.user?.id?.let { put(it, m) } }
                if (botId != null && selfMember != null) {
                    put(botId, selfMember)
                }
            }
            state.copy(
                guilds = state.guilds + (guildId to snap.copy(
                    roles = roles?.takeIf { it.isNotEmpty() } ?: snap.roles,
                    members = merged,
                )),
                isMembersUnavailable = if (state.selectedGuildId == guildId) unavailable else state.isMembersUnavailable,
            )
        }
    }

    fun loadMessages(channelId: String, forceRefresh: Boolean = false) {
        val existing = _uiState.value.messagesByChannel[channelId]
        if (!forceRefresh && !existing.isNullOrEmpty()) return
        val token = _uiState.value.activeToken
        if (token.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMessages = true, errorMessage = null) }
            try {
                val list = api.getChannelMessages(token, channelId, limit = 50)
                    .sortedBy { it.id.toULongOrNull() ?: 0UL }
                _uiState.update { state ->
                    state.copy(
                        messagesByChannel = state.messagesByChannel + (channelId to list),
                        hasMoreByChannel = state.hasMoreByChannel + (channelId to (list.size >= 50)),
                        isLoadingMessages = false,
                    )
                }
                cacheAuthorsAsMembers(channelId, list)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingMessages = false,
                        errorMessage = e.message ?: "Failed to load messages.",
                    )
                }
            }
        }
    }

    fun loadOlderMessages() {
        val state = _uiState.value
        val chId = state.selectedChannelId ?: return
        if (state.isLoadingOlder || state.hasMoreByChannel[chId] == false) return
        val oldestId = state.messagesByChannel[chId]?.firstOrNull()?.id ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingOlder = true) }
            try {
                val older = api.getChannelMessages(state.activeToken, chId, limit = 50, before = oldestId)
                    .sortedBy { it.id.toULongOrNull() ?: 0UL }
                _uiState.update { cur ->
                    val currentList = cur.messagesByChannel[chId].orEmpty()
                    val existingIds = currentList.map { it.id }.toSet()
                    val combined = (older.filterNot { it.id in existingIds } + currentList)
                        .sortedBy { it.id.toULongOrNull() ?: 0UL }
                    cur.copy(
                        messagesByChannel = cur.messagesByChannel + (chId to combined),
                        hasMoreByChannel = cur.hasMoreByChannel + (chId to (older.size >= 50)),
                        isLoadingOlder = false,
                    )
                }
                cacheAuthorsAsMembers(chId, older)
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoadingOlder = false, errorMessage = e.message) }
            }
        }
    }

    fun sendMessage(content: String) {
        val trimmed = content.trim()
        val state = _uiState.value
        val chId = state.selectedChannelId ?: return
        if (trimmed.isEmpty() || state.isSendingMessage) return
        if (!state.canSendInActiveChannel) {
            _uiState.update { it.copy(errorMessage = "You do not have permission to send messages in this channel.") }
            return
        }
        val resolvedContent = DiscordMentionHelper.resolveOutgoingMentions(
            raw = trimmed,
            guild = state.activeGuild,
            currentUserId = state.currentUser?.id,
        )

        val editing = state.editingMessage
        if (editing != null) {
            viewModelScope.launch {
                _uiState.update { it.copy(isSendingMessage = true) }
                try {
                    val updated = api.editMessage(state.activeToken, chId, editing.id, resolvedContent)
                    upsertMessage(updated)
                    _uiState.update { it.copy(isSendingMessage = false, editingMessage = null) }
                } catch (e: Exception) {
                    _uiState.update { it.copy(isSendingMessage = false, errorMessage = e.message) }
                }
            }
            return
        }

        val reply = state.replyingTo
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingMessage = true) }
            try {
                val sent = api.sendMessage(
                    token = state.activeToken,
                    channelId = chId,
                    content = resolvedContent,
                    replyToMessageId = reply?.id,
                    guildId = state.selectedGuildId,
                )
                upsertMessage(sent)
                _uiState.update { it.copy(isSendingMessage = false, replyingTo = null) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSendingMessage = false, errorMessage = e.message) }
            }
        }
    }

    fun sendEmbedMessage(content: String?, embed: DiscordEmbed, onDone: (Boolean, String?) -> Unit) {
        val state = _uiState.value
        val chId = state.selectedChannelId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingMessage = true) }
            try {
                val sent = api.sendMessage(
                    token = state.activeToken,
                    channelId = chId,
                    content = content?.trim()?.takeIf { it.isNotEmpty() },
                    embeds = listOf(embed),
                    replyToMessageId = state.replyingTo?.id,
                    guildId = state.selectedGuildId,
                )
                upsertMessage(sent)
                _uiState.update { it.copy(isSendingMessage = false, replyingTo = null) }
                onDone(true, null)
            } catch (e: Exception) {
                _uiState.update { it.copy(isSendingMessage = false, errorMessage = e.message) }
                onDone(false, e.message)
            }
        }
    }

    fun deleteMessage(message: DiscordMessage) {
        val token = _uiState.value.activeToken
        viewModelScope.launch {
            try {
                api.deleteMessage(token, message.channelId, message.id)
                _uiState.update { state ->
                    val updated = state.messagesByChannel[message.channelId].orEmpty()
                        .filterNot { it.id == message.id }
                    state.copy(messagesByChannel = state.messagesByChannel + (message.channelId to updated))
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun toggleReaction(message: DiscordMessage, emoji: DiscordEmoji) {
        val token = _uiState.value.activeToken
        val existing = message.reactions.firstOrNull {
            it.emoji.id == emoji.id && it.emoji.name == emoji.name
        }
        val alreadyReacted = existing?.me == true
        viewModelScope.launch {
            try {
                if (alreadyReacted) {
                    api.removeOwnReaction(token, message.channelId, message.id, emoji.apiKey)
                } else {
                    api.addReaction(token, message.channelId, message.id, emoji.apiKey)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun loadPinnedMessages() {
        val state = _uiState.value
        val chId = state.selectedChannelId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPins = true) }
            try {
                val pins = api.getPinnedMessages(state.activeToken, chId)
                _uiState.update { it.copy(pinnedMessages = pins, isLoadingPins = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingPins = false,
                        errorMessage = e.message ?: "Failed to load pinned messages.",
                    )
                }
            }
        }
    }

    fun notifyTyping() {
        val now = System.currentTimeMillis()
        if (now - lastTypingSentMs < 6500L) return
        val chId = _uiState.value.selectedChannelId ?: return
        lastTypingSentMs = now
        viewModelScope.launch {
            api.triggerTyping(_uiState.value.activeToken, chId)
        }
    }

    fun startReply(message: DiscordMessage) {
        _uiState.update { it.copy(replyingTo = message, editingMessage = null) }
    }

    fun cancelReply() {
        _uiState.update { it.copy(replyingTo = null) }
    }

    fun startEdit(message: DiscordMessage) {
        _uiState.update { it.copy(editingMessage = message, replyingTo = null) }
    }

    fun cancelEdit() {
        _uiState.update { it.copy(editingMessage = null) }
    }

    fun updateBotPresence(status: String, activityType: Int, activityText: String) {
        tokenStore.setSavedStatus(status)
        tokenStore.setSavedActivity(activityType, activityText)
        _uiState.update {
            it.copy(
                botStatus = status,
                botActivityType = activityType,
                botActivityText = activityText,
                bannerMessage = "Bot presence updated.",
            )
        }
        gateway.updatePresence(status, activityType, activityText)
    }

    fun togglePrivilegedIntents(enabled: Boolean) {
        tokenStore.setUsePrivilegedIntents(enabled)
        _uiState.update {
            it.copy(
                usePrivilegedIntents = enabled,
                intentsWarning = null,
            )
        }
        val token = _uiState.value.activeToken
        if (token.isNotBlank()) {
            gateway.connect(
                rawToken = token,
                usePrivilegedIntents = enabled,
                status = _uiState.value.botStatus,
                activityType = _uiState.value.botActivityType,
                activityText = _uiState.value.botActivityText,
            )
        }
    }

    fun reconnectGateway() {
        val token = _uiState.value.activeToken
        if (token.isBlank()) return
        gateway.connect(
            rawToken = token,
            usePrivilegedIntents = _uiState.value.usePrivilegedIntents,
            status = _uiState.value.botStatus,
            activityType = _uiState.value.botActivityType,
            activityText = _uiState.value.botActivityText,
        )
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }

    fun dismissIntentsWarning() {
        _uiState.update { it.copy(intentsWarning = null) }
    }

    private fun handleGatewayEvent(event: GatewayEvent) {
        when (event) {
            is GatewayEvent.Ready -> {
                _uiState.update { it.copy(currentUser = event.user) }
            }

            is GatewayEvent.GuildCreate -> {
                val snap = event.snapshot
                val gid = snap.guild.id
                _uiState.update { state ->
                    val existing = state.guilds[gid]
                    val merged = if (existing == null) {
                        snap
                    } else {
                        snap.copy(
                            guild = snap.guild.copy(
                                approximateMemberCount = snap.guild.approximateMemberCount ?: existing.guild.approximateMemberCount,
                                approximatePresenceCount = snap.guild.approximatePresenceCount ?: existing.guild.approximatePresenceCount,
                            ),
                            members = existing.members + snap.members,
                            presences = existing.presences + snap.presences,
                        )
                    }
                    val order = if (gid in state.guildOrder) state.guildOrder else state.guildOrder + gid
                    val autoCh = if (state.selectedGuildId == gid && state.selectedChannelId == null) {
                        pickDefaultChannel(merged.channels, state.currentUser?.id, merged)?.id
                    } else {
                        state.selectedChannelId
                    }
                    state.copy(
                        guilds = state.guilds + (gid to merged),
                        guildOrder = order,
                        selectedChannelId = autoCh,
                    )
                }
                val selected = _uiState.value.selectedChannelId
                if (_uiState.value.selectedGuildId == gid && selected != null &&
                    _uiState.value.messagesByChannel[selected].isNullOrEmpty()
                ) {
                    loadMessages(selected)
                }
            }

            is GatewayEvent.GuildUpdate -> {
                _uiState.update { state ->
                    val snap = state.guilds[event.guild.id] ?: return@update state
                    state.copy(guilds = state.guilds + (event.guild.id to snap.copy(guild = event.guild)))
                }
            }

            is GatewayEvent.GuildDelete -> {
                _uiState.update { state ->
                    val nextGuilds = state.guilds - event.guildId
                    val nextOrder = state.guildOrder.filterNot { it == event.guildId }
                    val nextSelected = if (state.selectedGuildId == event.guildId) nextOrder.firstOrNull() else state.selectedGuildId
                    state.copy(
                        guilds = nextGuilds,
                        guildOrder = nextOrder,
                        selectedGuildId = nextSelected,
                        selectedChannelId = if (state.selectedGuildId == event.guildId) null else state.selectedChannelId,
                    )
                }
            }

            is GatewayEvent.ChannelUpsert -> {
                val ch = event.channel
                val gid = ch.guildId ?: return
                _uiState.update { state ->
                    val snap = state.guilds[gid] ?: return@update state
                    val updated = snap.channels.filterNot { it.id == ch.id } + ch
                    state.copy(guilds = state.guilds + (gid to snap.copy(channels = updated)))
                }
            }

            is GatewayEvent.ChannelDelete -> {
                val gid = event.guildId ?: return
                _uiState.update { state ->
                    val snap = state.guilds[gid] ?: return@update state
                    val updated = snap.channels.filterNot { it.id == event.channelId }
                    state.copy(
                        guilds = state.guilds + (gid to snap.copy(channels = updated)),
                        selectedChannelId = if (state.selectedChannelId == event.channelId) null else state.selectedChannelId,
                    )
                }
            }

            is GatewayEvent.MessageCreate -> {
                val msg = event.message
                upsertMessage(msg)
                // If it's a DM from someone new, save it to DM list
                if (msg.guildId == null && msg.author.id != _uiState.value.currentUser?.id) {
                    val botId = _uiState.value.currentUser?.id
                    if (botId != null && _uiState.value.dmChannels.none { it.channelId == msg.channelId }) {
                        val entry = SavedDmEntry(
                            channelId = msg.channelId,
                            recipientId = msg.author.id,
                            recipientName = msg.author.displayName,
                            recipientAvatarUrl = msg.author.avatarUrl(128),
                            isBot = msg.author.bot,
                        )
                        tokenStore.saveDm(botId, entry)
                        _uiState.update { it.copy(dmChannels = tokenStore.getSavedDms(botId)) }
                    }
                }
                // Clear typer entry for author
                _uiState.update { state ->
                    val typers = state.typingByChannel[msg.channelId].orEmpty().filterNot { it.userId == msg.author.id }
                    val nextUnread = if (msg.channelId != state.selectedChannelId && msg.author.id != state.currentUser?.id) {
                        state.unreadChannelIds + msg.channelId
                    } else {
                        state.unreadChannelIds
                    }
                    state.copy(
                        typingByChannel = if (typers.isEmpty()) state.typingByChannel - msg.channelId
                        else state.typingByChannel + (msg.channelId to typers),
                        unreadChannelIds = nextUnread,
                    )
                }
            }

            is GatewayEvent.MessageUpdate -> {
                _uiState.update { state ->
                    val list = state.messagesByChannel[event.channelId] ?: return@update state
                    val updated = list.map { m ->
                        if (m.id == event.messageId) {
                            m.copy(
                                content = event.content ?: m.content,
                                editedTimestamp = event.editedTimestamp ?: m.editedTimestamp,
                                embeds = event.embeds ?: m.embeds,
                            )
                        } else m
                    }
                    state.copy(messagesByChannel = state.messagesByChannel + (event.channelId to updated))
                }
            }

            is GatewayEvent.MessageDelete -> {
                _uiState.update { state ->
                    val list = state.messagesByChannel[event.channelId] ?: return@update state
                    val updated = list.filterNot { it.id == event.messageId }
                    state.copy(messagesByChannel = state.messagesByChannel + (event.channelId to updated))
                }
            }

            is GatewayEvent.ReactionAdd -> {
                val meId = _uiState.value.currentUser?.id
                _uiState.update { state ->
                    val list = state.messagesByChannel[event.channelId] ?: return@update state
                    val updated = list.map { msg ->
                        if (msg.id != event.messageId) return@map msg
                        val idx = msg.reactions.indexOfFirst {
                            it.emoji.id == event.emoji.id && it.emoji.name == event.emoji.name
                        }
                        val nextReactions = if (idx >= 0) {
                            msg.reactions.toMutableList().apply {
                                val cur = this[idx]
                                this[idx] = cur.copy(
                                    count = cur.count + 1,
                                    me = cur.me || event.userId == meId,
                                )
                            }
                        } else {
                            msg.reactions + DiscordReaction(
                                count = 1,
                                me = event.userId == meId,
                                emoji = event.emoji,
                            )
                        }
                        msg.copy(reactions = nextReactions)
                    }
                    state.copy(messagesByChannel = state.messagesByChannel + (event.channelId to updated))
                }
            }

            is GatewayEvent.ReactionRemove -> {
                val meId = _uiState.value.currentUser?.id
                _uiState.update { state ->
                    val list = state.messagesByChannel[event.channelId] ?: return@update state
                    val updated = list.map { msg ->
                        if (msg.id != event.messageId) return@map msg
                        val nextReactions = msg.reactions.mapNotNull { r ->
                            if (r.emoji.id == event.emoji.id && r.emoji.name == event.emoji.name) {
                                val newCount = r.count - 1
                                if (newCount <= 0) null
                                else r.copy(count = newCount, me = if (event.userId == meId) false else r.me)
                            } else r
                        }
                        msg.copy(reactions = nextReactions)
                    }
                    state.copy(messagesByChannel = state.messagesByChannel + (event.channelId to updated))
                }
            }

            is GatewayEvent.TypingStart -> {
                val meId = _uiState.value.currentUser?.id
                if (event.userId == meId) return
                _uiState.update { state ->
                    val resolvedName = event.username
                        ?: state.activeGuild?.members?.get(event.userId)?.effectiveName
                        ?: "Someone"
                    val entry = TypingEntry(
                        userId = event.userId,
                        displayName = resolvedName,
                        expiresAtMs = System.currentTimeMillis() + 8000L,
                    )
                    val nextList = state.typingByChannel[event.channelId].orEmpty()
                        .filterNot { it.userId == event.userId } + entry
                    state.copy(typingByChannel = state.typingByChannel + (event.channelId to nextList))
                }
            }

            is GatewayEvent.PresenceUpdate -> {
                _uiState.update { state ->
                    val snap = state.guilds[event.guildId] ?: return@update state
                    state.copy(
                        guilds = state.guilds + (event.guildId to snap.copy(
                            presences = snap.presences + (event.userId to event.presence)
                        ))
                    )
                }
            }

            is GatewayEvent.MemberUpsert -> {
                val uid = event.member.user?.id ?: return
                _uiState.update { state ->
                    val snap = state.guilds[event.guildId] ?: return@update state
                    state.copy(
                        guilds = state.guilds + (event.guildId to snap.copy(
                            members = snap.members + (uid to event.member)
                        ))
                    )
                }
            }

            is GatewayEvent.MemberRemove -> {
                _uiState.update { state ->
                    val snap = state.guilds[event.guildId] ?: return@update state
                    state.copy(
                        guilds = state.guilds + (event.guildId to snap.copy(
                            members = snap.members - event.userId
                        ))
                    )
                }
            }

            is GatewayEvent.DisallowedIntentsFallback -> {
                _uiState.update {
                    it.copy(
                        usePrivilegedIntents = false,
                        intentsWarning = event.message,
                    )
                }
            }

            is GatewayEvent.FatalAuthError -> {
                gateway.disconnect()
                tokenStore.setActiveBotId(null)
                _uiState.update {
                    it.copy(
                        screen = AppScreen.LOGIN,
                        loginError = event.message,
                    )
                }
            }
        }
    }

    private fun upsertMessage(message: DiscordMessage) {
        _uiState.update { state ->
            val currentList = state.messagesByChannel[message.channelId].orEmpty()
            val idx = currentList.indexOfFirst { it.id == message.id }
            val nextList = if (idx >= 0) {
                currentList.toMutableList().apply { this[idx] = message }
            } else {
                (currentList + message).sortedBy { it.id.toULongOrNull() ?: 0UL }
            }.let { list ->
                if (list.size > MAX_MESSAGES_PER_CHANNEL) list.takeLast(MAX_MESSAGES_PER_CHANNEL) else list
            }
            val nextMap = (state.messagesByChannel + (message.channelId to nextList)).let { map ->
                if (map.size > MAX_CACHED_CHANNELS) {
                    val activeId = state.selectedChannelId
                    val toEvict = map.keys.firstOrNull { it != activeId && it != message.channelId }
                    if (toEvict != null) map - toEvict else map
                } else map
            }
            state.copy(messagesByChannel = nextMap)
        }
    }

    private fun cacheAuthorsAsMembers(channelId: String, messages: List<DiscordMessage>) {
        val gid = _uiState.value.selectedGuildId ?: return
        val snap = _uiState.value.guilds[gid] ?: return
        if (snap.channels.none { it.id == channelId }) return
        _uiState.update { state ->
            val currentSnap = state.guilds[gid] ?: return@update state
            val updated = currentSnap.members.toMutableMap()
            messages.forEach { m ->
                val uid = m.author.id
                if (uid !in updated) {
                    updated[uid] = m.member?.copy(user = m.author) ?: DiscordGuildMember(user = m.author)
                }
            }
            state.copy(guilds = state.guilds + (gid to currentSnap.copy(members = updated)))
        }
    }

    private fun markChannelRead(channelId: String) {
        _uiState.update { state ->
            if (channelId !in state.unreadChannelIds) state
            else state.copy(unreadChannelIds = state.unreadChannelIds - channelId)
        }
    }

    private fun pickDefaultChannel(
        channels: List<DiscordChannel>,
        userId: String?,
        guild: GuildSnapshot?,
    ): DiscordChannel? {
        return channels
            .filter {
                (it.type == ChannelType.GUILD_TEXT || it.type == ChannelType.GUILD_ANNOUNCEMENT) &&
                    DiscordPermissions.canViewChannel(userId, guild, it)
            }
            .sortedBy { it.position }
            .firstOrNull()
    }

    override fun onCleared() {
        super.onCleared()
        gateway.disconnect()
    }

    companion object {
        private const val MAX_MESSAGES_PER_CHANNEL = 150
        private const val MAX_CACHED_CHANNELS = 10
    }
}

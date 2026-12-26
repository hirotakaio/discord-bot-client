package io.hirotaka.discordbotclient.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import io.hirotaka.discordbotclient.BotUiState
import io.hirotaka.discordbotclient.data.ChannelType
import io.hirotaka.discordbotclient.data.DiscordChannel
import io.hirotaka.discordbotclient.data.DiscordEmbed
import io.hirotaka.discordbotclient.data.DiscordEmoji
import io.hirotaka.discordbotclient.data.DiscordGuild
import io.hirotaka.discordbotclient.data.DiscordMentionHelper
import io.hirotaka.discordbotclient.data.DiscordMessage
import io.hirotaka.discordbotclient.data.DiscordPermissions
import io.hirotaka.discordbotclient.data.DiscordTimestamp
import io.hirotaka.discordbotclient.data.DiscordUser
import io.hirotaka.discordbotclient.data.GatewayConnectionState
import io.hirotaka.discordbotclient.data.GuildSnapshot
import io.hirotaka.discordbotclient.data.MentionSuggestion
import io.hirotaka.discordbotclient.data.SavedBotAccount
import io.hirotaka.discordbotclient.data.SavedDmEntry
import io.hirotaka.discordbotclient.ui.components.AppBotBadge
import io.hirotaka.discordbotclient.ui.components.DateDivider
import io.hirotaka.discordbotclient.ui.components.DiscordBotEmblem
import io.hirotaka.discordbotclient.ui.components.DiscordMessageRow
import io.hirotaka.discordbotclient.ui.components.DiscordWanderingCubes
import io.hirotaka.discordbotclient.ui.components.TypingDotsIndicator
import io.hirotaka.discordbotclient.ui.components.UserAvatar
import io.hirotaka.discordbotclient.ui.components.liquidGlassSurface
import io.hirotaka.discordbotclient.ui.components.smoothSpringPress
import io.hirotaka.discordbotclient.ui.theme.DiscordColors
import kotlinx.coroutines.launch

@Composable
fun MainChatScreen(
    state: BotUiState,
    onSelectHome: () -> Unit,
    onSelectGuild: (String) -> Unit,
    onSelectChannel: (String) -> Unit,
    onSelectDm: (String) -> Unit,
    onOpenDmWithUser: (String, (Boolean, String?) -> Unit) -> Unit,
    onToggleCategory: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onSendEmbed: (String?, DiscordEmbed, (Boolean, String?) -> Unit) -> Unit,
    onLoadOlder: () -> Unit,
    onRefreshChannel: () -> Unit,
    onReply: (DiscordMessage) -> Unit,
    onCancelReply: () -> Unit,
    onStartEdit: (DiscordMessage) -> Unit,
    onCancelEdit: () -> Unit,
    onDeleteMessage: (DiscordMessage) -> Unit,
    onToggleReaction: (DiscordMessage, DiscordEmoji) -> Unit,
    onLoadPins: () -> Unit,
    onTyping: () -> Unit,
    onUpdatePresence: (String, Int, String) -> Unit,
    onTogglePrivilegedIntents: (Boolean) -> Unit,
    onReconnect: () -> Unit,
    onSwitchBot: (SavedBotAccount) -> Unit,
    onLogout: () -> Unit,
    onDismissError: () -> Unit,
    onDismissBanner: () -> Unit,
    onDismissIntentsWarning: () -> Unit,
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var composerText by remember { mutableStateOf("") }
    var actionMessage by remember { mutableStateOf<DiscordMessage?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var showEmbedBuilder by remember { mutableStateOf(false) }
    var showNewDmDialog by remember { mutableStateOf(false) }
    var showPins by remember { mutableStateOf(false) }
    var showMembers by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var previewImageUrl by remember { mutableStateOf<String?>(null) }
    var inspectedUser by remember { mutableStateOf<DiscordUser?>(null) }

    LaunchedEffect(state.editingMessage?.id) {
        state.editingMessage?.let { composerText = it.content }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        scrimColor = Color.Black.copy(alpha = 0.62f),
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = DiscordColors.BackgroundSidebar,
                drawerContentColor = DiscordColors.TextPrimary,
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .fillMaxHeight(),
            ) {
                DiscordDrawerContent(
                    state = state,
                    onSelectHome = onSelectHome,
                    onSelectGuild = onSelectGuild,
                    onSelectChannel = { chId ->
                        onSelectChannel(chId)
                        scope.launch { drawerState.close() }
                    },
                    onSelectDm = { dmId ->
                        onSelectDm(dmId)
                        scope.launch { drawerState.close() }
                    },
                    onNewDmClick = { showNewDmDialog = true },
                    onToggleCategory = onToggleCategory,
                    onOpenSearch = { showSearch = true },
                    onOpenSettings = { showSettings = true },
                )
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DiscordColors.BackgroundChat)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            ChatTopBar(
                channel = state.activeChannel,
                guildName = state.activeGuild?.guild?.name,
                isHome = state.isHomeSelected,
                onMenuClick = { scope.launch { drawerState.open() } },
                onSearchClick = { showSearch = true },
                onRefreshClick = onRefreshChannel,
                onPinsClick = {
                    onLoadPins()
                    showPins = true
                },
                onMembersClick = { showMembers = true },
                showMembersButton = !state.isHomeSelected && state.activeGuild != null,
            )

            // Connection / Status Strips
            AnimatedVisibility(
                visible = state.connectionState != GatewayConnectionState.CONNECTED &&
                    state.connectionState != GatewayConnectionState.CONNECTING
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (state.connectionState == GatewayConnectionState.RECONNECTING)
                                DiscordColors.Yellow.copy(alpha = 0.2f)
                            else DiscordColors.Red.copy(alpha = 0.24f)
                        )
                        .clickable { onReconnect() }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = if (state.connectionState == GatewayConnectionState.RECONNECTING)
                            DiscordColors.Yellow else DiscordColors.RedBright,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (state.connectionState == GatewayConnectionState.RECONNECTING)
                            "Reconnecting to Discord Gateway..."
                        else "Disconnected — tap to reconnect",
                        color = DiscordColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            AnimatedVisibility(visible = state.intentsWarning != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DiscordColors.BlurpleSoft)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = state.intentsWarning.orEmpty(),
                        color = DiscordColors.BlurpleText,
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismissIntentsWarning, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = DiscordColors.BlurpleText, modifier = Modifier.size(16.dp))
                    }
                }
            }

            AnimatedVisibility(visible = state.errorMessage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DiscordColors.Red.copy(alpha = 0.25f))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = state.errorMessage.orEmpty(),
                        color = Color(0xFFFFB8BA),
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismissError, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }

            AnimatedVisibility(visible = state.bannerMessage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DiscordColors.Green.copy(alpha = 0.22f))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = state.bannerMessage.orEmpty(),
                        color = Color(0xFFB5F5CC),
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismissBanner, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = Color.White, modifier = Modifier.size(15.dp))
                    }
                }
            }

            // Message area
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val activeChannel = state.activeChannel
                when {
                    activeChannel == null -> {
                        EmptyChannelPlaceholder(
                            isHome = state.isHomeSelected,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onNewDm = { showNewDmDialog = true },
                        )
                    }
                    state.isLoadingMessages && state.activeMessages.isEmpty() -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = DiscordColors.Blurple, strokeWidth = 3.dp)
                        }
                    }
                    else -> {
                        MessageFeed(
                            channel = activeChannel,
                            messages = state.activeMessages,
                            guild = state.activeGuild,
                            currentUserId = state.currentUser?.id,
                            hasMore = state.hasMoreActiveMessages,
                            isLoadingOlder = state.isLoadingOlder,
                            onLoadOlder = onLoadOlder,
                            onLongPress = { actionMessage = it },
                            onReactionClick = onToggleReaction,
                            onImageClick = { previewImageUrl = it },
                            onAuthorClick = { inspectedUser = it.author },
                        )
                    }
                }
            }

            // Typing indicator
            AnimatedVisibility(visible = state.activeTypers.isNotEmpty()) {
                val names = state.activeTypers.map { it.displayName }
                val text = when (names.size) {
                    1 -> "${names[0]} is typing..."
                    2 -> "${names[0]} and ${names[1]} are typing..."
                    else -> "Several people are typing..."
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TypingDotsIndicator(color = DiscordColors.TextSecondary, dotSize = 4.5.dp)
                    Text(
                        text = text,
                        color = DiscordColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            // Reply / Edit context bar
            val replyingTo = state.replyingTo
            val editing = state.editingMessage
            if (replyingTo != null || editing != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DiscordColors.BackgroundSidebar)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (editing != null) "Editing message"
                        else "Replying to @${replyingTo!!.author.displayName}",
                        color = DiscordColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            if (editing != null) {
                                onCancelEdit()
                                composerText = ""
                            } else {
                                onCancelReply()
                            }
                        },
                        modifier = Modifier.size(26.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Cancel",
                            tint = DiscordColors.TextMuted,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            // Message composer (with permission check & @mention/#channel/:emoji autocomplete)
            if (state.activeChannel != null) {
                if (!state.canSendInActiveChannel && state.editingMessage == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .liquidGlassSurface(shape = RoundedCornerShape(22.dp), baseTint = Color(0xCC23252C))
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = DiscordColors.TextMuted,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "You do not have permission to send messages in this channel.",
                            color = DiscordColors.TextMuted,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                } else {
                    val activeTrigger = remember(composerText) {
                        DiscordMentionHelper.findActiveTrigger(composerText)
                    }
                    val suggestions = remember(activeTrigger, state.activeGuild, state.currentUser?.id) {
                        if (activeTrigger != null) {
                            DiscordMentionHelper.buildSuggestions(
                                trigger = activeTrigger,
                                guild = state.activeGuild,
                                currentUserId = state.currentUser?.id,
                            )
                        } else emptyList()
                    }

                    AnimatedVisibility(
                        visible = activeTrigger != null && suggestions.isNotEmpty(),
                        enter = fadeIn() + slideInVertically(
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium),
                            initialOffsetY = { it / 2 },
                        ),
                        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
                    ) {
                        MentionAutocompletePopup(
                            suggestions = suggestions,
                            onSelect = { suggestion ->
                                activeTrigger?.let { trig ->
                                    composerText = DiscordMentionHelper.applySuggestion(composerText, trig, suggestion)
                                }
                            },
                        )
                    }

                    DiscordComposer(
                        channelName = state.activeChannel!!.displayName,
                        isDm = state.activeChannel!!.isDm,
                        text = composerText,
                        isSending = state.isSendingMessage,
                        isEditing = state.editingMessage != null,
                        onTextChange = {
                            composerText = it
                            if (it.isNotEmpty()) onTyping()
                        },
                        onAddEmbedClick = { showEmbedBuilder = true },
                        onEmojiClick = { showEmojiPicker = true },
                        onSendClick = {
                            if (composerText.isNotBlank()) {
                                onSendMessage(composerText)
                                composerText = ""
                            }
                        },
                    )
                }
            }
        }
    }

    // Sheets & Dialogs
    actionMessage?.let { msg ->
        MessageActionsSheet(
            message = msg,
            isOwnMessage = msg.author.id == state.currentUser?.id,
            onDismiss = { actionMessage = null },
            onReply = { onReply(msg) },
            onReact = { emoji -> onToggleReaction(msg, emoji) },
            onEdit = { onStartEdit(msg) },
            onDelete = { onDeleteMessage(msg) },
        )
    }

    if (showSettings && state.currentUser != null) {
        BotSettingsSheet(
            botUser = state.currentUser,
            connectionState = state.connectionState,
            latencyMs = state.latencyMs,
            currentStatus = state.botStatus,
            currentActivityType = state.botActivityType,
            currentActivityText = state.botActivityText,
            usePrivilegedIntents = state.usePrivilegedIntents,
            savedBots = state.savedBots,
            onDismiss = { showSettings = false },
            onApplyPresence = onUpdatePresence,
            onTogglePrivilegedIntents = onTogglePrivilegedIntents,
            onReconnect = onReconnect,
            onSwitchBot = onSwitchBot,
            onLogout = onLogout,
        )
    }

    if (showEmbedBuilder && state.activeChannel != null) {
        EmbedBuilderDialog(
            channelName = state.activeChannel!!.displayName,
            onDismiss = { showEmbedBuilder = false },
            onSend = onSendEmbed,
        )
    }

    if (showNewDmDialog) {
        NewDmDialog(
            onDismiss = { showNewDmDialog = false },
            onOpenDm = { uid, cb ->
                onOpenDmWithUser(uid) { ok, err ->
                    if (ok) scope.launch { drawerState.close() }
                    cb(ok, err)
                }
            },
        )
    }

    if (showPins) {
        PinnedMessagesSheet(
            pins = state.pinnedMessages,
            isLoading = state.isLoadingPins,
            guild = state.activeGuild,
            onDismiss = { showPins = false },
            onImageClick = { previewImageUrl = it },
        )
    }

    if (showMembers && state.activeGuild != null) {
        MemberListSheet(
            guild = state.activeGuild!!,
            membersUnavailable = state.isMembersUnavailable,
            onDismiss = { showMembers = false },
            onStartDm = { user ->
                onOpenDmWithUser(user.id) { _, _ -> }
            },
        )
    }

    inspectedUser?.let { user ->
        UserProfileDialog(
            user = user,
            guild = state.activeGuild,
            presence = state.activeGuild?.presences?.get(user.id),
            isMe = user.id == state.currentUser?.id,
            onDismiss = { inspectedUser = null },
            onSendDm = { onOpenDmWithUser(user.id) { _, _ -> } },
        )
    }

    previewImageUrl?.let { url ->
        FullscreenImageDialog(
            imageUrl = url,
            onDismiss = { previewImageUrl = null },
        )
    }

    if (showSearch) {
        GlobalSearchDialog(
            state = state,
            onDismiss = { showSearch = false },
            onSelectGuildAndChannel = { gid, chId ->
                if (state.selectedGuildId != gid || state.isHomeSelected) {
                    onSelectGuild(gid)
                }
                onSelectChannel(chId)
                scope.launch { drawerState.close() }
            },
            onSelectMember = { user ->
                inspectedUser = user
            },
        )
    }

    if (showEmojiPicker) {
        EmojiPickerSheet(
            guildEmojis = state.activeGuild?.emojis.orEmpty(),
            onDismiss = { showEmojiPicker = false },
            onPickEmoji = { emojiText ->
                composerText = if (composerText.isEmpty() || composerText.endsWith(" ")) {
                    composerText + emojiText
                } else {
                    "$composerText $emojiText"
                }
            },
        )
    }
}

@Composable
private fun DiscordDrawerContent(
    state: BotUiState,
    onSelectHome: () -> Unit,
    onSelectGuild: (String) -> Unit,
    onSelectChannel: (String) -> Unit,
    onSelectDm: (String) -> Unit,
    onNewDmClick: () -> Unit,
    onToggleCategory: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DiscordColors.BackgroundRail)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Server Rail
            LazyColumn(
                modifier = Modifier
                    .width(68.dp)
                    .fillMaxHeight()
                    .background(DiscordColors.BackgroundRail),
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    HomeRailButton(
                        selected = state.isHomeSelected,
                        onClick = onSelectHome,
                    )
                }
                item {
                    Box(
                        modifier = Modifier
                            .width(32.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(DiscordColors.Divider),
                    )
                }
                items(state.guildOrder, key = { it }) { guildId ->
                    val snap = state.guilds[guildId] ?: return@items
                    val hasUnread = snap.channels.any { it.id in state.unreadChannelIds }
                    GuildRailIcon(
                        guild = snap.guild,
                        selected = !state.isHomeSelected && state.selectedGuildId == guildId,
                        hasUnread = hasUnread,
                        onClick = { onSelectGuild(guildId) },
                    )
                }
            }

            // Channel / DM Sidebar
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 16.dp))
                    .background(DiscordColors.BackgroundSidebar),
            ) {
                if (state.isHomeSelected) {
                    DmSidebar(
                        dms = state.dmChannels,
                        selectedChannelId = state.selectedChannelId,
                        onSelectDm = onSelectDm,
                        onNewDmClick = onNewDmClick,
                    )
                } else {
                    val guildSnap = state.activeGuild
                    if (guildSnap != null) {
                        GuildChannelsSidebar(
                            snapshot = guildSnap,
                            currentUserId = state.currentUser?.id,
                            selectedChannelId = state.selectedChannelId,
                            unreadChannelIds = state.unreadChannelIds,
                            collapsedCategoryIds = state.collapsedCategoryIds,
                            onSelectChannel = onSelectChannel,
                            onToggleCategory = onToggleCategory,
                            onOpenSearch = onOpenSearch,
                        )
                    } else {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No servers found", color = DiscordColors.TextMuted, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        // Floating Liquid Glass Profile & Settings Dock (Photo 8 style)
        state.currentUser?.let { bot ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .liquidGlassSurface(shape = RoundedCornerShape(22.dp), baseTint = Color(0xCC1E2027))
                    .smoothSpringPress(onClick = onOpenSettings)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UserAvatar(
                    imageUrl = bot.avatarUrl(96),
                    fallbackInitials = bot.username.take(2),
                    size = 36.dp,
                    status = state.botStatus,
                    statusCutoutColor = Color(0xFF1E2027),
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = bot.displayName,
                            color = DiscordColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        AppBotBadge(isVerified = bot.isVerifiedBot)
                    }
                    val sub = when {
                        state.botActivityText.isNotBlank() -> state.botActivityText
                        state.latencyMs != null -> "Online • ${state.latencyMs}ms"
                        else -> bot.tag
                    }
                    Text(
                        text = sub,
                        color = DiscordColors.TextMuted,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onOpenSearch, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = DiscordColors.TextSecondary,
                        modifier = Modifier.size(19.dp),
                    )
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Bot Settings",
                        tint = DiscordColors.TextSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeRailButton(selected: Boolean, onClick: () -> Unit) {
    val corner by animateDpAsState(targetValue = if (selected) 15.dp else 24.dp, label = "homeCorner")
    val bg by animateColorAsState(
        targetValue = if (selected) DiscordColors.Blurple else DiscordColors.BackgroundChat,
        label = "homeBg",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(4.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(Color.White),
            )
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(corner))
                .background(bg)
                .clickable { onClick() },
            contentAlignment = Alignment.Center,
        ) {
            DiscordBotEmblem(size = 34.dp, showBadgeBackground = false)
        }
    }
}

@Composable
private fun GuildRailIcon(
    guild: DiscordGuild,
    selected: Boolean,
    hasUnread: Boolean,
    onClick: () -> Unit,
) {
    val corner by animateDpAsState(targetValue = if (selected) 15.dp else 24.dp, label = "guildCorner")
    val bg by animateColorAsState(
        targetValue = if (selected) DiscordColors.Blurple else DiscordColors.BackgroundChat,
        label = "guildBg",
    )
    val pillHeight by animateDpAsState(
        targetValue = when {
            selected -> 36.dp
            hasUnread -> 9.dp
            else -> 0.dp
        },
        label = "pillH",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (pillHeight > 0.dp) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(4.dp)
                    .height(pillHeight)
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(Color.White),
            )
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(corner))
                .background(bg)
                .clickable { onClick() },
            contentAlignment = Alignment.Center,
        ) {
            val iconUrl = guild.iconUrl(128)
            if (iconUrl != null) {
                AsyncImage(
                    model = iconUrl,
                    contentDescription = guild.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = guild.initials,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun DmSidebar(
    dms: List<SavedDmEntry>,
    selectedChannelId: String?,
    onSelectDm: (String) -> Unit,
    onNewDmClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Direct Messages",
                color = DiscordColors.TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
            IconButton(
                onClick = onNewDmClick,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(DiscordColors.BackgroundInput),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "New DM", tint = DiscordColors.TextPrimary, modifier = Modifier.size(18.dp))
            }
        }
        HorizontalDivider(color = DiscordColors.Divider.copy(alpha = 0.6f))

        if (dms.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "No open DMs yet",
                    color = DiscordColors.TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Tap + to open a DM using a User ID, or DMs will appear here automatically when users message your bot.",
                    color = DiscordColors.TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 6.dp, horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                items(dms, key = { it.channelId }) { dm ->
                    val selected = dm.channelId == selectedChannelId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) DiscordColors.BackgroundSelected else Color.Transparent)
                            .clickable { onSelectDm(dm.channelId) }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UserAvatar(
                            imageUrl = dm.recipientAvatarUrl,
                            fallbackInitials = dm.recipientName.take(2),
                            size = 34.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = dm.recipientName,
                            color = if (selected) DiscordColors.TextPrimary else DiscordColors.TextSecondary,
                            fontSize = 14.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (dm.isBot) AppBotBadge()
                    }
                }
            }
        }
    }
}

@Composable
private fun GuildChannelsSidebar(
    snapshot: GuildSnapshot,
    currentUserId: String?,
    selectedChannelId: String?,
    unreadChannelIds: Set<String>,
    collapsedCategoryIds: Set<String>,
    onSelectChannel: (String) -> Unit,
    onToggleCategory: (String) -> Unit,
    onOpenSearch: () -> Unit,
) {
    val categories = remember(snapshot.channels) {
        snapshot.channels.filter { it.type == ChannelType.GUILD_CATEGORY }.sortedBy { it.position }
    }
    val nonCategoryChannels = remember(snapshot.channels, snapshot.roles, snapshot.members, currentUserId) {
        snapshot.channels
            .filter { ch ->
                ch.type != ChannelType.GUILD_CATEGORY &&
                    DiscordPermissions.canViewChannel(currentUserId, snapshot, ch)
            }
            .sortedWith(compareBy<DiscordChannel> { it.type }.thenBy { it.position })
    }
    val uncategorized = remember(nonCategoryChannels) {
        nonCategoryChannels.filter { it.parentId == null && it.isMessageable }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Text(
                text = snapshot.guild.name,
                color = DiscordColors.TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            snapshot.guild.displayMemberCount?.let { count ->
                Text(
                    text = "$count Members • Community",
                    color = DiscordColors.TextMuted,
                    fontSize = 11.5.sp,
                )
            }
            Spacer(Modifier.height(10.dp))
            // Photo 8 Search pill button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(DiscordColors.BackgroundRail)
                    .clickable { onOpenSearch() }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = DiscordColors.TextMuted,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Search",
                    color = DiscordColors.TextMuted,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        HorizontalDivider(color = DiscordColors.Divider.copy(alpha = 0.6f))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 8.dp),
        ) {
            items(uncategorized, key = { "u_${it.id}" }) { ch ->
                ChannelRow(
                    channel = ch,
                    selected = ch.id == selectedChannelId,
                    unread = ch.id in unreadChannelIds,
                    isPrivate = DiscordPermissions.isChannelLockedForEveryone(snapshot, ch),
                    onClick = { if (ch.isMessageable) onSelectChannel(ch.id) },
                )
            }

            categories.forEach { category ->
                val children = nonCategoryChannels.filter { it.parentId == category.id }
                if (children.isNotEmpty()) {
                    val isCollapsed = category.id in collapsedCategoryIds
                    item(key = "cat_${category.id}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleCategory(category.id) }
                                .padding(start = 2.dp, end = 6.dp, top = 14.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (isCollapsed) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                                contentDescription = null,
                                tint = DiscordColors.TextMuted,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = category.displayName.uppercase(),
                                color = DiscordColors.TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    val visibleChildren = if (isCollapsed) {
                        children.filter { it.id == selectedChannelId }
                    } else {
                        children
                    }
                    items(visibleChildren, key = { "ch_${it.id}" }) { ch ->
                        ChannelRow(
                            channel = ch,
                            selected = ch.id == selectedChannelId,
                            unread = ch.id in unreadChannelIds,
                            isPrivate = DiscordPermissions.isChannelLockedForEveryone(snapshot, ch),
                            onClick = { if (ch.isMessageable) onSelectChannel(ch.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChannelRow(
    channel: DiscordChannel,
    selected: Boolean,
    unread: Boolean,
    isPrivate: Boolean = false,
    onClick: () -> Unit,
) {
    val icon = when {
        isPrivate && channel.type == ChannelType.GUILD_TEXT -> Icons.Rounded.Lock
        channel.type == ChannelType.GUILD_ANNOUNCEMENT -> Icons.Rounded.Campaign
        channel.type == ChannelType.GUILD_VOICE || channel.type == ChannelType.GUILD_STAGE_VOICE -> Icons.AutoMirrored.Rounded.VolumeUp
        channel.type == ChannelType.GUILD_FORUM || channel.type == ChannelType.GUILD_MEDIA -> Icons.Rounded.Forum
        else -> Icons.Rounded.Tag
    }
    val textColor = when {
        selected || unread -> DiscordColors.TextPrimary
        !channel.isMessageable -> DiscordColors.TextMuted.copy(alpha = 0.7f)
        else -> DiscordColors.TextMuted
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp),
    ) {
        if (unread && !selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(width = 3.dp, height = 7.dp)
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(Color.White),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(if (selected) DiscordColors.BackgroundSelected else Color.Transparent)
                .clickable(enabled = channel.isMessageable) { onClick() }
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = channel.displayName,
                color = textColor,
                fontSize = 14.5.sp,
                fontWeight = if (selected || unread) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ChatTopBar(
    channel: DiscordChannel?,
    guildName: String?,
    isHome: Boolean,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onPinsClick: () -> Unit,
    onMembersClick: () -> Unit,
    showMembersButton: Boolean,
) {
    Column(modifier = Modifier.fillMaxWidth().background(DiscordColors.BackgroundChat)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onMenuClick) {
                Icon(Icons.Rounded.Menu, contentDescription = "Open menu", tint = DiscordColors.TextPrimary)
            }
            if (channel != null) {
                Icon(
                    imageVector = if (channel.isDm) Icons.Rounded.AlternateEmail else Icons.Rounded.Tag,
                    contentDescription = null,
                    tint = DiscordColors.TextMuted,
                    modifier = Modifier.size(21.dp),
                )
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = channel.displayName,
                        color = DiscordColors.TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val subtitle = channel.topic?.takeIf { it.isNotBlank() } ?: guildName
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            color = DiscordColors.TextMuted,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(onClick = onSearchClick) {
                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = DiscordColors.TextSecondary, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onRefreshClick) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = DiscordColors.TextSecondary, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onPinsClick) {
                    Icon(Icons.Rounded.PushPin, contentDescription = "Pinned", tint = DiscordColors.TextSecondary, modifier = Modifier.size(20.dp))
                }
                if (showMembersButton) {
                    IconButton(onClick = onMembersClick) {
                        Icon(Icons.Rounded.Group, contentDescription = "Members", tint = DiscordColors.TextSecondary, modifier = Modifier.size(21.dp))
                    }
                }
            } else {
                Text(
                    text = if (isHome) "Direct Messages" else "Discord Bot Client",
                    color = DiscordColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        HorizontalDivider(color = DiscordColors.Divider.copy(alpha = 0.7f))
    }
}

@Composable
private fun MessageFeed(
    channel: DiscordChannel,
    messages: List<DiscordMessage>,
    guild: GuildSnapshot?,
    currentUserId: String?,
    hasMore: Boolean,
    isLoadingOlder: Boolean,
    onLoadOlder: () -> Unit,
    onLongPress: (DiscordMessage) -> Unit,
    onReactionClick: (DiscordMessage, DiscordEmoji) -> Unit,
    onImageClick: (String) -> Unit,
    onAuthorClick: (DiscordMessage) -> Unit,
) {
    val listState = rememberLazyListState()
    val lastMsgId = messages.lastOrNull()?.id

    LaunchedEffect(channel.id, lastMsgId) {
        if (messages.isNotEmpty()) {
            listState.scrollToItem(0)
        }
    }

    val reversedMessages = remember(messages) { messages.asReversed() }

    LazyColumn(
        state = listState,
        reverseLayout = true,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 10.dp, bottom = 10.dp),
    ) {
        itemsIndexed(
            items = reversedMessages,
            key = { _, msg -> msg.id },
        ) { index, msg ->
            val olderMsg = reversedMessages.getOrNull(index + 1)
            val isGrouped = isMessageGrouped(olderMsg, msg)
            val showDateDivider = olderMsg == null ||
                DiscordTimestamp.dayKey(olderMsg.timestamp) != DiscordTimestamp.dayKey(msg.timestamp)
            val mentionedMe = msg.mentionEveryone ||
                (currentUserId != null && msg.mentions.any { it.id == currentUserId })

            Column {
                if (showDateDivider) {
                    val label = DiscordTimestamp.formatDateDivider(msg.timestamp)
                    if (label.isNotBlank()) DateDivider(label)
                }
                DiscordMessageRow(
                    message = msg,
                    guild = guild,
                    isGrouped = if (showDateDivider) false else isGrouped,
                    isMentionedMe = mentionedMe,
                    onLongPress = onLongPress,
                    onReactionClick = onReactionClick,
                    onImageClick = onImageClick,
                    onAuthorClick = onAuthorClick,
                )
            }
        }

        if (hasMore && messages.isNotEmpty()) {
            item(key = "load_older") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isLoadingOlder) {
                        DiscordWanderingCubes(color = DiscordColors.Blurple, size = 24.dp)
                    } else {
                        TextButton(onClick = onLoadOlder) {
                            Text("Load older messages", color = DiscordColors.TextLink, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        item(key = "welcome_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(DiscordColors.BackgroundInput),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (channel.isDm) Icons.Rounded.AlternateEmail else Icons.Rounded.Tag,
                        contentDescription = null,
                        tint = DiscordColors.TextPrimary,
                        modifier = Modifier.size(30.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (channel.isDm) channel.displayName else "Welcome to #${channel.displayName}!",
                    color = DiscordColors.TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (channel.isDm) "This is the start of your direct message history."
                    else channel.topic?.takeIf { it.isNotBlank() }
                        ?: "This is the start of the #${channel.displayName} channel.",
                    color = DiscordColors.TextMuted,
                    fontSize = 13.5.sp,
                )
            }
        }
    }
}

private fun isMessageGrouped(older: DiscordMessage?, current: DiscordMessage): Boolean {
    if (older == null) return false
    if (older.author.id != current.author.id) return false
    if (older.webhookId != current.webhookId) return false
    if (current.referencedMessage != null || current.messageReference?.messageId != null) return false
    val t1 = DiscordTimestamp.parseMillis(older.timestamp) ?: return false
    val t2 = DiscordTimestamp.parseMillis(current.timestamp) ?: return false
    return (t2 - t1) in 0L..(7 * 60 * 1000L)
}

@Composable
private fun MentionAutocompletePopup(
    suggestions: List<MentionSuggestion>,
    onSelect: (MentionSuggestion) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .heightIn(max = 220.dp)
            .liquidGlassSurface(shape = RoundedCornerShape(16.dp), baseTint = Color(0xE01E2027)),
        contentPadding = PaddingValues(vertical = 6.dp),
    ) {
        items(suggestions, key = { it.key }) { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(item) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (item) {
                    is MentionSuggestion.MemberItem -> {
                        UserAvatar(
                            imageUrl = item.user.avatarUrl(64),
                            fallbackInitials = item.displayName.take(2),
                            size = 28.dp,
                        )
                        val nameColor = item.roleColor?.let { Color(0xFF000000L or it.toLong()) }
                            ?: DiscordColors.TextPrimary
                        Text(
                            text = item.displayName,
                            color = nameColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (item.user.bot) AppBotBadge(isVerified = item.user.isVerifiedBot)
                        Text(item.user.tag, color = DiscordColors.TextMuted, fontSize = 11.5.sp)
                    }
                    is MentionSuggestion.RoleItem -> {
                        val roleColor = item.role.color.takeIf { it != 0 }?.let { Color(0xFF000000L or it.toLong()) }
                            ?: DiscordColors.BlurpleText
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(roleColor),
                        )
                        Text(
                            text = item.label,
                            color = roleColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        Text("Role", color = DiscordColors.TextMuted, fontSize = 11.5.sp)
                    }
                    is MentionSuggestion.SpecialMentionItem -> {
                        Icon(Icons.Rounded.AlternateEmail, contentDescription = null, tint = DiscordColors.BlurpleText, modifier = Modifier.size(18.dp))
                        Text(item.label, color = DiscordColors.BlurpleText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(item.sublabel.orEmpty(), color = DiscordColors.TextMuted, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    is MentionSuggestion.ChannelItem -> {
                        Icon(Icons.Rounded.Tag, contentDescription = null, tint = DiscordColors.TextMuted, modifier = Modifier.size(18.dp))
                        Text(
                            text = item.channel.displayName,
                            color = DiscordColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        item.categoryName?.let {
                            Text(it, color = DiscordColors.TextMuted, fontSize = 11.5.sp, maxLines = 1)
                        }
                    }
                    is MentionSuggestion.EmojiItem -> {
                        val url = item.emoji.imageUrl()
                        if (url != null) {
                            AsyncImage(model = url, contentDescription = item.emoji.name, modifier = Modifier.size(24.dp))
                        } else {
                            Text(item.unicodeFallback ?: "?", fontSize = 18.sp)
                        }
                        Text(
                            text = ":${item.emoji.name}:",
                            color = DiscordColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscordComposer(
    channelName: String,
    isDm: Boolean,
    text: String,
    isSending: Boolean,
    isEditing: Boolean,
    onTextChange: (String) -> Unit,
    onAddEmbedClick: () -> Unit,
    onEmojiClick: () -> Unit,
    onSendClick: () -> Unit,
) {
    val canSend = text.isNotBlank() && !isSending
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DiscordColors.BackgroundChat)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(
            onClick = onAddEmbedClick,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(DiscordColors.BackgroundInput),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Send embed",
                tint = DiscordColors.TextSecondary,
                modifier = Modifier.size(22.dp),
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(DiscordColors.BackgroundInput)
                .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 4.dp),
            ) {
                if (text.isEmpty()) {
                    Text(
                        text = if (isEditing) "Edit message..."
                        else if (isDm) "Message @$channelName" else "Message #$channelName",
                        color = DiscordColors.TextMuted,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = text,
                    onValueChange = onTextChange,
                    textStyle = TextStyle(
                        color = DiscordColors.TextPrimary,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                    ),
                    cursorBrush = SolidColor(DiscordColors.Blurple),
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            IconButton(
                onClick = onEmojiClick,
                modifier = Modifier.size(30.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEmotions,
                    contentDescription = "Emoji",
                    tint = DiscordColors.TextSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (canSend) DiscordColors.Blurple else DiscordColors.BackgroundInput)
                .clickable(enabled = canSend) { onSendClick() },
            contentAlignment = Alignment.Center,
        ) {
            if (isSending) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Send",
                    tint = if (canSend) Color.White else DiscordColors.TextMuted,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

@Composable
private fun EmptyChannelPlaceholder(
    isHome: Boolean,
    onOpenDrawer: () -> Unit,
    onNewDm: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        DiscordBotEmblem(size = 72.dp)
        Spacer(Modifier.height(16.dp))
        Text(
            text = if (isHome) "Direct Messages" else "Select a channel",
            color = DiscordColors.TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isHome) "Start a DM using a User ID or open the drawer to browse servers."
            else "Open the menu to pick a server and channel to view and send messages.",
            color = DiscordColors.TextMuted,
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TextButton(
                onClick = onOpenDrawer,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(DiscordColors.Blurple),
            ) {
                Text("Browse Servers", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
            if (isHome) {
                TextButton(
                    onClick = onNewDm,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(DiscordColors.BackgroundInput),
                ) {
                    Text("New DM", color = DiscordColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

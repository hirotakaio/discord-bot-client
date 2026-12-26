package io.hirotaka.discordbotclient.desktop

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.hirotaka.discordbotclient.data.ChannelType
import io.hirotaka.discordbotclient.data.DesktopTokenStore
import io.hirotaka.discordbotclient.data.DiscordApi
import io.hirotaka.discordbotclient.data.DiscordChannel
import io.hirotaka.discordbotclient.data.DiscordGateway
import io.hirotaka.discordbotclient.data.DiscordMentionHelper
import io.hirotaka.discordbotclient.data.DiscordMessage
import io.hirotaka.discordbotclient.data.DiscordPermissions
import io.hirotaka.discordbotclient.data.DiscordTimestamp
import io.hirotaka.discordbotclient.data.DiscordUser
import io.hirotaka.discordbotclient.data.GatewayEvent
import io.hirotaka.discordbotclient.data.GuildSnapshot
import io.hirotaka.discordbotclient.data.MentionSuggestion
import io.hirotaka.discordbotclient.data.normalizeBotToken
import kotlinx.coroutines.launch
import java.awt.Desktop
import java.io.File
import java.net.URI
import java.net.URLEncoder
import javax.swing.JFileChooser

private const val MAX_DESKTOP_MESSAGES = 150

private object DesktopColors {
    val Blurple = Color(0xFF5865F2)
    val BlurpleText = Color(0xFFC9CDFB)
    val Rail = Color(0xFF1E1F22)
    val Sidebar = Color(0xFF2B2D31)
    val Chat = Color(0xFF313338)
    val Input = Color(0xFF383A40)
    val Selected = Color(0xFF404249)
    val Divider = Color(0xFF3F4147)
    val TextPrimary = Color(0xFFF2F3F5)
    val TextSecondary = Color(0xFFB5BAC1)
    val TextMuted = Color(0xFF949BA4)
    val Green = Color(0xFF23A55A)
    val RedBright = Color(0xFFF23F43)
}

fun Modifier.desktopLiquidGlass(shape: RoundedCornerShape = RoundedCornerShape(18.dp)): Modifier = this
    .clip(shape)
    .background(
        Brush.verticalGradient(
            listOf(Color(0xD923252C), Color(0xCC181A20), Color(0xE0111216))
        )
    )
    .border(
        width = 1.dp,
        brush = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.04f))
        ),
        shape = shape,
    )

private fun recordDesktopCrash(throwable: Throwable) {
    runCatching {
        val logFile = File(System.getProperty("user.home"), ".discord-bot-client/crash.log")
        logFile.parentFile?.mkdirs()
        logFile.appendText(
            "\n=== ${java.time.Instant.now()} ===\n${throwable.stackTraceToString()}\n"
        )
    }
    runCatching {
        javax.swing.JOptionPane.showMessageDialog(
            null,
            "Discord Bot Client failed to start:\n${throwable.message ?: throwable.javaClass.simpleName}\n\nDetails saved to ~/.discord-bot-client/crash.log",
            "Discord Bot Client Error",
            javax.swing.JOptionPane.ERROR_MESSAGE,
        )
    }
}

fun main() {
    Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
        recordDesktopCrash(throwable)
    }
    try {
        application {
            Window(
                onCloseRequest = ::exitApplication,
                title = "Discord Bot Client",
                state = rememberWindowState(width = 1220.dp, height = 800.dp),
            ) {
                MaterialTheme(
                    colorScheme = darkColorScheme(
                        primary = DesktopColors.Blurple,
                        background = DesktopColors.Chat,
                        surface = DesktopColors.Sidebar,
                        onBackground = DesktopColors.TextPrimary,
                        onSurface = DesktopColors.TextPrimary,
                    )
                ) {
                    DesktopBotClientApp()
                }
            }
        }
    } catch (t: Throwable) {
        recordDesktopCrash(t)
        throw t
    }
}

@Composable
private fun DesktopBotClientApp() {
    val scope = rememberCoroutineScope()
    val api = remember { DiscordApi() }
    val gateway = remember { DiscordGateway() }
    val store = remember { DesktopTokenStore() }

    var currentUser by remember { mutableStateOf<DiscordUser?>(null) }
    var activeToken by remember { mutableStateOf("") }
    var loginTokenInput by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf<String?>(null) }
    var isLoggingIn by remember { mutableStateOf(false) }

    val guilds = remember { mutableStateMapOf<String, GuildSnapshot>() }
    val guildOrder = remember { mutableStateListOf<String>() }
    var selectedGuildId by remember { mutableStateOf<String?>(null) }
    var selectedChannelId by remember { mutableStateOf<String?>(null) }
    val messagesByChannel = remember { mutableStateMapOf<String, List<DiscordMessage>>() }
    val collapsedCategories = remember { mutableStateListOf<String>() }

    var composerText by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showReportBug by remember { mutableStateOf(false) }
    var latencyMs by remember { mutableStateOf<Long?>(null) }

    fun loadChannel(chId: String, token: String) {
        if (!messagesByChannel[chId].isNullOrEmpty()) return
        scope.launch {
            runCatching {
                api.getChannelMessages(token, chId, limit = 50)
                    .sortedBy { it.id.toULongOrNull() ?: 0UL }
            }.onSuccess { list ->
                messagesByChannel[chId] = list.takeLast(MAX_DESKTOP_MESSAGES)
            }
        }
    }

    fun selectGuild(gid: String, token: String) {
        selectedGuildId = gid
        val snap = guilds[gid]
        val botId = currentUser?.id
        val first = snap?.channels?.firstOrNull {
            (it.type == ChannelType.GUILD_TEXT || it.type == ChannelType.GUILD_ANNOUNCEMENT) &&
                DiscordPermissions.canViewChannel(botId, snap, it)
        }
        selectedChannelId = first?.id
        if (first != null) loadChannel(first.id, token)

        scope.launch {
            val channels = runCatching { api.getGuildChannels(token, gid) }.getOrDefault(emptyList())
            val roles = runCatching { api.getGuildRoles(token, gid) }.getOrDefault(emptyList())
            val members = runCatching { api.getGuildMembers(token, gid, 100) }.getOrDefault(emptyList())
            val selfMember = if (botId != null && members.none { it.user?.id == botId }) {
                runCatching { api.getGuildMember(token, gid, botId) }.getOrNull()
            } else null
            val existing = guilds[gid] ?: return@launch
            val mergedMembers = existing.members.toMutableMap().apply {
                members.forEach { m -> m.user?.id?.let { put(it, m) } }
                if (botId != null && selfMember != null) put(botId, selfMember)
            }
            val updated = existing.copy(
                channels = if (channels.isNotEmpty()) channels else existing.channels,
                roles = if (roles.isNotEmpty()) roles else existing.roles,
                members = mergedMembers,
            )
            guilds[gid] = updated
            if (selectedGuildId == gid && selectedChannelId == null) {
                val ch = updated.channels.firstOrNull {
                    (it.type == ChannelType.GUILD_TEXT || it.type == ChannelType.GUILD_ANNOUNCEMENT) &&
                        DiscordPermissions.canViewChannel(botId, updated, it)
                }
                selectedChannelId = ch?.id
                if (ch != null) loadChannel(ch.id, token)
            }
        }
    }

    fun doLogin(raw: String) {
        val cleaned = normalizeBotToken(raw)
        if (cleaned.isBlank()) {
            loginError = "Enter a valid Discord bot token."
            return
        }
        isLoggingIn = true
        loginError = null
        scope.launch {
            try {
                val user = api.getMe(cleaned)
                val restGuilds = runCatching { api.getGuilds(cleaned) }.getOrDefault(emptyList())
                currentUser = user
                activeToken = cleaned
                guilds.clear()
                guildOrder.clear()
                restGuilds.forEach { g ->
                    guilds[g.id] = GuildSnapshot(guild = g)
                    guildOrder += g.id
                }
                gateway.connect(
                    rawToken = cleaned,
                    usePrivilegedIntents = store.getUsePrivilegedIntents(),
                    status = store.getStatus(),
                    activityType = store.getActivityType(),
                    activityText = store.getActivityText(),
                )
                guildOrder.firstOrNull()?.let { selectGuild(it, cleaned) }
                isLoggingIn = false
            } catch (e: Exception) {
                isLoggingIn = false
                loginError = e.message ?: "Failed to connect."
            }
        }
    }

    LaunchedEffect(Unit) {
        gateway.latencyMs.collect { latencyMs = it }
    }

    LaunchedEffect(Unit) {
        gateway.events.collect { ev ->
            when (ev) {
                is GatewayEvent.GuildCreate -> {
                    val gid = ev.snapshot.guild.id
                    guilds[gid] = ev.snapshot
                    if (gid !in guildOrder) guildOrder += gid
                }
                is GatewayEvent.MessageCreate -> {
                    val msg = ev.message
                    val cur = messagesByChannel[msg.channelId].orEmpty()
                    messagesByChannel[msg.channelId] = (cur + msg).takeLast(MAX_DESKTOP_MESSAGES)
                }
                else -> {}
            }
        }
    }

    if (currentUser == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(DesktopColors.Rail),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .width(440.dp)
                    .desktopLiquidGlass(RoundedCornerShape(20.dp))
                    .padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text("Discord Bot Client", color = DesktopColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Cross-platform Desktop (Windows, macOS, Linux). Paste your Bot Token from the Discord Developer Portal.",
                    color = DesktopColors.TextSecondary,
                    fontSize = 13.5.sp,
                )
                OutlinedTextField(
                    value = loginTokenInput,
                    onValueChange = { loginTokenInput = it },
                    label = { Text("Bot Token") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DesktopColors.Blurple,
                        unfocusedBorderColor = DesktopColors.Divider,
                        focusedTextColor = DesktopColors.TextPrimary,
                        unfocusedTextColor = DesktopColors.TextPrimary,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                loginError?.let {
                    Text(it, color = DesktopColors.RedBright, fontSize = 12.5.sp)
                }
                Button(
                    onClick = { doLogin(loginTokenInput) },
                    enabled = !isLoggingIn,
                    colors = ButtonDefaults.buttonColors(containerColor = DesktopColors.Blurple),
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                ) {
                    if (isLoggingIn) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Text("Log In", fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    val activeGuild = selectedGuildId?.let { guilds[it] }
    val activeChannel = activeGuild?.channels?.firstOrNull { it.id == selectedChannelId }
    val activeMessages = selectedChannelId?.let { messagesByChannel[it] }.orEmpty()
    val botId = currentUser?.id
    val canSend = activeChannel != null && DiscordPermissions.canSendMessages(botId, activeGuild, activeChannel)

    Row(modifier = Modifier.fillMaxSize().background(DesktopColors.Rail)) {
        // 1. Server Rail
        LazyColumn(
            modifier = Modifier.width(72.dp).fillMaxHeight().background(DesktopColors.Rail),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(guildOrder, key = { it }) { gid ->
                val snap = guilds[gid] ?: return@items
                val selected = gid == selectedGuildId
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(if (selected) 15.dp else 24.dp))
                        .background(if (selected) DesktopColors.Blurple else DesktopColors.Chat)
                        .clickable { selectGuild(gid, activeToken) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(snap.guild.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        // 2. Channel Sidebar + Liquid Glass Profile/Settings Dock
        Column(
            modifier = Modifier.width(250.dp).fillMaxHeight().background(DesktopColors.Sidebar),
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                Text(
                    text = activeGuild?.guild?.name ?: "Select Server",
                    color = DesktopColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(DesktopColors.Rail)
                        .clickable { showSearch = true }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = DesktopColors.TextMuted, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Search", color = DesktopColors.TextMuted, fontSize = 13.sp)
                }
            }
            HorizontalDivider(color = DesktopColors.Divider.copy(alpha = 0.6f))

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(8.dp),
            ) {
                val visibleChannels = activeGuild?.channels
                    ?.filter {
                        it.type != ChannelType.GUILD_CATEGORY &&
                            DiscordPermissions.canViewChannel(botId, activeGuild, it)
                    }
                    ?.sortedBy { it.position }
                    .orEmpty()
                val categories = activeGuild?.channels
                    ?.filter { it.type == ChannelType.GUILD_CATEGORY }
                    ?.sortedBy { it.position }
                    .orEmpty()

                val uncategorized = visibleChannels.filter { it.parentId == null && it.isMessageable }
                items(uncategorized, key = { "u_${it.id}" }) { ch ->
                    DesktopChannelRow(
                        channel = ch,
                        selected = ch.id == selectedChannelId,
                        isPrivate = DiscordPermissions.isChannelLockedForEveryone(activeGuild, ch),
                        onClick = {
                            selectedChannelId = ch.id
                            loadChannel(ch.id, activeToken)
                        },
                    )
                }

                categories.forEach { cat ->
                    val children = visibleChannels.filter { it.parentId == cat.id }
                    if (children.isNotEmpty()) {
                        val isCollapsed = cat.id in collapsedCategories
                        item(key = "cat_${cat.id}") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isCollapsed) collapsedCategories.remove(cat.id) else collapsedCategories.add(cat.id)
                                    }
                                    .padding(top = 12.dp, bottom = 4.dp, start = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (isCollapsed) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                                    contentDescription = null,
                                    tint = DesktopColors.TextMuted,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(cat.displayName.uppercase(), color = DesktopColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (!isCollapsed) {
                            items(children, key = { "ch_${it.id}" }) { ch ->
                                DesktopChannelRow(
                                    channel = ch,
                                    selected = ch.id == selectedChannelId,
                                    isPrivate = DiscordPermissions.isChannelLockedForEveryone(activeGuild, ch),
                                    onClick = {
                                        if (ch.isMessageable) {
                                            selectedChannelId = ch.id
                                            loadChannel(ch.id, activeToken)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // Liquid Glass Profile & Settings Dock (Photo 8 style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .desktopLiquidGlass(RoundedCornerShape(18.dp))
                    .clickable { showSettings = true }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(DesktopColors.Blurple),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(currentUser?.displayName?.take(2)?.uppercase() ?: "BT", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(currentUser?.displayName.orEmpty(), color = DesktopColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(latencyMs?.let { "Online • ${it}ms" } ?: "Online", color = DesktopColors.Green, fontSize = 11.sp)
                }
                IconButton(onClick = { showSettings = true }, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = DesktopColors.TextSecondary, modifier = Modifier.size(18.dp))
                }
            }
        }

        // 3. Main Chat Area
        Column(modifier = Modifier.weight(1f).fillMaxHeight().background(DesktopColors.Chat)) {
            Row(
                modifier = Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Tag, contentDescription = null, tint = DesktopColors.TextMuted, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = activeChannel?.displayName ?: "Select a channel",
                    color = DesktopColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { showSearch = true }) {
                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = DesktopColors.TextSecondary)
                }
            }
            HorizontalDivider(color = DesktopColors.Divider.copy(alpha = 0.7f))

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(activeMessages, key = { it.id }) { msg ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(msg.author.displayName, color = DesktopColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
                            Text(DiscordTimestamp.formatShortTime(msg.timestamp), color = DesktopColors.TextMuted, fontSize = 11.sp)
                        }
                        if (msg.content.isNotBlank()) {
                            Text(msg.content, color = DesktopColors.TextSecondary, fontSize = 14.sp)
                        }
                    }
                }
            }

            // Autocomplete + Composer / Permission Lock
            if (activeChannel != null) {
                if (!canSend) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                            .desktopLiquidGlass(RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = DesktopColors.TextMuted, modifier = Modifier.size(17.dp))
                        Text("You do not have permission to send messages in this channel.", color = DesktopColors.TextMuted, fontSize = 13.5.sp)
                    }
                } else {
                    val trigger = remember(composerText) { DiscordMentionHelper.findActiveTrigger(composerText) }
                    val suggestions = remember(trigger, activeGuild, botId) {
                        if (trigger != null) DiscordMentionHelper.buildSuggestions(trigger, activeGuild, botId) else emptyList()
                    }
                    AnimatedVisibility(visible = trigger != null && suggestions.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                                .heightIn(max = 180.dp)
                                .desktopLiquidGlass(RoundedCornerShape(14.dp)),
                            contentPadding = PaddingValues(6.dp),
                        ) {
                            items(suggestions, key = { it.key }) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            trigger?.let { composerText = DiscordMentionHelper.applySuggestion(composerText, it, item) }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(item.label, color = DesktopColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                    item.sublabel?.let { Text(it, color = DesktopColors.TextMuted, fontSize = 11.5.sp) }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DesktopColors.Input)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            if (composerText.isEmpty()) {
                                Text("Message #${activeChannel.displayName}", color = DesktopColors.TextMuted, fontSize = 14.5.sp)
                            }
                            BasicTextField(
                                value = composerText,
                                onValueChange = { composerText = it },
                                textStyle = TextStyle(color = DesktopColors.TextPrimary, fontSize = 14.5.sp),
                                cursorBrush = SolidColor(DesktopColors.Blurple),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        IconButton(
                            onClick = {
                                val textToSend = composerText.trim()
                                if (textToSend.isNotEmpty()) {
                                    val resolved = DiscordMentionHelper.resolveOutgoingMentions(textToSend, activeGuild, botId)
                                    composerText = ""
                                    scope.launch {
                                        runCatching { api.sendMessage(activeToken, activeChannel.id, content = resolved, guildId = activeGuild?.guild?.id) }
                                    }
                                }
                            },
                            modifier = Modifier.size(42.dp).clip(CircleShape).background(DesktopColors.Blurple),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    if (showSearch) {
        DesktopSearchDialog(
            guilds = guilds,
            guildOrder = guildOrder,
            botId = botId,
            activeMessages = activeMessages,
            onDismiss = { showSearch = false },
            onJumpToChannel = { gid, chId ->
                if (selectedGuildId != gid) selectGuild(gid, activeToken)
                selectedChannelId = chId
                loadChannel(chId, activeToken)
                showSearch = false
            },
        )
    }

    if (showSettings) {
        DesktopSettingsDialog(
            botTag = currentUser?.tag.orEmpty(),
            latencyMs = latencyMs,
            onDismiss = { showSettings = false },
            onOpenReportBug = {
                showSettings = false
                showReportBug = true
            },
            onLogout = {
                gateway.disconnect()
                currentUser = null
                showSettings = false
            },
        )
    }

    if (showReportBug) {
        DesktopReportBugDialog(
            botTag = currentUser?.tag,
            latencyMs = latencyMs,
            onDismiss = { showReportBug = false },
        )
    }
}

@Composable
private fun DesktopChannelRow(
    channel: DiscordChannel,
    selected: Boolean,
    isPrivate: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) DesktopColors.Selected else Color.Transparent)
            .clickable(enabled = channel.isMessageable) { onClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = if (isPrivate) Icons.Rounded.Lock else Icons.Rounded.Tag,
            contentDescription = null,
            tint = if (selected) DesktopColors.TextPrimary else DesktopColors.TextMuted,
            modifier = Modifier.size(17.dp),
        )
        Text(
            text = channel.displayName,
            color = if (selected) DesktopColors.TextPrimary else DesktopColors.TextMuted,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DesktopSearchDialog(
    guilds: Map<String, GuildSnapshot>,
    guildOrder: List<String>,
    botId: String?,
    activeMessages: List<DiscordMessage>,
    onDismiss: () -> Unit,
    onJumpToChannel: (String, String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .width(560.dp)
                .heightIn(max = 520.dp)
                .desktopLiquidGlass(RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = DesktopColors.TextMuted)
                Spacer(Modifier.width(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search channels & messages...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = DesktopColors.TextMuted)
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                guildOrder.forEach { gid ->
                    val snap = guilds[gid] ?: return@forEach
                    val matching = snap.channels.filter {
                        it.type != ChannelType.GUILD_CATEGORY &&
                            DiscordPermissions.canViewChannel(botId, snap, it) &&
                            (q.isEmpty() || it.displayName.lowercase().contains(q))
                    }.take(10)
                    items(matching, key = { "ds_${it.id}" }) { ch ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(DesktopColors.Sidebar)
                                .clickable { onJumpToChannel(gid, ch.id) }
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("#${ch.displayName}", color = DesktopColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text(snap.guild.name, color = DesktopColors.TextMuted, fontSize = 12.sp)
                        }
                    }
                }
                if (q.isNotEmpty()) {
                    val msgs = activeMessages.filter { it.content.lowercase().contains(q) }.take(15)
                    items(msgs, key = { "dm_${it.id}" }) { m ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(DesktopColors.Sidebar)
                                .padding(10.dp),
                        ) {
                            Text(m.author.displayName, color = DesktopColors.BlurpleText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(m.content, color = DesktopColors.TextSecondary, fontSize = 13.sp, maxLines = 2)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopSettingsDialog(
    botTag: String,
    latencyMs: Long?,
    onDismiss: () -> Unit,
    onOpenReportBug: () -> Unit,
    onLogout: () -> Unit,
) {
    var search by remember { mutableStateOf("") }
    val q = search.trim().lowercase()
    val rt = Runtime.getRuntime()
    val usedMb = ((rt.totalMemory() - rt.freeMemory()) / (1024 * 1024)).coerceAtLeast(1)
    val maxMb = (rt.maxMemory() / (1024 * 1024)).coerceAtLeast(1)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .width(460.dp)
                .desktopLiquidGlass(RoundedCornerShape(18.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Settings", color = DesktopColors.TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = DesktopColors.TextMuted) }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search settings (e.g. report bug, ram)...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            if (q.isEmpty() || "report bug".contains(q) || "bug".contains(q) || "feedback".contains(q)) {
                Button(
                    onClick = onOpenReportBug,
                    colors = ButtonDefaults.buttonColors(containerColor = DesktopColors.Blurple),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.BugReport, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Report Bug", fontWeight = FontWeight.SemiBold)
                }
            }

            if (q.isEmpty() || "ram".contains(q) || "memory".contains(q) || "info".contains(q)) {
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(DesktopColors.Sidebar).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.Memory, contentDescription = null, tint = DesktopColors.TextMuted)
                    Column {
                        Text("Bot: $botTag • Ping: ${latencyMs ?: 0}ms", color = DesktopColors.TextPrimary, fontSize = 13.5.sp)
                        Text("Low-RAM Mode: ${usedMb}MB / ${maxMb}MB (${System.getProperty("os.name")})", color = DesktopColors.TextMuted, fontSize = 12.sp)
                    }
                }
            }

            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = DesktopColors.RedBright),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Log Out", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DesktopReportBugDialog(
    botTag: String?,
    latencyMs: Long?,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val attachments = remember { mutableStateListOf<File>() }
    var isSending by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .width(500.dp)
                .desktopLiquidGlass(RoundedCornerShape(18.dp))
                .padding(18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.BugReport, contentDescription = null, tint = DesktopColors.BlurpleText)
                Spacer(Modifier.width(8.dp))
                Text("Report Bug", color = DesktopColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = DesktopColors.TextMuted) }
            }

            Text("Sent directly to the developer — no email app needed.", color = DesktopColors.TextMuted, fontSize = 12.5.sp)

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Bug Summary") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Detailed Description") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Attachments (${attachments.size})", color = DesktopColors.TextSecondary, fontSize = 13.sp)
                Button(
                    onClick = {
                        val chooser = JFileChooser()
                        chooser.isMultiSelectionEnabled = true
                        if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                            attachments.addAll(chooser.selectedFiles)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DesktopColors.Input),
                ) {
                    Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Attachment")
                }
            }

            attachments.forEach { file ->
                Text("• ${file.name} (${file.length() / 1024} KB)", color = DesktopColors.TextMuted, fontSize = 12.sp)
            }

            notice?.let {
                Text(
                    text = it,
                    color = if (isError) DesktopColors.RedBright else DesktopColors.Green,
                    fontSize = 12.5.sp,
                )
            }

            Button(
                onClick = {
                    if (isSending) return@Button
                    isSending = true
                    notice = null
                    val diag = buildString {
                        appendLine("OS: ${System.getProperty("os.name")} ${System.getProperty("os.version")}")
                        if (botTag != null) appendLine("Bot: $botTag")
                        if (latencyMs != null) appendLine("Ping: ${latencyMs}ms")
                    }
                    scope.launch {
                        val parts = attachments.mapNotNull { file ->
                            runCatching {
                                io.hirotaka.discordbotclient.data.BugAttachmentPart(
                                    filename = file.name,
                                    mimeType = "application/octet-stream",
                                    bytes = file.readBytes(),
                                )
                            }.getOrNull()
                        }
                        val res = io.hirotaka.discordbotclient.data.BugReportSender.sendDirect(
                            title = title,
                            description = description,
                            diagnostics = diag,
                            attachments = parts,
                        )
                        isSending = false
                        res.onSuccess {
                            isError = false
                            notice = "Bug report sent directly to the developer! Thank you."
                            title = ""
                            description = ""
                            attachments.clear()
                        }.onFailure { err ->
                            isError = true
                            notice = err.message ?: "Failed to send bug report."
                        }
                    }
                },
                enabled = !isSending && (description.isNotBlank() || title.isNotBlank()),
                colors = ButtonDefaults.buttonColors(containerColor = DesktopColors.Blurple),
                modifier = Modifier.fillMaxWidth().height(44.dp),
            ) {
                Text(if (isSending) "Sending..." else "Report Bug", fontWeight = FontWeight.Bold)
            }
        }
    }
}

package io.hirotaka.discordbotclient.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import io.hirotaka.discordbotclient.BuildConfig
import io.hirotaka.discordbotclient.data.ActivityTypeOptions
import io.hirotaka.discordbotclient.data.BotStatusOptions
import io.hirotaka.discordbotclient.data.DiscordEmbed
import io.hirotaka.discordbotclient.data.DiscordEmbedFooter
import io.hirotaka.discordbotclient.data.DiscordEmoji
import io.hirotaka.discordbotclient.data.DiscordGuildMember
import io.hirotaka.discordbotclient.data.DiscordMessage
import io.hirotaka.discordbotclient.data.DiscordPresence
import io.hirotaka.discordbotclient.data.DiscordUser
import io.hirotaka.discordbotclient.data.GatewayConnectionState
import io.hirotaka.discordbotclient.data.GuildSnapshot
import io.hirotaka.discordbotclient.data.SavedBotAccount
import io.hirotaka.discordbotclient.data.formatActivitySummary
import io.hirotaka.discordbotclient.ui.components.AppBotBadge
import io.hirotaka.discordbotclient.ui.components.DiscordMessageRow
import io.hirotaka.discordbotclient.ui.components.DiscordWanderingCubes
import io.hirotaka.discordbotclient.ui.components.StatusBadgeCanvas
import io.hirotaka.discordbotclient.ui.components.StatusDot
import io.hirotaka.discordbotclient.ui.components.UserAvatar
import io.hirotaka.discordbotclient.ui.components.liquidGlassSurface
import io.hirotaka.discordbotclient.ui.theme.DiscordColors

private val quickReactionEmojis = listOf("😭", "😮", "🔥", "🌟", "✅", "💀", "😊")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageActionsSheet(
    message: DiscordMessage,
    isOwnMessage: Boolean,
    onDismiss: () -> Unit,
    onReply: () -> Unit,
    onReact: (DiscordEmoji) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DiscordColors.BackgroundSidebar,
        contentColor = DiscordColors.TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
        ) {
            // Quick reaction bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                quickReactionEmojis.forEach { emoji ->
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(DiscordColors.BackgroundInput)
                            .clickable {
                                onReact(DiscordEmoji(name = emoji))
                                onDismiss()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = emoji, fontSize = 21.sp)
                    }
                }
            }

            ActionRow(icon = Icons.AutoMirrored.Rounded.Reply, label = "Reply") {
                onReply()
                onDismiss()
            }
            ActionRow(icon = Icons.Rounded.ContentCopy, label = "Copy Text") {
                clipboard.setText(AnnotatedString(message.content))
                onDismiss()
            }
            ActionRow(icon = Icons.Rounded.Tag, label = "Copy Message ID") {
                clipboard.setText(AnnotatedString(message.id))
                onDismiss()
            }
            if (isOwnMessage) {
                ActionRow(icon = Icons.Rounded.Edit, label = "Edit Message") {
                    onEdit()
                    onDismiss()
                }
            }
            ActionRow(
                icon = Icons.Rounded.Delete,
                label = "Delete Message",
                tint = DiscordColors.RedBright,
            ) {
                onDelete()
                onDismiss()
            }
        }
    }
}

@Composable
private fun ActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color = DiscordColors.TextPrimary,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
        Text(text = label, color = tint, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun BotSettingsSheet(
    botUser: DiscordUser,
    connectionState: GatewayConnectionState,
    latencyMs: Long?,
    currentStatus: String,
    currentActivityType: Int,
    currentActivityText: String,
    usePrivilegedIntents: Boolean,
    savedBots: List<SavedBotAccount>,
    onDismiss: () -> Unit,
    onApplyPresence: (String, Int, String) -> Unit,
    onTogglePrivilegedIntents: (Boolean) -> Unit,
    onReconnect: () -> Unit,
    onSwitchBot: (SavedBotAccount) -> Unit,
    onLogout: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var selectedStatus by remember(currentStatus) { mutableStateOf(currentStatus) }
    var selectedActivityType by remember(currentActivityType) { mutableIntStateOf(currentActivityType) }
    var activityText by remember(currentActivityText) { mutableStateOf(currentActivityText) }
    var copiedId by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showReportBug by remember { mutableStateOf(false) }
    val sq = searchQuery.trim().lowercase()

    val runtime = Runtime.getRuntime()
    val usedRamMb = ((runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)).coerceAtLeast(1)
    val maxRamMb = (runtime.maxMemory() / (1024 * 1024)).coerceAtLeast(1)

    val bannerColor = botUser.accentColor?.let { Color(0xFF000000L or it.toLong()) }
        ?: DiscordColors.Blurple

    val connLabel = when (connectionState) {
        GatewayConnectionState.CONNECTED ->
            if (latencyMs != null) "Connected • ${latencyMs}ms" else "Connected"
        GatewayConnectionState.CONNECTING -> "Connecting..."
        GatewayConnectionState.RECONNECTING -> "Reconnecting..."
        GatewayConnectionState.DISCONNECTED -> "Disconnected"
    }
    val connColor = when (connectionState) {
        GatewayConnectionState.CONNECTED -> DiscordColors.Green
        GatewayConnectionState.CONNECTING, GatewayConnectionState.RECONNECTING -> DiscordColors.Yellow
        GatewayConnectionState.DISCONNECTED -> DiscordColors.RedBright
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DiscordColors.BackgroundRail)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Discord Android Settings Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(DiscordColors.BackgroundRail)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = DiscordColors.TextPrimary,
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Settings",
                    color = DiscordColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
            }

            // Liquid Glass Search Settings Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .liquidGlassSurface(shape = RoundedCornerShape(22.dp), baseTint = Color(0xCC23252C))
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = DiscordColors.TextMuted, modifier = Modifier.size(18.dp))
                androidx.compose.foundation.text.BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(color = DiscordColors.TextPrimary, fontSize = 14.sp),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(DiscordColors.Blurple),
                    decorationBox = { inner ->
                        Box(modifier = Modifier.padding(vertical = 8.dp)) {
                            if (searchQuery.isEmpty()) {
                                Text("Search settings (e.g. report bug, status, ram)...", color = DiscordColors.TextMuted, fontSize = 13.5.sp)
                            }
                            inner()
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = DiscordColors.TextMuted, modifier = Modifier.size(15.dp))
                    }
                }
            }
            HorizontalDivider(color = DiscordColors.Divider.copy(alpha = 0.65f))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Bot Profile Banner Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DiscordColors.BackgroundSettingsGroup),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .background(bannerColor),
                    ) {
                        val bUrl = botUser.bannerUrl(512)
                        if (!bUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = bUrl,
                                contentDescription = "Bot banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            UserAvatar(
                                imageUrl = botUser.avatarUrl(256),
                                fallbackInitials = botUser.username.take(2),
                                size = 76.dp,
                                status = selectedStatus,
                                statusCutoutColor = DiscordColors.BackgroundSettingsGroup,
                                borderWidth = 4.dp,
                                borderColor = DiscordColors.BackgroundSettingsGroup,
                                modifier = Modifier.offset(y = (-34).dp),
                            )
                            Row(
                                modifier = Modifier
                                    .offset(y = (-8).dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(DiscordColors.BackgroundRail)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(connColor),
                                )
                                Text(
                                    text = connLabel,
                                    color = DiscordColors.TextPrimary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }

                        Column(modifier = Modifier.offset(y = (-22).dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = botUser.displayName,
                                    color = DiscordColors.TextPrimary,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                AppBotBadge(isVerified = botUser.isVerifiedBot)
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = botUser.tag,
                                color = DiscordColors.TextSecondary,
                                fontSize = 13.5.sp,
                            )
                        }
                    }
                }

                // SET STATUS Section
                SettingsSection("SET STATUS") {
                    BotStatusOptions.all.forEachIndexed { index, st ->
                        val isSelected = selectedStatus == st
                        val desc = when (st) {
                            BotStatusOptions.ONLINE -> "Visible as active and ready"
                            BotStatusOptions.IDLE -> "Shows golden crescent moon"
                            BotStatusOptions.DND -> "Shows red do not disturb badge"
                            else -> "Appear offline to other members"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedStatus = st }
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusBadgeCanvas(
                                status = st,
                                cutoutColor = DiscordColors.BackgroundSettingsGroup,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = BotStatusOptions.label(st),
                                    color = DiscordColors.TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                )
                                Text(
                                    text = desc,
                                    color = DiscordColors.TextMuted,
                                    fontSize = 12.sp,
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = DiscordColors.BlurpleText,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        if (index < BotStatusOptions.all.lastIndex) {
                            HorizontalDivider(
                                color = DiscordColors.Divider.copy(alpha = 0.5f),
                                modifier = Modifier.padding(start = 46.dp),
                            )
                        }
                    }
                }

                // ACTIVITY & PRESENCE Section
                SettingsSection("CUSTOM ACTIVITY") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ActivityTypeOptions.all.take(4).forEach { (typeId, label) ->
                                val isSelected = selectedActivityType == typeId
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) DiscordColors.Blurple else DiscordColors.BackgroundInput)
                                        .clickable { selectedActivityType = typeId }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = label.substringBefore(" "),
                                        color = if (isSelected) Color.White else DiscordColors.TextSecondary,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = activityText,
                            onValueChange = { activityText = it },
                            placeholder = {
                                Text(
                                    text = "e.g. /help | Managing servers",
                                    color = DiscordColors.TextMuted,
                                    fontSize = 13.5.sp,
                                )
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = DiscordColors.BackgroundRail,
                                unfocusedContainerColor = DiscordColors.BackgroundRail,
                                focusedBorderColor = DiscordColors.Blurple,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = DiscordColors.TextPrimary,
                                unfocusedTextColor = DiscordColors.TextPrimary,
                                cursorColor = DiscordColors.Blurple,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Button(
                            onClick = {
                                onApplyPresence(selectedStatus, selectedActivityType, activityText)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DiscordColors.Blurple),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                        ) {
                            Text("Save Presence", fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
                        }
                    }
                }

                // APP & GATEWAY Section
                SettingsSection("APP & GATEWAY") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = DiscordColors.TextSecondary,
                            modifier = Modifier.size(21.dp),
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Privileged Intents",
                                color = DiscordColors.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = "Message Content & Server Members",
                                color = DiscordColors.TextMuted,
                                fontSize = 12.sp,
                            )
                        }
                        Switch(
                            checked = usePrivilegedIntents,
                            onCheckedChange = onTogglePrivilegedIntents,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = DiscordColors.Blurple,
                                uncheckedThumbColor = DiscordColors.TextMuted,
                                uncheckedTrackColor = DiscordColors.BackgroundRail,
                            ),
                        )
                    }

                    HorizontalDivider(
                        color = DiscordColors.Divider.copy(alpha = 0.5f),
                        modifier = Modifier.padding(start = 51.dp),
                    )

                    SettingsNavRow(
                        icon = Icons.Rounded.Refresh,
                        label = "Reconnect Gateway",
                        value = if (latencyMs != null) "${latencyMs}ms" else null,
                        onClick = {
                            onReconnect()
                            onDismiss()
                        },
                    )

                    HorizontalDivider(
                        color = DiscordColors.Divider.copy(alpha = 0.5f),
                        modifier = Modifier.padding(start = 51.dp),
                    )

                    SettingsNavRow(
                        icon = Icons.Rounded.ContentCopy,
                        label = if (copiedId) "Bot ID Copied!" else "Copy Bot User ID",
                        value = botUser.id.takeLast(6),
                        onClick = {
                            clipboard.setText(AnnotatedString(botUser.id))
                            copiedId = true
                        },
                    )
                }

                // SWITCH BOT Section
                val others = savedBots.filterNot { it.id == botUser.id }
                if (others.isNotEmpty()) {
                    SettingsSection("SWITCH ACCOUNT") {
                        others.forEachIndexed { idx, other ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSwitchBot(other)
                                        onDismiss()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                UserAvatar(
                                    imageUrl = other.avatarUrl,
                                    fallbackInitials = other.username.take(2),
                                    size = 36.dp,
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = other.username,
                                    color = DiscordColors.TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f),
                                )
                                AppBotBadge()
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = DiscordColors.TextMuted,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            if (idx < others.lastIndex) {
                                HorizontalDivider(
                                    color = DiscordColors.Divider.copy(alpha = 0.5f),
                                    modifier = Modifier.padding(start = 64.dp),
                                )
                            }
                        }
                    }
                }

                // SUPPORT & REPORT BUG Section
                if (sq.isEmpty() || "report bug".contains(sq) || "bug".contains(sq) || "email".contains(sq) || "feedback".contains(sq) || "support".contains(sq)) {
                    SettingsSection("SUPPORT") {
                        SettingsNavRow(
                            icon = Icons.Rounded.BugReport,
                            label = "Report Bug",
                            value = "Email Support",
                            onClick = { showReportBug = true },
                        )
                    }
                }

                // APP INFO Section
                if (sq.isEmpty() || "version".contains(sq) || "api".contains(sq) || "ram".contains(sq) || "memory".contains(sq) || "info".contains(sq)) {
                    SettingsSection("APP INFO") {
                        SettingsNavRow(
                            icon = Icons.Rounded.Info,
                            label = "Version",
                            value = BuildConfig.VERSION_NAME,
                            showChevron = false,
                            onClick = {},
                        )
                        HorizontalDivider(
                            color = DiscordColors.Divider.copy(alpha = 0.5f),
                            modifier = Modifier.padding(start = 51.dp),
                        )
                        SettingsNavRow(
                            icon = Icons.Rounded.Memory,
                            label = "Memory (Low-RAM Mode)",
                            value = "${usedRamMb}MB / ${maxRamMb}MB",
                            showChevron = false,
                            onClick = {},
                        )
                        HorizontalDivider(
                            color = DiscordColors.Divider.copy(alpha = 0.5f),
                            modifier = Modifier.padding(start = 51.dp),
                        )
                        SettingsNavRow(
                            icon = Icons.Rounded.Wifi,
                            label = "Discord API",
                            value = "v10 / Gateway",
                            showChevron = false,
                            onClick = {},
                        )
                    }
                }

                // Log Out Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DiscordColors.BackgroundSettingsGroup)
                        .clickable {
                            onLogout()
                            onDismiss()
                        }
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Log Out",
                        tint = DiscordColors.RedBright,
                        modifier = Modifier.size(21.dp),
                    )
                    Text(
                        text = "Log Out",
                        color = DiscordColors.RedBright,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Spacer(Modifier.height(10.dp))
            }
        }
    }

    if (showReportBug) {
        ReportBugDialog(
            botTag = botUser.tag,
            latencyMs = latencyMs,
            onDismiss = { showReportBug = false },
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = DiscordColors.TextMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp,
            modifier = Modifier.padding(start = 8.dp, bottom = 7.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DiscordColors.BackgroundSettingsGroup),
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsNavRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String? = null,
    showChevron: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = showChevron) { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DiscordColors.TextSecondary,
            modifier = Modifier.size(21.dp),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            color = DiscordColors.TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        if (!value.isNullOrBlank()) {
            Text(
                text = value,
                color = DiscordColors.TextMuted,
                fontSize = 13.5.sp,
                modifier = Modifier.padding(end = if (showChevron) 4.dp else 0.dp),
            )
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = DiscordColors.TextMuted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun EmbedBuilderDialog(
    channelName: String,
    onDismiss: () -> Unit,
    onSend: (String?, DiscordEmbed, (Boolean, String?) -> Unit) -> Unit,
) {
    val presetColors = listOf(
        0x5865F2 to "Blurple",
        0x23A55A to "Green",
        0xF0B232 to "Gold",
        0xF23F43 to "Red",
        0xEB459E to "Pink",
        0x00A8FC to "Cyan",
    )
    var messageText by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var footer by remember { mutableStateOf("") }
    var selectedColor by remember { mutableIntStateOf(presetColors.first().first) }
    var error by remember { mutableStateOf<String?>(null) }
    var sending by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(DiscordColors.BackgroundSidebar)
                .border(1.dp, DiscordColors.Divider, RoundedCornerShape(14.dp))
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
        ) {
            Text(
                text = "Send Embed to #$channelName",
                color = DiscordColors.TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(12.dp))

            // Color picker strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                presetColors.forEach { (hex, _) ->
                    val isSel = selectedColor == hex
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF000000L or hex.toLong()))
                            .border(
                                width = if (isSel) 2.5.dp else 0.dp,
                                color = if (isSel) Color.White else Color.Transparent,
                                shape = CircleShape,
                            )
                            .clickable { selectedColor = hex },
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            EmbedField("Embed Title", title, { title = it })
            Spacer(Modifier.height(8.dp))
            EmbedField("Embed Description", description, { description = it }, maxLines = 5, singleLine = false)
            Spacer(Modifier.height(8.dp))
            EmbedField("Footer (optional)", footer, { footer = it })
            Spacer(Modifier.height(8.dp))
            EmbedField("Message content above embed (optional)", messageText, { messageText = it })

            if (error != null) {
                Text(
                    text = error.orEmpty(),
                    color = DiscordColors.RedBright,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = DiscordColors.TextSecondary)
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    enabled = !sending && (title.isNotBlank() || description.isNotBlank()),
                    onClick = {
                        sending = true
                        error = null
                        val embed = DiscordEmbed(
                            title = title.trim().takeIf { it.isNotEmpty() },
                            description = description.trim().takeIf { it.isNotEmpty() },
                            color = selectedColor,
                            footer = footer.trim().takeIf { it.isNotEmpty() }?.let { DiscordEmbedFooter(it) },
                        )
                        onSend(messageText.trim().takeIf { it.isNotEmpty() }, embed) { ok, err ->
                            sending = false
                            if (ok) onDismiss() else error = err ?: "Failed to send embed."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DiscordColors.Blurple),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(if (sending) "Sending..." else "Send Embed")
                }
            }
        }
    }
}

@Composable
private fun EmbedField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    singleLine: Boolean = true,
    maxLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, color = DiscordColors.TextMuted, fontSize = 12.sp) },
        singleLine = singleLine,
        maxLines = maxLines,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = DiscordColors.BackgroundRail,
            unfocusedContainerColor = DiscordColors.BackgroundRail,
            focusedBorderColor = DiscordColors.Blurple,
            unfocusedBorderColor = Color.Transparent,
            focusedTextColor = DiscordColors.TextPrimary,
            unfocusedTextColor = DiscordColors.TextPrimary,
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
fun NewDmDialog(
    onDismiss: () -> Unit,
    onOpenDm: (String, (Boolean, String?) -> Unit) -> Unit,
) {
    var userId by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(DiscordColors.BackgroundSidebar)
                .border(1.dp, DiscordColors.Divider, RoundedCornerShape(14.dp))
                .padding(18.dp),
        ) {
            Text(
                text = "Start a Direct Message",
                color = DiscordColors.TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Enter a Discord User ID (snowflake) to open a DM channel with your bot.",
                color = DiscordColors.TextSecondary,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = userId,
                onValueChange = {
                    userId = it.filter { ch -> ch.isDigit() }
                    error = null
                },
                placeholder = { Text("e.g. 123456789012345678", color = DiscordColors.TextMuted) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DiscordColors.BackgroundRail,
                    unfocusedContainerColor = DiscordColors.BackgroundRail,
                    focusedBorderColor = DiscordColors.Blurple,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = DiscordColors.TextPrimary,
                    unfocusedTextColor = DiscordColors.TextPrimary,
                ),
                textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            if (error != null) {
                Text(
                    text = error.orEmpty(),
                    color = DiscordColors.RedBright,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = DiscordColors.TextSecondary)
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    enabled = !loading && userId.isNotBlank(),
                    onClick = {
                        loading = true
                        onOpenDm(userId) { ok, err ->
                            loading = false
                            if (ok) onDismiss() else error = err
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DiscordColors.Blurple),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(if (loading) "Opening..." else "Open DM")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinnedMessagesSheet(
    pins: List<DiscordMessage>,
    isLoading: Boolean,
    guild: GuildSnapshot?,
    onDismiss: () -> Unit,
    onImageClick: (String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DiscordColors.BackgroundChat,
        contentColor = DiscordColors.TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 240.dp, max = 560.dp)
                .padding(bottom = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.PushPin, contentDescription = null, tint = DiscordColors.TextPrimary, modifier = Modifier.size(20.dp))
                Text("Pinned Messages", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(color = DiscordColors.Divider)

            when {
                isLoading -> {
                    Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = DiscordColors.Blurple)
                    }
                }
                pins.isEmpty() -> {
                    Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                        Text("No pinned messages in this channel.", color = DiscordColors.TextMuted, fontSize = 14.sp)
                    }
                }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(pins, key = { it.id }) { msg ->
                            DiscordMessageRow(
                                message = msg,
                                guild = guild,
                                isGrouped = false,
                                isMentionedMe = false,
                                onLongPress = {},
                                onReactionClick = { _, _ -> },
                                onImageClick = onImageClick,
                                onAuthorClick = {},
                            )
                            HorizontalDivider(color = DiscordColors.Divider.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberListSheet(
    guild: GuildSnapshot,
    membersUnavailable: Boolean,
    onDismiss: () -> Unit,
    onStartDm: (DiscordUser) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val members = remember(guild.members, guild.presences, guild.roles) {
        guild.members.values
            .filter { it.user != null }
            .sortedWith(
                compareByDescending<DiscordGuildMember> { m ->
                    val st = guild.presences[m.user!!.id]?.status
                    when (st) {
                        "online" -> 3
                        "idle" -> 2
                        "dnd" -> 1
                        else -> 0
                    }
                }.thenBy { it.effectiveName.lowercase() }
            )
    }

    // Group by hoisted roles (highest position first), then Online, then Offline
    val groupedMembers = remember(members, guild.roles, guild.presences) {
        val groups = mutableListOf<Pair<String, List<DiscordGuildMember>>>()
        val assigned = mutableSetOf<String>()

        val hoistedRoles = guild.roles.filter { it.hoist }.sortedByDescending { it.position }
        for (role in hoistedRoles) {
            val roleMembers = members.filter { m ->
                val uid = m.user!!.id
                if (uid in assigned) return@filter false
                val st = guild.presences[uid]?.status
                val isOnline = st == "online" || st == "idle" || st == "dnd"
                // Show online members (or all members if presences aren't available) in hoisted role groups
                val hasPresences = guild.presences.isNotEmpty()
                (if (hasPresences) isOnline else true) && role.id in m.roles
            }
            if (roleMembers.isNotEmpty()) {
                groups += "${role.name} — ${roleMembers.size}" to roleMembers
                roleMembers.forEach { assigned += it.user!!.id }
            }
        }

        val remaining = members.filter { it.user!!.id !in assigned }
        val onlineRemaining = remaining.filter {
            val st = guild.presences[it.user!!.id]?.status
            st == "online" || st == "idle" || st == "dnd"
        }
        val offlineRemaining = remaining.filterNot { it in onlineRemaining }

        if (onlineRemaining.isNotEmpty()) {
            groups += "Online — ${onlineRemaining.size}" to onlineRemaining
        }
        if (offlineRemaining.isNotEmpty()) {
            val label = if (onlineRemaining.isEmpty() && groups.isEmpty()) "Members — ${offlineRemaining.size}"
            else "Offline — ${offlineRemaining.size}"
            groups += label to offlineRemaining
        }
        groups
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DiscordColors.BackgroundProfile,
        contentColor = DiscordColors.TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 280.dp, max = 600.dp)
                .padding(bottom = 20.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${guild.guild.name} — Members",
                        color = DiscordColors.TextPrimary,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    val onlineCount = members.count {
                        val st = guild.presences[it.user!!.id]?.status
                        st == "online" || st == "idle" || st == "dnd"
                    }
                    Text(
                        text = if (onlineCount > 0) "$onlineCount Online • ${members.size} Loaded" else "${members.size} Members",
                        color = DiscordColors.TextMuted,
                        fontSize = 11.5.sp,
                    )
                }
            }
            if (membersUnavailable) {
                Text(
                    text = "Server Members Intent is disabled — showing recently active authors.",
                    color = DiscordColors.Yellow,
                    fontSize = 11.5.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
            HorizontalDivider(color = DiscordColors.Divider.copy(alpha = 0.6f), modifier = Modifier.padding(top = 6.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                groupedMembers.forEach { (header, groupList) ->
                    item(key = "hdr_$header") {
                        MemberGroupHeader(header)
                    }
                    item(key = "card_$header") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(DiscordColors.BackgroundSettingsGroup),
                        ) {
                            groupList.forEachIndexed { idx, member ->
                                MemberRow(
                                    member = member,
                                    guild = guild,
                                    presence = guild.presences[member.user!!.id],
                                    onClick = {
                                        onStartDm(member.user)
                                        onDismiss()
                                    },
                                )
                                if (idx < groupList.lastIndex) {
                                    HorizontalDivider(
                                        color = DiscordColors.Divider.copy(alpha = 0.45f),
                                        modifier = Modifier.padding(start = 62.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(10.dp)) }
            }
        }
    }
}

@Composable
private fun MemberGroupHeader(title: String) {
    Text(
        text = title,
        color = DiscordColors.TextMuted,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 0.dp),
    )
}

@Composable
private fun MemberRow(
    member: DiscordGuildMember,
    guild: GuildSnapshot,
    presence: DiscordPresence?,
    onClick: () -> Unit,
) {
    val user = member.user ?: return
    val colorInt = guild.memberColor(user.id)
    val nameColor = colorInt?.let { Color(0xFF000000L or it.toLong()) } ?: DiscordColors.TextPrimary
    val activity = formatActivitySummary(presence)
    val status = presence?.status ?: "offline"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
    ) {
        // Subtle banner/accent gradient on the right side like Discord mobile profile cards
        val bannerUrl = user.bannerUrl(256)
        if (!bannerUrl.isNullOrBlank()) {
            AsyncImage(
                model = bannerUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.22f,
                modifier = Modifier
                    .matchParentSize(),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UserAvatar(
                imageUrl = user.avatarUrl(96),
                fallbackInitials = member.effectiveName.take(2),
                size = 38.dp,
                status = status,
                statusCutoutColor = DiscordColors.BackgroundSettingsGroup,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = member.effectiveName,
                        color = nameColor,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                    if (user.bot) AppBotBadge(isVerified = user.isVerifiedBot)
                }
                if (!activity.isNullOrBlank()) {
                    Text(
                        text = activity,
                        color = DiscordColors.TextMuted,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Message,
                contentDescription = "Send DM",
                tint = DiscordColors.TextMuted,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
fun UserProfileDialog(
    user: DiscordUser,
    guild: GuildSnapshot?,
    presence: DiscordPresence?,
    isMe: Boolean,
    onDismiss: () -> Unit,
    onSendDm: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val member = guild?.members?.get(user.id)
    val displayName = member?.effectiveName ?: user.displayName
    val roleColorInt = guild?.memberColor(user.id)
    val bannerColor = user.accentColor?.let { Color(0xFF000000L or it.toLong()) }
        ?: roleColorInt?.let { Color(0xFF000000L or it.toLong()) }
        ?: DiscordColors.Blurple
    val activity = formatActivitySummary(presence)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(DiscordColors.BackgroundProfile),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .background(bannerColor),
            ) {
                val bUrl = user.bannerUrl(512)
                if (!bUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = bUrl,
                        contentDescription = "Profile banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    UserAvatar(
                        imageUrl = user.avatarUrl(256),
                        fallbackInitials = displayName.take(2),
                        size = 78.dp,
                        status = presence?.status ?: "offline",
                        statusCutoutColor = DiscordColors.BackgroundProfile,
                        borderWidth = 5.dp,
                        borderColor = DiscordColors.BackgroundProfile,
                        modifier = Modifier.offset(y = (-36).dp),
                    )
                    IconButton(
                        onClick = { clipboard.setText(AnnotatedString(user.id)) },
                        modifier = Modifier.offset(y = (-6).dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy User ID",
                            tint = DiscordColors.TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-24).dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DiscordColors.BackgroundRail)
                        .padding(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = displayName,
                            color = DiscordColors.TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        if (user.bot) AppBotBadge(isVerified = user.isVerifiedBot)
                    }
                    Text(
                        text = user.tag,
                        color = DiscordColors.TextSecondary,
                        fontSize = 13.5.sp,
                    )
                    if (!activity.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = DiscordColors.Divider.copy(alpha = 0.5f))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = activity,
                            color = DiscordColors.TextMessage,
                            fontSize = 13.sp,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = DiscordColors.Divider.copy(alpha = 0.5f))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "USER ID",
                        color = DiscordColors.TextMuted,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp,
                    )
                    Text(
                        text = user.id,
                        color = DiscordColors.TextSecondary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    if (!isMe && !user.bot) {
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                onSendDm()
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DiscordColors.Blurple),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Message, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Send Direct Message", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FullscreenImageDialog(
    imageUrl: String,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .clickable { onDismiss() },
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Full image preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 36.dp, end = 16.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f)),
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
            }
        }
    }
}

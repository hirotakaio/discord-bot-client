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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Tag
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
import io.hirotaka.discordbotclient.ui.components.StatusDot
import io.hirotaka.discordbotclient.ui.components.UserAvatar
import io.hirotaka.discordbotclient.ui.theme.DiscordColors

private val quickReactionEmojis = listOf("👍", "❤️", "😂", "🔥", "✅", "👀")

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

            ActionRow(icon = Icons.Rounded.Reply, label = "Reply") {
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

@OptIn(ExperimentalMaterial3Api::class)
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
        ) {
            // Bot Profile Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DiscordColors.BackgroundElevated)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UserAvatar(
                    imageUrl = botUser.avatarUrl(128),
                    fallbackInitials = botUser.username.take(2),
                    size = 54.dp,
                    status = selectedStatus,
                    statusCutoutColor = DiscordColors.BackgroundElevated,
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = botUser.displayName,
                            color = DiscordColors.TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        AppBotBadge(isVerified = botUser.isVerifiedBot)
                    }
                    Text(
                        text = botUser.tag,
                        color = DiscordColors.TextSecondary,
                        fontSize = 13.sp,
                    )
                    Spacer(Modifier.height(3.dp))
                    val connLabel = when (connectionState) {
                        GatewayConnectionState.CONNECTED ->
                            if (latencyMs != null) "Gateway Connected • ${latencyMs}ms" else "Gateway Connected"
                        GatewayConnectionState.CONNECTING -> "Gateway Connecting..."
                        GatewayConnectionState.RECONNECTING -> "Gateway Reconnecting..."
                        GatewayConnectionState.DISCONNECTED -> "Gateway Disconnected"
                    }
                    Text(
                        text = connLabel,
                        color = if (connectionState == GatewayConnectionState.CONNECTED) DiscordColors.Green else DiscordColors.Yellow,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                IconButton(onClick = { clipboard.setText(AnnotatedString(botUser.id)) }) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy Bot ID",
                        tint = DiscordColors.TextSecondary,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "BOT STATUS",
                color = DiscordColors.TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BotStatusOptions.all.forEach { st ->
                    val isSelected = selectedStatus == st
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) DiscordColors.BlurpleSoft else DiscordColors.BackgroundInput)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) DiscordColors.Blurple else Color.Transparent,
                                shape = RoundedCornerShape(8.dp),
                            )
                            .clickable { selectedStatus = st }
                            .padding(vertical = 9.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        StatusDot(status = st, size = 8.dp)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = when (st) {
                                BotStatusOptions.DND -> "DND"
                                BotStatusOptions.INVISIBLE -> "Ghost"
                                else -> BotStatusOptions.label(st)
                            },
                            color = if (isSelected) DiscordColors.TextPrimary else DiscordColors.TextSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "BOT ACTIVITY",
                color = DiscordColors.TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            )
            Spacer(Modifier.height(8.dp))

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
                            .padding(vertical = 7.dp),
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

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = activityText,
                onValueChange = { activityText = it },
                placeholder = { Text("e.g. /help | Discord Bot", color = DiscordColors.TextMuted, fontSize = 13.5.sp) },
                singleLine = true,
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

            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    onApplyPresence(selectedStatus, selectedActivityType, activityText)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = DiscordColors.Blurple),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Update Presence", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(18.dp))
            HorizontalDivider(color = DiscordColors.Divider)
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Privileged Intents",
                        color = DiscordColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Request Message Content & Server Members intents (enable in Developer Portal).",
                        color = DiscordColors.TextMuted,
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                    )
                }
                Switch(
                    checked = usePrivilegedIntents,
                    onCheckedChange = onTogglePrivilegedIntents,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = DiscordColors.Blurple,
                    ),
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        onReconnect()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DiscordColors.BackgroundInput),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reconnect", fontSize = 13.sp)
                }
                Button(
                    onClick = {
                        onLogout()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DiscordColors.Red),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Log Out", fontSize = 13.sp)
                }
            }

            val others = savedBots.filterNot { it.id == botUser.id }
            if (others.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "SWITCH BOT",
                    color = DiscordColors.TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                )
                Spacer(Modifier.height(6.dp))
                others.forEach { other ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DiscordColors.BackgroundElevated)
                            .clickable {
                                onSwitchBot(other)
                                onDismiss()
                            }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UserAvatar(
                            imageUrl = other.avatarUrl,
                            fallbackInitials = other.username.take(2),
                            size = 34.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = other.username,
                            color = DiscordColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.width(6.dp))
                        AppBotBadge()
                    }
                }
            }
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
    val onlineMembers = members.filter {
        val st = guild.presences[it.user!!.id]?.status
        st == "online" || st == "idle" || st == "dnd"
    }
    val otherMembers = members.filterNot { it in onlineMembers }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DiscordColors.BackgroundSidebar,
        contentColor = DiscordColors.TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 260.dp, max = 560.dp)
                .padding(bottom = 20.dp),
        ) {
            Text(
                text = "${guild.guild.name} — Members",
                color = DiscordColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
            if (membersUnavailable) {
                Text(
                    text = "Server Members Intent is disabled — showing recently active authors.",
                    color = DiscordColors.Yellow,
                    fontSize = 11.5.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
            HorizontalDivider(color = DiscordColors.Divider, modifier = Modifier.padding(top = 6.dp))

            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                if (onlineMembers.isNotEmpty()) {
                    item {
                        MemberGroupHeader("ONLINE — ${onlineMembers.size}")
                    }
                    items(onlineMembers, key = { "on_${it.user!!.id}" }) { member ->
                        MemberRow(
                            member = member,
                            guild = guild,
                            presence = guild.presences[member.user!!.id],
                            onClick = {
                                onStartDm(member.user)
                                onDismiss()
                            },
                        )
                    }
                }
                if (otherMembers.isNotEmpty()) {
                    item {
                        MemberGroupHeader(
                            if (onlineMembers.isEmpty()) "MEMBERS — ${otherMembers.size}"
                            else "OFFLINE — ${otherMembers.size}"
                        )
                    }
                    items(otherMembers, key = { "off_${it.user!!.id}" }) { member ->
                        MemberRow(
                            member = member,
                            guild = guild,
                            presence = guild.presences[member.user!!.id],
                            onClick = {
                                onStartDm(member.user)
                                onDismiss()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberGroupHeader(title: String) {
    Text(
        text = title,
        color = DiscordColors.TextMuted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.7.sp,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        UserAvatar(
            imageUrl = user.avatarUrl(96),
            fallbackInitials = member.effectiveName.take(2),
            size = 36.dp,
            status = presence?.status ?: "offline",
            statusCutoutColor = DiscordColors.BackgroundSidebar,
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
            imageVector = Icons.Rounded.Message,
            contentDescription = "Send DM",
            tint = DiscordColors.TextMuted,
            modifier = Modifier.size(16.dp),
        )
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

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DiscordColors.BackgroundElevated),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .background(bannerColor),
            )
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    UserAvatar(
                        imageUrl = user.avatarUrl(192),
                        fallbackInitials = displayName.take(2),
                        size = 64.dp,
                        status = presence?.status ?: "offline",
                        statusCutoutColor = DiscordColors.BackgroundElevated,
                    )
                    IconButton(onClick = { clipboard.setText(AnnotatedString(user.id)) }) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy User ID",
                            tint = DiscordColors.TextSecondary,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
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
                Text(text = user.tag, color = DiscordColors.TextSecondary, fontSize = 13.sp)
                Text(
                    text = "ID: ${user.id}",
                    color = DiscordColors.TextMuted,
                    fontSize = 11.5.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(top = 3.dp),
                )
                if (!isMe && !user.bot) {
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            onSendDm()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DiscordColors.Blurple),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Message, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Send Direct Message")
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

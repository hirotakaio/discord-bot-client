package io.hirotaka.discordbotclient.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import io.hirotaka.discordbotclient.BotUiState
import io.hirotaka.discordbotclient.BuildConfig
import io.hirotaka.discordbotclient.data.BugAttachmentPart
import io.hirotaka.discordbotclient.data.BugReportSender
import io.hirotaka.discordbotclient.data.ChannelType
import io.hirotaka.discordbotclient.data.DiscordChannel
import io.hirotaka.discordbotclient.data.DiscordEmoji
import io.hirotaka.discordbotclient.data.DiscordGuildMember
import io.hirotaka.discordbotclient.data.DiscordMessage
import io.hirotaka.discordbotclient.data.DiscordPermissions
import io.hirotaka.discordbotclient.data.DiscordTimestamp
import io.hirotaka.discordbotclient.data.DiscordUser
import io.hirotaka.discordbotclient.ui.components.AppBotBadge
import io.hirotaka.discordbotclient.ui.components.UserAvatar
import io.hirotaka.discordbotclient.ui.components.liquidGlassSurface
import io.hirotaka.discordbotclient.ui.components.smoothSpringPress
import io.hirotaka.discordbotclient.ui.theme.DiscordColors
import kotlinx.coroutines.launch

private enum class SearchFilter(val label: String) {
    ALL("All"),
    CHANNELS("Channels"),
    MESSAGES("Messages"),
    MEMBERS("Members"),
}

@Composable
fun GlobalSearchDialog(
    state: BotUiState,
    onDismiss: () -> Unit,
    onSelectGuildAndChannel: (guildId: String, channelId: String) -> Unit,
    onSelectMember: (DiscordUser) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(SearchFilter.ALL) }
    val q = query.trim().lowercase()
    val botId = state.currentUser?.id

    val matchingChannels = remember(q, state.guilds, state.guildOrder, botId) {
        val list = mutableListOf<Pair<String, Pair<String, DiscordChannel>>>()
        for (gid in state.guildOrder) {
            val snap = state.guilds[gid] ?: continue
            for (ch in snap.channels) {
                if (ch.type == ChannelType.GUILD_CATEGORY) continue
                if (!DiscordPermissions.canViewChannel(botId, snap, ch)) continue
                if (q.isEmpty() || ch.displayName.lowercase().contains(q) || snap.guild.name.lowercase().contains(q)) {
                    list += gid to (snap.guild.name to ch)
                }
            }
        }
        list.take(30)
    }

    val matchingMessages = remember(q, state.activeMessages) {
        if (q.isEmpty()) emptyList()
        else state.activeMessages.filter {
            it.content.lowercase().contains(q) || it.author.displayName.lowercase().contains(q)
        }.reversed().take(25)
    }

    val matchingMembers = remember(q, state.activeGuild) {
        val snap = state.activeGuild ?: return@remember emptyList<DiscordGuildMember>()
        snap.members.values
            .filter { m ->
                val u = m.user ?: return@filter false
                q.isEmpty() || m.effectiveName.lowercase().contains(q) || u.username.lowercase().contains(q)
            }
            .sortedBy { it.effectiveName.lowercase() }
            .take(25)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DiscordColors.BackgroundProfile)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Liquid Glass Search Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = DiscordColors.TextPrimary)
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .liquidGlassSurface(shape = RoundedCornerShape(24.dp), baseTint = Color(0xCC23252C))
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = DiscordColors.TextMuted, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                    androidx.compose.foundation.text.BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(color = DiscordColors.TextPrimary, fontSize = 15.sp),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(DiscordColors.Blurple),
                        decorationBox = { inner ->
                            Box(modifier = Modifier.padding(vertical = 8.dp)) {
                                if (query.isEmpty()) {
                                    Text("Search channels, messages, members...", color = DiscordColors.TextMuted, fontSize = 14.5.sp)
                                }
                                inner()
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = DiscordColors.TextMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Filter Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SearchFilter.entries.forEach { filter ->
                    val selected = activeFilter == filter
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) DiscordColors.Blurple else DiscordColors.BackgroundSettingsGroup)
                            .clickable { activeFilter = filter }
                            .padding(horizontal = 13.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = filter.label,
                            color = if (selected) Color.White else DiscordColors.TextSecondary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (activeFilter == SearchFilter.ALL || activeFilter == SearchFilter.CHANNELS) {
                    if (matchingChannels.isNotEmpty()) {
                        item {
                            Text(
                                text = "CHANNELS",
                                color = DiscordColors.TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                        }
                        items(matchingChannels, key = { "sc_${it.second.second.id}" }) { (gid, pair) ->
                            val (gName, ch) = pair
                            val snap = state.guilds[gid]
                            val locked = DiscordPermissions.isChannelLockedForEveryone(snap, ch)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DiscordColors.BackgroundSettingsGroup)
                                    .clickable {
                                        onSelectGuildAndChannel(gid, ch.id)
                                        onDismiss()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = if (locked) Icons.Rounded.Lock else Icons.Rounded.Tag,
                                    contentDescription = null,
                                    tint = DiscordColors.TextMuted,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ch.displayName, color = DiscordColors.TextPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(gName, color = DiscordColors.TextMuted, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                if (activeFilter == SearchFilter.ALL || activeFilter == SearchFilter.MESSAGES) {
                    if (matchingMessages.isNotEmpty()) {
                        item {
                            Text(
                                text = "MESSAGES IN CHANNEL",
                                color = DiscordColors.TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                            )
                        }
                        items(matchingMessages, key = { "sm_${it.id}" }) { msg: DiscordMessage ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DiscordColors.BackgroundSettingsGroup)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                UserAvatar(
                                    imageUrl = msg.author.avatarUrl(64),
                                    fallbackInitials = msg.author.displayName.take(2),
                                    size = 32.dp,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(msg.author.displayName, color = DiscordColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        Text(DiscordTimestamp.formatShortTime(msg.timestamp), color = DiscordColors.TextMuted, fontSize = 10.5.sp)
                                    }
                                    Text(msg.content, color = DiscordColors.TextSecondary, fontSize = 13.5.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                if (activeFilter == SearchFilter.ALL || activeFilter == SearchFilter.MEMBERS) {
                    if (matchingMembers.isNotEmpty()) {
                        item {
                            Text(
                                text = "MEMBERS",
                                color = DiscordColors.TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                            )
                        }
                        items(matchingMembers, key = { "su_${it.user?.id}" }) { member ->
                            val u = member.user ?: return@items
                            val roleColor = state.activeGuild?.memberColor(u.id)?.let { Color(0xFF000000L or it.toLong()) }
                                ?: DiscordColors.TextPrimary
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DiscordColors.BackgroundSettingsGroup)
                                    .clickable {
                                        onSelectMember(u)
                                        onDismiss()
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                UserAvatar(
                                    imageUrl = u.avatarUrl(64),
                                    fallbackInitials = member.effectiveName.take(2),
                                    size = 34.dp,
                                    status = state.activeGuild?.presences?.get(u.id)?.status,
                                    statusCutoutColor = DiscordColors.BackgroundSettingsGroup,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Text(member.effectiveName, color = roleColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                        if (u.bot) AppBotBadge(isVerified = u.isVerifiedBot)
                                    }
                                    Text(u.tag, color = DiscordColors.TextMuted, fontSize = 11.5.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportBugDialog(
    botTag: String?,
    latencyMs: Long?,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var bugTitle by remember { mutableStateOf("") }
    var detailedDescription by remember { mutableStateOf("") }
    var includeDiagnostics by remember { mutableStateOf(true) }
    var attachments by remember { mutableStateOf<List<Pair<Uri, String>>>(emptyList()) }
    var isSending by remember { mutableStateOf(false) }
    var statusNotice by remember { mutableStateOf<String?>(null) }
    var errorNotice by remember { mutableStateOf<String?>(null) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            val mapped = uris.map { uri ->
                val name = runCatching {
                    context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                        val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (c.moveToFirst() && idx >= 0) c.getString(idx) else null
                    }
                }.getOrNull() ?: uri.lastPathSegment ?: "attachment"
                uri to name
            }
            attachments = (attachments + mapped).distinctBy { it.first }
        }
    }

    val runtime = Runtime.getRuntime()
    val usedRamMb = ((runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)).coerceAtLeast(1)
    val maxRamMb = (runtime.maxMemory() / (1024 * 1024)).coerceAtLeast(1)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DiscordColors.BackgroundProfile)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(DiscordColors.BackgroundRail)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = DiscordColors.TextPrimary)
                }
                Icon(Icons.Rounded.BugReport, contentDescription = null, tint = DiscordColors.BlurpleText, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Report Bug",
                    color = DiscordColors.TextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
            }
            HorizontalDivider(color = DiscordColors.Divider.copy(alpha = 0.6f))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(14.dp), baseTint = Color(0xCC23252C))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.Email, contentDescription = null, tint = DiscordColors.BlurpleText, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Direct Bug Report", color = DiscordColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Sent directly to the developer — no email app needed.", color = DiscordColors.TextMuted, fontSize = 11.5.sp)
                    }
                }

                Text("BUG SUMMARY", color = DiscordColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
                OutlinedTextField(
                    value = bugTitle,
                    onValueChange = { bugTitle = it },
                    placeholder = { Text("Short title (e.g. Crash when opening channel)", color = DiscordColors.TextMuted, fontSize = 13.5.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DiscordColors.BackgroundSettingsGroup,
                        unfocusedContainerColor = DiscordColors.BackgroundSettingsGroup,
                        focusedBorderColor = DiscordColors.Blurple,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = DiscordColors.TextPrimary,
                        unfocusedTextColor = DiscordColors.TextPrimary,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("DETAILED DESCRIPTION", color = DiscordColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
                OutlinedTextField(
                    value = detailedDescription,
                    onValueChange = { detailedDescription = it },
                    placeholder = {
                        Text(
                            "Describe what happened, steps to reproduce, and what you expected...",
                            color = DiscordColors.TextMuted,
                            fontSize = 13.5.sp,
                        )
                    },
                    minLines = 5,
                    maxLines = 10,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DiscordColors.BackgroundSettingsGroup,
                        unfocusedContainerColor = DiscordColors.BackgroundSettingsGroup,
                        focusedBorderColor = DiscordColors.Blurple,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = DiscordColors.TextPrimary,
                        unfocusedTextColor = DiscordColors.TextPrimary,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                // Attachment Button & Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("ATTACHMENTS", color = DiscordColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(DiscordColors.BackgroundInput)
                            .smoothSpringPress(onClick = { filePicker.launch(arrayOf("*/*")) })
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.AttachFile, contentDescription = "Attachment", tint = DiscordColors.TextPrimary, modifier = Modifier.size(17.dp))
                        Text("Attachment", color = DiscordColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (attachments.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        attachments.forEach { (uri, name) ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DiscordColors.BackgroundSettingsGroup)
                                    .border(1.dp, DiscordColors.Divider, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.AttachFile, contentDescription = null, tint = DiscordColors.BlurpleText, modifier = Modifier.size(14.dp))
                                Text(name, color = DiscordColors.TextPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Remove",
                                    tint = DiscordColors.TextMuted,
                                    modifier = Modifier
                                        .size(15.dp)
                                        .clickable { attachments = attachments.filterNot { it.first == uri } },
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DiscordColors.BackgroundSettingsGroup)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Include Device Diagnostics", color = DiscordColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text("Android ${Build.VERSION.RELEASE} • App v${BuildConfig.VERSION_NAME} • RAM ${usedRamMb}/${maxRamMb}MB", color = DiscordColors.TextMuted, fontSize = 11.5.sp)
                    }
                    Switch(
                        checked = includeDiagnostics,
                        onCheckedChange = { includeDiagnostics = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = DiscordColors.Blurple,
                        ),
                    )
                }

                AnimatedVisibility(visible = errorNotice != null, enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(DiscordColors.Red.copy(alpha = 0.22f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = DiscordColors.RedBright, modifier = Modifier.size(18.dp))
                        Text(errorNotice.orEmpty(), color = Color(0xFFFFB8BA), fontSize = 12.5.sp)
                    }
                }

                AnimatedVisibility(visible = statusNotice != null, enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(DiscordColors.Green.copy(alpha = 0.2f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = DiscordColors.Green, modifier = Modifier.size(18.dp))
                        Text(statusNotice.orEmpty(), color = Color(0xFFB5F5CC), fontSize = 12.5.sp)
                    }
                }

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = {
                        if (isSending) return@Button
                        isSending = true
                        statusNotice = null
                        errorNotice = null
                        val diag = if (includeDiagnostics) {
                            buildString {
                                appendLine("App Version: ${BuildConfig.VERSION_NAME}")
                                appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
                                appendLine("OS: Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                                appendLine("Memory: ${usedRamMb}MB / ${maxRamMb}MB")
                                if (botTag != null) appendLine("Bot: $botTag")
                                if (latencyMs != null) appendLine("Gateway Ping: ${latencyMs}ms")
                            }
                        } else null

                        scope.launch {
                            val parts = attachments.mapNotNull { (uri, name) ->
                                runCatching {
                                    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                                        ?: return@runCatching null
                                    val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
                                    BugAttachmentPart(name, mime, bytes)
                                }.getOrNull()
                            }
                            val result = BugReportSender.sendDirect(
                                title = bugTitle,
                                description = detailedDescription,
                                diagnostics = diag,
                                attachments = parts,
                            )
                            isSending = false
                            result.onSuccess {
                                statusNotice = "Bug report sent directly to the developer! Thank you."
                                bugTitle = ""
                                detailedDescription = ""
                                attachments = emptyList()
                            }.onFailure { err ->
                                errorNotice = err.message ?: "Failed to send bug report. Check internet connection."
                            }
                        }
                    },
                    enabled = !isSending && (detailedDescription.isNotBlank() || bugTitle.isNotBlank()),
                    colors = ButtonDefaults.buttonColors(containerColor = DiscordColors.Blurple),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    if (isSending) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Sending Report...", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    } else {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Report Bug", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmojiPickerSheet(
    guildEmojis: List<DiscordEmoji>,
    onDismiss: () -> Unit,
    onPickEmoji: (String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var search by remember { mutableStateOf("") }
    val q = search.trim().lowercase()

    val quickUnicode = remember {
        listOf("😭", "😮", "🔥", "🌟", "✅", "💀", "😊", "😂", "❤️", "👍", "👀", "✨", "🎉", "🙏", "💯", "⚡", "🥺", "😴", "🤝", "🚀", "💎", "👑", "🎮", "🎵")
    }

    val filteredCustom = remember(q, guildEmojis) {
        guildEmojis.filter { e -> q.isEmpty() || (e.name?.lowercase()?.contains(q) == true) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DiscordColors.BackgroundRail,
        contentColor = DiscordColors.TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(DiscordColors.BackgroundInput)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = DiscordColors.TextMuted, modifier = Modifier.size(18.dp))
                androidx.compose.foundation.text.BasicTextField(
                    value = search,
                    onValueChange = { search = it },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(color = DiscordColors.TextPrimary, fontSize = 14.sp),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(DiscordColors.Blurple),
                    decorationBox = { inner ->
                        Box {
                            if (search.isEmpty()) Text("Find the perfect emoji", color = DiscordColors.TextMuted, fontSize = 14.sp)
                            inner()
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 44.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(quickUnicode) { uni ->
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DiscordColors.BackgroundSettingsGroup)
                            .clickable {
                                onPickEmoji(uni)
                                onDismiss()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(uni, fontSize = 22.sp)
                    }
                }
                items(filteredCustom, key = { it.id ?: it.name.orEmpty() }) { emoji ->
                    val url = emoji.imageUrl()
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DiscordColors.BackgroundSettingsGroup)
                            .clickable {
                                val tag = if (emoji.id != null && emoji.name != null) {
                                    if (emoji.animated) "<a:${emoji.name}:${emoji.id}>" else "<:${emoji.name}:${emoji.id}>"
                                } else emoji.name.orEmpty()
                                onPickEmoji(tag)
                                onDismiss()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (url != null) {
                            AsyncImage(model = url, contentDescription = emoji.name, modifier = Modifier.size(30.dp))
                        } else {
                            Text(emoji.displayText, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

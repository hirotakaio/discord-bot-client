package io.hirotaka.discordbotclient.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import io.hirotaka.discordbotclient.data.DiscordAttachment
import io.hirotaka.discordbotclient.data.DiscordEmbed
import io.hirotaka.discordbotclient.data.DiscordEmoji
import io.hirotaka.discordbotclient.data.DiscordMessage
import io.hirotaka.discordbotclient.data.DiscordReaction
import io.hirotaka.discordbotclient.data.DiscordTimestamp
import io.hirotaka.discordbotclient.data.GuildSnapshot
import io.hirotaka.discordbotclient.ui.theme.DiscordColors

@Composable
fun DateDivider(label: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(DiscordColors.Divider.copy(alpha = 0.7f)),
        )
        Text(
            text = label,
            color = DiscordColors.TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(DiscordColors.Divider.copy(alpha = 0.7f)),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun DiscordMessageRow(
    message: DiscordMessage,
    guild: GuildSnapshot?,
    isGrouped: Boolean,
    isMentionedMe: Boolean,
    onLongPress: (DiscordMessage) -> Unit,
    onReactionClick: (DiscordMessage, DiscordEmoji) -> Unit,
    onImageClick: (String) -> Unit,
    onAuthorClick: (DiscordMessage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val memberNick = guild?.members?.get(message.author.id)?.nick?.takeIf { it.isNotBlank() }
        ?: message.member?.nick?.takeIf { it.isNotBlank() }
    val authorName = memberNick ?: message.author.displayName
    val roleColorInt = guild?.memberColor(message.author.id)
    val authorColor = roleColorInt?.let { Color(0xFF000000L or it.toLong()) } ?: DiscordColors.TextPrimary
    val isWebhook = !message.webhookId.isNullOrBlank()
    val hasReply = message.referencedMessage != null || message.messageReference?.messageId != null
    val showHeader = !isGrouped || hasReply

    val rowBg = if (isMentionedMe) DiscordColors.Yellow.copy(alpha = 0.08f) else Color.Transparent

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(rowBg)
            .drawBehind {
                if (isMentionedMe) {
                    drawRect(
                        color = DiscordColors.Yellow,
                        topLeft = Offset.Zero,
                        size = Size(width = 2.5.dp.toPx(), height = size.height),
                    )
                }
            }
            .combinedClickable(
                onClick = {},
                onLongClick = { onLongPress(message) },
            ),
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 14.dp,
                    end = 14.dp,
                    top = if (showHeader) 9.dp else 1.5.dp,
                    bottom = 2.dp,
                ),
        ) {
            if (hasReply) {
                ReplyPreviewRow(message.referencedMessage, guild)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                if (showHeader) {
                    UserAvatar(
                        imageUrl = message.author.avatarUrl(96),
                        fallbackInitials = authorName.take(2),
                        size = 40.dp,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clickable { onAuthorClick(message) },
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .padding(top = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = DiscordTimestamp.formatShortTime(message.timestamp),
                            color = DiscordColors.TextMuted.copy(alpha = 0.0f),
                            fontSize = 9.sp,
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    if (showHeader) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                text = authorName,
                                color = authorColor,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .clickable { onAuthorClick(message) },
                            )
                            if (message.author.bot || isWebhook) {
                                AppBotBadge(
                                    isVerified = message.author.isVerifiedBot,
                                    isWebhook = isWebhook,
                                )
                            }
                            Text(
                                text = DiscordTimestamp.formatMessageHeader(message.timestamp),
                                color = DiscordColors.TextMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                            )
                        }
                    }

                    if (message.content.isNotBlank()) {
                        DiscordFormattedText(
                            rawText = message.content,
                            guild = guild,
                            modifier = Modifier.padding(top = if (showHeader) 2.dp else 0.dp),
                        )
                        if (message.isEdited) {
                            Text(
                                text = "(edited)",
                                color = DiscordColors.TextMuted,
                                fontSize = 10.sp,
                                fontStyle = FontStyle.Italic,
                            )
                        }
                    } else if (message.attachments.isEmpty() && message.embeds.isEmpty() && message.stickerItems.isEmpty()) {
                        Text(
                            text = if (message.type in 1..20) systemMessageLabel(message.type, authorName)
                            else "(empty message — enable Message Content Intent for full text)",
                            color = DiscordColors.TextMuted,
                            fontSize = 13.sp,
                            fontStyle = FontStyle.Italic,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }

                    if (message.stickerItems.isNotEmpty()) {
                        message.stickerItems.forEach { sticker ->
                            Row(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(DiscordColors.BackgroundSidebar)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Sticker: ${sticker.name}",
                                    color = DiscordColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }

                    message.embeds.forEach { embed ->
                        Spacer(Modifier.height(5.dp))
                        DiscordEmbedCard(
                            embed = embed,
                            guild = guild,
                            onImageClick = onImageClick,
                        )
                    }

                    message.attachments.forEach { attachment ->
                        Spacer(Modifier.height(5.dp))
                        AttachmentView(
                            attachment = attachment,
                            onImageClick = onImageClick,
                        )
                    }

                    if (message.reactions.isNotEmpty()) {
                        Spacer(Modifier.height(5.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            message.reactions.forEach { reaction ->
                                ReactionPill(
                                    reaction = reaction,
                                    onClick = { onReactionClick(message, reaction.emoji) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReplyPreviewRow(
    referenced: DiscordMessage?,
    guild: GuildSnapshot?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(
            modifier = Modifier
                .width(24.dp)
                .height(14.dp),
        ) {
            val strokeW = 1.6.dp.toPx()
            val radius = 6.dp.toPx()
            val startX = size.width * 0.12f
            val endX = size.width
            val topY = size.height * 0.42f
            val bottomY = size.height

            val path = Path().apply {
                moveTo(startX, bottomY)
                lineTo(startX, topY + radius)
                quadraticTo(startX, topY, startX + radius, topY)
                lineTo(endX, topY)
            }
            drawPath(
                path = path,
                color = DiscordColors.TextMuted.copy(alpha = 0.6f),
                style = Stroke(width = strokeW, cap = StrokeCap.Round),
            )
        }
        Spacer(Modifier.width(4.dp))
        if (referenced != null) {
            UserAvatar(
                imageUrl = referenced.author.avatarUrl(64),
                fallbackInitials = referenced.author.displayName.take(1),
                size = 15.dp,
            )
            Spacer(Modifier.width(5.dp))
            val refName = guild?.members?.get(referenced.author.id)?.effectiveName
                ?: referenced.author.displayName
            Text(
                text = refName,
                color = DiscordColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Spacer(Modifier.width(5.dp))
            val preview = referenced.content.ifBlank {
                when {
                    referenced.attachments.isNotEmpty() -> "Click to see attachment"
                    referenced.embeds.isNotEmpty() -> referenced.embeds.first().title ?: "Embed"
                    else -> "Original message"
                }
            }
            Text(
                text = preview.replace('\n', ' '),
                color = DiscordColors.TextMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Reply,
                contentDescription = null,
                tint = DiscordColors.TextMuted,
                modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "Original message could not be loaded",
                color = DiscordColors.TextMuted,
                fontSize = 12.sp,
                fontStyle = FontStyle.Italic,
            )
        }
    }
}

@Composable
private fun DiscordEmbedCard(
    embed: DiscordEmbed,
    guild: GuildSnapshot?,
    onImageClick: (String) -> Unit,
) {
    val accent = embed.color?.let { Color(0xFF000000L or it.toLong()) } ?: DiscordColors.BackgroundRail
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(DiscordColors.BackgroundSidebar),
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .heightIn(min = 36.dp)
                .background(accent),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    embed.author?.let { author ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 4.dp),
                        ) {
                            if (!author.iconUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = author.iconUrl,
                                    contentDescription = author.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape),
                                )
                            }
                            Text(
                                text = author.name,
                                color = DiscordColors.TextPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    if (!embed.title.isNullOrBlank()) {
                        Text(
                            text = embed.title,
                            color = if (!embed.url.isNullOrBlank()) DiscordColors.TextLink else DiscordColors.TextPrimary,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 3.dp),
                        )
                    }

                    if (!embed.description.isNullOrBlank()) {
                        DiscordFormattedText(
                            rawText = embed.description,
                            guild = guild,
                            textColor = Color(0xFFDBDEE1),
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp,
                        )
                    }
                }

                embed.thumbnail?.url?.takeIf { it.isNotBlank() }?.let { thumbUrl ->
                    Spacer(Modifier.width(10.dp))
                    AsyncImage(
                        model = thumbUrl,
                        contentDescription = "Thumbnail",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onImageClick(thumbUrl) },
                    )
                }
            }

            if (embed.fields.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                embed.fields.forEach { field ->
                    Column(modifier = Modifier.padding(vertical = 2.dp)) {
                        Text(
                            text = field.name,
                            color = DiscordColors.TextPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        DiscordFormattedText(
                            rawText = field.value,
                            guild = guild,
                            textColor = DiscordColors.TextSecondary,
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                        )
                    }
                }
            }

            embed.image?.url?.takeIf { it.isNotBlank() }?.let { imgUrl ->
                Spacer(Modifier.height(8.dp))
                AsyncImage(
                    model = imgUrl,
                    contentDescription = "Embed image",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onImageClick(imgUrl) },
                )
            }

            if (embed.footer != null || !embed.timestamp.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    embed.footer?.iconUrl?.takeIf { it.isNotBlank() }?.let { fIcon ->
                        AsyncImage(
                            model = fIcon,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape),
                        )
                    }
                    val footerLine = buildString {
                        embed.footer?.text?.let { append(it) }
                        if (!embed.timestamp.isNullOrBlank()) {
                            val formatted = DiscordTimestamp.formatMessageHeader(embed.timestamp)
                            if (formatted.isNotBlank()) {
                                if (isNotEmpty()) append(" • ")
                                append(formatted)
                            }
                        }
                    }
                    Text(
                        text = footerLine,
                        color = DiscordColors.TextMuted,
                        fontSize = 11.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun AttachmentView(
    attachment: DiscordAttachment,
    onImageClick: (String) -> Unit,
) {
    if (attachment.isImage) {
        AsyncImage(
            model = attachment.url,
            contentDescription = attachment.filename,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 260.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(DiscordColors.BackgroundSidebar)
                .clickable { onImageClick(attachment.url) },
        )
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(DiscordColors.BackgroundSidebar)
                .border(1.dp, DiscordColors.Divider, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.AttachFile,
                contentDescription = null,
                tint = DiscordColors.BlurpleText,
                modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = attachment.filename,
                    color = DiscordColors.TextLink,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = attachment.readableSize,
                    color = DiscordColors.TextMuted,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
private fun ReactionPill(
    reaction: DiscordReaction,
    onClick: () -> Unit,
) {
    val bg = if (reaction.me) DiscordColors.BlurpleSoft else DiscordColors.BackgroundSidebar
    val borderColor = if (reaction.me) DiscordColors.Blurple else Color.Transparent
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        val customUrl = reaction.emoji.imageUrl()
        if (customUrl != null) {
            AsyncImage(
                model = customUrl,
                contentDescription = reaction.emoji.name,
                modifier = Modifier.size(16.dp),
            )
        } else {
            Text(
                text = reaction.emoji.displayText,
                fontSize = 14.sp,
            )
        }
        Text(
            text = reaction.count.toString(),
            color = if (reaction.me) DiscordColors.BlurpleText else DiscordColors.TextSecondary,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun systemMessageLabel(type: Int, authorName: String): String = when (type) {
    1 -> "$authorName added someone to the group."
    2 -> "$authorName removed someone from the group."
    3 -> "$authorName started a call."
    4 -> "$authorName changed the channel name."
    5 -> "$authorName changed the channel icon."
    6 -> "$authorName pinned a message to this channel."
    7 -> "$authorName joined the server!"
    8, 9, 10, 11 -> "$authorName boosted the server!"
    12 -> "$authorName followed a channel."
    18 -> "$authorName started a thread."
    else -> "System event"
}

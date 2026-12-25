package io.hirotaka.discordbotclient.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.hirotaka.discordbotclient.data.GuildSnapshot
import io.hirotaka.discordbotclient.ui.theme.DiscordColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed interface MessageSegment {
    data class TextBlock(val text: String) : MessageSegment
    data class CodeBlock(val language: String, val code: String) : MessageSegment
}

@Composable
fun DiscordFormattedText(
    rawText: String,
    guild: GuildSnapshot?,
    textColor: Color = DiscordColors.TextPrimary,
    fontSize: TextUnit = 15.sp,
    lineHeight: TextUnit = 21.sp,
    modifier: Modifier = Modifier,
) {
    if (rawText.isEmpty()) return
    var spoilersRevealed by remember(rawText) { mutableStateOf(false) }

    val segments = remember(rawText) { splitCodeBlocks(rawText) }
    val hasSpoiler = remember(rawText) { rawText.contains("||") }

    Column(modifier = modifier) {
        segments.forEach { segment ->
            when (segment) {
                is MessageSegment.CodeBlock -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(DiscordColors.BackgroundRail)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Column {
                            if (segment.language.isNotBlank()) {
                                Text(
                                    text = segment.language.lowercase(),
                                    color = DiscordColors.TextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 3.dp),
                                )
                            }
                            Text(
                                text = segment.code,
                                color = Color(0xFFDBDEE1),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                            )
                        }
                    }
                }

                is MessageSegment.TextBlock -> {
                    val lines = remember(segment.text) { segment.text.split("\n") }
                    lines.forEach { line ->
                        when {
                            line.startsWith("> ") || line == ">" -> {
                                val quoteBody = line.removePrefix(">").trimStart()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 1.dp)
                                        .drawBehind {
                                            drawRect(
                                                color = DiscordColors.TextMuted.copy(alpha = 0.65f),
                                                topLeft = Offset.Zero,
                                                size = Size(3.dp.toPx(), size.height),
                                            )
                                        }
                                        .padding(start = 10.dp),
                                ) {
                                    val annotated = remember(quoteBody, guild, spoilersRevealed, textColor) {
                                        parseDiscordInline(quoteBody, guild, spoilersRevealed, textColor)
                                    }
                                    Text(
                                        text = annotated,
                                        color = textColor,
                                        fontSize = fontSize,
                                        lineHeight = lineHeight,
                                    )
                                }
                            }
                            line.startsWith("### ") -> {
                                val body = line.removePrefix("### ")
                                val annotated = remember(body, guild, spoilersRevealed, textColor) {
                                    parseDiscordInline(body, guild, spoilersRevealed, textColor)
                                }
                                Text(
                                    text = annotated,
                                    color = textColor,
                                    fontSize = (fontSize.value + 1.5f).sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = (lineHeight.value + 2f).sp,
                                )
                            }
                            line.startsWith("## ") -> {
                                val body = line.removePrefix("## ")
                                val annotated = remember(body, guild, spoilersRevealed, textColor) {
                                    parseDiscordInline(body, guild, spoilersRevealed, textColor)
                                }
                                Text(
                                    text = annotated,
                                    color = textColor,
                                    fontSize = (fontSize.value + 3.5f).sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = (lineHeight.value + 4f).sp,
                                )
                            }
                            line.startsWith("# ") -> {
                                val body = line.removePrefix("# ")
                                val annotated = remember(body, guild, spoilersRevealed, textColor) {
                                    parseDiscordInline(body, guild, spoilersRevealed, textColor)
                                }
                                Text(
                                    text = annotated,
                                    color = textColor,
                                    fontSize = (fontSize.value + 5.5f).sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = (lineHeight.value + 6f).sp,
                                )
                            }
                            line.startsWith("-# ") -> {
                                val body = line.removePrefix("-# ")
                                val annotated = remember(body, guild, spoilersRevealed) {
                                    parseDiscordInline(body, guild, spoilersRevealed, DiscordColors.TextMuted)
                                }
                                Text(
                                    text = annotated,
                                    color = DiscordColors.TextMuted,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                )
                            }
                            else -> {
                                val normalizedLine = if (line.startsWith("- ") || line.startsWith("* ")) {
                                    "• ${line.substring(2)}"
                                } else line
                                val annotated = remember(normalizedLine, guild, spoilersRevealed, textColor) {
                                    parseDiscordInline(normalizedLine, guild, spoilersRevealed, textColor)
                                }
                                Text(
                                    text = annotated,
                                    color = textColor,
                                    fontSize = fontSize,
                                    lineHeight = lineHeight,
                                    modifier = if (hasSpoiler) {
                                        Modifier.clickable { spoilersRevealed = !spoilersRevealed }
                                    } else {
                                        Modifier
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun splitCodeBlocks(input: String): List<MessageSegment> {
    val regex = Regex("```([a-zA-Z0-9_+-]*)\\n?([\\s\\S]*?)```")
    val segments = mutableListOf<MessageSegment>()
    var cursor = 0
    regex.findAll(input).forEach { match ->
        if (match.range.first > cursor) {
            val before = input.substring(cursor, match.range.first).trim('\n')
            if (before.isNotEmpty()) segments.add(MessageSegment.TextBlock(before))
        }
        val lang = match.groupValues[1]
        val code = match.groupValues[2].trimEnd('\n')
        segments.add(MessageSegment.CodeBlock(lang, code))
        cursor = match.range.last + 1
    }
    if (cursor < input.length) {
        val tail = input.substring(cursor).trim('\n')
        if (tail.isNotEmpty()) segments.add(MessageSegment.TextBlock(tail))
    }
    return if (segments.isEmpty()) listOf(MessageSegment.TextBlock(input)) else segments
}

private fun parseDiscordInline(
    raw: String,
    guild: GuildSnapshot?,
    spoilersRevealed: Boolean,
    baseColor: Color,
): AnnotatedString {
    val tokenRegex = Regex(
        """(\*\*[^*]+\*\*|__[^_]+__|~~[^~]+~~|\|\|[^|]+\|\||`[^`\n]+`|\*[^*\n]+\*|\[([^\]]+)\]\((https?://[^)\s]+)\)|<@!?(\d+)>|<#(\d+)>|<@&(\d+)>|<a?:([a-zA-Z0-9_]+):(\d+)>|<t:(\d+)(?::[a-zA-Z])?>|@(?:everyone|here)|https?://[^\s<>]+)"""
    )
    return buildAnnotatedString {
        var cursor = 0
        tokenRegex.findAll(raw).forEach { match ->
            if (match.range.first > cursor) {
                append(raw.substring(cursor, match.range.first))
            }
            val token = match.value
            when {
                token.startsWith("**") && token.endsWith("**") && token.length > 4 -> {
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                    append(token.substring(2, token.length - 2))
                    pop()
                }
                token.startsWith("__") && token.endsWith("__") && token.length > 4 -> {
                    pushStyle(SpanStyle(textDecoration = TextDecoration.Underline))
                    append(token.substring(2, token.length - 2))
                    pop()
                }
                token.startsWith("~~") && token.endsWith("~~") && token.length > 4 -> {
                    pushStyle(SpanStyle(textDecoration = TextDecoration.LineThrough, color = DiscordColors.TextMuted))
                    append(token.substring(2, token.length - 2))
                    pop()
                }
                token.startsWith("||") && token.endsWith("||") && token.length > 4 -> {
                    val inner = token.substring(2, token.length - 2)
                    if (spoilersRevealed) {
                        pushStyle(SpanStyle(background = Color(0x33FFFFFF), color = baseColor))
                        append(inner)
                        pop()
                    } else {
                        pushStyle(
                            SpanStyle(
                                background = DiscordColors.BackgroundSpoiler,
                                color = DiscordColors.BackgroundSpoiler,
                            )
                        )
                        append(inner)
                        pop()
                    }
                }
                token.startsWith("`") && token.endsWith("`") && token.length > 2 -> {
                    pushStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            background = DiscordColors.BackgroundRail,
                            color = Color(0xFFDBDEE1),
                            fontSize = 13.5.sp,
                        )
                    )
                    append(" ${token.substring(1, token.length - 1)} ")
                    pop()
                }
                token.startsWith("*") && token.endsWith("*") && token.length > 2 -> {
                    pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                    append(token.substring(1, token.length - 1))
                    pop()
                }
                match.groupValues[2].isNotEmpty() -> {
                    // Masked link [label](url)
                    pushStyle(SpanStyle(color = DiscordColors.TextLink, textDecoration = TextDecoration.Underline))
                    append(match.groupValues[2])
                    pop()
                }
                match.groupValues[4].isNotEmpty() -> {
                    val userId = match.groupValues[4]
                    val name = guild?.members?.get(userId)?.effectiveName ?: "user"
                    pushStyle(
                        SpanStyle(
                            background = DiscordColors.BlurpleMention,
                            color = DiscordColors.BlurpleText,
                            fontWeight = FontWeight.Medium,
                        )
                    )
                    append("@$name")
                    pop()
                }
                match.groupValues[5].isNotEmpty() -> {
                    val chId = match.groupValues[5]
                    val chName = guild?.channels?.firstOrNull { it.id == chId }?.name ?: "channel"
                    pushStyle(
                        SpanStyle(
                            background = DiscordColors.BlurpleMention,
                            color = DiscordColors.BlurpleText,
                            fontWeight = FontWeight.Medium,
                        )
                    )
                    append("#$chName")
                    pop()
                }
                match.groupValues[6].isNotEmpty() -> {
                    val roleId = match.groupValues[6]
                    val role = guild?.roles?.firstOrNull { it.id == roleId }
                    val roleColor = role?.color?.takeIf { it != 0 }?.let { Color(0xFF000000L or it.toLong()) }
                        ?: DiscordColors.BlurpleText
                    pushStyle(
                        SpanStyle(
                            background = roleColor.copy(alpha = 0.16f),
                            color = roleColor,
                            fontWeight = FontWeight.Medium,
                        )
                    )
                    append("@${role?.name ?: "role"}")
                    pop()
                }
                match.groupValues[7].isNotEmpty() -> {
                    val emojiName = match.groupValues[7]
                    pushStyle(SpanStyle(color = DiscordColors.TextSecondary, fontStyle = FontStyle.Italic))
                    append(":$emojiName:")
                    pop()
                }
                match.groupValues[9].isNotEmpty() -> {
                    val epochSec = match.groupValues[9].toLongOrNull() ?: 0L
                    val formatted = SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault())
                        .format(Date(epochSec * 1000L))
                    pushStyle(
                        SpanStyle(
                            background = DiscordColors.BackgroundInput,
                            color = DiscordColors.TextPrimary,
                        )
                    )
                    append(" $formatted ")
                    pop()
                }
                token == "@everyone" || token == "@here" -> {
                    pushStyle(
                        SpanStyle(
                            background = DiscordColors.BlurpleMention,
                            color = DiscordColors.BlurpleText,
                            fontWeight = FontWeight.SemiBold,
                        )
                    )
                    append(token)
                    pop()
                }
                token.startsWith("http://") || token.startsWith("https://") -> {
                    pushStyle(SpanStyle(color = DiscordColors.TextLink, textDecoration = TextDecoration.Underline))
                    append(token)
                    pop()
                }
                else -> append(token)
            }
            cursor = match.range.last + 1
        }
        if (cursor < raw.length) {
            append(raw.substring(cursor))
        }
    }
}

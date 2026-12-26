package io.hirotaka.discordbotclient.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

const val DISCORD_API_BASE = "https://discord.com/api/v10"
const val DISCORD_CDN_BASE = "https://cdn.discordapp.com"
const val DISCORD_GATEWAY_URL = "wss://gateway.discord.gg/?v=10&encoding=json"
const val DISCORD_USER_AGENT = "DiscordBot (https://github.com/hirotakaio/discord-bot-client, 1.0)"

object ChannelType {
    const val GUILD_TEXT = 0
    const val DM = 1
    const val GUILD_VOICE = 2
    const val GROUP_DM = 3
    const val GUILD_CATEGORY = 4
    const val GUILD_ANNOUNCEMENT = 5
    const val ANNOUNCEMENT_THREAD = 10
    const val PUBLIC_THREAD = 11
    const val PRIVATE_THREAD = 12
    const val GUILD_STAGE_VOICE = 13
    const val GUILD_DIRECTORY = 14
    const val GUILD_FORUM = 15
    const val GUILD_MEDIA = 16
}

object DiscordIntents {
    const val GUILDS = 1 shl 0
    const val GUILD_MEMBERS = 1 shl 1
    const val GUILD_EMOJIS_AND_STICKERS = 1 shl 3
    const val GUILD_PRESENCES = 1 shl 8
    const val GUILD_MESSAGES = 1 shl 9
    const val GUILD_MESSAGE_REACTIONS = 1 shl 10
    const val GUILD_MESSAGE_TYPING = 1 shl 11
    const val DIRECT_MESSAGES = 1 shl 12
    const val DIRECT_MESSAGE_REACTIONS = 1 shl 13
    const val DIRECT_MESSAGE_TYPING = 1 shl 14
    const val MESSAGE_CONTENT = 1 shl 15

    const val FULL_BOT_INTENTS =
        GUILDS or
            GUILD_MEMBERS or
            GUILD_EMOJIS_AND_STICKERS or
            GUILD_PRESENCES or
            GUILD_MESSAGES or
            GUILD_MESSAGE_REACTIONS or
            GUILD_MESSAGE_TYPING or
            DIRECT_MESSAGES or
            DIRECT_MESSAGE_REACTIONS or
            DIRECT_MESSAGE_TYPING or
            MESSAGE_CONTENT

    const val BASIC_NON_PRIVILEGED_INTENTS =
        GUILDS or
            GUILD_EMOJIS_AND_STICKERS or
            GUILD_MESSAGES or
            GUILD_MESSAGE_REACTIONS or
            GUILD_MESSAGE_TYPING or
            DIRECT_MESSAGES or
            DIRECT_MESSAGE_REACTIONS or
            DIRECT_MESSAGE_TYPING
}

object UserFlags {
    const val VERIFIED_BOT = 1 shl 16
}

@Serializable
data class DiscordUser(
    val id: String,
    val username: String,
    val discriminator: String = "0",
    @SerialName("global_name") val globalName: String? = null,
    val avatar: String? = null,
    val banner: String? = null,
    @SerialName("accent_color") val accentColor: Int? = null,
    val bot: Boolean = false,
    val system: Boolean = false,
    @SerialName("public_flags") val publicFlags: Int = 0,
    val flags: Int = 0,
) {
    val displayName: String
        get() = globalName?.takeIf { it.isNotBlank() } ?: username

    val tag: String
        get() = if (discriminator == "0" || discriminator.isBlank()) "@$username" else "$username#$discriminator"

    val isVerifiedBot: Boolean
        get() = bot && ((publicFlags and UserFlags.VERIFIED_BOT) != 0 || (flags and UserFlags.VERIFIED_BOT) != 0)

    fun avatarUrl(size: Int = 128): String {
        return if (!avatar.isNullOrBlank()) {
            val ext = if (avatar.startsWith("a_")) "gif" else "png"
            "$DISCORD_CDN_BASE/avatars/$id/$avatar.$ext?size=$size"
        } else {
            val index = if (discriminator != "0" && discriminator.toIntOrNull() != null) {
                discriminator.toInt() % 5
            } else {
                ((id.toLongOrNull() ?: 0L) ushr 22).mod(6)
            }
            "$DISCORD_CDN_BASE/embed/avatars/$index.png"
        }
    }

    fun bannerUrl(size: Int = 512): String? {
        return banner?.takeIf { it.isNotBlank() }?.let {
            val ext = if (it.startsWith("a_")) "gif" else "png"
            "$DISCORD_CDN_BASE/banners/$id/$it.$ext?size=$size"
        }
    }
}

@Serializable
data class DiscordGuild(
    val id: String,
    val name: String = "Server",
    val icon: String? = null,
    val banner: String? = null,
    val description: String? = null,
    @SerialName("owner_id") val ownerId: String? = null,
    @SerialName("member_count") val memberCount: Int? = null,
    @SerialName("approximate_member_count") val approximateMemberCount: Int? = null,
    @SerialName("approximate_presence_count") val approximatePresenceCount: Int? = null,
    val unavailable: Boolean = false,
) {
    val displayMemberCount: Int?
        get() = memberCount ?: approximateMemberCount

    val initials: String
        get() = name
            .split(Regex("[\\s_-]+"))
            .filter { it.isNotBlank() }
            .take(3)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "?" }

    fun iconUrl(size: Int = 128): String? {
        return icon?.takeIf { it.isNotBlank() }?.let {
            val ext = if (it.startsWith("a_")) "gif" else "png"
            "$DISCORD_CDN_BASE/icons/$id/$it.$ext?size=$size"
        }
    }
}

@Serializable
data class PermissionOverwrite(
    val id: String,
    val type: Int = 0, // 0 = role, 1 = member
    val allow: String = "0",
    val deny: String = "0",
)

@Serializable
data class DiscordChannel(
    val id: String,
    val type: Int = ChannelType.GUILD_TEXT,
    @SerialName("guild_id") val guildId: String? = null,
    val position: Int = 0,
    val name: String? = null,
    val topic: String? = null,
    val nsfw: Boolean = false,
    @SerialName("parent_id") val parentId: String? = null,
    @SerialName("last_message_id") val lastMessageId: String? = null,
    val recipients: List<DiscordUser> = emptyList(),
    @SerialName("permission_overwrites") val permissionOverwrites: List<PermissionOverwrite> = emptyList(),
) {
    val isDm: Boolean
        get() = type == ChannelType.DM || type == ChannelType.GROUP_DM

    val isMessageable: Boolean
        get() = type == ChannelType.GUILD_TEXT ||
            type == ChannelType.GUILD_ANNOUNCEMENT ||
            type == ChannelType.DM ||
            type == ChannelType.GROUP_DM ||
            type == ChannelType.PUBLIC_THREAD ||
            type == ChannelType.PRIVATE_THREAD ||
            type == ChannelType.ANNOUNCEMENT_THREAD

    val displayName: String
        get() = when {
            !name.isNullOrBlank() -> name
            type == ChannelType.DM && recipients.isNotEmpty() -> recipients.first().displayName
            type == ChannelType.GROUP_DM && recipients.isNotEmpty() -> recipients.joinToString(", ") { it.displayName }
            else -> "channel-$id"
        }
}

@Serializable
data class DiscordRole(
    val id: String,
    val name: String,
    val color: Int = 0,
    val hoist: Boolean = false,
    val position: Int = 0,
    val permissions: String = "0",
)

@Serializable
data class DiscordGuildMember(
    val user: DiscordUser? = null,
    val nick: String? = null,
    val avatar: String? = null,
    val roles: List<String> = emptyList(),
    @SerialName("joined_at") val joinedAt: String? = null,
) {
    val effectiveName: String
        get() = nick?.takeIf { it.isNotBlank() } ?: user?.displayName ?: "Unknown"
}

@Serializable
data class DiscordEmoji(
    val id: String? = null,
    val name: String? = null,
    val animated: Boolean = false,
) {
    val displayText: String
        get() = if (id != null && name != null) ":$name:" else (name ?: "?")

    val apiKey: String
        get() = if (id != null && name != null) "$name:$id" else (name ?: "")

    fun imageUrl(): String? = id?.let {
        val ext = if (animated) "gif" else "png"
        "$DISCORD_CDN_BASE/emojis/$it.$ext?size=48"
    }
}

@Serializable
data class DiscordReaction(
    val count: Int = 0,
    val me: Boolean = false,
    val emoji: DiscordEmoji,
)

@Serializable
data class DiscordAttachment(
    val id: String,
    val filename: String,
    val size: Long = 0,
    val url: String,
    @SerialName("proxy_url") val proxyUrl: String? = null,
    @SerialName("content_type") val contentType: String? = null,
    val width: Int? = null,
    val height: Int? = null,
) {
    val isImage: Boolean
        get() = contentType?.startsWith("image/") == true ||
            filename.lowercase(Locale.ROOT).let {
                it.endsWith(".png") || it.endsWith(".jpg") || it.endsWith(".jpeg") ||
                    it.endsWith(".gif") || it.endsWith(".webp")
            }

    val readableSize: String
        get() = when {
            size < 1024 -> "$size B"
            size < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", size / 1024.0)
            else -> String.format(Locale.US, "%.2f MB", size / (1024.0 * 1024.0))
        }
}

@Serializable
data class DiscordEmbedAuthor(
    val name: String,
    val url: String? = null,
    @SerialName("icon_url") val iconUrl: String? = null,
)

@Serializable
data class DiscordEmbedFooter(
    val text: String,
    @SerialName("icon_url") val iconUrl: String? = null,
)

@Serializable
data class DiscordEmbedImage(
    val url: String,
    val width: Int? = null,
    val height: Int? = null,
)

@Serializable
data class DiscordEmbedField(
    val name: String,
    val value: String,
    val inline: Boolean = false,
)

@Serializable
data class DiscordEmbed(
    val title: String? = null,
    val type: String? = null,
    val description: String? = null,
    val url: String? = null,
    val timestamp: String? = null,
    val color: Int? = null,
    val footer: DiscordEmbedFooter? = null,
    val image: DiscordEmbedImage? = null,
    val thumbnail: DiscordEmbedImage? = null,
    val author: DiscordEmbedAuthor? = null,
    val fields: List<DiscordEmbedField> = emptyList(),
)

@Serializable
data class DiscordMessageReference(
    @SerialName("message_id") val messageId: String? = null,
    @SerialName("channel_id") val channelId: String? = null,
    @SerialName("guild_id") val guildId: String? = null,
)

@Serializable
data class DiscordStickerItem(
    val id: String,
    val name: String,
    @SerialName("format_type") val formatType: Int = 1,
)

@Serializable
data class DiscordMessage(
    val id: String,
    @SerialName("channel_id") val channelId: String,
    val author: DiscordUser,
    val content: String = "",
    val timestamp: String = "",
    @SerialName("edited_timestamp") val editedTimestamp: String? = null,
    val tts: Boolean = false,
    @SerialName("mention_everyone") val mentionEveryone: Boolean = false,
    val mentions: List<DiscordUser> = emptyList(),
    val attachments: List<DiscordAttachment> = emptyList(),
    val embeds: List<DiscordEmbed> = emptyList(),
    val reactions: List<DiscordReaction> = emptyList(),
    val pinned: Boolean = false,
    val type: Int = 0,
    @SerialName("message_reference") val messageReference: DiscordMessageReference? = null,
    @SerialName("referenced_message") val referencedMessage: DiscordMessage? = null,
    @SerialName("sticker_items") val stickerItems: List<DiscordStickerItem> = emptyList(),
    @SerialName("webhook_id") val webhookId: String? = null,
    val member: DiscordGuildMember? = null,
    @SerialName("guild_id") val guildId: String? = null,
) {
    val isEdited: Boolean
        get() = !editedTimestamp.isNullOrBlank()
}

@Serializable
data class DiscordActivity(
    val name: String,
    val type: Int = 0, // 0 Playing, 1 Streaming, 2 Listening, 3 Watching, 4 Custom, 5 Competing
    val state: String? = null,
    val details: String? = null,
)

@Serializable
data class DiscordPresence(
    val status: String = "online", // online, idle, dnd, offline, invisible
    val activities: List<DiscordActivity> = emptyList(),
)

@Serializable
data class SavedBotAccount(
    val id: String,
    val username: String,
    val discriminator: String = "0",
    val avatarUrl: String,
    val token: String,
    val savedAtMs: Long = System.currentTimeMillis(),
)

@Serializable
data class SavedDmEntry(
    val channelId: String,
    val recipientId: String,
    val recipientName: String,
    val recipientAvatarUrl: String,
    val isBot: Boolean = false,
)

@Serializable
data class GuildSnapshot(
    val guild: DiscordGuild,
    val channels: List<DiscordChannel> = emptyList(),
    val roles: List<DiscordRole> = emptyList(),
    val members: Map<String, DiscordGuildMember> = emptyMap(),
    val presences: Map<String, DiscordPresence> = emptyMap(),
    val emojis: List<DiscordEmoji> = emptyList(),
) {
    fun memberColor(userId: String): Int? {
        val roleIds = members[userId]?.roles ?: return null
        if (roleIds.isEmpty()) return null
        return roles
            .filter { it.id in roleIds && it.color != 0 }
            .maxByOrNull { it.position }
            ?.color
    }

    fun memberHoistRole(userId: String): DiscordRole? {
        val roleIds = members[userId]?.roles ?: return null
        return roles
            .filter { it.id in roleIds && it.hoist }
            .maxByOrNull { it.position }
    }
}

@Serializable
data class SendMessageRequest(
    val content: String? = null,
    val embeds: List<DiscordEmbed>? = null,
    @SerialName("message_reference") val messageReference: DiscordMessageReference? = null,
)

@Serializable
data class EditMessageRequest(
    val content: String,
)

@Serializable
data class CreateDmRequest(
    @SerialName("recipient_id") val recipientId: String,
)

@Serializable
data class DiscordApiErrorBody(
    val message: String = "Request failed",
    val code: Int = 0,
    @SerialName("retry_after") val retryAfter: Double? = null,
)

@Serializable
data class RawGatewayPayload(
    val op: Int,
    val d: kotlinx.serialization.json.JsonElement? = null,
    val s: Int? = null,
    val t: String? = null,
)

object BotStatusOptions {
    const val ONLINE = "online"
    const val IDLE = "idle"
    const val DND = "dnd"
    const val INVISIBLE = "invisible"

    val all = listOf(ONLINE, IDLE, DND, INVISIBLE)

    fun label(status: String): String = when (status) {
        ONLINE -> "Online"
        IDLE -> "Idle"
        DND -> "Do Not Disturb"
        INVISIBLE -> "Invisible"
        else -> "Offline"
    }
}

object ActivityTypeOptions {
    const val PLAYING = 0
    const val LISTENING = 2
    const val WATCHING = 3
    const val CUSTOM = 4
    const val COMPETING = 5

    val all = listOf(
        PLAYING to "Playing",
        WATCHING to "Watching",
        LISTENING to "Listening to",
        COMPETING to "Competing in",
        CUSTOM to "Custom Status",
    )

    fun prefix(type: Int): String = when (type) {
        PLAYING -> "Playing"
        1 -> "Streaming"
        LISTENING -> "Listening to"
        WATCHING -> "Watching"
        COMPETING -> "Competing in"
        else -> ""
    }
}

object DiscordTimestamp {
    private val isoFormats = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
    )

    fun parseMillis(iso: String?): Long? {
        if (iso.isNullOrBlank()) return null
        val normalized = if (iso.endsWith("Z")) iso.dropLast(1) + "+00:00" else iso
        // Trim nanoseconds/microseconds to milliseconds for SimpleDateFormat reliability
        val millisAdjusted = normalized.replace(Regex("(\\.\\d{3})\\d+"), "$1")
        for (pattern in isoFormats) {
            try {
                val fmt = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = fmt.parse(millisAdjusted)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
            }
        }
        return null
    }

    fun formatMessageHeader(iso: String): String {
        val millis = parseMillis(iso) ?: return ""
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val now = Calendar.getInstance()
        val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
        return when {
            isSameDay(cal, now) -> "Today at $timeStr"
            isYesterday(cal, now) -> "Yesterday at $timeStr"
            else -> SimpleDateFormat("MM/dd/yyyy h:mm a", Locale.getDefault()).format(Date(millis))
        }
    }

    fun formatShortTime(iso: String): String {
        val millis = parseMillis(iso) ?: return ""
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
    }

    fun formatDateDivider(iso: String): String {
        val millis = parseMillis(iso) ?: return ""
        return SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date(millis))
    }

    fun dayKey(iso: String): String {
        val millis = parseMillis(iso) ?: return iso
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(millis))
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

    private fun isYesterday(target: Calendar, now: Calendar): Boolean {
        val y = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        return isSameDay(target, y)
    }
}

fun normalizeBotToken(raw: String): String {
    val trimmed = raw.trim()
    return if (trimmed.startsWith("Bot ", ignoreCase = true)) {
        trimmed.substring(4).trim()
    } else {
        trimmed
    }
}

fun formatActivitySummary(presence: DiscordPresence?): String? {
    val act = presence?.activities?.firstOrNull() ?: return null
    return when (act.type) {
        ActivityTypeOptions.CUSTOM -> act.state?.takeIf { it.isNotBlank() } ?: act.name.takeIf { it != "Custom Status" }
        else -> {
            val prefix = ActivityTypeOptions.prefix(act.type)
            if (prefix.isNotEmpty() && act.name.isNotBlank()) "$prefix ${act.name}" else act.name.ifBlank { null }
        }
    }
}

fun extractGuildIdFromJson(obj: JsonObject?): String? = obj?.get("guild_id")?.toString()?.trim('"')?.takeIf { it != "null" }

package io.hirotaka.discordbotclient.data

enum class MentionTriggerType {
    USER_OR_ROLE,
    CHANNEL,
    EMOJI,
}

data class MentionTrigger(
    val type: MentionTriggerType,
    val startIndex: Int,
    val query: String,
)

sealed interface MentionSuggestion {
    val key: String
    val label: String
    val sublabel: String?
    val insertText: String

    data class MemberItem(
        val user: DiscordUser,
        val displayName: String,
        val roleColor: Int?,
    ) : MentionSuggestion {
        override val key: String = "u_${user.id}"
        override val label: String = displayName
        override val sublabel: String = user.tag
        override val insertText: String = "@$displayName "
    }

    data class RoleItem(
        val role: DiscordRole,
    ) : MentionSuggestion {
        override val key: String = "r_${role.id}"
        override val label: String = "@${role.name}"
        override val sublabel: String = "Role"
        override val insertText: String = "@${role.name} "
    }

    data class SpecialMentionItem(
        val token: String,
        val description: String,
    ) : MentionSuggestion {
        override val key: String = "s_$token"
        override val label: String = token
        override val sublabel: String = description
        override val insertText: String = "$token "
    }

    data class ChannelItem(
        val channel: DiscordChannel,
        val categoryName: String?,
    ) : MentionSuggestion {
        override val key: String = "c_${channel.id}"
        override val label: String = "#${channel.displayName}"
        override val sublabel: String? = categoryName
        override val insertText: String = "#${channel.displayName} "
    }

    data class EmojiItem(
        val emoji: DiscordEmoji,
        val unicodeFallback: String? = null,
    ) : MentionSuggestion {
        override val key: String = "e_${emoji.id ?: emoji.name}_${unicodeFallback ?: ""}"
        override val label: String = if (unicodeFallback != null) "$unicodeFallback ${emoji.name}" else ":${emoji.name}:"
        override val sublabel: String? = if (emoji.id != null) "Server Emoji" else null
        override val insertText: String = unicodeFallback ?: if (emoji.id != null && emoji.name != null) {
            if (emoji.animated) "<a:${emoji.name}:${emoji.id}> " else "<:${emoji.name}:${emoji.id}> "
        } else {
            "${emoji.name ?: ""} "
        }
    }
}

object DiscordMentionHelper {
    private val commonUnicodeEmojis = listOf(
        "😭" to "sob",
        "😂" to "joy",
        "🔥" to "fire",
        "❤️" to "heart",
        "✅" to "white_check_mark",
        "👍" to "thumbsup",
        "👀" to "eyes",
        "💀" to "skull",
        "✨" to "sparkles",
        "🎉" to "tada",
        "😮" to "open_mouth",
        "🥺" to "pleading_face",
        "🙏" to "pray",
        "💯" to "100",
        "⚡" to "zap",
        "🌟" to "star2",
    )

    fun findActiveTrigger(text: String): MentionTrigger? {
        if (text.isEmpty()) return null
        val lastSpace = text.lastIndexOfAny(charArrayOf(' ', '\n', '\t'))
        val tokenStart = lastSpace + 1
        if (tokenStart >= text.length) return null
        val token = text.substring(tokenStart)
        if (token.length < 1) return null

        return when (token[0]) {
            '@' -> {
                val query = token.substring(1)
                if (query.contains('<') || query.contains('>')) null
                else MentionTrigger(MentionTriggerType.USER_OR_ROLE, tokenStart, query)
            }
            '#' -> {
                val query = token.substring(1)
                if (query.contains('<') || query.contains('>')) null
                else MentionTrigger(MentionTriggerType.CHANNEL, tokenStart, query)
            }
            ':' -> {
                val query = token.substring(1)
                if (query.isEmpty() || query.contains(':') || query.contains('>')) null
                else MentionTrigger(MentionTriggerType.EMOJI, tokenStart, query)
            }
            else -> null
        }
    }

    fun applySuggestion(text: String, trigger: MentionTrigger, suggestion: MentionSuggestion): String {
        val prefix = if (trigger.startIndex > 0) text.substring(0, trigger.startIndex) else ""
        return prefix + suggestion.insertText
    }

    fun buildSuggestions(
        trigger: MentionTrigger,
        guild: GuildSnapshot?,
        currentUserId: String?,
        limit: Int = 12,
    ): List<MentionSuggestion> {
        val q = trigger.query.lowercase()
        return when (trigger.type) {
            MentionTriggerType.USER_OR_ROLE -> {
                val items = mutableListOf<MentionSuggestion>()
                if ("everyone".contains(q)) {
                    items += MentionSuggestion.SpecialMentionItem("@everyone", "Notify everyone in this channel")
                }
                if ("here".contains(q)) {
                    items += MentionSuggestion.SpecialMentionItem("@here", "Notify online members in this channel")
                }
                if (guild != null) {
                    guild.members.values
                        .asSequence()
                        .mapNotNull { m ->
                            val u = m.user ?: return@mapNotNull null
                            val name = m.effectiveName
                            if (q.isNotEmpty() &&
                                !name.lowercase().contains(q) &&
                                !u.username.lowercase().contains(q)
                            ) {
                                return@mapNotNull null
                            }
                            MentionSuggestion.MemberItem(
                                user = u,
                                displayName = name,
                                roleColor = guild.memberColor(u.id),
                            )
                        }
                        .sortedBy { it.displayName.lowercase() }
                        .take(limit)
                        .forEach { items += it }

                    guild.roles
                        .asSequence()
                        .filter { it.id != guild.guild.id && (q.isEmpty() || it.name.lowercase().contains(q)) }
                        .sortedByDescending { it.position }
                        .take(6)
                        .forEach { items += MentionSuggestion.RoleItem(it) }
                }
                items.take(limit)
            }

            MentionTriggerType.CHANNEL -> {
                if (guild == null) return emptyList()
                val categoryMap = guild.channels
                    .filter { it.type == ChannelType.GUILD_CATEGORY }
                    .associate { it.id to it.displayName }

                guild.channels
                    .asSequence()
                    .filter { ch ->
                        ch.type != ChannelType.GUILD_CATEGORY &&
                            DiscordPermissions.canViewChannel(currentUserId, guild, ch) &&
                            (q.isEmpty() || ch.displayName.lowercase().contains(q))
                    }
                    .sortedBy { it.position }
                    .take(limit)
                    .map { ch ->
                        MentionSuggestion.ChannelItem(
                            channel = ch,
                            categoryName = ch.parentId?.let { categoryMap[it] },
                        )
                    }
                    .toList()
            }

            MentionTriggerType.EMOJI -> {
                val results = mutableListOf<MentionSuggestion>()
                guild?.emojis
                    ?.asSequence()
                    ?.filter { e -> !e.name.isNullOrBlank() && e.name.lowercase().contains(q) }
                    ?.take(limit)
                    ?.forEach { results += MentionSuggestion.EmojiItem(it) }

                commonUnicodeEmojis
                    .asSequence()
                    .filter { (_, name) -> name.contains(q) }
                    .take((limit - results.size).coerceAtLeast(0))
                    .forEach { (uni, name) ->
                        results += MentionSuggestion.EmojiItem(
                            emoji = DiscordEmoji(name = name),
                            unicodeFallback = uni,
                        )
                    }
                results.take(limit)
            }
        }
    }

    /**
     * Converts friendly @DisplayName, @username, @RoleName, #channel-name, and :custom_emoji:
     * into Discord API wire format (<@id>, <@&id>, <#id>, <:name:id>) before sending.
     */
    fun resolveOutgoingMentions(raw: String, guild: GuildSnapshot?, currentUserId: String?): String {
        if (guild == null || raw.isBlank()) return raw
        var out = raw

        // Resolve @DisplayName and @username (longest first to avoid partial collisions)
        val memberPairs = guild.members.values
            .mapNotNull { m ->
                val u = m.user ?: return@mapNotNull null
                val list = mutableListOf<Pair<String, String>>()
                if (m.effectiveName.isNotBlank()) list += m.effectiveName to u.id
                if (u.username.isNotBlank() && u.username != m.effectiveName) list += u.username to u.id
                list
            }
            .flatten()
            .sortedByDescending { it.first.length }

        for ((name, uid) in memberPairs) {
            val escaped = Regex.escape(name)
            val pattern = Regex("(?<!<)@$escaped(?![A-Za-z0-9_])", RegexOption.IGNORE_CASE)
            out = pattern.replace(out, "<@$uid>")
        }

        // Resolve @RoleName
        val rolesSorted = guild.roles
            .filter { it.id != guild.guild.id && it.name.isNotBlank() }
            .sortedByDescending { it.name.length }
        for (role in rolesSorted) {
            val escaped = Regex.escape(role.name)
            val pattern = Regex("(?<!<)@$escaped(?![A-Za-z0-9_])", RegexOption.IGNORE_CASE)
            out = pattern.replace(out, "<@&${role.id}>")
        }

        // Resolve #channel-name (only visible channels)
        val visibleChannels = guild.channels
            .filter { it.type != ChannelType.GUILD_CATEGORY && DiscordPermissions.canViewChannel(currentUserId, guild, it) }
            .sortedByDescending { it.displayName.length }
        for (ch in visibleChannels) {
            val escaped = Regex.escape(ch.displayName)
            val pattern = Regex("(?<!<)#$escaped(?![A-Za-z0-9_-])", RegexOption.IGNORE_CASE)
            out = pattern.replace(out, "<#${ch.id}>")
        }

        // Resolve :emoji_name: for custom guild emojis
        for (emoji in guild.emojis) {
            val name = emoji.name ?: continue
            val id = emoji.id ?: continue
            val tag = if (emoji.animated) "<a:$name:$id>" else "<:$name:$id>"
            val pattern = Regex("(?<!<a?:):${Regex.escape(name)}:(?!\\d+>)")
            out = pattern.replace(out, tag)
        }

        return out
    }
}

package io.hirotaka.discordbotclient.data

object DiscordPermissions {
    const val ADD_REACTIONS = 1L shl 6
    const val ADMINISTRATOR = 1L shl 3
    const val VIEW_CHANNEL = 1L shl 10
    const val SEND_MESSAGES = 1L shl 11
    const val EMBED_LINKS = 1L shl 14
    const val ATTACH_FILES = 1L shl 15
    const val READ_MESSAGE_HISTORY = 1L shl 16
    const val MENTION_EVERYONE = 1L shl 17
    const val USE_EXTERNAL_EMOJIS = 1L shl 18
    const val CONNECT = 1L shl 20
    const val SEND_MESSAGES_IN_THREADS = 1L shl 38
    const val ALL_PERMISSIONS = -1L

    fun computeChannelPermissions(
        userId: String?,
        guild: GuildSnapshot?,
        channel: DiscordChannel,
    ): Long {
        if (channel.isDm) return ALL_PERMISSIONS
        if (userId.isNullOrBlank() || guild == null) return VIEW_CHANNEL or SEND_MESSAGES or READ_MESSAGE_HISTORY
        if (guild.guild.ownerId == userId) return ALL_PERMISSIONS

        // If roles haven't loaded yet, default to visible so UI doesn't flash empty
        if (guild.roles.isEmpty()) return VIEW_CHANNEL or SEND_MESSAGES or READ_MESSAGE_HISTORY

        val guildId = guild.guild.id
        val everyoneRole = guild.roles.firstOrNull { it.id == guildId }
        var permissions = everyoneRole?.permissions?.toLongOrNull() ?: 0L

        val memberRoles = guild.members[userId]?.roles.orEmpty()
        for (roleId in memberRoles) {
            val role = guild.roles.firstOrNull { it.id == roleId } ?: continue
            permissions = permissions or (role.permissions.toLongOrNull() ?: 0L)
        }

        if ((permissions and ADMINISTRATOR) == ADMINISTRATOR) {
            return ALL_PERMISSIONS
        }

        val overwrites = channel.permissionOverwrites
        if (overwrites.isNotEmpty()) {
            // 1. @everyone role overwrite
            overwrites.firstOrNull { it.id == guildId }?.let { ow ->
                val deny = ow.deny.toLongOrNull() ?: 0L
                val allow = ow.allow.toLongOrNull() ?: 0L
                permissions = (permissions and deny.inv()) or allow
            }

            // 2. Member's role overwrites combined
            var roleAllow = 0L
            var roleDeny = 0L
            for (ow in overwrites) {
                if (ow.type == 0 && ow.id != guildId && ow.id in memberRoles) {
                    roleAllow = roleAllow or (ow.allow.toLongOrNull() ?: 0L)
                    roleDeny = roleDeny or (ow.deny.toLongOrNull() ?: 0L)
                }
            }
            permissions = (permissions and roleDeny.inv()) or roleAllow

            // 3. Member-specific overwrite
            overwrites.firstOrNull { it.id == userId }?.let { ow ->
                val deny = ow.deny.toLongOrNull() ?: 0L
                val allow = ow.allow.toLongOrNull() ?: 0L
                permissions = (permissions and deny.inv()) or allow
            }
        }

        return permissions
    }

    fun canViewChannel(
        userId: String?,
        guild: GuildSnapshot?,
        channel: DiscordChannel,
    ): Boolean {
        if (channel.isDm) return true
        val perms = computeChannelPermissions(userId, guild, channel)
        return (perms and ADMINISTRATOR) == ADMINISTRATOR || (perms and VIEW_CHANNEL) == VIEW_CHANNEL
    }

    fun canSendMessages(
        userId: String?,
        guild: GuildSnapshot?,
        channel: DiscordChannel,
    ): Boolean {
        if (channel.isDm) return true
        if (!channel.isMessageable) return false
        val perms = computeChannelPermissions(userId, guild, channel)
        if ((perms and ADMINISTRATOR) == ADMINISTRATOR) return true
        if ((perms and VIEW_CHANNEL) != VIEW_CHANNEL) return false
        val isThread = channel.type == ChannelType.PUBLIC_THREAD ||
            channel.type == ChannelType.PRIVATE_THREAD ||
            channel.type == ChannelType.ANNOUNCEMENT_THREAD
        val sendFlag = if (isThread) SEND_MESSAGES_IN_THREADS else SEND_MESSAGES
        return (perms and sendFlag) == sendFlag
    }

    fun canReadHistory(
        userId: String?,
        guild: GuildSnapshot?,
        channel: DiscordChannel,
    ): Boolean {
        if (channel.isDm) return true
        val perms = computeChannelPermissions(userId, guild, channel)
        if ((perms and ADMINISTRATOR) == ADMINISTRATOR) return true
        return (perms and VIEW_CHANNEL) == VIEW_CHANNEL && (perms and READ_MESSAGE_HISTORY) == READ_MESSAGE_HISTORY
    }

    fun isChannelLockedForEveryone(guild: GuildSnapshot?, channel: DiscordChannel): Boolean {
        if (guild == null || channel.isDm) return false
        val everyoneOw = channel.permissionOverwrites.firstOrNull { it.id == guild.guild.id } ?: return false
        val deny = everyoneOw.deny.toLongOrNull() ?: 0L
        return (deny and VIEW_CHANNEL) == VIEW_CHANNEL || (deny and CONNECT) == CONNECT
    }
}

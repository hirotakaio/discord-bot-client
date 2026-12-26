package io.hirotaka.discordbotclient

import io.hirotaka.discordbotclient.data.ActivityTypeOptions
import io.hirotaka.discordbotclient.data.ChannelType
import io.hirotaka.discordbotclient.data.DiscordActivity
import io.hirotaka.discordbotclient.data.DiscordChannel
import io.hirotaka.discordbotclient.data.DiscordGuild
import io.hirotaka.discordbotclient.data.DiscordGuildMember
import io.hirotaka.discordbotclient.data.DiscordMentionHelper
import io.hirotaka.discordbotclient.data.DiscordPermissions
import io.hirotaka.discordbotclient.data.DiscordPresence
import io.hirotaka.discordbotclient.data.DiscordRole
import io.hirotaka.discordbotclient.data.DiscordTimestamp
import io.hirotaka.discordbotclient.data.DiscordUser
import io.hirotaka.discordbotclient.data.GuildSnapshot
import io.hirotaka.discordbotclient.data.MentionTriggerType
import io.hirotaka.discordbotclient.data.PermissionOverwrite
import io.hirotaka.discordbotclient.data.UserFlags
import io.hirotaka.discordbotclient.data.formatActivitySummary
import io.hirotaka.discordbotclient.data.normalizeBotToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DiscordModelsTest {
    @Test
    fun normalizeBotTokenStripsPrefixAndWhitespace() {
        assertEquals("abc.def.ghi", normalizeBotToken("  Bot abc.def.ghi  "))
        assertEquals("abc.def.ghi", normalizeBotToken("bot abc.def.ghi"))
        assertEquals("abc.def.ghi", normalizeBotToken("abc.def.ghi"))
        assertEquals("", normalizeBotToken("   "))
    }

    @Test
    fun guildInitialsAndIconUrl() {
        val g = DiscordGuild(id = "123", name = "Cool Bot Hub", icon = "a_hash123")
        assertEquals("CBH", g.initials)
        assertTrue(g.iconUrl(128)!!.endsWith("/icons/123/a_hash123.gif?size=128"))
    }

    @Test
    fun userVerifiedBotAndAvatarFallback() {
        val verifiedBot = DiscordUser(
            id = "4194304",
            username = "MyBot",
            bot = true,
            publicFlags = UserFlags.VERIFIED_BOT,
        )
        assertTrue(verifiedBot.isVerifiedBot)
        assertTrue(verifiedBot.avatarUrl().contains("/embed/avatars/"))

        val normalUser = DiscordUser(id = "10", username = "Alice", bot = false)
        assertFalse(normalUser.isVerifiedBot)
        assertEquals("@Alice", normalUser.tag)
    }

    @Test
    fun timestampParsingAndActivitySummary() {
        assertNotNull(DiscordTimestamp.parseMillis("2026-12-21T10:30:00.123456+00:00"))
        assertNotNull(DiscordTimestamp.parseMillis("2026-12-21T10:30:00Z"))
        val p = DiscordPresence(
            status = "online",
            activities = listOf(DiscordActivity(name = "chess", type = ActivityTypeOptions.PLAYING)),
        )
        assertEquals("Playing chess", formatActivitySummary(p))
    }

    @Test
    fun channelPermissionsHideAndLockWorkCorrectly() {
        val guildId = "100"
        val botId = "999"
        val everyoneRole = DiscordRole(
            id = guildId,
            name = "@everyone",
            permissions = (DiscordPermissions.VIEW_CHANNEL or DiscordPermissions.SEND_MESSAGES).toString(),
        )
        val hiddenChannel = DiscordChannel(
            id = "201",
            type = ChannelType.GUILD_TEXT,
            name = "secret-admin",
            permissionOverwrites = listOf(
                PermissionOverwrite(
                    id = guildId,
                    type = 0,
                    deny = DiscordPermissions.VIEW_CHANNEL.toString(),
                )
            ),
        )
        val readOnlyChannel = DiscordChannel(
            id = "202",
            type = ChannelType.GUILD_TEXT,
            name = "rules",
            permissionOverwrites = listOf(
                PermissionOverwrite(
                    id = guildId,
                    type = 0,
                    deny = DiscordPermissions.SEND_MESSAGES.toString(),
                )
            ),
        )
        val snap = GuildSnapshot(
            guild = DiscordGuild(id = guildId, name = "Test"),
            channels = listOf(hiddenChannel, readOnlyChannel),
            roles = listOf(everyoneRole),
            members = mapOf(botId to DiscordGuildMember(user = DiscordUser(id = botId, username = "Bot", bot = true))),
        )
        assertFalse(DiscordPermissions.canViewChannel(botId, snap, hiddenChannel))
        assertTrue(DiscordPermissions.canViewChannel(botId, snap, readOnlyChannel))
        assertFalse(DiscordPermissions.canSendMessages(botId, snap, readOnlyChannel))
    }

    @Test
    fun mentionAndChannelTriggerResolution() {
        val guildId = "100"
        val user = DiscordUser(id = "555", username = "Hirotaka")
        val ch = DiscordChannel(id = "777", type = ChannelType.GUILD_TEXT, name = "general")
        val snap = GuildSnapshot(
            guild = DiscordGuild(id = guildId, name = "Test"),
            channels = listOf(ch),
            members = mapOf(user.id to DiscordGuildMember(user = user)),
        )
        val trigAt = DiscordMentionHelper.findActiveTrigger("Hello @hir")
        assertNotNull(trigAt)
        assertEquals(MentionTriggerType.USER_OR_ROLE, trigAt!!.type)
        val resolved = DiscordMentionHelper.resolveOutgoingMentions("Hi @Hirotaka check #general", snap, null)
        assertEquals("Hi <@555> check <#777>", resolved)
    }
}

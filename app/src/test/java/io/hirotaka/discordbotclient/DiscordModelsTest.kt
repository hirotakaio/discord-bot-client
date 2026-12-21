package io.hirotaka.discordbotclient

import io.hirotaka.discordbotclient.data.ActivityTypeOptions
import io.hirotaka.discordbotclient.data.DiscordActivity
import io.hirotaka.discordbotclient.data.DiscordGuild
import io.hirotaka.discordbotclient.data.DiscordPresence
import io.hirotaka.discordbotclient.data.DiscordTimestamp
import io.hirotaka.discordbotclient.data.DiscordUser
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
}

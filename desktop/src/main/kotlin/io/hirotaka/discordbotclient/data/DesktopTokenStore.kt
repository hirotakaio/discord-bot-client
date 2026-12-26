package io.hirotaka.discordbotclient.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
private data class DesktopStorePayload(
    val activeBotId: String? = null,
    val bots: List<SavedBotAccount> = emptyList(),
    val status: String = BotStatusOptions.ONLINE,
    val activityType: Int = ActivityTypeOptions.PLAYING,
    val activityText: String = "",
    val usePrivilegedIntents: Boolean = true,
)

class DesktopTokenStore {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }
    private val storeFile: File = File(System.getProperty("user.home"), ".discord-bot-client/config.json").apply {
        parentFile?.mkdirs()
    }

    private fun readPayload(): DesktopStorePayload {
        if (!storeFile.exists()) return DesktopStorePayload()
        return runCatching { json.decodeFromString<DesktopStorePayload>(storeFile.readText()) }
            .getOrDefault(DesktopStorePayload())
    }

    private fun writePayload(payload: DesktopStorePayload) {
        runCatching { storeFile.writeText(json.encodeToString(payload)) }
    }

    fun getSavedBots(): List<SavedBotAccount> = readPayload().bots

    fun getActiveBot(): SavedBotAccount? {
        val p = readPayload()
        return p.activeBotId?.let { id -> p.bots.firstOrNull { it.id == id } }
    }

    fun saveBot(account: SavedBotAccount) {
        val p = readPayload()
        val updated = p.bots.filterNot { it.id == account.id } + account
        writePayload(p.copy(activeBotId = account.id, bots = updated))
    }

    fun setActiveBotId(id: String?) {
        val p = readPayload()
        writePayload(p.copy(activeBotId = id))
    }

    fun getStatus(): String = readPayload().status
    fun getActivityType(): Int = readPayload().activityType
    fun getActivityText(): String = readPayload().activityText
    fun getUsePrivilegedIntents(): Boolean = readPayload().usePrivilegedIntents

    fun savePresence(status: String, type: Int, text: String) {
        val p = readPayload()
        writePayload(p.copy(status = status, activityType = type, activityText = text))
    }
}

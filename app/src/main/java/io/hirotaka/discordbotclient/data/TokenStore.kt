package io.hirotaka.discordbotclient.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class TokenStore(context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val prefs: SharedPreferences = createSecurePrefs(context)

    private fun createSecurePrefs(context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                "discord_bot_secure_store",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            )
        } catch (_: Exception) {
            context.getSharedPreferences("discord_bot_fallback_store", Context.MODE_PRIVATE)
        }
    }

    fun getSavedBots(): List<SavedBotAccount> {
        val raw = prefs.getString(KEY_SAVED_BOTS, null) ?: return emptyList()
        return try {
            json.decodeFromString<List<SavedBotAccount>>(raw)
                .sortedByDescending { it.savedAtMs }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveBot(account: SavedBotAccount) {
        val updated = getSavedBots()
            .filterNot { it.id == account.id }
            .toMutableList()
            .apply { add(0, account.copy(savedAtMs = System.currentTimeMillis())) }
        prefs.edit().putString(KEY_SAVED_BOTS, json.encodeToString(updated)).apply()
    }

    fun removeBot(botId: String) {
        val updated = getSavedBots().filterNot { it.id == botId }
        prefs.edit().putString(KEY_SAVED_BOTS, json.encodeToString(updated)).apply()
        if (getActiveBotId() == botId) {
            setActiveBotId(null)
        }
    }

    fun getActiveBotId(): String? = prefs.getString(KEY_ACTIVE_BOT_ID, null)

    fun setActiveBotId(botId: String?) {
        prefs.edit().apply {
            if (botId == null) remove(KEY_ACTIVE_BOT_ID) else putString(KEY_ACTIVE_BOT_ID, botId)
        }.apply()
    }

    fun getActiveBot(): SavedBotAccount? {
        val id = getActiveBotId() ?: return null
        return getSavedBots().firstOrNull { it.id == id }
    }

    fun getSavedDms(botId: String): List<SavedDmEntry> {
        val raw = prefs.getString("${KEY_SAVED_DMS}_$botId", null) ?: return emptyList()
        return try {
            json.decodeFromString<List<SavedDmEntry>>(raw)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveDm(botId: String, entry: SavedDmEntry) {
        val updated = getSavedDms(botId)
            .filterNot { it.channelId == entry.channelId }
            .toMutableList()
            .apply { add(0, entry) }
        prefs.edit().putString("${KEY_SAVED_DMS}_$botId", json.encodeToString(updated)).apply()
    }

    fun getUsePrivilegedIntents(): Boolean = prefs.getBoolean(KEY_USE_PRIVILEGED_INTENTS, true)

    fun setUsePrivilegedIntents(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_USE_PRIVILEGED_INTENTS, enabled).apply()
    }

    fun getSavedStatus(): String = prefs.getString(KEY_LAST_STATUS, BotStatusOptions.ONLINE) ?: BotStatusOptions.ONLINE

    fun setSavedStatus(status: String) {
        prefs.edit().putString(KEY_LAST_STATUS, status).apply()
    }

    fun getSavedActivityType(): Int = prefs.getInt(KEY_LAST_ACTIVITY_TYPE, ActivityTypeOptions.PLAYING)

    fun getSavedActivityText(): String = prefs.getString(KEY_LAST_ACTIVITY_TEXT, "") ?: ""

    fun setSavedActivity(type: Int, text: String) {
        prefs.edit()
            .putInt(KEY_LAST_ACTIVITY_TYPE, type)
            .putString(KEY_LAST_ACTIVITY_TEXT, text)
            .apply()
    }

    companion object {
        private const val KEY_SAVED_BOTS = "saved_bots"
        private const val KEY_ACTIVE_BOT_ID = "active_bot_id"
        private const val KEY_SAVED_DMS = "saved_dms"
        private const val KEY_USE_PRIVILEGED_INTENTS = "use_privileged_intents"
        private const val KEY_LAST_STATUS = "last_status"
        private const val KEY_LAST_ACTIVITY_TYPE = "last_activity_type"
        private const val KEY_LAST_ACTIVITY_TEXT = "last_activity_text"
    }
}

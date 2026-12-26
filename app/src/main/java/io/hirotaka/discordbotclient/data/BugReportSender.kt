package io.hirotaka.discordbotclient.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class BugAttachmentPart(
    val filename: String,
    val mimeType: String,
    val bytes: ByteArray,
)

object BugReportSender {
    private const val ENDPOINT = "https://formsubmit.co/ajax/jasperfiesta2@gmail.com"
    private const val ORIGIN_URL = "https://github.com"
    private const val REFERER_URL = "https://github.com/hirotakaio/discord-bot-client"
    private const val CLIENT_USER_AGENT =
        "Mozilla/5.0 (compatible; DiscordBotClient/1.2; +https://github.com/hirotakaio/discord-bot-client)"

    private val json = Json { ignoreUnknownKeys = true }

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    suspend fun sendDirect(
        title: String,
        description: String,
        diagnostics: String?,
        attachments: List<BugAttachmentPart> = emptyList(),
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanTitle = title.trim().ifBlank { "Discord Bot Client Issue" }
            val subject = "[Bug Report] $cleanTitle"
            val fullMessage = buildString {
                appendLine(description.trim().ifBlank { "(No description provided)" })
                if (!diagnostics.isNullOrBlank()) {
                    appendLine()
                    appendLine("--- Diagnostics ---")
                    appendLine(diagnostics.trim())
                }
            }

            val bodyBuilder = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("_subject", subject)
                .addFormDataPart("_captcha", "false")
                .addFormDataPart("_template", "table")
                .addFormDataPart("title", cleanTitle)
                .addFormDataPart("message", fullMessage)

            attachments.forEachIndexed { index, part ->
                val fieldName = if (index == 0) "attachment" else "attachment_$index"
                val mediaType = part.mimeType.toMediaTypeOrNull() ?: "application/octet-stream".toMediaTypeOrNull()
                bodyBuilder.addFormDataPart(
                    fieldName,
                    part.filename,
                    part.bytes.toRequestBody(mediaType),
                )
            }

            val request = Request.Builder()
                .url(ENDPOINT)
                .header("Accept", "application/json")
                .header("Origin", ORIGIN_URL)
                .header("Referer", REFERER_URL)
                .header("User-Agent", CLIENT_USER_AGENT)
                .post(bodyBuilder.build())
                .build()

            client.newCall(request).execute().use { resp ->
                val rawBody = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    error("Submission failed (HTTP ${resp.code}): ${rawBody.take(200)}")
                }
                val parsed = runCatching { json.parseToJsonElement(rawBody).jsonObject }.getOrNull()
                    ?: error("Unexpected server response: ${rawBody.take(180)}")
                val successPrimitive = parsed["success"]?.jsonPrimitive
                val isSuccess = successPrimitive?.booleanOrNull
                    ?: successPrimitive?.contentOrNull.equals("true", ignoreCase = true)
                if (!isSuccess) {
                    val serverMessage = parsed["message"]?.jsonPrimitive?.contentOrNull
                        ?: "Bug report service rejected the submission."
                    error(serverMessage)
                }
            }
        }
    }
}

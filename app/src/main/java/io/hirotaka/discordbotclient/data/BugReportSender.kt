package io.hirotaka.discordbotclient.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
            val subject = "[Bug Report] ${title.trim().ifBlank { "Discord Bot Client Issue" }}"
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
                .addFormDataPart("title", title.trim().ifBlank { "Bug Report" })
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
                .header("User-Agent", DISCORD_USER_AGENT)
                .post(bodyBuilder.build())
                .build()

            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val err = resp.body?.string().orEmpty().take(200)
                    error("Submission failed (HTTP ${resp.code}): $err")
                }
            }
        }
    }
}

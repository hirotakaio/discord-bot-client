package io.hirotaka.discordbotclient.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.Dns
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.InetAddress
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

data class BugAttachmentPart(
    val filename: String,
    val mimeType: String,
    val bytes: ByteArray,
)

object BugReportSender {
    private const val ENDPOINT = "https://api.web3forms.com/submit"
    private const val ACCESS_KEY = "e1057c46-9625-4053-a0c8-f585f0ba1e20"
    private const val ORIGIN_URL = "https://github.com"
    private const val REFERER_URL = "https://github.com/hirotakaio/discord-bot-client"
    private const val CLIENT_USER_AGENT = "DiscordBotClient/1.2.2"

    private val json = Json { ignoreUnknownKeys = true }

    private val bootstrapClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private fun resolveViaDoh(hostname: String): List<InetAddress> {
        val urls = listOf(
            "https://1.1.1.1/dns-query?name=$hostname&type=A",
            "https://dns.google/resolve?name=$hostname&type=A",
        )
        for (dohUrl in urls) {
            val resolved = runCatching {
                val req = Request.Builder()
                    .url(dohUrl)
                    .header("Accept", "application/dns-json")
                    .build()
                bootstrapClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use emptyList()
                    val body = resp.body?.string().orEmpty()
                    val root = json.parseToJsonElement(body).jsonObject
                    val answers = root["Answer"]?.jsonArray ?: return@use emptyList()
                    answers.mapNotNull { el ->
                        val obj = el.jsonObject
                        val type = obj["type"]?.jsonPrimitive?.contentOrNull
                        val data = obj["data"]?.jsonPrimitive?.contentOrNull
                        if (type == "1" && !data.isNullOrBlank()) {
                            runCatching { InetAddress.getByName(data) }.getOrNull()
                        } else {
                            null
                        }
                    }
                }
            }.getOrDefault(emptyList())
            if (resolved.isNotEmpty()) return resolved
        }
        return emptyList()
    }

    private val fallbackDns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> {
            val system = runCatching { Dns.SYSTEM.lookup(hostname) }.getOrNull()
            if (!system.isNullOrEmpty()) return system
            val doh = resolveViaDoh(hostname)
            if (doh.isNotEmpty()) return doh
            throw UnknownHostException("Unable to reach the bug report server. Check your internet connection and try again.")
        }
    }

    private val client by lazy {
        OkHttpClient.Builder()
            .dns(fallbackDns)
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

            val requestBody = if (attachments.isEmpty()) {
                val payload = buildJsonObject {
                    put("access_key", ACCESS_KEY)
                    put("subject", subject)
                    put("from_name", "Discord Bot Client")
                    put("title", cleanTitle)
                    put("message", fullMessage)
                    put("botcheck", "")
                }.toString()
                payload.toRequestBody("application/json; charset=utf-8".toMediaType())
            } else {
                val bodyBuilder = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("access_key", ACCESS_KEY)
                    .addFormDataPart("subject", subject)
                    .addFormDataPart("from_name", "Discord Bot Client")
                    .addFormDataPart("title", cleanTitle)
                    .addFormDataPart("message", fullMessage)
                    .addFormDataPart("botcheck", "")

                attachments.forEachIndexed { index, part ->
                    val fieldName = if (index == 0) "attachment" else "attachment_$index"
                    val mediaType = part.mimeType.toMediaTypeOrNull() ?: "application/octet-stream".toMediaTypeOrNull()
                    bodyBuilder.addFormDataPart(
                        fieldName,
                        part.filename,
                        part.bytes.toRequestBody(mediaType),
                    )
                }
                bodyBuilder.build()
            }

            val request = Request.Builder()
                .url(ENDPOINT)
                .header("Accept", "application/json")
                .header("Origin", ORIGIN_URL)
                .header("Referer", REFERER_URL)
                .header("User-Agent", CLIENT_USER_AGENT)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { resp ->
                val rawBody = resp.body?.string().orEmpty()
                val parsed = runCatching { json.parseToJsonElement(rawBody).jsonObject }.getOrNull()
                if (parsed == null) {
                    if (!resp.isSuccessful) {
                        error("Bug report service error (HTTP ${resp.code}). Please try again later.")
                    }
                    val finalUrl = resp.request.url.toString()
                    val looksLikeSuccess = finalUrl.contains("web3forms.com/success", ignoreCase = true) ||
                        (rawBody.contains("web3forms", ignoreCase = true) && (
                            rawBody.contains("thank you", ignoreCase = true) ||
                                rawBody.contains("submitted", ignoreCase = true) ||
                                rawBody.contains("success", ignoreCase = true)
                            ))
                    if (looksLikeSuccess) {
                        return@use
                    }
                    error("Unexpected response from bug report service (HTTP ${resp.code}). Please try again.")
                }
                val successPrimitive = parsed["success"]?.jsonPrimitive
                val isSuccess = successPrimitive?.booleanOrNull
                    ?: successPrimitive?.contentOrNull.equals("true", ignoreCase = true)
                if (!resp.isSuccessful || !isSuccess) {
                    val serverMessage = parsed["message"]?.jsonPrimitive?.contentOrNull
                        ?: "Submission failed (HTTP ${resp.code})."
                    error(serverMessage)
                }
            }
        }
    }
}

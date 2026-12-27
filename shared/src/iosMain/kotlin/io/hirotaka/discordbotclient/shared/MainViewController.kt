package io.hirotaka.discordbotclient.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.ComposeUIViewController
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import platform.Foundation.HTTPBody
import platform.Foundation.HTTPMethod
import platform.Foundation.NSData
import platform.Foundation.NSHTTPURLResponse
import platform.Foundation.NSMutableURLRequest
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSURLSession
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataTaskWithRequest
import platform.Foundation.dataUsingEncoding
import platform.Foundation.setValue
import platform.UIKit.UIViewController
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

private const val IOS_BUG_REPORT_ENDPOINT = "https://api.web3forms.com/submit"
private const val IOS_BUG_REPORT_KEY = "e1057c46-9625-4053-a0c8-f585f0ba1e20"
private const val IOS_ORIGIN_URL = "https://github.com"
private const val IOS_REFERER_URL = "https://github.com/hirotakaio/discord-bot-client"
private val iosJson = Json { ignoreUnknownKeys = true }

fun MainViewController(): UIViewController = ComposeUIViewController {
    IosDiscordBotApp()
}

@OptIn(BetaInteropApi::class, ExperimentalForeignApi::class)
private fun sendIosBugReport(
    title: String,
    description: String,
    onResult: (Boolean, String) -> Unit,
) {
    val url = NSURL.URLWithString(IOS_BUG_REPORT_ENDPOINT)
    if (url == null) {
        onResult(false, "Invalid bug report endpoint.")
        return
    }
    val cleanTitle = title.trim().ifBlank { "Discord Bot Client Issue" }
    val cleanDesc = description.trim().ifBlank { "(No description provided)" }
    val payload = buildJsonObject {
        put("access_key", IOS_BUG_REPORT_KEY)
        put("subject", "[Bug Report] $cleanTitle")
        put("from_name", "Discord Bot Client")
        put("title", cleanTitle)
        put("message", "$cleanDesc\n\n--- Diagnostics ---\nPlatform: iOS")
        put("botcheck", "")
    }.toString()

    val request = NSMutableURLRequest.requestWithURL(url)
    request.HTTPMethod = "POST"
    request.setValue("application/json", forHTTPHeaderField = "Content-Type")
    request.setValue("application/json", forHTTPHeaderField = "Accept")
    request.setValue(IOS_ORIGIN_URL, forHTTPHeaderField = "Origin")
    request.setValue(IOS_REFERER_URL, forHTTPHeaderField = "Referer")
    request.setValue("DiscordBotClient/1.2.2", forHTTPHeaderField = "User-Agent")
    val bodyStr = NSString.create(string = payload)
    request.HTTPBody = bodyStr.dataUsingEncoding(NSUTF8StringEncoding)

    val task = NSURLSession.sharedSession.dataTaskWithRequest(
        request = request,
        completionHandler = { data, response, error ->
        dispatch_async(dispatch_get_main_queue()) {
            if (error != null) {
                onResult(false, error.localizedDescription)
                return@dispatch_async
            }
            val httpResp = response as? NSHTTPURLResponse
            val code = httpResp?.statusCode ?: 0L
            val raw = data?.let { d: NSData ->
                NSString.create(data = d, encoding = NSUTF8StringEncoding)?.toString()
            }.orEmpty()
            val parsed = runCatching { iosJson.parseToJsonElement(raw).jsonObject }.getOrNull()
            if (parsed == null) {
                val finalUrl = httpResp?.URL?.absoluteString.orEmpty()
                val looksLikeSuccess = code in 200L..299L && (
                    finalUrl.contains("web3forms.com/success", ignoreCase = true) ||
                        (raw.contains("web3forms", ignoreCase = true) && (
                            raw.contains("thank you", ignoreCase = true) ||
                                raw.contains("submitted", ignoreCase = true) ||
                                raw.contains("success", ignoreCase = true)
                            ))
                    )
                if (looksLikeSuccess) {
                    onResult(true, "Bug report sent directly to the developer! Thank you.")
                } else {
                    onResult(false, "Bug report service error (HTTP $code). Please try again later.")
                }
                return@dispatch_async
            }
            val successPrimitive = parsed["success"]?.jsonPrimitive
            val ok = successPrimitive?.booleanOrNull
                ?: successPrimitive?.contentOrNull.equals("true", ignoreCase = true)
            if (code in 200L..299L && ok) {
                onResult(true, "Bug report sent directly to the developer! Thank you.")
            } else {
                val msg = parsed["message"]?.jsonPrimitive?.contentOrNull
                    ?: "Submission failed (HTTP $code)."
                onResult(false, msg)
            }
        }
        },
    )
    task.resume()
}

@Composable
private fun IosDiscordBotApp() {
    var token by remember { mutableStateOf("") }
    var showBugReport by remember { mutableStateOf(false) }
    var bugTitle by remember { mutableStateOf("") }
    var bugDesc by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF5865F2),
            background = Color(0xFF1E1F22),
            surface = Color(0xFF2B2D31),
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1E1F22))
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xD923252C), Color(0xCC181A20))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (showBugReport) "Report Bug" else "Discord Bot Client (iOS)",
                    color = Color(0xFFF2F3F5),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )

                if (!showBugReport) {
                    Text(
                        text = "Paste your Discord Bot Token to connect.",
                        color = Color(0xFFB5BAC1),
                        fontSize = 13.5.sp,
                    )
                    OutlinedTextField(
                        value = token,
                        onValueChange = { token = it },
                        label = { Text("Bot Token") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            notice = null
                            showBugReport = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF383A40)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Settings: Report Bug", color = Color.White)
                    }
                } else {
                    Text(
                        text = "Sent directly to the developer — no email app needed.",
                        color = Color(0xFF949BA4),
                        fontSize = 12.sp,
                    )
                    OutlinedTextField(
                        value = bugTitle,
                        onValueChange = { bugTitle = it },
                        label = { Text("Bug Summary") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = bugDesc,
                        onValueChange = { bugDesc = it },
                        label = { Text("Detailed Description") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    notice?.let {
                        Text(
                            text = it,
                            color = if (isError) Color(0xFFF23F43) else Color(0xFF23A55A),
                            fontSize = 12.5.sp,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showBugReport = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF383A40)),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Back", color = Color.White)
                        }
                        Button(
                            onClick = {
                                if (isSending) return@Button
                                isSending = true
                                notice = null
                                sendIosBugReport(bugTitle, bugDesc) { ok, message ->
                                    isSending = false
                                    isError = !ok
                                    notice = message
                                    if (ok) {
                                        bugTitle = ""
                                        bugDesc = ""
                                    }
                                }
                            },
                            enabled = !isSending && (bugTitle.isNotBlank() || bugDesc.isNotBlank()),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5865F2)),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(if (isSending) "Sending..." else "Report Bug", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

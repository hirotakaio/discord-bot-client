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
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController = ComposeUIViewController {
    IosDiscordBotApp()
}

@Composable
private fun IosDiscordBotApp() {
    var token by remember { mutableStateOf("") }
    var showBugReport by remember { mutableStateOf(false) }
    var bugTitle by remember { mutableStateOf("") }
    var bugDesc by remember { mutableStateOf("") }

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
                        onClick = { showBugReport = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF383A40)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Settings: Report Bug", color = Color.White)
                    }
                } else {
                    Text(
                        text = "Emails directly to jasperfiesta2@gmail.com",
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
                                val url = NSURL.URLWithString("mailto:jasperfiesta2@gmail.com?subject=Bug%20Report")
                                if (url != null) {
                                    UIApplication.sharedApplication.openURL(url)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5865F2)),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Report Bug", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

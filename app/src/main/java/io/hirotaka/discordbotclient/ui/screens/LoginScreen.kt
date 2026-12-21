package io.hirotaka.discordbotclient.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.hirotaka.discordbotclient.data.SavedBotAccount
import io.hirotaka.discordbotclient.ui.components.AppBotBadge
import io.hirotaka.discordbotclient.ui.components.DiscordBotEmblem
import io.hirotaka.discordbotclient.ui.components.UserAvatar
import io.hirotaka.discordbotclient.ui.theme.DiscordColors

@Composable
fun LoginScreen(
    savedBots: List<SavedBotAccount>,
    isLoggingIn: Boolean,
    errorMessage: String?,
    onLoginWithToken: (String, Boolean) -> Unit,
    onSelectSavedBot: (SavedBotAccount) -> Unit,
    onRemoveSavedBot: (String) -> Unit,
    onClearError: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var tokenInput by remember { mutableStateOf("") }
    var showToken by remember { mutableStateOf(false) }
    var rememberBot by remember { mutableStateOf(true) }
    var showHelp by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1B2E),
                        DiscordColors.BackgroundRail,
                        DiscordColors.BackgroundRail,
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        // Decorative blurple orb backdrop similar to Discord auth screens
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(DiscordColors.Blurple.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(size.width * 0.5f, 0f),
                    radius = size.width * 0.85f,
                ),
                center = Offset(size.width * 0.5f, 0f),
                radius = size.width * 0.85f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(DiscordColors.Fuchsia.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.9f, size.height * 0.85f),
                    radius = size.width * 0.6f,
                ),
                center = Offset(size.width * 0.9f, size.height * 0.85f),
                radius = size.width * 0.6f,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))

            DiscordBotEmblem(size = 76.dp)

            Spacer(Modifier.height(18.dp))

            Text(
                text = "Welcome back!",
                color = DiscordColors.TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Sign in with your Discord bot token to chat, monitor servers, and manage presence.",
                color = DiscordColors.TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(24.dp))

            // Main Auth Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(DiscordColors.BackgroundChat)
                    .border(1.dp, DiscordColors.Divider.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .padding(18.dp),
            ) {
                Text(
                    text = "BOT TOKEN *",
                    color = DiscordColors.TextSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = {
                        tokenInput = it
                        if (errorMessage != null) onClearError()
                    },
                    placeholder = {
                        Text(
                            text = "Paste your Discord bot token",
                            color = DiscordColors.TextMuted,
                            fontSize = 14.sp,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = DiscordColors.TextMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    clipboard.getText()?.text?.let {
                                        tokenInput = it.trim()
                                        if (errorMessage != null) onClearError()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentPaste,
                                    contentDescription = "Paste token",
                                    tint = DiscordColors.TextSecondary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            IconButton(onClick = { showToken = !showToken }) {
                                Icon(
                                    imageVector = if (showToken) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showToken) "Hide token" else "Show token",
                                    tint = DiscordColors.TextSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { if (!isLoggingIn) onLoginWithToken(tokenInput, rememberBot) }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DiscordColors.BackgroundRail,
                        unfocusedContainerColor = DiscordColors.BackgroundRail,
                        focusedBorderColor = DiscordColors.Blurple,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = DiscordColors.TextPrimary,
                        unfocusedTextColor = DiscordColors.TextPrimary,
                        cursorColor = DiscordColors.Blurple,
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                AnimatedVisibility(visible = errorMessage != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(DiscordColors.Red.copy(alpha = 0.16f))
                            .border(1.dp, DiscordColors.RedBright.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = DiscordColors.RedBright,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = errorMessage.orEmpty(),
                            color = Color(0xFFFFB3B5),
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = DiscordColors.Green,
                            modifier = Modifier.size(16.dp),
                        )
                        Column {
                            Text(
                                text = "Remember bot on this device",
                                color = DiscordColors.TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = "Encrypted locally with Android Keystore",
                                color = DiscordColors.TextMuted,
                                fontSize = 11.sp,
                            )
                        }
                    }
                    Switch(
                        checked = rememberBot,
                        onCheckedChange = { rememberBot = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = DiscordColors.Blurple,
                            uncheckedThumbColor = DiscordColors.TextMuted,
                            uncheckedTrackColor = DiscordColors.BackgroundRail,
                        ),
                    )
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = { onLoginWithToken(tokenInput, rememberBot) },
                    enabled = !isLoggingIn && tokenInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DiscordColors.Blurple,
                        contentColor = Color.White,
                        disabledContainerColor = DiscordColors.Blurple.copy(alpha = 0.45f),
                        disabledContentColor = Color.White.copy(alpha = 0.7f),
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    if (isLoggingIn) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.2.dp,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Connecting...", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    } else {
                        Text("Log In with Bot Token", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showHelp = !showHelp }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "How do I get a Discord bot token?",
                        color = DiscordColors.TextLink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Icon(
                        imageVector = if (showHelp) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = DiscordColors.TextLink,
                        modifier = Modifier.size(18.dp),
                    )
                }

                AnimatedVisibility(visible = showHelp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(DiscordColors.BackgroundSidebar)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = "1. Open discord.com/developers/applications and select your bot app.",
                            color = DiscordColors.TextSecondary,
                            fontSize = 12.5.sp,
                        )
                        Text(
                            text = "2. Open the Bot tab and click \"Reset Token\" to copy your token.",
                            color = DiscordColors.TextSecondary,
                            fontSize = 12.5.sp,
                        )
                        Text(
                            text = "3. Enable Message Content Intent & Server Members Intent for full message history and member lists.",
                            color = DiscordColors.TextSecondary,
                            fontSize = 12.5.sp,
                        )
                        Text(
                            text = "4. Paste the token above (with or without the \"Bot \" prefix).",
                            color = DiscordColors.TextSecondary,
                            fontSize = 12.5.sp,
                        )
                    }
                }
            }

            if (savedBots.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "SAVED BOTS",
                    color = DiscordColors.TextMuted,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, bottom = 8.dp),
                )

                savedBots.forEach { bot ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DiscordColors.BackgroundSidebar)
                            .border(1.dp, DiscordColors.Divider.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable(enabled = !isLoggingIn) { onSelectSavedBot(bot) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UserAvatar(
                            imageUrl = bot.avatarUrl,
                            fallbackInitials = bot.username.take(2),
                            size = 42.dp,
                            status = "online",
                            statusCutoutColor = DiscordColors.BackgroundSidebar,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = bot.username,
                                    color = DiscordColors.TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                AppBotBadge()
                            }
                            Text(
                                text = "ID: ${bot.id}",
                                color = DiscordColors.TextMuted,
                                fontSize = 11.5.sp,
                                fontFamily = FontFamily.Monospace,
                            )
                        }
                        IconButton(onClick = { onRemoveSavedBot(bot.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove saved bot",
                                tint = DiscordColors.TextMuted,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Connects directly to Discord API v10 & Gateway. Tokens never leave your device except to authenticate with discord.com.",
                color = DiscordColors.TextMuted,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }
    }
}

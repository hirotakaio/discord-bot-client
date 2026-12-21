package io.hirotaka.discordbotclient.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object DiscordColors {
    val Blurple = Color(0xFF5865F2)
    val BlurpleHover = Color(0xFF4752C4)
    val BlurpleSoft = Color(0x265865F2)
    val BlurpleMention = Color(0x3D5865F2)
    val BlurpleText = Color(0xFFC9CDFB)

    val BackgroundRail = Color(0xFF1E1F22)
    val BackgroundSidebar = Color(0xFF2B2D31)
    val BackgroundChat = Color(0xFF313338)
    val BackgroundElevated = Color(0xFF232428)
    val BackgroundInput = Color(0xFF383A40)
    val BackgroundSelected = Color(0xFF404249)
    val BackgroundCard = Color(0xFF2B2D31)
    val BackgroundCode = Color(0xFF2B2D31)
    val BackgroundSpoiler = Color(0xFF1E1F22)
    val Divider = Color(0xFF3F4147)

    val TextPrimary = Color(0xFFF2F3F5)
    val TextMessage = Color(0xFFDBDEE1)
    val TextSecondary = Color(0xFFB5BAC1)
    val TextMuted = Color(0xFF949BA4)
    val TextLink = Color(0xFF00A8FC)

    val BackgroundProfile = Color(0xFF111214)
    val BackgroundSettingsGroup = Color(0xFF2B2D31)
    val ShimmerBase = Color(0xFF3A3C42)
    val ShimmerHighlight = Color(0xFF4C4F59)

    val Green = Color(0xFF23A55A)
    val Yellow = Color(0xFFF0B232)
    val Red = Color(0xFFDA373C)
    val RedBright = Color(0xFFF23F43)
    val GreyOffline = Color(0xFF80848E)
    val Streaming = Color(0xFF593695)
    val Fuchsia = Color(0xFFEB459E)

    fun statusColor(status: String?): Color = when (status) {
        "online" -> Green
        "idle" -> Yellow
        "dnd" -> RedBright
        "streaming" -> Streaming
        else -> GreyOffline
    }
}

private val DiscordDarkColorScheme = darkColorScheme(
    primary = DiscordColors.Blurple,
    onPrimary = Color.White,
    primaryContainer = DiscordColors.BlurpleHover,
    onPrimaryContainer = Color.White,
    secondary = DiscordColors.Green,
    onSecondary = Color.White,
    background = DiscordColors.BackgroundChat,
    onBackground = DiscordColors.TextPrimary,
    surface = DiscordColors.BackgroundSidebar,
    onSurface = DiscordColors.TextPrimary,
    surfaceVariant = DiscordColors.BackgroundInput,
    onSurfaceVariant = DiscordColors.TextSecondary,
    error = DiscordColors.RedBright,
    onError = Color.White,
    outline = DiscordColors.Divider,
)

private val DiscordTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        color = DiscordColors.TextPrimary,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = DiscordColors.TextPrimary,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = DiscordColors.TextPrimary,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        color = DiscordColors.TextPrimary,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        color = DiscordColors.TextPrimary,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        color = DiscordColors.TextSecondary,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.6.sp,
        color = DiscordColors.TextMuted,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        color = DiscordColors.TextMuted,
    ),
)

@Composable
fun DiscordBotTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DiscordDarkColorScheme,
        typography = DiscordTypography,
        content = content,
    )
}

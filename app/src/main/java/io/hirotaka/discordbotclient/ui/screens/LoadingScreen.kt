package io.hirotaka.discordbotclient.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.hirotaka.discordbotclient.ui.components.DiscordBotEmblem
import io.hirotaka.discordbotclient.ui.theme.DiscordColors

private val botTips = listOf(
    "You can long-press any message to reply, react, edit, or delete it.",
    "Use the + button inside any channel to send rich formatted Embed cards.",
    "Enable Message Content Intent in the Discord Developer Portal to see full live message text.",
    "Tap your bot's profile card at the bottom of the drawer to change its status and activity.",
    "Tokens are stored encrypted on your device using Android Keystore.",
)

@Composable
fun LoadingScreen(statusText: String) {
    val tip = remember { botTips.random() }
    val infinite = rememberInfiniteTransition(label = "discordSplash")

    val pulseScale by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "logoPulse",
    )

    val glowAlpha by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowAlpha",
    )

    val ringRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ringRot",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DiscordColors.BackgroundRail)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Subtle radial blurple ambient glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        DiscordColors.Blurple.copy(alpha = glowAlpha * 0.45f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width / 2f, size.height * 0.44f),
                    radius = size.minDimension * 0.58f,
                ),
                radius = size.minDimension * 0.58f,
                center = Offset(size.width / 2f, size.height * 0.44f),
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier.size(136.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    modifier = Modifier
                        .size(132.dp)
                        .rotate(ringRotation),
                ) {
                    drawArc(
                        color = DiscordColors.Blurple.copy(alpha = 0.18f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 3.dp.toPx()),
                    )
                    drawArc(
                        color = DiscordColors.Blurple,
                        startAngle = -90f,
                        sweepAngle = 105f,
                        useCenter = false,
                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                DiscordBotEmblem(
                    size = 92.dp,
                    modifier = Modifier.scale(pulseScale),
                )
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = "DISCORD BOT CLIENT",
                color = DiscordColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.6.sp,
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = statusText,
                color = DiscordColors.TextSecondary,
                fontSize = 13.5.sp,
                modifier = Modifier.alpha(0.85f),
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 36.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "DID YOU KNOW",
                color = DiscordColors.BlurpleText,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.0.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = tip,
                color = DiscordColors.TextMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

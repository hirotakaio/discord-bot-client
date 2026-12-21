package io.hirotaka.discordbotclient.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.hirotaka.discordbotclient.R
import io.hirotaka.discordbotclient.ui.components.TypingDotsIndicator
import io.hirotaka.discordbotclient.ui.theme.DiscordColors

private val botTips = listOf(
    "You can long-press any message to reply, react, edit, or delete it.",
    "Use the + button inside any channel to send rich formatted Embed cards.",
    "Enable Message Content Intent in the Discord Developer Portal to see full live message text.",
    "Tap your bot's profile card at the bottom of the drawer to open full Discord-style Settings.",
    "Tokens are stored encrypted on your device using Android Keystore.",
)

@Composable
fun LoadingScreen(statusText: String) {
    val tip = remember { botTips.random() }
    val infinite = rememberInfiniteTransition(label = "discordSplash")

    // Signature Discord gentle tumble / wobble spin animation
    val rotationZ by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 2400
                0f at 0 using FastOutSlowInEasing
                -14f at 300 using FastOutSlowInEasing
                16f at 700 using FastOutSlowInEasing
                360f at 1650 using FastOutSlowInEasing
                360f at 2400
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "clydeSpin",
    )

    val scale by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "clydeScale",
    )

    val floatY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "clydeFloat",
    )

    val glowAlpha by infinite.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowAlpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DiscordColors.BackgroundRail)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Subtle Discord Blurple ambient glow behind Clyde
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        DiscordColors.Blurple.copy(alpha = glowAlpha),
                        Color.Transparent,
                    ),
                    center = Offset(size.width / 2f, size.height * 0.46f),
                    radius = size.minDimension * 0.48f,
                ),
                radius = size.minDimension * 0.48f,
                center = Offset(size.width / 2f, size.height * 0.46f),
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
                modifier = Modifier
                    .size(120.dp)
                    .offset(y = floatY.dp)
                    .graphicsLayer {
                        this.rotationZ = rotationZ
                        scaleX = scale
                        scaleY = scale
                    },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_splash_logo),
                    contentDescription = "Discord Bot Client",
                    modifier = Modifier.size(120.dp),
                )
            }

            Spacer(Modifier.height(16.dp))

            TypingDotsIndicator(
                color = DiscordColors.TextPrimary.copy(alpha = 0.85f),
                dotSize = 6.dp,
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = statusText,
                color = DiscordColors.TextSecondary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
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
                color = DiscordColors.TextPrimary,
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

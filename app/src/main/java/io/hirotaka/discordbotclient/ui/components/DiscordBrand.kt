package io.hirotaka.discordbotclient.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import io.hirotaka.discordbotclient.R
import io.hirotaka.discordbotclient.ui.theme.DiscordColors

@Composable
fun DiscordBotEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    showBadgeBackground: Boolean = true,
) {
    if (showBadgeBackground) {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.28f))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF6D78FF),
                            DiscordColors.Blurple,
                            Color(0xFF404EED),
                        )
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_splash_logo),
                contentDescription = "Discord Bot Client",
                modifier = Modifier.size(size * 0.88f),
            )
        }
    } else {
        Image(
            painter = painterResource(id = R.drawable.ic_splash_logo),
            contentDescription = "Discord Bot Client",
            modifier = modifier.size(size),
        )
    }
}

@Composable
fun AppBotBadge(
    isVerified: Boolean = false,
    isWebhook: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val label = if (isWebhook) "WEBHOOK" else "APP"
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(DiscordColors.Blurple)
            .padding(horizontal = 4.dp, vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (isVerified && !isWebhook) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Verified",
                tint = Color.White,
                modifier = Modifier.size(10.dp),
            )
        }
        Text(
            text = label,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 11.sp,
            letterSpacing = 0.3.sp,
        )
    }
}

@Composable
fun UserAvatar(
    imageUrl: String?,
    fallbackInitials: String,
    size: Dp = 40.dp,
    status: String? = null,
    statusCutoutColor: Color = DiscordColors.BackgroundChat,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(DiscordColors.Blurple),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = fallbackInitials.take(2).uppercase(),
                color = Color.White,
                fontSize = (size.value * 0.38f).sp,
                fontWeight = FontWeight.Bold,
            )
            if (!imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = fallbackInitials,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        if (status != null) {
            val dotSize = (size * 0.32f).coerceIn(10.dp, 16.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 1.dp, y = 1.dp)
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(statusCutoutColor)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(DiscordColors.statusColor(status)),
            ) {
                if (status == "dnd") {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(width = dotSize * 0.45f, height = 2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(statusCutoutColor),
                    )
                } else if (status == "idle") {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = (-1).dp, y = (-1).dp)
                            .size(dotSize * 0.42f)
                            .clip(CircleShape)
                            .background(statusCutoutColor),
                    )
                } else if (status == "offline" || status == "invisible") {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(dotSize * 0.36f)
                            .clip(CircleShape)
                            .background(statusCutoutColor),
                    )
                }
            }
        }
    }
}

@Composable
fun StatusDot(
    status: String,
    size: Dp = 10.dp,
    borderColor: Color? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (borderColor != null) Modifier.border(1.5.dp, borderColor, CircleShape)
                else Modifier
            )
            .background(DiscordColors.statusColor(status)),
    )
}

@Composable
fun TypingDotsIndicator(
    color: Color = DiscordColors.TextPrimary,
    dotSize: Dp = 5.dp,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "typingDots")
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { index ->
            val phase by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 750, delayMillis = index * 140, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "dot_$index",
            )
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .offset(y = (-2.2f * phase).dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.45f + 0.55f * phase)),
            )
        }
    }
}

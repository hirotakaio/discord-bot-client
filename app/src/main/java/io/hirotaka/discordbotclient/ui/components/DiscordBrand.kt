package io.hirotaka.discordbotclient.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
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
                .background(DiscordColors.Blurple),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_splash_logo),
                contentDescription = "Discord Bot Client",
                modifier = Modifier.size(size * 1.16f),
            )
        }
    } else {
        Image(
            painter = painterResource(id = R.drawable.ic_splash_logo),
            contentDescription = "Discord Bot Client",
            modifier = modifier.size(size * 1.25f),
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
    borderWidth: Dp = 0.dp,
    borderColor: Color = Color.Transparent,
    modifier: Modifier = Modifier,
) {
    var imageLoaded by remember(imageUrl) { mutableStateOf(false) }
    var imageFailed by remember(imageUrl) { mutableStateOf(false) }
    val showFallback = imageUrl.isNullOrBlank() || imageFailed || !imageLoaded

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (borderWidth > 0.dp) {
                        Modifier
                            .clip(CircleShape)
                            .background(borderColor)
                            .padding(borderWidth)
                    } else Modifier
                )
                .clip(CircleShape)
                .background(DiscordColors.Blurple),
            contentAlignment = Alignment.Center,
        ) {
            if (showFallback) {
                if (fallbackInitials.isNotBlank()) {
                    Text(
                        text = fallbackInitials.take(2).uppercase(),
                        color = Color.White,
                        fontSize = (size.value * 0.36f).sp,
                        fontWeight = FontWeight.Bold,
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.ic_splash_logo),
                        contentDescription = null,
                        modifier = Modifier.size(size * 0.9f),
                    )
                }
            }
            if (!imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = fallbackInitials,
                    contentScale = ContentScale.Crop,
                    onSuccess = { imageLoaded = true; imageFailed = false },
                    onError = { imageFailed = true; imageLoaded = false },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        if (status != null) {
            val innerSize = (size * 0.30f).coerceIn(10.dp, 20.dp)
            val cutoutPad = (size * 0.065f).coerceIn(2.dp, 4.dp)
            val totalBadge = innerSize + cutoutPad * 2
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = cutoutPad * 0.35f, y = cutoutPad * 0.35f)
                    .size(totalBadge)
                    .clip(CircleShape)
                    .background(statusCutoutColor),
                contentAlignment = Alignment.Center,
            ) {
                StatusBadgeCanvas(
                    status = status,
                    cutoutColor = statusCutoutColor,
                    modifier = Modifier.size(innerSize),
                )
            }
        }
    }
}

@Composable
fun StatusDot(
    status: String,
    size: Dp = 10.dp,
    borderColor: Color? = null,
    cutoutColor: Color = DiscordColors.BackgroundSidebar,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (borderColor != null) Modifier.border(1.5.dp, borderColor, CircleShape)
                else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        StatusBadgeCanvas(
            status = status,
            cutoutColor = cutoutColor,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
fun StatusBadgeCanvas(
    status: String,
    cutoutColor: Color,
    modifier: Modifier = Modifier,
) {
    val fill = DiscordColors.statusColor(status)
    Canvas(modifier = modifier) {
        val d = size.minDimension
        val r = d / 2f
        val center = Offset(d / 2f, d / 2f)

        drawCircle(color = fill, radius = r, center = center)

        when (status) {
            "dnd" -> {
                val barW = d * 0.64f
                val barH = d * 0.22f
                drawRoundRect(
                    color = cutoutColor,
                    topLeft = Offset((d - barW) / 2f, (d - barH) / 2f),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barH / 2f, barH / 2f),
                )
            }
            "idle" -> {
                // Authentic Discord crescent moon cutout in top-left quadrant
                drawCircle(
                    color = cutoutColor,
                    radius = r * 0.66f,
                    center = Offset(d * 0.26f, d * 0.26f),
                )
            }
            "streaming" -> {
                val path = Path().apply {
                    moveTo(d * 0.36f, d * 0.26f)
                    lineTo(d * 0.74f, d * 0.50f)
                    lineTo(d * 0.36f, d * 0.74f)
                    close()
                }
                drawPath(path = path, color = Color.White)
            }
            "offline", "invisible" -> {
                drawCircle(
                    color = cutoutColor,
                    radius = r * 0.46f,
                    center = center,
                )
            }
        }
    }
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
                    animation = tween(durationMillis = 700, delayMillis = index * 140, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "dot_$index",
            )
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .offset(y = (-2.4f * phase).dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.4f + 0.6f * phase)),
            )
        }
    }
}

/**
 * Discord's iconic "wandering cubes" loading indicator used across the official client.
 */
@Composable
fun DiscordWanderingCubes(
    size: Dp = 32.dp,
    color: Color = DiscordColors.Blurple,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "wanderingCubes")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "cubeProgress",
    )

    val cubeSize = size * 0.34f
    val travel = size - cubeSize

    @Composable
    fun Cube(phaseOffset: Float) {
        val t = (progress + phaseOffset) % 1f
        val (tx, ty, rot, sc) = when {
            t < 0.25f -> {
                val p = FastOutSlowInEasing.transform(t / 0.25f)
                Quad(travel.value * p, 0f, -90f * p, 1f - 0.5f * p)
            }
            t < 0.5f -> {
                val p = FastOutSlowInEasing.transform((t - 0.25f) / 0.25f)
                Quad(travel.value, travel.value * p, -90f - 90f * p, 0.5f + 0.5f * p)
            }
            t < 0.75f -> {
                val p = FastOutSlowInEasing.transform((t - 0.5f) / 0.25f)
                Quad(travel.value * (1f - p), travel.value, -180f - 90f * p, 1f - 0.5f * p)
            }
            else -> {
                val p = FastOutSlowInEasing.transform((t - 0.75f) / 0.25f)
                Quad(0f, travel.value * (1f - p), -270f - 90f * p, 0.5f + 0.5f * p)
            }
        }
        Box(
            modifier = Modifier
                .size(cubeSize)
                .offset(x = tx.dp, y = ty.dp)
                .graphicsLayer {
                    rotationZ = rot
                    scaleX = sc
                    scaleY = sc
                }
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
    }

    Box(modifier = modifier.size(size)) {
        Cube(0f)
        Cube(0.5f)
    }
}

private data class Quad(val x: Float, val y: Float, val rot: Float, val scale: Float)

/**
 * Authentic Discord skeleton shimmer shown while messages are loading in a channel.
 */
@Composable
fun MessageListShimmer(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "msgShimmer")
    val translate by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1250
                -300f at 0 using FastOutSlowInEasing
                900f at 1250
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerX",
    )

    val brush = Brush.linearGradient(
        colors = listOf(
            DiscordColors.ShimmerBase,
            DiscordColors.ShimmerHighlight,
            DiscordColors.ShimmerBase,
        ),
        start = Offset(translate, 0f),
        end = Offset(translate + 280f, 0f),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        val patterns = listOf(
            listOf(0.88f, 0.62f),
            listOf(0.95f),
            listOf(0.76f, 0.90f, 0.45f),
            listOf(0.70f, 0.55f),
            listOf(0.85f),
            listOf(0.92f, 0.68f),
        )
        patterns.forEachIndexed { idx, lines ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(brush),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(if (idx % 2 == 0) 104.dp else 78.dp)
                                .height(13.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(brush),
                        )
                        Box(
                            modifier = Modifier
                                .width(42.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(brush),
                        )
                    }
                    lines.forEach { widthFraction ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(widthFraction)
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(brush),
                        )
                    }
                }
            }
        }
    }
}

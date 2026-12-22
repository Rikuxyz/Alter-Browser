package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AeroAccent
import com.example.core.AeroWallpaper
import com.example.core.BubbleMotion
import com.example.ui.theme.AeroCloseBottom
import com.example.ui.theme.AeroCloseLowerMid
import com.example.ui.theme.AeroCloseTop
import com.example.ui.theme.AeroCloseUpperMid
import com.example.ui.theme.AeroGelBlueBottom
import com.example.ui.theme.AeroGelBlueLowerMid
import com.example.ui.theme.AeroGelBlueTop
import com.example.ui.theme.AeroGelBlueUpperMid
import com.example.ui.theme.AeroGelGreenBottom
import com.example.ui.theme.AeroGelGreenLowerMid
import com.example.ui.theme.AeroGelGreenTop
import com.example.ui.theme.AeroGelGreenUpperMid
import com.example.ui.theme.AeroGelPearlBottom
import com.example.ui.theme.AeroGelPearlLowerMid
import com.example.ui.theme.AeroGelPearlTop
import com.example.ui.theme.AeroGelPearlUpperMid
import com.example.ui.theme.AeroGlassBody
import com.example.ui.theme.AeroGlassBorderInner
import com.example.ui.theme.AeroGlassBorderOuter
import com.example.ui.theme.AeroGlassTextShadow
import com.example.ui.theme.AeroInkPrimary
import com.example.ui.theme.AeroPrivateBottom
import com.example.ui.theme.AeroPrivateLowerMid
import com.example.ui.theme.AeroPrivateTop
import com.example.ui.theme.AeroPrivateUpperMid
import com.example.ui.theme.AeroSubtleLightShadow
import kotlin.math.PI
import kotlin.math.sin

enum class AeroGelVariant(
    val top: Color,
    val upperMid: Color,
    val lowerMid: Color,
    val bottom: Color,
    val border: Color,
    val contentColor: Color,
    val useLightShadow: Boolean
) {
    BLUE(
        top = AeroGelBlueTop,
        upperMid = AeroGelBlueUpperMid,
        lowerMid = AeroGelBlueLowerMid,
        bottom = AeroGelBlueBottom,
        border = Color(0xFF0A4382),
        contentColor = Color.White,
        useLightShadow = true
    ),
    GREEN(
        top = AeroGelGreenTop,
        upperMid = AeroGelGreenUpperMid,
        lowerMid = AeroGelGreenLowerMid,
        bottom = AeroGelGreenBottom,
        border = Color(0xFF165B0C),
        contentColor = Color.White,
        useLightShadow = true
    ),
    RED(
        top = AeroCloseTop,
        upperMid = AeroCloseUpperMid,
        lowerMid = AeroCloseLowerMid,
        bottom = AeroCloseBottom,
        border = Color(0xFF700D09),
        contentColor = Color.White,
        useLightShadow = true
    ),
    TEAL(
        top = AeroPrivateTop,
        upperMid = AeroPrivateUpperMid,
        lowerMid = AeroPrivateLowerMid,
        bottom = AeroPrivateBottom,
        border = Color(0xFF064440),
        contentColor = Color.White,
        useLightShadow = true
    ),
    PEARL(
        top = AeroGelPearlTop,
        upperMid = AeroGelPearlUpperMid,
        lowerMid = AeroGelPearlLowerMid,
        bottom = AeroGelPearlBottom,
        border = Color(0xFF6B99C2),
        contentColor = AeroInkPrimary,
        useLightShadow = false
    )
}

/**
 * Clean 50% vertical split-gloss brush matching classic Frutiger Aero gel surfaces.
 */
fun aeroSplitGlossBrush(
    top: Color,
    upperMid: Color,
    lowerMid: Color,
    bottom: Color
): Brush = Brush.verticalGradient(
    0.00f to top,
    0.495f to upperMid,
    0.50f to lowerMid,
    1.00f to bottom
)

/**
 * Builds the split-gloss title bar brush for the user's selected Aero accent color.
 */
fun aeroAccentTitleBrush(accent: AeroAccent, isPrivate: Boolean): Brush {
    return if (isPrivate) {
        aeroSplitGlossBrush(AeroPrivateTop, AeroPrivateUpperMid, AeroPrivateLowerMid, AeroPrivateBottom)
    } else {
        aeroSplitGlossBrush(
            Color(accent.topHex),
            Color(accent.upperMidHex),
            Color(accent.lowerMidHex),
            Color(accent.bottomHex)
        )
    }
}

/**
 * Luminous Frutiger Aero background scene supporting customizable wallpaper presets,
 * sunlight bokeh flare, layered smooth rolling hills, and floating translucent bubbles.
 * Respects system and user reduced-motion preferences.
 */
@Composable
fun AeroBackgroundScene(
    wallpaper: AeroWallpaper,
    bubbleMotion: BubbleMotion,
    reducedMotion: Boolean,
    isPrivate: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val shouldAnimate = !reducedMotion && bubbleMotion != BubbleMotion.STATIC
    val duration = if (bubbleMotion == BubbleMotion.SUBTLE) 28000 else 17000
    val bubbleAlphaScale = if (bubbleMotion == BubbleMotion.SUBTLE) 0.55f else 1f

    val infiniteTransition = if (shouldAnimate) {
        rememberInfiniteTransition(label = "aero_bubbles")
    } else null

    val phase = if (infiniteTransition != null) {
        val animated by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = duration, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bubble_phase"
        )
        animated
    } else 0.16f

    Box(modifier = modifier.fillMaxSize()) {
        when (wallpaper) {
            AeroWallpaper.CLASSIC_MEADOW -> {
                Image(
                    painter = painterResource(id = R.drawable.img_aero_wallpaper_1797950560166),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            AeroWallpaper.WATER_SPLASH -> {
                Image(
                    painter = painterResource(id = R.drawable.img_aero_banner_1797950562232),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            AeroWallpaper.AQUA_AURORA -> {
                LayeredAeroHillsCanvas(
                    skyColors = listOf(Color(0xFF0A66C2), Color(0xFF28B1E8), Color(0xFFA7F0FF)),
                    farHill = Color(0xFF42C78E),
                    midHill = Color(0xFF23AE72),
                    nearHill = Color(0xFF148A5A),
                    bokehColor = Color(0x66E0FFFF)
                )
            }
            AeroWallpaper.MINT_HORIZON -> {
                LayeredAeroHillsCanvas(
                    skyColors = listOf(Color(0xFF1784B8), Color(0xFF56D1DE), Color(0xFFD6FFE8)),
                    farHill = Color(0xFF7BE070),
                    midHill = Color(0xFF49C143),
                    nearHill = Color(0xFF269128),
                    bokehColor = Color(0x66FFFFE2)
                )
            }
            AeroWallpaper.GOLDEN_DAYLIGHT -> {
                LayeredAeroHillsCanvas(
                    skyColors = listOf(Color(0xFF1A78D4), Color(0xFF66BAFF), Color(0xFFFFF3C4)),
                    farHill = Color(0xFF8CD94B),
                    midHill = Color(0xFF59BF31),
                    nearHill = Color(0xFF2D911B),
                    bokehColor = Color(0x88FFF5C0)
                )
            }
        }

        // Subtle daylight aqua veil in Private mode
        if (isPrivate) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x520C7A72),
                                Color(0x2F169C92),
                                Color(0x40095853)
                            )
                        )
                    )
            )
        }

        // Floating translucent water bubbles & sunlit bokeh sheen
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x4AFFFCE0),
                        Color(0x1EFFFFFF),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.52f, h * 0.08f),
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = Offset(w * 0.52f, h * 0.08f)
            )

            if (bubbleMotion != BubbleMotion.STATIC) {
                val bubbles = listOf(
                    Triple(0.14f, 0.22f, 0.055f),
                    Triple(0.84f, 0.18f, 0.042f),
                    Triple(0.74f, 0.44f, 0.068f),
                    Triple(0.22f, 0.58f, 0.038f),
                    Triple(0.58f, 0.31f, 0.028f),
                    Triple(0.90f, 0.65f, 0.048f),
                    Triple(0.08f, 0.72f, 0.034f)
                )

                bubbles.forEachIndexed { index, (bx, baseY, rFrac) ->
                    val drift = (phase + index * 0.17f) % 1f
                    val sway = sin((drift * 2f * PI).toFloat()) * w * 0.025f
                    val cy = h * ((baseY - drift * 0.35f + 1.2f) % 1.0f)
                    val cx = w * bx + sway
                    val radius = w * rFrac

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.06f * bubbleAlphaScale),
                                Color(0xFFD9F4FF).copy(alpha = 0.18f * bubbleAlphaScale),
                                Color.White.copy(alpha = 0.36f * bubbleAlphaScale)
                            ),
                            center = Offset(cx - radius * 0.2f, cy - radius * 0.2f),
                            radius = radius
                        ),
                        radius = radius,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.55f * bubbleAlphaScale),
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.78f * bubbleAlphaScale),
                        radius = radius * 0.22f,
                        center = Offset(cx - radius * 0.34f, cy - radius * 0.34f)
                    )
                }
            }
        }

        content()
    }
}

/**
 * Smooth layered curved green hills + luminous sky Canvas wallpaper (no abrupt flat horizon).
 */
@Composable
private fun LayeredAeroHillsCanvas(
    skyColors: List<Color>,
    farHill: Color,
    midHill: Color,
    nearHill: Color,
    bokehColor: Color
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(colors = skyColors)
        )

        // Sunlight bokeh flare orbs
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(bokehColor, Color.Transparent),
                center = Offset(w * 0.72f, h * 0.18f),
                radius = w * 0.42f
            ),
            radius = w * 0.42f,
            center = Offset(w * 0.72f, h * 0.18f)
        )
        drawCircle(color = Color(0x28FFFFFF), radius = w * 0.08f, center = Offset(w * 0.25f, h * 0.24f))
        drawCircle(color = Color(0x20FFFFFF), radius = w * 0.11f, center = Offset(w * 0.80f, h * 0.34f))

        // Far rolling curved hill
        val farPath = Path().apply {
            moveTo(0f, h * 0.64f)
            cubicTo(w * 0.28f, h * 0.56f, w * 0.62f, h * 0.70f, w, h * 0.60f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = farPath,
            brush = Brush.verticalGradient(
                colors = listOf(farHill.copy(alpha = 0.92f), midHill),
                startY = h * 0.56f,
                endY = h
            )
        )

        // Mid rolling hill
        val midPath = Path().apply {
            moveTo(0f, h * 0.72f)
            cubicTo(w * 0.35f, h * 0.78f, w * 0.68f, h * 0.64f, w, h * 0.74f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = midPath,
            brush = Brush.verticalGradient(
                colors = listOf(midHill, nearHill),
                startY = h * 0.65f,
                endY = h
            )
        )

        // Near lush hill curve
        val nearPath = Path().apply {
            moveTo(0f, h * 0.82f)
            cubicTo(w * 0.26f, h * 0.75f, w * 0.72f, h * 0.88f, w, h * 0.80f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = nearPath,
            brush = Brush.verticalGradient(
                colors = listOf(farHill, nearHill),
                startY = h * 0.76f,
                endY = h
            )
        )
    }
}

/**
 * Dual-tone Frutiger Aero gel button split cleanly at 50% gradient height,
 * featuring a crisp 1dp top white highlight (inset 0 1px 0 white).
 */
@Composable
fun AeroSplitGlossButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: AeroGelVariant = AeroGelVariant.BLUE,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    cornerRadius: Dp = 9.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    testTag: String? = null
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .alpha(if (enabled) 1f else 0.52f)
            .shadow(elevation = 3.dp, shape = shape, clip = false)
            .clip(shape)
            .background(
                brush = aeroSplitGlossBrush(
                    top = variant.top,
                    upperMid = variant.upperMid,
                    lowerMid = variant.lowerMid,
                    bottom = variant.bottom
                )
            )
            .border(width = 1.dp, color = variant.border, shape = shape)
            .drawWithContent {
                drawContent()
                drawLine(
                    color = Color(0xCCFFFFFF),
                    start = Offset(cornerRadius.toPx() * 0.45f, 1.4.dp.toPx()),
                    end = Offset(size.width - cornerRadius.toPx() * 0.45f, 1.4.dp.toPx()),
                    strokeWidth = 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                role = Role.Button,
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = variant.contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = variant.contentColor,
                    fontWeight = FontWeight.SemiBold,
                    shadow = if (variant.useLightShadow) AeroSubtleLightShadow else null
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Glossy Frutiger Aero circular orb control (play/navigation style)
 * featuring a layered dome gradient and curved top crescent shine.
 */
@Composable
fun AeroGlossyOrb(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    visualSize: Dp = 40.dp,
    iconSize: Dp = 21.dp,
    variant: AeroGelVariant = AeroGelVariant.BLUE,
    enabled: Boolean = true,
    badgeText: String? = null,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .semantics { this.contentDescription = contentDescription }
            .alpha(if (enabled) 1f else 0.45f)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 24.dp, color = Color(0x8828A0FF)),
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(visualSize)
                .shadow(elevation = 4.dp, shape = CircleShape, clip = false)
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        0.00f to variant.top,
                        0.49f to variant.upperMid,
                        0.50f to variant.lowerMid,
                        1.00f to variant.bottom
                    )
                )
                .border(width = 1.dp, color = variant.border, shape = CircleShape)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x55FFFFFF), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.92f),
                            radius = size.width * 0.45f
                        ),
                        radius = size.width * 0.45f,
                        center = Offset(size.width * 0.5f, size.height * 0.92f)
                    )
                    drawOval(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xD8FFFFFF), Color(0x28FFFFFF)),
                            startY = size.height * 0.05f,
                            endY = size.height * 0.44f
                        ),
                        topLeft = Offset(size.width * 0.14f, size.height * 0.05f),
                        size = Size(size.width * 0.72f, size.height * 0.39f)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (badgeText != null) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = variant.contentColor,
                        fontWeight = FontWeight.Bold,
                        shadow = if (variant.useLightShadow) AeroSubtleLightShadow else null
                    ),
                    maxLines = 1
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = variant.contentColor,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}

/**
 * Translucent Frutiger Aero glass window frame with customizable accent split-gloss
 * title bar, explicit white caption glyphs, and inner white rim.
 */
@Composable
fun AeroGlassWindow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    isPrivate: Boolean = false,
    accent: AeroAccent = AeroAccent.AERO_BLUE,
    glassOpacity: Float = 0.87f,
    isMaximized: Boolean = false,
    showMinimize: Boolean = false,
    showMaximize: Boolean = false,
    onMinimize: (() -> Unit)? = null,
    onMaximize: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null,
    closeContentDescription: String = stringResource(R.string.action_close),
    leadingContent: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val outerShape = RoundedCornerShape(14.dp)
    val innerShape = RoundedCornerShape(13.dp)
    val titleBrush = aeroAccentTitleBrush(accent, isPrivate)
    val bodyColor = Color(0xFFEEF7FF).copy(alpha = glassOpacity.coerceIn(0.68f, 0.96f))

    Column(
        modifier = modifier
            .shadow(elevation = 10.dp, shape = outerShape, clip = false)
            .clip(outerShape)
            .border(width = 1.dp, color = AeroGlassBorderOuter, shape = outerShape)
            .padding(1.dp)
            .clip(innerShape)
            .border(width = 1.2.dp, color = AeroGlassBorderInner, shape = innerShape)
            .background(bodyColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(titleBrush)
                .drawWithContent {
                    drawContent()
                    drawLine(
                        color = Color(0xBBFFFFFF),
                        start = Offset(0f, 1.dp.toPx()),
                        end = Offset(size.width, 1.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = Color(0x66002850),
                        start = Offset(0f, size.height - 0.5.dp.toPx()),
                        end = Offset(size.width, size.height - 0.5.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        shadow = AeroGlassTextShadow
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFFEAF6FF),
                            shadow = AeroSubtleLightShadow
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (showMinimize && onMinimize != null) {
                AeroWindowCaptionButton(
                    kind = WindowCaptionKind.MINIMIZE,
                    contentDescription = stringResource(R.string.win_minimize),
                    onClick = onMinimize,
                    testTag = "window_minimize_button"
                )
            }
            if (showMaximize && onMaximize != null) {
                AeroWindowCaptionButton(
                    kind = if (isMaximized) WindowCaptionKind.RESTORE else WindowCaptionKind.MAXIMIZE,
                    contentDescription = stringResource(
                        if (isMaximized) R.string.win_restore else R.string.win_maximize
                    ),
                    onClick = onMaximize,
                    testTag = "window_maximize_button"
                )
            }
            if (onClose != null) {
                AeroWindowCaptionButton(
                    kind = WindowCaptionKind.CLOSE,
                    contentDescription = closeContentDescription,
                    onClick = onClose,
                    testTag = "window_close_button"
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF7FCFF).copy(alpha = (glassOpacity + 0.04f).coerceAtMost(0.97f)),
                            bodyColor
                        )
                    )
                )
        ) {
            content()
        }
    }
}

enum class WindowCaptionKind { MINIMIZE, MAXIMIZE, RESTORE, CLOSE }

@Composable
fun AeroWindowCaptionButton(
    kind: WindowCaptionKind,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val isClose = kind == WindowCaptionKind.CLOSE
    val capsuleShape = RoundedCornerShape(6.dp)
    val visualWidth = if (isClose) 36.dp else 30.dp
    val visualHeight = 26.dp

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .semantics { this.contentDescription = contentDescription }
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 22.dp, color = Color.White),
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(visualWidth)
                .height(visualHeight)
                .clip(capsuleShape)
                .background(
                    brush = if (isClose) {
                        aeroSplitGlossBrush(
                            AeroCloseTop,
                            AeroCloseUpperMid,
                            AeroCloseLowerMid,
                            AeroCloseBottom
                        )
                    } else {
                        Brush.verticalGradient(
                            0.00f to Color(0x66FFFFFF),
                            0.495f to Color(0x28FFFFFF),
                            0.50f to Color(0x18002850),
                            1.00f to Color(0x36003A70)
                        )
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (isClose) Color(0xFF7D110D) else Color(0x70FFFFFF),
                    shape = capsuleShape
                )
                .drawWithContent {
                    drawContent()
                    drawLine(
                        color = Color(0xB8FFFFFF),
                        start = Offset(2.dp.toPx(), 1.dp.toPx()),
                        end = Offset(size.width - 2.dp.toPx(), 1.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(12.dp)) {
                val strokeW = 2.dp.toPx()
                val shadowColor = Color(0x99001833)
                val off = 1.dp.toPx()

                when (kind) {
                    WindowCaptionKind.MINIMIZE -> {
                        val y = size.height * 0.78f
                        drawLine(
                            color = shadowColor,
                            start = Offset(1.dp.toPx(), y + off),
                            end = Offset(size.width - 1.dp.toPx(), y + off),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color.White,
                            start = Offset(1.dp.toPx(), y),
                            end = Offset(size.width - 1.dp.toPx(), y),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round
                        )
                    }
                    WindowCaptionKind.MAXIMIZE -> {
                        drawRoundRect(
                            color = shadowColor,
                            topLeft = Offset(1.dp.toPx(), 1.dp.toPx() + off),
                            size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                            cornerRadius = CornerRadius(1.dp.toPx()),
                            style = Stroke(width = 1.8.dp.toPx())
                        )
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                            size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                            cornerRadius = CornerRadius(1.dp.toPx()),
                            style = Stroke(width = 1.8.dp.toPx())
                        )
                    }
                    WindowCaptionKind.RESTORE -> {
                        drawRect(
                            color = Color(0xEEFFFFFF),
                            topLeft = Offset(3.5.dp.toPx(), 1.dp.toPx()),
                            size = Size(7.5.dp.toPx(), 7.5.dp.toPx()),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawRect(
                            color = Color.White,
                            topLeft = Offset(1.dp.toPx(), 3.5.dp.toPx()),
                            size = Size(7.5.dp.toPx(), 7.5.dp.toPx()),
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                    }
                    WindowCaptionKind.CLOSE -> {
                        val pad = 1.5.dp.toPx()
                        drawLine(
                            color = Color(0x994A0705),
                            start = Offset(pad, pad + off),
                            end = Offset(size.width - pad, size.height - pad + off),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color(0x994A0705),
                            start = Offset(size.width - pad, pad + off),
                            end = Offset(pad, size.height - pad + off),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color.White,
                            start = Offset(pad, pad),
                            end = Offset(size.width - pad, size.height - pad),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color.White,
                            start = Offset(size.width - pad, pad),
                            end = Offset(pad, size.height - pad),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AeroProgressBar(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp)
            .background(Color(0x55CFE8FC))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .fillMaxHeight()
                .background(
                    aeroSplitGlossBrush(
                        top = AeroGelGreenTop,
                        upperMid = Color(0xFF47C84F),
                        lowerMid = Color(0xFF1F9E4A),
                        bottom = Color(0xFF137338)
                    )
                )
        )
    }
}

@Composable
fun AeroFrostedCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    backgroundColor: Color = AeroGlassBody,
    borderColor: Color = Color(0x995B91C2),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .shadow(elevation = 3.dp, shape = shape, clip = false)
            .clip(shape)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .padding(1.dp)
            .clip(RoundedCornerShape((cornerRadius - 1.dp).coerceAtLeast(2.dp)))
            .border(
                width = 1.dp,
                color = Color(0xEEFFFFFF),
                shape = RoundedCornerShape((cornerRadius - 1.dp).coerceAtLeast(2.dp))
            )
            .background(backgroundColor)
    ) {
        content()
    }
}

@Composable
fun AeroGlossPill(
    text: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    variant: AeroGelVariant = AeroGelVariant.BLUE
) {
    val shape = CircleShape
    Row(
        modifier = modifier
            .clip(shape)
            .background(
                aeroSplitGlossBrush(
                    variant.top,
                    variant.upperMid,
                    variant.lowerMid,
                    variant.bottom
                )
            )
            .border(1.dp, variant.border, shape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = variant.contentColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = variant.contentColor,
                fontWeight = FontWeight.SemiBold,
                shadow = if (variant.useLightShadow) AeroSubtleLightShadow else null
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Intentionally luminous daylight Frutiger Aero Material 3 scheme (no dark minimal theme)
private val AeroLightColorScheme = lightColorScheme(
    primary = AeroTitleLowerMid,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5ECFF),
    onPrimaryContainer = AeroInkPrimary,
    secondary = AeroGrassDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8F3CE),
    onSecondaryContainer = Color(0xFF103F09),
    tertiary = AeroAquaGlow,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCFF6FA),
    onTertiaryContainer = Color(0xFF003B45),
    background = AeroSkyMid,
    onBackground = AeroInkPrimary,
    surface = AeroGlassBodyStrong,
    onSurface = AeroInkPrimary,
    surfaceVariant = Color(0xFFDCEEFF),
    onSurfaceVariant = AeroInkSecondary,
    outline = AeroGlassBorderOuter,
    outlineVariant = AeroGlassDivider,
    error = AeroErrorRed,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF5D0805)
)

val AeroShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun AlterBrowserTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AeroLightColorScheme,
        typography = AeroTypography,
        shapes = AeroShapes,
        content = content
    )
}

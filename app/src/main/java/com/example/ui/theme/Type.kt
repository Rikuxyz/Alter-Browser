package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// Humanist sans-serif typography reminiscent of Frutiger, Segoe UI, and Myriad (2004–2013)
val AeroDisplayFont = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val AeroBodyFont = FontFamily(
    Font(R.font.open_sans, FontWeight.Normal),
    Font(R.font.open_sans, FontWeight.Medium),
    Font(R.font.open_sans, FontWeight.SemiBold),
    Font(R.font.open_sans, FontWeight.Bold)
)

// Soft dark drop shadow used behind crisp white text placed on Aero glass title bars & buttons
val AeroGlassTextShadow = Shadow(
    color = AeroTextShadow,
    offset = Offset(0f, 1.5f),
    blurRadius = 3.5f
)

val AeroSubtleLightShadow = Shadow(
    color = AeroTextShadow,
    offset = Offset(0f, 1f),
    blurRadius = 2.5f
)

val AeroTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = AeroDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.25).sp,
        color = AeroInkPrimary
    ),
    headlineSmall = TextStyle(
        fontFamily = AeroDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp,
        color = AeroInkPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = AeroDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
        color = AeroInkPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = AeroBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.1.sp,
        color = AeroInkPrimary
    ),
    titleSmall = TextStyle(
        fontFamily = AeroBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
        color = AeroInkPrimary
    ),
    bodyLarge = TextStyle(
        fontFamily = AeroBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp,
        color = AeroInkPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = AeroBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.15.sp,
        color = AeroInkSecondary
    ),
    bodySmall = TextStyle(
        fontFamily = AeroBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        color = AeroInkMuted
    ),
    labelLarge = TextStyle(
        fontFamily = AeroBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
        color = AeroInkPrimary
    ),
    labelMedium = TextStyle(
        fontFamily = AeroBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        color = AeroInkSecondary
    ),
    labelSmall = TextStyle(
        fontFamily = AeroBodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp,
        color = AeroInkMuted
    )
)

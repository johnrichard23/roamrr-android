package com.roamrr.designsystem

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// MARK: - Roamrr Editorial Design System (Jetpack Compose)
// Source of truth: tokens.json & DESIGN.md
// Note: "Roamrr" is a working placeholder name — brand lockups remain swappable.

object RoamrrColors {
    // Light
    val LightCanvas = Color(0xFFFAF8F5)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceMuted = Color(0xFFF2EFE9)
    val LightPrimary = Color(0xFFB93F26)
    val LightPrimaryPressed = Color(0xFF891D06)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightPrimaryContainer = Color(0xFFFBF0ED)
    val LightOnPrimaryContainer = Color(0xFF891D06)
    val LightOnSurface = Color(0xFF1A1917)
    val LightOnSurfaceMuted = Color(0xFF6E6A63)
    val LightOutline = Color(0xFFE8E3DC)
    val LightOutlineStrong = Color(0xFFCAC6C2)
    val LightLuggageTagBorder = Color(0xFFD8D1C6)

    // Dark (Warm Charcoal-Obsidian — never pure #000000)
    val DarkCanvas = Color(0xFF161513)
    val DarkSurface = Color(0xFF1F1D1A)
    val DarkSurfaceMuted = Color(0xFF2B2824)
    val DarkPrimary = Color(0xFFEE6549)
    val DarkPrimaryPressed = Color(0xFFD24F34)
    val DarkOnPrimary = Color(0xFF2D0A04)
    val DarkPrimaryContainer = Color(0xFF542015)
    val DarkOnPrimaryContainer = Color(0xFFFFDAD3)
    val DarkOnSurface = Color(0xFFF2EFE9)
    val DarkOnSurfaceMuted = Color(0xFFB5AFA6)
    val DarkOutline = Color(0xFF36322D)
    val DarkOutlineStrong = Color(0xFF484644)

    // Semantic & Digital Travel Gear Accents
    val Success = Color(0xFF15803D)
    val SuccessDarkText = Color(0xFF4ADE80)
    val Warning = Color(0xFFB45309)
    val WarningContainer = Color(0xFFFEF3C7)
    val OnWarningContainer = Color(0xFF92400E)
    val Error = Color(0xFFBA1A1A)
    val BrassEyelet = Color(0xFFA89A84)
    val StampSlate = Color(0xFF1F3B4D)
}

private val RoamrrLightColorScheme: ColorScheme = lightColorScheme(
    primary = RoamrrColors.LightPrimary,
    onPrimary = RoamrrColors.LightOnPrimary,
    primaryContainer = RoamrrColors.LightPrimaryContainer,
    onPrimaryContainer = RoamrrColors.LightOnPrimaryContainer,
    background = RoamrrColors.LightCanvas,
    onBackground = RoamrrColors.LightOnSurface,
    surface = RoamrrColors.LightSurface,
    onSurface = RoamrrColors.LightOnSurface,
    surfaceVariant = RoamrrColors.LightSurfaceMuted,
    onSurfaceVariant = RoamrrColors.LightOnSurfaceMuted,
    outline = RoamrrColors.LightOutline,
    outlineVariant = RoamrrColors.LightOutlineStrong,
    error = RoamrrColors.Error,
    onError = Color.White
)

private val RoamrrDarkColorScheme: ColorScheme = darkColorScheme(
    primary = RoamrrColors.DarkPrimary,
    onPrimary = RoamrrColors.DarkOnPrimary,
    primaryContainer = RoamrrColors.DarkPrimaryContainer,
    onPrimaryContainer = RoamrrColors.DarkOnPrimaryContainer,
    background = RoamrrColors.DarkCanvas,
    onBackground = RoamrrColors.DarkOnSurface,
    surface = RoamrrColors.DarkSurface,
    onSurface = RoamrrColors.DarkOnSurface,
    surfaceVariant = RoamrrColors.DarkSurfaceMuted,
    onSurfaceVariant = RoamrrColors.DarkOnSurfaceMuted,
    outline = RoamrrColors.DarkOutline,
    outlineVariant = RoamrrColors.DarkOutlineStrong,
    error = RoamrrColors.Error,
    onError = Color.White
)

@OptIn(ExperimentalTextApi::class)
private fun variableFontFamily(resId: Int, vararg weights: FontWeight): FontFamily =
    FontFamily(
        weights.map { weight ->
            Font(
                resId = resId,
                weight = weight,
                variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
            )
        }
    )

val OutfitFontFamily: FontFamily = variableFontFamily(
    R.font.outfit,
    FontWeight.Normal,
    FontWeight.Medium,
    FontWeight.SemiBold,
    FontWeight.Bold
)
val DmSansFontFamily: FontFamily = variableFontFamily(
    R.font.dm_sans,
    FontWeight.Normal,
    FontWeight.Medium,
    FontWeight.SemiBold,
    FontWeight.Bold
)
val RoamrrMonoFontFamily: FontFamily = FontFamily.Monospace

val RoamrrTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 38.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.6).sp
    ),
    displayMedium = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.1).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp
    )
)

val RoamrrShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

object RoamrrSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 24.dp
    val Section = 32.dp
    val PageMargin = 20.dp
    val BottomNavClearance = 112.dp
}

object RoamrrMotion {
    const val TapFeedbackMs = 150
    const val SheetPresentMs = 320
    const val SheetDismissMs = 220
    const val ReducedFadeMs = 120

    val TapFeedbackEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val SheetPresentEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
    val SheetDismissEasing = CubicBezierEasing(0.4f, 0.0f, 1.0f, 1.0f)
}

@Composable
fun RoamrrTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RoamrrDarkColorScheme else RoamrrLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = RoamrrTypography,
        shapes = RoamrrShapes,
        content = content
    )
}

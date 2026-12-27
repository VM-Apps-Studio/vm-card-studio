package com.vmapps.cardstudio.core.design

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp

enum class VmThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String): VmThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

private val VmLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

private val VmPlatformStyle = PlatformTextStyle(includeFontPadding = false)

private fun vmTextStyle(size: Int, lineHeight: Int, weight: FontWeight): TextStyle =
    TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        platformStyle = VmPlatformStyle,
        lineHeightStyle = VmLineHeightStyle
    )

/**
 * Bilingual Typography Lock — identical fontSize and lineHeight across English & Devanagari.
 */
val VmTypography = Typography(
    displaySmall = vmTextStyle(28, 34, FontWeight.Bold),
    headlineSmall = vmTextStyle(22, 28, FontWeight.SemiBold),
    titleLarge = vmTextStyle(20, 26, FontWeight.SemiBold),
    titleMedium = vmTextStyle(16, 22, FontWeight.SemiBold),
    titleSmall = vmTextStyle(15, 20, FontWeight.SemiBold),
    bodyLarge = vmTextStyle(15, 22, FontWeight.Normal),
    bodyMedium = vmTextStyle(14, 20, FontWeight.Normal),
    bodySmall = vmTextStyle(12, 17, FontWeight.Normal),
    labelLarge = vmTextStyle(14, 18, FontWeight.SemiBold),
    labelMedium = vmTextStyle(12, 16, FontWeight.Medium),
    labelSmall = vmTextStyle(11, 15, FontWeight.Normal)
)

fun buildVmColorScheme(
    darkTheme: Boolean,
    accent: VmTokens.Accent,
    amoledBlack: Boolean
): ColorScheme {
    return if (darkTheme) {
        val canvas = if (amoledBlack) VmTokens.Palette.AmoledCanvas else VmTokens.Palette.DarkCanvas
        val sheet = if (amoledBlack) VmTokens.Palette.AmoledSheetShell else VmTokens.Palette.DarkSheetShell
        val card = if (amoledBlack) VmTokens.Palette.AmoledGroupCard else VmTokens.Palette.DarkGroupCard
        val elevated = if (amoledBlack) VmTokens.Palette.AmoledElevatedInput else VmTokens.Palette.DarkElevatedInput
        darkColorScheme(
            primary = accent.darkPrimary,
            onPrimary = accent.darkOnPrimary,
            primaryContainer = accent.darkContainer,
            onPrimaryContainer = accent.darkOnContainer,
            secondary = accent.darkPrimary,
            onSecondary = accent.darkOnPrimary,
            secondaryContainer = card,
            onSecondaryContainer = VmTokens.Palette.DarkOnSurface,
            background = canvas,
            onBackground = VmTokens.Palette.DarkOnSurface,
            surface = canvas,
            onSurface = VmTokens.Palette.DarkOnSurface,
            surfaceVariant = card,
            onSurfaceVariant = VmTokens.Palette.DarkOnSurfaceVariant,
            surfaceContainerLowest = canvas,
            surfaceContainerLow = card,
            surfaceContainer = card,
            surfaceContainerHigh = sheet,
            surfaceContainerHighest = elevated,
            outline = VmTokens.Palette.DarkOutline,
            outlineVariant = VmTokens.Palette.DarkOutlineVariant,
            error = VmTokens.Palette.DarkError,
            onError = VmTokens.Palette.DarkOnError
        )
    } else {
        lightColorScheme(
            primary = accent.lightPrimary,
            onPrimary = Color.White,
            primaryContainer = accent.lightContainer,
            onPrimaryContainer = accent.lightOnContainer,
            secondary = accent.lightPrimary,
            onSecondary = Color.White,
            secondaryContainer = VmTokens.Palette.LightGroupCard,
            onSecondaryContainer = VmTokens.Palette.LightOnSurface,
            background = VmTokens.Palette.LightCanvas,
            onBackground = VmTokens.Palette.LightOnSurface,
            surface = VmTokens.Palette.LightCanvas,
            onSurface = VmTokens.Palette.LightOnSurface,
            surfaceVariant = VmTokens.Palette.LightGroupCard,
            onSurfaceVariant = VmTokens.Palette.LightOnSurfaceVariant,
            surfaceContainerLowest = VmTokens.Palette.LightElevatedInput,
            surfaceContainerLow = VmTokens.Palette.LightGroupCard,
            surfaceContainer = VmTokens.Palette.LightGroupCard,
            surfaceContainerHigh = VmTokens.Palette.LightSheetShell,
            surfaceContainerHighest = VmTokens.Palette.LightSheetShell,
            outline = VmTokens.Palette.LightOutline,
            outlineVariant = VmTokens.Palette.LightOutlineVariant,
            error = VmTokens.Palette.LightError,
            onError = VmTokens.Palette.LightOnError
        )
    }
}

@Composable
fun VmCardStudioTheme(
    themeMode: VmThemeMode = VmThemeMode.SYSTEM,
    accentKey: String = VmTokens.Accent.GREEN.key,
    amoledBlack: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        VmThemeMode.SYSTEM -> systemDark
        VmThemeMode.LIGHT -> false
        VmThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val accent = VmTokens.Accent.fromKey(accentKey)

    val colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val dyn = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        if (darkTheme && amoledBlack) {
            dyn.copy(
                background = VmTokens.Palette.AmoledCanvas,
                surface = VmTokens.Palette.AmoledCanvas,
                surfaceContainerLowest = VmTokens.Palette.AmoledCanvas,
                surfaceContainer = VmTokens.Palette.AmoledGroupCard,
                surfaceContainerHigh = VmTokens.Palette.AmoledSheetShell,
                surfaceContainerHighest = VmTokens.Palette.AmoledElevatedInput
            )
        } else {
            dyn
        }
    } else {
        buildVmColorScheme(darkTheme = darkTheme, accent = accent, amoledBlack = amoledBlack)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VmTypography,
        content = content
    )
}

@Composable
fun vmIsDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

@Composable
fun vmElevatedControlColor(): Color {
    val cs = MaterialTheme.colorScheme
    return if (vmIsDark()) cs.surfaceContainerHighest else cs.surfaceContainerLowest
}

@Composable
fun vmUtilityControlColor(): Color = MaterialTheme.colorScheme.surfaceContainerHigh

@Composable
fun vmSelectedPillBg(): Color {
    val cs = MaterialTheme.colorScheme
    val alpha = if (vmIsDark()) VmTokens.Alpha.selectedPillDark else VmTokens.Alpha.selectedPillLight
    return cs.primary.copy(alpha = alpha)
}

@Composable
fun vmWarningColor(): Color =
    if (vmIsDark()) VmTokens.Palette.WarningDark else VmTokens.Palette.WarningLight

@Composable
fun vmWarningContainerColor(): Color =
    if (vmIsDark()) VmTokens.Palette.WarningContainerDark else VmTokens.Palette.WarningContainerLight

@Composable
fun vmSuccessColor(): Color =
    if (vmIsDark()) VmTokens.Palette.SuccessDark else VmTokens.Palette.SuccessLight

@Composable
fun vmSuccessContainerColor(): Color =
    if (vmIsDark()) VmTokens.Palette.SuccessContainerDark else VmTokens.Palette.SuccessContainerLight

fun parseVmHexColor(hex: String, fallback: Color): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(fallback)
}

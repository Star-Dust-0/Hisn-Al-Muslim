package com.waqfdev.hisn_almuslim.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waqfdev.hisn_almuslim.R
import com.waqfdev.hisn_almuslim.data.AccentPalette
import com.waqfdev.hisn_almuslim.data.AzkarFont
import com.waqfdev.hisn_almuslim.data.ThemeMode

// Original app's fonts, carried over from the 2016 APK.
val AmiriFont = FontFamily(Font(R.font.amiri_regular))
val ScheherazadeFont = FontFamily(Font(R.font.scheherazade_regular))
val DroidNaskhFont = FontFamily(Font(R.font.droid_naskh_regular))
val DroidKufiFont = FontFamily(Font(R.font.droid_kufi_regular))

fun AzkarFont.toFontFamily(): FontFamily = when (this) {
    AzkarFont.AMIRI -> AmiriFont
    AzkarFont.SCHEHERAZADE -> ScheherazadeFont
    AzkarFont.DROID_NASKH -> DroidNaskhFont
    AzkarFont.DROID_KUFI -> DroidKufiFont
}

/**
 * Fixed accent palettes. Each palette is a seed + secondary seed; the full
 * Material 3 scheme is derived by mixing the seeds toward white (light
 * containers/backgrounds) or black (dark surfaces), which keeps every
 * palette harmonious without a color-utilities dependency.
 */
private data class PaletteSeeds(val primary: Color, val secondary: Color)

private val PaletteSeedMap: Map<AccentPalette, PaletteSeeds> = mapOf(
    // Warm paper-and-emerald, the original rebuild palette.
    AccentPalette.EMERALD to PaletteSeeds(Color(0xFF0E5A46), Color(0xFF8A6D2F)),
    AccentPalette.TEAL to PaletteSeeds(Color(0xFF00696D), Color(0xFF4A6572)),
    AccentPalette.BLUE to PaletteSeeds(Color(0xFF2456A6), Color(0xFF535F70)),
    AccentPalette.PURPLE to PaletteSeeds(Color(0xFF6750A4), Color(0xFF625B71)),
    AccentPalette.ROSE to PaletteSeeds(Color(0xFF9C3D54), Color(0xFF77536B)),
    AccentPalette.AMBER to PaletteSeeds(Color(0xFF7A5901), Color(0xFF6B5D3F)),
    AccentPalette.BROWN to PaletteSeeds(Color(0xFF6D4C41), Color(0xFF7A6A53))
)

/** The seed color shown as the picker circle for [palette]. */
fun AccentPalette.seedColor(): Color =
    PaletteSeedMap.getValue(this).primary

private fun Color.towardWhite(fraction: Float): Color = lerp(this, Color.White, fraction)
private fun Color.towardBlack(fraction: Float): Color = lerp(this, Color.Black, fraction)

private fun paletteLightScheme(seeds: PaletteSeeds): ColorScheme {
    val p = seeds.primary
    val sec = seeds.secondary
    return lightColorScheme(
        primary = p,
        onPrimary = Color.White,
        primaryContainer = p.towardWhite(0.82f),
        onPrimaryContainer = p.towardBlack(0.62f),
        secondary = sec,
        onSecondary = Color.White,
        secondaryContainer = sec.towardWhite(0.82f),
        onSecondaryContainer = sec.towardBlack(0.62f),
        tertiary = sec.towardWhite(0.15f),
        onTertiary = Color.White,
        tertiaryContainer = sec.towardWhite(0.85f),
        onTertiaryContainer = sec.towardBlack(0.62f),
        background = p.towardWhite(0.96f),
        onBackground = p.towardBlack(0.82f),
        surface = p.towardWhite(0.96f),
        onSurface = p.towardBlack(0.82f),
        surfaceVariant = p.towardWhite(0.86f),
        onSurfaceVariant = p.towardBlack(0.55f),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = p.towardWhite(0.94f),
        surfaceContainer = p.towardWhite(0.92f),
        surfaceContainerHigh = p.towardWhite(0.90f),
        surfaceContainerHighest = p.towardWhite(0.87f),
        surfaceDim = p.towardWhite(0.86f),
        surfaceBright = p.towardWhite(0.97f),
        inverseSurface = p.towardBlack(0.78f),
        inverseOnSurface = p.towardWhite(0.92f),
        inversePrimary = p.towardWhite(0.55f),
        error = Color(0xFFBA1A1A),
        onError = Color.White,
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        scrim = Color.Black,
        outline = p.towardWhite(0.45f),
        outlineVariant = p.towardWhite(0.72f)
    )
}

private fun paletteDarkScheme(seeds: PaletteSeeds): ColorScheme {
    val p = seeds.primary
    val sec = seeds.secondary
    return darkColorScheme(
        primary = p.towardWhite(0.48f),
        onPrimary = p.towardBlack(0.62f),
        primaryContainer = p.towardBlack(0.30f),
        onPrimaryContainer = p.towardWhite(0.82f),
        secondary = sec.towardWhite(0.48f),
        onSecondary = sec.towardBlack(0.62f),
        secondaryContainer = sec.towardBlack(0.30f),
        onSecondaryContainer = sec.towardWhite(0.82f),
        tertiary = sec.towardWhite(0.55f),
        onTertiary = sec.towardBlack(0.62f),
        tertiaryContainer = sec.towardBlack(0.25f),
        onTertiaryContainer = sec.towardWhite(0.85f),
        background = p.towardBlack(0.90f),
        onBackground = p.towardWhite(0.88f),
        surface = p.towardBlack(0.90f),
        onSurface = p.towardWhite(0.88f),
        surfaceVariant = p.towardBlack(0.68f),
        onSurfaceVariant = p.towardWhite(0.72f),
        surfaceContainerLowest = p.towardBlack(0.94f),
        surfaceContainerLow = p.towardBlack(0.86f),
        surfaceContainer = p.towardBlack(0.82f),
        surfaceContainerHigh = p.towardBlack(0.78f),
        surfaceContainerHighest = p.towardBlack(0.72f),
        surfaceDim = p.towardBlack(0.90f),
        surfaceBright = p.towardBlack(0.66f),
        inverseSurface = p.towardWhite(0.88f),
        inverseOnSurface = p.towardBlack(0.82f),
        inversePrimary = p,
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        scrim = Color.Black,
        outline = p.towardWhite(0.35f),
        outlineVariant = p.towardBlack(0.55f)
    )
}

/**
 * Full Material 3 type scale. Display/headline/title/label use Droid Kufi
 * (the original app's UI font); body roles use Droid Naskh for Arabic
 * readability. Sizes/line heights follow the M3 baseline scale.
 */
private fun kufi(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(
        fontFamily = DroidKufiFont,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = line.sp
    )

private fun naskh(size: Int, line: Int) = TextStyle(
    fontFamily = DroidNaskhFont,
    fontSize = size.sp,
    lineHeight = line.sp
)

private val AppTypography = Typography(
    displayLarge = kufi(57, 64),
    displayMedium = kufi(45, 52),
    displaySmall = kufi(36, 44),
    headlineLarge = kufi(32, 40, FontWeight.Bold),
    headlineMedium = kufi(28, 36, FontWeight.Bold),
    headlineSmall = kufi(24, 32, FontWeight.Bold),
    titleLarge = kufi(22, 28, FontWeight.Bold),
    titleMedium = kufi(16, 24, FontWeight.Bold),
    titleSmall = kufi(14, 20, FontWeight.Bold),
    bodyLarge = naskh(16, 26),
    bodyMedium = naskh(14, 22),
    bodySmall = naskh(12, 18),
    labelLarge = kufi(14, 20, FontWeight.Bold),
    labelMedium = kufi(12, 16, FontWeight.Bold),
    labelSmall = kufi(11, 16, FontWeight.Bold)
)

/** Material 3 shape scale: extraSmall 4 / small 8 / medium 12 / large 16 / extraLarge 28. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HisnAlMuslimTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = true,
    accentPalette: AccentPalette = AccentPalette.EMERALD,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    // Precedence: Material You dynamic color (when enabled, API 31+) wins;
    // otherwise the fixed accent palette the user picked is used. Picking a
    // palette in Settings turns dynamic color off, so the choice is visible.
    val seeds = PaletteSeedMap.getValue(accentPalette)
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> paletteDarkScheme(seeds)
        else -> paletteLightScheme(seeds)
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

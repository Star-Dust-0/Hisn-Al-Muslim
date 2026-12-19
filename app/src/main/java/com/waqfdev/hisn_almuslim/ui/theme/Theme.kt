package com.waqfdev.hisn_almuslim.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.waqfdev.hisn_almuslim.R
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

// Warm paper-and-emerald palette used when dynamic color is off/unavailable.
private val LightColors = lightColorScheme(
    primary = Color(0xFF0E5A46),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB7EBD8),
    onPrimaryContainer = Color(0xFF002117),
    secondary = Color(0xFF8A6D2F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE3A3),
    onSecondaryContainer = Color(0xFF261A00),
    background = Color(0xFFFBF7EE),
    onBackground = Color(0xFF1C1B17),
    surface = Color(0xFFFBF7EE),
    onSurface = Color(0xFF1C1B17),
    surfaceVariant = Color(0xFFE2E3D8),
    onSurfaceVariant = Color(0xFF44483E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8BD6BC),
    onPrimary = Color(0xFF00382A),
    primaryContainer = Color(0xFF00513F),
    onPrimaryContainer = Color(0xFFA7F2D8),
    secondary = Color(0xFFE3C47C),
    onSecondary = Color(0xFF3E2E00),
    secondaryContainer = Color(0xFF5A4500),
    onSecondaryContainer = Color(0xFFFFE3A3),
    background = Color(0xFF121410),
    onBackground = Color(0xFFE3E3DA),
    surface = Color(0xFF121410),
    onSurface = Color(0xFFE3E3DA),
    surfaceVariant = Color(0xFF44483E),
    onSurfaceVariant = Color(0xFFC4C8BB)
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = DroidKufiFont,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 36.sp
    ),
    titleLarge = TextStyle(
        fontFamily = DroidKufiFont,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = DroidKufiFont,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 22.sp),
    labelLarge = TextStyle(
        fontFamily = DroidKufiFont,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
)

@Composable
fun HisnAlMuslimTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}

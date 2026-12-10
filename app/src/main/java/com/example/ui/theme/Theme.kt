package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NoorLightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldMidnight,
    secondary = GoldAntique,
    onSecondary = Color.White,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = Color(0xFF3A2A06),
    tertiary = EmeraldRich,
    onTertiary = Color.White,
    background = ParchmentLight,
    onBackground = InkPrimaryLight,
    surface = ParchmentElevated,
    onSurface = InkPrimaryLight,
    surfaceVariant = ParchmentCard,
    onSurfaceVariant = InkSecondaryLight,
    outline = OutlineLight,
    error = ErrorLight,
    onError = Color.White
)

private val NoorDarkColorScheme = darkColorScheme(
    primary = GoldLuminous,
    onPrimary = EmeraldMidnight,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = Color(0xFFD5EDE3),
    secondary = GoldLuminous,
    onSecondary = Color(0xFF281D04),
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = GoldSoft,
    tertiary = Color(0xFF6CD3A8),
    onTertiary = EmeraldMidnight,
    background = NocturnalBg,
    onBackground = InkPrimaryDark,
    surface = NocturnalSurface,
    onSurface = InkPrimaryDark,
    surfaceVariant = NocturnalCard,
    onSurfaceVariant = InkSecondaryDark,
    outline = OutlineDark,
    error = ErrorDark,
    onError = Color(0xFF601410)
)

val NoorShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

enum class AppThemeMode(val labelAr: String) {
    SYSTEM("تلقائي"),
    LIGHT("نهاري"),
    DARK("ليلي")
}

@Composable
fun NoorTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (isDark) NoorDarkColorScheme else NoorLightColorScheme,
        typography = NoorTypography,
        shapes = NoorShapes,
        content = content
    )
}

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

private val VisionDarkColorScheme = darkColorScheme(
    primary = LuxuryGoldBright,
    onPrimary = DeepNavy,
    primaryContainer = LuxuryGoldContainerDark,
    onPrimaryContainer = LuxuryGoldSoft,
    secondary = RoyalPurpleLight,
    onSecondary = Color.White,
    secondaryContainer = RoyalPurpleContainerDark,
    onSecondaryContainer = RoyalPurpleSoft,
    tertiary = EmeraldBright,
    onTertiary = DeepNavy,
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = EmeraldSoft,
    background = DeepNavy,
    onBackground = SoftWhite,
    surface = NavySurface,
    onSurface = SoftWhite,
    surfaceVariant = NavyCard,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = NavyOutline,
    error = Color(0xFFF87171),
    onError = DeepNavy
)

private val VisionLightColorScheme = lightColorScheme(
    primary = RoyalPurple,
    onPrimary = Color.White,
    primaryContainer = RoyalPurpleSoft,
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = LuxuryGold,
    onSecondary = DeepNavy,
    secondaryContainer = LuxuryGoldSoft,
    onSecondaryContainer = Color(0xFF422F04),
    tertiary = EmeraldGreen,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = Color(0xFF064E3B),
    background = SoftWhite,
    onBackground = InkDark,
    surface = WarmIvory,
    onSurface = InkDark,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = LightOutline,
    error = CoralRed,
    onError = Color.White
)

val VisionShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun Vision2027Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) VisionDarkColorScheme else VisionLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = VisionShapes,
        content = content
    )
}

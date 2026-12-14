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

private val LightColorScheme = lightColorScheme(
    primary = SurgicalTeal,
    onPrimary = Color.White,
    primaryContainer = SoftMintContainer,
    onPrimaryContainer = OnMintContainer,
    secondary = MedicalCobalt,
    onSecondary = Color.White,
    secondaryContainer = CobaltContainer,
    onSecondaryContainer = OnCobaltContainer,
    tertiary = MintPulse,
    onTertiary = Color.White,
    tertiaryContainer = HealthyEmeraldContainer,
    onTertiaryContainer = OnHealthyEmeraldContainer,
    error = EmergencyCoral,
    onError = Color.White,
    errorContainer = EmergencyCoralContainer,
    onErrorContainer = OnEmergencyCoralContainer,
    background = DaylightBackground,
    onBackground = DaylightText,
    surface = DaylightSurface,
    onSurface = DaylightText,
    surfaceVariant = DaylightSurfaceVariant,
    onSurfaceVariant = DaylightMutedText,
    outline = DaylightOutline,
    outlineVariant = Color(0xFFD5E4E7)
)

private val DarkColorScheme = darkColorScheme(
    primary = NightTealPrimary,
    onPrimary = OnNightTealPrimary,
    primaryContainer = NightTealContainer,
    onPrimaryContainer = Color(0xFFAEF6EA),
    secondary = Color(0xFF90C2FF),
    onSecondary = Color(0xFF002D5E),
    secondaryContainer = Color(0xFF0E4582),
    onSecondaryContainer = Color(0xFFD6E8FF),
    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF00382F),
    tertiaryContainer = Color(0xFF005145),
    onTertiaryContainer = Color(0xFFA7F3D0),
    error = Color(0xFFFF897D),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = NightBackground,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightMutedText,
    outline = NightOutline,
    outlineVariant = Color(0xFF1F3841)
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun ArogyaPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}

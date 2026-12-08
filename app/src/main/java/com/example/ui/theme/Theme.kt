package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val NeonPulseColorScheme = darkColorScheme(
    primary = PulseCyan,
    onPrimary = DeepSpaceObsidian,
    primaryContainer = Color(0xFF003844),
    onPrimaryContainer = PulseCyan,
    secondary = CyberMagenta,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4A0C2A),
    onSecondaryContainer = Color(0xFFFFB2D0),
    tertiary = SolarGold,
    onTertiary = DeepSpaceObsidian,
    background = DeepSpaceObsidian,
    onBackground = TextPrimary,
    surface = MidnightIndigo,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSurface,
    onSurfaceVariant = TextSecondary,
    outline = BorderGlow,
    error = CrimsonHazard,
    onError = Color.White
)

private val NeonShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun NeonPulseTheme(
    isPersian: Boolean = false,
    uiScale: Float = 1.0f,
    accentOverride: Color? = null,
    content: @Composable () -> Unit
) {
    val scheme = if (accentOverride != null) {
        NeonPulseColorScheme.copy(primary = accentOverride)
    } else {
        NeonPulseColorScheme
    }
    val direction = if (isPersian) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typography = buildNeonTypography(isPersian = isPersian, uiScale = uiScale)

    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typography,
            shapes = NeonShapes,
            content = content
        )
    }
}

package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkMagentaColorScheme = darkColorScheme(
    primary = MagentaPrimary,
    onPrimary = MagentaText,
    primaryContainer = MagentaBannerBg,
    onPrimaryContainer = MagentaAccentText,
    secondary = MagentaAccentText,
    onSecondary = MagentaBg,
    secondaryContainer = MagentaCard,
    onSecondaryContainer = MagentaText,
    tertiary = MagentaPrimaryBright,
    onTertiary = MagentaText,
    background = MagentaBg,
    onBackground = MagentaText,
    surface = MagentaCard,
    onSurface = MagentaText,
    surfaceVariant = MagentaChipBg,
    onSurfaceVariant = MagentaTextMuted,
    outline = MagentaBorder,
    outlineVariant = MagentaOutlineButtonBorder,
    error = StatusError,
    onError = MagentaBg,
)

private val AiSayaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AiSayaTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkMagentaColorScheme,
        typography = AiSayaTypography,
        shapes = AiSayaShapes,
        content = content,
    )
}

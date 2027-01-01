package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TeddyLightColorScheme = lightColorScheme(
    primary = RoseBerry,
    onPrimary = PureWhite,
    primaryContainer = SoftPink,
    onPrimaryContainer = CocoaText,
    secondary = LavenderPrimary,
    onSecondary = PureWhite,
    secondaryContainer = LavenderSoft,
    onSecondaryContainer = LavenderDeep,
    tertiary = GoldCoin,
    onTertiary = CocoaText,
    tertiaryContainer = GoldSoft,
    onTertiaryContainer = CocoaText,
    background = PetalWhite,
    onBackground = CocoaText,
    surface = PureWhite,
    onSurface = CocoaText,
    surfaceVariant = CreamSurface,
    onSurfaceVariant = PlumMuted,
    outline = BorderPastel,
    error = DangerRose,
    onError = PureWhite
)

private val TeddyShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun TeddyverseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TeddyLightColorScheme,
        typography = Typography,
        shapes = TeddyShapes,
        content = content
    )
}

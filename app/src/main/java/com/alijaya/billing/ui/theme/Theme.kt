package com.alijaya.billing.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BillingDarkColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = TextWhite,
    primaryContainer = PrimaryDark,
    onPrimaryContainer = TextWhite,
    secondary = AccentCyan,
    onSecondary = BgDark,
    secondaryContainer = CardDarkAlt,
    onSecondaryContainer = AccentCyan,
    tertiary = TealNetwork,
    onTertiary = TextWhite,
    background = BgDark,
    onBackground = TextWhite,
    surface = SurfaceDark,
    onSurface = TextWhite,
    surfaceVariant = CardDark,
    onSurfaceVariant = TextMuted,
    outline = BorderSlate,
    error = DangerRed,
    onError = TextWhite,
    errorContainer = DangerBannerBg,
    onErrorContainer = TextWhite
)

private val BillingShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun BillingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BillingDarkColorScheme,
        typography = AppTypography,
        shapes = BillingShapes,
        content = content
    )
}

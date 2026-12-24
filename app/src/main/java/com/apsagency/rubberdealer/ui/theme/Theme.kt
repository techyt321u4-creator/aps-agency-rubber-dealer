package com.apsagency.rubberdealer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ApsColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = PureWhite,
    primaryContainer = SoftMintContainer,
    onPrimaryContainer = ForestGreen,
    secondary = ForestGreen,
    onSecondary = PureWhite,
    secondaryContainer = MintSurface,
    onSecondaryContainer = ForestGreen,
    tertiary = EmeraldAccent,
    onTertiary = PureWhite,
    background = OffWhiteBackground,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = MintSurface,
    onSurfaceVariant = TextSecondary,
    outline = SubtleBorder,
    error = StatusErrorText,
    onError = PureWhite,
    errorContainer = StatusErrorBg,
    onErrorContainer = StatusErrorText
)

@Composable
fun APSAgencyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ApsColorScheme,
        typography = AppTypography,
        content = content
    )
}

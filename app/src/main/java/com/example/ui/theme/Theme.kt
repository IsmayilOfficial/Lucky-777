package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NeonArcadeColorScheme = darkColorScheme(
    primary = NeonMagenta,
    onPrimary = IvoryText,
    primaryContainer = NeonMagentaDeep,
    onPrimaryContainer = IvoryText,
    secondary = VegasGold,
    onSecondary = ArcadeBlack,
    secondaryContainer = ElevatedCharcoal,
    onSecondaryContainer = VegasGoldBright,
    tertiary = NeonCyan,
    onTertiary = ArcadeBlack,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldWin,
    background = ArcadeBlack,
    onBackground = IvoryText,
    surface = DeepObsidian,
    onSurface = IvoryText,
    surfaceVariant = ElevatedCharcoal,
    onSurfaceVariant = MutedLavender,
    outline = SubtleCyanBorder,
    error = SoftCoral,
    onError = ArcadeBlack,
    errorContainer = CoralContainer,
    onErrorContainer = SoftCoral,
)

@Composable
fun LuckySlotsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NeonArcadeColorScheme,
        typography = LuckySlotsTypography,
        content = content,
    )
}

package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.model.ArcadeTheme

@Immutable
data class ArcadePalette(
    val backgroundBase: Color,
    val backgroundMid: Color,
    val backgroundSpotlight: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val reelWell: Color,
    val primaryAccent: Color,
    val primaryDeep: Color,
    val secondaryAccent: Color,
    val goldAccent: Color,
    val goldBright: Color,
    val winAccent: Color,
    val winContainer: Color,
    val mutedText: Color,
)

val MidnightNeonPalette = ArcadePalette(
    backgroundBase = ArcadeBlack,
    backgroundMid = MidnightPurple,
    backgroundSpotlight = PlumSpotlight,
    surface = DeepObsidian,
    surfaceElevated = ElevatedCharcoal,
    reelWell = ReelWellDark,
    primaryAccent = NeonMagenta,
    primaryDeep = NeonMagentaDeep,
    secondaryAccent = NeonCyan,
    goldAccent = VegasGold,
    goldBright = VegasGoldBright,
    winAccent = EmeraldWin,
    winContainer = EmeraldContainer,
    mutedText = MutedLavender,
)

val CyberEmeraldPalette = ArcadePalette(
    backgroundBase = Color(0xFF020806),
    backgroundMid = Color(0xFF051A13),
    backgroundSpotlight = Color(0xFF0A2E22),
    surface = Color(0xFF081612),
    surfaceElevated = Color(0xFF0F2620),
    reelWell = Color(0xFF030B08),
    primaryAccent = Color(0xFF00E676),
    primaryDeep = Color(0xFF085C34),
    secondaryAccent = Color(0xFF18FFFF),
    goldAccent = Color(0xFFFFD54F),
    goldBright = Color(0xFFFFEC99),
    winAccent = Color(0xFF69F0AE),
    winContainer = Color(0xFF06301F),
    mutedText = Color(0xFF9EC7B8),
)

val SolarGoldPalette = ArcadePalette(
    backgroundBase = Color(0xFF090502),
    backgroundMid = Color(0xFF1D1004),
    backgroundSpotlight = Color(0xFF331B06),
    surface = Color(0xFF190E05),
    surfaceElevated = Color(0xFF28180A),
    reelWell = Color(0xFF0C0702),
    primaryAccent = Color(0xFFFF8F00),
    primaryDeep = Color(0xFF7D3B00),
    secondaryAccent = Color(0xFFFFD740),
    goldAccent = Color(0xFFFFC107),
    goldBright = Color(0xFFFFE57F),
    winAccent = Color(0xFF00E676),
    winContainer = Color(0xFF132E14),
    mutedText = Color(0xFFD6BC9A),
)

val VaporSunsetPalette = ArcadePalette(
    backgroundBase = Color(0xFF070412),
    backgroundMid = Color(0xFF1B0B2E),
    backgroundSpotlight = Color(0xFF36123B),
    surface = Color(0xFF1A0D2E),
    surfaceElevated = Color(0xFF2A1642),
    reelWell = Color(0xFF0A0514),
    primaryAccent = Color(0xFFFF5C8A),
    primaryDeep = Color(0xFF8E1B43),
    secondaryAccent = Color(0xFF38F2E6),
    goldAccent = Color(0xFFFFB86B),
    goldBright = Color(0xFFFFDBA8),
    winAccent = Color(0xFF5CF2B8),
    winContainer = Color(0xFF0F2D2B),
    mutedText = Color(0xFFCBB1D6),
)

fun arcadePaletteFor(theme: ArcadeTheme): ArcadePalette = when (theme) {
    ArcadeTheme.MIDNIGHT_NEON -> MidnightNeonPalette
    ArcadeTheme.CYBER_EMERALD -> CyberEmeraldPalette
    ArcadeTheme.SOLAR_GOLD -> SolarGoldPalette
    ArcadeTheme.VAPOR_SUNSET -> VaporSunsetPalette
}

val LocalArcadePalette = staticCompositionLocalOf { MidnightNeonPalette }

@Composable
fun LuckySlotsTheme(
    theme: ArcadeTheme = ArcadeTheme.MIDNIGHT_NEON,
    content: @Composable () -> Unit,
) {
    val palette = arcadePaletteFor(theme)
    val colorScheme = darkColorScheme(
        primary = palette.primaryAccent,
        onPrimary = IvoryText,
        primaryContainer = palette.primaryDeep,
        onPrimaryContainer = IvoryText,
        secondary = palette.goldAccent,
        onSecondary = palette.backgroundBase,
        secondaryContainer = palette.surfaceElevated,
        onSecondaryContainer = palette.goldBright,
        tertiary = palette.secondaryAccent,
        onTertiary = palette.backgroundBase,
        tertiaryContainer = palette.winContainer,
        onTertiaryContainer = palette.winAccent,
        background = palette.backgroundBase,
        onBackground = IvoryText,
        surface = palette.surface,
        onSurface = IvoryText,
        surfaceVariant = palette.surfaceElevated,
        onSurfaceVariant = palette.mutedText,
        outline = palette.secondaryAccent.copy(alpha = 0.35f),
        error = SoftCoral,
        onError = palette.backgroundBase,
        errorContainer = CoralContainer,
        onErrorContainer = SoftCoral,
    )

    CompositionLocalProvider(LocalArcadePalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LuckySlotsTypography,
            content = content,
        )
    }
}

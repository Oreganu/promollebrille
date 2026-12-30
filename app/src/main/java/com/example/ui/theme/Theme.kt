package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PegelDarkColorScheme = darkColorScheme(
    primary = MintCyan,
    onPrimary = Color(0xFF042421),
    primaryContainer = MintCyanContainer,
    onPrimaryContainer = MintCyanSoft,
    secondary = AmberGold,
    onSecondary = Color(0xFF281900),
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberSoft,
    tertiary = CoralRed,
    onTertiary = Color(0xFF330611),
    tertiaryContainer = CoralContainer,
    onTertiaryContainer = CoralSoft,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = NightSlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = NightSlateVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = NightSlateSurface,
    surfaceContainer = NightSlateVariant,
    surfaceContainerHigh = NightSlateElevated,
    surfaceContainerHighest = Color(0xFF243046),
    outline = HairlineBorderBright,
    outlineVariant = HairlineBorder,
    error = CoralRed,
    onError = Color(0xFF330611),
    errorContainer = CoralContainer,
    onErrorContainer = CoralSoft
)

val PegelShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

/** Semantic color helpers keyed to BAC thresholds. */
object PegelAccents {
    fun colorForBac(bac: Double): Color = when {
        bac >= 0.50 -> CoralRed
        bac >= 0.25 -> AmberGold
        else -> MintCyan
    }

    fun containerForBac(bac: Double): Color = when {
        bac >= 0.50 -> CoralContainer
        bac >= 0.25 -> AmberContainer
        else -> MintCyanContainer
    }

    fun statusLabelForBac(bac: Double): String = when {
        bac <= 0.005 -> "Nüchtern"
        bac < 0.30 -> "Leichter Pegel"
        bac < 0.50 -> "Nahe 0,5 ‰"
        bac < 1.00 -> "Über 0,5 ‰"
        else -> "Hoher Pegel"
    }
}

@Composable
fun PegelTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PegelDarkColorScheme,
        typography = PegelTypography,
        shapes = PegelShapes,
        content = content
    )
}

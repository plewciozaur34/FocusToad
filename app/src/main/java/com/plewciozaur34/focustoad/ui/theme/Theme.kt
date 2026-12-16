package com.plewciozaur34.focustoad.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DayColorScheme = lightColorScheme(
    primary = DayPurple,
    onPrimary = DayOnPurple,
    primaryContainer = DayPurpleContainer,
    onPrimaryContainer = DayOnPurpleContainer,
    secondary = DayOlive,
    onSecondary = DayOnOlive,
    secondaryContainer = DayOliveContainer,
    onSecondaryContainer = DayOnOliveContainer,
    tertiary = DayBark,
    onTertiary = DayOnBark,
    tertiaryContainer = DayBarkContainer,
    onTertiaryContainer = DayOnBarkContainer,
    background = DayBackground,
    onBackground = DayOnBackground,
    surface = DayBackground,
    onSurface = DayOnBackground,
    surfaceVariant = DaySurfaceVariant,
    onSurfaceVariant = DayOnSurfaceVariant,
    surfaceContainerLowest = DaySurfaceContainerLowest,
    surfaceContainerLow = DaySurfaceContainerLow,
    surfaceContainer = DaySurfaceContainer,
    surfaceContainerHigh = DaySurfaceContainerHigh,
    surfaceContainerHighest = DaySurfaceContainerHighest,
    outline = DayOutline,
    outlineVariant = DayOutlineVariant
)

private val NightColorScheme = darkColorScheme(
    primary = NightPurple,
    onPrimary = NightOnPurple,
    primaryContainer = NightPurpleContainer,
    onPrimaryContainer = NightOnPurpleContainer,
    secondary = NightOlive,
    onSecondary = NightOnOlive,
    secondaryContainer = NightOliveContainer,
    onSecondaryContainer = NightOnOliveContainer,
    tertiary = NightBark,
    onTertiary = NightOnBark,
    tertiaryContainer = NightBarkContainer,
    onTertiaryContainer = NightOnBarkContainer,
    background = NightBackground,
    onBackground = NightOnBackground,
    surface = NightBackground,
    onSurface = NightOnBackground,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightOnSurfaceVariant,
    surfaceContainerLowest = NightSurfaceContainerLowest,
    surfaceContainerLow = NightSurfaceContainerLow,
    surfaceContainer = NightSurfaceContainer,
    surfaceContainerHigh = NightSurfaceContainerHigh,
    surfaceContainerHighest = NightSurfaceContainerHighest,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant
)

/** Lets shared components pick the day or night picture. */
val LocalIsNight = staticCompositionLocalOf { false }

/** The colors of the pixel look that Material's color scheme has no place for. */
@Immutable
data class PixelColors(
    /** Behind every screen. The same as the blocked screen's background. */
    val screen: Color,
    /** The dark line around every box. */
    val outline: Color,
    val primaryHighlight: Color,
    val primaryShadow: Color,
    val secondaryHighlight: Color,
    val secondaryShadow: Color,
    /** The selected tab and badges. */
    val gold: Color,
    val onGold: Color
)

private val DayPixelColors = PixelColors(
    screen = DayScreen,
    outline = DayPixelOutline,
    primaryHighlight = DayPurpleHighlight,
    primaryShadow = DayPurpleShadow,
    secondaryHighlight = DayOliveContainerHighlight,
    secondaryShadow = DayOliveContainerShadow,
    gold = Gold,
    onGold = OnGold
)

private val NightPixelColors = PixelColors(
    screen = NightScreen,
    outline = NightPixelOutline,
    primaryHighlight = NightPurpleHighlight,
    primaryShadow = NightPurpleShadow,
    secondaryHighlight = NightOliveContainerHighlight,
    secondaryShadow = NightOliveContainerShadow,
    gold = Gold,
    onGold = OnGold
)

/** The pixel colors for day or night. Read by the shared components. */
val LocalPixelColors = staticCompositionLocalOf { DayPixelColors }

/**
 * The toad theme. [isNight] is decided by the app, not by the phone's dark mode.
 */
@Composable
fun FocusToadTheme(
    isNight: Boolean = false,
    content: @Composable () -> Unit
) {
    // Keep the clock and battery icons readable on both backgrounds.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            // The theme may also be used outside an Activity, where there is no window to adjust.
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !isNight
                isAppearanceLightNavigationBars = !isNight
            }
        }
    }

    CompositionLocalProvider(
        LocalIsNight provides isNight,
        LocalPixelColors provides if (isNight) NightPixelColors else DayPixelColors
    ) {
        MaterialTheme(
            colorScheme = if (isNight) NightColorScheme else DayColorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}

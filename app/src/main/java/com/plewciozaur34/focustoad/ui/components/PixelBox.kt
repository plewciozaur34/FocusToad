package com.plewciozaur34.focustoad.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.plewciozaur34.focustoad.ui.theme.LocalPixelColors
import com.plewciozaur34.focustoad.ui.theme.pixelUnitPx
import com.plewciozaur34.focustoad.ui.theme.pixelUnits
import com.plewciozaur34.focustoad.ui.theme.steppedPath

/** How far a button sinks when pressed, and how tall its shadow is, in pixel units. */
private const val SINK_UNITS = 2

/**
 * Draws a pixel box behind the content: a one-unit [outline] with stepped corners, filled with
 * [fill]. A [highlight] is a one-unit light line along the top, a [shadow] a darker band of
 * [shadowUnits] along the bottom. The content needs its own padding to stay clear of them.
 */
fun Modifier.pixelBox(
    fill: Color,
    outline: Color,
    steps: Int = 2,
    highlight: Color? = null,
    shadow: Color? = null,
    shadowUnits: Int = 0
): Modifier = drawBehind {
    val u = pixelUnitPx()
    drawPath(steppedPath(size, u, steps), outline)
    val inner = Size(size.width - 2 * u, size.height - 2 * u)
    if (inner.width <= 0f || inner.height <= 0f) return@drawBehind
    val innerPath = steppedPath(inner, u, steps)
    translate(u, u) {
        drawPath(innerPath, fill)
        clipPath(innerPath) {
            highlight?.let { drawRect(it, Offset.Zero, Size(inner.width, u)) }
            if (shadow != null && shadowUnits > 0) {
                val height = shadowUnits * u
                drawRect(shadow, Offset(0f, inner.height - height), Size(inner.width, height))
            }
        }
    }
}

/** The colors of a pixel button. */
internal data class PixelButtonColors(
    val fill: Color,
    val content: Color,
    val highlight: Color,
    val shadow: Color
)

@Composable
internal fun primaryButtonColors() = PixelButtonColors(
    fill = MaterialTheme.colorScheme.primary,
    content = MaterialTheme.colorScheme.onPrimary,
    highlight = LocalPixelColors.current.primaryHighlight,
    shadow = LocalPixelColors.current.primaryShadow
)

@Composable
internal fun secondaryButtonColors() = PixelButtonColors(
    fill = MaterialTheme.colorScheme.secondaryContainer,
    content = MaterialTheme.colorScheme.onSecondaryContainer,
    highlight = LocalPixelColors.current.secondaryHighlight,
    shadow = LocalPixelColors.current.secondaryShadow
)

/**
 * A pixel box that can be pressed. It has a light top edge and a shadow below; pressed, it sinks
 * down and loses the shadow. Turned off, it stays sunk and flat, in grey. It is always the same
 * height, so nothing around it moves.
 */
@Composable
internal fun PixelPressable(
    onClick: () -> Unit,
    colors: PixelButtonColors,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val sunk = pressed || !enabled
    val sink = pixelUnits(SINK_UNITS)
    val unit = pixelUnits(1)
    val pixel = LocalPixelColors.current
    val fill = if (enabled) colors.fill else MaterialTheme.colorScheme.surfaceContainerHighest
    val contentColor = if (enabled) colors.content else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(
                interactionSource = interaction,
                // Sinking shows the press, so no ripple.
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        propagateMinConstraints = true
    ) {
        Box(
            modifier = Modifier
                .padding(top = if (sunk) sink else 0.dp)
                .pixelBox(
                    fill = fill,
                    outline = pixel.outline,
                    highlight = if (enabled) colors.highlight else null,
                    shadow = colors.shadow,
                    shadowUnits = if (sunk) 0 else SINK_UNITS
                )
                // Clear of the outline, and of the shadow while it shows.
                .padding(
                    start = unit,
                    end = unit,
                    top = unit * 2,
                    bottom = unit + if (sunk) 0.dp else sink
                )
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor, content = { content() })
        }
    }
}

package com.plewciozaur34.focustoad.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.plewciozaur34.focustoad.ui.theme.LocalPixelColors
import com.plewciozaur34.focustoad.ui.theme.pixelUnits

// Sizes in pixel units: the track, and the square knob inside it.
private const val TRACK_WIDTH = 14
private const val TRACK_HEIGHT = 8
private const val KNOB = 4
// Between the track's edge and the knob: the outline and one unit of space.
private const val KNOB_GAP = 2

/**
 * An on/off switch: a square track with a square knob. [description] is what a screen reader says
 * it switches. When [enabled] is false, the track is darker and tapping does nothing.
 */
@Composable
fun ToadSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    val pixel = LocalPixelColors.current
    val track = when {
        checked && enabled -> colors.primary
        checked -> pixel.primaryShadow
        else -> colors.outlineVariant
    }
    val knob = when {
        checked && enabled -> colors.onPrimary
        checked -> colors.outlineVariant
        else -> pixel.outline
    }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .toggleable(
                value = checked,
                onValueChange = onCheckedChange,
                enabled = enabled,
                role = Role.Switch
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(pixelUnits(TRACK_WIDTH), pixelUnits(TRACK_HEIGHT))
                .pixelBox(fill = track, outline = pixel.outline, steps = 1)
        ) {
            val x = if (checked) TRACK_WIDTH - KNOB_GAP - KNOB else KNOB_GAP
            Box(
                Modifier
                    .offset(pixelUnits(x), pixelUnits(KNOB_GAP))
                    .size(pixelUnits(KNOB))
                    .background(knob)
            )
        }
    }
}

package com.plewciozaur34.focustoad.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.Shapes
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** The size of one pixel of the pixel look. Every line and corner step is a whole number of these. */
val PixelUnit = 3.dp

/** [PixelUnit] in screen pixels, rounded to a whole number so edges stay sharp. */
fun Density.pixelUnitPx(): Float = PixelUnit.toPx().roundToInt().coerceAtLeast(1).toFloat()

/** [units] pixel units as dp, for padding that lines up with the drawn pixels. */
fun pixelUnits(units: Int): Dp = PixelUnit * units

/**
 * A rectangle whose corners go down in [steps] square steps of one [PixelUnit], instead of curving.
 * It is a corner-based shape only because Material's [Shapes] needs one: the corner size carries
 * the screen size of the steps.
 */
class PixelShape(private val steps: Int) : CornerBasedShape(
    topStart = CornerSize(PixelUnit * steps),
    topEnd = CornerSize(PixelUnit * steps),
    bottomEnd = CornerSize(PixelUnit * steps),
    bottomStart = CornerSize(PixelUnit * steps)
) {
    // Material asks for copies with only some corners rounded, such as only the top ones for a
    // text field. Those get all four corners stepped instead: one corner style for every box.
    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize
    ) = PixelShape(steps)

    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection
    ): Outline {
        // Rounded to whole screen pixels, like pixelUnitPx.
        val unit = if (steps > 0) (topStart / steps).roundToInt().coerceAtLeast(1).toFloat() else 1f
        return Outline.Generic(steppedPath(size, unit, steps))
    }

    override fun equals(other: Any?) = other is PixelShape && other.steps == steps

    override fun hashCode() = steps
}

/** The outline of [PixelShape], in a box of [size] with steps of [unit] screen pixels. */
fun steppedPath(size: Size, unit: Float, steps: Int): Path {
    val w = size.width
    val h = size.height
    // A box too small for the steps gets fewer of them.
    val s = minOf(steps, (minOf(w, h) / (2 * unit)).toInt()).coerceAtLeast(0)
    val u = unit
    return Path().apply {
        moveTo(s * u, 0f)
        lineTo(w - s * u, 0f)
        for (i in 1..s) {
            lineTo(w - (s - i + 1) * u, i * u)
            lineTo(w - (s - i) * u, i * u)
        }
        lineTo(w, h - s * u)
        for (i in 1..s) {
            lineTo(w - i * u, h - (s - i + 1) * u)
            lineTo(w - i * u, h - (s - i) * u)
        }
        lineTo(s * u, h)
        for (i in 1..s) {
            lineTo((s - i + 1) * u, h - i * u)
            lineTo((s - i) * u, h - i * u)
        }
        lineTo(0f, s * u)
        for (i in 1..s) {
            lineTo(i * u, (s - i + 1) * u)
            lineTo(i * u, (s - i) * u)
        }
        close()
    }
}

// Square, stepped corners. Buttons use medium, cards and dialogs large.
val Shapes = Shapes(
    extraSmall = PixelShape(1),
    small = PixelShape(1),
    medium = PixelShape(2),
    large = PixelShape(2),
    extraLarge = PixelShape(3)
)

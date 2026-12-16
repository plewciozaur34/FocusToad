package com.plewciozaur34.focustoad.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.plewciozaur34.focustoad.R

// Pixelify Sans is one file holding every weight from 400 to 700.
@OptIn(ExperimentalTextApi::class)
private fun pixelify(weight: FontWeight) = Font(
    R.font.pixelify_sans,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

/** Pixelify Sans, the first pixel font tried. Kept to switch back to. */
@Suppress("unused")
private val PixelifySans = FontFamily(
    pixelify(FontWeight.Normal),
    pixelify(FontWeight.Medium),
    pixelify(FontWeight.SemiBold),
    pixelify(FontWeight.Bold)
)

// Geist Pixel has only one weight. The same file is given for each weight that is used, so Android
// draws it as it is instead of making a blurry bold out of it. Its pixels are squares by default.
private fun geist(weight: FontWeight) = Font(R.font.geist_pixel, weight = weight)

/** Geist Pixel, the second pixel font tried. Kept to switch back to. */
@Suppress("unused")
private val GeistPixel = FontFamily(
    geist(FontWeight.Normal),
    geist(FontWeight.Medium),
    geist(FontWeight.SemiBold),
    geist(FontWeight.Bold)
)

// VT323 also has only one weight, so it is given the same way as Geist Pixel.
private fun vt323(weight: FontWeight) = Font(R.font.vt323, weight = weight)

/** VT323, a terminal-style pixel font. */
private val Vt323 = FontFamily(
    vt323(FontWeight.Normal),
    vt323(FontWeight.Medium),
    vt323(FontWeight.SemiBold),
    vt323(FontWeight.Bold)
)

/** The pixel font, used for all text. */
val PixelFont = Vt323

// VT323's letters are small for their font size: its capitals are 0.56 of it, Geist Pixel's 0.72.
// Every size is made 1.3 times bigger so text looks as big as it did in Geist Pixel. Line heights
// stay as they are, except where a line would now be shorter than the font size (the biggest
// styles), so wrapped lines never overlap. Set to 1f for Geist Pixel or Pixelify Sans.
private const val PixelFontScale = 1.3f

// No extra space between letters: a pixel font is already spaced on its grid.
private fun TextStyle.pixel(): TextStyle {
    val size = fontSize * PixelFontScale
    return copy(
        fontFamily = PixelFont,
        fontSize = size,
        lineHeight = if (lineHeight.value < size.value) size else lineHeight,
        letterSpacing = 0.sp
    )
}

private val Material = Typography()

// Material's standard sizes, in the pixel font.
val Typography = Typography(
    displayLarge = Material.displayLarge.pixel(),
    displayMedium = Material.displayMedium.pixel(),
    displaySmall = Material.displaySmall.pixel(),
    headlineLarge = Material.headlineLarge.pixel(),
    headlineMedium = Material.headlineMedium.pixel(),
    headlineSmall = Material.headlineSmall.pixel(),
    titleLarge = Material.titleLarge.pixel(),
    titleMedium = Material.titleMedium.pixel(),
    titleSmall = Material.titleSmall.pixel(),
    bodyLarge = Material.bodyLarge.pixel(),
    bodyMedium = Material.bodyMedium.pixel(),
    bodySmall = Material.bodySmall.pixel(),
    labelLarge = Material.labelLarge.pixel(),
    labelMedium = Material.labelMedium.pixel(),
    labelSmall = Material.labelSmall.pixel()
)

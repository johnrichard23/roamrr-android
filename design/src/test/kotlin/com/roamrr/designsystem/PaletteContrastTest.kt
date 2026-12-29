package com.roamrr.designsystem

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class PaletteContrastTest {
    private fun channel(c: Float): Double =
        if (c <= 0.03928f) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

    private fun luminance(color: Color): Double =
        0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)

    private fun contrast(fg: Color, bg: Color): Double {
        val l1 = luminance(fg)
        val l2 = luminance(bg)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    @Test
    fun lightModeBodyContrastMeetsWCAGAA() {
        assertTrue(contrast(RoamrrColors.LightOnSurface, RoamrrColors.LightCanvas) >= 4.5)
        assertTrue(contrast(RoamrrColors.LightOnSurface, RoamrrColors.LightSurface) >= 4.5)
        assertTrue(contrast(RoamrrColors.LightOnSurfaceMuted, RoamrrColors.LightCanvas) >= 4.5)
        assertTrue(contrast(RoamrrColors.LightOnPrimary, RoamrrColors.LightPrimary) >= 4.5)
        assertTrue(contrast(RoamrrColors.LightOnPrimaryContainer, RoamrrColors.LightPrimaryContainer) >= 4.5)
    }

    @Test
    fun darkModeBodyContrastMeetsWCAGAA() {
        assertTrue(contrast(RoamrrColors.DarkOnSurface, RoamrrColors.DarkCanvas) >= 4.5)
        assertTrue(contrast(RoamrrColors.DarkOnSurface, RoamrrColors.DarkSurface) >= 4.5)
        assertTrue(contrast(RoamrrColors.DarkOnSurfaceMuted, RoamrrColors.DarkCanvas) >= 4.5)
        assertTrue(contrast(RoamrrColors.DarkOnPrimary, RoamrrColors.DarkPrimary) >= 4.5)
        assertTrue(contrast(RoamrrColors.DarkOnPrimaryContainer, RoamrrColors.DarkPrimaryContainer) >= 4.5)
    }
}

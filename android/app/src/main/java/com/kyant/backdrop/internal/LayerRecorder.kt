/*
 * Vendored from Kyant0/AndroidLiquidGlass (Backdrop), Apache-2.0.
 * See ../../LICENSE.txt. Modified: upstream used a context receiver for the
 * host node (requires a newer Kotlin); here the density comes from the
 * DrawScope receiver instead, which is equivalent at the call sites.
 */
package com.kyant.backdrop.internal

import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toIntSize

internal fun DrawScope.recordLayer(
    layer: GraphicsLayer,
    size: IntSize = this.size.toIntSize(),
    block: DrawScope.() -> Unit
) {
    val density = Density(density = this.density, fontScale = this.fontScale)
    layer.record(size) {
        val prevDensity = drawContext.density
        drawContext.density = density
        try {
            this.block()
        } finally {
            drawContext.density = prevDensity
        }
    }
}

/*
 * Vendored from Kyant0/AndroidLiquidGlass (Backdrop), Apache-2.0.
 * See ../../LICENSE.txt. Modified for Compose 1.7: there is no
 * Paint.nativePaint extension yet — AndroidPaint.asFrameworkPaint() is the
 * 1.7 accessor, and Paint.shader already is android.graphics.Shader.
 */
package com.kyant.backdrop.internal

import android.graphics.BlurMaskFilter
import androidx.compose.ui.graphics.AndroidPaint
import androidx.compose.ui.graphics.Paint
import com.kyant.backdrop.RuntimeShader
import com.kyant.backdrop.asAndroidRuntimeShader

internal fun Paint.blur(radius: Float) {
    (this as? AndroidPaint)?.asFrameworkPaint()?.maskFilter =
        if (radius > 0f) BlurMaskFilter(radius, BlurMaskFilter.Blur.NORMAL)
        else null
}

internal fun Paint.setRuntimeShader(runtimeShader: RuntimeShader?) {
    shader = runtimeShader?.asAndroidRuntimeShader()
}

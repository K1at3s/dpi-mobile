/*
 * Vendored from Kyant0/AndroidLiquidGlass (Backdrop), Apache-2.0.
 * See ../LICENSE.txt. expect/actual declarations merged into the Android
 * implementation for this single-target app.
 */
package com.kyant.backdrop

import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast

@ChecksSdkIntAtLeast(Build.VERSION_CODES.S)
fun isRenderEffectSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@ChecksSdkIntAtLeast(Build.VERSION_CODES.TIRAMISU)
fun isRuntimeShaderSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

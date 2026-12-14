/*
 * Vendored from Kyant0/AndroidLiquidGlass (Backdrop), Apache-2.0.
 * See ../LICENSE.txt.
 */
package com.kyant.backdrop

import android.annotation.SuppressLint

sealed interface RuntimeShaderCache {

    fun obtainRuntimeShader(key: String, string: String): RuntimeShader
}

internal class RuntimeShaderCacheImpl : RuntimeShaderCache {

    private val runtimeShaders = mutableMapOf<String, RuntimeShader>()

    // Callers (Lens, runtimeShaderEffect) gate on isRuntimeShaderSupported()
    // before reaching this; the check() keeps misuse on API < 33 loud instead
    // of crashing inside the framework RuntimeShader constructor.
    @SuppressLint("NewApi")
    override fun obtainRuntimeShader(key: String, string: String): RuntimeShader {
        check(isRuntimeShaderSupported()) { "RuntimeShader requires API 33+" }
        return runtimeShaders.getOrPut(key) { RuntimeShader(string) }
    }

    fun clear() {
        runtimeShaders.clear()
    }
}

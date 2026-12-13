package com.k1at3s.dpimobile.util

import android.app.ActivityManager
import android.content.Context
import com.k1at3s.dpimobile.data.GlassMode

/**
 * Device-capability heuristic used ONLY for the first-run default glass mode.
 * The liquid-glass materials (backdrop blur + AGSL lens shader) are animated
 * every frame; on genuinely weak hardware that reads as scroll/tab jank, so
 * such devices start with glass OFF. Once stored, the user's explicit choice
 * always wins — this never overrides a saved preference.
 */
object DevicePerformance {

    private const val GIB = 1024L * 1024L * 1024L

    // At/below 3 GiB total RAM the continuous backdrop sampling is not worth it.
    private const val LOW_RAM_BYTES = 3L * GIB

    // Weak-CPU budget devices: 4 or fewer cores AND at most 4 GiB RAM.
    private const val WEAK_CPU_MAX_CORES = 4
    private const val WEAK_CPU_MAX_RAM_BYTES = 4L * GIB

    private const val GLES_3_0 = 0x00030000

    /**
     * Pure decision so it is unit-testable without Android framework types.
     * Unknown signals (0) must never force glass off on their own.
     */
    fun recommendedDefaultGlassMode(
        isLowRamDevice: Boolean,
        totalRamBytes: Long,
        cpuCores: Int,
        glEsVersion: Int,
    ): GlassMode = when {
        isLowRamDevice -> GlassMode.OFF
        // Pre-GLES3 GPUs cannot run the blur/lens pipeline at a sane cost.
        glEsVersion in 1 until GLES_3_0 -> GlassMode.OFF
        totalRamBytes in 1..LOW_RAM_BYTES -> GlassMode.OFF
        cpuCores in 1..WEAK_CPU_MAX_CORES &&
            totalRamBytes in 1..WEAK_CPU_MAX_RAM_BYTES -> GlassMode.OFF
        else -> GlassMode.SOFT
    }

    fun recommendedDefaultGlassMode(context: Context): GlassMode = try {
        val activityManager = context.getSystemService(ActivityManager::class.java)
            ?: return GlassMode.SOFT
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        recommendedDefaultGlassMode(
            isLowRamDevice = activityManager.isLowRamDevice,
            totalRamBytes = memoryInfo.totalMem,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            glEsVersion = activityManager.deviceConfigurationInfo.reqGlEsVersion,
        )
    } catch (_: Exception) {
        GlassMode.SOFT
    }
}

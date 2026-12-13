package com.k1at3s.dpimobile.util

import android.app.ActivityManager
import android.content.Context
import com.k1at3s.dpimobile.data.GlassMode

/**
 * Rendering-cost tier of the device. The liquid-glass materials (full-screen
 * backdrop capture + per-element blur/lens passes) are priced for capable
 * GPUs; this tier lets weak hardware degrade gracefully instead of janking,
 * while strong devices keep the full material stack untouched.
 */
enum class PerfTier { LOW, MID, HIGH }

/**
 * Device-capability heuristic with two consumers:
 *  - the first-run default glass mode (LOW devices start with glass OFF), and
 *  - runtime glass-cost scaling (see LiquidGlass: LOW skips backdrop blur,
 *    MID shrinks the blur radius and skips the lens shader pass).
 *
 * A stored user preference always wins over the default; the tier only
 * changes how expensive an enabled glass mode is rendered, never forbids it.
 */
object DevicePerformance {

    private const val GIB = 1024L * 1024L * 1024L

    // At/below 3 GiB total RAM the continuous backdrop sampling is not worth it.
    private const val LOW_RAM_BYTES = 3L * GIB

    // Weak-CPU budget devices: 4 or fewer cores AND at most 4 GiB RAM.
    private const val WEAK_CPU_MAX_CORES = 4
    private const val WEAK_CPU_MAX_RAM_BYTES = 4L * GIB

    private const val MID_RAM_BYTES = 4L * GIB

    private const val GLES_3_0 = 0x00030000

    /**
     * Pure decision so it is unit-testable without Android framework types.
     * Unknown signals (0) must never force a device into a lower tier.
     */
    fun perfTier(
        isLowRamDevice: Boolean,
        totalRamBytes: Long,
        cpuCores: Int,
        glEsVersion: Int,
    ): PerfTier = when {
        isLowRamDevice -> PerfTier.LOW
        // Pre-GLES3 GPUs cannot run the blur/lens pipeline at a sane cost.
        glEsVersion in 1 until GLES_3_0 -> PerfTier.LOW
        totalRamBytes in 1..LOW_RAM_BYTES -> PerfTier.LOW
        cpuCores in 1..WEAK_CPU_MAX_CORES &&
            totalRamBytes in 1..WEAK_CPU_MAX_RAM_BYTES -> PerfTier.LOW
        totalRamBytes in 1..MID_RAM_BYTES -> PerfTier.MID
        cpuCores in 1..WEAK_CPU_MAX_CORES -> PerfTier.MID
        else -> PerfTier.HIGH
    }

    fun recommendedDefaultGlassMode(
        isLowRamDevice: Boolean,
        totalRamBytes: Long,
        cpuCores: Int,
        glEsVersion: Int,
    ): GlassMode =
        if (perfTier(isLowRamDevice, totalRamBytes, cpuCores, glEsVersion) == PerfTier.LOW) {
            GlassMode.OFF
        } else {
            GlassMode.SOFT
        }

    private data class Signals(
        val isLowRamDevice: Boolean,
        val totalRamBytes: Long,
        val cpuCores: Int,
        val glEsVersion: Int,
    )

    private fun collectSignals(context: Context): Signals = try {
        val activityManager = context.getSystemService(ActivityManager::class.java)
            ?: return Signals(false, 0L, 0, 0)
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        Signals(
            isLowRamDevice = activityManager.isLowRamDevice,
            totalRamBytes = memoryInfo.totalMem,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            glEsVersion = activityManager.deviceConfigurationInfo.reqGlEsVersion,
        )
    } catch (_: Exception) {
        Signals(false, 0L, 0, 0)
    }

    fun recommendedDefaultGlassMode(context: Context): GlassMode =
        if (perfTier(context) == PerfTier.LOW) GlassMode.OFF else GlassMode.SOFT

    @Volatile
    private var cachedTier: PerfTier? = null

    /** Device tier for this process's lifetime; signals do not change at runtime. */
    fun perfTier(context: Context): PerfTier {
        cachedTier?.let { return it }
        val signals = collectSignals(context.applicationContext)
        val tier = perfTier(
            signals.isLowRamDevice,
            signals.totalRamBytes,
            signals.cpuCores,
            signals.glEsVersion,
        )
        cachedTier = tier
        return tier
    }
}

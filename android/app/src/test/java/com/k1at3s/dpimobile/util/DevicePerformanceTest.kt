package com.k1at3s.dpimobile.util

import com.k1at3s.dpimobile.data.GlassMode
import com.k1at3s.dpimobile.util.PerfTier
import org.junit.Assert.assertEquals
import org.junit.Test

class DevicePerformanceTest {

    private val gib = 1024L * 1024 * 1024

    @Test
    fun `low ram device flag forces glass off`() {
        assertEquals(
            GlassMode.OFF,
            DevicePerformance.recommendedDefaultGlassMode(
                isLowRamDevice = true,
                totalRamBytes = 8 * gib,
                cpuCores = 8,
                glEsVersion = 0x00032000,
            ),
        )
    }

    @Test
    fun `pre GLES3 gpu forces glass off`() {
        assertEquals(
            GlassMode.OFF,
            DevicePerformance.recommendedDefaultGlassMode(
                isLowRamDevice = false,
                totalRamBytes = 6 * gib,
                cpuCores = 8,
                glEsVersion = 0x00020000,
            ),
        )
    }

    @Test
    fun `at or below 3 GiB ram defaults glass off`() {
        assertEquals(
            GlassMode.OFF,
            DevicePerformance.recommendedDefaultGlassMode(false, 2 * gib, 8, 0x00032000),
        )
        assertEquals(
            GlassMode.OFF,
            DevicePerformance.recommendedDefaultGlassMode(false, 3 * gib, 8, 0x00032000),
        )
    }

    @Test
    fun `weak cpu needs low ram too`() {
        // 4 cores + 4 GiB: budget-class, glass off.
        assertEquals(
            GlassMode.OFF,
            DevicePerformance.recommendedDefaultGlassMode(false, 4 * gib, 4, 0x00032000),
        )
        // 4 cores but 6 GiB: cores alone are not enough.
        assertEquals(
            GlassMode.SOFT,
            DevicePerformance.recommendedDefaultGlassMode(false, 6 * gib, 4, 0x00032000),
        )
    }

    @Test
    fun `capable device keeps soft glass`() {
        assertEquals(
            GlassMode.SOFT,
            DevicePerformance.recommendedDefaultGlassMode(false, 8 * gib, 8, 0x00032000),
        )
        assertEquals(
            GlassMode.SOFT,
            DevicePerformance.recommendedDefaultGlassMode(false, 4 * gib, 8, 0x00032000),
        )
    }

    @Test
    fun `unknown signals never force glass off`() {
        assertEquals(
            GlassMode.SOFT,
            DevicePerformance.recommendedDefaultGlassMode(false, 0L, 0, 0),
        )
    }

    @Test
    fun `low signals map to LOW tier`() {
        assertEquals(
            PerfTier.LOW,
            DevicePerformance.perfTier(true, 8 * gib, 8, 0x00032000),
        )
        assertEquals(
            PerfTier.LOW,
            DevicePerformance.perfTier(false, 2 * gib, 8, 0x00032000),
        )
        assertEquals(
            PerfTier.LOW,
            DevicePerformance.perfTier(false, 6 * gib, 8, 0x00020000),
        )
        assertEquals(
            PerfTier.LOW,
            DevicePerformance.perfTier(false, 4 * gib, 4, 0x00032000),
        )
    }

    @Test
    fun `middling signals map to MID tier`() {
        assertEquals(
            PerfTier.MID,
            DevicePerformance.perfTier(false, 4 * gib, 8, 0x00032000),
        )
        assertEquals(
            PerfTier.MID,
            DevicePerformance.perfTier(false, 6 * gib, 4, 0x00032000),
        )
    }

    @Test
    fun `strong or unknown signals map to HIGH tier`() {
        assertEquals(
            PerfTier.HIGH,
            DevicePerformance.perfTier(false, 8 * gib, 8, 0x00032000),
        )
        assertEquals(
            PerfTier.HIGH,
            DevicePerformance.perfTier(false, 0L, 0, 0),
        )
    }
}

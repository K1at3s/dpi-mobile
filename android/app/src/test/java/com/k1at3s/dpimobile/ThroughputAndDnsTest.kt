package com.k1at3s.dpimobile

import com.k1at3s.dpimobile.ui.DnsLatencyResult
import com.k1at3s.dpimobile.ui.pickFastestDns
import com.k1at3s.dpimobile.ui.rateBytesPerSec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ThroughputAndDnsTest {

    @Test
    fun `rate converts delta bytes over elapsed ms to bytes per second`() {
        assertEquals(1_000_000L, rateBytesPerSec(1_000_000L, 1_000L))
        assertEquals(500L, rateBytesPerSec(500L, 1_000L))
        assertEquals(2_000L, rateBytesPerSec(1_000L, 500L))
    }

    @Test
    fun `rate is zero for non-positive inputs`() {
        assertEquals(0L, rateBytesPerSec(0L, 1_000L))
        assertEquals(0L, rateBytesPerSec(-5L, 1_000L))
        assertEquals(0L, rateBytesPerSec(1_000L, 0L))
        assertEquals(0L, rateBytesPerSec(1_000L, -1L))
    }

    @Test
    fun `rate saturates instead of overflowing`() {
        assertEquals(Long.MAX_VALUE, rateBytesPerSec(Long.MAX_VALUE, 1L))
    }

    @Test
    fun `pickFastestDns returns the lowest reachable latency`() {
        val results = listOf(
            DnsLatencyResult("Cloudflare", "1.1.1.1", 42L),
            DnsLatencyResult("Google", "8.8.8.8", 17L),
            DnsLatencyResult("AdGuard", "94.140.14.140", null),
            DnsLatencyResult("Quad9", "9.9.9.9", 88L),
        )
        assertEquals("8.8.8.8", pickFastestDns(results)?.address)
    }

    @Test
    fun `pickFastestDns is null when nothing responded`() {
        val results = listOf(
            DnsLatencyResult("Cloudflare", "1.1.1.1", null),
            DnsLatencyResult("Google", "8.8.8.8", null),
        )
        assertNull(pickFastestDns(results))
        assertNull(pickFastestDns(emptyList()))
    }
}

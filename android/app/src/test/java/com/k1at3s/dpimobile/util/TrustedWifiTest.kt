package com.k1at3s.dpimobile.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrustedWifiTest {

    @Test
    fun quotedNamesAreUnwrappedOnce() {
        assertEquals("Home", TrustedWifi.normalizeSsid("\"Home\""))
        assertEquals("\"Home\"", TrustedWifi.normalizeSsid("\"\"Home\"\""))
        assertEquals("Ev Wi-Fi 5G", TrustedWifi.normalizeSsid("\"Ev Wi-Fi 5G\""))
    }

    @Test
    fun hexNamesAreKept() {
        assertEquals("c3286f", TrustedWifi.normalizeSsid("c3286f"))
    }

    @Test
    fun hiddenOrMissingNamesAreNotUsable() {
        assertNull(TrustedWifi.normalizeSsid(null))
        assertNull(TrustedWifi.normalizeSsid("<unknown ssid>"))
        assertNull(TrustedWifi.normalizeSsid("\"\""))
        assertNull(TrustedWifi.normalizeSsid(""))
    }
}

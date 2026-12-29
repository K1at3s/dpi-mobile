package com.k1at3s.dpimobile.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileQrTest {

    private val profile = ConnectionProfile(
        id = "p1",
        name = "Home",
        settings = SettingsBackupPayload(
            dnsAddr = "1.1.1.1",
            splitPackages = listOf("com.example.app"),
        ),
    )

    @Test
    fun profileSurvivesQrRoundTrip() {
        val text = SettingsRepository.encodeProfileForQr(profile)
        assertNotNull(text)
        val parsed = SettingsRepository.parseProfileQr(text!!).getOrThrow()
        assertEquals("Home", parsed.name)
        assertEquals(profile.settings, parsed.settings)
    }

    @Test
    fun devicePreferencesAreNotShared() {
        val personal = profile.copy(
            settings = profile.settings.copy(
                autoConnectOnBoot = true,
                biometricLock = true,
                language = "tr",
                wifiProfileId = "secret-id",
            ),
        )
        val text = SettingsRepository.encodeProfileForQr(personal)!!
        assertFalse(text.contains("secret-id"))
        assertEquals(profile.settings, SettingsRepository.parseProfileQr(text).getOrThrow().settings)
    }

    @Test
    fun scannedProfileIsCleaned() {
        val raw = "dpim-profile:1:" + buildString {
            append("{\"name\":\"Ho\\u202Eme\\n\",\"settings\":{\"chunk_size\":9999,\"biometric_lock\":true,")
            append("\"bypass_domains\":[\"HTTPS://Example.com/x\",\"not a domain\"],")
            append("\"split_packages\":[\"com.example.app\",\"../evil\"]}}")
        }
        val parsed = SettingsRepository.parseProfileQr(raw).getOrThrow()
        assertEquals("Home", parsed.name)
        assertEquals(64, parsed.settings.chunkSize)
        assertFalse(parsed.settings.biometricLock)
        assertEquals(listOf("example.com"), parsed.settings.bypassDomains)
        assertEquals(listOf("com.example.app"), parsed.settings.splitPackages)
    }

    @Test
    fun foreignQrTextIsRejected() {
        assertTrue(SettingsRepository.parseProfileQr("https://example.com").isFailure)
        assertTrue(SettingsRepository.parseProfileQr("dpim-profile:1:{not json").isFailure)
    }

    @Test
    fun oversizedProfileIsNotEncoded() {
        val big = profile.copy(
            settings = profile.settings.copy(
                splitPackages = List(300) { "com.example.application$it.package" },
            ),
        )
        assertNull(SettingsRepository.encodeProfileForQr(big))
    }

    @Test
    fun sessionHistoryDecodesValidJsonAndIgnoresGarbage() {
        assertTrue(SettingsRepository.decodeSessionHistory("").isEmpty())
        assertTrue(SettingsRepository.decodeSessionHistory("not json").isEmpty())
        val decoded = SettingsRepository.decodeSessionHistory(
            """[{"started_at_ms":1000,"ended_at_ms":4000,"bytes_rx":5,"bytes_tx":6}]""",
        )
        assertEquals(1, decoded.size)
        assertEquals(4000L, decoded[0].endedAtMs)
        assertEquals(6L, decoded[0].bytesTx)
    }
}

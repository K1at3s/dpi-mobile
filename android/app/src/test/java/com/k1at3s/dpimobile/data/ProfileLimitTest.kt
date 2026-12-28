package com.k1at3s.dpimobile.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProfileLimitTest {

    private fun profile(id: Int) = ConnectionProfile(id = "p$id", name = "Profile $id", settings = SettingsBackupPayload())

    @Test
    fun newProfileGoesFirstWhileThereIsRoom() {
        val existing = List(MAX_CONNECTION_PROFILES - 1) { profile(it) }
        val updated = SettingsRepository.prependProfile(existing, profile(99))
        assertEquals(listOf(profile(99)) + existing, updated)
    }

    @Test
    fun fullListRejectsNewProfileInsteadOfDroppingTheOldest() {
        val existing = List(MAX_CONNECTION_PROFILES) { profile(it) }
        assertNull(SettingsRepository.prependProfile(existing, profile(99)))
    }
}

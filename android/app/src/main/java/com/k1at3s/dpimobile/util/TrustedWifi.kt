package com.k1at3s.dpimobile.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.wifi.WifiManager
import android.os.Build
import androidx.core.content.ContextCompat

/** Reads the current Wi-Fi name for the trusted Wi-Fi rule. Android hides it without location access. */
object TrustedWifi {
    private const val UNKNOWN_SSID = "<unknown ssid>"

    fun hasLocationAccess(context: Context): Boolean =
        isGranted(context, Manifest.permission.ACCESS_FINE_LOCATION)

    /** The tunnel service runs without a visible screen, so API 29+ also needs "Allow all the time". */
    fun hasBackgroundAccess(context: Context): Boolean =
        hasLocationAccess(context) && (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                isGranted(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            )

    /** Returns null when not on Wi-Fi, location is off, or access was not granted. */
    @Suppress("DEPRECATION")
    fun currentSsid(context: Context): String? {
        if (!hasLocationAccess(context)) return null
        return runCatching {
            context.applicationContext.getSystemService(WifiManager::class.java)?.connectionInfo?.ssid
        }.getOrNull().let(::normalizeSsid)
    }

    /** Text names arrive wrapped in quotes; names that are not valid UTF-8 arrive as bare hex digits. */
    fun normalizeSsid(raw: String?): String? {
        if (raw == null || raw == UNKNOWN_SSID) return null
        val name = if (raw.length >= 2 && raw.startsWith('"') && raw.endsWith('"')) {
            raw.substring(1, raw.length - 1)
        } else {
            raw
        }
        return name.takeIf { it.isNotBlank() }
    }

    private fun isGranted(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}

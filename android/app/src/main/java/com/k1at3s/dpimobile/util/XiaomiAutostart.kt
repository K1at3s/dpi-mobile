package com.k1at3s.dpimobile.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/**
 * MIUI and HyperOS do not restart the tunnel after the system closes the app until "Autostart" is
 * allowed. Apps can neither request that permission nor reliably read it, only open its screen.
 */
object XiaomiAutostart {
    private const val SECURITY_APP = "com.miui.securitycenter"
    private const val AUTOSTART_SCREEN = "com.miui.permcenter.autostart.AutoStartManagementActivity"

    /** Checks for the system app instead of the brand, so custom ROMs on Xiaomi phones are left out. */
    fun isManaged(context: Context): Boolean =
        runCatching { context.packageManager.getPackageInfo(SECURITY_APP, 0) }.isSuccess

    /** Opens the autostart list, or the app info page when that screen is missing or not allowed. */
    fun openSettings(context: Context) {
        val screens = listOf(
            Intent().setClassName(SECURITY_APP, AUTOSTART_SCREEN),
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null),
            ),
        )
        screens.any { runCatching { context.startActivity(it) }.isSuccess }
    }
}

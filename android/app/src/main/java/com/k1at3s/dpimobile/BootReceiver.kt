package com.k1at3s.dpimobile

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.VpnService
import com.k1at3s.dpimobile.data.SettingsRepository
import com.k1at3s.dpimobile.vpn.DpiMobileVpnService
import com.k1at3s.dpimobile.widget.DpiMobileWidgetProvider
import kotlinx.coroutines.runBlocking

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        DpiMobileWidgetProvider.requestUpdate(context)
        val pending = goAsync()
        try {
            val enabled = runBlocking { SettingsRepository(context).current().autoConnectOnBoot }
            if (enabled && VpnService.prepare(context) == null) {
                DpiMobileVpnService.start(context)
            }
        } finally {
            pending.finish()
        }
    }
}

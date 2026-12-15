package com.k1at3s.dpimobile

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.VpnService
import com.k1at3s.dpimobile.data.SettingsRepository
import com.k1at3s.dpimobile.vpn.DpiMobileVpnService
import com.k1at3s.dpimobile.widget.DpiMobileWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val appContext = context.applicationContext ?: context
        DpiMobileWidgetProvider.requestUpdate(appContext)
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val enabled = runCatching {
                    SettingsRepository(appContext).current().autoConnectOnBoot
                }.getOrDefault(false)
                if (enabled && VpnService.prepare(appContext) == null) {
                    DpiMobileVpnService.start(appContext)
                }
            } finally {
                pending.finish()
            }
        }
    }
}

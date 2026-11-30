package com.k1at3s.dpimobile

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.k1at3s.dpimobile.widget.DpiMobileWidgetProvider

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        DpiMobileWidgetProvider.requestUpdate(context)
    }
}

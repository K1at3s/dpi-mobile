package com.k1at3s.dpimobile.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.widget.RemoteViews
import com.k1at3s.dpimobile.MainActivity
import com.k1at3s.dpimobile.R
import com.k1at3s.dpimobile.data.SettingsRepository
import com.k1at3s.dpimobile.vpn.TunnelPhase
import com.k1at3s.dpimobile.vpn.TunnelRuntimeState
import com.k1at3s.dpimobile.util.formatBytes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DpiMobileWidgetDetailProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        if (appWidgetIds.isEmpty()) return
        appWidgetManager.updateAppWidget(appWidgetIds, buildRemoteViews(context))
    }

    companion object {
        private const val REQ_OPEN_APP = 200
        private const val REQ_TOGGLE_WIDGET = 201
        private const val REQ_CONNECT_ACTIVITY = 202
        private const val REQ_PAUSE_WIDGET = 203

        fun requestUpdate(context: Context) {
            val app = context.applicationContext ?: context
            runCatching {
                val mgr = AppWidgetManager.getInstance(app) ?: return
                val ids = mgr.getAppWidgetIds(ComponentName(app, DpiMobileWidgetDetailProvider::class.java))
                if (ids.isNotEmpty()) mgr.updateAppWidget(ids, buildRemoteViews(app))
            }
        }

        private fun buildRemoteViews(context: Context): RemoteViews {
            val snap = TunnelRuntimeState.state.value
            val strings = SettingsRepository.resolveStrings(context)
            val dot = when (snap.phase) {
                TunnelPhase.CONNECTED -> 0xFF30D158.toInt()
                TunnelPhase.CONNECTING -> 0xFFFF9F0A.toInt()
                TunnelPhase.ERROR -> 0xFFFF453A.toInt()
                TunnelPhase.DISCONNECTED -> 0xFF8E8E93.toInt()
            }
            val subtitle = when (snap.phase) {
                TunnelPhase.CONNECTED -> "${strings.widgetStatusConnected} · S${snap.telemetry.stageNumber}"
                TunnelPhase.CONNECTING -> strings.widgetStatusConnecting
                TunnelPhase.ERROR -> snap.errorMessage?.take(40) ?: strings.widgetStatusError
                TunnelPhase.DISCONNECTED -> if (snap.trustedStandby) strings.statusTrustedWifiPaused else strings.widgetStatusOff
            }
            val detail = if (snap.phase == TunnelPhase.CONNECTED) "↓${formatBytes(snap.telemetry.bytesRx)}  ↑${formatBytes(snap.telemetry.bytesTx)} · ${snap.telemetry.activeConnections} conn" else ""
            val action = if (snap.phase == TunnelPhase.CONNECTED || snap.phase == TunnelPhase.CONNECTING) strings.widgetActionDisconnect else strings.widgetActionConnect
            val pauseLabel = strings.notificationActionPause5m

            val openApp = PendingIntent.getActivity(context, REQ_OPEN_APP, Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

            val needsConsent = (snap.phase == TunnelPhase.DISCONNECTED || snap.phase == TunnelPhase.ERROR) &&
                (snap.phase == TunnelPhase.ERROR || runCatching { VpnService.prepare(context) != null }.getOrDefault(true))
            val appLocked = SettingsRepository.readBiometricLockSync(context)
            val togglePi = if (appLocked) {
                openApp
            } else if (needsConsent) {
                PendingIntent.getActivity(context, REQ_CONNECT_ACTIVITY, MainActivity.connectIntent(context).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            } else {
                PendingIntent.getBroadcast(context, REQ_TOGGLE_WIDGET, Intent(context, DpiMobileWidgetActionReceiver::class.java).apply {
                    setAction(DpiMobileWidgetProvider.ACTION_TOGGLE_WIDGET)
                }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            }

            val pausePi = if (appLocked) openApp else PendingIntent.getBroadcast(context, REQ_PAUSE_WIDGET, Intent(context, DpiMobileWidgetActionReceiver::class.java).apply {
                setAction(DpiMobileWidgetProvider.ACTION_PAUSE_WIDGET)
            }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

            return RemoteViews(context.packageName, R.layout.widget_dpi_mobile_detail).apply {
                setInt(R.id.widget_status_dot, "setColorFilter", dot)
                setTextViewText(R.id.widget_title, context.getString(R.string.app_name))
                setTextViewText(R.id.widget_subtitle, subtitle)
                setTextViewText(R.id.widget_detail, detail)
                setTextViewText(R.id.widget_updated, SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()))
                setTextViewText(R.id.widget_toggle_button, action)
                setTextViewText(R.id.widget_pause_button, pauseLabel.ifEmpty { "—" })
                setViewVisibility(R.id.widget_pause_button, if (snap.phase == TunnelPhase.CONNECTED) android.view.View.VISIBLE else android.view.View.GONE)
                setOnClickPendingIntent(R.id.widget_root, openApp)
                setOnClickPendingIntent(R.id.widget_toggle_button, togglePi)
                setOnClickPendingIntent(R.id.widget_pause_button, pausePi)
            }
        }
    }
}

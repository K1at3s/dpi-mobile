package com.k1at3s.dpimobile.vpn

import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.service.quicksettings.PendingIntentActivityWrapper
import androidx.core.service.quicksettings.TileServiceCompat
import com.k1at3s.dpimobile.MainActivity
import com.k1at3s.dpimobile.R
import com.k1at3s.dpimobile.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Quick Settings tile that cycles through saved connection profiles on tap.
 * Long-press still opens the app (settings tab) via the declared preferences activity.
 */
class DpiMobileProfileTileService : TileService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var collectJob: Job? = null

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onStopListening() {
        collectJob?.cancel(); collectJob = null
        super.onStopListening()
    }

    override fun onDestroy() {
        collectJob?.cancel(); scope.cancel()
        super.onDestroy()
    }

    override fun onClick() {
        super.onClick()
        val action = { cycleProfile() }
        if (isLocked) unlockAndRun(action) else action()
    }

    private fun cycleProfile() {
        // Require in-app biometric authentication before mutating settings when
        // app biometric lock is enabled.
        if (SettingsRepository.readBiometricLockSync(applicationContext)) {
            openSettings()
            return
        }
        collectJob?.cancel()
        collectJob = scope.launch {
            val repo = SettingsRepository(applicationContext)
            val profiles = repo.profilesFlow.first()
            if (profiles.isEmpty()) {
                openSettings()
                return@launch
            }
            val settings = repo.current()
            val currentPayload = SettingsRepository.settingsToPayload(settings)
            val currentIdx = profiles.indexOfFirst { SettingsRepository.tunnelMatches(it.settings, currentPayload) }
            val nextIdx = if (currentIdx < 0) 0 else (currentIdx + 1) % profiles.size
            val next = profiles[nextIdx]
            if (repo.applyConnectionProfile(next.id)) {
                DpiMobileVpnService.refreshLocalizedSurfaces(applicationContext)
                if (TunnelRuntimeState.state.value.phase == TunnelPhase.CONNECTED) {
                    DpiMobileVpnService.reconnect(applicationContext)
                }
            }
            refreshTile()
        }
    }

    private fun openSettings() {
        val launch = Intent(applicationContext, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(MainActivity.EXTRA_OPEN_SETTINGS, true)
        }
        val wrapper = PendingIntentActivityWrapper(applicationContext, 11, launch, 0, false)
        TileServiceCompat.startActivityAndCollapse(this, wrapper)
    }

    private fun refreshTile() {
        val tile = qsTile ?: return
        collectJob?.cancel()
        collectJob = scope.launch {
            val repo = SettingsRepository(applicationContext)
            val profiles = repo.profilesFlow.first()
            val settings = repo.current()
            val currentPayload = SettingsRepository.settingsToPayload(settings)
            val idx = profiles.indexOfFirst { SettingsRepository.tunnelMatches(it.settings, currentPayload) }
            val strings = SettingsRepository.resolveStrings(applicationContext)
            tile.label = strings.tileProfileLabel
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = if (profiles.isEmpty()) strings.tileProfileNone else {
                    val nextIdx = if (idx < 0) 0 else (idx + 1) % profiles.size
                    "${profiles[nextIdx].name} →"
                }
            }
            tile.state = if (profiles.isEmpty()) Tile.STATE_UNAVAILABLE else Tile.STATE_INACTIVE
            tile.updateTile()
        }
    }
}

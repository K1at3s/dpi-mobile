package com.k1at3s.dpimobile

import android.Manifest
import android.app.Activity
import android.content.ComponentName
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.ConnectivityManager
import android.net.VpnService
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
import androidx.lifecycle.repeatOnLifecycle
import com.k1at3s.dpimobile.data.ApkInstaller
import com.k1at3s.dpimobile.data.GlassMode
import com.k1at3s.dpimobile.data.InstallLaunchResult
import com.k1at3s.dpimobile.data.SettingsRepository
import com.k1at3s.dpimobile.ui.UpdateStatus
import com.k1at3s.dpimobile.ui.DpiMobileViewModel
import com.k1at3s.dpimobile.ui.chrome.FloatingLiquidGlassTabBar
import com.k1at3s.dpimobile.ui.chrome.FloatingLiveTunnelAccessoryPill
import com.k1at3s.dpimobile.ui.chrome.MainTab
import com.k1at3s.dpimobile.ui.chrome.TopReconnectGlassPopup
import com.k1at3s.dpimobile.ui.chrome.rememberChromeAccessibilityState
import com.k1at3s.dpimobile.ui.components.LocalBottomChromePadding
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.k1at3s.dpimobile.ui.components.LocalGlassBackdropLayer
import com.k1at3s.dpimobile.ui.components.LocalCanvasGlassBackdropLayer
import com.k1at3s.dpimobile.ui.components.LocalGlassLightAngle
import com.k1at3s.dpimobile.ui.components.ambientCanvasBackground
import com.k1at3s.dpimobile.ui.components.LocalGlassMode
import com.k1at3s.dpimobile.ui.components.LocalPerfTier
import com.k1at3s.dpimobile.ui.components.LocalIncreaseContrast
import com.k1at3s.dpimobile.ui.components.LocalReduceMotion
import com.k1at3s.dpimobile.ui.components.LocalReduceTransparency
import com.k1at3s.dpimobile.ui.components.LocalTopOverlayPadding
import com.k1at3s.dpimobile.ui.components.MinimalSnackbarHost
import com.k1at3s.dpimobile.ui.components.DpiMobileMotion
import com.k1at3s.dpimobile.ui.i18n.LocalDpiMobileStrings
import com.k1at3s.dpimobile.ui.i18n.DpiMobileStrings
import com.k1at3s.dpimobile.ui.screens.AppsScreen
import com.k1at3s.dpimobile.ui.screens.SettingsScreen
import com.k1at3s.dpimobile.ui.screens.TunnelScreen
import com.k1at3s.dpimobile.ui.screens.UpdateBannerInfo
import com.k1at3s.dpimobile.ui.theme.DpiMobileTextStyles
import com.k1at3s.dpimobile.ui.theme.DpiMobileTheme
import com.k1at3s.dpimobile.ui.theme.DpiMobileThemeTokens
import com.k1at3s.dpimobile.util.DevicePerformance
import com.k1at3s.dpimobile.util.PerfTier
import com.k1at3s.dpimobile.vpn.TunnelPhase
import com.k1at3s.dpimobile.vpn.DpiMobileVpnService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale

private class SettingsFileTooLargeException : Exception()

private data class UiFeedbackEvent(
    val message: String,
    val actionLabel: String? = null,
    val duration: SnackbarDuration = SnackbarDuration.Short,
    val onAction: (() -> Unit)? = null,
)

class MainActivity : FragmentActivity() {

    private val viewModel: DpiMobileViewModel by viewModels()
    private val uiFeedback = Channel<UiFeedbackEvent>(Channel.BUFFERED)
    private val uiFeedbackEvents: Flow<UiFeedbackEvent> = uiFeedback.receiveAsFlow()
    private var notificationPermissionRequestedThisSession = false
    private val isUnlocked get() = viewModel.appUnlocked
    private val tabRequests = Channel<MainTab>(Channel.CONFLATED)
    private val tabRequestEvents: Flow<MainTab> = tabRequests.receiveAsFlow()
    private var biometricPromptJob: Job? = null
    private var biometricPromptShowing = false
    private var lastAuthDebug: String = ""
    private var pendingAutoConnect = false
    private var suppressNextLockOnStop = false
    private var pausedForOwnLaunch = false

    private fun applySecureWindowFlag(secure: Boolean) {
        if (secure) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    private fun recordBiometricDebug(info: String) {
        lastAuthDebug = info
        SettingsRepository.writeBiometricDebug(this, info)
    }

    private fun flushUnlockedActions() {
        if (!isUnlocked.value) return
        if (pendingAutoConnect) {
            pendingAutoConnect = false
            // Starting again would only restart a tunnel that is already up.
            if (!isConnectedOrConnecting()) requestConnect()
        }
        val pendingApk = viewModel.consumePendingInstallIfPermitted(
            canInstall = ApkInstaller.canRequestPackageInstalls(this),
        )
        if (pendingApk != null) {
            launchApkInstall(pendingApk)
        }
    }

    override fun onStart() {
        super.onStart()
        suppressNextLockOnStop = false
        val stoppedAt = viewModel.unlockedStopAtMs
        viewModel.unlockedStopAtMs = 0L
        if (stoppedAt > 0L &&
            SystemClock.elapsedRealtime() - stoppedAt > UNLOCKED_STOP_GRACE_MS &&
            SettingsRepository.readBiometricLockSync(this)
        ) {
            isUnlocked.value = false
        }
    }

    override fun onResume() {
        super.onResume()
        pausedForOwnLaunch = false
        maybePromptBiometric()
        viewModel.checkForUpdates(manual = false)
    }

    override fun onPause() {
        super.onPause()
        // Not cleared in onResume: a result delivered just before it may already have launched the
        // next screen, as the QR scanner is after the camera permission dialog.
        pausedForOwnLaunch = suppressNextLockOnStop
        suppressNextLockOnStop = false
    }

    override fun onStop() {
        super.onStop()
        if (isChangingConfigurations || !SettingsRepository.readBiometricLockSync(this)) return
        if (pausedForOwnLaunch) {
            viewModel.unlockedStopAtMs = SystemClock.elapsedRealtime()
        } else {
            isUnlocked.value = false
        }
    }

    /** Screens of this app, such as the QR scanner, must not lock the app or their result is lost. */
    @Suppress("DEPRECATION")
    @Deprecated("Overridden only to observe launches")
    override fun startActivityForResult(intent: Intent, requestCode: Int, options: Bundle?) {
        if (intent.component?.packageName == packageName) suppressNextLockOnStop = true
        super.startActivityForResult(intent, requestCode, options)
    }

    private fun maybePromptBiometric() {
        if (biometricPromptShowing) return
        biometricPromptJob?.cancel()
        biometricPromptJob = lifecycleScope.launch {
            // Read the persisted setting from storage, NOT viewModel.settings.value:
            // on cold start that StateFlow still holds its seed default
            // (biometricLock=false) until DataStore emits, which made the lock
            // silently never engage at launch.
            val enabled = runCatching { viewModel.currentSettings().biometricLock }
                .getOrDefault(false)
            // Self-heal the synchronous mirror for installs predating it.
            SettingsRepository.writeBiometricMirror(this@MainActivity, enabled)
            applySecureWindowFlag(enabled)
            recordBiometricDebug("enabled=$enabled")
            if (!enabled) {
                isUnlocked.value = true
                flushUnlockedActions()
                return@launch
            }
            if (isUnlocked.value) {
                flushUnlockedActions()
                return@launch
            }
            val authenticators = resolveBiometricAuthenticators()
            if (authenticators == null) {
                // No usable authenticator enrolled: never brick the user out.
                isUnlocked.value = true
                flushUnlockedActions()
                return@launch
            }
            isUnlocked.value = false
            showBiometricPrompt(authenticators)
        }
    }

    /**
     * Picks a *valid* authenticator combination. BIOMETRIC_STRONG and
     * BIOMETRIC_WEAK are mutually exclusive strength tiers: combining them
     * (STRONG|WEAK|DEVICE_CREDENTIAL) is rejected by the framework, which
     * previously made canAuthenticate() fail and silently skipped the lock.
     * Prefer STRONG (fingerprint / class-3 face); fall back to WEAK
     * (class-2 face, common on Xiaomi/HyperOS). DEVICE_CREDENTIAL (PIN)
     * is the fallback in both cases.
     */
    private fun resolveBiometricAuthenticators(): Int? {
        val manager = BiometricManager.from(this)
        val strong = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        val strongCode = manager.canAuthenticate(strong)
        if (strongCode == BiometricManager.BIOMETRIC_SUCCESS) {
            recordBiometricDebug("enabled=true strong=$strongCode chosen=strong")
            return strong
        }
        val weak = BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        val weakCode = manager.canAuthenticate(weak)
        val chosen = if (weakCode == BiometricManager.BIOMETRIC_SUCCESS) "weak" else "none"
        recordBiometricDebug("enabled=true strong=$strongCode weak=$weakCode chosen=$chosen")
        return if (weakCode == BiometricManager.BIOMETRIC_SUCCESS) weak else null
    }

    private fun showBiometricPrompt(
        authenticators: Int,
        onAuthenticated: (() -> Unit)? = null,
    ) {
        biometricPromptShowing = true
        val strings = localizedStrings()
        val prompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    biometricPromptShowing = false
                    if (onAuthenticated != null) {
                        onAuthenticated()
                    } else {
                        isUnlocked.value = true
                        flushUnlockedActions()
                    }
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    // Any dismissal (back/cancel/timeout/lockout) keeps the app
                    // locked; the lock screen's Retry action re-prompts. The
                    // previous behaviour unlocked on cancel, defeating the lock.
                    biometricPromptShowing = false
                    recordBiometricDebug("$lastAuthDebug promptError=$errorCode")
                }
            },
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(strings.biometricPromptTitle)
            .setSubtitle(strings.biometricPromptSubtitle)
            .setAllowedAuthenticators(authenticators)
            .setConfirmationRequired(false)
            .build()
        try {
            prompt.authenticate(info)
        } catch (e: Exception) {
            biometricPromptShowing = false
            recordBiometricDebug("$lastAuthDebug authenticateException=${e.javaClass.simpleName}")
        }
    }

    private fun handleBiometricLockToggle(enable: Boolean) {
        val authenticators = resolveBiometricAuthenticators()
        if (enable) {
            if (authenticators == null) {
                uiFeedback.trySend(UiFeedbackEvent(message = localizedStrings().biometricPromptSubtitle))
                return
            }
            applySecureWindowFlag(true)
            viewModel.setBiometricLock(true)
        } else {
            if (authenticators == null) {
                applySecureWindowFlag(false)
                viewModel.setBiometricLock(false)
                return
            }
            showBiometricPrompt(authenticators) {
                applySecureWindowFlag(false)
                viewModel.setBiometricLock(false)
            }
        }
    }

    private fun localizedStrings(): DpiMobileStrings = SettingsRepository.resolveStrings(this)

    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            startVpnServiceWithPermissions()
        } else {
            uiFeedback.trySend(UiFeedbackEvent(message = localizedStrings().feedbackVpnPermissionDenied))
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val strings = localizedStrings()
        if (!granted) {
            uiFeedback.trySend(
                UiFeedbackEvent(
                    message = strings.notificationPermissionHint,
                    actionLabel = strings.notificationSettingsAction,
                    duration = SnackbarDuration.Long,
                    onAction = ::openAppNotificationSettings,
                ),
            )
        }
        // Re-verify VPN consent before calling startForegroundService() in case it was revoked while dialog was open.
        if (VpnService.prepare(this) == null) {
            DpiMobileVpnService.start(this)
        } else {
            uiFeedback.trySend(UiFeedbackEvent(message = strings.feedbackVpnPermissionRequired))
        }
    }

    private val exportSettingsLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch(Dispatchers.IO) {
            val strings = localizedStrings()
            val payload = runCatching { viewModel.exportSettingsJsonSnapshot() }.getOrElse {
                uiFeedback.trySend(UiFeedbackEvent(message = strings.feedbackExportSerializeFailed))
                return@launch
            }
            val written = runCatching {
                val stream = runCatching {
                    contentResolver.openOutputStream(uri, "wt")
                }.getOrElse {
                    contentResolver.openOutputStream(uri)
                }
                stream?.use { out ->
                    out.write(payload.toByteArray(Charsets.UTF_8))
                    out.flush()
                    true
                } ?: false
            }.getOrDefault(false)
            uiFeedback.trySend(
                UiFeedbackEvent(
                    message = if (written) {
                        strings.feedbackSettingsExported
                    } else {
                        strings.feedbackSettingsExportFailed
                    },
                ),
            )
        }
    }

    private val importSettingsLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch(Dispatchers.IO) {
            val strings = localizedStrings()
            val readResult = runCatching {
                contentResolver.openInputStream(uri)?.use { stream ->
                    val buffer = ByteArray(8192)
                    val out = ByteArrayOutputStream()
                    var total = 0
                    while (true) {
                        val read = stream.read(buffer)
                        if (read < 0) break
                        if (read > 0) {
                            total += read
                            if (total > MAX_IMPORT_BYTES) {
                                throw SettingsFileTooLargeException()
                            }
                            out.write(buffer, 0, read)
                        }
                    }
                    out.toString(Charsets.UTF_8.name()).removePrefix("\uFEFF")
                } ?: error("Could not open settings file")
            }

            if (readResult.isFailure) {
                val message = when (readResult.exceptionOrNull()) {
                    is SettingsFileTooLargeException -> strings.feedbackImportFileTooLarge
                    else -> strings.feedbackImportReadFailed
                }
                uiFeedback.trySend(UiFeedbackEvent(message = message))
                return@launch
            }

            val rawJson = readResult.getOrThrow()
            if (rawJson.isBlank()) {
                uiFeedback.trySend(UiFeedbackEvent(message = strings.feedbackImportFileEmpty))
                return@launch
            }

            withContext(Dispatchers.Main.immediate) {
                if (SettingsRepository.isEncryptedBackupEnvelope(rawJson)) viewModel.setPendingEncryptedImport(rawJson)
                else viewModel.importSettingsJson(rawJson)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installCrashLogger(applicationContext)
        enableEdgeToEdge()
        // The view model starts locked when the synchronous mirror says the lock is on, so there is
        // no unlocked window before the async DataStore read lands, and it keeps the state across
        // rotation. DataStore remains authoritative: maybePromptBiometric() unlocks if the setting is off.
        if (SettingsRepository.readBiometricLockSync(this)) applySecureWindowFlag(true)
        notificationPermissionRequestedThisSession =
            savedInstanceState?.getBoolean(KEY_NOTIF_PERMISSION_REQUESTED, false) ?: false

        // Defer auto-connect until biometric authentication completes.
        if (savedInstanceState == null && isConnectRequest(intent)) pendingAutoConnect = true
        publishConnectShortcut()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.pendingInstallEvents.collect { apkFile ->
                    if (isUnlocked.value) {
                        launchApkInstall(apkFile)
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.settings.collect { s ->
                    applySecureWindowFlag(s.biometricLock)
                }
            }
        }

        setContent {
            DpiMobileAppRoot(
                viewModel = viewModel,
                uiFeedback = uiFeedbackEvents,
                unlocked = isUnlocked,
                onRetryBiometric = ::maybePromptBiometric,
                initialTab = if (isSettingsRequest(intent)) MainTab.SETTINGS else MainTab.TUNNEL,
                tabRequests = tabRequestEvents,
                onSystemBarStyleChange = ::applySystemBarStyle,
                onToggleTunnel = ::toggleTunnel,
                onDisconnectTunnel = ::disconnectTunnel,
                onTriggerReconnect = ::triggerReconnect,
                onRequestConnect = ::requestConnect,
                onSetBiometricLock = ::handleBiometricLockToggle,
                onOpenAlwaysOnVpn = ::openAlwaysOnVpnSettings,
                onExportSettings = ::launchExportSettings,
                onImportSettings = ::launchImportSettings,
                onExportDiagnostics = ::launchExportDiagnostics,
                onExportEncrypted = ::launchExportEncrypted,
            )
        }
    }

    private fun launchApkInstall(apkFile: File) {
        suppressNextLockOnStop = true
        when (ApkInstaller.installApk(this, apkFile)) {
            InstallLaunchResult.LAUNCHED_INSTALLER -> {
                viewModel.onInstallPermissionPromptState(awaiting = false)
            }
            InstallLaunchResult.NEEDS_UNKNOWN_SOURCES_PERMISSION -> {
                viewModel.onInstallPermissionPromptState(awaiting = true)
            }
            InstallLaunchResult.APK_MISSING -> {
                suppressNextLockOnStop = false
                viewModel.onCachedApkMissing()
            }
            InstallLaunchResult.LAUNCH_FAILED -> {
                suppressNextLockOnStop = false
                viewModel.onInstallPermissionPromptState(awaiting = false)
                uiFeedback.trySend(UiFeedbackEvent(message = localizedStrings().updateInstallLaunchFailed))
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_NOTIF_PERMISSION_REQUESTED, notificationPermissionRequestedThisSession)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (isSettingsRequest(intent)) tabRequests.trySend(MainTab.SETTINGS)
        if (isConnectRequest(intent)) {
            pendingAutoConnect = true
            if (isUnlocked.value) {
                flushUnlockedActions()
            }
        }
    }

    /**
     * MainActivity is exported, so only launches through the private alias may connect. Reopening the
     * app from Recents repeats the original intent and must not connect again.
     */
    private fun isConnectRequest(intent: Intent?): Boolean =
        intent?.component?.className == CONNECT_ACTIVITY &&
            intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0

    private fun isSettingsRequest(intent: Intent?): Boolean =
        intent?.action == android.service.quicksettings.TileService.ACTION_QS_TILE_PREFERENCES ||
            intent?.getBooleanExtra(EXTRA_OPEN_SETTINGS, false) == true

    private fun applySystemBarStyle(isDark: Boolean) {
        val barStyle = if (isDark) {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        } else {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
    }

    private fun toggleTunnel() {
        val phase = viewModel.tunnelPhase.value
        if (phase == TunnelPhase.CONNECTED || phase == TunnelPhase.CONNECTING) {
            disconnectTunnel()
        } else {
            requestConnect()
        }
    }

    private fun disconnectTunnel() {
        viewModel.clearPendingReconnect()
        DpiMobileVpnService.stop(this)
    }

    private fun triggerReconnect() {
        viewModel.resetForExplicitReconnect()
        if (VpnService.prepare(this) != null) {
            requestConnect()
        } else {
            DpiMobileVpnService.reconnect(this)
        }
    }

    private fun requestConnect() {
        val cm = getSystemService(ConnectivityManager::class.java)
        if (cm?.activeNetwork == null && !isConnectedOrConnecting()) {
            Toast.makeText(this, localizedStrings().errorNoNetworkWaiting, Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.clearPendingReconnect()
        val prepareIntent = VpnService.prepare(this)
        if (prepareIntent != null) {
            suppressNextLockOnStop = true
            vpnPermissionLauncher.launch(prepareIntent)
        } else {
            startVpnServiceWithPermissions()
        }
    }

    private fun isConnectedOrConnecting(): Boolean {
        val phase = viewModel.tunnelPhase.value
        return phase == TunnelPhase.CONNECTED || phase == TunnelPhase.CONNECTING
    }

    /** Launcher long-press shortcut that connects the tunnel through the normal auto-connect path. */
    private fun publishConnectShortcut() {
        runCatching {
            val info = ShortcutInfoCompat.Builder(this, "connect")
                .setShortLabel(getString(R.string.shortcut_connect_short))
                .setLongLabel(getString(R.string.shortcut_connect_long))
                .setIcon(IconCompat.createWithResource(this, R.drawable.ic_dpi_mobile_status))
                .setIntent(connectIntent(this))
                .build()
            ShortcutManagerCompat.setDynamicShortcuts(this, listOf(info))
        }
    }

    private fun startVpnServiceWithPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationPermissionRequestedThisSession) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionRequestedThisSession = true
                suppressNextLockOnStop = true
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        DpiMobileVpnService.start(this)
    }

    private fun openAppNotificationSettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            }
            startActivity(intent)
        }
    }

    private fun openAlwaysOnVpnSettings(): Boolean =
        runCatching { startActivity(Intent(Settings.ACTION_VPN_SETTINGS)) }.isSuccess

    private fun launchExportSettings() {
        suppressNextLockOnStop = true
        runCatching {
            exportSettingsLauncher.launch(SETTINGS_EXPORT_FILENAME)
        }.onFailure {
            suppressNextLockOnStop = false
            uiFeedback.trySend(UiFeedbackEvent(message = localizedStrings().feedbackFilePickerUnavailable))
        }
    }

    private fun launchImportSettings() {
        suppressNextLockOnStop = true
        runCatching {
            importSettingsLauncher.launch(
                arrayOf("application/json", "text/plain", "application/octet-stream"),
            )
        }.onFailure {
            suppressNextLockOnStop = false
            uiFeedback.trySend(UiFeedbackEvent(message = localizedStrings().feedbackFilePickerUnavailable))
        }
    }

    private fun launchExportDiagnostics() {
        lifecycleScope.launch {
            val text = viewModel.exportDiagnosticsText()
            val strings = localizedStrings()
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, strings.diagnosticsShareSubject)
                putExtra(Intent.EXTRA_TEXT, text)
            }
            suppressNextLockOnStop = true
            runCatching { startActivity(Intent.createChooser(intent, strings.diagnosticsShareChooser)) }
                .onFailure { suppressNextLockOnStop = false }
        }
    }

    private fun launchExportEncrypted(password: String) {
        lifecycleScope.launch {
            val strings = localizedStrings()
            val encrypted = runCatching { viewModel.exportEncryptedSettingsJsonSnapshot(password) }
            if (encrypted.isFailure) {
                uiFeedback.trySend(UiFeedbackEvent(message = strings.feedbackExportSerializeFailed))
                return@launch
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_SUBJECT, strings.exportEncryptedSubject)
                putExtra(Intent.EXTRA_TEXT, encrypted.getOrThrow())
            }
            suppressNextLockOnStop = true
            runCatching { startActivity(Intent.createChooser(intent, strings.exportEncryptedTitle)) }
                .onFailure { suppressNextLockOnStop = false }
        }
    }

    companion object {
        private const val ACTION_CONNECT = "com.k1at3s.dpimobile.action.CONNECT"

        /** Manifest alias of this activity that only this app can launch. */
        private const val CONNECT_ACTIVITY = "com.k1at3s.dpimobile.ConnectActivity"
        const val EXTRA_OPEN_SETTINGS = "com.k1at3s.dpimobile.extra.OPEN_SETTINGS"
        private const val KEY_NOTIF_PERMISSION_REQUESTED = "notif_permission_requested_session"
        private const val SETTINGS_EXPORT_FILENAME = "dpi-mobile-settings.json"
        private const val MAX_IMPORT_BYTES = 256 * 1024

        /** Time a file picker, share sheet or permission screen may stay open before the app locks. */
        private const val UNLOCKED_STOP_GRACE_MS = 2 * 60 * 1000L

        /** Opens the app and connects the tunnel once it is unlocked. */
        fun connectIntent(context: Context): Intent =
            Intent(ACTION_CONNECT).setComponent(ComponentName(context.packageName, CONNECT_ACTIVITY))

        @Volatile private var crashLoggerInstalled = false

        private fun installCrashLogger(appContext: Context) {
            if (crashLoggerInstalled) return
            crashLoggerInstalled = true
            // Capture application cacheDir (never the Activity instance) so
            // the global UncaughtExceptionHandler does not leak MainActivity.
            val appCacheDir = appContext.applicationContext.cacheDir
            val prev = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { t, e ->
                runCatching {
                    val f = File(appCacheDir, "last_crash.txt")
                    f.writeText(buildString {
                        appendLine("time=${System.currentTimeMillis()}")
                        appendLine("thread=${t.name}")
                        appendLine(e.stackTraceToString())
                    })
                }
                prev?.uncaughtException(t, e)
            }
        }
    }
}

private val RTL_LANGUAGE_CODES = setOf("ar", "fa", "he", "ur", "ps", "sd", "ug", "yi")

@Composable
private fun DpiMobileAppRoot(
    viewModel: DpiMobileViewModel,
    uiFeedback: Flow<UiFeedbackEvent>,
    unlocked: kotlinx.coroutines.flow.StateFlow<Boolean> = kotlinx.coroutines.flow.MutableStateFlow(true),
    onRetryBiometric: () -> Unit = {},
    initialTab: MainTab = MainTab.TUNNEL,
    tabRequests: Flow<MainTab>,
    onSystemBarStyleChange: (isDark: Boolean) -> Unit,
    onToggleTunnel: () -> Unit,
    onDisconnectTunnel: () -> Unit,
    onTriggerReconnect: () -> Unit,
    onRequestConnect: () -> Unit,
    onSetBiometricLock: (Boolean) -> Unit = {},
    onOpenAlwaysOnVpn: () -> Boolean,
    onExportSettings: () -> Unit,
    onImportSettings: () -> Unit,
    onExportDiagnostics: () -> Unit,
    onExportEncrypted: (String) -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
    val isCheckingUpdate by viewModel.isCheckingUpdate.collectAsStateWithLifecycle()
    val updateStatus by viewModel.updateStatus.collectAsStateWithLifecycle()
    val updateStatusMessage by viewModel.updateStatusMessage.collectAsStateWithLifecycle()
    val updateDownloadState by viewModel.updateDownloadState.collectAsStateWithLifecycle()
    val apps by viewModel.installedApps.collectAsStateWithLifecycle()
    val appsLoading by viewModel.appsLoading.collectAsStateWithLifecycle()
    val doctorState by viewModel.doctorState.collectAsStateWithLifecycle()
    val tunnelPhase by viewModel.tunnelPhase.collectAsStateWithLifecycle()
    val connectionProfiles by viewModel.connectionProfiles.collectAsStateWithLifecycle()
    val sessionHistory by viewModel.sessionHistory.collectAsStateWithLifecycle()
    val releaseNotes by viewModel.releaseNotes.collectAsStateWithLifecycle()
    val trustedWifi by viewModel.trustedWifi.collectAsStateWithLifecycle()
    val activeProfileId by viewModel.activeProfileId.collectAsStateWithLifecycle()
    val dnsLatencies by viewModel.dnsLatencies.collectAsStateWithLifecycle()
    val dnsLatencyTesting by viewModel.dnsLatencyTesting.collectAsStateWithLifecycle()
    val pendingReconnect by viewModel.pendingReconnect.collectAsStateWithLifecycle()
    val reconnectPopupVisible by viewModel.reconnectPopupVisible.collectAsStateWithLifecycle()
    val pendingChangeSummary by viewModel.pendingChangeSummary.collectAsStateWithLifecycle()
    val pendingEncryptedImport by viewModel.pendingEncryptedImportJson.collectAsStateWithLifecycle()

    val configuration = LocalConfiguration.current
    val context = LocalContext.current
    val systemLocale = configuration.locales.takeIf { !it.isEmpty }?.get(0) ?: Locale.getDefault()
    val strings = remember(settings.language, systemLocale, context) {
        DpiMobileStrings.resolve(settings.language, systemLocale, context)
    }

    // Locked: render ONLY the lock screen and return. The full UI is not
    // composed at all underneath, so there is nothing to tap through to,
    // focus, or read while authentication is pending. (Previously the app
    // was composed under a translucent overlay whose disabled clickable did
    // not consume touches, letting interaction fall through to the UI.)
    val isUnlockedState by unlocked.collectAsStateWithLifecycle()
    if (!isUnlockedState) {
        DpiMobileTheme(preference = settings.theme) {
            val palette = DpiMobileThemeTokens.palette
            Box(
                modifier = Modifier.fillMaxSize().background(palette.canvas),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = strings.lockedMessage, style = DpiMobileTextStyles.body, color = palette.inkSecondary)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = strings.updateActionRetry.ifBlank { strings.biometricPromptTitle },
                        style = DpiMobileTextStyles.body,
                        color = palette.accent,
                        modifier = Modifier
                            .clickable { onRetryBiometric() }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }
        }
        return
    }
    var showOnboarding by remember { mutableStateOf(false) }
    var encImportPw by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("dpimobile_ui", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("onboarding_seen", false)) showOnboarding = true
    }
    LaunchedEffect(pendingEncryptedImport) { if (pendingEncryptedImport == null) encImportPw = "" }

    val localizedUpdateStatus = when (val status = updateStatus) {
        UpdateStatus.UpToDate -> strings.updateUpToDate
        is UpdateStatus.Available -> strings.updateVersionAvailable(status.version)
        UpdateStatus.CheckFailed -> strings.updateCheckFailed
        null -> updateStatusMessage
    }

    val availableUpdateInfo = availableUpdate?.let { update ->
        UpdateBannerInfo(
            latestVersion = update.latestVersion,
            releaseUrl = update.releaseUrl,
            apkDownloadUrl = update.apkDownloadUrl,
        )
    }
    val appVersion = viewModel.appVersion.ifBlank { viewModel.engineVersion }

    DpiMobileTheme(preference = settings.theme) {
        val palette = DpiMobileThemeTokens.palette
        val chromeA11y = rememberChromeAccessibilityState()
        val snackbarHostState = remember { SnackbarHostState() }
        val uiScope = rememberCoroutineScope()

        LaunchedEffect(palette.isDark) {
            onSystemBarStyleChange(palette.isDark)
        }

        LaunchedEffect(uiFeedback) {
            uiFeedback.collect { event ->
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = event.message,
                    actionLabel = event.actionLabel,
                    duration = event.duration,
                )
                if (result == SnackbarResult.ActionPerformed) {
                    event.onAction?.invoke()
                }
            }
        }

        LaunchedEffect(viewModel) {
            viewModel.userMessages.collect { message ->
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Short,
                )
            }
        }

        fun showNotice(message: String) {
            uiScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Short,
                )
            }
        }

        fun showUndoNotice(message: String, onUndo: () -> Unit) {
            val undoLabel = strings.actionUndo
            uiScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val res = snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = undoLabel,
                    duration = SnackbarDuration.Short,
                )
                if (res == SnackbarResult.ActionPerformed) {
                    onUndo()
                }
            }
        }

        var activeTab by rememberSaveable { mutableStateOf(initialTab) }
        LaunchedEffect(tabRequests) { tabRequests.collect { activeTab = it } }
        val saveableStateHolder = rememberSaveableStateHolder()

        val showReconnectPopup = reconnectPopupVisible &&
            (tunnelPhase == TunnelPhase.CONNECTED || tunnelPhase == TunnelPhase.CONNECTING)
        val showLiveAccessoryPill = activeTab != MainTab.TUNNEL && tunnelPhase != TunnelPhase.DISCONNECTED

        val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE &&
            configuration.screenWidthDp >= 560

        val density = LocalDensity.current
        val imeBottomInset = with(density) { WindowInsets.ime.getBottom(this).toDp() }
        val isImeVisible = imeBottomInset > 0.dp
        val navBarBottomInset = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
        val tabBarBottomOffset = if (isLandscape) {
            maxOf(navBarBottomInset + 6.dp, 8.dp)
        } else {
            maxOf(navBarBottomInset + 10.dp, 14.dp)
        }

        val topOverlayPadding by animateDpAsState(
            targetValue = when {
                !showReconnectPopup -> 0.dp
                isLandscape -> 64.dp
                else -> 84.dp
            },
            animationSpec = if (chromeA11y.reduceMotion) {
                tween(150)
            } else {
                spring(dampingRatio = 0.82f, stiffness = 340f)
            },
            label = "topOverlayPadding",
        )
        val bottomChromePadding by animateDpAsState(
            targetValue = tabBarBottomOffset + if (isLandscape) {
                if (showLiveAccessoryPill) 114.dp else 64.dp
            } else {
                if (showLiveAccessoryPill) 136.dp else 78.dp
            },
            animationSpec = if (chromeA11y.reduceMotion) {
                tween(150)
            } else {
                spring(dampingRatio = 0.84f, stiffness = 310f)
            },
            label = "bottomChromePadding",
        )
        val snackbarDockClearance by animateDpAsState(
            targetValue = tabBarBottomOffset +
                (if (isLandscape) 50.dp else 62.dp) +
                (if (showLiveAccessoryPill) (if (isLandscape) 50.dp else 58.dp) else 0.dp) +
                8.dp,
            animationSpec = if (chromeA11y.reduceMotion) {
                tween(150)
            } else {
                spring(dampingRatio = 0.84f, stiffness = 310f)
            },
            label = "snackbarDockClearance",
        )
        val snackbarBottomOffset = if (isImeVisible) {
            maxOf(imeBottomInset, navBarBottomInset) + 10.dp
        } else {
            snackbarDockClearance
        }

        val powerSave by rememberPowerSaveMode()
        // LOW-tier devices skip the full-screen backdrop capture entirely (see
        // DevicePerformance): glass still renders, but as a cheap translucent fill.
        val perfTier = remember(context) { DevicePerformance.perfTier(context) }
        val useBackdropBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !chromeA11y.reduceTransparency && settings.glassMode != GlassMode.OFF && !powerSave &&
            perfTier != PerfTier.LOW
        val canvasBackdrop: LayerBackdrop? = if (useBackdropBlur) {
            rememberLayerBackdrop()
        } else {
            null
        }
        val sharedBackdropOnDraw: ContentDrawScope.() -> Unit = remember(canvasBackdrop) {
            {
                canvasBackdrop?.let { drawLayer(it.graphicsLayer) }
                drawContent()
            }
        }
        val sharedBackdrop: LayerBackdrop? = if (useBackdropBlur) {
            rememberLayerBackdrop(onDraw = sharedBackdropOnDraw)
        } else {
            null
        }
        val glassLightAngle = rememberGlassLightAngle(
            enabled = useBackdropBlur && !chromeA11y.reduceMotion,
        )

        // Honour the in-app language's direction, not just the system one: picking an RTL
        // language (ar/fa/he/ur/ps/sd/ug/yi) flips the whole UI even on an LTR system.
        val isRtlLanguage = strings.languageCode.substringBefore('-') in RTL_LANGUAGE_CODES

        CompositionLocalProvider(
            LocalDpiMobileStrings provides strings,
            LocalLayoutDirection provides if (isRtlLanguage) LayoutDirection.Rtl else LayoutDirection.Ltr,
            LocalGlassBackdropLayer provides sharedBackdrop,
            LocalCanvasGlassBackdropLayer provides canvasBackdrop,
            LocalGlassLightAngle provides glassLightAngle,
            LocalBottomChromePadding provides bottomChromePadding,
            LocalTopOverlayPadding provides topOverlayPadding,
            LocalReduceMotion provides chromeA11y.reduceMotion,
            LocalReduceTransparency provides (chromeA11y.reduceTransparency || settings.glassMode == GlassMode.OFF),
            LocalIncreaseContrast provides chromeA11y.increaseContrast,
            LocalGlassMode provides settings.glassMode,
            LocalPerfTier provides perfTier,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Z0a: Ambient canvas recorded into canvasBackdrop (sibling, never nested)
                // so top FloatingGlassIconButton controls inside screens get real backdrop glass.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (canvasBackdrop != null) {
                                Modifier.layerBackdrop(canvasBackdrop)
                            } else {
                                Modifier
                            },
                        )
                        .ambientCanvasBackground(),
                )
                // Z0b: Full-bleed screen content layer recorded into sharedBackdrop (drawing
                // canvasBackdrop first + screen content) with zero nested layer recording.
                val contentBackdropModifier = if (sharedBackdrop != null) {
                    Modifier.layerBackdrop(sharedBackdrop)
                } else {
                    Modifier
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(contentBackdropModifier),
                ) {
                    CompositionLocalProvider(LocalGlassBackdropLayer provides null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .imePadding(),
                        ) {
                            AnimatedContent(
                                targetState = activeTab,
                                transitionSpec = {
                                    if (chromeA11y.reduceMotion) {
                                        fadeIn(tween(150)) togetherWith fadeOut(tween(150))
                                    } else {
                                        fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                                    }
                                },
                                label = "mainTabTransition",
                            ) { tab ->
                                saveableStateHolder.SaveableStateProvider(tab) {
                                    when (tab) {
                                        MainTab.TUNNEL -> TunnelScreen(
                                            tunnelState = viewModel.tunnelState,
                                            throughputSamples = viewModel.throughputSamples,
                                            currentRateBytesPerSec = viewModel.currentRateBytesPerSec,
                                            downloadSamples = viewModel.downloadSamples,
                                            uploadSamples = viewModel.uploadSamples,
                                            downRateBytesPerSec = viewModel.downRateBytesPerSec,
                                            upRateBytesPerSec = viewModel.upRateBytesPerSec,
                speedHistory = viewModel.speedHistory,
                networkAvailable = viewModel.networkAvailable,
                stageTimeline = viewModel.stageTimeline,
                captivePortal = viewModel.captivePortal,
                                            settings = settings,
                                            doctorState = doctorState,
                                            pendingReconnect = pendingReconnect && !showReconnectPopup,
                                            onToggleTunnel = onToggleTunnel,
                                            onReconnect = onTriggerReconnect,
                                            onRunDoctor = viewModel::runDiagnostics,
                                            availableUpdate = availableUpdateInfo,
                                            updateDownloadState = updateDownloadState,
                                            onDownloadUpdate = viewModel::startUpdateDownload,
                                            onCancelUpdateDownload = viewModel::cancelUpdateDownload,
                                            onInstallReadyUpdate = viewModel::requestInstallReadyApk,
                                            onRunAutoProbe = viewModel::runAutoProbe,
                                            onFormatDiagnosticsReport = viewModel::formatDiagnosticsReport,
                                            onDismissUpdate = viewModel::dismissAvailableUpdate,
                                        )

                                        MainTab.APPS -> AppsScreen(
                                            settings = settings,
                                            apps = apps,
                                            loading = appsLoading,
                                            onSetSplitMode = viewModel::setSplitTunnelMode,
                                            onTogglePackage = viewModel::toggleSplitPackage,
                                            onClearPackages = {
                                                val previous = settings.splitPackages
                                                if (previous.isNotEmpty()) {
                                                    viewModel.clearSplitPackages()
                                                    showUndoNotice(strings.clearedSelectedApps(previous.size)) {
                                                        viewModel.restoreSplitPackages(previous)
                                                    }
                                                }
                                            },
                                            onSetSplitPackages = viewModel::restoreSplitPackages,
                                        )

                                        MainTab.SETTINGS -> SettingsScreen(
                                            settings = settings,
                                            engineVersion = appVersion,
                                            onSetDesyncMode = viewModel::setDesyncMode,
                                            onSetChunkSize = viewModel::setChunkSize,
                                            onSetDnsAddr = { addr ->
                                                viewModel.setDnsAddr(addr)
                                                showNotice(
                                                    strings.dnsUpdatedTo(
                                                        formatDnsDisplayAddr(addr, strings.customDohLabel),
                                                    ),
                                                )
                                            },
                                            onSetEnableDoh = viewModel::setEnableDoh,
                                            onSetIpv4Only = viewModel::setIpv4Only,
                                            onSetBlockQuic = viewModel::setBlockQuic,
                                            onSetAutoConnectOnBoot = viewModel::setAutoConnectOnBoot,
                                            onSetBiometricLock = onSetBiometricLock,
                                            onAddBypassDomain = { domain ->
                                                viewModel.addBypassDomain(domain)
                                                showNotice(strings.addedBypassDomain(domain))
                                            },
                                            onRemoveBypassDomain = { domain ->
                                                viewModel.removeBypassDomain(domain)
                                                showUndoNotice(strings.removedBypassDomain(domain)) {
                                                    viewModel.addBypassDomain(domain)
                                                }
                                            },
                                            onSetTheme = viewModel::setTheme,
                                            onSetLanguage = viewModel::setLanguage,
                                            onSetGlassMode = viewModel::setGlassMode,
                                            onOpenAlwaysOnVpn = {
                                                if (!onOpenAlwaysOnVpn()) {
                                                    showNotice(strings.feedbackSystemVpnUnavailable)
                                                }
                                            },
                                            onClearCache = {
                                                viewModel.clearNativeCache { cleared ->
                                                    showNotice(
                                                        if (cleared) {
                                                            strings.feedbackCacheCleared
                                                        } else {
                                                            strings.feedbackCacheClearFailed
                                                        },
                                                    )
                                                }
                                            },
                                            availableUpdate = availableUpdateInfo,
                                            updateDownloadState = updateDownloadState,
                                            isCheckingUpdate = isCheckingUpdate,
                                            updateStatusMessage = localizedUpdateStatus,
                                            onCheckForUpdates = { viewModel.checkForUpdates(manual = true) },
                                            onDownloadUpdate = viewModel::startUpdateDownload,
                                            onCancelUpdateDownload = viewModel::cancelUpdateDownload,
                                            onInstallReadyUpdate = viewModel::requestInstallReadyApk,
                                            onExportSettings = onExportSettings,
                                            onImportSettings = onImportSettings,
                                            onExportDiagnostics = onExportDiagnostics,
                                            onClearCrashLog = viewModel::clearCrashLog,
                                            onExportEncrypted = onExportEncrypted,
                                            connectionProfiles = connectionProfiles,
                                            releaseNotes = releaseNotes,
                                            onLoadReleaseNotes = viewModel::loadReleaseNotes,
                                            sessionHistory = sessionHistory,
                                            onClearSessionHistory = viewModel::clearSessionHistory,
                                            trustedWifi = trustedWifi,
                                            onAddCurrentWifi = viewModel::addCurrentWifiAsTrusted,
                                            onRemoveTrustedWifi = viewModel::removeTrustedWifi,
                                            onImportProfileQr = viewModel::importProfileFromQr,
                                            activeProfileId = activeProfileId,
                                            dnsLatencies = dnsLatencies,
                                            isTestingDnsLatency = dnsLatencyTesting,
                                            onTestDnsLatency = viewModel::testDnsLatency,
                                            onSaveProfile = viewModel::saveConnectionProfile,
                                            onApplyProfile = viewModel::applyConnectionProfile,
                                            onDeleteProfile = viewModel::deleteConnectionProfile,
                                            onRenameProfile = viewModel::renameConnectionProfile,
                                            onDuplicateProfile = viewModel::duplicateConnectionProfile,
                                            onUpdateProfile = viewModel::updateConnectionProfile,
                                            onSetWifiProfile = viewModel::setWifiProfileId,
                                            onSetCellularProfile = viewModel::setCellularProfileId,
                                            doctorState = doctorState,
                                            onRunDoctor = viewModel::runDiagnostics,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Z20a: Floating Bottom HUD (Live Tunnel Accessory Pill + Capsule Tab Bar).
                // Never applies imePadding() so chrome never rides above the software keyboard.
                val hudSlidePx = with(density) { 24.dp.roundToPx() }
                val pillSlidePx = with(density) { 12.dp.roundToPx() }
                AnimatedVisibility(
                    visible = !isImeVisible,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp)
                        .padding(bottom = tabBarBottomOffset),
                    enter = if (chromeA11y.reduceMotion) {
                        fadeIn(tween(150))
                    } else {
                        slideInVertically(tween(200)) { hudSlidePx } + fadeIn(tween(180))
                    },
                    exit = if (chromeA11y.reduceMotion) {
                        fadeOut(tween(150))
                    } else {
                        slideOutVertically(tween(180)) { hudSlidePx } + fadeOut(tween(140))
                    },
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AnimatedVisibility(
                            visible = showLiveAccessoryPill,
                            enter = if (chromeA11y.reduceMotion) {
                                fadeIn(tween(150))
                            } else {
                                slideInVertically(tween(220)) { pillSlidePx } +
                                    fadeIn(tween(220))
                            },
                            exit = if (chromeA11y.reduceMotion) {
                                fadeOut(tween(150))
                            } else {
                                slideOutVertically(tween(220)) { pillSlidePx } +
                                    fadeOut(tween(220))
                            },
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                FloatingLiveTunnelAccessoryPill(
                                    tunnelState = viewModel.tunnelState,
                                    isLandscape = isLandscape,
                                    reduceMotion = chromeA11y.reduceMotion,
                                    reduceTransparency = chromeA11y.reduceTransparency,
                                    increaseContrast = chromeA11y.increaseContrast,
                                    onOpenTunnel = { activeTab = MainTab.TUNNEL },
                                    onDisconnect = onDisconnectTunnel,
                                    onReconnect = onRequestConnect,
                                )
                                Spacer(Modifier.height(if (isLandscape) 6.dp else 8.dp))
                            }
                        }

                        FloatingLiquidGlassTabBar(
                            activeTab = activeTab,
                            tunnelPhase = tunnelPhase,
                            pendingReconnect = pendingReconnect,
                            isLandscape = isLandscape,
                            reduceMotion = chromeA11y.reduceMotion,
                            reduceTransparency = chromeA11y.reduceTransparency,
                            increaseContrast = chromeA11y.increaseContrast,
                            onSelect = { tab ->
                                val switched = tab != activeTab
                                activeTab = tab
                                if (switched && tab == MainTab.APPS) {
                                    viewModel.loadInstalledApps()
                                }
                            },
                            showSettingsBadge = availableUpdate != null,
                        )
                    }
                }

                if (showOnboarding) {
                    AlertDialog(
                        onDismissRequest = {
                            showOnboarding = false
                            context.getSharedPreferences("dpimobile_ui", Context.MODE_PRIVATE).edit().putBoolean("onboarding_seen", true).apply()
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                showOnboarding = false
                                context.getSharedPreferences("dpimobile_ui", Context.MODE_PRIVATE).edit().putBoolean("onboarding_seen", true).apply()
                            }) { Text(strings.actionGotIt) }
                        },
                        title = { Text(strings.onboardingTitle) },
                        text = { Text(strings.onboardingBody) },
                    )
                }

                if (pendingEncryptedImport != null) {
                    AlertDialog(
                        onDismissRequest = { viewModel.setPendingEncryptedImport(null); encImportPw = "" },
                        confirmButton = {
                            TextButton(onClick = {
                                val raw = pendingEncryptedImport ?: return@TextButton
                                val pw = encImportPw
                                encImportPw = ""
                                viewModel.importEncryptedSettingsJson(raw, pw)
                            }) { Text(strings.actionApply) }
                        },
                        dismissButton = {
                            TextButton(onClick = { viewModel.setPendingEncryptedImport(null); encImportPw = "" }) { Text(strings.actionCancel) }
                        },
                        title = { Text(strings.labelExportEncrypted) },
                        text = {
                            OutlinedTextField(
                                value = encImportPw,
                                onValueChange = { encImportPw = it },
                                label = { Text(strings.labelBackupPassword) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    autoCorrectEnabled = false,
                                ),
                            )
                        }
                    )
                }

                // Z20b: Floating Snackbar Host (stays visible above keyboard when IME is open).
                MinimalSnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                        .widthIn(max = 520.dp)
                        .padding(bottom = snackbarBottomOffset),
                )

                // Z30: Top-floating "Settings Changed" reconnect popup across all tabs.
                val popupSlidePx = with(density) { -24.dp.roundToPx() }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            WindowInsets.statusBars
                                .union(WindowInsets.displayCutout)
                                .only(WindowInsetsSides.Top),
                        )
                        .padding(horizontal = 16.dp)
                        .padding(top = if (isLandscape) 4.dp else 8.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    AnimatedVisibility(
                        visible = showReconnectPopup,
                        enter = if (chromeA11y.reduceMotion) {
                            fadeIn(tween(150))
                        } else {
                            slideInVertically(animationSpec = DpiMobileMotion.popupSpring) { popupSlidePx } +
                                fadeIn(tween(180))
                        },
                        exit = if (chromeA11y.reduceMotion) {
                            fadeOut(tween(150))
                        } else {
                            slideOutVertically(animationSpec = tween(200)) { popupSlidePx } +
                                fadeOut(tween(160))
                        },
                    ) {
                        TopReconnectGlassPopup(
                            pendingChangeSummary = pendingChangeSummary,
                            isLandscape = isLandscape,
                            reduceMotion = chromeA11y.reduceMotion,
                            reduceTransparency = chromeA11y.reduceTransparency,
                            increaseContrast = chromeA11y.increaseContrast,
                            onReconnect = onTriggerReconnect,
                            onDismiss = viewModel::dismissReconnectPopup,
                        )
                    }

                    // Lock gate lives at the top of DpiMobileAppRoot (content is
                    // not composed at all while locked); nothing to render here.
                }
            }
        }
    }
}

private fun formatDnsDisplayAddr(rawAddr: String, customDohLabel: String): String {
    val addr = rawAddr.trim().ifBlank { "1.1.1.1" }
    return if (addr.startsWith("https://", ignoreCase = true)) {
        runCatching { java.net.URI(addr).host }.getOrNull()?.takeIf { it.isNotBlank() } ?: customDohLabel
    } else {
        addr
    }
}

@Composable
private fun rememberPowerSaveMode(): State<Boolean> {
    val context = LocalContext.current
    val pm = remember { context.getSystemService(PowerManager::class.java) }
    val state = remember { mutableStateOf(pm?.isPowerSaveMode == true) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                state.value = pm?.isPowerSaveMode == true
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    return state
}

/**
 * Tracks subtle device tilt (gravity/accelerometer) to shift the specular rim
 * light angle around 45° (similar to iOS 26 / QWEA0 Liquid Glass). Only active
 * while resumed, smoothed with a low-pass filter and deadband, and read only in
 * the draw phase so it never triggers recomposition.
 */
@Composable
private fun rememberGlassLightAngle(enabled: Boolean): State<Float> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val angleState = remember { mutableFloatStateOf(45f) }

    DisposableEffect(context, lifecycleOwner, enabled) {
        if (!enabled) {
            angleState.floatValue = 45f
            return@DisposableEffect onDispose {}
        }
        val sensorManager = context.getSystemService(SensorManager::class.java)
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sensorManager == null || sensor == null) {
            angleState.floatValue = 45f
            return@DisposableEffect onDispose {}
        }

        var smoothed = angleState.floatValue
        var registered = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val values = event?.values ?: return
                val gx = (values.getOrNull(0) ?: 0f).coerceIn(-9.8f, 9.8f) / 9.8f
                val gy = (values.getOrNull(1) ?: 0f).coerceIn(-9.8f, 9.8f) / 9.8f
                // Subtle tilt-driven shift around 45° (18°..72° range) so the
                // highlight gleams naturally without ever flipping upside-down.
                val target = (45f + gx * 24f - (gy - 0.6f) * 10f).coerceIn(18f, 72f)
                smoothed += (target - smoothed) * 0.14f
                if (kotlin.math.abs(smoothed - angleState.floatValue) >= 0.6f) {
                    angleState.floatValue = smoothed
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        fun register() {
            if (!registered) {
                registered = sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            }
        }

        fun unregister() {
            if (registered) {
                sensorManager.unregisterListener(listener)
                registered = false
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> register()
                Lifecycle.Event.ON_PAUSE -> unregister()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            register()
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            unregister()
        }
    }

    return angleState
}

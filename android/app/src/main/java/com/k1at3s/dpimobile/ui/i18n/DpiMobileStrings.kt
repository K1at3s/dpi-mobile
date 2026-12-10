package com.k1at3s.dpimobile.ui.i18n

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.k1at3s.dpimobile.data.AppLanguage
import com.k1at3s.dpimobile.data.SettingsImportException
import com.k1at3s.dpimobile.data.SplitTunnelMode
import com.k1at3s.dpimobile.data.GlassMode
import com.k1at3s.dpimobile.data.ThemePreference
import com.k1at3s.dpimobile.engine.DesyncMode
import com.k1at3s.dpimobile.vpn.TunnelPhase
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale

@Immutable
@Serializable
data class DpiMobileStrings(
    val languageCode: String,

    // ── Navigation Tabs ──
    val tabTunnel: String,
    val tabApps: String,
    val tabSettings: String,

    // ── Common Actions & Values ──
    val actionConnect: String,
    val actionDisconnect: String,
    val actionReconnect: String,
    val actionDone: String,
    val actionCancel: String = "Cancel",
    val actionDismiss: String,
    val actionUndo: String,
    val actionApply: String,
    val actionGotIt: String = "Got it",
    val onboardingTitle: String = "Welcome to DPI Mobile",
    val onboardingBody: String = "Connect uses Android VPN permission. Allow notifications for status, and use Always-on VPN in System settings if you want automatic protection.",
    val actionAdd: String,
    val actionOpen: String,
    val actionDownload: String,
    val actionCopy: String,
    val actionCopied: String,
    val actionRerun: String,
    val actionClearSearch: String,
    val valueEnabled: String,
    val valueOff: String,
    val labelOn: String = "On",
    val labelOff: String = "Off",
    val valueAllowed: String,
    val valueAllApps: String,
    val customDohLabel: String,

    // ── Tunnel Status & Hero ──
    val statusConnected: String,
    val statusConnecting: String,
    val statusConnectingEllipsis: String,
    val statusNotConnected: String,
    val statusDisconnected: String,
    val statusConnectionError: String,
    val statusTunnelError: String,
    val statusPassed: String,
    val statusFailed: String,
    val heroEstablishingTunnel: String,
    val heroTunnelReady: String,
    val heroTunnelStoppedUnexpectedly: String,

    // ── Floating Chrome & Reconnect ──
    val reconnectSettingsChanged: String,
    val reconnectToApply: String,
    val reconnectToApplyPrefix: String,
    val accessoryEstablishingTunnel: String,
    val accessoryConnectionInterrupted: String,
    val accessoryTapToOpen: String,
    val cdReconnectTunnel: String,
    val cdDisconnectTunnel: String,
    val changeKeyMode: String,
    val changeKeyChunk: String,
    val changeKeyDns: String,
    val changeKeyDoh: String,
    val changeKeyIpv4: String,
    val changeKeyQuic: String,
    val changeKeyBypass: String,
    val changeKeyApps: String,

    // ── Tunnel Dashboard Telemetry & Profile ──
    val sectionConnection: String,
    val sectionProfile: String,
    val metricDownload: String,
    val metricUpload: String,
    val metricUptime: String,
    val metricActivity: String,
    val metricStrategy: String,
    val metricMode: String,
    val metricDns: String,
    val metricQuicBlocked: String,
    val metricQuicBlocking: String,
    val metricDroppedPackets: String,
    val metricSplitTunnel: String,
    val cdLiveThroughputPrefix: String,
    val splitNoneProtected: String,
    val splitBypassedSuffix: String,
    val splitRoutedSuffix: String,

    // ── Stage Labels ──
    val stageWord: String,
    val stageCombo: String,
    val stageOobSni: String,
    val stageMultiOob: String,
    val stageFineFragment: String,
    val stageDeepStorm: String,
    val stageSlowSni: String,
    val stagePassthrough: String,

    // ── Diagnostics & Engine Logs Sheets ──
    val diagnosticsTitle: String,
    val sectionDiagnostics: String = "Diagnostics",
    val actionRunDiagnostics: String = "Run connectivity test",
    val diagnosticsRunHint: String = "Check DNS, DoH, and TLS connectivity",
    val diagnosticsChecksHeader: String,
    val diagnosticsRunning: String,
    val diagnosticsEmptyReturned: String,
    val diagnosticsTapToRun: String,
    val diagnosticsShareSubject: String,
    val diagnosticsShareChooser: String,
    val cdShareDiagnostics: String,
    val logsTitle: String,
    val logsEmptyTitle: String,
    val logsEmptySubtitle: String,
    val logsClipboardLabel: String,

    // ── Diagnostics Report ──
    val reportHeader: String,
    val reportAppVersionLabel: String,
    val reportEngineLabel: String,
    val reportTunnelStateLabel: String,
    val reportActiveStageLabel: String,
    val reportDesyncModeLabel: String,
    val reportChunkParam: String,
    val reportIpv4OnlyLabel: String,
    val reportStateEnabled: String,
    val reportStateDisabled: String,
    val reportYes: String,
    val reportNo: String,
    val reportBypassDomainsLabel: String,
    val reportProbesLabel: String,
    val reportProbesNotRun: String,
    val reportBadgePass: String,
    val reportBadgeFail: String,

    // ── Apps (Split Tunneling) ──
    val appsTitle: String,
    val splitModeBypassSelected: String,
    val splitModeOnlySelected: String,
    val appsBypassSelectedFooter: String,
    val appsOnlySelectedFooter: String,
    val cdResetSelectedApps: String,
    val filterAll: String,
    val filterSelected: String,
    val filterSystem: String,
    val filterSelectVisible: String = "Select visible",
    val filterDeselectVisible: String = "Deselect visible",
    val badgeSystem: String,
    val appsLoading: String,
    val appsEmptySelectedTitle: String,
    val appsEmptySearchTitle: String,
    val appsEmptyAllTitle: String,
    val appsEmptySelectedSubtitle: String,
    val appsEmptySearchSubtitle: String,
    val appsEmptyAllSubtitle: String,
    val appsSearchPlaceholder: String,
    val cdClearSearch: String,

    // ── Settings Screen ──
    val settingsTitle: String,
    val sectionDesyncEngine: String,
    val desyncComboLabel: String,
    val desyncComboSummary: String,
    val desyncTlsRecordLabel: String,
    val desyncTlsRecordSummary: String,
    val desyncFragmentLabel: String,
    val desyncFragmentSummary: String,
    val desyncSplitLabel: String,
    val desyncSplitSummary: String,
    val labelChunkSize: String,
    val cdDecreaseChunkSize: String,
    val cdIncreaseChunkSize: String,
    val footerDesyncEngine: String,

    val sectionDnsPrivacy: String,
    val placeholderCustomDns: String,
    val errorInvalidDns: String,
    val labelDoh: String,
    val subtitleDohRequired: String,
    val subtitleDohDefault: String,
    val labelBlockQuic: String,
    val subtitleBlockQuic: String,
    val labelIpv4Only: String,
    val subtitleIpv4Only: String,
    val footerDnsPrivacy: String,

    val sectionBypassDomains: String,
    val placeholderAddDomain: String,
    val errorInvalidDomain: String,
    val footerBypassDomains: String,

    val sectionAppearance: String,
    val themeSystem: String,
    val themeDark: String,
    val themeLight: String,
    val labelGlassUi: String,
    val subtitleGlassUi: String,
    val glassModeOff: String = "Off",
    val glassModeFrosted: String = "Frosted",
    val glassModeSoft: String = "Soft",
    val glassModeLiquid: String = "Liquid",

    // ── Connection Mode ──────────────────────
    val labelConnectionMode: String = "Connection Mode",
    val labelDesyncMode: String = "Desync Mode",
    val labelSplitTunnel: String = "Split Tunnel",
    val labelNone: String = "None",

    val sectionLanguage: String,
    val languageSystem: String,
    val languageEnglish: String,
    val languageTurkish: String,

    val sectionSystem: String,
    val labelClearCache: String,
    val subtitleClearCache: String,
    val labelSystemVpn: String,
    val subtitleSystemVpn: String,
    val labelBiometricLock: String = if (languageCode == "tr") "Biyometrik kilit" else "Biometric lock",
    val subtitleBiometricLock: String = if (languageCode == "tr") "Uygulamayı açarken parmak izi/yüz doğrulaması iste" else "Require fingerprint/face when opening the app",
    val biometricPromptTitle: String = if (languageCode == "tr") "DPI Mobile kilidi" else "DPI Mobile lock",
    val biometricPromptSubtitle: String = if (languageCode == "tr") "Uygulamayı açmak için kimliğini doğrula" else "Authenticate to open the app",
    val biometricFallback: String = if (languageCode == "tr") "Kilit ekranı PIN’i" else "Use screen lock PIN",
    val lockedMessage: String = if (languageCode == "tr") "Uygulama kilitli — kimlik doğrula" else "App locked — authenticate",
    val labelSplitDomains: String = if (languageCode == "tr") "Split domains" else "Split domains",
    val labelAutoConnectBoot: String = "Auto-connect on boot",
    val subtitleAutoConnectBoot: String = "Reconnect after device restart if VPN permission is granted",
    val labelExportDiagnostics: String = "Export Diagnostics",
    val subtitleExportDiagnostics: String = "Share logs, config, and device info",

    val sectionBackupRestore: String,
    val labelExportSettings: String,
    val subtitleExportSettings: String,
    val labelImportSettings: String,
    val subtitleImportSettings: String,
    val labelExportEncrypted: String = "Export encrypted backup",
    val subtitleExportEncrypted: String = "Password-protected JSON backup",
    val labelBackupPassword: String = "Backup password",
    val importEncryptedFailed: String = "Encrypted import failed (wrong password or corrupt file)",
    val crashLogCleared: String = "Crash log cleared",
    val errorNoNetworkWaiting: String = if (languageCode == "tr") "Ağ yok. Bağlantı bekleniyor…" else "No network. Waiting for connection…",
    val actionTestDnsLatency: String = if (languageCode == "tr") "DNS gecikmesini test et" else "Test DNS latency",
    val subtitleTestDnsLatency: String = if (languageCode == "tr") "En hızlı DNS önerisini al" else "Find the fastest DNS for you",
    val labelSpeedHistory: String = if (languageCode == "tr") "Hız geçmişi (1/5/15 dk)" else "Speed history (1/5/15 min)",
    val labelStageTimeline: String = if (languageCode == "tr") "Aşama geçişleri" else "Stage timeline",
    val labelClearCrashLog: String = "Clear crash log",
    val subtitleClearCrashLog: String = "Delete last crash report",
    val sectionProfiles: String = "Profiles",
    val labelSaveProfile: String = "Save current as profile",
    val profileSaved: String = "Profile saved",
    val profileApplied: String = "Profile applied",
    val profileNameHint: String = "Profile name",
    val actionDelete: String = "Delete",
    val actionRename: String = "Rename",
    val actionDuplicate: String = "Copy",
    val labelRenameProfile: String = "Rename profile",
    val profileActive: String = "Active",
    val footerBackupRestore: String,

    val sectionUpdates: String,
    val updateAvailable: String,
    val updateAvailableTitle: String,
    val subtitleOpenRelease: String,
    val labelCheckForUpdates: String,
    val updateUpToDate: String,
    val updateCheckFailed: String,
    val updateDownloading: String = "Downloading update…",
    val updateDownloadFailed: String = "Update download failed",
    val updateInstallPermission: String = "Allow install from this app to update",
    val cdDismissUpdate: String,

    val sectionAbout: String,
    val labelGitHubRepo: String,
    val labelChangelog: String = "What's new",
    val subtitleChangelog: String = "Recent changes in this build",
    val changelogBody: String = "• Glass modes, profiles, encrypted backup import/export\n• Boot auto-connect, QS deep-link, better error mapping\n• Log search/export, connectivity test, i18n 106 locales\n• Widget/detail widget, notification pause/reconnect",

    // ── Feedback & ViewModel Messages ──
    val feedbackVpnPermissionDenied: String,
    val feedbackVpnPermissionRequired: String,
    val feedbackExportSerializeFailed: String,
    val feedbackSettingsExported: String,
    val feedbackSettingsExportFailed: String,
    val feedbackImportFileTooLarge: String,
    val feedbackImportReadFailed: String,
    val feedbackImportFileEmpty: String,
    val feedbackFilePickerUnavailable: String,
    val feedbackSystemVpnUnavailable: String,
    val feedbackCacheCleared: String,
    val feedbackCacheClearFailed: String,
    val importEmpty: String,
    val importTooLarge: String,
    val importInvalidJson: String,
    val importUnrecognizedFormat: String,
    val importEncryptedBackup: String = "Encrypted backup: enter password in encrypted import",
    val importInvalidSchema: String,
    val importUnsupportedSchemaPrefix: String,
    val importInvalidDesyncModePrefix: String,
    val importInvalidDnsPrefix: String,
    val importInvalidSplitModePrefix: String,
    val importInvalidThemePrefix: String,
    val importInvalidLanguagePrefix: String,
    val importSuccess: String,
    val importSuccessReconnect: String,

    // ── VPN Service, Notifications, Tile & Widget ──
    val notificationChannelName: String,
    val notificationChannelDesc: String,
    val notificationActionDisconnect: String,
    val notificationActionReconnect: String,
    val notificationActionPause5m: String = "Pause 5m",
    val notificationTitleConnected: String,
    val notificationTitleConnecting: String,
    val notificationSubtitleConnecting: String,
    val notificationPermissionHint: String,
    val notificationSettingsAction: String,
    val errorBackgroundStartBlocked: String,
    val errorNativeEngineLoadFailed: String,
    val errorVpnInterfaceFailed: String,
    val errorEngineStartFailed: String,
    val errorEngineExitedImmediately: String,
    val errorVpnBackgroundStart: String,
    val errorVpnReconnect: String,
    val tileStarting: String,
    val tileOff: String,
    val widgetStatusConnected: String,
    val widgetStatusConnecting: String,
    val widgetStatusOff: String,
    val widgetStatusError: String,
    val widgetActionConnect: String,
    val widgetActionDisconnect: String,
) {
    val isTurkish: Boolean
        get() = languageCode == "tr"

    fun fastestDns(name: String, ms: Long): String =
        if (isTurkish) "En hızlı: $name ($ms ms)" else "Fastest: $name ($ms ms)"

    fun speedHistoryValues(one: String, five: String, fifteen: String): String =
        if (isTurkish) "1dk $one  •  5dk $five  •  15dk $fifteen" else "1m $one  •  5m $five  •  15m $fifteen"

    fun desyncModeLabel(mode: DesyncMode): String = when (mode) {
        DesyncMode.COMBO -> desyncComboLabel
        DesyncMode.TLS_RECORD -> desyncTlsRecordLabel
        DesyncMode.FRAGMENT -> desyncFragmentLabel
        DesyncMode.SPLIT -> desyncSplitLabel
    }

    fun desyncModeSummary(mode: DesyncMode): String = when (mode) {
        DesyncMode.COMBO -> desyncComboSummary
        DesyncMode.TLS_RECORD -> desyncTlsRecordSummary
        DesyncMode.FRAGMENT -> desyncFragmentSummary
        DesyncMode.SPLIT -> desyncSplitSummary
    }

    fun splitTunnelModeLabel(mode: SplitTunnelMode): String = when (mode) {
        SplitTunnelMode.BYPASS_SELECTED -> splitModeBypassSelected
        SplitTunnelMode.ONLY_SELECTED -> splitModeOnlySelected
    }

    fun themeLabel(theme: ThemePreference): String = when (theme) {
        ThemePreference.SYSTEM -> themeSystem
        ThemePreference.DARK -> themeDark
        ThemePreference.LIGHT -> themeLight
    }

    fun glassModeLabel(mode: GlassMode): String = when (mode) {
        GlassMode.OFF -> glassModeOff
        GlassMode.FROSTED -> glassModeFrosted
        GlassMode.SOFT -> glassModeSoft
        GlassMode.LIQUID -> glassModeLiquid
    }

    fun languageOptionLabel(language: AppLanguage): String = when {
        language == AppLanguage.SYSTEM -> languageSystem
        language == AppLanguage.EN -> languageEnglish
        language == AppLanguage.TR -> languageTurkish
        else -> Locale.forLanguageTag(language.code).let { loc ->
            loc.getDisplayName(loc).replaceFirstChar { c ->
                if (c.isLowerCase()) c.titlecase(loc) else c.toString()
            }
        }
    }

    fun stageLabel(rawStageLabel: String): String = when (rawStageLabel) {
        "ComboMultiRecord" -> stageCombo
        "OobSniDesync" -> stageOobSni
        "MultiRecordOob" -> stageMultiOob
        "FineFragment" -> stageFineFragment
        "DeepRecordStorm" -> stageDeepStorm
        "SlowSniSlice" -> stageSlowSni
        "DirectPassthrough" -> stagePassthrough
        else -> rawStageLabel
    }

    fun stageShort(stageNumber: Int, rawStageLabel: String): String =
        "$stageWord $stageNumber \u00B7 ${stageLabel(rawStageLabel)}"

    fun tileStage(stageNumber: Int): String =
        "$stageWord ${stageNumber.coerceAtLeast(1)}"

    fun notificationConnectedSubtitle(stageNumber: Int, rxText: String, txText: String, activeConnections: Int = 0): String =
        buildString {
            append("$stageWord ${stageNumber.coerceAtLeast(1)}")
            if (activeConnections > 0) append(" \u00B7 $activeConnections conn")
            append(" \u00B7 \u2193 $rxText  \u2191 $txText")
        }

    fun localizeChangeSummary(rawSummary: String): String {
        if (rawSummary.isBlank()) return ""
        return rawSummary
            .split(',')
            .mapNotNull { token ->
                val trimmed = token.trim()
                if (trimmed.isEmpty()) return@mapNotNull null
                when (trimmed) {
                    "Mode" -> changeKeyMode
                    "Chunk" -> changeKeyChunk
                    "DNS" -> changeKeyDns
                    "DoH" -> changeKeyDoh
                    "IPv4" -> changeKeyIpv4
                    "QUIC" -> changeKeyQuic
                    "Bypass" -> changeKeyBypass
                    "Apps" -> changeKeyApps
                    else -> trimmed
                }
            }
            .joinToString(", ")
    }

    fun reconnectToApplyWithSummary(rawSummary: String): String {
        val localized = localizeChangeSummary(rawSummary)
        return if (localized.isNotBlank()) {
            "$reconnectToApplyPrefix \u00B7 $localized"
        } else {
            reconnectToApply
        }
    }

    fun filterSelectedCount(count: Int): String = "$filterSelected ($count)"

    fun splitBypassedCount(count: Int): String = "$count $splitBypassedSuffix"

    fun splitRoutedCount(count: Int): String = "$count $splitRoutedSuffix"

    fun updateVersionOnGitHub(versionTag: String): String =
        if (isTurkish) "GitHub'da $versionTag" else "$versionTag on GitHub"

    fun updateAvailableWithTag(versionTag: String): String =
        "$updateAvailableTitle \u00B7 $versionTag"

    fun updateVersionAvailable(version: String): String {
        val tag = if (version.startsWith("v", ignoreCase = true)) version else "v$version"
        return if (isTurkish) "$tag sürümü mevcut" else "Update $tag available"
    }

    fun cdLiveThroughput(rateLabel: String): String = "$cdLiveThroughputPrefix $rateLabel"

    fun diagnosticsAllPassed(total: Int): String =
        if (isTurkish) "$total kontrolün tamamı geçti" else "All $total checks passed"

    fun diagnosticsPartialPassed(passedCount: Int, total: Int): String =
        if (isTurkish) "$total kontrolden $passedCount geçti" else "$passedCount of $total passed"

    fun diagnosticsIssuesDetected(failedCount: Int): String =
        if (isTurkish) {
            "$failedCount sorun algılandı - DNS veya ağ ayarlarını kontrol edin"
        } else {
            val noun = if (failedCount == 1) "issue" else "issues"
            "$failedCount $noun detected - check DNS or network settings"
        }

    fun errorDuplicateDomain(domain: String): String =
        if (isTurkish) "$domain zaten istisna listesinde" else "$domain is already in the bypass list"

    fun cdRemoveDomain(domain: String): String =
        if (isTurkish) "$domain kaldır" else "Remove $domain"

    fun clearedSelectedApps(count: Int): String =
        if (isTurkish) {
            "$count seçili uygulama temizlendi"
        } else {
            val noun = if (count == 1) "app" else "apps"
            "Cleared $count selected $noun"
        }

    fun dnsUpdatedTo(displayAddr: String): String =
        if (isTurkish) "DNS güncellendi: $displayAddr" else "DNS updated to $displayAddr"

    fun addedBypassDomain(domain: String): String =
        if (isTurkish) "$domain istisna listesine eklendi" else "Added $domain to bypass list"

    fun removedBypassDomain(domain: String): String =
        if (isTurkish) "$domain kaldırıldı" else "Removed $domain"

    fun importFailed(reason: String): String =
        if (isTurkish) "İçe aktarma başarısız: $reason" else "Import failed: $reason"

    fun importErrorReason(error: SettingsImportException): String = when (error) {
        is SettingsImportException.Empty -> importEmpty
        is SettingsImportException.TooLarge -> importTooLarge
        is SettingsImportException.InvalidJson -> importInvalidJson
        is SettingsImportException.UnrecognizedFormat -> importUnrecognizedFormat
        is SettingsImportException.EncryptedBackup -> importEncryptedBackup
        is SettingsImportException.UnsupportedSchema -> {
            if (error.version != null) {
                "$importUnsupportedSchemaPrefix: ${error.version}"
            } else {
                importInvalidSchema
            }
        }
        is SettingsImportException.InvalidDesyncMode ->
            withOptionalDetail(importInvalidDesyncModePrefix, error.value)
        is SettingsImportException.InvalidDns ->
            withOptionalDetail(importInvalidDnsPrefix, error.redactedValue)
        is SettingsImportException.InvalidSplitMode ->
            withOptionalDetail(importInvalidSplitModePrefix, error.value)
        is SettingsImportException.InvalidTheme ->
            withOptionalDetail(importInvalidThemePrefix, error.value)
        is SettingsImportException.InvalidLanguage ->
            withOptionalDetail(importInvalidLanguagePrefix, error.value)
    }

    private fun withOptionalDetail(prefix: String, detail: String): String =
        if (detail.isNotBlank()) "$prefix: $detail" else prefix

    fun doctorCheckName(rawName: String): String {
        if (!isTurkish) return rawName
        return when (rawName) {
            "Engine Init" -> "Motor Başlatma"
            "DNS Ring" -> "DNS Halkası"
            "Native Library" -> "Yerel Kütüphane"
            else -> rawName
        }
    }

    fun reportTunnelPhase(phase: TunnelPhase): String = if (isTurkish) {
        when (phase) {
            TunnelPhase.CONNECTED -> statusConnected
            TunnelPhase.CONNECTING -> statusConnecting
            TunnelPhase.DISCONNECTED -> statusNotConnected
            TunnelPhase.ERROR -> statusTunnelError
        }
    } else {
        phase.name
    }

    fun reportBypassDomainsValue(count: Int): String =
        if (isTurkish) "$count yapılandırıldı (gizlendi)" else "$count configured (redacted)"

    fun reportSplitTunnelMode(mode: SplitTunnelMode): String =
        if (isTurkish) splitTunnelModeLabel(mode) else mode.label

    fun reportSplitTunnelValue(mode: SplitTunnelMode, appCount: Int): String =
        if (isTurkish) {
            "${reportSplitTunnelMode(mode)} ($appCount uygulama, gizlendi)"
        } else {
            "${reportSplitTunnelMode(mode)} ($appCount apps, redacted)"
        }

    fun reportProbesSummary(ok: Boolean, checkCount: Int): String {
        val badge = if (ok) reportBadgePass else reportBadgeFail
        return if (isTurkish) {
            "$reportProbesLabel: $badge ($checkCount kontrol)"
        } else {
            "$reportProbesLabel: $badge ($checkCount checks)"
        }
    }

    fun friendlyError(raw: String?): String {
        val msg = raw?.trim().orEmpty()
        if (msg.isBlank()) return heroTunnelStoppedUnexpectedly
        val lower = msg.lowercase(Locale.ROOT)
        return when {
            "permission" in lower || "prepare" in lower -> feedbackVpnPermissionRequired
            "dns" in lower -> if (isTurkish) "DNS hatası: DNS/DoH ayarını kontrol et" else "DNS error: check DNS/DoH settings"
            "tun" in lower || "vpn interface" in lower -> if (isTurkish) "VPN arayüzü hatası: yeniden bağlanmayı dene" else "VPN interface error: try reconnect"
            "network" in lower || "unreachable" in lower || "no route" in lower -> if (isTurkish) "Ağ yok: bağlantı gelince tekrar dene" else "Network unavailable: waiting for connection"
            "timeout" in lower -> if (isTurkish) "Zaman aşımı: ağı veya DNS'i kontrol et" else "Timeout: check network or DNS"
            else -> msg.take(120)
        }
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }
        private val cache = java.util.concurrent.ConcurrentHashMap<String, DpiMobileStrings>()

        private fun assetCode(language: AppLanguage, systemLocale: Locale): String = when {
            language == AppLanguage.SYSTEM -> systemLocale.language.lowercase(Locale.ROOT).let { if (it == "tr") "tr" else it }
            else -> language.code.lowercase(Locale.ROOT)
        }

        private fun loadFromAssets(context: Context, code: String): DpiMobileStrings? {
            cache[code]?.let { return it }
            val normalized = code.lowercase(Locale.ROOT)
            val candidates = listOf("i18n/$normalized.json", "i18n/${normalized.substringBefore('-')}.json")
            for (path in candidates.distinct()) {
                val loaded = runCatching {
                    context.assets.open(path).bufferedReader().use { it.readText() }
                }.getOrNull() ?: continue
                val parsed = runCatching { json.decodeFromString<DpiMobileStrings>(loaded) }.getOrNull() ?: continue
                cache[normalized] = parsed
                return parsed
            }
            return null
        }

        fun resolve(
            language: AppLanguage,
            systemLocale: Locale = Locale.getDefault(),
            context: Context? = null,
        ): DpiMobileStrings {
            val code = assetCode(language, systemLocale)
            if (context != null) {
                loadFromAssets(context, code)?.let { return it }
            }
            return when {
                code == "tr" -> TurkishStrings
                code == "en" -> EnglishStrings
                language == AppLanguage.EN -> EnglishStrings
                language == AppLanguage.TR -> TurkishStrings
                else -> EnglishStrings
            }
        }

        fun forLanguage(
            language: AppLanguage,
            systemLocale: Locale = Locale.getDefault(),
            context: Context? = null,
        ): DpiMobileStrings = resolve(language, systemLocale, context)
    }
}

val EnglishStrings = DpiMobileStrings(
    languageCode = "en",

    tabTunnel = "Tunnel",
    tabApps = "Apps",
    tabSettings = "Settings",

    actionConnect = "Connect",
    actionDisconnect = "Disconnect",
    actionReconnect = "Reconnect",
    actionDone = "Done",
    actionDismiss = "Dismiss",
    actionUndo = "Undo",
    actionApply = "Apply",
    actionAdd = "Add",
    actionOpen = "Open",
    actionDownload = "Download",
    actionCopy = "Copy",
    actionCopied = "Copied",
    actionRerun = "Re-run",
    actionClearSearch = "Clear Search",
    valueEnabled = "Enabled",
    valueOff = "Off",
    valueAllowed = "Allowed",
    valueAllApps = "All Apps",
    customDohLabel = "custom DoH",

    statusConnected = "Connected",
    statusConnecting = "Connecting",
    statusConnectingEllipsis = "Connecting...",
    statusNotConnected = "Not Connected",
    statusDisconnected = "Disconnected",
    statusConnectionError = "Connection Error",
    statusTunnelError = "Tunnel Error",
    statusPassed = "Passed",
    statusFailed = "Failed",
    heroEstablishingTunnel = "Establishing local tunnel...",
    heroTunnelReady = "Local anti-DPI tunnel ready",
    heroTunnelStoppedUnexpectedly = "Tunnel stopped unexpectedly",

    reconnectSettingsChanged = "Settings Changed",
    reconnectToApply = "Reconnect to apply",
    reconnectToApplyPrefix = "Reconnect to apply",
    accessoryEstablishingTunnel = "Establishing tunnel",
    accessoryConnectionInterrupted = "Connection interrupted",
    accessoryTapToOpen = "Tap to open tunnel",
    cdReconnectTunnel = "Reconnect tunnel",
    cdDisconnectTunnel = "Disconnect tunnel",
    changeKeyMode = "Mode",
    changeKeyChunk = "Chunk",
    changeKeyDns = "DNS",
    changeKeyDoh = "DoH",
    changeKeyIpv4 = "IPv4",
    changeKeyQuic = "QUIC",
    changeKeyBypass = "Bypass",
    changeKeyApps = "Apps",

    sectionConnection = "Connection",
    sectionProfile = "Profile",
    metricDownload = "Download",
    metricUpload = "Upload",
    metricUptime = "Uptime",
    metricActivity = "Activity",
    metricStrategy = "Strategy",
    metricMode = "Mode",
    metricDns = "DNS",
    metricQuicBlocked = "QUIC Blocked",
    metricQuicBlocking = "QUIC Blocking",
    metricDroppedPackets = "Dropped Packets",
    metricSplitTunnel = "Split Tunnel",
    cdLiveThroughputPrefix = "Live throughput",
    splitNoneProtected = "0 apps (none protected)",
    splitBypassedSuffix = "Bypassed",
    splitRoutedSuffix = "Routed",

    stageWord = "Stage",
    stageCombo = "Combo",
    stageOobSni = "OOB SNI",
    stageMultiOob = "Multi + OOB",
    stageFineFragment = "Fine Fragment",
    stageDeepStorm = "Deep Storm",
    stageSlowSni = "Slow SNI",
    stagePassthrough = "Passthrough",

    diagnosticsTitle = "Diagnostics",
    diagnosticsChecksHeader = "Checks",
    diagnosticsRunning = "Verifying DNS, DoH, and TLS connectivity...",
    diagnosticsEmptyReturned = "No diagnostic checks were returned. Tap Re-run to try again.",
    diagnosticsTapToRun = "Tap Re-run to verify DNS, DoH, and TLS endpoints.",
    diagnosticsShareSubject = "vdpi Diagnostics Report",
    diagnosticsShareChooser = "Share Diagnostics",
    cdShareDiagnostics = "Share diagnostics report",
    logsTitle = "Engine Logs",
    logsEmptyTitle = "No Engine Logs Yet",
    logsEmptySubtitle = "Connect the tunnel to record activity.",
    logsClipboardLabel = "vdpi engine logs",

    reportHeader = "vdpi Android Diagnostics Report",
    reportAppVersionLabel = "App Version",
    reportEngineLabel = "Engine",
    reportTunnelStateLabel = "Tunnel State",
    reportActiveStageLabel = "Active Stage",
    reportDesyncModeLabel = "Desync Mode",
    reportChunkParam = "chunk",
    reportIpv4OnlyLabel = "IPv4-only",
    reportStateEnabled = "enabled",
    reportStateDisabled = "disabled",
    reportYes = "yes",
    reportNo = "no",
    reportBypassDomainsLabel = "Bypass Domains",
    reportProbesLabel = "Diagnostic Probes",
    reportProbesNotRun = "not run yet",
    reportBadgePass = "PASS",
    reportBadgeFail = "FAIL",

    appsTitle = "Apps",
    splitModeBypassSelected = "Bypass Selected",
    splitModeOnlySelected = "Only Selected",
    appsBypassSelectedFooter = "Selected apps connect directly without DPI bypass.",
    appsOnlySelectedFooter = "Only selected apps route through vdpi.",
    cdResetSelectedApps = "Reset selected apps",
    filterAll = "All",
    filterSelected = "Selected",
    filterSystem = "System",
    filterSelectVisible = "Select visible",
    filterDeselectVisible = "Deselect visible",
    badgeSystem = "System",
    appsLoading = "Loading installed apps",
    appsEmptySelectedTitle = "No Apps Selected",
    appsEmptySearchTitle = "No Matching Apps",
    appsEmptyAllTitle = "No Apps Available",
    appsEmptySelectedSubtitle = "Switch to All and toggle any app to include it.",
    appsEmptySearchSubtitle = "Try another app name or package identifier.",
    appsEmptyAllSubtitle = "Enable System to inspect system packages.",
    appsSearchPlaceholder = "Search apps",
    cdClearSearch = "Clear search",

    settingsTitle = "Settings",
    sectionDesyncEngine = "Desync Engine",
    desyncComboLabel = "Combo",
    desyncComboSummary = "4-record TLS split + adaptive 7-stage auto-heal",
    desyncTlsRecordLabel = "TLS Record",
    desyncTlsRecordSummary = "Split ClientHello across two RFC TLS records",
    desyncFragmentLabel = "Fragment",
    desyncFragmentSummary = "Single outer TLS record sliced at SNI boundaries",
    desyncSplitLabel = "Split",
    desyncSplitSummary = "Initial chunk-byte TCP split on first flight",
    labelChunkSize = "Chunk Size",
    cdDecreaseChunkSize = "Decrease chunk size",
    cdIncreaseChunkSize = "Increase chunk size",
    footerDesyncEngine = "Splits initial TLS ClientHello packets to evade DPI inspection. Chunk size sets the first fragment length (1-64 bytes).",

    sectionDnsPrivacy = "DNS & Privacy",
    placeholderCustomDns = "Custom DNS (IP or https://...)",
    errorInvalidDns = "Enter a valid IPv4, IPv6, or https:// DoH URL",
    labelDoh = "DNS over HTTPS",
    subtitleDohRequired = "Required for HTTPS DoH URL",
    subtitleDohDefault = "Encrypt DNS queries with automatic failover",
    labelBlockQuic = "Block QUIC",
    subtitleBlockQuic = "Drop UDP/443 so apps fall back to TCP TLS",
    labelIpv4Only = "IPv4 Only",
    subtitleIpv4Only = "Skip AAAA lookups and IPv6 tunnel routes",
    footerDnsPrivacy = "Blocking QUIC forces HTTP/3 traffic onto TCP where DPI desync applies.",

    sectionBypassDomains = "Bypass Domains",
    placeholderAddDomain = "Add domain (e.g. example.com)",
    errorInvalidDomain = "Enter a valid domain (e.g. example.com or *.example.com)",
    footerBypassDomains = "Matching domains and subdomains connect directly without DPI desync. Local networks are bypassed automatically.",

    sectionAppearance = "Appearance",
    themeSystem = "System",
    themeDark = "Dark",
    themeLight = "Light",
    labelGlassUi = "Glass UI",
    subtitleGlassUi = "Enable frosted glass effects",

    sectionLanguage = "Language",
    languageSystem = "System",
    languageEnglish = "English",
    languageTurkish = "Türkçe",

    sectionSystem = "System",
    labelClearCache = "Clear Engine Cache",
    subtitleClearCache = "Reset learned TLS stages and DNS entries",
    labelSystemVpn = "System VPN Settings",
    subtitleSystemVpn = "Configure Always-on VPN & block-without-VPN in Android settings",
    labelExportDiagnostics = "Export Diagnostics",
    subtitleExportDiagnostics = "Share logs, config, and device info",

    sectionBackupRestore = "Backup & Restore",
    sectionProfiles = "Profiles",
    labelSaveProfile = "Save current as profile",
    profileSaved = "Profile saved",
    profileApplied = "Profile applied",
    profileNameHint = "Profile name",
    actionDelete = "Delete",
    labelExportSettings = "Export Settings",
    subtitleExportSettings = "Save configuration as JSON",
    labelImportSettings = "Import Settings",
    subtitleImportSettings = "Restore configuration from JSON",
    footerBackupRestore = "Exports desync, DNS, bypass domains, split tunnel, theme, and language preferences.",

    sectionUpdates = "Updates",
    updateAvailable = "Update available",
    updateAvailableTitle = "Update Available",
    subtitleOpenRelease = "Open release on GitHub",
    labelCheckForUpdates = "Check for Updates",
    updateUpToDate = "Up to date",
    updateCheckFailed = "Unable to check for updates",
    cdDismissUpdate = "Dismiss update notice",

    sectionAbout = "About",
    labelGitHubRepo = "GitHub Repository",

    feedbackVpnPermissionDenied = "VPN permission was denied",
    feedbackVpnPermissionRequired = "VPN permission required",
    feedbackExportSerializeFailed = "Failed to serialize settings",
    feedbackSettingsExported = "Settings exported",
    feedbackSettingsExportFailed = "Failed to export settings",
    feedbackImportFileTooLarge = "Settings file too large (max 256 KB)",
    feedbackImportReadFailed = "Could not read settings file",
    feedbackImportFileEmpty = "Settings file is empty",
    feedbackFilePickerUnavailable = "File picker unavailable",
    feedbackSystemVpnUnavailable = "System VPN settings unavailable on this device",
    feedbackCacheCleared = "Adaptive cache cleared",
    feedbackCacheClearFailed = "Failed to clear adaptive cache",
    importEmpty = "Settings JSON is empty",
    importTooLarge = "Settings JSON exceeds maximum size",
    importInvalidJson = "Invalid settings JSON",
    importUnrecognizedFormat = "Unrecognized settings backup format",
    importInvalidSchema = "Invalid backup schema version",
    importUnsupportedSchemaPrefix = "Unsupported backup schema version",
    importInvalidDesyncModePrefix = "Unsupported desync mode",
    importInvalidDnsPrefix = "Invalid DNS address",
    importInvalidSplitModePrefix = "Unsupported split tunnel mode",
    importInvalidThemePrefix = "Unsupported theme preference",
    importInvalidLanguagePrefix = "Unsupported language preference",
    importSuccess = "Settings imported",
    importSuccessReconnect = "Settings imported \u00B7 reconnect to apply",

    notificationChannelName = "Tunnel Status",
    notificationChannelDesc = "Shows tunnel status while vdpi is connected",
    notificationActionDisconnect = "Disconnect",
    notificationActionReconnect = "Reconnect",
    notificationActionPause5m = "Pause 5m",
    notificationTitleConnected = "vdpi Connected",
    notificationTitleConnecting = "Connecting to vdpi",
    notificationSubtitleConnecting = "Starting local tunnel",
    notificationPermissionHint = "Allow notifications to keep vdpi visible while connected",
    notificationSettingsAction = "Settings",
    errorBackgroundStartBlocked = "Background start blocked by system",
    errorNativeEngineLoadFailed = "Failed to load native engine",
    errorVpnInterfaceFailed = "VPN permission revoked or interface could not be created",
    errorEngineStartFailed = "Engine failed to start",
    errorEngineExitedImmediately = "Engine exited immediately after start",
    errorVpnBackgroundStart = "Unable to start VPN service in background",
    errorVpnReconnect = "Unable to reconnect VPN service",
    tileStarting = "Starting",
    tileOff = "Off",
    widgetStatusConnected = "Protected",
    widgetStatusConnecting = "Connecting...",
    widgetStatusOff = "Off",
    widgetStatusError = "Needs attention",
    widgetActionConnect = "Connect",
    widgetActionDisconnect = "Disconnect",
)

val TurkishStrings = DpiMobileStrings(
    languageCode = "tr",

    tabTunnel = "Tünel",
    tabApps = "Uygulamalar",
    tabSettings = "Ayarlar",

    actionConnect = "Bağlan",
    actionDisconnect = "Bağlantıyı Kes",
    actionReconnect = "Yeniden Bağlan",
    actionDone = "Bitti",
    actionDismiss = "Kapat",
    actionUndo = "Geri Al",
    actionApply = "Uygula",
    actionAdd = "Ekle",
    actionOpen = "Aç",
    actionDownload = "İndir",
    actionCopy = "Kopyala",
    actionCopied = "Kopyalandı",
    actionRerun = "Tekrar Çalıştır",
    actionClearSearch = "Aramayı Temizle",
    valueEnabled = "Açık",
    valueOff = "Kapalı",
    valueAllowed = "İzin Verildi",
    valueAllApps = "Tüm Uygulamalar",
    customDohLabel = "özel DoH",

    statusConnected = "Bağlı",
    statusConnecting = "Bağlanıyor",
    statusConnectingEllipsis = "Bağlanıyor...",
    statusNotConnected = "Bağlı Değil",
    statusDisconnected = "Bağlantı Kesildi",
    statusConnectionError = "Bağlantı Hatası",
    statusTunnelError = "Tünel Hatası",
    statusPassed = "Geçti",
    statusFailed = "Başarısız",
    heroEstablishingTunnel = "Yerel tünel kuruluyor...",
    heroTunnelReady = "Yerel anti-DPI tüneli hazır",
    heroTunnelStoppedUnexpectedly = "Tünel beklenmedik şekilde durdu",

    reconnectSettingsChanged = "Ayarlar Değişti",
    reconnectToApply = "Uygulamak için yeniden bağlanın",
    reconnectToApplyPrefix = "Yeniden bağlanın",
    accessoryEstablishingTunnel = "Tünel kuruluyor",
    accessoryConnectionInterrupted = "Bağlantı kesildi",
    accessoryTapToOpen = "Tüneli açmak için dokunun",
    cdReconnectTunnel = "Tüneli yeniden bağla",
    cdDisconnectTunnel = "Tünel bağlantısını kes",
    changeKeyMode = "Mod",
    changeKeyChunk = "Parça",
    changeKeyDns = "DNS",
    changeKeyDoh = "DoH",
    changeKeyIpv4 = "IPv4",
    changeKeyQuic = "QUIC",
    changeKeyBypass = "İstisna",
    changeKeyApps = "Uygulamalar",

    sectionConnection = "Bağlantı",
    sectionProfile = "Profil",
    metricDownload = "İndirme",
    metricUpload = "Yükleme",
    metricUptime = "Çalışma Süresi",
    metricActivity = "Etkinlik",
    metricStrategy = "Strateji",
    metricMode = "Mod",
    metricDns = "DNS",
    metricQuicBlocked = "Engellenen QUIC",
    metricQuicBlocking = "QUIC Engelleme",
    metricDroppedPackets = "Düşen Paketler",
    metricSplitTunnel = "Bölünmüş Tünel",
    cdLiveThroughputPrefix = "Anlık hız",
    splitNoneProtected = "0 uygulama (korumasız)",
    splitBypassedSuffix = "Hariç",
    splitRoutedSuffix = "Tünelde",

    stageWord = "Aşama",
    stageCombo = "Kombo",
    stageOobSni = "OOB SNI",
    stageMultiOob = "Çoklu + OOB",
    stageFineFragment = "İnce Parçalama",
    stageDeepStorm = "Derin Fırtına",
    stageSlowSni = "Yavaş SNI",
    stagePassthrough = "Doğrudan Geçiş",

    diagnosticsTitle = "Tanılama",
    diagnosticsChecksHeader = "Kontroller",
    diagnosticsRunning = "DNS, DoH ve TLS bağlantısı doğrulanıyor...",
    diagnosticsEmptyReturned = "Tanılama sonucu alınamadı. Yeniden denemek için Tekrar Çalıştır'a dokunun.",
    diagnosticsTapToRun = "DNS, DoH ve TLS uç noktalarını doğrulamak için Tekrar Çalıştır'a dokunun.",
    diagnosticsShareSubject = "vdpi Tanılama Raporu",
    diagnosticsShareChooser = "Tanılamayı Paylaş",
    cdShareDiagnostics = "Tanılama raporunu paylaş",
    logsTitle = "Motor Günlükleri",
    logsEmptyTitle = "Henüz Motor Günlüğü Yok",
    logsEmptySubtitle = "Etkinliği kaydetmek için tüneli bağlayın.",
    logsClipboardLabel = "vdpi motor günlükleri",

    reportHeader = "vdpi Android Tanılama Raporu",
    reportAppVersionLabel = "Uygulama Sürümü",
    reportEngineLabel = "Motor",
    reportTunnelStateLabel = "Tünel Durumu",
    reportActiveStageLabel = "Etkin Aşama",
    reportDesyncModeLabel = "Desync Modu",
    reportChunkParam = "parça",
    reportIpv4OnlyLabel = "Yalnızca IPv4",
    reportStateEnabled = "etkin",
    reportStateDisabled = "devre dışı",
    reportYes = "evet",
    reportNo = "hayır",
    reportBypassDomainsLabel = "İstisna Alan Adları",
    reportProbesLabel = "Tanılama Testleri",
    reportProbesNotRun = "henüz çalıştırılmadı",
    reportBadgePass = "BAŞARILI",
    reportBadgeFail = "BAŞARISIZ",

    appsTitle = "Uygulamalar",
    splitModeBypassSelected = "Seçilileri Atla",
    splitModeOnlySelected = "Sadece Seçililer",
    appsBypassSelectedFooter = "Seçili uygulamalar DPI aşımı olmadan doğrudan bağlanır.",
    appsOnlySelectedFooter = "Yalnızca seçili uygulamalar vdpi üzerinden yönlendirilir.",
    cdResetSelectedApps = "Seçili uygulamaları sıfırla",
    filterAll = "Tümü",
    filterSelected = "Seçili",
    filterSystem = "Sistem",
    filterSelectVisible = "Görünenleri seç",
    filterDeselectVisible = "Görünenleri kaldır",
    badgeSystem = "Sistem",
    appsLoading = "Yüklü uygulamalar yükleniyor",
    appsEmptySelectedTitle = "Seçili Uygulama Yok",
    appsEmptySearchTitle = "Eşleşen Uygulama Yok",
    appsEmptyAllTitle = "Uygulama Bulunamadı",
    appsEmptySelectedSubtitle = "Eklemek için Tümü sekmesine geçip bir uygulamayı seçin.",
    appsEmptySearchSubtitle = "Başka bir uygulama adı veya paket adı deneyin.",
    appsEmptyAllSubtitle = "Sistem paketlerini görmek için Sistem filtresini açın.",
    appsSearchPlaceholder = "Uygulama ara",
    cdClearSearch = "Aramayı temizle",

    settingsTitle = "Ayarlar",
    sectionDesyncEngine = "Desync Motoru",
    desyncComboLabel = "Kombo",
    desyncComboSummary = "4 kayıtlı TLS bölme + 7 aşamalı otomatik onarım",
    desyncTlsRecordLabel = "TLS Kaydı",
    desyncTlsRecordSummary = "ClientHello paketini iki RFC TLS kaydına böler",
    desyncFragmentLabel = "Parçalama",
    desyncFragmentSummary = "Tek dış TLS kaydını SNI sınırlarından dilimler",
    desyncSplitLabel = "Bölme",
    desyncSplitSummary = "İlk pakette bayt düzeyinde TCP bölme uygular",
    labelChunkSize = "Parça Boyutu",
    cdDecreaseChunkSize = "Parça boyutunu azalt",
    cdIncreaseChunkSize = "Parça boyutunu artır",
    footerDesyncEngine = "DPI denetimini aşmak için ilk TLS ClientHello paketlerini böler. Parça boyutu ilk dilim uzunluğunu belirler (1-64 bayt).",

    sectionDnsPrivacy = "DNS ve Gizlilik",
    placeholderCustomDns = "Özel DNS (IP veya https://...)",
    errorInvalidDns = "Geçerli bir IPv4, IPv6 veya https:// DoH adresi girin",
    labelDoh = "HTTPS Üzerinden DNS",
    subtitleDohRequired = "HTTPS DoH adresi için zorunlu",
    subtitleDohDefault = "DNS sorgularını otomatik yedeklemeyle şifreler",
    labelBlockQuic = "QUIC Engelle",
    subtitleBlockQuic = "Uygulamaların TCP TLS'e geçmesi için UDP/443 trafiğini keser",
    labelIpv4Only = "Yalnızca IPv4",
    subtitleIpv4Only = "AAAA sorgularını ve IPv6 tünel rotalarını atlar",
    footerDnsPrivacy = "QUIC engelleme, HTTP/3 trafiğini DPI desync uygulanan TCP'ye yönlendirir.",

    sectionBypassDomains = "İstisna Alan Adları",
    placeholderAddDomain = "Alan adı ekle (örn. example.com)",
    errorInvalidDomain = "Geçerli bir alan adı girin (örn. example.com veya *.example.com)",
    footerBypassDomains = "Eşleşen alan adları ve alt alan adları DPI desync olmadan doğrudan bağlanır. Yerel ağlar otomatik olarak hariç tutulur.",

    sectionAppearance = "Görünüm",
    themeSystem = "Sistem",
    themeDark = "Koyu",
    themeLight = "Açık",
    labelGlassUi = "Cam Arayüz",
    subtitleGlassUi = "Buzlu cam efektlerini etkinleştir",

    sectionLanguage = "Dil",
    languageSystem = "Sistem",
    languageEnglish = "English",
    languageTurkish = "Türkçe",

    sectionSystem = "Sistem",
    labelClearCache = "Motor Önbelleğini Temizle",
    subtitleClearCache = "Öğrenilen TLS aşamalarını ve DNS kayıtlarını sıfırlar",
    labelSystemVpn = "Sistem VPN Ayarları",
    subtitleSystemVpn = "Android ayarlarında Her Zaman Açık VPN'i yapılandırın",
    labelExportDiagnostics = "Tanılama Dışa Aktar",
    subtitleExportDiagnostics = "Günlükleri, yapılandırmayı ve cihaz bilgisini paylaş",

    sectionBackupRestore = "Yedekle ve Geri Yükle",
    sectionProfiles = "Profiller",
    labelSaveProfile = "Mevcut ayarları profil olarak kaydet",
    profileSaved = "Profil kaydedildi",
    profileApplied = "Profil uygulandı",
    profileNameHint = "Profil adı",
    actionDelete = "Sil",
    labelExportSettings = "Ayarları Dışa Aktar",
    subtitleExportSettings = "Yapılandırmayı JSON olarak kaydet",
    labelImportSettings = "Ayarları İçe Aktar",
    subtitleImportSettings = "Yapılandırmayı JSON dosyasından geri yükle",
    footerBackupRestore = "Desync, DNS, istisna alan adları, bölünmüş tünel, tema ve dil tercihlerini dışa aktarır.",

    sectionUpdates = "Güncellemeler",
    updateAvailable = "Güncelleme mevcut",
    updateAvailableTitle = "Güncelleme Mevcut",
    subtitleOpenRelease = "Sürümü GitHub'da aç",
    labelCheckForUpdates = "Güncellemeleri Denetle",
    updateUpToDate = "Güncel",
    updateCheckFailed = "Güncellemeler denetlenemedi",
    cdDismissUpdate = "Güncelleme bildirimini kapat",

    sectionAbout = "Hakkında",
    labelGitHubRepo = "GitHub Deposu",

    feedbackVpnPermissionDenied = "VPN izni reddedildi",
    feedbackVpnPermissionRequired = "VPN izni gerekli",
    feedbackExportSerializeFailed = "Ayarlar serileştirilemedi",
    feedbackSettingsExported = "Ayarlar dışa aktarıldı",
    feedbackSettingsExportFailed = "Ayarlar dışa aktarılamadı",
    feedbackImportFileTooLarge = "Ayar dosyası çok büyük (en fazla 256 KB)",
    feedbackImportReadFailed = "Ayar dosyası okunamadı",
    feedbackImportFileEmpty = "Ayar dosyası boş",
    feedbackFilePickerUnavailable = "Dosya seçici kullanılamıyor",
    feedbackSystemVpnUnavailable = "Bu cihazda sistem VPN ayarları kullanılamıyor",
    feedbackCacheCleared = "Uyarlamalı önbellek temizlendi",
    feedbackCacheClearFailed = "Uyarlamalı önbellek temizlenemedi",
    importEmpty = "Ayar JSON dosyası boş",
    importTooLarge = "Ayar JSON dosyası en büyük boyutu aşıyor",
    importInvalidJson = "Geçersiz ayar JSON dosyası",
    importUnrecognizedFormat = "Tanınmayan ayar yedeği biçimi",
    importInvalidSchema = "Geçersiz yedek şema sürümü",
    importUnsupportedSchemaPrefix = "Desteklenmeyen yedek şema sürümü",
    importInvalidDesyncModePrefix = "Desteklenmeyen desync modu",
    importInvalidDnsPrefix = "Geçersiz DNS adresi",
    importInvalidSplitModePrefix = "Desteklenmeyen bölünmüş tünel modu",
    importInvalidThemePrefix = "Desteklenmeyen tema tercihi",
    importInvalidLanguagePrefix = "Desteklenmeyen dil tercihi",
    importSuccess = "Ayarlar içe aktarıldı",
    importSuccessReconnect = "Ayarlar içe aktarıldı \u00B7 uygulamak için yeniden bağlanın",

    notificationChannelName = "Tünel Durumu",
    notificationChannelDesc = "vdpi bağlıyken tünel durumunu gösterir",
    notificationActionDisconnect = "Bağlantıyı Kes",
    notificationActionReconnect = "Yeniden Bağlan",
    notificationActionPause5m = "5 dk duraklat",
    notificationTitleConnected = "vdpi Bağlı",
    notificationTitleConnecting = "vdpi Bağlanıyor",
    notificationSubtitleConnecting = "Yerel tünel başlatılıyor",
    notificationPermissionHint = "Bağlıyken vdpi durumunu görmek için bildirimlere izin verin",
    notificationSettingsAction = "Ayarlar",
    errorBackgroundStartBlocked = "Arka plan başlatma sistem tarafından engellendi",
    errorNativeEngineLoadFailed = "Yerel motor yüklenemedi",
    errorVpnInterfaceFailed = "VPN izni iptal edildi veya arayüz oluşturulamadı",
    errorEngineStartFailed = "Motor başlatılamadı",
    errorEngineExitedImmediately = "Motor başlatıldıktan hemen sonra kapandı",
    errorVpnBackgroundStart = "VPN servisi arka planda başlatılamadı",
    errorVpnReconnect = "VPN servisi yeniden bağlanamadı",
    tileStarting = "Başlatılıyor",
    tileOff = "Kapalı",
    widgetStatusConnected = "Korunuyor",
    widgetStatusConnecting = "Bağlanıyor...",
    widgetStatusOff = "Kapalı",
    widgetStatusError = "Dikkat gerekiyor",
    widgetActionConnect = "Bağlan",
    widgetActionDisconnect = "Kes",
)

val LocalDpiMobileStrings = staticCompositionLocalOf { EnglishStrings }

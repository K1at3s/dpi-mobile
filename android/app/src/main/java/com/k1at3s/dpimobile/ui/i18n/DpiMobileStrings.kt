package com.k1at3s.dpimobile.ui.i18n

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.k1at3s.dpimobile.data.AppLanguage
import com.k1at3s.dpimobile.data.SettingsImportException
import com.k1at3s.dpimobile.data.SplitTunnelMode
import com.k1at3s.dpimobile.data.GlassMode
import com.k1at3s.dpimobile.data.ThemePreference
import com.k1at3s.dpimobile.data.UpdateDownloadFailureReason
import com.k1at3s.dpimobile.engine.DesyncMode
import com.k1at3s.dpimobile.vpn.TunnelPhase
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.Locale

@Immutable
@Serializable(with = DpiMobileStringsSerializer::class)
class DpiMobileStrings internal constructor(
    internal val values: Map<String, String>,
) {
    val languageCode: String = values["languageCode"] ?: "en"
    val tabTunnel: String = values["tabTunnel"] ?: ""
    val tabApps: String = values["tabApps"] ?: ""
    val tabSettings: String = values["tabSettings"] ?: ""
    val actionConnect: String = values["actionConnect"] ?: ""
    val actionDisconnect: String = values["actionDisconnect"] ?: ""
    val actionReconnect: String = values["actionReconnect"] ?: ""
    val actionDone: String = values["actionDone"] ?: ""
    val actionCancel: String = values["actionCancel"] ?: "Cancel"
    val actionDismiss: String = values["actionDismiss"] ?: ""
    val actionUndo: String = values["actionUndo"] ?: ""
    val actionApply: String = values["actionApply"] ?: ""
    val actionGotIt: String = values["actionGotIt"] ?: "Got it"
    val onboardingTitle: String = values["onboardingTitle"] ?: "Welcome to DPI Mobile"
    val onboardingBody: String = values["onboardingBody"] ?: "Connect uses Android VPN permission. Allow notifications for status, and use Always-on VPN in System settings if you want automatic protection."
    val actionAdd: String = values["actionAdd"] ?: ""
    val actionOpen: String = values["actionOpen"] ?: ""
    val actionDownload: String = values["actionDownload"] ?: ""
    val actionCopy: String = values["actionCopy"] ?: ""
    val actionCopied: String = values["actionCopied"] ?: ""
    val actionRerun: String = values["actionRerun"] ?: ""
    val actionClearSearch: String = values["actionClearSearch"] ?: ""
    val valueEnabled: String = values["valueEnabled"] ?: ""
    val valueOff: String = values["valueOff"] ?: ""
    val labelOn: String = values["labelOn"] ?: "On"
    val labelOff: String = values["labelOff"] ?: "Off"
    val valueAllowed: String = values["valueAllowed"] ?: ""
    val valueAllApps: String = values["valueAllApps"] ?: ""
    val customDohLabel: String = values["customDohLabel"] ?: ""
    val statusConnected: String = values["statusConnected"] ?: ""
    val statusConnecting: String = values["statusConnecting"] ?: ""
    val statusConnectingEllipsis: String = values["statusConnectingEllipsis"] ?: ""
    val statusNotConnected: String = values["statusNotConnected"] ?: ""
    val statusDisconnected: String = values["statusDisconnected"] ?: ""
    val statusConnectionError: String = values["statusConnectionError"] ?: ""
    val statusTunnelError: String = values["statusTunnelError"] ?: ""
    val statusPassed: String = values["statusPassed"] ?: ""
    val statusFailed: String = values["statusFailed"] ?: ""
    val heroEstablishingTunnel: String = values["heroEstablishingTunnel"] ?: ""
    val heroTunnelReady: String = values["heroTunnelReady"] ?: ""
    val heroTunnelStoppedUnexpectedly: String = values["heroTunnelStoppedUnexpectedly"] ?: ""
    val reconnectSettingsChanged: String = values["reconnectSettingsChanged"] ?: ""
    val reconnectToApply: String = values["reconnectToApply"] ?: ""
    val reconnectToApplyPrefix: String = values["reconnectToApplyPrefix"] ?: ""
    val accessoryEstablishingTunnel: String = values["accessoryEstablishingTunnel"] ?: ""
    val accessoryConnectionInterrupted: String = values["accessoryConnectionInterrupted"] ?: ""
    val accessoryTapToOpen: String = values["accessoryTapToOpen"] ?: ""
    val cdReconnectTunnel: String = values["cdReconnectTunnel"] ?: ""
    val cdDisconnectTunnel: String = values["cdDisconnectTunnel"] ?: ""
    val changeKeyMode: String = values["changeKeyMode"] ?: ""
    val changeKeyChunk: String = values["changeKeyChunk"] ?: ""
    val changeKeyDns: String = values["changeKeyDns"] ?: ""
    val changeKeyDoh: String = values["changeKeyDoh"] ?: ""
    val changeKeyIpv4: String = values["changeKeyIpv4"] ?: ""
    val changeKeyQuic: String = values["changeKeyQuic"] ?: ""
    val changeKeyBypass: String = values["changeKeyBypass"] ?: ""
    val changeKeyApps: String = values["changeKeyApps"] ?: ""
    val sectionConnection: String = values["sectionConnection"] ?: ""
    val sectionProfile: String = values["sectionProfile"] ?: ""
    val metricDownload: String = values["metricDownload"] ?: ""
    val metricUpload: String = values["metricUpload"] ?: ""
    val metricUptime: String = values["metricUptime"] ?: ""
    val metricActivity: String = values["metricActivity"] ?: ""
    val metricStrategy: String = values["metricStrategy"] ?: ""
    val metricMode: String = values["metricMode"] ?: ""
    val metricDns: String = values["metricDns"] ?: ""
    val metricQuicBlocked: String = values["metricQuicBlocked"] ?: ""
    val metricQuicBlocking: String = values["metricQuicBlocking"] ?: ""
    val metricDroppedPackets: String = values["metricDroppedPackets"] ?: ""
    val metricSplitTunnel: String = values["metricSplitTunnel"] ?: ""
    val cdLiveThroughputPrefix: String = values["cdLiveThroughputPrefix"] ?: ""
    val splitNoneProtected: String = values["splitNoneProtected"] ?: ""
    val splitBypassedSuffix: String = values["splitBypassedSuffix"] ?: ""
    val splitRoutedSuffix: String = values["splitRoutedSuffix"] ?: ""
    val stageWord: String = values["stageWord"] ?: ""
    val stageCombo: String = values["stageCombo"] ?: ""
    val stageOobSni: String = values["stageOobSni"] ?: ""
    val stageMultiOob: String = values["stageMultiOob"] ?: ""
    val stageFineFragment: String = values["stageFineFragment"] ?: ""
    val stageDeepStorm: String = values["stageDeepStorm"] ?: ""
    val stageSlowSni: String = values["stageSlowSni"] ?: ""
    val stagePassthrough: String = values["stagePassthrough"] ?: ""
    val stageMicroPacedSni: String = values["stageMicroPacedSni"] ?: ""
    val stageRecordFloodOob: String = values["stageRecordFloodOob"] ?: ""
    val stageTlsHeaderSplit: String = values["stageTlsHeaderSplit"] ?: ""
    val stageHybridMax: String = values["stageHybridMax"] ?: ""
    val diagnosticsTitle: String = values["diagnosticsTitle"] ?: ""
    val sectionDiagnostics: String = values["sectionDiagnostics"] ?: "Diagnostics"
    val actionRunDiagnostics: String = values["actionRunDiagnostics"] ?: "Run connectivity test"
    val diagnosticsRunHint: String = values["diagnosticsRunHint"] ?: "Check DNS, DoH, and TLS connectivity"
    val diagnosticsChecksHeader: String = values["diagnosticsChecksHeader"] ?: ""
    val diagnosticsRunning: String = values["diagnosticsRunning"] ?: ""
    val diagnosticsEmptyReturned: String = values["diagnosticsEmptyReturned"] ?: ""
    val diagnosticsTapToRun: String = values["diagnosticsTapToRun"] ?: ""
    val diagnosticsShareSubject: String = values["diagnosticsShareSubject"] ?: ""
    val diagnosticsShareChooser: String = values["diagnosticsShareChooser"] ?: ""
    val cdShareDiagnostics: String = values["cdShareDiagnostics"] ?: ""
    val logsTitle: String = values["logsTitle"] ?: ""
    val logsEmptyTitle: String = values["logsEmptyTitle"] ?: ""
    val logsEmptySubtitle: String = values["logsEmptySubtitle"] ?: ""
    val logsClipboardLabel: String = values["logsClipboardLabel"] ?: ""
    val autoProbeSectionTitle: String = values["autoProbeSectionTitle"] ?: ""
    val autoProbeActionRun: String = values["autoProbeActionRun"] ?: ""
    val autoProbeActionRerun: String = values["autoProbeActionRerun"] ?: ""
    val autoProbeRunningMessage: String = values["autoProbeRunningMessage"] ?: ""
    val autoProbeIdleMessage: String = values["autoProbeIdleMessage"] ?: ""
    val autoProbeEmptyMessage: String = values["autoProbeEmptyMessage"] ?: ""
    val autoProbeFooterHint: String = values["autoProbeFooterHint"] ?: ""
    val autoProbeWinningStageLabel: String = values["autoProbeWinningStageLabel"] ?: ""
    val autoProbeDirectBlockedTag: String = values["autoProbeDirectBlockedTag"] ?: ""
    val autoProbeStageUnresolved: String = values["autoProbeStageUnresolved"] ?: ""
    val autoProbeReportSectionHeader: String = values["autoProbeReportSectionHeader"] ?: ""
    val autoProbeReportWinningStageLabel: String = values["autoProbeReportWinningStageLabel"] ?: ""
    val autoProbeReportNoStage: String = values["autoProbeReportNoStage"] ?: ""
    val logsCopyFull: String = values["logsCopyFull"] ?: ""
    val logsCopyUnavailable: String = values["logsCopyUnavailable"] ?: ""
    val tplAutoProbeSummaryAll: String = values["tplAutoProbeSummaryAll"] ?: ""
    val tplAutoProbeSummarySome: String = values["tplAutoProbeSummarySome"] ?: ""
    val tplAutoProbeReportHeader: String = values["tplAutoProbeReportHeader"] ?: ""
    val reportHeader: String = values["reportHeader"] ?: ""
    val reportAppVersionLabel: String = values["reportAppVersionLabel"] ?: ""
    val reportEngineLabel: String = values["reportEngineLabel"] ?: ""
    val reportTunnelStateLabel: String = values["reportTunnelStateLabel"] ?: ""
    val reportActiveStageLabel: String = values["reportActiveStageLabel"] ?: ""
    val reportDesyncModeLabel: String = values["reportDesyncModeLabel"] ?: ""
    val reportChunkParam: String = values["reportChunkParam"] ?: ""
    val reportIpv4OnlyLabel: String = values["reportIpv4OnlyLabel"] ?: ""
    val reportStateEnabled: String = values["reportStateEnabled"] ?: ""
    val reportStateDisabled: String = values["reportStateDisabled"] ?: ""
    val reportYes: String = values["reportYes"] ?: ""
    val reportNo: String = values["reportNo"] ?: ""
    val reportBypassDomainsLabel: String = values["reportBypassDomainsLabel"] ?: ""
    val reportProbesLabel: String = values["reportProbesLabel"] ?: ""
    val reportProbesNotRun: String = values["reportProbesNotRun"] ?: ""
    val reportBadgePass: String = values["reportBadgePass"] ?: ""
    val reportBadgeFail: String = values["reportBadgeFail"] ?: ""
    val appsTitle: String = values["appsTitle"] ?: ""
    val splitModeBypassSelected: String = values["splitModeBypassSelected"] ?: ""
    val splitModeOnlySelected: String = values["splitModeOnlySelected"] ?: ""
    val appsBypassSelectedFooter: String = values["appsBypassSelectedFooter"] ?: ""
    val appsOnlySelectedFooter: String = values["appsOnlySelectedFooter"] ?: ""
    val cdResetSelectedApps: String = values["cdResetSelectedApps"] ?: ""
    val filterAll: String = values["filterAll"] ?: ""
    val filterSelected: String = values["filterSelected"] ?: ""
    val filterSystem: String = values["filterSystem"] ?: ""
    val filterSelectVisible: String = values["filterSelectVisible"] ?: "Select visible"
    val filterDeselectVisible: String = values["filterDeselectVisible"] ?: "Deselect visible"
    val badgeSystem: String = values["badgeSystem"] ?: ""
    val appsLoading: String = values["appsLoading"] ?: ""
    val appsEmptySelectedTitle: String = values["appsEmptySelectedTitle"] ?: ""
    val appsEmptySearchTitle: String = values["appsEmptySearchTitle"] ?: ""
    val appsEmptyAllTitle: String = values["appsEmptyAllTitle"] ?: ""
    val appsEmptySelectedSubtitle: String = values["appsEmptySelectedSubtitle"] ?: ""
    val appsEmptySearchSubtitle: String = values["appsEmptySearchSubtitle"] ?: ""
    val appsEmptyAllSubtitle: String = values["appsEmptyAllSubtitle"] ?: ""
    val appsSearchPlaceholder: String = values["appsSearchPlaceholder"] ?: ""
    val languageSearchPlaceholder: String = values["languageSearchPlaceholder"] ?: "Search languages"
    val languageNoResults: String = values["languageNoResults"] ?: "No matching language"
    val languagePickerTitle: String = values["languagePickerTitle"] ?: "Language"
    val cdClearSearch: String = values["cdClearSearch"] ?: ""
    val settingsTitle: String = values["settingsTitle"] ?: ""
    val sectionDesyncEngine: String = values["sectionDesyncEngine"] ?: ""
    val desyncComboLabel: String = values["desyncComboLabel"] ?: ""
    val desyncComboSummary: String = values["desyncComboSummary"] ?: ""
    val desyncTlsRecordLabel: String = values["desyncTlsRecordLabel"] ?: ""
    val desyncTlsRecordSummary: String = values["desyncTlsRecordSummary"] ?: ""
    val desyncFragmentLabel: String = values["desyncFragmentLabel"] ?: ""
    val desyncFragmentSummary: String = values["desyncFragmentSummary"] ?: ""
    val desyncSplitLabel: String = values["desyncSplitLabel"] ?: ""
    val desyncSplitSummary: String = values["desyncSplitSummary"] ?: ""
    val labelChunkSize: String = values["labelChunkSize"] ?: ""
    val cdDecreaseChunkSize: String = values["cdDecreaseChunkSize"] ?: ""
    val cdIncreaseChunkSize: String = values["cdIncreaseChunkSize"] ?: ""
    val footerDesyncEngine: String = values["footerDesyncEngine"] ?: ""
    val sectionDnsPrivacy: String = values["sectionDnsPrivacy"] ?: ""
    val placeholderCustomDns: String = values["placeholderCustomDns"] ?: ""
    val errorInvalidDns: String = values["errorInvalidDns"] ?: ""
    val labelDoh: String = values["labelDoh"] ?: ""
    val subtitleDohRequired: String = values["subtitleDohRequired"] ?: ""
    val subtitleDohDefault: String = values["subtitleDohDefault"] ?: ""
    val labelBlockQuic: String = values["labelBlockQuic"] ?: ""
    val subtitleBlockQuic: String = values["subtitleBlockQuic"] ?: ""
    val labelIpv4Only: String = values["labelIpv4Only"] ?: ""
    val subtitleIpv4Only: String = values["subtitleIpv4Only"] ?: ""
    val footerDnsPrivacy: String = values["footerDnsPrivacy"] ?: ""
    val sectionBypassDomains: String = values["sectionBypassDomains"] ?: ""
    val placeholderAddDomain: String = values["placeholderAddDomain"] ?: ""
    val errorInvalidDomain: String = values["errorInvalidDomain"] ?: ""
    val footerBypassDomains: String = values["footerBypassDomains"] ?: ""
    val sectionAppearance: String = values["sectionAppearance"] ?: ""
    val themeSystem: String = values["themeSystem"] ?: ""
    val themeDark: String = values["themeDark"] ?: ""
    val themeLight: String = values["themeLight"] ?: ""
    val labelGlassUi: String = values["labelGlassUi"] ?: ""
    val subtitleGlassUi: String = values["subtitleGlassUi"] ?: ""
    val glassModeOff: String = values["glassModeOff"] ?: "Off"
    val glassModeFrosted: String = values["glassModeFrosted"] ?: "Frosted"
    val glassModeSoft: String = values["glassModeSoft"] ?: "Soft"
    val glassModeLiquid: String = values["glassModeLiquid"] ?: "Liquid"
    val labelConnectionMode: String = values["labelConnectionMode"] ?: "Connection Mode"
    val labelDesyncMode: String = values["labelDesyncMode"] ?: "Desync Mode"
    val labelSplitTunnel: String = values["labelSplitTunnel"] ?: "Split Tunnel"
    val labelNone: String = values["labelNone"] ?: "None"
    val sectionLanguage: String = values["sectionLanguage"] ?: ""
    val languageSystem: String = values["languageSystem"] ?: ""
    val languageEnglish: String = values["languageEnglish"] ?: ""
    val languageTurkish: String = values["languageTurkish"] ?: ""
    val sectionSystem: String = values["sectionSystem"] ?: ""
    val labelClearCache: String = values["labelClearCache"] ?: ""
    val subtitleClearCache: String = values["subtitleClearCache"] ?: ""
    val labelSystemVpn: String = values["labelSystemVpn"] ?: ""
    val subtitleSystemVpn: String = values["subtitleSystemVpn"] ?: ""
    val labelBiometricLock: String = values["labelBiometricLock"] ?: if (languageCode == "tr") "Biyometrik kilit" else "Biometric lock"
    val subtitleBiometricLock: String = values["subtitleBiometricLock"] ?: if (languageCode == "tr") "Uygulamayı açarken parmak izi/yüz doğrulaması iste" else "Require fingerprint/face when opening the app"
    val biometricPromptTitle: String = values["biometricPromptTitle"] ?: if (languageCode == "tr") "DPI Mobile kilidi" else "DPI Mobile lock"
    val biometricPromptSubtitle: String = values["biometricPromptSubtitle"] ?: if (languageCode == "tr") "Uygulamayı açmak için kimliğini doğrula" else "Authenticate to open the app"
    val biometricFallback: String = values["biometricFallback"] ?: if (languageCode == "tr") "Kilit ekranı PIN’i" else "Use screen lock PIN"
    val lockedMessage: String = values["lockedMessage"] ?: if (languageCode == "tr") "Uygulama kilitli - kimlik doğrula" else "App locked - authenticate"
    val labelSplitDomains: String = values["labelSplitDomains"] ?: if (languageCode == "tr") "Split domains" else "Split domains"
    val labelAutoConnectBoot: String = values["labelAutoConnectBoot"] ?: "Auto-connect on boot"
    val subtitleAutoConnectBoot: String = values["subtitleAutoConnectBoot"] ?: "Reconnect after device restart if VPN permission is granted"
    val labelExportDiagnostics: String = values["labelExportDiagnostics"] ?: "Export Diagnostics"
    val subtitleExportDiagnostics: String = values["subtitleExportDiagnostics"] ?: "Share logs, config, and device info"
    val sectionBackupRestore: String = values["sectionBackupRestore"] ?: ""
    val labelExportSettings: String = values["labelExportSettings"] ?: ""
    val subtitleExportSettings: String = values["subtitleExportSettings"] ?: ""
    val labelImportSettings: String = values["labelImportSettings"] ?: ""
    val subtitleImportSettings: String = values["subtitleImportSettings"] ?: ""
    val labelExportEncrypted: String = values["labelExportEncrypted"] ?: "Export encrypted backup"
    val subtitleExportEncrypted: String = values["subtitleExportEncrypted"] ?: "Password-protected JSON backup"
    val labelBackupPassword: String = values["labelBackupPassword"] ?: "Backup password"
    val importEncryptedFailed: String = values["importEncryptedFailed"] ?: "Encrypted import failed (wrong password or corrupt file)"
    val crashLogCleared: String = values["crashLogCleared"] ?: "Crash log cleared"
    val errorNoNetworkWaiting: String = values["errorNoNetworkWaiting"] ?: if (languageCode == "tr") "Ağ yok. Bağlantı bekleniyor…" else "No network. Waiting for connection…"
    val actionTestDnsLatency: String = values["actionTestDnsLatency"] ?: if (languageCode == "tr") "DNS gecikmesini test et" else "Test DNS latency"
    val subtitleTestDnsLatency: String = values["subtitleTestDnsLatency"] ?: if (languageCode == "tr") "En hızlı DNS önerisini al" else "Find the fastest DNS for you"
    val labelSpeedHistory: String = values["labelSpeedHistory"] ?: if (languageCode == "tr") "Hız geçmişi (1/5/15 dk)" else "Speed history (1/5/15 min)"
    val labelStageTimeline: String = values["labelStageTimeline"] ?: if (languageCode == "tr") "Aşama geçişleri" else "Stage timeline"
    val labelClearCrashLog: String = values["labelClearCrashLog"] ?: "Clear crash log"
    val subtitleClearCrashLog: String = values["subtitleClearCrashLog"] ?: "Delete last crash report"
    val sectionProfiles: String = values["sectionProfiles"] ?: "Profiles"
    val labelSaveProfile: String = values["labelSaveProfile"] ?: "Save current as profile"
    val actionUpdateProfile: String = values["actionUpdateProfile"] ?: "Update with current"
    val profileUpdated: String = values["profileUpdated"] ?: "Profile updated"
    val cdProfileActions: String = values["cdProfileActions"] ?: "Profile actions"
    val labelWifiProfile: String = values["labelWifiProfile"] ?: "Wi-Fi auto-profile"
    val labelCellularProfile: String = values["labelCellularProfile"] ?: "Cellular auto-profile"
    val profileSaved: String = values["profileSaved"] ?: "Profile saved"
    val sectionSessionHistory: String = values["sectionSessionHistory"] ?: "Connection history"
    val historyEmpty: String = values["historyEmpty"] ?: "No sessions yet"
    val labelClearHistory: String = values["labelClearHistory"] ?: "Clear history"
    val labelShowQr: String = values["labelShowQr"] ?: "Show QR code"
    val labelImportQr: String = values["labelImportQr"] ?: "Import profile from QR"
    val qrScanPrompt: String = values["qrScanPrompt"] ?: "Scan a DPI Mobile profile QR code"
    val qrTooLarge: String = values["qrTooLarge"] ?: "Profile is too large for a QR code"
    val qrInvalid: String = values["qrInvalid"] ?: "This QR code is not a valid profile"
    val qrImported: String = values["qrImported"] ?: "Profile imported from QR"
    val cameraPermissionDenied: String = values["cameraPermissionDenied"] ?: "Camera permission is needed to scan"
    val qrHint: String = values["qrHint"] ?: "Scan this code on another device to import the profile."
    val profileLimitReached: String = values["profileLimitReached"] ?: "The profile list is full (12). Delete a profile first."
    val sectionTrustedWifi: String = values["sectionTrustedWifi"] ?: "Trusted Wi-Fi"
    val footerTrustedWifi: String = values["footerTrustedWifi"] ?: "While the tunnel is on, it pauses on these networks and starts again when you leave. To use it anyway, tap Connect."
    val trustedWifiAddCurrent: String = values["trustedWifiAddCurrent"] ?: "Add current network"
    val trustedWifiLocationRationale: String = values["trustedWifiLocationRationale"] ?: "Android shares the Wi-Fi name only with apps that have location access. Choose \"Allow all the time\" so this also works in the background. The name stays on this device and your location is not read."
    val trustedWifiAccessMissing: String = values["trustedWifiAccessMissing"] ?: "Location access is not set to \"Allow all the time\", so the tunnel will not pause. Tap to open settings."
    val trustedWifiReadFailed: String = values["trustedWifiReadFailed"] ?: "Could not read the Wi-Fi name. Check that Wi-Fi and location are turned on."
    val statusTrustedWifiPaused: String = values["statusTrustedWifiPaused"] ?: "Paused on trusted Wi-Fi"
    val profileApplied: String = values["profileApplied"] ?: "Profile applied"
    val profileNameHint: String = values["profileNameHint"] ?: "Profile name"
    val actionDelete: String = values["actionDelete"] ?: "Delete"
    val actionRename: String = values["actionRename"] ?: "Rename"
    val actionDuplicate: String = values["actionDuplicate"] ?: "Copy"
    val labelRenameProfile: String = values["labelRenameProfile"] ?: "Rename profile"
    val profileActive: String = values["profileActive"] ?: "Active"
    val footerBackupRestore: String = values["footerBackupRestore"] ?: ""
    val sectionUpdates: String = values["sectionUpdates"] ?: ""
    val updateAvailable: String = values["updateAvailable"] ?: ""
    val updateAvailableTitle: String = values["updateAvailableTitle"] ?: ""
    val subtitleOpenRelease: String = values["subtitleOpenRelease"] ?: ""
    val labelCheckForUpdates: String = values["labelCheckForUpdates"] ?: ""
    val updateUpToDate: String = values["updateUpToDate"] ?: ""
    val updateCheckFailed: String = values["updateCheckFailed"] ?: ""
    val updateDownloading: String = values["updateDownloading"] ?: "Downloading update…"
    val updateDownloadFailed: String = values["updateDownloadFailed"] ?: "Update download failed"
    val updateInstallPermission: String = values["updateInstallPermission"] ?: "Allow install from this app to update"
    val updateActionRetry: String = values["updateActionRetry"] ?: ""
    val updateActionInstall: String = values["updateActionInstall"] ?: ""
    val updateActionAllowInstall: String = values["updateActionAllowInstall"] ?: ""
    val updateActionOpenReleases: String = values["updateActionOpenReleases"] ?: ""
    val updateSubtitleDownloadVerifyApk: String = values["updateSubtitleDownloadVerifyApk"] ?: ""
    val updateSubtitleOpenReleasesManual: String = values["updateSubtitleOpenReleasesManual"] ?: ""
    val updateVerifying: String = values["updateVerifying"] ?: ""
    val updateReadyTitle: String = values["updateReadyTitle"] ?: ""
    val updatePermissionTitle: String = values["updatePermissionTitle"] ?: ""
    val updatePermissionSubtitle: String = values["updatePermissionSubtitle"] ?: ""
    val updateFailedTitle: String = values["updateFailedTitle"] ?: ""
    val updateInstallLaunchFailed: String = values["updateInstallLaunchFailed"] ?: ""
    val updateErrorMissingAssets: String = values["updateErrorMissingAssets"] ?: ""
    val updateErrorUntrustedUrl: String = values["updateErrorUntrustedUrl"] ?: ""
    val updateErrorNetwork: String = values["updateErrorNetwork"] ?: ""
    val updateErrorChecksumMissing: String = values["updateErrorChecksumMissing"] ?: ""
    val updateErrorChecksumMismatch: String = values["updateErrorChecksumMismatch"] ?: ""
    val updateErrorFileTooLarge: String = values["updateErrorFileTooLarge"] ?: ""
    val updateErrorStorage: String = values["updateErrorStorage"] ?: ""
    val tplUpdateDownloadingPercent: String = values["tplUpdateDownloadingPercent"] ?: ""
    val tplUpdateVerifyingSubtitle: String = values["tplUpdateVerifyingSubtitle"] ?: ""
    val tplUpdateVerifiedSubtitle: String = values["tplUpdateVerifiedSubtitle"] ?: ""
    val cdDismissUpdate: String = values["cdDismissUpdate"] ?: ""
    val sectionAbout: String = values["sectionAbout"] ?: ""
    val labelGitHubRepo: String = values["labelGitHubRepo"] ?: ""
    val labelChangelog: String = values["labelChangelog"] ?: "What's new"
    val subtitleChangelog: String = values["subtitleChangelog"] ?: "Recent changes in this build"
    val changelogBody: String = values["changelogBody"] ?: "• Glass modes, profiles, encrypted backup import/export\n• Boot auto-connect, QS deep-link, better error mapping\n• Log search/export, connectivity test, i18n 106 locales\n• Widget/detail widget, notification pause/reconnect"
    val feedbackVpnPermissionDenied: String = values["feedbackVpnPermissionDenied"] ?: ""
    val feedbackVpnPermissionRequired: String = values["feedbackVpnPermissionRequired"] ?: ""
    val feedbackExportSerializeFailed: String = values["feedbackExportSerializeFailed"] ?: ""
    val feedbackSettingsExported: String = values["feedbackSettingsExported"] ?: ""
    val feedbackSettingsExportFailed: String = values["feedbackSettingsExportFailed"] ?: ""
    val feedbackImportFileTooLarge: String = values["feedbackImportFileTooLarge"] ?: ""
    val feedbackImportReadFailed: String = values["feedbackImportReadFailed"] ?: ""
    val feedbackImportFileEmpty: String = values["feedbackImportFileEmpty"] ?: ""
    val feedbackFilePickerUnavailable: String = values["feedbackFilePickerUnavailable"] ?: ""
    val feedbackSystemVpnUnavailable: String = values["feedbackSystemVpnUnavailable"] ?: ""
    val feedbackCacheCleared: String = values["feedbackCacheCleared"] ?: ""
    val feedbackCacheClearFailed: String = values["feedbackCacheClearFailed"] ?: ""
    val importEmpty: String = values["importEmpty"] ?: ""
    val importTooLarge: String = values["importTooLarge"] ?: ""
    val importInvalidJson: String = values["importInvalidJson"] ?: ""
    val importUnrecognizedFormat: String = values["importUnrecognizedFormat"] ?: ""
    val importEncryptedBackup: String = values["importEncryptedBackup"] ?: "Encrypted backup: enter password in encrypted import"
    val importInvalidSchema: String = values["importInvalidSchema"] ?: ""
    val importUnsupportedSchemaPrefix: String = values["importUnsupportedSchemaPrefix"] ?: ""
    val importInvalidDesyncModePrefix: String = values["importInvalidDesyncModePrefix"] ?: ""
    val importInvalidDnsPrefix: String = values["importInvalidDnsPrefix"] ?: ""
    val importInvalidSplitModePrefix: String = values["importInvalidSplitModePrefix"] ?: ""
    val importInvalidThemePrefix: String = values["importInvalidThemePrefix"] ?: ""
    val importInvalidLanguagePrefix: String = values["importInvalidLanguagePrefix"] ?: ""
    val importSuccess: String = values["importSuccess"] ?: ""
    val importSuccessReconnect: String = values["importSuccessReconnect"] ?: ""
    val notificationChannelName: String = values["notificationChannelName"] ?: ""
    val notificationChannelDesc: String = values["notificationChannelDesc"] ?: ""
    val notificationActionDisconnect: String = values["notificationActionDisconnect"] ?: ""
    val notificationActionReconnect: String = values["notificationActionReconnect"] ?: ""
    val notificationActionPause5m: String = values["notificationActionPause5m"] ?: "Pause 5m"
    val notificationTitleConnected: String = values["notificationTitleConnected"] ?: ""
    val notificationTitleConnecting: String = values["notificationTitleConnecting"] ?: ""
    val notificationSubtitleConnecting: String = values["notificationSubtitleConnecting"] ?: ""
    val notificationPermissionHint: String = values["notificationPermissionHint"] ?: ""
    val notificationSettingsAction: String = values["notificationSettingsAction"] ?: ""
    val errorBackgroundStartBlocked: String = values["errorBackgroundStartBlocked"] ?: ""
    val errorNativeEngineLoadFailed: String = values["errorNativeEngineLoadFailed"] ?: ""
    val errorVpnInterfaceFailed: String = values["errorVpnInterfaceFailed"] ?: ""
    val errorVpnAlwaysOnOtherApp: String = values["errorVpnAlwaysOnOtherApp"] ?: "Another app's always-on VPN is active. Turn it off to connect."
    val errorEngineStartFailed: String = values["errorEngineStartFailed"] ?: ""
    val errorEngineExitedImmediately: String = values["errorEngineExitedImmediately"] ?: ""
    val errorVpnBackgroundStart: String = values["errorVpnBackgroundStart"] ?: ""
    val errorVpnReconnect: String = values["errorVpnReconnect"] ?: ""
    val tileStarting: String = values["tileStarting"] ?: ""
    val tileOff: String = values["tileOff"] ?: ""
    val widgetStatusConnected: String = values["widgetStatusConnected"] ?: ""
    val widgetStatusConnecting: String = values["widgetStatusConnecting"] ?: ""
    val widgetStatusOff: String = values["widgetStatusOff"] ?: ""
    val widgetStatusError: String = values["widgetStatusError"] ?: ""
    val widgetActionConnect: String = values["widgetActionConnect"] ?: ""
    val widgetActionDisconnect: String = values["widgetActionDisconnect"] ?: ""

    val actionExport: String = values["actionExport"] ?: "Export"
    val logsFilterHint: String = values["logsFilterHint"] ?: "Filter logs"
    val logLevelAll: String = values["logLevelAll"] ?: "All"
    val logLevelError: String = values["logLevelError"] ?: "Error"
    val logLevelWarn: String = values["logLevelWarn"] ?: "Warn"
    val logLevelInfo: String = values["logLevelInfo"] ?: "Info"
    val tplFastestDns: String = values["tplFastestDns"] ?: "Fastest: {name} ({ms} ms)"
    val tplSpeedHistory: String = values["tplSpeedHistory"] ?: "1m {one}  •  5m {five}  •  15m {fifteen}"
    val tplUpdateOnGitHub: String = values["tplUpdateOnGitHub"] ?: "{tag} on GitHub"
    val tplUpdateAvailable: String = values["tplUpdateAvailable"] ?: "Update {tag} available"
    val tplDiagnosticsAllPassed: String = values["tplDiagnosticsAllPassed"] ?: "All {total} checks passed"
    val tplDiagnosticsPartialPassed: String = values["tplDiagnosticsPartialPassed"] ?: "{passed} of {total} passed"
    val tplDiagnosticsIssuesOne: String = values["tplDiagnosticsIssuesOne"] ?: "{count} issue detected - check DNS or network settings"
    val tplDiagnosticsIssuesMany: String = values["tplDiagnosticsIssuesMany"] ?: "{count} issues detected - check DNS or network settings"
    val tplDuplicateDomain: String = values["tplDuplicateDomain"] ?: "{domain} is already in the bypass list"
    val tplRemoveDomainCd: String = values["tplRemoveDomainCd"] ?: "Remove {domain}"
    val tplClearedAppsOne: String = values["tplClearedAppsOne"] ?: "Cleared {count} selected app"
    val tplClearedAppsMany: String = values["tplClearedAppsMany"] ?: "Cleared {count} selected apps"
    val tplDnsUpdated: String = values["tplDnsUpdated"] ?: "DNS updated to {addr}"
    val tplAddedBypassDomain: String = values["tplAddedBypassDomain"] ?: "Added {domain} to bypass list"
    val tplRemovedBypassDomain: String = values["tplRemovedBypassDomain"] ?: "Removed {domain}"
    val tplImportFailed: String = values["tplImportFailed"] ?: "Import failed: {reason}"
    val doctorEngineInit: String = values["doctorEngineInit"] ?: "Engine Init"
    val doctorDnsRing: String = values["doctorDnsRing"] ?: "DNS Ring"
    val doctorNativeLibrary: String = values["doctorNativeLibrary"] ?: "Native Library"
    val tplReportBypassDomains: String = values["tplReportBypassDomains"] ?: "{count} configured (redacted)"
    val tplReportSplitValue: String = values["tplReportSplitValue"] ?: "{mode} ({count} apps, redacted)"
    val tplReportProbes: String = values["tplReportProbes"] ?: "{label}: {badge} ({count} checks)"
    val friendlyDnsError: String = values["friendlyDnsError"] ?: "DNS error: check DNS/DoH settings"
    val friendlyVpnError: String = values["friendlyVpnError"] ?: "VPN interface error: try reconnect"
    val friendlyNetworkError: String = values["friendlyNetworkError"] ?: "Network unavailable: waiting for connection"
    val friendlyTimeoutError: String = values["friendlyTimeoutError"] ?: "Timeout: check network or DNS"
    val notificationConnectionsShort: String = values["notificationConnectionsShort"] ?: "conn"
    val tileProfileLabel: String = values["tileProfileLabel"] ?: "DPI Mobile profile"
    val tileProfileNone: String = values["tileProfileNone"] ?: "No profiles"
    val exportEncryptedSubject: String = values["exportEncryptedSubject"] ?: "DPI Mobile Encrypted Backup"
    val exportEncryptedTitle: String = values["exportEncryptedTitle"] ?: "Encrypted Backup"

    val isTurkish: Boolean
        get() = languageCode == "tr"

    private fun fillTemplate(template: String, vararg pairs: Pair<String, String>): String =
        pairs.fold(template) { acc, (key, value) -> acc.replace("{$key}", value) }

    fun fastestDns(name: String, ms: Long): String =
        fillTemplate(tplFastestDns, "name" to name, "ms" to ms.toString())

    fun speedHistoryValues(one: String, five: String, fifteen: String): String =
        fillTemplate(tplSpeedHistory, "one" to one, "five" to five, "fifteen" to fifteen)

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
        "MicroPacedSniLead" -> stageMicroPacedSni
        "TlsRecordFloodOob" -> stageRecordFloodOob
        "ReverseTlsHeaderSplit" -> stageTlsHeaderSplit
        "HybridMaxDesync" -> stageHybridMax
        else -> rawStageLabel
    }

    fun stageShort(stageNumber: Int, rawStageLabel: String): String {
        val resolvedKey = rawStageLabel.ifBlank { defaultStageKeyForNumber(stageNumber) }
        val display = stageLabel(resolvedKey)
        return if (display.isNotBlank()) "$stageWord $stageNumber \u00B7 $display" else "$stageWord $stageNumber"
    }

    private fun defaultStageKeyForNumber(stageNumber: Int): String = when (stageNumber) {
        1 -> "ComboMultiRecord"
        2 -> "OobSniDesync"
        3 -> "MultiRecordOob"
        4 -> "FineFragment"
        5 -> "DeepRecordStorm"
        6 -> "SlowSniSlice"
        7 -> "DirectPassthrough"
        8 -> "MicroPacedSniLead"
        9 -> "TlsRecordFloodOob"
        10 -> "ReverseTlsHeaderSplit"
        11 -> "HybridMaxDesync"
        else -> ""
    }

    fun autoProbeFormatElapsed(elapsedMs: Long): String {
        val safe = elapsedMs.coerceAtLeast(0L)
        if (safe < 1000L) return "$safe ms"
        val secs = String.format(Locale.US, "%.1f", safe / 1000.0)
        return if (languageCode == "tr") "$secs sn" else "${secs}s"
    }

    fun autoProbeSummary(reachableCount: Int, total: Int, elapsedMs: Long): String {
        val elapsed = autoProbeFormatElapsed(elapsedMs)
        return if (reachableCount == total && total > 0) {
            fillTemplate(tplAutoProbeSummaryAll, "total" to total.toString(), "elapsed" to elapsed)
        } else {
            fillTemplate(
                tplAutoProbeSummarySome,
                "reachable" to reachableCount.toString(),
                "total" to total.toString(),
                "elapsed" to elapsed,
            )
        }
    }

    fun autoProbeWinningSummary(stageNumber: Int, rawStageLabel: String?): String =
        "$autoProbeWinningStageLabel: ${stageShort(stageNumber, rawStageLabel.orEmpty())}"

    fun autoProbeHostStageBadge(stageNumber: Int?, rawStageLabel: String?): String =
        if (stageNumber != null && stageNumber in 1..11) {
            stageShort(stageNumber, rawStageLabel.orEmpty())
        } else {
            autoProbeStageUnresolved
        }

    fun reportAutoProbeHeader(ok: Boolean, reachableCount: Int, total: Int, elapsedMs: Long): String {
        val badge = if (ok) reportBadgePass else reportBadgeFail
        val elapsed = autoProbeFormatElapsed(elapsedMs)
        return fillTemplate(
            tplAutoProbeReportHeader,
            "header" to autoProbeReportSectionHeader,
            "badge" to badge,
            "reachable" to reachableCount.toString(),
            "total" to total.toString(),
            "elapsed" to elapsed,
        )
    }

    fun updateDownloadingPercent(percent: Int): String =
        fillTemplate(tplUpdateDownloadingPercent, "percent" to percent.toString())

    fun updateVerifyingSubtitle(versionTag: String): String =
        fillTemplate(tplUpdateVerifyingSubtitle, "version" to versionTag)

    fun updateVerifiedSubtitle(versionTag: String): String =
        fillTemplate(tplUpdateVerifiedSubtitle, "version" to versionTag)

    fun updateDownloadFailureReason(reason: UpdateDownloadFailureReason): String = when (reason) {
        UpdateDownloadFailureReason.MISSING_ASSETS -> updateErrorMissingAssets
        UpdateDownloadFailureReason.UNTRUSTED_URL -> updateErrorUntrustedUrl
        UpdateDownloadFailureReason.NETWORK_ERROR -> updateErrorNetwork
        UpdateDownloadFailureReason.CHECKSUM_MISSING -> updateErrorChecksumMissing
        UpdateDownloadFailureReason.CHECKSUM_MISMATCH -> updateErrorChecksumMismatch
        UpdateDownloadFailureReason.FILE_TOO_LARGE -> updateErrorFileTooLarge
        UpdateDownloadFailureReason.STORAGE_ERROR -> updateErrorStorage
    }

    fun tileStage(stageNumber: Int): String =
        "$stageWord ${stageNumber.coerceAtLeast(1)}"

    fun notificationConnectedSubtitle(stageNumber: Int, rxText: String, txText: String, activeConnections: Int = 0): String =
        buildString {
            append("$stageWord ${stageNumber.coerceAtLeast(1)}")
            if (activeConnections > 0) append(" \u00B7 $activeConnections $notificationConnectionsShort")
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
        fillTemplate(tplUpdateOnGitHub, "tag" to versionTag)

    fun updateAvailableWithTag(versionTag: String): String =
        "$updateAvailableTitle \u00B7 $versionTag"

    fun updateVersionAvailable(version: String): String {
        val tag = if (version.startsWith("v", ignoreCase = true)) version else "v$version"
        return fillTemplate(tplUpdateAvailable, "tag" to tag)
    }

    fun cdLiveThroughput(rateLabel: String): String = "$cdLiveThroughputPrefix $rateLabel"

    fun diagnosticsAllPassed(total: Int): String =
        fillTemplate(tplDiagnosticsAllPassed, "total" to total.toString())

    fun diagnosticsPartialPassed(passedCount: Int, total: Int): String =
        fillTemplate(tplDiagnosticsPartialPassed, "passed" to passedCount.toString(), "total" to total.toString())

    fun diagnosticsIssuesDetected(failedCount: Int): String =
        fillTemplate(
            if (failedCount == 1) tplDiagnosticsIssuesOne else tplDiagnosticsIssuesMany,
            "count" to failedCount.toString(),
        )

    fun errorDuplicateDomain(domain: String): String =
        fillTemplate(tplDuplicateDomain, "domain" to domain)

    fun cdRemoveDomain(domain: String): String =
        fillTemplate(tplRemoveDomainCd, "domain" to domain)

    fun clearedSelectedApps(count: Int): String =
        fillTemplate(
            if (count == 1) tplClearedAppsOne else tplClearedAppsMany,
            "count" to count.toString(),
        )

    fun dnsUpdatedTo(displayAddr: String): String =
        fillTemplate(tplDnsUpdated, "addr" to displayAddr)

    fun addedBypassDomain(domain: String): String =
        fillTemplate(tplAddedBypassDomain, "domain" to domain)

    fun removedBypassDomain(domain: String): String =
        fillTemplate(tplRemovedBypassDomain, "domain" to domain)

    fun importFailed(reason: String): String =
        fillTemplate(tplImportFailed, "reason" to reason)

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

    fun doctorCheckName(rawName: String): String = when (rawName) {
        "Engine Init" -> doctorEngineInit
        "DNS Ring" -> doctorDnsRing
        "Native Library" -> doctorNativeLibrary
        else -> rawName
    }

    fun reportTunnelPhase(phase: TunnelPhase): String = when (phase) {
        TunnelPhase.CONNECTED -> statusConnected
        TunnelPhase.CONNECTING -> statusConnecting
        TunnelPhase.DISCONNECTED -> statusNotConnected
        TunnelPhase.ERROR -> statusTunnelError
    }

    fun reportBypassDomainsValue(count: Int): String =
        fillTemplate(tplReportBypassDomains, "count" to count.toString())

    fun reportSplitTunnelMode(mode: SplitTunnelMode): String =
        if (languageCode == "en") mode.label else splitTunnelModeLabel(mode)

    fun reportSplitTunnelValue(mode: SplitTunnelMode, appCount: Int): String =
        fillTemplate(
            tplReportSplitValue,
            "mode" to reportSplitTunnelMode(mode),
            "count" to appCount.toString(),
        )

    fun reportProbesSummary(ok: Boolean, checkCount: Int): String {
        val badge = if (ok) reportBadgePass else reportBadgeFail
        return fillTemplate(
            tplReportProbes,
            "label" to reportProbesLabel,
            "badge" to badge,
            "count" to checkCount.toString(),
        )
    }

    fun friendlyError(raw: String?): String {
        val msg = raw?.trim().orEmpty()
        if (msg.isBlank()) return heroTunnelStoppedUnexpectedly
        val lower = msg.lowercase(Locale.ROOT)
        return when {
            "permission" in lower || "prepare" in lower -> feedbackVpnPermissionRequired
            "dns" in lower -> friendlyDnsError
            "tun" in lower || "vpn interface" in lower -> friendlyVpnError
            "network" in lower || "unreachable" in lower || "no route" in lower -> friendlyNetworkError
            "timeout" in lower -> friendlyTimeoutError
            else -> msg.take(120)
        }
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }
        private val cache = java.util.concurrent.ConcurrentHashMap<String, DpiMobileStrings>()

        private fun assetCode(language: AppLanguage, systemLocale: Locale): String = when {
            language == AppLanguage.SYSTEM -> {
                // Use the full language tag so zh-CN/zh-TW/pt-BR resolve to their own
                // assets instead of the bare "zh"/"pt" prefix (no file / wrong variant).
                val tag = systemLocale.toLanguageTag().lowercase(Locale.ROOT)
                when {
                    tag == "tr" || tag.startsWith("tr-") -> "tr"
                    tag == "en" || tag.startsWith("en-") -> "en"
                    else -> tag
                }
            }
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
                // Locale assets can lag behind newly added strings; fall back to English for missing keys.
                val merged = DpiMobileStrings(EnglishStrings.values + parsed.values)
                cache[normalized] = merged
                return merged
            }
            return null
        }

        fun resolve(
            language: AppLanguage,
            systemLocale: Locale = Locale.getDefault(),
            context: Context? = null,
        ): DpiMobileStrings {
            val code = assetCode(language, systemLocale)
            // English and Turkish are kept complete in code; locale assets only cover the other languages.
            if (code == "tr") return TurkishStrings
            if (code == "en") return EnglishStrings
            if (context != null) {
                loadFromAssets(context, code)?.let { return it }
            }
            return EnglishStrings
        }

        fun forLanguage(
            language: AppLanguage,
            systemLocale: Locale = Locale.getDefault(),
            context: Context? = null,
        ): DpiMobileStrings = resolve(language, systemLocale, context)
    }
}

object DpiMobileStringsSerializer : KSerializer<DpiMobileStrings> {
    override val descriptor: SerialDescriptor =
        buildClassSerialDescriptor("com.k1at3s.dpimobile.ui.i18n.DpiMobileStrings")

    override fun deserialize(decoder: Decoder): DpiMobileStrings {
        val jsonDecoder = decoder as? JsonDecoder
            ?: throw SerializationException("DpiMobileStrings requires a JSON decoder")
        val obj = jsonDecoder.decodeJsonElement().jsonObject
        return DpiMobileStrings(obj.mapValues { (_, element) -> element.jsonPrimitive.content })
    }

    override fun serialize(encoder: Encoder, value: DpiMobileStrings) {
        val jsonEncoder = encoder as? JsonEncoder
            ?: throw SerializationException("DpiMobileStrings requires a JSON encoder")
        jsonEncoder.encodeJsonElement(
            JsonObject(value.values.mapValues { (_, text) -> JsonPrimitive(text) }),
        )
    }
}

val EnglishStrings = DpiMobileStrings(
    mapOf(
        "languageCode" to "en",
        "tabTunnel" to "Tunnel",
        "tabApps" to "Apps",
        "tabSettings" to "Settings",
        "actionConnect" to "Connect",
        "actionDisconnect" to "Disconnect",
        "actionReconnect" to "Reconnect",
        "actionDone" to "Done",
        "actionDismiss" to "Dismiss",
        "actionUndo" to "Undo",
        "actionApply" to "Apply",
        "actionAdd" to "Add",
        "actionOpen" to "Open",
        "actionDownload" to "Download",
        "actionCopy" to "Copy",
        "actionCopied" to "Copied",
        "actionRerun" to "Re-run",
        "actionClearSearch" to "Clear Search",
        "valueEnabled" to "Enabled",
        "valueOff" to "Off",
        "valueAllowed" to "Allowed",
        "valueAllApps" to "All Apps",
        "customDohLabel" to "custom DoH",
        "statusConnected" to "Connected",
        "statusConnecting" to "Connecting",
        "statusConnectingEllipsis" to "Connecting...",
        "statusNotConnected" to "Not Connected",
        "statusDisconnected" to "Disconnected",
        "statusConnectionError" to "Connection Error",
        "statusTunnelError" to "Tunnel Error",
        "statusPassed" to "Passed",
        "statusFailed" to "Failed",
        "heroEstablishingTunnel" to "Establishing local tunnel...",
        "heroTunnelReady" to "Local anti-DPI tunnel ready",
        "heroTunnelStoppedUnexpectedly" to "Tunnel stopped unexpectedly",
        "reconnectSettingsChanged" to "Settings Changed",
        "reconnectToApply" to "Reconnect to apply",
        "reconnectToApplyPrefix" to "Reconnect to apply",
        "accessoryEstablishingTunnel" to "Establishing tunnel",
        "accessoryConnectionInterrupted" to "Connection interrupted",
        "accessoryTapToOpen" to "Tap to open tunnel",
        "cdReconnectTunnel" to "Reconnect tunnel",
        "cdDisconnectTunnel" to "Disconnect tunnel",
        "changeKeyMode" to "Mode",
        "changeKeyChunk" to "Chunk",
        "changeKeyDns" to "DNS",
        "changeKeyDoh" to "DoH",
        "changeKeyIpv4" to "IPv4",
        "changeKeyQuic" to "QUIC",
        "changeKeyBypass" to "Bypass",
        "changeKeyApps" to "Apps",
        "sectionConnection" to "Connection",
        "sectionProfile" to "Profile",
        "metricDownload" to "Download",
        "metricUpload" to "Upload",
        "metricUptime" to "Uptime",
        "metricActivity" to "Activity",
        "metricStrategy" to "Strategy",
        "metricMode" to "Mode",
        "metricDns" to "DNS",
        "metricQuicBlocked" to "QUIC Blocked",
        "metricQuicBlocking" to "QUIC Blocking",
        "metricDroppedPackets" to "Dropped Packets",
        "metricSplitTunnel" to "Split Tunnel",
        "cdLiveThroughputPrefix" to "Live throughput",
        "splitNoneProtected" to "0 apps (none protected)",
        "splitBypassedSuffix" to "Bypassed",
        "splitRoutedSuffix" to "Routed",
        "stageWord" to "Stage",
        "stageCombo" to "Combo",
        "stageOobSni" to "OOB SNI",
        "stageMultiOob" to "Multi + OOB",
        "stageFineFragment" to "Fine Fragment",
        "stageDeepStorm" to "Deep Storm",
        "stageSlowSni" to "Slow SNI",
        "stagePassthrough" to "Passthrough",
        "stageMicroPacedSni" to "Micro-Paced SNI",
        "stageRecordFloodOob" to "Record Flood + OOB",
        "stageTlsHeaderSplit" to "TLS Header Split",
        "stageHybridMax" to "Hybrid Max",
        "diagnosticsTitle" to "Diagnostics",
        "diagnosticsChecksHeader" to "Checks",
        "diagnosticsRunning" to "Verifying DNS, DoH, and TLS connectivity...",
        "diagnosticsEmptyReturned" to "No diagnostic checks were returned. Tap Re-run to try again.",
        "diagnosticsTapToRun" to "Tap Re-run to verify DNS, DoH, and TLS endpoints.",
        "diagnosticsShareSubject" to "DPI Mobile Diagnostics Report",
        "diagnosticsShareChooser" to "Share Diagnostics",
        "cdShareDiagnostics" to "Share diagnostics report",
        "logsTitle" to "Engine Logs",
        "logsEmptyTitle" to "No Engine Logs Yet",
        "logsEmptySubtitle" to "Connect the tunnel to record activity.",
        "logsClipboardLabel" to "DPI Mobile engine logs",
        "autoProbeSectionTitle" to "5s ISP Auto-Probe",
        "autoProbeActionRun" to "Run 5s Auto-Probe",
        "autoProbeActionRerun" to "Re-run Auto-Probe",
        "autoProbeRunningMessage" to "Probing stages 1-11 against your ISP (~5s)...",
        "autoProbeIdleMessage" to "Detect and cache the fastest working desync stage (1-11) for your current network.",
        "autoProbeEmptyMessage" to "No host results returned. Tap Re-run Auto-Probe to try again.",
        "autoProbeFooterHint" to "Runs a 5-second local multi-stage probe across representative hosts and caches the winning stage.",
        "autoProbeWinningStageLabel" to "Winning Stage",
        "autoProbeDirectBlockedTag" to "DPI blocked direct",
        "autoProbeStageUnresolved" to "No stage",
        "autoProbeReportSectionHeader" to "5s ISP Auto-Probe",
        "autoProbeReportWinningStageLabel" to "Winning Stage",
        "autoProbeReportNoStage" to "none",
        "logsCopyFull" to "Copy full logs",
        "logsCopyUnavailable" to "Full logs aren't available.",
        "tplAutoProbeSummaryAll" to "All {total} hosts reached ({elapsed})",
        "tplAutoProbeSummarySome" to "{reachable} of {total} hosts reached ({elapsed})",
        "tplAutoProbeReportHeader" to "{header}: {badge} ({reachable}/{total} hosts, {elapsed})",
        "reportHeader" to "DPI Mobile Android Diagnostics Report",
        "reportAppVersionLabel" to "App Version",
        "reportEngineLabel" to "Engine",
        "reportTunnelStateLabel" to "Tunnel State",
        "reportActiveStageLabel" to "Active Stage",
        "reportDesyncModeLabel" to "Desync Mode",
        "reportChunkParam" to "chunk",
        "reportIpv4OnlyLabel" to "IPv4-only",
        "reportStateEnabled" to "enabled",
        "reportStateDisabled" to "disabled",
        "reportYes" to "yes",
        "reportNo" to "no",
        "reportBypassDomainsLabel" to "Bypass Domains",
        "reportProbesLabel" to "Diagnostic Probes",
        "reportProbesNotRun" to "not run yet",
        "reportBadgePass" to "PASS",
        "reportBadgeFail" to "FAIL",
        "appsTitle" to "Apps",
        "splitModeBypassSelected" to "Bypass Selected",
        "splitModeOnlySelected" to "Only Selected",
        "appsBypassSelectedFooter" to "Selected apps connect directly without DPI bypass.",
        "appsOnlySelectedFooter" to "Only selected apps route through DPI Mobile.",
        "cdResetSelectedApps" to "Reset selected apps",
        "filterAll" to "All",
        "filterSelected" to "Selected",
        "filterSystem" to "System",
        "filterSelectVisible" to "Select visible",
        "filterDeselectVisible" to "Deselect visible",
        "badgeSystem" to "System",
        "appsLoading" to "Loading installed apps",
        "appsEmptySelectedTitle" to "No Apps Selected",
        "appsEmptySearchTitle" to "No Matching Apps",
        "appsEmptyAllTitle" to "No Apps Available",
        "appsEmptySelectedSubtitle" to "Switch to All and toggle any app to include it.",
        "appsEmptySearchSubtitle" to "Try another app name or package identifier.",
        "appsEmptyAllSubtitle" to "Enable System to inspect system packages.",
        "appsSearchPlaceholder" to "Search apps",
        "languageSearchPlaceholder" to "Search languages",
        "languageNoResults" to "No matching language",
        "languagePickerTitle" to "Language",
        "cdClearSearch" to "Clear search",
        "settingsTitle" to "Settings",
        "sectionDesyncEngine" to "Desync Engine",
        "desyncComboLabel" to "Combo",
        "desyncComboSummary" to "4-record TLS split + adaptive 7-stage auto-heal",
        "desyncTlsRecordLabel" to "TLS Record",
        "desyncTlsRecordSummary" to "Split ClientHello across two RFC TLS records",
        "desyncFragmentLabel" to "Fragment",
        "desyncFragmentSummary" to "Single outer TLS record sliced at SNI boundaries",
        "desyncSplitLabel" to "Split",
        "desyncSplitSummary" to "Initial chunk-byte TCP split on first flight",
        "labelChunkSize" to "Chunk Size",
        "cdDecreaseChunkSize" to "Decrease chunk size",
        "cdIncreaseChunkSize" to "Increase chunk size",
        "footerDesyncEngine" to "Splits initial TLS ClientHello packets to evade DPI inspection. Chunk size sets the first fragment length (1-64 bytes).",
        "sectionDnsPrivacy" to "DNS & Privacy",
        "placeholderCustomDns" to "Custom DNS (IP or https://...)",
        "errorInvalidDns" to "Enter a valid IPv4, IPv6, or https:// DoH URL",
        "labelDoh" to "DNS over HTTPS",
        "subtitleDohRequired" to "Required for HTTPS DoH URL",
        "subtitleDohDefault" to "Encrypt DNS queries with automatic failover",
        "labelBlockQuic" to "Block QUIC",
        "subtitleBlockQuic" to "Drop UDP/443 so apps fall back to TCP TLS",
        "labelIpv4Only" to "IPv4 Only",
        "subtitleIpv4Only" to "Skip AAAA lookups and IPv6 tunnel routes",
        "footerDnsPrivacy" to "Blocking QUIC forces HTTP/3 traffic onto TCP where DPI desync applies.",
        "sectionBypassDomains" to "Bypass Domains",
        "placeholderAddDomain" to "Add domain (e.g. example.com)",
        "errorInvalidDomain" to "Enter a valid domain (e.g. example.com or *.example.com)",
        "footerBypassDomains" to "Matching domains and subdomains connect directly without DPI desync. Local networks are bypassed automatically.",
        "sectionAppearance" to "Appearance",
        "themeSystem" to "System",
        "themeDark" to "Dark",
        "themeLight" to "Light",
        "labelGlassUi" to "Glass UI",
        "subtitleGlassUi" to "Enable frosted glass effects",
        "sectionLanguage" to "Language",
        "languageSystem" to "System",
        "languageEnglish" to "English",
        "languageTurkish" to "Türkçe",
        "sectionSystem" to "System",
        "labelClearCache" to "Clear Engine Cache",
        "subtitleClearCache" to "Reset learned TLS stages and DNS entries",
        "labelSystemVpn" to "System VPN Settings",
        "subtitleSystemVpn" to "Configure Always-on VPN & block-without-VPN in Android settings",
        "labelExportDiagnostics" to "Export Diagnostics",
        "subtitleExportDiagnostics" to "Share logs, config, and device info",
        "sectionBackupRestore" to "Backup & Restore",
        "sectionProfiles" to "Profiles",
        "labelSaveProfile" to "Save current as profile",
        "actionUpdateProfile" to "Update with current",
        "profileUpdated" to "Profile updated",
        "cdProfileActions" to "Profile actions",
        "labelWifiProfile" to "Wi-Fi auto-profile",
        "labelCellularProfile" to "Cellular auto-profile",
        "profileSaved" to "Profile saved",
        "sectionSessionHistory" to "Connection history",
        "historyEmpty" to "No sessions yet",
        "labelClearHistory" to "Clear history",
        "labelShowQr" to "Show QR code",
        "labelImportQr" to "Import profile from QR",
        "qrScanPrompt" to "Scan a DPI Mobile profile QR code",
        "qrTooLarge" to "Profile is too large for a QR code",
        "qrInvalid" to "This QR code is not a valid profile",
        "qrImported" to "Profile imported from QR",
        "cameraPermissionDenied" to "Camera permission is needed to scan",
        "qrHint" to "Scan this code on another device to import the profile.",
        "profileLimitReached" to "The profile list is full (12). Delete a profile first.",
        "sectionTrustedWifi" to "Trusted Wi-Fi",
        "footerTrustedWifi" to "While the tunnel is on, it pauses on these networks and starts again when you leave. To use it anyway, tap Connect.",
        "trustedWifiAddCurrent" to "Add current network",
        "trustedWifiLocationRationale" to "Android shares the Wi-Fi name only with apps that have location access. Choose \"Allow all the time\" so this also works in the background. The name stays on this device and your location is not read.",
        "trustedWifiAccessMissing" to "Location access is not set to \"Allow all the time\", so the tunnel will not pause. Tap to open settings.",
        "trustedWifiReadFailed" to "Could not read the Wi-Fi name. Check that Wi-Fi and location are turned on.",
        "statusTrustedWifiPaused" to "Paused on trusted Wi-Fi",
        "profileApplied" to "Profile applied",
        "profileNameHint" to "Profile name",
        "actionDelete" to "Delete",
        "labelExportSettings" to "Export Settings",
        "subtitleExportSettings" to "Save configuration as JSON",
        "labelImportSettings" to "Import Settings",
        "subtitleImportSettings" to "Restore configuration from JSON",
        "footerBackupRestore" to "Exports desync, DNS, bypass domains, split tunnel, theme, and language preferences.",
        "sectionUpdates" to "Updates",
        "updateAvailable" to "Update available",
        "updateAvailableTitle" to "Update Available",
        "subtitleOpenRelease" to "Open release on GitHub",
        "labelCheckForUpdates" to "Check for Updates",
        "updateUpToDate" to "Up to date",
        "updateCheckFailed" to "Unable to check for updates",
        "cdDismissUpdate" to "Dismiss update notice",
        "sectionAbout" to "About",
        "labelGitHubRepo" to "GitHub Repository",
        "feedbackVpnPermissionDenied" to "VPN permission was denied",
        "feedbackVpnPermissionRequired" to "VPN permission required",
        "feedbackExportSerializeFailed" to "Failed to serialize settings",
        "feedbackSettingsExported" to "Settings exported",
        "feedbackSettingsExportFailed" to "Failed to export settings",
        "feedbackImportFileTooLarge" to "Settings file too large (max 256 KB)",
        "feedbackImportReadFailed" to "Could not read settings file",
        "feedbackImportFileEmpty" to "Settings file is empty",
        "feedbackFilePickerUnavailable" to "File picker unavailable",
        "feedbackSystemVpnUnavailable" to "System VPN settings unavailable on this device",
        "feedbackCacheCleared" to "Adaptive cache cleared",
        "feedbackCacheClearFailed" to "Failed to clear adaptive cache",
        "importEmpty" to "Settings JSON is empty",
        "importTooLarge" to "Settings JSON exceeds maximum size",
        "importInvalidJson" to "Invalid settings JSON",
        "importUnrecognizedFormat" to "Unrecognized settings backup format",
        "importInvalidSchema" to "Invalid backup schema version",
        "importUnsupportedSchemaPrefix" to "Unsupported backup schema version",
        "importInvalidDesyncModePrefix" to "Unsupported desync mode",
        "importInvalidDnsPrefix" to "Invalid DNS address",
        "importInvalidSplitModePrefix" to "Unsupported split tunnel mode",
        "importInvalidThemePrefix" to "Unsupported theme preference",
        "importInvalidLanguagePrefix" to "Unsupported language preference",
        "importSuccess" to "Settings imported",
        "importSuccessReconnect" to "Settings imported \u00B7 reconnect to apply",
        "notificationChannelName" to "Tunnel Status",
        "notificationChannelDesc" to "Shows tunnel status while DPI Mobile is connected",
        "notificationActionDisconnect" to "Disconnect",
        "notificationActionReconnect" to "Reconnect",
        "notificationActionPause5m" to "Pause 5m",
        "notificationTitleConnected" to "DPI Mobile Connected",
        "notificationTitleConnecting" to "Connecting to DPI Mobile",
        "notificationSubtitleConnecting" to "Starting local tunnel",
        "notificationPermissionHint" to "Allow notifications to keep DPI Mobile visible while connected",
        "notificationSettingsAction" to "Settings",
        "errorBackgroundStartBlocked" to "Background start blocked by system",
        "errorNativeEngineLoadFailed" to "Failed to load native engine",
        "errorVpnInterfaceFailed" to "VPN permission revoked or interface could not be created",
        "errorVpnAlwaysOnOtherApp" to "Another app's always-on VPN is active. Turn it off to connect.",
        "errorEngineStartFailed" to "Engine failed to start",
        "errorEngineExitedImmediately" to "Engine exited immediately after start",
        "errorVpnBackgroundStart" to "Unable to start VPN service in background",
        "errorVpnReconnect" to "Unable to reconnect VPN service",
        "tileStarting" to "Starting",
        "tileOff" to "Off",
        "widgetStatusConnected" to "Protected",
        "widgetStatusConnecting" to "Connecting...",
        "widgetStatusOff" to "Off",
        "widgetStatusError" to "Needs attention",
        "widgetActionConnect" to "Connect",
        "widgetActionDisconnect" to "Disconnect",
        "actionExport" to "Export",
        "logsFilterHint" to "Filter logs",
        "logLevelAll" to "All",
        "logLevelError" to "Error",
        "logLevelWarn" to "Warn",
        "logLevelInfo" to "Info",
        "actionCancel" to "Cancel",
        "actionGotIt" to "Got it",
        "onboardingTitle" to "Welcome to DPI Mobile",
        "onboardingBody" to "Connect uses Android VPN permission. Allow notifications for status, and use Always-on VPN in System settings if you want automatic protection.",
        "labelOn" to "On",
        "labelOff" to "Off",
        "sectionDiagnostics" to "Diagnostics",
        "actionRunDiagnostics" to "Run connectivity test",
        "diagnosticsRunHint" to "Check DNS, DoH, and TLS connectivity",
        "glassModeOff" to "Off",
        "glassModeFrosted" to "Frosted",
        "glassModeSoft" to "Soft",
        "glassModeLiquid" to "Liquid",
        "labelConnectionMode" to "Connection Mode",
        "labelDesyncMode" to "Desync Mode",
        "labelSplitTunnel" to "Split Tunnel",
        "labelNone" to "None",
        "labelBiometricLock" to "Biometric lock",
        "subtitleBiometricLock" to "Require fingerprint/face when opening the app",
        "biometricPromptTitle" to "DPI Mobile lock",
        "biometricPromptSubtitle" to "Authenticate to open the app",
        "biometricFallback" to "Use screen lock PIN",
        "lockedMessage" to "App locked - authenticate",
        "labelSplitDomains" to "Split domains",
        "labelAutoConnectBoot" to "Auto-connect on boot",
        "subtitleAutoConnectBoot" to "Reconnect after device restart if VPN permission is granted",
        "labelExportEncrypted" to "Export encrypted backup",
        "subtitleExportEncrypted" to "Password-protected JSON backup",
        "labelBackupPassword" to "Backup password",
        "importEncryptedFailed" to "Encrypted import failed (wrong password or corrupt file)",
        "crashLogCleared" to "Crash log cleared",
        "errorNoNetworkWaiting" to "No network. Waiting for connection…",
        "actionTestDnsLatency" to "Test DNS latency",
        "subtitleTestDnsLatency" to "Find the fastest DNS for you",
        "labelSpeedHistory" to "Speed history (1/5/15 min)",
        "labelStageTimeline" to "Stage timeline",
        "labelClearCrashLog" to "Clear crash log",
        "subtitleClearCrashLog" to "Delete last crash report",
        "actionRename" to "Rename",
        "actionDuplicate" to "Copy",
        "labelRenameProfile" to "Rename profile",
        "profileActive" to "Active",
        "updateDownloading" to "Downloading update…",
        "updateDownloadFailed" to "Update download failed",
        "updateInstallPermission" to "Allow install from this app to update",
        "updateActionRetry" to "Retry",
        "updateActionInstall" to "Install",
        "updateActionAllowInstall" to "Allow install",
        "updateActionOpenReleases" to "Open Releases",
        "updateSubtitleDownloadVerifyApk" to "Download and verify APK",
        "updateSubtitleOpenReleasesManual" to "Download manually from GitHub",
        "updateVerifying" to "Verifying...",
        "updateReadyTitle" to "Update ready",
        "updatePermissionTitle" to "Install permission needed",
        "updatePermissionSubtitle" to "Allow DPI Mobile to install updates",
        "updateFailedTitle" to "Update failed",
        "updateInstallLaunchFailed" to "Could not open Android package installer",
        "updateErrorMissingAssets" to "Release files unavailable for in-app update",
        "updateErrorUntrustedUrl" to "Blocked untrusted download address",
        "updateErrorNetwork" to "Download interrupted - check connection",
        "updateErrorChecksumMissing" to "SHA-256 checksum missing for this APK",
        "updateErrorChecksumMismatch" to "SHA-256 verification failed",
        "updateErrorFileTooLarge" to "Update file exceeds size limit",
        "updateErrorStorage" to "Could not save update file",
        "tplUpdateDownloadingPercent" to "Downloading {percent}%",
        "tplUpdateVerifyingSubtitle" to "Checking SHA-256 · {version}",
        "tplUpdateVerifiedSubtitle" to "Verified · {version}",
        "labelChangelog" to "What's new",
        "subtitleChangelog" to "Recent changes in this build",
        "changelogBody" to "• Glass modes, profiles, encrypted backup import/export\n• Boot auto-connect, QS deep-link, better error mapping\n• Log search/export, connectivity test, i18n 106 locales\n• Widget/detail widget, notification pause/reconnect",
        "importEncryptedBackup" to "Encrypted backup: enter password in encrypted import",
        "tplFastestDns" to "Fastest: {name} ({ms} ms)",
        "tplSpeedHistory" to "1m {one}  •  5m {five}  •  15m {fifteen}",
        "tplUpdateOnGitHub" to "{tag} on GitHub",
        "tplUpdateAvailable" to "Update {tag} available",
        "tplDiagnosticsAllPassed" to "All {total} checks passed",
        "tplDiagnosticsPartialPassed" to "{passed} of {total} passed",
        "tplDiagnosticsIssuesOne" to "{count} issue detected - check DNS or network settings",
        "tplDiagnosticsIssuesMany" to "{count} issues detected - check DNS or network settings",
        "tplDuplicateDomain" to "{domain} is already in the bypass list",
        "tplRemoveDomainCd" to "Remove {domain}",
        "tplClearedAppsOne" to "Cleared {count} selected app",
        "tplClearedAppsMany" to "Cleared {count} selected apps",
        "tplDnsUpdated" to "DNS updated to {addr}",
        "tplAddedBypassDomain" to "Added {domain} to bypass list",
        "tplRemovedBypassDomain" to "Removed {domain}",
        "tplImportFailed" to "Import failed: {reason}",
        "doctorEngineInit" to "Engine Init",
        "doctorDnsRing" to "DNS Ring",
        "doctorNativeLibrary" to "Native Library",
        "tplReportBypassDomains" to "{count} configured (redacted)",
        "tplReportSplitValue" to "{mode} ({count} apps, redacted)",
        "tplReportProbes" to "{label}: {badge} ({count} checks)",
        "friendlyDnsError" to "DNS error: check DNS/DoH settings",
        "friendlyVpnError" to "VPN interface error: try reconnect",
        "friendlyNetworkError" to "Network unavailable: waiting for connection",
        "friendlyTimeoutError" to "Timeout: check network or DNS",
        "notificationConnectionsShort" to "conn",
        "tileProfileLabel" to "DPI Mobile profile",
        "tileProfileNone" to "No profiles",
        "exportEncryptedSubject" to "DPI Mobile Encrypted Backup",
        "exportEncryptedTitle" to "Encrypted Backup",
    ),
)

val TurkishStrings = DpiMobileStrings(
    mapOf(
        "languageCode" to "tr",
        "tabTunnel" to "Tünel",
        "tabApps" to "Uygulamalar",
        "tabSettings" to "Ayarlar",
        "actionConnect" to "Bağlan",
        "actionDisconnect" to "Bağlantıyı Kes",
        "actionReconnect" to "Yeniden Bağlan",
        "actionDone" to "Bitti",
        "actionDismiss" to "Kapat",
        "actionUndo" to "Geri Al",
        "actionApply" to "Uygula",
        "actionAdd" to "Ekle",
        "actionOpen" to "Aç",
        "actionDownload" to "İndir",
        "actionCopy" to "Kopyala",
        "actionCopied" to "Kopyalandı",
        "actionRerun" to "Tekrar Çalıştır",
        "actionClearSearch" to "Aramayı Temizle",
        "valueEnabled" to "Açık",
        "valueOff" to "Kapalı",
        "valueAllowed" to "İzin Verildi",
        "valueAllApps" to "Tüm Uygulamalar",
        "customDohLabel" to "özel DoH",
        "statusConnected" to "Bağlı",
        "statusConnecting" to "Bağlanıyor",
        "statusConnectingEllipsis" to "Bağlanıyor...",
        "statusNotConnected" to "Bağlı Değil",
        "statusDisconnected" to "Bağlantı Kesildi",
        "statusConnectionError" to "Bağlantı Hatası",
        "statusTunnelError" to "Tünel Hatası",
        "statusPassed" to "Geçti",
        "statusFailed" to "Başarısız",
        "heroEstablishingTunnel" to "Yerel tünel kuruluyor...",
        "heroTunnelReady" to "Yerel anti-DPI tüneli hazır",
        "heroTunnelStoppedUnexpectedly" to "Tünel beklenmedik şekilde durdu",
        "reconnectSettingsChanged" to "Ayarlar Değişti",
        "reconnectToApply" to "Uygulamak için yeniden bağlanın",
        "reconnectToApplyPrefix" to "Yeniden bağlanın",
        "accessoryEstablishingTunnel" to "Tünel kuruluyor",
        "accessoryConnectionInterrupted" to "Bağlantı kesildi",
        "accessoryTapToOpen" to "Tüneli açmak için dokunun",
        "cdReconnectTunnel" to "Tüneli yeniden bağla",
        "cdDisconnectTunnel" to "Tünel bağlantısını kes",
        "changeKeyMode" to "Mod",
        "changeKeyChunk" to "Parça",
        "changeKeyDns" to "DNS",
        "changeKeyDoh" to "DoH",
        "changeKeyIpv4" to "IPv4",
        "changeKeyQuic" to "QUIC",
        "changeKeyBypass" to "İstisna",
        "changeKeyApps" to "Uygulamalar",
        "sectionConnection" to "Bağlantı",
        "sectionProfile" to "Profil",
        "metricDownload" to "İndirme",
        "metricUpload" to "Yükleme",
        "metricUptime" to "Çalışma Süresi",
        "metricActivity" to "Etkinlik",
        "metricStrategy" to "Strateji",
        "metricMode" to "Mod",
        "metricDns" to "DNS",
        "metricQuicBlocked" to "Engellenen QUIC",
        "metricQuicBlocking" to "QUIC Engelleme",
        "metricDroppedPackets" to "Düşen Paketler",
        "metricSplitTunnel" to "Bölünmüş Tünel",
        "cdLiveThroughputPrefix" to "Anlık hız",
        "splitNoneProtected" to "0 uygulama (korumasız)",
        "splitBypassedSuffix" to "Hariç",
        "splitRoutedSuffix" to "Tünelde",
        "stageWord" to "Aşama",
        "stageCombo" to "Kombo",
        "stageOobSni" to "OOB SNI",
        "stageMultiOob" to "Çoklu + OOB",
        "stageFineFragment" to "İnce Parçalama",
        "stageDeepStorm" to "Derin Fırtına",
        "stageSlowSni" to "Yavaş SNI",
        "stagePassthrough" to "Doğrudan Geçiş",
        "stageMicroPacedSni" to "Mikro SNI",
        "stageRecordFloodOob" to "Kayıt Akışı + OOB",
        "stageTlsHeaderSplit" to "TLS Başlık Bölme",
        "stageHybridMax" to "Hibrit Maks",
        "diagnosticsTitle" to "Tanılama",
        "diagnosticsChecksHeader" to "Kontroller",
        "diagnosticsRunning" to "DNS, DoH ve TLS bağlantısı doğrulanıyor...",
        "diagnosticsEmptyReturned" to "Tanılama sonucu alınamadı. Yeniden denemek için Tekrar Çalıştır'a dokunun.",
        "diagnosticsTapToRun" to "DNS, DoH ve TLS uç noktalarını doğrulamak için Tekrar Çalıştır'a dokunun.",
        "diagnosticsShareSubject" to "DPI Mobile Tanılama Raporu",
        "diagnosticsShareChooser" to "Tanılamayı Paylaş",
        "cdShareDiagnostics" to "Tanılama raporunu paylaş",
        "logsTitle" to "Motor Günlükleri",
        "logsEmptyTitle" to "Henüz Motor Günlüğü Yok",
        "logsEmptySubtitle" to "Etkinliği kaydetmek için tüneli bağlayın.",
        "logsClipboardLabel" to "DPI Mobile motor günlükleri",
        "autoProbeSectionTitle" to "5sn İSS Otomatik Tarama",
        "autoProbeActionRun" to "5sn Otomatik Tarama",
        "autoProbeActionRerun" to "Taramayı Tekrarla",
        "autoProbeRunningMessage" to "İSS ağınız için 1-11 arası aşamalar taranıyor (~5sn)...",
        "autoProbeIdleMessage" to "Mevcut ağınız için en hızlı çalışan desync aşamasını (1-11) algılar ve önbelleğe kaydeder.",
        "autoProbeEmptyMessage" to "Sunucu sonucu alınamadı. Yeniden denemek için Taramayı Tekrarla'ya dokunun.",
        "autoProbeFooterHint" to "Örnek sunucularda 5 saniyelik yerel çok aşamalı tarama yapar ve kazanan aşamayı önbelleğe kaydeder.",
        "autoProbeWinningStageLabel" to "Kazanan Aşama",
        "autoProbeDirectBlockedTag" to "Doğrudan erişim DPI engelli",
        "autoProbeStageUnresolved" to "Aşama yok",
        "autoProbeReportSectionHeader" to "5sn İSS Otomatik Tarama",
        "autoProbeReportWinningStageLabel" to "Kazanan Aşama",
        "autoProbeReportNoStage" to "yok",
        "logsCopyFull" to "Tüm günlükleri kopyala",
        "logsCopyUnavailable" to "Tüm günlükler kullanılamıyor.",
        "tplAutoProbeSummaryAll" to "Tüm {total} sunucuya ulaşıldı ({elapsed})",
        "tplAutoProbeSummarySome" to "{total} sunucudan {reachable} tanesine ulaşıldı ({elapsed})",
        "tplAutoProbeReportHeader" to "{header}: {badge} ({reachable}/{total} sunucu, {elapsed})",
        "reportHeader" to "DPI Mobile Android Tanılama Raporu",
        "reportAppVersionLabel" to "Uygulama Sürümü",
        "reportEngineLabel" to "Motor",
        "reportTunnelStateLabel" to "Tünel Durumu",
        "reportActiveStageLabel" to "Etkin Aşama",
        "reportDesyncModeLabel" to "Desync Modu",
        "reportChunkParam" to "parça",
        "reportIpv4OnlyLabel" to "Yalnızca IPv4",
        "reportStateEnabled" to "etkin",
        "reportStateDisabled" to "devre dışı",
        "reportYes" to "evet",
        "reportNo" to "hayır",
        "reportBypassDomainsLabel" to "İstisna Alan Adları",
        "reportProbesLabel" to "Tanılama Testleri",
        "reportProbesNotRun" to "henüz çalıştırılmadı",
        "reportBadgePass" to "BAŞARILI",
        "reportBadgeFail" to "BAŞARISIZ",
        "appsTitle" to "Uygulamalar",
        "splitModeBypassSelected" to "Seçilileri Atla",
        "splitModeOnlySelected" to "Sadece Seçililer",
        "appsBypassSelectedFooter" to "Seçili uygulamalar DPI aşımı olmadan doğrudan bağlanır.",
        "appsOnlySelectedFooter" to "Yalnızca seçili uygulamalar DPI Mobile üzerinden yönlendirilir.",
        "cdResetSelectedApps" to "Seçili uygulamaları sıfırla",
        "filterAll" to "Tümü",
        "filterSelected" to "Seçili",
        "filterSystem" to "Sistem",
        "filterSelectVisible" to "Görünenleri seç",
        "filterDeselectVisible" to "Görünenleri kaldır",
        "badgeSystem" to "Sistem",
        "appsLoading" to "Yüklü uygulamalar yükleniyor",
        "appsEmptySelectedTitle" to "Seçili Uygulama Yok",
        "appsEmptySearchTitle" to "Eşleşen Uygulama Yok",
        "appsEmptyAllTitle" to "Uygulama Bulunamadı",
        "appsEmptySelectedSubtitle" to "Eklemek için Tümü sekmesine geçip bir uygulamayı seçin.",
        "appsEmptySearchSubtitle" to "Başka bir uygulama adı veya paket adı deneyin.",
        "appsEmptyAllSubtitle" to "Sistem paketlerini görmek için Sistem filtresini açın.",
        "appsSearchPlaceholder" to "Uygulama ara",
        "languageSearchPlaceholder" to "Dil ara",
        "languageNoResults" to "Eşleşen dil yok",
        "languagePickerTitle" to "Dil",
        "cdClearSearch" to "Aramayı temizle",
        "settingsTitle" to "Ayarlar",
        "sectionDesyncEngine" to "Desync Motoru",
        "desyncComboLabel" to "Kombo",
        "desyncComboSummary" to "4 kayıtlı TLS bölme + 7 aşamalı otomatik onarım",
        "desyncTlsRecordLabel" to "TLS Kaydı",
        "desyncTlsRecordSummary" to "ClientHello paketini iki RFC TLS kaydına böler",
        "desyncFragmentLabel" to "Parçalama",
        "desyncFragmentSummary" to "Tek dış TLS kaydını SNI sınırlarından dilimler",
        "desyncSplitLabel" to "Bölme",
        "desyncSplitSummary" to "İlk pakette bayt düzeyinde TCP bölme uygular",
        "labelChunkSize" to "Parça Boyutu",
        "cdDecreaseChunkSize" to "Parça boyutunu azalt",
        "cdIncreaseChunkSize" to "Parça boyutunu artır",
        "footerDesyncEngine" to "DPI denetimini aşmak için ilk TLS ClientHello paketlerini böler. Parça boyutu ilk dilim uzunluğunu belirler (1-64 bayt).",
        "sectionDnsPrivacy" to "DNS ve Gizlilik",
        "placeholderCustomDns" to "Özel DNS (IP veya https://...)",
        "errorInvalidDns" to "Geçerli bir IPv4, IPv6 veya https:// DoH adresi girin",
        "labelDoh" to "HTTPS Üzerinden DNS",
        "subtitleDohRequired" to "HTTPS DoH adresi için zorunlu",
        "subtitleDohDefault" to "DNS sorgularını otomatik yedeklemeyle şifreler",
        "labelBlockQuic" to "QUIC Engelle",
        "subtitleBlockQuic" to "Uygulamaların TCP TLS'e geçmesi için UDP/443 trafiğini keser",
        "labelIpv4Only" to "Yalnızca IPv4",
        "subtitleIpv4Only" to "AAAA sorgularını ve IPv6 tünel rotalarını atlar",
        "footerDnsPrivacy" to "QUIC engelleme, HTTP/3 trafiğini DPI desync uygulanan TCP'ye yönlendirir.",
        "sectionBypassDomains" to "İstisna Alan Adları",
        "placeholderAddDomain" to "Alan adı ekle (örn. example.com)",
        "errorInvalidDomain" to "Geçerli bir alan adı girin (örn. example.com veya *.example.com)",
        "footerBypassDomains" to "Eşleşen alan adları ve alt alan adları DPI desync olmadan doğrudan bağlanır. Yerel ağlar otomatik olarak hariç tutulur.",
        "sectionAppearance" to "Görünüm",
        "themeSystem" to "Sistem",
        "themeDark" to "Koyu",
        "themeLight" to "Açık",
        "labelGlassUi" to "Cam Arayüz",
        "subtitleGlassUi" to "Buzlu cam efektlerini etkinleştir",
        "sectionLanguage" to "Dil",
        "languageSystem" to "Sistem",
        "languageEnglish" to "English",
        "languageTurkish" to "Türkçe",
        "sectionSystem" to "Sistem",
        "labelClearCache" to "Motor Önbelleğini Temizle",
        "subtitleClearCache" to "Öğrenilen TLS aşamalarını ve DNS kayıtlarını sıfırlar",
        "labelSystemVpn" to "Sistem VPN Ayarları",
        "subtitleSystemVpn" to "Android ayarlarında Her Zaman Açık VPN'i yapılandırın",
        "labelExportDiagnostics" to "Tanılama Dışa Aktar",
        "subtitleExportDiagnostics" to "Günlükleri, yapılandırmayı ve cihaz bilgisini paylaş",
        "sectionBackupRestore" to "Yedekle ve Geri Yükle",
        "sectionProfiles" to "Profiller",
        "labelSaveProfile" to "Mevcut ayarları profil olarak kaydet",
        "actionUpdateProfile" to "Mevcut ayarlarla güncelle",
        "profileUpdated" to "Profil güncellendi",
        "cdProfileActions" to "Profil işlemleri",
        "labelWifiProfile" to "Wi-Fi otomatik profil",
        "labelCellularProfile" to "Mobil veri otomatik profil",
        "profileSaved" to "Profil kaydedildi",
        "sectionSessionHistory" to "Bağlantı geçmişi",
        "historyEmpty" to "Henüz bağlantı kaydı yok",
        "labelClearHistory" to "Geçmişi temizle",
        "labelShowQr" to "QR kodunu göster",
        "labelImportQr" to "QR ile profil içe aktar",
        "qrScanPrompt" to "DPI Mobile profil QR kodunu tarayın",
        "qrTooLarge" to "Profil QR kod için çok büyük",
        "qrInvalid" to "Bu QR kod geçerli bir profil değil",
        "qrImported" to "Profil QR koddan içe aktarıldı",
        "cameraPermissionDenied" to "QR taramak için kamera izni gerekli",
        "qrHint" to "Profili içe aktarmak için bu kodu diğer cihazda tarayın.",
        "profileLimitReached" to "Profil listesi dolu (12). Önce bir profil silin.",
        "sectionTrustedWifi" to "Güvenilir Wi-Fi",
        "footerTrustedWifi" to "Tünel açıkken bu ağlarda duraklar, ağdan çıkınca yeniden başlar. Yine de kullanmak için Bağlan'a dokunun.",
        "trustedWifiAddCurrent" to "Bağlı ağı ekle",
        "trustedWifiLocationRationale" to "Android, Wi-Fi adını yalnızca konum izni olan uygulamalarla paylaşır. Arka planda da çalışması için \"Her zaman izin ver\" seçeneğini seçin. Ağ adı bu cihazda kalır, konumunuz okunmaz.",
        "trustedWifiAccessMissing" to "Konum izni \"Her zaman izin ver\" değil, bu yüzden tünel duraklamaz. Ayarları açmak için dokunun.",
        "trustedWifiReadFailed" to "Wi-Fi adı okunamadı. Wi-Fi ve konumun açık olduğunu kontrol edin.",
        "statusTrustedWifiPaused" to "Güvenilir Wi-Fi'da duraklatıldı",
        "profileApplied" to "Profil uygulandı",
        "profileNameHint" to "Profil adı",
        "actionDelete" to "Sil",
        "labelExportSettings" to "Ayarları Dışa Aktar",
        "subtitleExportSettings" to "Yapılandırmayı JSON olarak kaydet",
        "labelImportSettings" to "Ayarları İçe Aktar",
        "subtitleImportSettings" to "Yapılandırmayı JSON dosyasından geri yükle",
        "footerBackupRestore" to "Desync, DNS, istisna alan adları, bölünmüş tünel, tema ve dil tercihlerini dışa aktarır.",
        "sectionUpdates" to "Güncellemeler",
        "updateAvailable" to "Güncelleme mevcut",
        "updateAvailableTitle" to "Güncelleme Mevcut",
        "subtitleOpenRelease" to "Sürümü GitHub'da aç",
        "labelCheckForUpdates" to "Güncellemeleri Denetle",
        "updateUpToDate" to "Güncel",
        "updateCheckFailed" to "Güncellemeler denetlenemedi",
        "cdDismissUpdate" to "Güncelleme bildirimini kapat",
        "sectionAbout" to "Hakkında",
        "labelGitHubRepo" to "GitHub Deposu",
        "feedbackVpnPermissionDenied" to "VPN izni reddedildi",
        "feedbackVpnPermissionRequired" to "VPN izni gerekli",
        "feedbackExportSerializeFailed" to "Ayarlar serileştirilemedi",
        "feedbackSettingsExported" to "Ayarlar dışa aktarıldı",
        "feedbackSettingsExportFailed" to "Ayarlar dışa aktarılamadı",
        "feedbackImportFileTooLarge" to "Ayar dosyası çok büyük (en fazla 256 KB)",
        "feedbackImportReadFailed" to "Ayar dosyası okunamadı",
        "feedbackImportFileEmpty" to "Ayar dosyası boş",
        "feedbackFilePickerUnavailable" to "Dosya seçici kullanılamıyor",
        "feedbackSystemVpnUnavailable" to "Bu cihazda sistem VPN ayarları kullanılamıyor",
        "feedbackCacheCleared" to "Uyarlamalı önbellek temizlendi",
        "feedbackCacheClearFailed" to "Uyarlamalı önbellek temizlenemedi",
        "importEmpty" to "Ayar JSON dosyası boş",
        "importTooLarge" to "Ayar JSON dosyası en büyük boyutu aşıyor",
        "importInvalidJson" to "Geçersiz ayar JSON dosyası",
        "importUnrecognizedFormat" to "Tanınmayan ayar yedeği biçimi",
        "importInvalidSchema" to "Geçersiz yedek şema sürümü",
        "importUnsupportedSchemaPrefix" to "Desteklenmeyen yedek şema sürümü",
        "importInvalidDesyncModePrefix" to "Desteklenmeyen desync modu",
        "importInvalidDnsPrefix" to "Geçersiz DNS adresi",
        "importInvalidSplitModePrefix" to "Desteklenmeyen bölünmüş tünel modu",
        "importInvalidThemePrefix" to "Desteklenmeyen tema tercihi",
        "importInvalidLanguagePrefix" to "Desteklenmeyen dil tercihi",
        "importSuccess" to "Ayarlar içe aktarıldı",
        "importSuccessReconnect" to "Ayarlar içe aktarıldı \u00B7 uygulamak için yeniden bağlanın",
        "notificationChannelName" to "Tünel Durumu",
        "notificationChannelDesc" to "DPI Mobile bağlıyken tünel durumunu gösterir",
        "notificationActionDisconnect" to "Bağlantıyı Kes",
        "notificationActionReconnect" to "Yeniden Bağlan",
        "notificationActionPause5m" to "5 dk duraklat",
        "notificationTitleConnected" to "DPI Mobile Bağlı",
        "notificationTitleConnecting" to "DPI Mobile Bağlanıyor",
        "notificationSubtitleConnecting" to "Yerel tünel başlatılıyor",
        "notificationPermissionHint" to "Bağlıyken DPI Mobile durumunu görmek için bildirimlere izin verin",
        "notificationSettingsAction" to "Ayarlar",
        "errorBackgroundStartBlocked" to "Arka plan başlatma sistem tarafından engellendi",
        "errorNativeEngineLoadFailed" to "Yerel motor yüklenemedi",
        "errorVpnInterfaceFailed" to "VPN izni iptal edildi veya arayüz oluşturulamadı",
        "errorVpnAlwaysOnOtherApp" to "Başka bir uygulamanın her zaman açık VPN'i etkin. Bağlanmak için kapatın.",
        "errorEngineStartFailed" to "Motor başlatılamadı",
        "errorEngineExitedImmediately" to "Motor başlatıldıktan hemen sonra kapandı",
        "errorVpnBackgroundStart" to "VPN servisi arka planda başlatılamadı",
        "errorVpnReconnect" to "VPN servisi yeniden bağlanamadı",
        "tileStarting" to "Başlatılıyor",
        "tileOff" to "Kapalı",
        "widgetStatusConnected" to "Korunuyor",
        "widgetStatusConnecting" to "Bağlanıyor...",
        "widgetStatusOff" to "Kapalı",
        "widgetStatusError" to "Dikkat gerekiyor",
        "widgetActionConnect" to "Bağlan",
        "widgetActionDisconnect" to "Kes",
        "actionCancel" to "İptal",
        "actionGotIt" to "Anladım",
        "onboardingTitle" to "DPI Mobile'a Hoş Geldiniz",
        "onboardingBody" to "Bağlantı, Android VPN iznini kullanır. Durum bildirimlerine izin verin; otomatik koruma için Sistem ayarlarında Her Zaman Açık VPN'i kullanın.",
        "labelOn" to "Açık",
        "labelOff" to "Kapalı",
        "sectionDiagnostics" to "Tanılama",
        "actionRunDiagnostics" to "Bağlantı testini çalıştır",
        "diagnosticsRunHint" to "DNS, DoH ve TLS bağlantısını kontrol et",
        "glassModeOff" to "Kapalı",
        "glassModeFrosted" to "Buzlu",
        "glassModeSoft" to "Yumuşak",
        "glassModeLiquid" to "Sıvı",
        "labelConnectionMode" to "Bağlantı Modu",
        "labelDesyncMode" to "Desync Modu",
        "labelSplitTunnel" to "Bölünmüş Tünel",
        "labelNone" to "Yok",
        "labelBiometricLock" to "Biyometrik kilit",
        "subtitleBiometricLock" to "Uygulamayı açarken parmak izi/yüz doğrulaması iste",
        "biometricPromptTitle" to "DPI Mobile kilidi",
        "biometricPromptSubtitle" to "Uygulamayı açmak için kimliğini doğrula",
        "biometricFallback" to "Kilit ekranı PIN'i",
        "lockedMessage" to "Uygulama kilitli - kimlik doğrula",
        "labelSplitDomains" to "Bölünmüş alan adları",
        "labelAutoConnectBoot" to "Açılışta otomatik bağlan",
        "subtitleAutoConnectBoot" to "VPN izni verildiyse cihaz yeniden başlatıldığında bağlan",
        "labelExportEncrypted" to "Şifreli yedek dışa aktar",
        "subtitleExportEncrypted" to "Parola korumalı JSON yedeği",
        "labelBackupPassword" to "Yedek parolası",
        "importEncryptedFailed" to "Şifreli içe aktarma başarısız (yanlış parola veya bozuk dosya)",
        "crashLogCleared" to "Çökme günlüğü temizlendi",
        "errorNoNetworkWaiting" to "Ağ yok. Bağlantı bekleniyor…",
        "actionTestDnsLatency" to "DNS gecikmesini test et",
        "subtitleTestDnsLatency" to "En hızlı DNS önerisini al",
        "labelSpeedHistory" to "Hız geçmişi (1/5/15 dk)",
        "labelStageTimeline" to "Aşama geçişleri",
        "labelClearCrashLog" to "Çökme günlüğünü temizle",
        "subtitleClearCrashLog" to "Son çökme raporunu sil",
        "actionRename" to "Yeniden Adlandır",
        "actionDuplicate" to "Kopyala",
        "labelRenameProfile" to "Profili yeniden adlandır",
        "profileActive" to "Etkin",
        "updateDownloading" to "Güncelleme indiriliyor…",
        "updateDownloadFailed" to "Güncelleme indirilemedi",
        "updateInstallPermission" to "Güncellemek için bu uygulamadan yüklemeye izin ver",
        "updateActionRetry" to "Tekrar Dene",
        "updateActionInstall" to "Yükle",
        "updateActionAllowInstall" to "İzin ver",
        "updateActionOpenReleases" to "Sürümleri Aç",
        "updateSubtitleDownloadVerifyApk" to "APK dosyasını indir ve doğrula",
        "updateSubtitleOpenReleasesManual" to "GitHub üzerinden manuel indir",
        "updateVerifying" to "Doğrulanıyor...",
        "updateReadyTitle" to "Güncelleme hazır",
        "updatePermissionTitle" to "Yükleme izni gerekli",
        "updatePermissionSubtitle" to "DPI Mobile uygulamasının güncelleme yüklemesine izin verin",
        "updateFailedTitle" to "Güncelleme başarısız",
        "updateInstallLaunchFailed" to "Android paket yükleyicisi açılamadı",
        "updateErrorMissingAssets" to "Uygulama içi güncelleme dosyaları bulunamadı",
        "updateErrorUntrustedUrl" to "Güvenilmeyen indirme adresi engellendi",
        "updateErrorNetwork" to "İndirme kesildi - bağlantıyı kontrol edin",
        "updateErrorChecksumMissing" to "Bu APK için SHA-256 doğrulama kodu eksik",
        "updateErrorChecksumMismatch" to "SHA-256 doğrulaması başarısız",
        "updateErrorFileTooLarge" to "Güncelleme dosyası boyut sınırını aşıyor",
        "updateErrorStorage" to "Güncelleme dosyası kaydedilemedi",
        "tplUpdateDownloadingPercent" to "İndiriliyor %{percent}",
        "tplUpdateVerifyingSubtitle" to "SHA-256 doğrulanıyor · {version}",
        "tplUpdateVerifiedSubtitle" to "Doğrulandı · {version}",
        "labelChangelog" to "Yenilikler",
        "subtitleChangelog" to "Bu sürümdeki son değişiklikler",
        "changelogBody" to "• Cam modları, profiller, şifreli yedek içe/dışa aktarma\n• Açılışta otomatik bağlanma, hızlı ayar kısayolu, daha iyi hata eşleme\n• Günlük arama/dışa aktarma, bağlantı testi, 106 dil\n• Widget/detay widget'ı, bildirim duraklatma/yeniden bağlanma",
        "importEncryptedBackup" to "Şifreli yedek: şifreli içe aktarmada parolayı gir",
        "actionExport" to "Dışa Aktar",
        "logsFilterHint" to "Günlükleri filtrele",
        "logLevelAll" to "Tümü",
        "logLevelError" to "Hata",
        "logLevelWarn" to "Uyarı",
        "logLevelInfo" to "Bilgi",
        "tplFastestDns" to "En hızlı: {name} ({ms} ms)",
        "tplSpeedHistory" to "1dk {one}  •  5dk {five}  •  15dk {fifteen}",
        "tplUpdateOnGitHub" to "GitHub'da {tag}",
        "tplUpdateAvailable" to "{tag} sürümü mevcut",
        "tplDiagnosticsAllPassed" to "{total} kontrolün tamamı geçti",
        "tplDiagnosticsPartialPassed" to "{total} kontrolden {passed} geçti",
        "tplDiagnosticsIssuesOne" to "{count} sorun algılandı - DNS veya ağ ayarlarını kontrol edin",
        "tplDiagnosticsIssuesMany" to "{count} sorun algılandı - DNS veya ağ ayarlarını kontrol edin",
        "tplDuplicateDomain" to "{domain} zaten istisna listesinde",
        "tplRemoveDomainCd" to "{domain} kaldır",
        "tplClearedAppsOne" to "{count} seçili uygulama temizlendi",
        "tplClearedAppsMany" to "{count} seçili uygulama temizlendi",
        "tplDnsUpdated" to "DNS güncellendi: {addr}",
        "tplAddedBypassDomain" to "{domain} istisna listesine eklendi",
        "tplRemovedBypassDomain" to "{domain} kaldırıldı",
        "tplImportFailed" to "İçe aktarma başarısız: {reason}",
        "doctorEngineInit" to "Motor Başlatma",
        "doctorDnsRing" to "DNS Halkası",
        "doctorNativeLibrary" to "Yerel Kütüphane",
        "tplReportBypassDomains" to "{count} yapılandırıldı (gizlendi)",
        "tplReportSplitValue" to "{mode} ({count} uygulama, gizlendi)",
        "tplReportProbes" to "{label}: {badge} ({count} kontrol)",
        "friendlyDnsError" to "DNS hatası: DNS/DoH ayarını kontrol et",
        "friendlyVpnError" to "VPN arayüzü hatası: yeniden bağlanmayı dene",
        "friendlyNetworkError" to "Ağ yok: bağlantı gelince tekrar dene",
        "friendlyTimeoutError" to "Zaman aşımı: ağı veya DNS'i kontrol et",
        "notificationConnectionsShort" to "bağlantı",
        "tileProfileLabel" to "DPI Mobile profili",
        "tileProfileNone" to "Profil yok",
        "exportEncryptedSubject" to "DPI Mobile Şifreli Yedeği",
        "exportEncryptedTitle" to "Şifreli Yedek",
    ),
)


val LocalDpiMobileStrings = staticCompositionLocalOf { EnglishStrings }

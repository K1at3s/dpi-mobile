package com.k1at3s.dpimobile.ui.screens

import com.k1at3s.dpimobile.util.PortraitCaptureActivity
import com.k1at3s.dpimobile.util.formatUptime
import com.k1at3s.dpimobile.util.formatBytes
import com.k1at3s.dpimobile.util.renderQrBitmap
import com.k1at3s.dpimobile.data.SettingsRepository
import com.k1at3s.dpimobile.data.SessionHistoryEntry
import com.journeyapps.barcodescanner.ScanOptions
import com.journeyapps.barcodescanner.ScanContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.Image
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.k1at3s.dpimobile.util.TrustedWifi
import com.k1at3s.dpimobile.util.XiaomiAutostart
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.k1at3s.dpimobile.BuildConfig
import com.k1at3s.dpimobile.data.AppLanguage
import com.k1at3s.dpimobile.data.ConnectionProfile
import com.k1at3s.dpimobile.data.GlassMode
import com.k1at3s.dpimobile.data.ThemePreference
import com.k1at3s.dpimobile.data.UpdateChecker
import com.k1at3s.dpimobile.data.DpiMobileSettings
import com.k1at3s.dpimobile.ui.DoctorUiState
import com.k1at3s.dpimobile.ui.ReleaseNotesState
import com.k1at3s.dpimobile.ui.UpdateDownloadState
import com.k1at3s.dpimobile.ui.DnsLatencyResult
import com.k1at3s.dpimobile.engine.DesyncMode
import com.k1at3s.dpimobile.ui.components.HairlineRule
import com.k1at3s.dpimobile.ui.components.InsetGroupedCard
import com.k1at3s.dpimobile.ui.components.InsetGroupedRow
import com.k1at3s.dpimobile.ui.components.LocalBottomChromePadding
import com.k1at3s.dpimobile.ui.components.LocalReduceMotion
import com.k1at3s.dpimobile.ui.components.LocalTopOverlayPadding
import com.k1at3s.dpimobile.ui.components.PrecisionSwitch
import com.k1at3s.dpimobile.ui.components.SectionFooter
import com.k1at3s.dpimobile.ui.components.SectionOverline
import com.k1at3s.dpimobile.ui.components.SegmentedControl
import com.k1at3s.dpimobile.ui.components.sculptedDarkCardBorder
import com.k1at3s.dpimobile.ui.i18n.LocalDpiMobileStrings
import com.k1at3s.dpimobile.ui.i18n.flagEmoji
import com.k1at3s.dpimobile.ui.theme.GeistSans
import com.k1at3s.dpimobile.ui.theme.DpiMobileTextStyles
import com.k1at3s.dpimobile.ui.theme.DpiMobileThemeTokens
import com.k1at3s.dpimobile.util.isValidBypassDomain
import com.k1at3s.dpimobile.util.isValidDnsInput
import com.k1at3s.dpimobile.util.sanitizeDomainInput
import java.util.Locale

private data class DnsPreset(
    val name: String,
    val address: String,
)

private val DNS_PRESETS = listOf(
    DnsPreset(name = "Cloudflare", address = "1.1.1.1"),
    DnsPreset(name = "Google", address = "8.8.8.8"),
    DnsPreset(name = "AdGuard", address = "94.140.14.140"),
    DnsPreset(name = "Quad9", address = "9.9.9.9"),
)

private const val GITHUB_REPO_URL = "https://github.com/K1at3s/dpi-mobile"
private const val GITHUB_REPO_LABEL = "github.com/K1at3s/dpi-mobile"

// ── Screen ──

@Composable
fun SettingsScreen(
    settings: DpiMobileSettings,
    engineVersion: String,
    onSetDesyncMode: (DesyncMode) -> Unit,
    onSetChunkSize: (Int) -> Unit,
    onSetDnsAddr: (String) -> Unit,
    onSetEnableDoh: (Boolean) -> Unit,
    onSetIpv4Only: (Boolean) -> Unit,
    onSetBlockQuic: (Boolean) -> Unit,
    onSetAutoConnectOnBoot: (Boolean) -> Unit = {},
    onSetBiometricLock: (Boolean) -> Unit = {},
    onAddBypassDomain: (String) -> Unit,
    onRemoveBypassDomain: (String) -> Unit,
    onSetTheme: (ThemePreference) -> Unit,
    onOpenAlwaysOnVpn: () -> Unit,
    onClearCache: () -> Unit,
    modifier: Modifier = Modifier,
    onSetLanguage: (AppLanguage) -> Unit = {},
    onSetGlassMode: (GlassMode) -> Unit = {},
    availableUpdate: UpdateBannerInfo? = null,
    isCheckingUpdate: Boolean = false,
    updateStatusMessage: String? = null,
    onCheckForUpdates: () -> Unit = {},
    updateDownloadState: UpdateDownloadState = UpdateDownloadState.Idle,
    onDownloadUpdate: () -> Unit = {},
    onCancelUpdateDownload: () -> Unit = {},
    onInstallReadyUpdate: () -> Unit = {},
    onExportSettings: () -> Unit = {},
    onImportSettings: () -> Unit = {},
    onExportDiagnostics: () -> Unit = {},
    onClearCrashLog: () -> Unit = {},
    onExportEncrypted: (String) -> Unit = {},
    connectionProfiles: List<ConnectionProfile> = emptyList(),
    onSaveProfile: (String) -> Unit = {},
    onApplyProfile: (String) -> Unit = {},
    onDeleteProfile: (String) -> Unit = {},
    onRenameProfile: (String, String) -> Unit = { _, _ -> },
    onDuplicateProfile: (String) -> Unit = {},
    onUpdateProfile: (String) -> Unit = {},
    onSetWifiProfile: (String?) -> Unit = {},
    onSetCellularProfile: (String?) -> Unit = {},
    releaseNotes: ReleaseNotesState = ReleaseNotesState.Loading,
    onLoadReleaseNotes: () -> Unit = {},
    sessionHistory: List<SessionHistoryEntry> = emptyList(),
    onClearSessionHistory: () -> Unit = {},
    onImportProfileQr: (String) -> Unit = {},
    trustedWifi: Set<String> = emptySet(),
    onAddCurrentWifi: () -> Unit = {},
    onRemoveTrustedWifi: (String) -> Unit = {},
    activeProfileId: String? = null,
    dnsLatencies: List<DnsLatencyResult> = emptyList(),
    isTestingDnsLatency: Boolean = false,
    onTestDnsLatency: () -> Unit = {},
    doctorState: DoctorUiState = DoctorUiState(),
    onRunDoctor: () -> Unit = {},
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE &&
        configuration.screenWidthDp >= 560
    val haptic = LocalHapticFeedback.current
    val bottomChromePadding = LocalBottomChromePadding.current
    val topOverlayPadding = LocalTopOverlayPadding.current
    val sectionGap = if (isLandscape) 20.dp else 24.dp

    fun openExternalUrl(url: String) {
        if (url.isBlank()) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url)),
            )
        }
    }

    fun openGitHubRepository() {
        openExternalUrl(GITHUB_REPO_URL)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(horizontal = if (isLandscape) 24.dp else 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = if (isLandscape) {
                Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
            } else {
                Modifier.fillMaxWidth()
            },
        ) {
            Spacer(Modifier.height(topOverlayPadding + if (isLandscape) 6.dp else 12.dp))
            SettingsHeader(isLandscape = isLandscape)
            Spacer(Modifier.height(if (isLandscape) 14.dp else 24.dp))

            DesyncSettingsSection(
                desyncMode = settings.desyncMode,
                chunkSize = settings.chunkSize,
                onSetDesyncMode = onSetDesyncMode,
                onSetChunkSize = onSetChunkSize,
            )
            Spacer(Modifier.height(sectionGap))

            DnsSettingsSection(
                dnsAddr = settings.dnsAddr,
                enableDoh = settings.enableDoh,
                blockQuic = settings.blockQuic,
                ipv4Only = settings.ipv4Only,
                onSetDnsAddr = onSetDnsAddr,
                onSetEnableDoh = onSetEnableDoh,
                onSetBlockQuic = onSetBlockQuic,
                onSetIpv4Only = onSetIpv4Only,
                dnsLatencies = dnsLatencies,
                isTestingDnsLatency = isTestingDnsLatency,
                onTestDnsLatency = onTestDnsLatency,
            )
            Spacer(Modifier.height(sectionGap))

            BypassDomainsSection(
                bypassDomains = settings.bypassDomains,
                onAddBypassDomain = onAddBypassDomain,
                onRemoveBypassDomain = onRemoveBypassDomain,
            )
            Spacer(Modifier.height(sectionGap))

            AppearanceSettingsSection(
                theme = settings.theme,
                glassMode = settings.glassMode,
                onSetTheme = onSetTheme,
                onSetGlassMode = onSetGlassMode,
            )
            Spacer(Modifier.height(sectionGap))

            LanguageSettingsSection(
                language = settings.language,
                onSetLanguage = onSetLanguage,
            )
            Spacer(Modifier.height(sectionGap))

            SystemSettingsSection(
                autoConnectOnBoot = settings.autoConnectOnBoot,
                biometricLock = settings.biometricLock,
                onSetAutoConnectOnBoot = onSetAutoConnectOnBoot,
                onSetBiometricLock = onSetBiometricLock,
                onClearCache = onClearCache,
                onOpenAlwaysOnVpn = onOpenAlwaysOnVpn,
                onExportDiagnostics = onExportDiagnostics,
                onClearCrashLog = onClearCrashLog,
            )
            Spacer(Modifier.height(sectionGap))

            BackupRestoreSection(
                onExportSettings = onExportSettings,
                onImportSettings = onImportSettings,
                onExportEncrypted = onExportEncrypted,
            )
            Spacer(Modifier.height(sectionGap))

            SessionHistorySection(
                entries = sessionHistory,
                onClear = onClearSessionHistory,
            )
            Spacer(Modifier.height(sectionGap))

            ProfilesSection(
                profiles = connectionProfiles,
                activeProfileId = activeProfileId,
                wifiProfileId = settings.wifiProfileId,
                cellularProfileId = settings.cellularProfileId,
                onSaveProfile = onSaveProfile,
                onApplyProfile = onApplyProfile,
                onDeleteProfile = onDeleteProfile,
                onRenameProfile = onRenameProfile,
                onDuplicateProfile = onDuplicateProfile,
                onUpdateProfile = onUpdateProfile,
                onSetWifiProfile = onSetWifiProfile,
                onSetCellularProfile = onSetCellularProfile,
                onImportProfileQr = onImportProfileQr,
            )
            Spacer(Modifier.height(sectionGap))

            TrustedWifiSection(
                trustedWifi = trustedWifi,
                onAddCurrent = onAddCurrentWifi,
                onRemove = onRemoveTrustedWifi,
            )
            Spacer(Modifier.height(sectionGap))

            if (BuildConfig.ENABLE_SELF_UPDATE) {
                UpdatesSettingsSection(
                    appVersion = engineVersion,
                    availableUpdate = availableUpdate,
                    isCheckingUpdate = isCheckingUpdate,
                    updateStatusMessage = updateStatusMessage,
                    onCheckForUpdates = onCheckForUpdates,
                    updateDownloadState = updateDownloadState,
                    onDownloadUpdate = onDownloadUpdate,
                    onCancelUpdateDownload = onCancelUpdateDownload,
                    onInstallUpdate = onInstallReadyUpdate,
                    onOpenReleaseUrl = ::openExternalUrl,
                )
                Spacer(Modifier.height(sectionGap))
            }

            DoctorSettingsSection(doctorState = doctorState, onRunDoctor = onRunDoctor)
            Spacer(Modifier.height(sectionGap))

            AboutSettingsSection(
                appVersion = engineVersion,
                releaseNotes = releaseNotes,
                onLoadReleaseNotes = onLoadReleaseNotes,
                onOpenRelease = { openExternalUrl(UpdateChecker.releasePageUrl(engineVersion)) },
                onOpenGitHub = ::openGitHubRepository,
            )
            Spacer(Modifier.height(if (isLandscape) 10.dp else 12.dp))

            VersionAttributionFooter(
                engineVersion = engineVersion,
                onOpenGitHub = ::openGitHubRepository,
            )
            Spacer(Modifier.height(bottomChromePadding + 8.dp))
        }
    }
}

@Composable
private fun SettingsHeader(isLandscape: Boolean) {
    val palette = DpiMobileThemeTokens.palette
    val strings = LocalDpiMobileStrings.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (isLandscape) 34.dp else 44.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = strings.settingsTitle,
            style = if (isLandscape) {
                DpiMobileTextStyles.pageTitle.copy(
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    letterSpacing = (-0.3).sp,
                )
            } else {
                DpiMobileTextStyles.pageTitle
            },
            color = palette.inkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ── Sections ──

@Composable
private fun DesyncSettingsSection(
    desyncMode: DesyncMode,
    chunkSize: Int,
    onSetDesyncMode: (DesyncMode) -> Unit,
    onSetChunkSize: (Int) -> Unit,
) {
    val strings = LocalDpiMobileStrings.current
    val haptic = LocalHapticFeedback.current

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionOverline(strings.sectionDesyncEngine)
        InsetGroupedCard(
            modifier = Modifier
                .fillMaxWidth()
                .sculptedDarkCardBorder(16.dp),
            radius = 16.dp,
        ) {
            DesyncMode.entries.forEachIndexed { idx, mode ->
                if (idx > 0) HairlineRule(startIndent = 16.dp)
                val isSelected = desyncMode == mode
                InsetGroupedRow(
                    title = strings.desyncModeLabel(mode),
                    subtitle = strings.desyncModeSummary(mode),
                    modifier = Modifier.semantics { selected = isSelected },
                    onClick = {
                        if (!isSelected) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSetDesyncMode(mode)
                        }
                    },
                    trailing = {
                        SelectionCheckmark(visible = isSelected)
                    },
                )
            }

            HairlineRule(startIndent = 16.dp)

            ChunkSizeRow(
                chunkSize = chunkSize,
                onDecrease = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSetChunkSize((chunkSize - 1).coerceAtLeast(1))
                },
                onIncrease = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSetChunkSize((chunkSize + 1).coerceAtMost(64))
                },
            )
        }
        SectionFooter(strings.footerDesyncEngine)
    }
}

private fun isSameDnsEndpoint(a: String, b: String): Boolean {
    val left = a.trim()
    val right = b.trim()
    if (left.startsWith("https://", ignoreCase = true) || right.startsWith("https://", ignoreCase = true)) {
        return left == right
    }
    return left.equals(right, ignoreCase = true)
}

@Composable
private fun DnsSettingsSection(
    dnsAddr: String,
    enableDoh: Boolean,
    blockQuic: Boolean,
    ipv4Only: Boolean,
    dnsLatencies: List<DnsLatencyResult> = emptyList(),
    isTestingDnsLatency: Boolean = false,
    onTestDnsLatency: () -> Unit = {},
    onSetDnsAddr: (String) -> Unit,
    onSetEnableDoh: (Boolean) -> Unit,
    onSetBlockQuic: (Boolean) -> Unit,
    onSetIpv4Only: (Boolean) -> Unit,
) {
    val strings = LocalDpiMobileStrings.current
    val palette = DpiMobileThemeTokens.palette
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current

    val isPresetDns = DNS_PRESETS.any { it.address.equals(dnsAddr, ignoreCase = true) }
    var customDnsInput by rememberSaveable(dnsAddr) {
        mutableStateOf(if (isPresetDns) "" else dnsAddr)
    }
    var showDnsError by remember(dnsAddr) { mutableStateOf(false) }

    val isActiveHttpsDns = dnsAddr.trim().startsWith("https://", ignoreCase = true)
    val effectiveEnableDoh = enableDoh || isActiveHttpsDns
    val dnsTrimmed = customDnsInput.trim()
    val isHttpsCandidate = dnsTrimmed.startsWith("https://", ignoreCase = true)
    val dnsDirty = dnsTrimmed.isNotEmpty() &&
        (!isSameDnsEndpoint(dnsTrimmed, dnsAddr) || (isHttpsCandidate && !enableDoh))
    val customDnsActive = !isPresetDns && !dnsDirty && isSameDnsEndpoint(dnsTrimmed, dnsAddr)

    fun submitDns() {
        val candidate = customDnsInput.trim()
        if (!isValidDnsInput(candidate)) {
            showDnsError = true
            return
        }
        showDnsError = false
        focusManager.clearFocus()
        val addrChanged = !isSameDnsEndpoint(candidate, dnsAddr)
        val shouldEnableDoh = candidate.startsWith("https://", ignoreCase = true) && !enableDoh
        if (addrChanged || shouldEnableDoh) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            if (addrChanged) {
                onSetDnsAddr(candidate)
            }
            if (shouldEnableDoh) {
                onSetEnableDoh(true)
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionOverline(strings.sectionDnsPrivacy)
        InsetGroupedCard(
            modifier = Modifier
                .fillMaxWidth()
                .sculptedDarkCardBorder(16.dp),
            radius = 16.dp,
        ) {
            DNS_PRESETS.forEachIndexed { idx, preset ->
                if (idx > 0) HairlineRule(startIndent = 16.dp)
                val isSelected = dnsAddr.equals(preset.address, ignoreCase = true)
                InsetGroupedRow(
                    title = preset.name,
                    subtitle = preset.address,
                    subtitleTextDirection = TextDirection.Ltr,
                    modifier = Modifier.semantics { selected = isSelected },
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        customDnsInput = ""
                        showDnsError = false
                        focusManager.clearFocus()
                        if (!isSelected) onSetDnsAddr(preset.address)
                    },
                    trailing = {
                        SelectionCheckmark(visible = isSelected)
                    },
                )
            }

            HairlineRule(startIndent = 16.dp)

            InsetGroupedRow(
                title = strings.actionTestDnsLatency,
                subtitle = when {
                    isTestingDnsLatency -> strings.diagnosticsRunning
                    dnsLatencies.isEmpty() -> strings.subtitleTestDnsLatency
                    else -> {
                        val reachable = dnsLatencies.filter { it.latencyMs != null }.sortedBy { it.latencyMs }
                        val best = reachable.firstOrNull()
                        if (best != null) {
                            val summary = reachable.take(4).joinToString(" · ") { "${it.name} ${it.latencyMs}ms" }
                            "${strings.fastestDns(best.name, best.latencyMs!!)}\n$summary"
                        } else {
                            strings.subtitleTestDnsLatency
                        }
                    }
                },
                onClick = {
                    if (!isTestingDnsLatency) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTestDnsLatency()
                    }
                },
                trailing = {
                    if (isTestingDnsLatency) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = palette.accent,
                        )
                    } else {
                        ChevronRightGlyph(tint = palette.inkMuted)
                    }
                },
            )

            HairlineRule(startIndent = 16.dp)

            BorderlessInputRow(
                value = customDnsInput,
                placeholder = strings.placeholderCustomDns,
                actionLabel = strings.actionApply,
                actionEnabled = dnsDirty,
                showCheckmark = customDnsActive,
                errorText = if (showDnsError) strings.errorInvalidDns else null,
                onValueChange = { next ->
                    customDnsInput = next
                    val trimmed = next.trim()
                    showDnsError = when {
                        trimmed.isEmpty() -> false
                        showDnsError && !isValidDnsInput(trimmed) -> true
                        else -> false
                    }
                },
                onSubmit = ::submitDns,
            )

            HairlineRule(startIndent = 16.dp)

            ToggleSettingRow(
                title = strings.labelDoh,
                subtitle = if (isActiveHttpsDns) {
                    strings.subtitleDohRequired
                } else {
                    strings.subtitleDohDefault
                },
                checked = effectiveEnableDoh,
                enabled = !isActiveHttpsDns,
                onCheckedChange = { next ->
                    if (!isActiveHttpsDns) {
                        onSetEnableDoh(next)
                    }
                },
            )

            HairlineRule(startIndent = 16.dp)

            ToggleSettingRow(
                title = strings.labelBlockQuic,
                subtitle = strings.subtitleBlockQuic,
                checked = blockQuic,
                onCheckedChange = onSetBlockQuic,
            )

            HairlineRule(startIndent = 16.dp)

            ToggleSettingRow(
                title = strings.labelIpv4Only,
                subtitle = strings.subtitleIpv4Only,
                checked = ipv4Only,
                onCheckedChange = onSetIpv4Only,
            )
        }
        SectionFooter(strings.footerDnsPrivacy)
    }
}

private sealed interface BypassErrorState {
    data object Invalid : BypassErrorState
    data class Duplicate(val domain: String) : BypassErrorState
}

@Composable
private fun BypassDomainsSection(
    bypassDomains: List<String>,
    onAddBypassDomain: (String) -> Unit,
    onRemoveBypassDomain: (String) -> Unit,
) {
    val strings = LocalDpiMobileStrings.current
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current

    var bypassInput by rememberSaveable { mutableStateOf("") }
    var bypassErrorState by remember { mutableStateOf<BypassErrorState?>(null) }

    val bypassError = when (val err = bypassErrorState) {
        BypassErrorState.Invalid -> strings.errorInvalidDomain
        is BypassErrorState.Duplicate -> strings.errorDuplicateDomain(err.domain)
        null -> null
    }

    fun submitBypass() {
        val cleaned = sanitizeDomainInput(bypassInput)
        if (!isValidBypassDomain(cleaned)) {
            bypassErrorState = BypassErrorState.Invalid
            return
        }
        if (cleaned in bypassDomains) {
            bypassErrorState = BypassErrorState.Duplicate(cleaned)
            return
        }
        bypassErrorState = null
        bypassInput = ""
        focusManager.clearFocus()
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onAddBypassDomain(cleaned)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionOverline(strings.sectionBypassDomains)
        InsetGroupedCard(
            modifier = Modifier
                .fillMaxWidth()
                .sculptedDarkCardBorder(16.dp),
            radius = 16.dp,
        ) {
            BorderlessInputRow(
                value = bypassInput,
                placeholder = strings.placeholderAddDomain,
                actionLabel = strings.actionAdd,
                actionEnabled = bypassInput.isNotBlank(),
                showCheckmark = false,
                errorText = bypassError,
                onValueChange = { next ->
                    bypassInput = next
                    if (bypassErrorState != null) bypassErrorState = null
                },
                onSubmit = ::submitBypass,
            )

            bypassDomains.forEach { domain ->
                HairlineRule(startIndent = 16.dp)
                InsetGroupedRow(
                    title = domain,
                    titleTextDirection = TextDirection.Ltr,
                    trailing = {
                        RemoveDomainButton(
                            domain = domain,
                            onRemove = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                focusManager.clearFocus()
                                onRemoveBypassDomain(domain)
                            },
                        )
                    },
                )
            }
        }
        SectionFooter(strings.footerBypassDomains)
    }
}

@Composable
private fun AppearanceSettingsSection(
    theme: ThemePreference,
    glassMode: GlassMode,
    onSetTheme: (ThemePreference) -> Unit,
    onSetGlassMode: (GlassMode) -> Unit,
) {
    val strings = LocalDpiMobileStrings.current
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionOverline(strings.sectionAppearance)
        SegmentedControl(
            options = ThemePreference.entries,
            selected = theme,
            labelFor = { strings.themeLabel(it) },
            onSelect = onSetTheme,
        )
        Spacer(Modifier.height(12.dp))
        Text(strings.labelGlassUi, style = DpiMobileTextStyles.rowTitle, color = DpiMobileThemeTokens.palette.inkPrimary)
        Spacer(Modifier.height(4.dp))
        Text(strings.subtitleGlassUi, style = DpiMobileTextStyles.caption, color = DpiMobileThemeTokens.palette.inkSecondary)
        Spacer(Modifier.height(8.dp))
        SegmentedControl(
            options = GlassMode.entries,
            selected = glassMode,
            labelFor = { strings.glassModeLabel(it) },
            onSelect = onSetGlassMode,
        )
    }
}

@Composable
private fun LanguageSettingsSection(
    language: AppLanguage,
    onSetLanguage: (AppLanguage) -> Unit,
) {
    val strings = LocalDpiMobileStrings.current
    val palette = DpiMobileThemeTokens.palette
    var showPicker by remember { mutableStateOf(false) }
    val currentLabel = strings.languageOptionLabel(language)

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionOverline(strings.sectionLanguage)
        InsetGroupedCard(modifier = Modifier.fillMaxWidth().sculptedDarkCardBorder(16.dp), radius = 16.dp) {
            InsetGroupedRow(
                title = strings.sectionLanguage,
                subtitle = currentLabel,
                onClick = { showPicker = true },
                leading = { LanguageFlagBadge(flag = language.flagEmoji()) },
                trailing = { ChevronRightGlyph(tint = palette.inkMuted) },
            )
        }
    }

    if (showPicker) {
        LanguagePickerSheet(
            selected = language,
            onSelect = {
                onSetLanguage(it)
                showPicker = false
            },
            onDismiss = { showPicker = false },
        )
    }
}

/**
 * App-owned language picker: a bottom sheet with search and country flags instead of the
 * platform dropdown.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguagePickerSheet(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalDpiMobileStrings.current
    val palette = DpiMobileThemeTokens.palette
    val haptic = LocalHapticFeedback.current
    var query by rememberSaveable { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val searchShape = remember { RoundedCornerShape(14.dp) }

    val options = remember(query, strings) {
        val needle = query.trim()
        if (needle.isEmpty()) {
            AppLanguage.supported
        } else {
            AppLanguage.supported.filter { lang ->
                strings.languageOptionLabel(lang).contains(needle, ignoreCase = true) ||
                    lang.code.contains(needle, ignoreCase = true)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (palette.isDark) {
            palette.surface.copy(alpha = 0.97f)
        } else {
            palette.canvas.copy(alpha = 0.98f)
        },
        contentColor = palette.inkPrimary,
        tonalElevation = 0.dp,
        dragHandle = { SheetGrabber() },
    ) {
        SyncModalSheetSystemBars(isDark = palette.isDark)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                .padding(horizontal = 20.dp),
        ) {
            Text(
                text = strings.languagePickerTitle,
                style = DpiMobileTextStyles.sheetTitle,
                color = palette.inkPrimary,
            )
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(searchShape)
                    .background(palette.surfaceRaised)
                    .border(width = 1.dp, color = palette.border, shape = searchShape)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = DpiMobileTextStyles.body.copy(color = palette.inkPrimary),
                    cursorBrush = SolidColor(palette.inkPrimary),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        Box {
                            if (query.isEmpty()) {
                                Text(
                                    text = strings.languageSearchPlaceholder,
                                    style = DpiMobileTextStyles.body,
                                    color = palette.inkMuted,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
                if (query.isNotEmpty()) {
                    Text(
                        text = "\u2715",
                        style = DpiMobileTextStyles.caption,
                        color = palette.inkMuted,
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { query = "" }
                            .padding(start = 10.dp, top = 6.dp, bottom = 6.dp, end = 2.dp),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (options.isEmpty()) {
                Text(
                    text = strings.languageNoResults,
                    style = DpiMobileTextStyles.caption,
                    color = palette.inkSecondary,
                    modifier = Modifier.padding(vertical = 28.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp),
                ) {
                    items(options, key = { it.code }) { option ->
                        LanguagePickerRow(
                            option = option,
                            label = strings.languageOptionLabel(option),
                            selected = option == selected,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(option)
                            },
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun LanguagePickerRow(
    option: AppLanguage,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) palette.inkPrimary.copy(alpha = 0.06f) else Color.Transparent,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LanguageFlagBadge(flag = option.flagEmoji())
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = DpiMobileTextStyles.rowTitle,
            color = palette.inkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Spacer(Modifier.width(10.dp))
            Text(
                text = "\u2713",
                style = DpiMobileTextStyles.rowTitle,
                color = palette.accent,
            )
        }
    }
}

@Composable
private fun LanguageFlagBadge(flag: String) {
    val palette = DpiMobileThemeTokens.palette
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(palette.surfaceRaised),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = flag,
            style = DpiMobileTextStyles.caption,
            softWrap = false,
        )
    }
}

@Composable
private fun SystemSettingsSection(
    autoConnectOnBoot: Boolean,
    biometricLock: Boolean,
    onSetAutoConnectOnBoot: (Boolean) -> Unit,
    onSetBiometricLock: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onOpenAlwaysOnVpn: () -> Unit,
    onExportDiagnostics: () -> Unit,
    onClearCrashLog: () -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val strings = LocalDpiMobileStrings.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val showAutostart = remember { XiaomiAutostart.isManaged(context) }

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionOverline(strings.sectionSystem)
        InsetGroupedCard(
            modifier = Modifier
                .fillMaxWidth()
                .sculptedDarkCardBorder(16.dp),
            radius = 16.dp,
        ) {
            InsetGroupedRow(
                title = strings.labelAutoConnectBoot,
                subtitle = strings.subtitleAutoConnectBoot,
                trailing = {
                    Switch(
                        checked = autoConnectOnBoot,
                        onCheckedChange = onSetAutoConnectOnBoot,
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = DpiMobileThemeTokens.palette.accent,
                            checkedThumbColor = Color.White,
                            uncheckedTrackColor = DpiMobileThemeTokens.palette.borderStrong,
                            uncheckedThumbColor = Color.White,
                        ),
                    )
                },
            )

            if (showAutostart) {
                HairlineRule(startIndent = 16.dp)

                InsetGroupedRow(
                    title = strings.labelAutostart,
                    subtitle = strings.subtitleAutostart,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        XiaomiAutostart.openSettings(context)
                    },
                    trailing = {
                        ChevronRightGlyph(tint = palette.inkMuted)
                    },
                )
            }

            HairlineRule(startIndent = 16.dp)

            InsetGroupedRow(
                title = strings.labelBiometricLock,
                subtitle = strings.subtitleBiometricLock,
                trailing = {
                    Switch(
                        checked = biometricLock,
                        onCheckedChange = onSetBiometricLock,
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = palette.accent,
                            checkedThumbColor = Color.White,
                            uncheckedTrackColor = palette.borderStrong,
                            uncheckedThumbColor = Color.White,
                        ),
                    )
                },
            )

            HairlineRule(startIndent = 16.dp)

            InsetGroupedRow(
                title = strings.labelClearCache,
                subtitle = strings.subtitleClearCache,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClearCache()
                },
            )

            HairlineRule(startIndent = 16.dp)

            InsetGroupedRow(
                title = strings.labelSystemVpn,
                subtitle = strings.subtitleSystemVpn,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenAlwaysOnVpn()
                },
                trailing = {
                    ChevronRightGlyph(tint = palette.inkMuted)
                },
            )

            HairlineRule(startIndent = 16.dp)

            InsetGroupedRow(
                title = strings.labelExportDiagnostics,
                subtitle = strings.subtitleExportDiagnostics,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onExportDiagnostics()
                },
            )

            HairlineRule(startIndent = 16.dp)

            InsetGroupedRow(
                title = strings.labelClearCrashLog,
                subtitle = strings.subtitleClearCrashLog,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClearCrashLog()
                },
            )
        }
    }
}

@Composable
private fun BackupRestoreSection(
    onExportSettings: () -> Unit,
    onImportSettings: () -> Unit,
    onExportEncrypted: (String) -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val strings = LocalDpiMobileStrings.current
    val haptic = LocalHapticFeedback.current
    var showPw by remember { mutableStateOf(false) }
    var pw by remember { mutableStateOf("") }

    if (showPw) {
        AlertDialog(
            onDismissRequest = { pw = ""; showPw = false },
            confirmButton = {
                TextButton(onClick = { if (pw.isNotBlank()) { onExportEncrypted(pw); pw = ""; showPw = false } }) { Text(strings.actionApply) }
            },
            dismissButton = { TextButton(onClick = { pw = ""; showPw = false }) { Text(strings.actionCancel) } },
            title = { Text(strings.labelExportEncrypted) },
            text = {
                OutlinedTextField(
                    value = pw,
                    onValueChange = { pw = it },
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

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionOverline(strings.sectionBackupRestore)
        InsetGroupedCard(
            modifier = Modifier
                .fillMaxWidth()
                .sculptedDarkCardBorder(16.dp),
            radius = 16.dp,
        ) {
            InsetGroupedRow(
                title = strings.labelExportSettings,
                subtitle = strings.subtitleExportSettings,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onExportSettings()
                },
                trailing = { ChevronRightGlyph(tint = palette.inkMuted) },
            )
            HairlineRule(startIndent = 16.dp)
            InsetGroupedRow(
                title = strings.labelImportSettings,
                subtitle = strings.subtitleImportSettings,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onImportSettings()
                },
                trailing = { ChevronRightGlyph(tint = palette.inkMuted) },
            )
            HairlineRule(startIndent = 16.dp)
            InsetGroupedRow(
                title = strings.labelExportEncrypted,
                subtitle = strings.subtitleExportEncrypted,
                onClick = { showPw = true },
                trailing = { ChevronRightGlyph(tint = palette.inkMuted) },
            )
        }
        SectionFooter(strings.footerBackupRestore)
    }
}

@Composable
private fun SessionHistorySection(
    entries: List<SessionHistoryEntry>,
    onClear: () -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val strings = LocalDpiMobileStrings.current
    val dateFormat = remember { java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT) }
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionOverline(strings.sectionSessionHistory)
        InsetGroupedCard(modifier = Modifier.fillMaxWidth().sculptedDarkCardBorder(16.dp), radius = 16.dp) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (entries.isEmpty()) {
                    Text(strings.historyEmpty, color = palette.inkSecondary)
                } else {
                    entries.take(10).forEach { entry ->
                        val durationSecs = ((entry.endedAtMs - entry.startedAtMs) / 1000L).coerceAtLeast(0L)
                        Column {
                            Text(dateFormat.format(java.util.Date(entry.startedAtMs)), color = palette.inkPrimary)
                            Text(
                                "${formatUptime(durationSecs)} · ↓ ${formatBytes(entry.bytesRx)} · ↑ ${formatBytes(entry.bytesTx)}",
                                color = palette.inkSecondary,
                            )
                        }
                    }
                    TextButton(onClick = onClear) { Text(strings.labelClearHistory) }
                }
            }
        }
    }
}

@Composable
private fun TrustedWifiSection(
    trustedWifi: Set<String>,
    onAddCurrent: () -> Unit,
    onRemove: (String) -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val strings = LocalDpiMobileStrings.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    var hasAccess by remember { mutableStateOf(TrustedWifi.hasBackgroundAccess(context)) }
    var showRationale by remember { mutableStateOf(false) }
    var accessDenied by remember { mutableStateOf(false) }

    // Access can change in system settings while the app is in the background.
    LifecycleResumeEffect(Unit) {
        hasAccess = TrustedWifi.hasBackgroundAccess(context)
        onPauseOrDispose { }
    }

    val backgroundLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasAccess = TrustedWifi.hasBackgroundAccess(context)
        accessDenied = !hasAccess
    }
    // Android only offers "Allow all the time" after access while in use was granted.
    val requestBackground = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !TrustedWifi.hasBackgroundAccess(context)) {
            backgroundLauncher.launch(android.Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }
    }
    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        hasAccess = TrustedWifi.hasBackgroundAccess(context)
        if (TrustedWifi.hasLocationAccess(context)) {
            onAddCurrent()
            requestBackground()
        } else {
            accessDenied = true
        }
    }

    if (showRationale) {
        AlertDialog(
            onDismissRequest = { showRationale = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRationale = false
                        locationLauncher.launch(
                            arrayOf(
                                android.Manifest.permission.ACCESS_FINE_LOCATION,
                                android.Manifest.permission.ACCESS_COARSE_LOCATION,
                            ),
                        )
                    },
                ) { Text(strings.actionGotIt) }
            },
            dismissButton = { TextButton(onClick = { showRationale = false }) { Text(strings.actionCancel) } },
            title = { Text(strings.sectionTrustedWifi) },
            text = { Text(strings.trustedWifiLocationRationale) },
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionOverline(strings.sectionTrustedWifi)
        InsetGroupedCard(modifier = Modifier.fillMaxWidth().sculptedDarkCardBorder(16.dp), radius = 16.dp) {
            InsetGroupedRow(
                title = strings.trustedWifiAddCurrent,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (hasAccess) onAddCurrent() else showRationale = true
                },
                trailing = { ChevronRightGlyph(tint = palette.inkMuted) },
            )
            if (!hasAccess && (accessDenied || trustedWifi.isNotEmpty())) {
                HairlineRule(startIndent = 16.dp)
                Text(
                    text = strings.trustedWifiAccessMissing,
                    style = DpiMobileTextStyles.body,
                    color = palette.warning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) {
                            runCatching {
                                context.startActivity(
                                    Intent(
                                        android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", context.packageName, null),
                                    ),
                                )
                            }
                        }
                        .padding(16.dp),
                )
            }
            trustedWifi.sorted().forEach { ssid ->
                HairlineRule(startIndent = 16.dp)
                InsetGroupedRow(
                    title = ssid,
                    trailing = {
                        RemoveDomainButton(
                            domain = ssid,
                            onRemove = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onRemove(ssid)
                            },
                        )
                    },
                )
            }
        }
        SectionFooter(strings.footerTrustedWifi)
    }
}

@Composable
private fun ProfilesSection(
    profiles: List<ConnectionProfile>,
    activeProfileId: String?,
    wifiProfileId: String?,
    cellularProfileId: String?,
    onSaveProfile: (String) -> Unit,
    onApplyProfile: (String) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onRenameProfile: (String, String) -> Unit,
    onDuplicateProfile: (String) -> Unit,
    onUpdateProfile: (String) -> Unit,
    onSetWifiProfile: (String?) -> Unit,
    onSetCellularProfile: (String?) -> Unit,
    onImportProfileQr: (String) -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val strings = LocalDpiMobileStrings.current
    val haptic = LocalHapticFeedback.current
    var name by remember { mutableStateOf("") }
    var renameId by remember { mutableStateOf<String?>(null) }
    var renameName by remember { mutableStateOf("") }
    var networkPickerTarget by remember { mutableStateOf<String?>(null) }
    var openMenuProfileId by remember { mutableStateOf<String?>(null) }
    var qrProfile by remember { mutableStateOf<ConnectionProfile?>(null) }
    var qrMessage by remember { mutableStateOf<String?>(null) }
    val scanLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
        result.contents?.let(onImportProfileQr)
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            scanLauncher.launch(
                ScanOptions()
                    .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                    .setPrompt(strings.qrScanPrompt)
                    .setBeepEnabled(false)
                    .setCaptureActivity(PortraitCaptureActivity::class.java),
            )
        } else {
            qrMessage = strings.cameraPermissionDenied
        }
    }
    if (renameId != null) {
        AlertDialog(
            onDismissRequest = { renameId = null },
            confirmButton = { TextButton(onClick = { renameId?.let { onRenameProfile(it, renameName) }; renameId = null }) { Text(strings.actionApply) } },
            dismissButton = { TextButton(onClick = { renameId = null }) { Text(strings.actionCancel) } },
            title = { Text(strings.labelRenameProfile) },
            text = { OutlinedTextField(value = renameName, onValueChange = { renameName = it.take(40) }, singleLine = true, label = { Text(strings.profileNameHint) }) }
        )
    }
    qrProfile?.let { profile ->
        val qrText = remember(profile.id) { SettingsRepository.encodeProfileForQr(profile) }
        val qrBitmap = remember(qrText) { qrText?.let { renderQrBitmap(it, 720).asImageBitmap() } }
        AlertDialog(
            onDismissRequest = { qrProfile = null },
            confirmButton = { TextButton(onClick = { qrProfile = null }) { Text(strings.actionDone) } },
            title = { Text(profile.name) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap,
                            contentDescription = profile.name,
                            modifier = Modifier.size(240.dp),
                        )
                        Text(strings.qrHint)
                    } else {
                        Text(strings.qrTooLarge)
                    }
                }
            },
        )
    }
    if (networkPickerTarget != null) {
        val isWifiPicker = networkPickerTarget == "wifi"
        val currentAssigned = if (isWifiPicker) wifiProfileId else cellularProfileId
        val onSelect: (String?) -> Unit = { chosen ->
            if (isWifiPicker) onSetWifiProfile(chosen) else onSetCellularProfile(chosen)
            networkPickerTarget = null
        }
        AlertDialog(
            onDismissRequest = { networkPickerTarget = null },
            confirmButton = { TextButton(onClick = { networkPickerTarget = null }) { Text(strings.actionCancel) } },
            title = { Text(if (isWifiPicker) strings.labelWifiProfile else strings.labelCellularProfile) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { onSelect(null) }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (currentAssigned == null) "• ${strings.labelNone}" else strings.labelNone)
                    }
                    profiles.forEach { p ->
                        TextButton(onClick = { onSelect(p.id) }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (currentAssigned == p.id) "• ${p.name}" else p.name)
                        }
                    }
                }
            },
        )
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionOverline(strings.sectionProfiles)
        InsetGroupedCard(modifier = Modifier.fillMaxWidth().sculptedDarkCardBorder(16.dp), radius = 16.dp) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it.take(40) }, label = { Text(strings.profileNameHint) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                TextButton(onClick = { val n = name.trim().ifEmpty { "Profile ${profiles.size + 1}" }; haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onSaveProfile(n); name = "" }) { Text(strings.labelSaveProfile) }
            }
            if (profiles.isNotEmpty()) HairlineRule(startIndent = 16.dp)
            TextButton(
                onClick = {
                    qrMessage = null
                    cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(strings.labelImportQr)
            }
            qrMessage?.let { message ->
                Text(text = message, color = palette.inkSecondary)
            }
            profiles.forEachIndexed { idx, p ->
                val isActive = p.id == activeProfileId
                val details = buildList {
                    add(p.settings.desyncMode.uppercase(Locale.ROOT))
                    if (p.settings.dnsAddr.isNotBlank()) add(p.settings.dnsAddr.take(24))
                    if (p.settings.splitPackages.isNotEmpty()) add("${p.settings.splitPackages.size} ${strings.tabApps.lowercase(Locale.ROOT)}")
                    val domainCount = p.settings.bypassDomains.size
                    if (domainCount > 0) add("$domainCount DNS")
                    if (p.id == wifiProfileId) add("Wi-Fi")
                    if (p.id == cellularProfileId) add("4G/5G")
                }.joinToString(" · ")
                InsetGroupedRow(
                    title = if (isActive) "${p.name} • ${strings.profileActive}" else p.name,
                    subtitle = details,
                    trailing = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            if (!isActive) {
                                TextButton(onClick = { onApplyProfile(p.id) }) {
                                    Text(strings.actionApply, maxLines = 1)
                                }
                            }
                            Box {
                                IconButton(
                                    onClick = { openMenuProfileId = p.id },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .semantics { contentDescription = strings.cdProfileActions },
                                ) {
                                    Text(
                                        text = "⋯",
                                        style = DpiMobileTextStyles.screenTitle,
                                        color = palette.inkSecondary,
                                    )
                                }
                                DropdownMenu(
                                    expanded = openMenuProfileId == p.id,
                                    onDismissRequest = { openMenuProfileId = null },
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(strings.actionUpdateProfile) },
                                        onClick = {
                                            openMenuProfileId = null
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onUpdateProfile(p.id)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(strings.labelShowQr) },
                                        onClick = {
                                            openMenuProfileId = null
                                            if (SettingsRepository.encodeProfileForQr(p) == null) {
                                                qrMessage = strings.qrTooLarge
                                            } else {
                                                qrProfile = p
                                            }
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(strings.actionRename) },
                                        onClick = {
                                            openMenuProfileId = null
                                            renameId = p.id
                                            renameName = p.name
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(strings.actionDuplicate) },
                                        onClick = {
                                            openMenuProfileId = null
                                            onDuplicateProfile(p.id)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(strings.actionDelete, color = palette.danger) },
                                        onClick = {
                                            openMenuProfileId = null
                                            onDeleteProfile(p.id)
                                        },
                                    )
                                }
                            }
                        }
                    },
                )
                if (idx != profiles.lastIndex) HairlineRule(startIndent = 16.dp)
            }
            if (profiles.isNotEmpty()) {
                HairlineRule(startIndent = 16.dp)
                val wifiName = profiles.firstOrNull { it.id == wifiProfileId }?.name ?: strings.labelNone
                val cellularName = profiles.firstOrNull { it.id == cellularProfileId }?.name ?: strings.labelNone
                InsetGroupedRow(
                    title = strings.labelWifiProfile,
                    onClick = { networkPickerTarget = "wifi" },
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = wifiName, style = DpiMobileTextStyles.body, color = palette.inkSecondary, maxLines = 1)
                            Text(text = "›", style = DpiMobileTextStyles.body, color = palette.inkMuted)
                        }
                    },
                )
                HairlineRule(startIndent = 16.dp)
                InsetGroupedRow(
                    title = strings.labelCellularProfile,
                    onClick = { networkPickerTarget = "cellular" },
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = cellularName, style = DpiMobileTextStyles.body, color = palette.inkSecondary, maxLines = 1)
                            Text(text = "›", style = DpiMobileTextStyles.body, color = palette.inkMuted)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun UpdatesSettingsSection(
    appVersion: String,
    availableUpdate: UpdateBannerInfo?,
    updateDownloadState: UpdateDownloadState,
    isCheckingUpdate: Boolean,
    updateStatusMessage: String?,
    onCheckForUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onCancelUpdateDownload: () -> Unit,
    onInstallUpdate: () -> Unit,
    onOpenReleaseUrl: (String) -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val strings = LocalDpiMobileStrings.current
    val haptic = LocalHapticFeedback.current
    val currentVersionTag = formatVersionTag(appVersion)

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionOverline(strings.sectionUpdates)
        InsetGroupedCard(
            modifier = Modifier
                .fillMaxWidth()
                .sculptedDarkCardBorder(16.dp),
            radius = 16.dp,
        ) {
            if (availableUpdate != null) {
                val latestTag = formatVersionTag(availableUpdate.latestVersion)
                when (updateDownloadState) {
                    UpdateDownloadState.Idle -> {
                        InsetGroupedRow(
                            title = strings.updateAvailableWithTag(latestTag),
                            subtitle = strings.updateSubtitleDownloadVerifyApk,
                            modifier = Modifier.heightIn(min = 52.dp),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDownloadUpdate()
                            },
                            leading = {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(palette.accent),
                                )
                            },
                            trailing = {
                                Text(
                                    text = strings.actionDownload,
                                    fontFamily = GeistSans,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = palette.accent,
                                    maxLines = 1,
                                )
                            },
                        )
                    }

                    is UpdateDownloadState.Downloading -> {
                        val percent = updateDownloadState.progressPercent
                        val title = if (percent != null) {
                            strings.updateDownloadingPercent(percent)
                        } else {
                            strings.updateDownloading
                        }
                        val subtitle = formatDownloadByteSubtitle(
                            versionTag = latestTag,
                            downloadedBytes = updateDownloadState.downloadedBytes,
                            totalBytes = updateDownloadState.totalBytes,
                        )
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(palette.accent),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        style = DpiMobileTextStyles.rowTitle.copy(fontFeatureSettings = "tnum"),
                                        color = palette.inkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = subtitle,
                                        style = DpiMobileTextStyles.caption.copy(fontFeatureSettings = "tnum"),
                                        color = palette.inkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .clickable(
                                            role = Role.Button,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onCancelUpdateDownload()
                                            },
                                        )
                                        .padding(horizontal = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = strings.actionCancel,
                                        fontFamily = GeistSans,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = palette.inkSecondary,
                                        maxLines = 1,
                                    )
                                }
                            }
                            UpdateProgressTrack(
                                progressFraction = updateDownloadState.progressFraction,
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = 12.dp),
                            )
                        }
                    }

                    is UpdateDownloadState.Verifying -> {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(palette.accent),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.updateVerifying,
                                        style = DpiMobileTextStyles.rowTitle,
                                        color = palette.inkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = strings.updateVerifyingSubtitle(latestTag),
                                        style = DpiMobileTextStyles.caption,
                                        color = palette.inkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .clickable(
                                            role = Role.Button,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onCancelUpdateDownload()
                                            },
                                        )
                                        .padding(horizontal = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = strings.actionCancel,
                                        fontFamily = GeistSans,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        color = palette.inkSecondary,
                                        maxLines = 1,
                                    )
                                }
                            }
                            UpdateProgressTrack(
                                progressFraction = null,
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = 12.dp),
                            )
                        }
                    }

                    is UpdateDownloadState.ReadyToInstall -> {
                        val awaitingPerm = updateDownloadState.awaitingInstallPermission
                        InsetGroupedRow(
                            title = if (awaitingPerm) strings.updatePermissionTitle else strings.updateReadyTitle,
                            subtitle = if (awaitingPerm) {
                                strings.updatePermissionSubtitle
                            } else {
                                strings.updateVerifiedSubtitle(latestTag)
                            },
                            modifier = Modifier.heightIn(min = 52.dp),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onInstallUpdate()
                            },
                            leading = {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (awaitingPerm) palette.warning else palette.signal),
                                )
                            },
                            trailing = {
                                Text(
                                    text = if (awaitingPerm) strings.updateActionAllowInstall else strings.updateActionInstall,
                                    fontFamily = GeistSans,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = palette.accent,
                                    maxLines = 1,
                                )
                            },
                        )
                    }

                    is UpdateDownloadState.Failed -> {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            InsetGroupedRow(
                                title = strings.updateFailedTitle,
                                subtitle = strings.updateDownloadFailureReason(updateDownloadState.reason),
                                modifier = Modifier.heightIn(min = 52.dp),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDownloadUpdate()
                                },
                                leading = {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(palette.danger),
                                    )
                                },
                                trailing = {
                                    Text(
                                        text = strings.updateActionRetry,
                                        fontFamily = GeistSans,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = palette.accent,
                                        maxLines = 1,
                                    )
                                },
                            )
                            HairlineRule(startIndent = 16.dp)
                            InsetGroupedRow(
                                title = strings.updateActionOpenReleases,
                                subtitle = strings.updateSubtitleOpenReleasesManual,
                                modifier = Modifier.heightIn(min = 50.dp),
                                onClick = { onOpenReleaseUrl(availableUpdate.releaseUrl) },
                                trailing = {
                                    ArrowUpRightGlyph(tint = palette.accent)
                                },
                            )
                        }
                    }
                }
            } else {
                val statusText = updateStatusMessage?.trim()?.takeIf { it.isNotEmpty() }
                val shortStatus = statusText?.takeIf { it.length <= 18 }
                val subtitleText = if (!isCheckingUpdate && shortStatus == null) statusText else null
                val trailingText = shortStatus ?: currentVersionTag

                InsetGroupedRow(
                    title = strings.labelCheckForUpdates,
                    subtitle = subtitleText,
                    modifier = Modifier.heightIn(min = 52.dp),
                    onClick = if (isCheckingUpdate) {
                        null
                    } else {
                        {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCheckForUpdates()
                        }
                    },
                    trailing = {
                        if (isCheckingUpdate) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 1.8.dp,
                                color = palette.inkSecondary,
                            )
                        } else {
                            Text(
                                text = trailingText,
                                style = DpiMobileTextStyles.monoMetric.copy(fontSize = 14.sp),
                                color = palette.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun DoctorSettingsSection(
    doctorState: DoctorUiState,
    onRunDoctor: () -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val strings = LocalDpiMobileStrings.current
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionOverline(strings.sectionDiagnostics)
        InsetGroupedCard(modifier = Modifier.fillMaxWidth().sculptedDarkCardBorder(16.dp), radius = 16.dp) {
            InsetGroupedRow(
                title = if (doctorState.running) strings.diagnosticsRunning else strings.actionRunDiagnostics,
                subtitle = doctorState.report?.let { r -> strings.reportProbesSummary(r.ok, r.checks.size) } ?: strings.diagnosticsRunHint,
                onClick = if (doctorState.running) null else onRunDoctor,
                trailing = { ChevronRightGlyph(tint = palette.inkMuted) },
            )
        }
    }
}

@Composable
private fun AboutSettingsSection(
    appVersion: String,
    releaseNotes: ReleaseNotesState,
    onLoadReleaseNotes: () -> Unit,
    onOpenRelease: () -> Unit,
    onOpenGitHub: () -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val strings = LocalDpiMobileStrings.current
    var showChangelog by remember { mutableStateOf(false) }
    if (showChangelog) {
        AlertDialog(
            onDismissRequest = { showChangelog = false },
            confirmButton = { TextButton(onClick = { showChangelog = false }) { Text(strings.actionDone) } },
            dismissButton = if (releaseNotes is ReleaseNotesState.Unavailable) {
                { TextButton(onClick = onLoadReleaseNotes) { Text(strings.updateActionRetry) } }
            } else {
                null
            },
            title = { Text("${strings.labelChangelog} · ${formatVersionTag(appVersion)}") },
            text = {
                when (releaseNotes) {
                    ReleaseNotesState.Loading -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = palette.accent, modifier = Modifier.size(28.dp))
                    }
                    ReleaseNotesState.Unavailable -> TextButton(onClick = onOpenRelease) {
                        Text(strings.subtitleOpenRelease)
                    }
                    is ReleaseNotesState.Ready -> Column(
                        modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        releaseNotes.notes.forLanguage(strings.languageCode).forEach { line ->
                            Text(
                                text = line.text,
                                fontWeight = if (line.isHeading) FontWeight.SemiBold else null,
                            )
                        }
                    }
                }
            },
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        SectionOverline(strings.sectionAbout)
        InsetGroupedCard(
            modifier = Modifier
                .fillMaxWidth()
                .sculptedDarkCardBorder(16.dp),
            radius = 16.dp,
        ) {
            InsetGroupedRow(
                title = strings.labelGitHubRepo,
                subtitle = GITHUB_REPO_LABEL,
                subtitleTextDirection = TextDirection.Ltr,
                modifier = Modifier.heightIn(min = 52.dp),
                onClick = onOpenGitHub,
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(text = strings.actionOpen, fontFamily = GeistSans, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = palette.accent, maxLines = 1)
                        ArrowUpRightGlyph(tint = palette.accent)
                    }
                },
            )
            HairlineRule(startIndent = 16.dp)
            InsetGroupedRow(
                title = strings.labelChangelog,
                subtitle = strings.subtitleChangelog,
                onClick = {
                    onLoadReleaseNotes()
                    showChangelog = true
                },
                trailing = { ChevronRightGlyph(tint = palette.inkMuted) },
            )
        }
    }
}

@Composable
private fun VersionAttributionFooter(
    engineVersion: String,
    onOpenGitHub: () -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val versionLabel = formatVersionTag(engineVersion)
    val footerInteraction = remember { MutableInteractionSource() }
    val footerPressed by footerInteraction.collectIsPressedAsState()
    val footerColor by animateColorAsState(
        targetValue = if (footerPressed) palette.accent else palette.inkMuted,
        animationSpec = tween(durationMillis = if (footerPressed) 60 else 160),
        label = "versionFooterColor",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clickable(
                interactionSource = footerInteraction,
                indication = null,
                role = Role.Button,
                onClick = onOpenGitHub,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "DPI Mobile $versionLabel · $GITHUB_REPO_LABEL",
            style = DpiMobileTextStyles.caption,
            color = footerColor,
            textAlign = TextAlign.Center,
        )
    }
}

// ── Rows & Inputs ──

@Composable
private fun ChunkSizeRow(
    chunkSize: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val strings = LocalDpiMobileStrings.current
    val reduceMotion = LocalReduceMotion.current
    val canDecrease = chunkSize > 1
    val canIncrease = chunkSize < 64
    val dividerColor = palette.border.copy(alpha = palette.border.alpha * 0.7f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(start = 16.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = strings.labelChunkSize,
            style = DpiMobileTextStyles.rowTitle,
            color = palette.inkPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        )

        // Capsule stepper: 34dp visual pill in surfaceRaised with 44dp hit targets
        Row(
            modifier = Modifier
                .drawBehind {
                    val pillHeight = 34.dp.toPx().coerceAtMost(size.height)
                    val top = (size.height - pillHeight) * 0.5f
                    val radius = pillHeight * 0.5f
                    drawRoundRect(
                        color = palette.surfaceRaised,
                        topLeft = Offset(0f, top),
                        size = Size(size.width, pillHeight),
                        cornerRadius = CornerRadius(radius, radius),
                    )
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepperIconButton(
                isIncrease = false,
                contentDescription = strings.cdDecreaseChunkSize,
                enabled = canDecrease,
                onClick = onDecrease,
            )

            Box(
                modifier = Modifier
                    .width(0.5.dp)
                    .height(16.dp)
                    .background(dividerColor),
            )

            Box(
                modifier = Modifier
                    .widthIn(min = 52.dp)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = chunkSize,
                    transitionSpec = {
                        if (reduceMotion) {
                            (fadeIn(tween(60)) togetherWith fadeOut(tween(60))).using(SizeTransform(clip = true))
                        } else {
                            val up = targetState > initialState
                            val enter = slideInVertically(
                                animationSpec = spring(
                                    stiffness = Spring.StiffnessMediumLow,
                                    dampingRatio = 0.85f,
                                ),
                            ) { h -> if (up) h / 2 else -h / 2 } + fadeIn(tween(140))
                            val exit = slideOutVertically(
                                animationSpec = tween(130),
                            ) { h -> if (up) -h / 2 else h / 2 } + fadeOut(tween(100))
                            (enter togetherWith exit).using(SizeTransform(clip = true))
                        }
                    },
                    label = "chunkSizeTabularSlide",
                ) { size ->
                    Text(
                        text = "$size B",
                        style = DpiMobileTextStyles.monoMetric.copy(fontWeight = FontWeight.Medium),
                        color = palette.inkPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(0.5.dp)
                    .height(16.dp)
                    .background(dividerColor),
            )

            StepperIconButton(
                isIncrease = true,
                contentDescription = strings.cdIncreaseChunkSize,
                enabled = canIncrease,
                onClick = onIncrease,
            )
        }
    }
}

@Composable
private fun StepperIconButton(
    isIncrease: Boolean,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val pressWash by animateColorAsState(
        targetValue = if (enabled && isPressed) {
            palette.inkPrimary.copy(alpha = 0.08f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(durationMillis = if (isPressed) 60 else 160),
        label = "stepperPressWash",
    )

    Box(
        modifier = Modifier
            .size(44.dp)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(pressWash)
                .alpha(if (enabled) 1f else 0.32f),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(12.dp)) {
                val stroke = 1.7.dp.toPx()
                val inset = stroke * 0.5f
                val cy = size.height * 0.5f
                val cx = size.width * 0.5f
                drawLine(
                    color = palette.inkPrimary,
                    start = Offset(inset, cy),
                    end = Offset(size.width - inset, cy),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
                if (isIncrease) {
                    drawLine(
                        color = palette.inkPrimary,
                        start = Offset(cx, inset),
                        end = Offset(cx, size.height - inset),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
private fun BorderlessInputRow(
    value: String,
    placeholder: String,
    actionLabel: String,
    actionEnabled: Boolean,
    showCheckmark: Boolean,
    errorText: String?,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val actionInteraction = remember { MutableInteractionSource() }
    val actionPressed by actionInteraction.collectIsPressedAsState()
    val actionColor by animateColorAsState(
        targetValue = when {
            !actionEnabled -> palette.inkMuted.copy(alpha = 0.45f)
            actionPressed -> palette.accent.copy(alpha = 0.65f)
            else -> palette.accent
        },
        animationSpec = tween(140),
        label = "inputActionColor",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 6.dp, top = 3.dp, bottom = 3.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 46.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { if (actionEnabled) onSubmit() },
                ),
                textStyle = DpiMobileTextStyles.rowTitle.copy(
                    color = palette.inkPrimary,
                    fontFeatureSettings = "tnum",
                    textDirection = TextDirection.Ltr,
                ),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 10.dp),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = DpiMobileTextStyles.rowTitle,
                                color = palette.inkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    }
                },
            )

            if (showCheckmark) {
                Box(
                    modifier = Modifier.padding(end = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    SelectionCheckmark(visible = true)
                }
            } else {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
                        .clickable(
                            enabled = actionEnabled,
                            interactionSource = actionInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = onSubmit,
                        )
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = actionLabel,
                        fontFamily = GeistSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = actionColor,
                        maxLines = 1,
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = errorText != null,
            enter = fadeIn(tween(150)) + expandVertically(),
            exit = fadeOut(tween(120)) + shrinkVertically(),
        ) {
            Text(
                text = errorText.orEmpty(),
                style = DpiMobileTextStyles.caption,
                color = palette.danger,
                modifier = Modifier.padding(end = 10.dp, bottom = 8.dp),
            )
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val pressWash by animateColorAsState(
        targetValue = if (enabled && isPressed) palette.inkPrimary.copy(alpha = 0.06f) else Color.Transparent,
        animationSpec = tween(durationMillis = if (isPressed) 60 else 180),
        label = "toggleRowPressWash",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .background(pressWash)
            .toggleable(
                value = checked,
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                role = Role.Switch,
                onValueChange = { next ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(next)
                },
            )
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = DpiMobileTextStyles.rowTitle,
                color = palette.inkPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = DpiMobileTextStyles.caption,
                color = palette.inkSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(12.dp))
        PrecisionSwitch(
            checked = checked,
            modifier = Modifier.alpha(if (enabled) 1f else 0.55f),
            onCheckedChange = null,
        )
    }
}

@Composable
private fun RemoveDomainButton(
    domain: String,
    onRemove: () -> Unit,
) {
    val palette = DpiMobileThemeTokens.palette
    val strings = LocalDpiMobileStrings.current
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val pressWash by animateColorAsState(
        targetValue = if (isPressed) palette.inkPrimary.copy(alpha = 0.08f) else Color.Transparent,
        animationSpec = tween(durationMillis = if (isPressed) 60 else 160),
        label = "removeDomainPressWash",
    )

    Box(
        modifier = Modifier
            .size(44.dp)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onRemove,
            )
            .semantics { contentDescription = strings.cdRemoveDomain(domain) },
        contentAlignment = Alignment.CenterEnd,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(pressWash),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(11.dp)) {
                val stroke = 1.7.dp.toPx()
                val inset = stroke * 0.5f
                drawLine(
                    color = palette.inkMuted,
                    start = Offset(inset, inset),
                    end = Offset(size.width - inset, size.height - inset),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = palette.inkMuted,
                    start = Offset(size.width - inset, inset),
                    end = Offset(inset, size.height - inset),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

// ── Glyphs ──

@Composable
private fun SelectionCheckmark(visible: Boolean) {
    val palette = DpiMobileThemeTokens.palette
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "checkmarkVisibility",
    )

    Box(
        modifier = Modifier.size(20.dp).clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        if (progress > 0.01f) {
            Canvas(
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer {
                        alpha = progress
                        val scale = 0.85f + 0.15f * progress
                        scaleX = scale
                        scaleY = scale
                    },
            ) {
                val stroke = Stroke(
                    width = 2.1.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                )
                val path = Path().apply {
                    moveTo(size.width * 0.14f, size.height * 0.54f)
                    lineTo(size.width * 0.40f, size.height * 0.80f)
                    lineTo(size.width * 0.88f, size.height * 0.24f)
                }
                drawPath(path = path, color = palette.accent, style = stroke)
            }
        }
    }
}

@Composable
private fun ChevronRightGlyph(tint: Color) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(
        modifier = Modifier
            .size(13.dp)
            .clearAndSetSemantics {}
            .graphicsLayer { if (isRtl) scaleX = -1f },
    ) {
        val stroke = Stroke(
            width = 1.75.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val path = Path().apply {
            moveTo(size.width * 0.34f, size.height * 0.16f)
            lineTo(size.width * 0.68f, size.height * 0.50f)
            lineTo(size.width * 0.34f, size.height * 0.84f)
        }
        drawPath(path = path, color = tint, style = stroke)
    }
}

@Composable
internal fun ArrowUpRightGlyph(tint: Color) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(
        modifier = Modifier
            .size(13.dp)
            .graphicsLayer { if (isRtl) scaleX = -1f },
    ) {
        val strokeWidth = 1.7.dp.toPx()
        val stroke = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.22f, size.height * 0.78f),
            end = Offset(size.width * 0.78f, size.height * 0.22f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        val head = Path().apply {
            moveTo(size.width * 0.32f, size.height * 0.22f)
            lineTo(size.width * 0.78f, size.height * 0.22f)
            lineTo(size.width * 0.78f, size.height * 0.68f)
        }
        drawPath(path = head, color = tint, style = stroke)
    }
}

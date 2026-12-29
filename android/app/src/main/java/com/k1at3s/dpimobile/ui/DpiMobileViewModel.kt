package com.k1at3s.dpimobile.ui

import android.app.Application
import android.app.LocaleManager
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import android.os.LocaleList
import android.os.SystemClock
import android.widget.Toast
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.k1at3s.dpimobile.BuildConfig
import com.k1at3s.dpimobile.data.AppLanguage
import com.k1at3s.dpimobile.data.ReleaseUpdateInfo
import com.k1at3s.dpimobile.data.SettingsImportException
import com.k1at3s.dpimobile.data.SettingsRepository
import com.k1at3s.dpimobile.data.SplitTunnelMode
import com.k1at3s.dpimobile.data.GlassMode
import com.k1at3s.dpimobile.data.ThemePreference
import com.k1at3s.dpimobile.data.ReleaseNotes
import com.k1at3s.dpimobile.data.UpdateChecker
import com.k1at3s.dpimobile.data.UpdateDownloadException
import com.k1at3s.dpimobile.data.UpdateDownloadFailureReason
import com.k1at3s.dpimobile.data.DpiMobileSettings
import com.k1at3s.dpimobile.engine.AutoProbeReport
import com.k1at3s.dpimobile.engine.DesyncMode
import com.k1at3s.dpimobile.engine.DoctorReport
import com.k1at3s.dpimobile.engine.NativeEngine
import com.k1at3s.dpimobile.ui.i18n.EnglishStrings
import com.k1at3s.dpimobile.ui.i18n.DpiMobileStrings
import com.k1at3s.dpimobile.ui.screens.isEffectiveDohTarget
import com.k1at3s.dpimobile.util.formatStageLabel
import com.k1at3s.dpimobile.util.formatUptime
import com.k1at3s.dpimobile.util.sanitizeDomainInput
import com.k1at3s.dpimobile.vpn.TunnelPhase
import com.k1at3s.dpimobile.util.TrustedWifi
import com.k1at3s.dpimobile.vpn.TunnelRuntimeSnapshot
import com.k1at3s.dpimobile.vpn.TunnelRuntimeState
import com.k1at3s.dpimobile.vpn.DpiMobileVpnService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URI
import java.util.Locale
import kotlin.math.roundToInt

sealed interface ReleaseNotesState {
    data object Loading : ReleaseNotesState
    data class Ready(val notes: ReleaseNotes) : ReleaseNotesState
    data object Unavailable : ReleaseNotesState
}

data class InstalledAppItem(
    val packageName: String,
    val label: String,
    val isSystem: Boolean,
    val icon: ImageBitmap?,
)

data class DoctorUiState(
    val running: Boolean = false,
    val report: DoctorReport? = null,
    val autoProbeRunning: Boolean = false,
    val autoProbeReport: AutoProbeReport? = null,
)

sealed interface UpdateStatus {
    data object UpToDate : UpdateStatus
    data class Available(val version: String) : UpdateStatus
    data object CheckFailed : UpdateStatus
}

sealed interface UpdateDownloadState {
    data object Idle : UpdateDownloadState

    data class Downloading(
        val version: String,
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : UpdateDownloadState {
        val progressFraction: Float?
            get() = if (totalBytes > 0L) {
                (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
            } else {
                null
            }

        val progressPercent: Int?
            get() = progressFraction?.let { (it * 100f).toInt().coerceIn(0, 100) }
    }

    data class Verifying(val version: String) : UpdateDownloadState

    data class ReadyToInstall(
        val version: String,
        val apkFile: File,
        val awaitingInstallPermission: Boolean = false,
    ) : UpdateDownloadState

    data class Failed(
        val version: String,
        val reason: UpdateDownloadFailureReason,
    ) : UpdateDownloadState
}

data class DpiMobileUiState(
    val throughputSamples: List<Long> = emptyList(),
    val downloadSamples: List<Long> = emptyList(),
    val uploadSamples: List<Long> = emptyList(),
    val currentRateBytesPerSec: Long = 0L,
    val currentDownRateBytesPerSec: Long = 0L,
    val currentUpRateBytesPerSec: Long = 0L,
    val availableUpdate: ReleaseUpdateInfo? = null,
    val isCheckingUpdate: Boolean = false,
    val updateStatus: UpdateStatus? = null,
    val updateStatusMessage: String? = null,
    val appVersion: String = BuildConfig.VERSION_NAME,
)

private const val MAX_THROUGHPUT_SAMPLES = 24
private const val MIN_RATE_SAMPLE_DELTA_MS = 250L
private const val UPDATE_CHECK_COOLDOWN_MS = 1L * 60L * 60L * 1000L

fun appendThroughputSample(
    samples: List<Long>,
    rateBytesPerSec: Long,
    maxSamples: Int = MAX_THROUGHPUT_SAMPLES,
): List<Long> {
    val safeRate = rateBytesPerSec.coerceAtLeast(0L)
    val limit = maxSamples.coerceAtLeast(1)
    if (samples.size < limit) return samples + safeRate
    return samples.subList(samples.size - limit + 1, samples.size) + safeRate
}

private val HTTP_URL_REGEX = Regex("""https?://[^\s),"'<>]+""", RegexOption.IGNORE_CASE)
private val ALREADY_REDACTED_HTTP_URL_REGEX = Regex(
    """^https?://[^/?#@\s]+/(?:\[redacted]|<redacted>)$""",
    RegexOption.IGNORE_CASE,
)
private val PRIVATE_172_IPV4_REGEX = Regex("""^172\.(1[6-9]|2\d|3[0-1])\.""")
private val CGNAT_IPV4_REGEX = Regex("""^100\.(6[4-9]|[7-9]\d|1[01]\d|12[0-7])\.""")
private val PRIVATE_IPV6_ULA_REGEX = Regex("""^f[cd][0-9a-f]{2}:""")
private val PRIVATE_IPV6_LINK_LOCAL_REGEX = Regex("""^fe[89ab][0-9a-f]:""")

private fun redactHttpUrl(url: String): String {
    if (ALREADY_REDACTED_HTTP_URL_REGEX.matches(url)) {
        return url
    }
    val scheme = if (url.startsWith("http://", ignoreCase = true)) "http" else "https"
    val parsed = runCatching { URI(url) }.getOrNull()
    val host = parsed?.host?.takeIf { it.isNotBlank() }
    val portSuffix = parsed?.port?.takeIf { it in 1..65535 }?.let { ":$it" }.orEmpty()
    return if (host != null) "$scheme://$host$portSuffix/<redacted>" else "$scheme://<redacted>"
}

internal fun redactUrlsForReport(text: String): String {
    if (!text.contains("https://", ignoreCase = true) && !text.contains("http://", ignoreCase = true)) {
        return text
    }
    return HTTP_URL_REGEX.replace(text) { match ->
        val raw = match.value
        val afterIdx = match.range.last + 1
        val schemeEnd = raw.indexOf("://") + 3
        if (
            schemeEnd >= 3 &&
            raw.endsWith("/") &&
            !raw.contains('@') &&
            raw.indexOf('/', startIndex = schemeEnd) == raw.lastIndex &&
            text.regionMatches(afterIdx, "<redacted>", 0, "<redacted>".length, ignoreCase = true)
        ) {
            return@replace raw
        }
        var trimmed = raw.trimEnd('.', ':', ';')
        while (
            (trimmed.endsWith(']') && trimmed.count { it == ']' } > trimmed.count { it == '[' }) ||
            (trimmed.endsWith('}') && trimmed.count { it == '}' } > trimmed.count { it == '{' })
        ) {
            trimmed = trimmed.dropLast(1).trimEnd('.', ':', ';')
        }
        val trailing = raw.substring(trimmed.length)
        redactHttpUrl(trimmed) + trailing
    }
}

private fun redactDnsForReport(rawDns: String): String {
    val trimmed = rawDns.trim().ifEmpty { "1.1.1.1" }
    val lower = trimmed.lowercase(Locale.ROOT)
    if (lower.startsWith("https://") || lower.startsWith("http://")) {
        return redactHttpUrl(trimmed)
    }
    val hostCandidate = if (lower.startsWith("[")) {
        val closing = lower.indexOf(']')
        if (closing > 1) lower.substring(1, closing) else lower.removePrefix("[")
    } else {
        lower
    }.substringBefore('%')
    val ipv4Candidate = hostCandidate.removePrefix("::ffff:")
    val isPrivateIpv4 = ipv4Candidate.startsWith("10.") ||
        ipv4Candidate.startsWith("192.168.") ||
        ipv4Candidate.startsWith("127.") ||
        ipv4Candidate.startsWith("169.254.") ||
        PRIVATE_172_IPV4_REGEX.containsMatchIn(ipv4Candidate) ||
        CGNAT_IPV4_REGEX.containsMatchIn(ipv4Candidate)
    val isPrivateIpv6 = PRIVATE_IPV6_ULA_REGEX.containsMatchIn(hostCandidate) ||
        PRIVATE_IPV6_LINK_LOCAL_REGEX.containsMatchIn(hostCandidate) ||
        hostCandidate == "::1"
    return if (isPrivateIpv4 || isPrivateIpv6) "<private-dns>" else trimmed
}

fun buildDiagnosticsReport(
    appVersion: String,
    engineVersion: String,
    settings: DpiMobileSettings,
    runtime: TunnelRuntimeSnapshot,
    doctorReport: DoctorReport?,
    androidRelease: String = Build.VERSION.RELEASE ?: "unknown",
    androidSdk: Int = Build.VERSION.SDK_INT,
    strings: DpiMobileStrings = EnglishStrings,
    autoProbeReport: AutoProbeReport? = null,
): String = buildString {
    val appVerLabel = if (appVersion.startsWith("v", ignoreCase = true)) appVersion else "v$appVersion"
    val engineVerLabel = if (engineVersion.startsWith("v", ignoreCase = true)) engineVersion else "v$engineVersion"
    appendLine(strings.reportHeader)
    appendLine("${strings.reportAppVersionLabel}: $appVerLabel (${strings.reportEngineLabel}: $engineVerLabel)")
    appendLine("Android: $androidRelease (API $androidSdk)")
    appendLine("${strings.reportTunnelStateLabel}: ${strings.reportTunnelPhase(runtime.phase)}")
    if (runtime.phase == TunnelPhase.CONNECTED) {
        val snap = runtime.telemetry
        appendLine(
            "${strings.reportActiveStageLabel}: ${strings.stageWord} ${snap.stageNumber.coerceAtLeast(1)} " +
                "(${formatStageLabel(snap.stageLabel, strings)})",
        )
        appendLine("${strings.metricUptime}: ${formatUptime(snap.uptimeSecs)}")
        appendLine("${strings.metricDroppedPackets}: ${snap.droppedPackets.coerceAtLeast(0L)}")
    } else if (runtime.telemetry.droppedPackets > 0L) {
        appendLine("${strings.metricDroppedPackets}: ${runtime.telemetry.droppedPackets}")
    }
    appendLine(
        "${strings.reportDesyncModeLabel}: ${strings.desyncModeLabel(settings.desyncMode)} " +
            "(${settings.desyncMode.wireName}), ${strings.reportChunkParam}=${settings.chunkSize.coerceIn(1, 64)}",
    )
    val effectiveDnsAddr = if (runtime.phase == TunnelPhase.CONNECTED) {
        runtime.telemetry.dnsAddr.trim().ifBlank { settings.dnsAddr }
    } else {
        settings.dnsAddr
    }
    val effectiveDohEnabled = if (runtime.phase == TunnelPhase.CONNECTED) {
        isEffectiveDohTarget(effectiveDnsAddr, runtime.telemetry.dohEnabled)
    } else {
        isEffectiveDohTarget(effectiveDnsAddr, settings.enableDoh)
    }
    appendLine(
        "${strings.metricDns}: ${redactDnsForReport(effectiveDnsAddr)} " +
            "(DoH: ${if (effectiveDohEnabled) strings.reportStateEnabled else strings.reportStateDisabled}, " +
            "${strings.reportIpv4OnlyLabel}: ${if (settings.ipv4Only) strings.reportYes else strings.reportNo})",
    )
    appendLine(
        "${strings.metricQuicBlocking}: " +
            if (settings.blockQuic) strings.reportStateEnabled else strings.reportStateDisabled,
    )
    appendLine("${strings.reportBypassDomainsLabel}: ${strings.reportBypassDomainsValue(settings.bypassDomains.size)}")
    appendLine(
        "${strings.metricSplitTunnel}: " +
            strings.reportSplitTunnelValue(settings.splitTunnelMode, settings.splitPackages.size),
    )
    appendLine()
    if (doctorReport == null) {
        appendLine("${strings.reportProbesLabel}: ${strings.reportProbesNotRun}")
    } else {
        appendLine(strings.reportProbesSummary(doctorReport.ok, doctorReport.checks.size))
        doctorReport.checks.forEach { check ->
            val status = if (check.passed) strings.reportBadgePass else strings.reportBadgeFail
            val checkName = strings.doctorCheckName(check.name)
            val safeTarget = redactUrlsForReport(check.target)
            val detailSuffix = redactUrlsForReport(check.detail)
                .trim()
                .takeIf { it.isNotEmpty() }
                ?.let { " - $it" }
                .orEmpty()
            appendLine("- [$status] $checkName ($safeTarget): ${check.latencyMs} ms$detailSuffix")
        }
    }
    if (autoProbeReport != null) {
        appendLine()
        val reachableCount = autoProbeReport.hosts.count { it.reachable }
        appendLine(
            strings.reportAutoProbeHeader(
                ok = autoProbeReport.ok,
                reachableCount = reachableCount,
                total = autoProbeReport.hosts.size,
                elapsedMs = autoProbeReport.elapsedMs,
            ),
        )
        val winningStageText = autoProbeReport.winningStage
            ?.takeIf { it in 1..11 }
            ?.let { strings.stageShort(it, autoProbeReport.stageLabel.orEmpty()) }
            ?: strings.autoProbeReportNoStage
        appendLine("${strings.autoProbeReportWinningStageLabel}: $winningStageText")
        autoProbeReport.hosts.forEach { host ->
            val status = if (host.reachable) strings.reportBadgePass else strings.reportBadgeFail
            val stageText = strings.autoProbeHostStageBadge(host.winningStage, host.stageLabel)
            val safeHost = redactUrlsForReport(host.host)
            val detailSuffix = redactUrlsForReport(host.detail)
                .trim()
                .takeIf { it.isNotEmpty() }
                ?.let { " - $it" }
                .orEmpty()
            appendLine("- [$status] $safeHost: $stageText (${host.latencyMs} ms)$detailSuffix")
        }
    }
}.trimEnd()

fun computeSettingsChangeSummary(current: DpiMobileSettings, baseline: DpiMobileSettings): List<String> = buildList {
    if (current.desyncMode != baseline.desyncMode) add("Mode")
    if (current.chunkSize.coerceIn(1, 64) != baseline.chunkSize.coerceIn(1, 64)) add("Chunk")
    val currentDns = current.dnsAddr.trim().ifBlank { "1.1.1.1" }
    val baselineDns = baseline.dnsAddr.trim().ifBlank { "1.1.1.1" }
    if (currentDns != baselineDns) add("DNS")
    if (current.enableDoh != baseline.enableDoh) add("DoH")
    if (current.ipv4Only != baseline.ipv4Only) add("IPv4")
    if (current.blockQuic != baseline.blockQuic) add("QUIC")
    if (current.bypassDomains.toSet() != baseline.bypassDomains.toSet()) add("Bypass")
    if (current.splitTunnelMode != baseline.splitTunnelMode || current.splitPackages != baseline.splitPackages) {
        add("Apps")
    }
}

data class DnsLatencyResult(
    val name: String,
    val address: String,
    val latencyMs: Long?,
)

/** Fastest reachable resolver from a latency sweep, or null if none responded. */
internal fun pickFastestDns(results: List<DnsLatencyResult>): DnsLatencyResult? =
    results.filter { it.latencyMs != null }.minByOrNull { it.latencyMs!! }

/** Bytes/sec from a counter delta; saturating and safe for non-positive inputs. */
internal fun rateBytesPerSec(deltaBytes: Long, dtMs: Long): Long {
    if (dtMs <= 0L || deltaBytes <= 0L) return 0L
    val rateDouble = (deltaBytes.toDouble() * 1000.0) / dtMs.toDouble()
    return when {
        !rateDouble.isFinite() || rateDouble <= 0.0 -> 0L
        rateDouble >= Long.MAX_VALUE.toDouble() -> Long.MAX_VALUE
        else -> rateDouble.toLong().coerceAtLeast(0L)
    }
}

data class RatePoint(val tsMs: Long, val bytesPerSec: Long)

data class SpeedHistory(val avg1m: Long, val avg5m: Long, val avg15m: Long)

data class StagePoint(val tsMs: Long, val number: Int, val label: String)

class DpiMobileViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = SettingsRepository(application.applicationContext)
    private val mutationMutex = Mutex()
    private var appliedSettings: DpiMobileSettings? = null
    private var updateCheckJob: Job? = null
    private var updateDownloadJob: Job? = null
    @Volatile private var activeManualUpdateCheck: Boolean = false

    /** False while the app lock hides the UI. Lives here so that rotation does not lock the app again. */
    val appUnlocked = MutableStateFlow(!SettingsRepository.readBiometricLockSync(application))

    /** When the app went to the background without locking, or 0. */
    var unlockedStopAtMs = 0L

    val settings: StateFlow<DpiMobileSettings> = repo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = DpiMobileSettings(
            language = SettingsRepository.readLanguageSync(application),
            biometricLock = SettingsRepository.readBiometricLockSync(application),
        ),
    )

    val connectionProfiles = repo.profilesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList(),
    )

    val trustedWifi = repo.trustedWifiFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptySet(),
    )
    val sessionHistory = repo.sessionHistoryFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList(),
    )

    val activeProfileId: StateFlow<String?> = combine(settings, connectionProfiles) { s, ps ->
        val p = SettingsRepository.settingsToPayload(s)
        ps.firstOrNull { SettingsRepository.tunnelMatches(it.settings, p) }?.id
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _captivePortal = MutableStateFlow(false)
    val captivePortal: StateFlow<Boolean> = _captivePortal.asStateFlow()

    private val _networkAvailable = MutableStateFlow(
        runCatching {
            val cm = getApplication<Application>().getSystemService(ConnectivityManager::class.java)
            cm?.activeNetwork != null
        }.getOrDefault(true),
    )
    val networkAvailable: StateFlow<Boolean> = _networkAvailable.asStateFlow()

    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    init {
        val cm = getApplication<Application>().getSystemService(ConnectivityManager::class.java)
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { _networkAvailable.value = true }
            override fun onLost(network: Network) {
                _networkAvailable.value = runCatching { cm?.activeNetwork != null }.getOrDefault(false)
                if (!_networkAvailable.value) _captivePortal.value = false
            }
            override fun onUnavailable() {
                _networkAvailable.value = false
                _captivePortal.value = false
            }
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                _captivePortal.value = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL)
            }
        }
        networkCallback = cb
        runCatching { cm?.registerDefaultNetworkCallback(cb) }
    }

    override fun onCleared() {
        val cm = getApplication<Application>().getSystemService(ConnectivityManager::class.java)
        networkCallback?.let { cb -> runCatching { cm?.unregisterNetworkCallback(cb) } }
        networkCallback = null
        super.onCleared()
    }

    private val _stageTimeline = MutableStateFlow<List<StagePoint>>(emptyList())
    val stageTimeline: StateFlow<List<StagePoint>> = _stageTimeline.asStateFlow()

    private fun observeStageTimeline() {
        viewModelScope.launch {
            var lastNumber = -1
            tunnelState.collect { snapshot ->
                if (snapshot.phase != TunnelPhase.CONNECTED) {
                    if (lastNumber != -1) {
                        lastNumber = -1
                        _stageTimeline.value = emptyList()
                    }
                    return@collect
                }
                val number = snapshot.telemetry.stageNumber
                if (number != lastNumber) {
                    lastNumber = number
                    val point = StagePoint(System.currentTimeMillis(), number, snapshot.telemetry.stageLabel)
                    _stageTimeline.update { history ->
                        val next = history + point
                        if (next.size > 24) next.takeLast(24) else next
                    }
                }
            }
        }
    }

    private val _rateHistory = MutableStateFlow<List<RatePoint>>(emptyList())

    val speedHistory: StateFlow<SpeedHistory> = _rateHistory.map { points ->
        fun avg(windowMs: Long): Long {
            val cutoff = System.currentTimeMillis() - windowMs
            val inWindow = points.filter { it.tsMs >= cutoff }
            if (inWindow.isEmpty()) return 0L
            return inWindow.sumOf { it.bytesPerSec } / inWindow.size
        }
        SpeedHistory(avg(60_000L), avg(300_000L), avg(900_000L))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SpeedHistory(0, 0, 0))

    private val _dnsLatencies = MutableStateFlow<List<DnsLatencyResult>>(emptyList())
    val dnsLatencies: StateFlow<List<DnsLatencyResult>> = _dnsLatencies.asStateFlow()
    private val _dnsLatencyTesting = MutableStateFlow(false)
    val dnsLatencyTesting: StateFlow<Boolean> = _dnsLatencyTesting.asStateFlow()
    private val isTestingDnsLatency = java.util.concurrent.atomic.AtomicBoolean(false)

    private fun probeTcpRttMs(host: String, port: Int, timeoutMs: Int = 1500): Long? = runCatching {
        val start = SystemClock.elapsedRealtime()
        Socket().use { socket ->
            socket.connect(InetSocketAddress(host, port), timeoutMs)
        }
        (SystemClock.elapsedRealtime() - start).coerceAtLeast(1L)
    }.getOrNull()

    fun testDnsLatency() {
        if (!isTestingDnsLatency.compareAndSet(false, true)) return
        _dnsLatencyTesting.value = true
        viewModelScope.launch {
            try {
                // (display name, setting value, direct probe host, primary port, fallback port)
                val targets = listOf(
                    Triple("Cloudflare", "1.1.1.1", Triple("1.1.1.1", 53, 443)),
                    Triple("Google", "8.8.8.8", Triple("8.8.8.8", 53, 443)),
                    Triple("AdGuard", "94.140.14.140", Triple("94.140.14.140", 53, 443)),
                    Triple("Quad9", "9.9.9.9", Triple("9.9.9.9", 53, 443)),
                    Triple("Cloudflare DoH", "https://cloudflare-dns.com/dns-query", Triple("1.1.1.1", 443, 0)),
                    Triple("Google DoH", "https://dns.google/dns-query", Triple("8.8.8.8", 443, 0)),
                )
                // Probe all targets concurrently with a hard per-target timeout so
                // ISP-blocked ports or slow DNS lookups never hang the UI.
                val results = withContext(Dispatchers.IO) {
                    targets.map { (name, address, probe) ->
                        async {
                            val (host, primaryPort, fallbackPort) = probe
                            val ms = kotlinx.coroutines.withTimeoutOrNull(2_000L) {
                                probeTcpRttMs(host, primaryPort)
                                    ?: fallbackPort.takeIf { it > 0 }?.let { probeTcpRttMs(host, it) }
                            }
                            DnsLatencyResult(name, address, ms)
                        }
                    }.awaitAll()
                }
                _dnsLatencies.value = results
                val fastest = pickFastestDns(results)
                if (fastest != null && fastest.latencyMs != null) {
                    setDnsAddr(fastest.address)
                    emitStatusFeedback(currentStrings().fastestDns(fastest.name, fastest.latencyMs))
                } else {
                    emitStatusFeedback(currentStrings().errorNoNetworkWaiting)
                }
            } finally {
                _dnsLatencyTesting.value = false
                isTestingDnsLatency.set(false)
            }
        }
    }

    val tunnelState: StateFlow<TunnelRuntimeSnapshot> = TunnelRuntimeState.state

    val tunnelPhase: StateFlow<TunnelPhase> = tunnelState
        .map { it.phase }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, tunnelState.value.phase)

    private val _installedApps = MutableStateFlow<List<InstalledAppItem>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppItem>> = _installedApps.asStateFlow()

    private val _appsLoading = MutableStateFlow(false)
    val appsLoading: StateFlow<Boolean> = _appsLoading.asStateFlow()

    private val _doctorState = MutableStateFlow(DoctorUiState())
    val doctorState: StateFlow<DoctorUiState> = _doctorState.asStateFlow()

    private val _updateDownloadState = MutableStateFlow<UpdateDownloadState>(UpdateDownloadState.Idle)
    val updateDownloadState: StateFlow<UpdateDownloadState> = _updateDownloadState.asStateFlow()

    private val _pendingInstallEvents = Channel<File>(Channel.BUFFERED)
    val pendingInstallEvents: Flow<File> = _pendingInstallEvents.receiveAsFlow()

    private val _pendingReconnect = MutableStateFlow(false)
    val pendingReconnect: StateFlow<Boolean> = _pendingReconnect.asStateFlow()

    private val _reconnectPopupVisible = MutableStateFlow(false)
    val reconnectPopupVisible: StateFlow<Boolean> = _reconnectPopupVisible.asStateFlow()

    private val _pendingChangeSummary = MutableStateFlow("")
    val pendingChangeSummary: StateFlow<String> = _pendingChangeSummary.asStateFlow()

    private val _pendingEncryptedImportJson = MutableStateFlow<String?>(null)
    val pendingEncryptedImportJson: StateFlow<String?> = _pendingEncryptedImportJson.asStateFlow()

    // Never load JNI synchronously on the main thread during ViewModel creation.
    val engineVersion: String = BuildConfig.VERSION_NAME
    val appVersion: String = BuildConfig.VERSION_NAME

    private val _releaseNotes = MutableStateFlow<ReleaseNotesState>(ReleaseNotesState.Loading)
    val releaseNotes: StateFlow<ReleaseNotesState> = _releaseNotes.asStateFlow()
    private var releaseNotesJob: Job? = null

    private val _uiState = MutableStateFlow(DpiMobileUiState(appVersion = BuildConfig.VERSION_NAME))
    val uiState: StateFlow<DpiMobileUiState> = _uiState.asStateFlow()

    val throughputSamples: StateFlow<List<Long>> = uiState
        .map { it.throughputSamples }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val currentRateBytesPerSec: StateFlow<Long> = uiState
        .map { it.currentRateBytesPerSec }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0L)

    val downloadSamples: StateFlow<List<Long>> = uiState
        .map { it.downloadSamples }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val uploadSamples: StateFlow<List<Long>> = uiState
        .map { it.uploadSamples }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val downRateBytesPerSec: StateFlow<Long> = uiState
        .map { it.currentDownRateBytesPerSec }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0L)

    val upRateBytesPerSec: StateFlow<Long> = uiState
        .map { it.currentUpRateBytesPerSec }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0L)

    val availableUpdate: StateFlow<ReleaseUpdateInfo?> = uiState
        .map { it.availableUpdate }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val isCheckingUpdate: StateFlow<Boolean> = uiState
        .map { it.isCheckingUpdate }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val updateStatus: StateFlow<UpdateStatus?> = uiState
        .map { it.updateStatus }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val updateStatusMessage: StateFlow<String?> = uiState
        .map { it.updateStatusMessage }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _userMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val userMessages: SharedFlow<String> = _userMessages.asSharedFlow()

    init {
        val initialLanguage = SettingsRepository.readLanguageSync(application)
        if (initialLanguage != AppLanguage.SYSTEM) {
            syncApplicationLocales(initialLanguage)
        }
        loadInstalledApps()
        observeThroughput()
        observeStageTimeline()
        // Runs before the update check, which replaces the cached release the notes may come from.
        if (BuildConfig.ENABLE_SELF_UPDATE) loadReleaseNotes()
        checkForUpdates(manual = false)
        viewModelScope.launch {
            var prevPhase: TunnelPhase? = null
            combine(tunnelPhase, TunnelRuntimeState.appliedSettings) { phase, applied ->
                phase to applied
            }.collect { (curr, applied) ->
                mutationMutex.withLock {
                    when (curr) {
                        TunnelPhase.CONNECTED -> {
                            if (prevPhase != TunnelPhase.CONNECTED) {
                                // Retry silent update check once the tunnel comes up in case
                                // the cold-start check failed while offline or before VPN start.
                                checkForUpdates(manual = false)
                                if (BuildConfig.ENABLE_SELF_UPDATE) loadReleaseNotes()
                            }
                            val current = repo.current()
                            if (tunnelPhase.value == TunnelPhase.CONNECTED) {
                                val baseline = applied ?: appliedSettings ?: current
                                appliedSettings = baseline
                                val labels = computeSettingsChangeSummary(current, baseline)
                                if (labels.isNotEmpty()) {
                                    val shouldReveal = prevPhase != TunnelPhase.CONNECTING || !_pendingReconnect.value
                                    _pendingReconnect.value = true
                                    if (shouldReveal) {
                                        _reconnectPopupVisible.value = true
                                    }
                                    _pendingChangeSummary.value = labels.joinToString(", ")
                                } else {
                                    clearPendingReconnect()
                                }
                            }
                        }
                        TunnelPhase.CONNECTING -> {
                            if (prevPhase != TunnelPhase.CONNECTING) {
                                appliedSettings = null
                                clearPendingReconnect()
                            }
                        }
                        TunnelPhase.DISCONNECTED, TunnelPhase.ERROR -> {
                            appliedSettings = null
                            clearPendingReconnect()
                        }
                    }
                    prevPhase = curr
                }
            }
        }
    }

    private fun observeThroughput() {
        viewModelScope.launch {
            var prevRxBytes: Long? = null
            var prevTxBytes: Long? = null
            var prevElapsedMs: Long? = null

            fun clearedState(state: DpiMobileUiState): DpiMobileUiState =
                if (state.throughputSamples.isEmpty() &&
                    state.downloadSamples.isEmpty() &&
                    state.uploadSamples.isEmpty() &&
                    state.currentRateBytesPerSec == 0L &&
                    state.currentDownRateBytesPerSec == 0L &&
                    state.currentUpRateBytesPerSec == 0L
                ) {
                    state
                } else {
                    state.copy(
                        throughputSamples = emptyList(),
                        downloadSamples = emptyList(),
                        uploadSamples = emptyList(),
                        currentRateBytesPerSec = 0L,
                        currentDownRateBytesPerSec = 0L,
                        currentUpRateBytesPerSec = 0L,
                    )
                }

            tunnelState.collect { snapshot ->
                if (snapshot.phase != TunnelPhase.CONNECTED) {
                    prevRxBytes = null
                    prevTxBytes = null
                    prevElapsedMs = null
                    _uiState.update { state -> clearedState(state) }
                    return@collect
                }

                val tx = snapshot.telemetry.bytesTx.coerceAtLeast(0L)
                val rx = snapshot.telemetry.bytesRx.coerceAtLeast(0L)
                val nowMs = SystemClock.elapsedRealtime()
                val lastRx = prevRxBytes
                val lastTx = prevTxBytes
                val lastMs = prevElapsedMs

                if (lastRx == null || lastTx == null || lastMs == null) {
                    prevRxBytes = rx
                    prevTxBytes = tx
                    prevElapsedMs = nowMs
                    return@collect
                }

                // Counter reset (tunnel restarted under the same session): re-baseline.
                if (rx < lastRx || tx < lastTx) {
                    prevRxBytes = rx
                    prevTxBytes = tx
                    prevElapsedMs = nowMs
                    _uiState.update { state -> clearedState(state) }
                    return@collect
                }

                val dtMs = nowMs - lastMs
                if (dtMs < MIN_RATE_SAMPLE_DELTA_MS) {
                    return@collect
                }

                val downRate = rateBytesPerSec(rx - lastRx, dtMs)
                val upRate = rateBytesPerSec(tx - lastTx, dtMs)
                val totalRate = if (downRate > Long.MAX_VALUE - upRate) {
                    Long.MAX_VALUE
                } else {
                    downRate + upRate
                }
                prevRxBytes = rx
                prevTxBytes = tx
                prevElapsedMs = nowMs

                _rateHistory.update { hist ->
                    val next = hist + RatePoint(System.currentTimeMillis(), totalRate)
                    if (next.size > 3600) next.takeLast(3600) else next
                }
                _uiState.update { state ->
                    state.copy(
                        throughputSamples = appendThroughputSample(
                            samples = state.throughputSamples,
                            rateBytesPerSec = totalRate,
                            maxSamples = MAX_THROUGHPUT_SAMPLES,
                        ),
                        downloadSamples = appendThroughputSample(
                            samples = state.downloadSamples,
                            rateBytesPerSec = downRate,
                            maxSamples = MAX_THROUGHPUT_SAMPLES,
                        ),
                        uploadSamples = appendThroughputSample(
                            samples = state.uploadSamples,
                            rateBytesPerSec = upRate,
                            maxSamples = MAX_THROUGHPUT_SAMPLES,
                        ),
                        currentRateBytesPerSec = totalRate,
                        currentDownRateBytesPerSec = downRate,
                        currentUpRateBytesPerSec = upRate,
                    )
                }
            }
        }
    }

    private fun isSameVersion(a: String, b: String): Boolean {
        val normA = UpdateChecker.normalizeVersionTag(a)
        val normB = UpdateChecker.normalizeVersionTag(b)
        return normA.isNotEmpty() && normA.equals(normB, ignoreCase = true)
    }

    /**
     * Loads the "What's new" text of the installed version in all languages: the saved copy, then
     * GitHub. Falls back to the English text of the release page. A failed download is tried again
     * on the next call.
     */
    fun loadReleaseNotes() {
        if (_releaseNotes.value is ReleaseNotesState.Ready || releaseNotesJob?.isActive == true) return
        releaseNotesJob = viewModelScope.launch {
            _releaseNotes.value = ReleaseNotesState.Loading
            val version = UpdateChecker.releaseVersion(appVersion)
            val cachedOffer = repo.decodeCachedUpdate(repo.currentUpdateCache().cachedUpdateJson)
                ?.takeIf { isSameVersion(it.latestVersion, version) }
                ?.releaseNotes?.takeIf { it.isNotBlank() }
            val saved = repo.savedReleaseNotes(version)?.let(ReleaseNotes::fromJson)
            val localized = saved ?: UpdateChecker.fetchLocalizedReleaseNotes(version).getOrNull()?.let { json ->
                ReleaseNotes.fromJson(json)?.also { repo.saveReleaseNotes(version, json) }
            }
            // English only and not saved, so the next start looks for the translations again.
            val notes = localized ?: ReleaseNotes.fromMarkdown(
                cachedOffer ?: UpdateChecker.fetchReleaseNotes(version).getOrNull().orEmpty(),
            )
            _releaseNotes.value = notes?.let(ReleaseNotesState::Ready) ?: ReleaseNotesState.Unavailable
        }
    }

    fun checkForUpdates(manual: Boolean = false) {
        if (!BuildConfig.ENABLE_SELF_UPDATE) return
        if (!manual && updateCheckJob?.isActive == true) return
        if (manual && activeManualUpdateCheck && updateCheckJob?.isActive == true) return

        if (manual) {
            updateCheckJob?.cancel()
            activeManualUpdateCheck = true
        }

        val job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            val thisJob = coroutineContext[Job]
            try {
                val cache = repo.currentUpdateCache()
                val now = System.currentTimeMillis()
                val withinCooldown = !manual &&
                    cache.lastUpdateCheckEpochMs > 0L &&
                    now >= cache.lastUpdateCheckEpochMs &&
                    (now - cache.lastUpdateCheckEpochMs) < UPDATE_CHECK_COOLDOWN_MS

                if (withinCooldown) {
                    val cached = repo.decodeCachedUpdate(cache.cachedUpdateJson)
                    val visible = cached?.takeIf {
                        UpdateChecker.isNewerVersion(it.latestVersion, appVersion) &&
                            !isSameVersion(it.latestVersion, cache.dismissedUpdateVersion)
                    }
                    val strings = currentStrings()
                    _uiState.update { state ->
                        state.copy(
                            availableUpdate = visible,
                            updateStatus = if (visible != null) UpdateStatus.Available(visible.latestVersion) else state.updateStatus,
                            updateStatusMessage = if (visible != null) strings.updateVersionAvailable(visible.latestVersion) else state.updateStatusMessage,
                        )
                    }
                    return@launch
                }

                _uiState.update { state ->
                    state.copy(
                        isCheckingUpdate = true,
                        updateStatus = if (manual) null else state.updateStatus,
                        updateStatusMessage = if (manual) null else state.updateStatusMessage,
                    )
                }

                val result = UpdateChecker.fetchLatestReleaseResult(appVersion)
                val strings = currentStrings()
                result.onSuccess { release ->
                    repo.recordUpdateCheckResult(System.currentTimeMillis(), release)
                    if (release == null) {
                        _uiState.update { state ->
                            state.copy(
                                availableUpdate = null,
                                isCheckingUpdate = false,
                                updateStatus = if (manual) UpdateStatus.UpToDate else state.updateStatus,
                                updateStatusMessage = if (manual) strings.updateUpToDate else state.updateStatusMessage,
                            )
                        }
                    } else {
                        val latestCache = repo.currentUpdateCache()
                        val dismissedMatch = isSameVersion(
                            release.latestVersion,
                            latestCache.dismissedUpdateVersion,
                        )
                        if (manual && dismissedMatch) {
                            repo.setDismissedUpdateVersion("")
                        }
                        val visible = if (!manual && dismissedMatch) null else release
                        _uiState.update { state ->
                            state.copy(
                                availableUpdate = visible,
                                isCheckingUpdate = false,
                                updateStatus = if (manual || visible != null) {
                                    UpdateStatus.Available(release.latestVersion)
                                } else {
                                    state.updateStatus
                                },
                                updateStatusMessage = if (manual || visible != null) {
                                    strings.updateVersionAvailable(release.latestVersion)
                                } else {
                                    state.updateStatusMessage
                                },
                            )
                        }
                    }
                }.onFailure {
                    _uiState.update { state ->
                        state.copy(
                            isCheckingUpdate = false,
                            updateStatus = if (manual) UpdateStatus.CheckFailed else state.updateStatus,
                            updateStatusMessage = if (manual) {
                                strings.updateCheckFailed
                            } else {
                                state.updateStatusMessage
                            },
                        )
                    }
                }
            } finally {
                if (updateCheckJob === thisJob) {
                    if (manual) {
                        activeManualUpdateCheck = false
                    }
                    _uiState.update { it.copy(isCheckingUpdate = false) }
                }
            }
        }
        updateCheckJob = job
        job.start()
    }

    fun startUpdateDownload() {
        if (!BuildConfig.ENABLE_SELF_UPDATE) return
        if (updateDownloadJob?.isActive == true) return
        val currentUpdate = _uiState.value.availableUpdate ?: return
        val existingState = _updateDownloadState.value
        if (
            existingState is UpdateDownloadState.ReadyToInstall &&
            isSameVersion(existingState.version, currentUpdate.latestVersion) &&
            existingState.apkFile.isFile &&
            existingState.apkFile.length() > 0L
        ) {
            _pendingInstallEvents.trySend(existingState.apkFile)
            return
        }

        val job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            val thisJob = coroutineContext[Job]
            var targetUpdate = currentUpdate
            try {
                _updateDownloadState.value = UpdateDownloadState.Downloading(
                    version = targetUpdate.latestVersion,
                    downloadedBytes = 0L,
                    totalBytes = -1L,
                )

                // Refresh legacy cached release metadata that predates SHA256SUMS.txt fields.
                if (
                    targetUpdate.sha256SumsUrl.isNullOrBlank() ||
                    targetUpdate.apkAssetName.isNullOrBlank() ||
                    targetUpdate.apkDownloadUrl.isNullOrBlank()
                ) {
                    val refreshed = UpdateChecker.fetchLatestReleaseResult(appVersion).getOrNull()
                    if (refreshed != null) {
                        repo.recordUpdateCheckResult(System.currentTimeMillis(), refreshed)
                        _uiState.update { it.copy(availableUpdate = refreshed) }
                        targetUpdate = refreshed
                        _updateDownloadState.value = UpdateDownloadState.Downloading(
                            version = targetUpdate.latestVersion,
                            downloadedBytes = 0L,
                            totalBytes = -1L,
                        )
                    }
                }

                val result = UpdateChecker.downloadAndVerifyApk(
                    cacheDir = getApplication<Application>().cacheDir,
                    update = targetUpdate,
                    currentVersion = appVersion,
                    onVerifying = {
                        _updateDownloadState.value = UpdateDownloadState.Verifying(
                            version = targetUpdate.latestVersion,
                        )
                    },
                    onProgress = { downloaded, total ->
                        _updateDownloadState.value = UpdateDownloadState.Downloading(
                            version = targetUpdate.latestVersion,
                            downloadedBytes = downloaded,
                            totalBytes = total,
                        )
                    },
                )

                result.onSuccess { apkFile ->
                    _updateDownloadState.value = UpdateDownloadState.ReadyToInstall(
                        version = targetUpdate.latestVersion,
                        apkFile = apkFile,
                        awaitingInstallPermission = false,
                    )
                    _pendingInstallEvents.trySend(apkFile)
                }.onFailure { err ->
                    val reason = (err as? UpdateDownloadException)?.reason
                        ?: UpdateDownloadFailureReason.NETWORK_ERROR
                    _updateDownloadState.value = UpdateDownloadState.Failed(
                        version = targetUpdate.latestVersion,
                        reason = reason,
                    )
                }
            } catch (e: CancellationException) {
                if (updateDownloadJob === thisJob) {
                    _updateDownloadState.value = UpdateDownloadState.Idle
                }
                throw e
            } finally {
                if (updateDownloadJob === thisJob) {
                    updateDownloadJob = null
                }
            }
        }
        updateDownloadJob = job
        job.start()
    }

    fun cancelUpdateDownload() {
        updateDownloadJob?.cancel()
        updateDownloadJob = null
        _updateDownloadState.value = UpdateDownloadState.Idle
    }

    fun requestInstallReadyApk() {
        val ready = _updateDownloadState.value as? UpdateDownloadState.ReadyToInstall ?: return
        if (ready.apkFile.isFile && ready.apkFile.length() > 0L) {
            _pendingInstallEvents.trySend(ready.apkFile)
        } else {
            _updateDownloadState.value = UpdateDownloadState.Idle
            startUpdateDownload()
        }
    }

    fun onInstallPermissionPromptState(awaiting: Boolean) {
        _updateDownloadState.update { state ->
            if (state is UpdateDownloadState.ReadyToInstall) {
                state.copy(awaitingInstallPermission = awaiting)
            } else {
                state
            }
        }
    }

    fun onCachedApkMissing() {
        val version = (_updateDownloadState.value as? UpdateDownloadState.ReadyToInstall)?.version
            ?: _uiState.value.availableUpdate?.latestVersion
        _updateDownloadState.value = if (version != null) {
            UpdateDownloadState.Failed(
                version = version,
                reason = UpdateDownloadFailureReason.STORAGE_ERROR,
            )
        } else {
            UpdateDownloadState.Idle
        }
    }

    fun consumePendingInstallIfPermitted(canInstall: Boolean): File? {
        val state = _updateDownloadState.value as? UpdateDownloadState.ReadyToInstall ?: return null
        if (!state.awaitingInstallPermission || !canInstall) return null
        if (!state.apkFile.isFile || state.apkFile.length() <= 0L) {
            onCachedApkMissing()
            return null
        }
        _updateDownloadState.value = state.copy(awaitingInstallPermission = false)
        return state.apkFile
    }

    fun dismissAvailableUpdate() {
        val current = _uiState.value.availableUpdate ?: return
        if (updateDownloadJob?.isActive == true) {
            cancelUpdateDownload()
        } else {
            _updateDownloadState.value = UpdateDownloadState.Idle
        }
        _uiState.update { it.copy(availableUpdate = null) }
        viewModelScope.launch {
            repo.setDismissedUpdateVersion(current.latestVersion)
        }
    }

    fun exportSettingsJson(): String =
        SettingsRepository.exportSettingsJson(settings.value)

    suspend fun exportSettingsJsonSnapshot(): String = withContext(Dispatchers.IO) {
        SettingsRepository.exportSettingsJson(repo.current())
    }

    suspend fun exportEncryptedSettingsJsonSnapshot(password: String): String = withContext(Dispatchers.IO) {
        SettingsRepository.exportEncryptedSettingsJson(repo.current(), password)
    }

    fun setPendingEncryptedImport(rawJson: String?) { _pendingEncryptedImportJson.value = rawJson }

    fun importEncryptedSettingsJson(rawJson: String, password: String) {
        viewModelScope.launch {
            val parsed = withContext(Dispatchers.Default) { SettingsRepository.parseEncryptedSettingsJson(rawJson, password) }
            if (parsed.isFailure) {
                emitStatusFeedback(currentStrings().importEncryptedFailed)
                return@launch
            }
            _pendingEncryptedImportJson.value = null
            applyImportedSettings(parsed.getOrThrow())
        }
    }

    fun clearCrashLog() {
        viewModelScope.launch {
            runCatching { File(getApplication<Application>().cacheDir, "last_crash.txt").delete() }
            emitStatusFeedback(currentStrings().crashLogCleared)
        }
    }

    suspend fun exportDiagnosticsText(): String = withContext(Dispatchers.IO) {
        val ctx = getApplication<Application>()
        val s = repo.current()
        val runtime = TunnelRuntimeState.state.value
        val tel = runtime.telemetry
        val pkg = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
        val ver = pkg.versionName ?: "?"
        val vc = androidx.core.content.pm.PackageInfoCompat.getLongVersionCode(pkg)
        buildString {
            appendLine("DPI Mobile Diagnostics")
            appendLine("version=$ver ($vc)")
            appendLine("android=${Build.VERSION.RELEASE} sdk=${Build.VERSION.SDK_INT}")
            appendLine("device=${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("phase=${runtime.phase}")
            appendLine("error=${redactUrlsForReport(runtime.errorMessage.orEmpty())}")
            appendLine("glass=${s.glassMode.wireName} theme=${s.theme.wireName} lang=${s.language.code}")
            appendLine("desync=${s.desyncMode.wireName} chunk=${s.chunkSize} dns=${redactDnsForReport(s.dnsAddr)} doh=${s.enableDoh} ipv4Only=${s.ipv4Only} blockQuic=${s.blockQuic}")
            appendLine("splitMode=${s.splitTunnelMode.wireName} splitPkgs=${s.splitPackages.size} bypassDomains=${s.bypassDomains.size}")
            appendLine("telemetry: running=${tel.running} up=${tel.uptimeSecs}s conns=${tel.activeConnections}/${tel.totalConnections} tx=${tel.bytesTx} rx=${tel.bytesRx} tls=${tel.tlsHandshakes} dns=${tel.dnsQueries} quicBlocked=${tel.quicBlocked} drops=${tel.droppedPackets} stage=${tel.stageNumber}/${tel.stageLabel}")
            val events = tel.events.takeLast(40)
            if (events.isNotEmpty()) {
                appendLine("events:")
                events.forEach { e -> appendLine("${e.tsMs} ${e.level}/${e.tag}: ${redactUrlsForReport(e.message)}") }
            }
            appendLine("app_lock=${SettingsRepository.readBiometricDebug(ctx)}")
            val crash = File(ctx.cacheDir, "last_crash.txt")
            if (crash.exists()) {
                appendLine("last_crash:")
                appendLine(redactUrlsForReport(crash.readText().take(4000)))
            }
        }
    }

    fun importSettingsJson(rawJson: String) {
        viewModelScope.launch {
            val parsed = withContext(Dispatchers.Default) { SettingsRepository.parseSettingsJson(rawJson) }
            if (parsed.isFailure) {
                val strings = currentStrings()
                val err = parsed.exceptionOrNull()
                val reason = if (err is SettingsImportException) strings.importErrorReason(err) else strings.importInvalidJson
                emitStatusFeedback(strings.importFailed(reason))
                return@launch
            }
            applyImportedSettings(parsed.getOrThrow())
        }
    }

    private suspend fun applyImportedSettings(imported: DpiMobileSettings) {
        var needsReconnect = false
        var surfacesChanged = false
        var languageChanged = false
        mutationMutex.withLock {
            val previous = repo.current()
            val effectiveImported = imported.copy(
                // Never let a backup import silently turn off an already-enabled biometric lock.
                biometricLock = previous.biometricLock || imported.biometricLock,
                // Backups leave out the per-network profiles because the profiles stay on the device.
                wifiProfileId = imported.wifiProfileId ?: previous.wifiProfileId,
                cellularProfileId = imported.cellularProfileId ?: previous.cellularProfileId,
            )
            languageChanged = previous.language != effectiveImported.language
            surfacesChanged = languageChanged || previous.biometricLock != effectiveImported.biometricLock
            repo.applySettings(effectiveImported)
            val updated = repo.current()
            val phase = tunnelPhase.value
            if (phase == TunnelPhase.CONNECTED || phase == TunnelPhase.CONNECTING) {
                val baseline = TunnelRuntimeState.appliedSettings.value ?: appliedSettings ?: previous.also { appliedSettings = it }
                val labels = computeSettingsChangeSummary(updated, baseline)
                if (labels.isNotEmpty()) {
                    needsReconnect = true
                    _pendingReconnect.value = true
                    _reconnectPopupVisible.value = true
                    _pendingChangeSummary.value = labels.joinToString(", ")
                } else clearPendingReconnect()
            } else {
                appliedSettings = null
                clearPendingReconnect()
            }
        }
        if (languageChanged) syncApplicationLocales(imported.language)
        if (surfacesChanged) DpiMobileVpnService.refreshLocalizedSurfaces(getApplication())
        val strings = currentStrings()
        emitStatusFeedback(if (needsReconnect) strings.importSuccessReconnect else strings.importSuccess)
    }

    fun saveConnectionProfile(name: String) = viewModelScope.launch {
        val saved = repo.saveConnectionProfile(name)
        val strings = currentStrings()
        emitStatusFeedback(if (saved) strings.profileSaved else strings.profileLimitReached)
    }

    fun deleteConnectionProfile(id: String) = viewModelScope.launch {
        repo.deleteConnectionProfile(id)
    }

    fun renameConnectionProfile(id: String, name: String) = viewModelScope.launch {
        repo.renameConnectionProfile(id, name)
    }

    fun duplicateConnectionProfile(id: String) = viewModelScope.launch {
        if (!repo.duplicateConnectionProfile(id)) {
            emitStatusFeedback(currentStrings().profileLimitReached)
        }
    }

    fun updateConnectionProfile(id: String) = viewModelScope.launch {
        if (repo.updateConnectionProfile(id)) {
            emitStatusFeedback(currentStrings().profileUpdated)
        }
    }

    fun applyConnectionProfile(id: String) = viewModelScope.launch {
        val imported = repo.getConnectionProfileSettings(id) ?: return@launch
        applyImportedSettings(imported)
        emitStatusFeedback(currentStrings().profileApplied)
    }

    fun clearSessionHistory() = viewModelScope.launch {
        repo.clearSessionHistory()
    }

    fun importProfileFromQr(raw: String) = viewModelScope.launch {
        val share = SettingsRepository.parseProfileQr(raw).getOrNull()
        if (share == null) {
            emitStatusFeedback(currentStrings().qrInvalid)
            return@launch
        }
        val saved = repo.importConnectionProfile(share.name, share.settings)
        val strings = currentStrings()
        emitStatusFeedback(if (saved) strings.qrImported else strings.profileLimitReached)
    }

    fun addCurrentWifiAsTrusted() = viewModelScope.launch {
        val ssid = TrustedWifi.currentSsid(getApplication())
        if (ssid == null) {
            emitStatusFeedback(currentStrings().trustedWifiReadFailed)
            return@launch
        }
        repo.addTrustedWifi(ssid)
        DpiMobileVpnService.onTrustedWifiChanged(getApplication())
    }

    fun removeTrustedWifi(ssid: String) = viewModelScope.launch {
        repo.removeTrustedWifi(ssid)
        DpiMobileVpnService.onTrustedWifiChanged(getApplication())
    }

    fun setWifiProfileId(id: String?) = viewModelScope.launch {
        repo.setWifiProfileId(id)
    }

    fun setCellularProfileId(id: String?) = viewModelScope.launch {
        repo.setCellularProfileId(id)
    }

    fun formatDiagnosticsReport(): String = buildDiagnosticsReport(
        appVersion = appVersion,
        engineVersion = engineVersion,
        settings = settings.value,
        runtime = tunnelState.value,
        doctorReport = doctorState.value.report,
        strings = currentStrings(),
        autoProbeReport = doctorState.value.autoProbeReport,
    )

    private suspend fun emitStatusFeedback(message: String) {
        val hasCollector = _userMessages.subscriptionCount.value > 0
        _userMessages.tryEmit(message)
        if (!hasCollector) {
            withContext(Dispatchers.Main.immediate) {
                runCatching {
                    Toast.makeText(getApplication(), message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun mutateRuntimeSetting(
        isNoOp: (DpiMobileSettings) -> Boolean,
        mutate: suspend () -> Unit,
    ): Job = viewModelScope.launch {
        mutationMutex.withLock {
            val previous = repo.current()
            if (isNoOp(previous)) return@withLock
            mutate()
            val updated = repo.current()
            val phase = tunnelPhase.value
            if (phase == TunnelPhase.CONNECTED || phase == TunnelPhase.CONNECTING) {
                val baseline = TunnelRuntimeState.appliedSettings.value
                    ?: appliedSettings
                    ?: previous.also { appliedSettings = it }
                val labels = computeSettingsChangeSummary(updated, baseline)
                if (labels.isNotEmpty()) {
                    _pendingReconnect.value = true
                    _reconnectPopupVisible.value = true
                    _pendingChangeSummary.value = labels.joinToString(", ")
                } else {
                    clearPendingReconnect()
                }
            } else {
                appliedSettings = null
                clearPendingReconnect()
            }
        }
    }

    fun dismissReconnectPopup() {
        _reconnectPopupVisible.value = false
    }

    fun clearPendingReconnect() {
        _pendingReconnect.value = false
        _reconnectPopupVisible.value = false
        _pendingChangeSummary.value = ""
    }

    fun resetForExplicitReconnect() {
        appliedSettings = null
        clearPendingReconnect()
        viewModelScope.launch {
            mutationMutex.withLock {
                appliedSettings = null
                clearPendingReconnect()
            }
        }
    }

    fun loadInstalledApps() {
        if (_appsLoading.value) return
        viewModelScope.launch {
            _appsLoading.value = true
            try {
                val apps = withContext(Dispatchers.Default) {
                    queryLaunchableApps(getApplication())
                }
                if (apps != null) {
                    _installedApps.value = apps
                }
            } finally {
                _appsLoading.value = false
            }
        }
    }

    fun runDiagnostics() {
        if (_doctorState.value.running) return
        viewModelScope.launch {
            _doctorState.update { it.copy(running = true, report = null) }
            try {
                val cfg = repo.current().toNativeConfig()
                val report = withContext(Dispatchers.IO) {
                    NativeEngine.runDoctor(cfg)
                }
                _doctorState.update { it.copy(running = false, report = report) }
            } catch (e: CancellationException) {
                _doctorState.value = _doctorState.value.copy(running = false)
                throw e
            }
        }
    }

    fun runAutoProbe() {
        if (_doctorState.value.autoProbeRunning) return
        viewModelScope.launch {
            _doctorState.update { it.copy(autoProbeRunning = true) }
            try {
                val cfg = repo.current().toNativeConfig().copy(
                    cachePath = File(getApplication<Application>().filesDir, "adaptive-cache.json").absolutePath,
                )
                val report = withContext(Dispatchers.IO) {
                    NativeEngine.runAutoProbe(cfg)
                }
                _doctorState.update { it.copy(autoProbeRunning = false, autoProbeReport = report) }
            } catch (e: CancellationException) {
                _doctorState.update { it.copy(autoProbeRunning = false) }
                throw e
            }
        }
    }

    fun clearNativeCache(onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val cleared = withContext(Dispatchers.IO) {
                val nativeCleared = NativeEngine.clearCache()
                val filesDir = getApplication<Application>().filesDir
                val jsonFile = File(filesDir, "adaptive-cache.json")
                val tmpFile = File(filesDir, "adaptive-cache.tmp")
                val jsonCleared = runCatching { jsonFile.delete() || !jsonFile.exists() }.getOrDefault(false)
                val tmpCleared = runCatching { tmpFile.delete() || !tmpFile.exists() }.getOrDefault(false)
                nativeCleared && jsonCleared && tmpCleared
            }
            onResult(cleared)
        }
    }

    fun setDesyncMode(mode: DesyncMode) = mutateRuntimeSetting(
        isNoOp = { it.desyncMode == mode },
    ) {
        repo.setDesyncMode(mode)
    }

    fun setChunkSize(size: Int) {
        val clamped = size.coerceIn(1, 64)
        mutateRuntimeSetting(isNoOp = { it.chunkSize == clamped }) {
            repo.setChunkSize(clamped)
        }
    }

    fun setDnsAddr(addr: String) {
        val normalized = addr.trim().ifBlank { "1.1.1.1" }
        val requiresDoh = normalized.startsWith("https://", ignoreCase = true)
        mutateRuntimeSetting(
            isNoOp = {
                it.dnsAddr.trim().ifBlank { "1.1.1.1" } == normalized &&
                    (!requiresDoh || it.enableDoh)
            },
        ) {
            repo.setDnsAddr(normalized)
        }
    }

    fun setEnableDoh(enabled: Boolean) = mutateRuntimeSetting(
        isNoOp = {
            val effective = enabled || it.dnsAddr.trim().startsWith("https://", ignoreCase = true)
            it.enableDoh == effective
        },
    ) {
        repo.setEnableDoh(enabled)
    }

    fun setIpv4Only(enabled: Boolean) = mutateRuntimeSetting(
        isNoOp = { it.ipv4Only == enabled },
    ) {
        repo.setIpv4Only(enabled)
    }

    fun setBlockQuic(enabled: Boolean) = mutateRuntimeSetting(
        isNoOp = { it.blockQuic == enabled },
    ) {
        repo.setBlockQuic(enabled)
    }

    fun setAutoConnectOnBoot(enabled: Boolean) = viewModelScope.launch {
        if (repo.current().autoConnectOnBoot == enabled) return@launch
        repo.setAutoConnectOnBoot(enabled)
    }

    /** Persisted settings straight from storage (not the StateFlow seed value). */
    suspend fun currentSettings(): DpiMobileSettings = repo.current()

    fun setBiometricLock(enabled: Boolean) = viewModelScope.launch {
        if (repo.current().biometricLock == enabled) return@launch
        repo.setBiometricLock(enabled)
        // The notification and widget buttons depend on the lock.
        DpiMobileVpnService.refreshLocalizedSurfaces(getApplication())
    }

    fun addBypassDomain(raw: String) {
        val cleaned = sanitizeDomainInput(raw)
        if (cleaned.isEmpty()) return
        mutateRuntimeSetting(isNoOp = { cleaned in it.bypassDomains }) {
            repo.addBypassDomain(cleaned)
        }
    }

    fun removeBypassDomain(domain: String) = mutateRuntimeSetting(
        isNoOp = { domain !in it.bypassDomains },
    ) {
        repo.removeBypassDomain(domain)
    }

    fun setSplitTunnelMode(mode: SplitTunnelMode) = mutateRuntimeSetting(
        isNoOp = { it.splitTunnelMode == mode },
    ) {
        repo.setSplitTunnelMode(mode)
    }

    fun toggleSplitTunnel() = mutateRuntimeSetting(
        isNoOp = { false },
    ) {
        val currentMode = repo.current().splitTunnelMode
        val nextMode = when (currentMode) {
            SplitTunnelMode.BYPASS_SELECTED -> SplitTunnelMode.ONLY_SELECTED
            SplitTunnelMode.ONLY_SELECTED -> SplitTunnelMode.BYPASS_SELECTED
        }
        repo.setSplitTunnelMode(nextMode)
    }

    fun toggleSplitPackage(pkg: String) = mutateRuntimeSetting(
        isNoOp = { pkg.isBlank() },
    ) {
        repo.toggleSplitPackage(pkg)
    }

    fun restoreSplitPackages(packages: Set<String>) = mutateRuntimeSetting(
        isNoOp = { it.splitPackages == packages },
    ) {
        repo.setSplitPackages(packages)
    }

    fun clearSplitPackages() = mutateRuntimeSetting(
        isNoOp = { it.splitPackages.isEmpty() },
    ) {
        repo.clearSplitPackages()
    }

    fun setTheme(theme: ThemePreference) = viewModelScope.launch {
        if (repo.current().theme == theme) return@launch
        repo.setTheme(theme)
    }

    fun setGlassMode(mode: GlassMode) = viewModelScope.launch {
        if (repo.current().glassMode == mode) return@launch
        repo.setGlassMode(mode)
    }

    fun setLanguage(language: AppLanguage) = viewModelScope.launch {
        if (repo.current().language == language) return@launch
        repo.setLanguage(language)
        syncApplicationLocales(language)
        DpiMobileVpnService.refreshLocalizedSurfaces(getApplication())
    }

    private fun syncApplicationLocales(language: AppLanguage) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        runCatching {
            val localeManager = getApplication<Application>().getSystemService(LocaleManager::class.java)
                ?: return
            val targetLocales = if (language == AppLanguage.SYSTEM) {
                LocaleList.getEmptyLocaleList()
            } else {
                LocaleList.forLanguageTags(language.code)
            }
            if (localeManager.applicationLocales != targetLocales) {
                localeManager.applicationLocales = targetLocales
            }
        }
    }

    private fun currentStrings(): DpiMobileStrings =
        SettingsRepository.resolveStrings(getApplication())

    private fun queryLaunchableApps(app: Application): List<InstalledAppItem>? {
        val pm = app.packageManager
        val selfPkg = app.packageName
        val density = app.resources.displayMetrics.density
        val iconPx = (36f * density).roundToInt().coerceIn(72, 144)

        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    launcherIntent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong()),
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            }
        }.getOrElse { return null }

        val seen = HashSet<String>()
        val items = ArrayList<InstalledAppItem>(resolved.size)

        for (ri in resolved) {
            val info = ri.activityInfo?.applicationInfo ?: continue
            val pkg = info.packageName
            if (pkg == selfPkg || !seen.add(pkg)) continue
            val label = runCatching { pm.getApplicationLabel(info).toString() }.getOrDefault(pkg)
            val icon = runCatching {
                pm.getApplicationIcon(info).toBitmap(iconPx, iconPx).asImageBitmap()
            }.getOrNull()
            val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            items.add(
                InstalledAppItem(
                    packageName = pkg,
                    label = label,
                    isSystem = isSystem,
                    icon = icon,
                )
            )
        }

        items.sortBy { it.label.lowercase(Locale.ROOT) }
        return items
    }
}

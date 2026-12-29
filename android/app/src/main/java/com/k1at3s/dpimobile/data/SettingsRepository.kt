package com.k1at3s.dpimobile.data

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.k1at3s.dpimobile.engine.DesyncMode
import com.k1at3s.dpimobile.engine.NativeEngineConfig
import com.k1at3s.dpimobile.ui.i18n.DpiMobileStrings
import com.k1at3s.dpimobile.util.DevicePerformance
import com.k1at3s.dpimobile.util.isValidBypassDomain
import com.k1at3s.dpimobile.util.isValidDnsInput
import com.k1at3s.dpimobile.util.sanitizeDomainInput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import android.util.Base64
import java.io.File
import java.io.IOException
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import java.net.URI
import java.util.Locale

private val Context.vdpiDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vdpi_settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

enum class SplitTunnelMode(val wireName: String, val label: String) {
    BYPASS_SELECTED("bypass_selected", "Bypass selected"),
    ONLY_SELECTED("only_selected", "Only selected");

    companion object {
        fun fromWire(raw: String?): SplitTunnelMode {
            if (raw == null) return BYPASS_SELECTED
            return entries.firstOrNull { it.wireName == raw || it.name == raw } ?: BYPASS_SELECTED
        }
    }
}

enum class ThemePreference(val wireName: String, val label: String) {
    SYSTEM("system", "System"),
    DARK("dark", "Dark"),
    LIGHT("light", "Light");

    companion object {
        fun fromWire(raw: String?): ThemePreference {
            if (raw == null) return SYSTEM
            return entries.firstOrNull { it.wireName == raw || it.name == raw } ?: SYSTEM
        }
    }
}

enum class GlassMode(val wireName: String) {
    OFF("off"),
    FROSTED("frosted"),
    SOFT("soft"),
    LIQUID("liquid");

    companion object {
        fun fromWire(raw: String?): GlassMode = when (raw?.trim()?.lowercase()) {
            "off", "false", "0" -> OFF
            "frosted" -> FROSTED
            "liquid" -> LIQUID
            "soft", "true", "1", null -> SOFT
            else -> SOFT
        }
    }
}

data class AppLanguage(val code: String) {
    val name: String get() = code.uppercase(Locale.ROOT)

    companion object {
        val SYSTEM = AppLanguage("system")
        val EN = AppLanguage("en")
        val TR = AppLanguage("tr")

        val supported: List<AppLanguage> = listOf(
            SYSTEM, EN, TR,
            AppLanguage("af"), AppLanguage("am"), AppLanguage("ar"), AppLanguage("az"),
            AppLanguage("be"), AppLanguage("bg"), AppLanguage("bn"), AppLanguage("bs"),
            AppLanguage("ca"), AppLanguage("cs"), AppLanguage("da"), AppLanguage("de"),
            AppLanguage("el"), AppLanguage("es"), AppLanguage("et"), AppLanguage("eu"),
            AppLanguage("fa"), AppLanguage("fi"), AppLanguage("fil"), AppLanguage("fr"),
            AppLanguage("ga"), AppLanguage("gl"), AppLanguage("gu"), AppLanguage("ha"),
            AppLanguage("he"), AppLanguage("hi"), AppLanguage("hr"), AppLanguage("hu"),
            AppLanguage("hy"), AppLanguage("id"), AppLanguage("is"), AppLanguage("it"),
            AppLanguage("ja"), AppLanguage("ka"), AppLanguage("kk"), AppLanguage("km"),
            AppLanguage("kn"), AppLanguage("ko"), AppLanguage("ky"), AppLanguage("lo"),
            AppLanguage("lt"), AppLanguage("lv"), AppLanguage("mk"), AppLanguage("ml"),
            AppLanguage("mn"), AppLanguage("mr"), AppLanguage("ms"), AppLanguage("my"),
            AppLanguage("nb"), AppLanguage("ne"), AppLanguage("nl"), AppLanguage("or"),
            AppLanguage("pa"), AppLanguage("pl"), AppLanguage("pt"), AppLanguage("pt-BR"),
            AppLanguage("ro"), AppLanguage("ru"), AppLanguage("si"), AppLanguage("sk"),
            AppLanguage("sl"), AppLanguage("sq"), AppLanguage("sr"), AppLanguage("sv"),
            AppLanguage("sw"), AppLanguage("ta"), AppLanguage("te"), AppLanguage("th"),
            AppLanguage("tl"), AppLanguage("uk"), AppLanguage("ur"), AppLanguage("uz"),
            AppLanguage("vi"), AppLanguage("zh-CN"), AppLanguage("zh-TW"), AppLanguage("zu"),
            AppLanguage("as"), AppLanguage("cy"), AppLanguage("eo"), AppLanguage("fy"),
            AppLanguage("gd"), AppLanguage("ht"), AppLanguage("ig"), AppLanguage("jw"),
            AppLanguage("ku"), AppLanguage("lb"), AppLanguage("mg"), AppLanguage("mi"),
            AppLanguage("mt"), AppLanguage("no"), AppLanguage("ny"), AppLanguage("ps"),
            AppLanguage("sd"), AppLanguage("sm"), AppLanguage("sn"), AppLanguage("so"),
            AppLanguage("st"), AppLanguage("su"), AppLanguage("tg"), AppLanguage("tk"),
            AppLanguage("tt"), AppLanguage("ug"), AppLanguage("xh"), AppLanguage("yi"),
            AppLanguage("yo"),
        ).distinctBy { it.code.lowercase(Locale.ROOT) }

        val entries: List<AppLanguage> get() = supported

        fun fromCode(raw: String?): AppLanguage {
            if (raw == null) return SYSTEM
            val normalized = raw.trim().replace('_', '-')
            if (normalized.isEmpty()) return SYSTEM
            return supported.firstOrNull { it.code.equals(normalized, ignoreCase = true) }
                ?: supported.firstOrNull { it.code.equals(normalized.substringBefore('-'), ignoreCase = true) }
                ?: SYSTEM
        }
    }
}

data class DpiMobileSettings(
    val desyncMode: DesyncMode = DesyncMode.COMBO,
    val chunkSize: Int = 10,
    val dnsAddr: String = "1.1.1.1",
    val enableDoh: Boolean = true,
    val ipv4Only: Boolean = false,
    val blockQuic: Boolean = true,
    val autoConnectOnBoot: Boolean = false,
    val biometricLock: Boolean = false,
    val bypassDomains: List<String> = emptyList(),
    val splitTunnelMode: SplitTunnelMode = SplitTunnelMode.BYPASS_SELECTED,
    val splitPackages: Set<String> = emptySet(),
    val theme: ThemePreference = ThemePreference.SYSTEM,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val glassMode: GlassMode = GlassMode.SOFT,
    val wifiProfileId: String? = null,
    val cellularProfileId: String? = null,
) {
    fun toNativeConfig(): NativeEngineConfig {
        val cleanedDns = dnsAddr.trim().ifEmpty { "1.1.1.1" }
        return NativeEngineConfig(
            mode = desyncMode,
            chunkSize = chunkSize.coerceIn(1, 64),
            dnsAddr = cleanedDns,
            enableDoh = enableDoh || cleanedDns.startsWith("https://", ignoreCase = true),
            ipv4Only = ipv4Only,
            blockQuic = blockQuic,
            bypassDomains = bypassDomains,
        )
    }
}

data class UpdateCheckCache(
    val dismissedUpdateVersion: String = "",
    val lastUpdateCheckEpochMs: Long = 0L,
    val cachedUpdateJson: String = "",
)

@Serializable
data class SettingsBackupPayload(
    val version: Int = BACKUP_SCHEMA_VERSION,
    @SerialName("desync_mode") val desyncMode: String = DesyncMode.COMBO.wireName,
    @SerialName("chunk_size") val chunkSize: Int = 10,
    @SerialName("dns_addr") val dnsAddr: String = "1.1.1.1",
    @SerialName("enable_doh") val enableDoh: Boolean = true,
    @SerialName("ipv4_only") val ipv4Only: Boolean = false,
    @SerialName("block_quic") val blockQuic: Boolean = true,
    @SerialName("auto_connect_on_boot") val autoConnectOnBoot: Boolean = false,
    @SerialName("biometric_lock") val biometricLock: Boolean = false,
    @SerialName("bypass_domains") val bypassDomains: List<String> = emptyList(),
    @SerialName("split_tunnel_mode") val splitTunnelMode: String = SplitTunnelMode.BYPASS_SELECTED.wireName,
    @SerialName("split_packages") val splitPackages: List<String> = emptyList(),
    val theme: String = ThemePreference.SYSTEM.wireName,
    val language: String = AppLanguage.SYSTEM.code,
    @SerialName("glass_mode") val glassMode: String = GlassMode.SOFT.wireName,
    @SerialName("glass_enabled") val glassEnabled: Boolean? = null,
    @SerialName("wifi_profile_id") val wifiProfileId: String? = null,
    @SerialName("cellular_profile_id") val cellularProfileId: String? = null,
)

@Serializable
data class ConnectionProfile(
    val id: String,
    val name: String,
    val settings: SettingsBackupPayload,
)

/** One finished tunnel session, shown in Settings > Connection history. */
@Serializable
data class SessionHistoryEntry(
    @SerialName("started_at_ms") val startedAtMs: Long,
    @SerialName("ended_at_ms") val endedAtMs: Long,
    @SerialName("bytes_rx") val bytesRx: Long = 0L,
    @SerialName("bytes_tx") val bytesTx: Long = 0L,
)

/** Payload carried inside a profile QR code. */
@Serializable
data class ProfileShare(
    val name: String,
    val settings: SettingsBackupPayload,
)

private const val MAX_SESSION_HISTORY = 30
const val MAX_CONNECTION_PROFILES = 12
private const val PROFILE_QR_PREFIX = "dpim-profile:1:"
private const val MAX_PROFILE_QR_CHARS = 2400

/** Characters that reorder text on screen and could disguise a scanned profile name. */
private val BIDI_CONTROLS = ('\u202A'..'\u202E') + ('\u2066'..'\u2069') + '\u200E' + '\u200F'

private const val BACKUP_SCHEMA_VERSION = 1
private const val MAX_BACKUP_JSON_CHARS = 512 * 1024
private val PACKAGE_NAME_REGEX = Regex("^[a-zA-Z0-9_]+(\\.[a-zA-Z0-9_]+)+$")
private val KNOWN_BACKUP_KEYS = setOf(
    "desync_mode",
    "chunk_size",
    "dns_addr",
    "enable_doh",
    "ipv4_only",
    "block_quic",
    "auto_connect_on_boot",
    "biometric_lock",
    "bypass_domains",
    "split_tunnel_mode",
    "split_packages",
    "theme",
    "language",
    "glass_mode",
    "glass_enabled",
    "wifi_profile_id",
    "cellular_profile_id",
)

sealed class SettingsImportException(
    message: String,
    cause: Throwable? = null,
) : IllegalArgumentException(message, cause) {
    class Empty : SettingsImportException("Settings JSON is empty")
    class TooLarge : SettingsImportException("Settings JSON exceeds maximum size")
    class InvalidJson(cause: Throwable? = null) : SettingsImportException("Invalid settings JSON", cause)
    class UnrecognizedFormat : SettingsImportException("Unrecognized settings backup format")
    class UnsupportedSchema(val version: Int? = null) : SettingsImportException(
        if (version != null) {
            "Unsupported backup schema version: $version"
        } else {
            "Invalid backup schema version"
        },
    )
    class InvalidDesyncMode(val value: String) : SettingsImportException("Unsupported desync mode: $value")
    class InvalidDns(val redactedValue: String) : SettingsImportException("Invalid DNS address: $redactedValue")
    class InvalidSplitMode(val value: String) : SettingsImportException("Unsupported split tunnel mode: $value")
    class InvalidTheme(val value: String) : SettingsImportException("Unsupported theme preference: $value")
    class InvalidLanguage(val value: String) : SettingsImportException("Unsupported language preference: $value")
    class EncryptedBackup : SettingsImportException("Encrypted backup: use encrypted import")
}

class SettingsRepository(private val context: Context) {
    private object Keys {
        val DESYNC_MODE = stringPreferencesKey("desync_mode")
        val CHUNK_SIZE = intPreferencesKey("chunk_size")
        val DNS_ADDR = stringPreferencesKey("dns_addr")
        val ENABLE_DOH = booleanPreferencesKey("enable_doh")
        val IPV4_ONLY = booleanPreferencesKey("ipv4_only")
        val BLOCK_QUIC = booleanPreferencesKey("block_quic")
        val AUTO_CONNECT_ON_BOOT = booleanPreferencesKey("auto_connect_on_boot")
        val BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")
        val BYPASS_DOMAINS = stringSetPreferencesKey("bypass_domains")
        val SPLIT_MODE = stringPreferencesKey("split_mode")
        val SPLIT_PACKAGES = stringSetPreferencesKey("split_packages")
        val THEME = stringPreferencesKey("theme")
        val LANGUAGE = stringPreferencesKey("language")
        val GLASS_MODE = stringPreferencesKey("glass_mode")
        val GLASS_ENABLED = booleanPreferencesKey("glass_enabled")
        val WIFI_PROFILE_ID = stringPreferencesKey("wifi_profile_id")
        val CELLULAR_PROFILE_ID = stringPreferencesKey("cellular_profile_id")
        val DISMISSED_UPDATE_VERSION = stringPreferencesKey("dismissed_update_version")
        val LAST_UPDATE_CHECK_EPOCH_MS = longPreferencesKey("last_update_check_epoch_ms")
        val CACHED_UPDATE_JSON = stringPreferencesKey("cached_update_json")
        val PROFILES_JSON = stringPreferencesKey("connection_profiles_json")
        val SESSION_HISTORY_JSON = stringPreferencesKey("session_history_json")
        val TRUSTED_WIFI_SSIDS = stringSetPreferencesKey("trusted_wifi_ssids")
    }

    /**
     * First-run glass default from device capability (weak hardware starts
     * with glass OFF so the UI does not jank; the user can enable it in
     * Settings). Computed lazily once and only consulted while no explicit
     * glass preference has been stored yet.
     */
    private val defaultGlassMode: GlassMode by lazy {
        DevicePerformance.recommendedDefaultGlassMode(context.applicationContext)
    }

    val settingsFlow: Flow<DpiMobileSettings> = context.vdpiDataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
            val mode = prefs[Keys.DESYNC_MODE]?.let { raw ->
                DesyncMode.entries.firstOrNull { it.wireName == raw }
            } ?: DesyncMode.COMBO

            val splitMode = SplitTunnelMode.fromWire(prefs[Keys.SPLIT_MODE])
            val theme = ThemePreference.fromWire(prefs[Keys.THEME])
            val language = AppLanguage.fromCode(prefs[Keys.LANGUAGE])
            if (cachedLanguage != language) {
                writeLanguageMirror(context, language)
            }
            val dnsAddr = prefs[Keys.DNS_ADDR]?.takeIf { it.isNotBlank() } ?: "1.1.1.1"
            val enableDoh = (prefs[Keys.ENABLE_DOH] ?: true) ||
                dnsAddr.trim().startsWith("https://", ignoreCase = true)

            DpiMobileSettings(
                desyncMode = mode,
                chunkSize = (prefs[Keys.CHUNK_SIZE] ?: 10).coerceIn(1, 64),
                dnsAddr = dnsAddr,
                enableDoh = enableDoh,
                ipv4Only = prefs[Keys.IPV4_ONLY] ?: false,
                blockQuic = prefs[Keys.BLOCK_QUIC] ?: true,
                autoConnectOnBoot = prefs[Keys.AUTO_CONNECT_ON_BOOT] ?: false,
                biometricLock = prefs[Keys.BIOMETRIC_LOCK] ?: false,
                bypassDomains = prefs[Keys.BYPASS_DOMAINS]?.sorted() ?: emptyList(),
                splitTunnelMode = splitMode,
                splitPackages = prefs[Keys.SPLIT_PACKAGES] ?: emptySet(),
                theme = theme,
                language = language,
                glassMode = prefs[Keys.GLASS_MODE]?.let { GlassMode.fromWire(it) }
                    ?: prefs[Keys.GLASS_ENABLED]?.let { if (it) GlassMode.SOFT else GlassMode.OFF }
                    ?: defaultGlassMode,
                wifiProfileId = prefs[Keys.WIFI_PROFILE_ID]?.takeIf { it.isNotBlank() },
                cellularProfileId = prefs[Keys.CELLULAR_PROFILE_ID]?.takeIf { it.isNotBlank() },
            )
        }

    suspend fun current(): DpiMobileSettings = settingsFlow.first()

    suspend fun setDesyncMode(mode: DesyncMode) {
        context.vdpiDataStore.edit { it[Keys.DESYNC_MODE] = mode.wireName }
    }

    suspend fun setChunkSize(size: Int) {
        context.vdpiDataStore.edit { it[Keys.CHUNK_SIZE] = size.coerceIn(1, 64) }
    }

    suspend fun setDnsAddr(addr: String) {
        val cleaned = addr.trim().ifEmpty { "1.1.1.1" }
        context.vdpiDataStore.edit { prefs ->
            prefs[Keys.DNS_ADDR] = cleaned
            if (cleaned.startsWith("https://", ignoreCase = true)) {
                prefs[Keys.ENABLE_DOH] = true
            }
        }
    }

    suspend fun setEnableDoh(enabled: Boolean) {
        context.vdpiDataStore.edit { prefs ->
            val currentDns = prefs[Keys.DNS_ADDR]?.trim().orEmpty()
            prefs[Keys.ENABLE_DOH] = enabled || currentDns.startsWith("https://", ignoreCase = true)
        }
    }

    suspend fun setIpv4Only(enabled: Boolean) {
        context.vdpiDataStore.edit { it[Keys.IPV4_ONLY] = enabled }
    }

    suspend fun setBlockQuic(enabled: Boolean) {
        context.vdpiDataStore.edit { it[Keys.BLOCK_QUIC] = enabled }
    }

    suspend fun setAutoConnectOnBoot(enabled: Boolean) {
        context.vdpiDataStore.edit { it[Keys.AUTO_CONNECT_ON_BOOT] = enabled }
    }

    suspend fun setBiometricLock(enabled: Boolean) {
        writeBiometricMirror(context, enabled)
        context.vdpiDataStore.edit { it[Keys.BIOMETRIC_LOCK] = enabled }
    }

    suspend fun addBypassDomain(domain: String) {
        val cleaned = domain.trim().lowercase(Locale.ROOT)
        if (cleaned.isEmpty()) return
        context.vdpiDataStore.edit { prefs ->
            val current = prefs[Keys.BYPASS_DOMAINS] ?: emptySet()
            prefs[Keys.BYPASS_DOMAINS] = current + cleaned
        }
    }

    suspend fun removeBypassDomain(domain: String) {
        context.vdpiDataStore.edit { prefs ->
            val current = prefs[Keys.BYPASS_DOMAINS] ?: emptySet()
            prefs[Keys.BYPASS_DOMAINS] = current - domain
        }
    }

    suspend fun setSplitTunnelMode(mode: SplitTunnelMode) {
        context.vdpiDataStore.edit { it[Keys.SPLIT_MODE] = mode.wireName }
    }

    suspend fun toggleSplitPackage(packageName: String) {
        context.vdpiDataStore.edit { prefs ->
            val current = prefs[Keys.SPLIT_PACKAGES] ?: emptySet()
            prefs[Keys.SPLIT_PACKAGES] = if (packageName in current) {
                current - packageName
            } else {
                current + packageName
            }
        }
    }

    suspend fun setSplitPackages(packages: Set<String>) {
        context.vdpiDataStore.edit { it[Keys.SPLIT_PACKAGES] = packages }
    }

    suspend fun clearSplitPackages() {
        context.vdpiDataStore.edit { it[Keys.SPLIT_PACKAGES] = emptySet() }
    }

    suspend fun setTheme(theme: ThemePreference) {
        context.vdpiDataStore.edit { it[Keys.THEME] = theme.wireName }
    }

    suspend fun setLanguage(language: AppLanguage) {
        writeLanguageMirror(context, language)
        context.vdpiDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setGlassMode(mode: GlassMode) {
        context.vdpiDataStore.edit {
            it[Keys.GLASS_MODE] = mode.wireName
            it[Keys.GLASS_ENABLED] = mode != GlassMode.OFF
        }
    }

    suspend fun setWifiProfileId(profileId: String?) {
        val cleaned = profileId?.trim()?.takeIf { it.isNotEmpty() }
        context.vdpiDataStore.edit { prefs ->
            if (cleaned == null) prefs.remove(Keys.WIFI_PROFILE_ID) else prefs[Keys.WIFI_PROFILE_ID] = cleaned
        }
    }

    suspend fun setCellularProfileId(profileId: String?) {
        val cleaned = profileId?.trim()?.takeIf { it.isNotEmpty() }
        context.vdpiDataStore.edit { prefs ->
            if (cleaned == null) prefs.remove(Keys.CELLULAR_PROFILE_ID) else prefs[Keys.CELLULAR_PROFILE_ID] = cleaned
        }
    }

    suspend fun applySettings(settings: DpiMobileSettings) {
        val cleanedDns = settings.dnsAddr.trim().ifEmpty { "1.1.1.1" }
        val normalizedEnableDoh = settings.enableDoh ||
            cleanedDns.startsWith("https://", ignoreCase = true)
        val cleanedDomains = settings.bypassDomains
            .map { sanitizeDomainInput(it) }
            .filter { isValidBypassDomain(it) }
            .toSet()
        writeLanguageMirror(context, settings.language)
        writeBiometricMirror(context, settings.biometricLock)
        context.vdpiDataStore.edit { prefs ->
            prefs[Keys.DESYNC_MODE] = settings.desyncMode.wireName
            prefs[Keys.CHUNK_SIZE] = settings.chunkSize.coerceIn(1, 64)
            prefs[Keys.DNS_ADDR] = cleanedDns
            prefs[Keys.ENABLE_DOH] = normalizedEnableDoh
            prefs[Keys.IPV4_ONLY] = settings.ipv4Only
            prefs[Keys.BLOCK_QUIC] = settings.blockQuic
            prefs[Keys.AUTO_CONNECT_ON_BOOT] = settings.autoConnectOnBoot
            prefs[Keys.BIOMETRIC_LOCK] = settings.biometricLock
            prefs[Keys.BYPASS_DOMAINS] = cleanedDomains
            prefs[Keys.SPLIT_MODE] = settings.splitTunnelMode.wireName
            prefs[Keys.SPLIT_PACKAGES] = settings.splitPackages
            prefs[Keys.THEME] = settings.theme.wireName
            prefs[Keys.LANGUAGE] = settings.language.code
            prefs[Keys.GLASS_MODE] = settings.glassMode.wireName
            prefs[Keys.GLASS_ENABLED] = settings.glassMode != GlassMode.OFF
            val wifiId = settings.wifiProfileId?.trim()?.takeIf { it.isNotEmpty() }
            if (wifiId == null) prefs.remove(Keys.WIFI_PROFILE_ID) else prefs[Keys.WIFI_PROFILE_ID] = wifiId
            val cellId = settings.cellularProfileId?.trim()?.takeIf { it.isNotEmpty() }
            if (cellId == null) prefs.remove(Keys.CELLULAR_PROFILE_ID) else prefs[Keys.CELLULAR_PROFILE_ID] = cellId
        }
    }

    val updateCacheFlow: Flow<UpdateCheckCache> = context.vdpiDataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs ->
            UpdateCheckCache(
                dismissedUpdateVersion = prefs[Keys.DISMISSED_UPDATE_VERSION].orEmpty(),
                lastUpdateCheckEpochMs = prefs[Keys.LAST_UPDATE_CHECK_EPOCH_MS] ?: 0L,
                cachedUpdateJson = prefs[Keys.CACHED_UPDATE_JSON].orEmpty(),
            )
        }

    suspend fun currentUpdateCache(): UpdateCheckCache = updateCacheFlow.first()

    suspend fun setDismissedUpdateVersion(version: String) {
        val normalized = UpdateChecker.normalizeVersionTag(version)
        context.vdpiDataStore.edit { prefs ->
            prefs[Keys.DISMISSED_UPDATE_VERSION] = normalized
        }
    }

    suspend fun recordUpdateCheckResult(epochMs: Long, cachedUpdate: ReleaseUpdateInfo?) {
        val encoded = if (cachedUpdate != null) {
            compactJson.encodeToString(ReleaseUpdateInfo.serializer(), cachedUpdate)
        } else {
            ""
        }
        context.vdpiDataStore.edit { prefs ->
            prefs[Keys.LAST_UPDATE_CHECK_EPOCH_MS] = epochMs.coerceAtLeast(0L)
            prefs[Keys.CACHED_UPDATE_JSON] = encoded
        }
    }

    /** Release notes JSON saved earlier for [version]; never that of another version. */
    suspend fun savedReleaseNotes(version: String): String? = withContext(Dispatchers.IO) {
        runCatching { releaseNotesFile(version).takeIf { it.isFile }?.readText() }.getOrNull()
    }

    suspend fun saveReleaseNotes(version: String, json: String) = withContext(Dispatchers.IO) {
        val target = releaseNotesFile(version)
        runCatching {
            target.parentFile?.deleteRecursively()
            target.parentFile?.mkdirs()
            target.writeText(json)
        }
        Unit
    }

    private fun releaseNotesFile(version: String) =
        File(File(context.filesDir, "release_notes"), "${UpdateChecker.safeVersionFileComponent(version)}.json")

    val profilesFlow: Flow<List<ConnectionProfile>> = context.vdpiDataStore.data
        .catch { err -> if (err is IOException) emit(emptyPreferences()) else throw err }
        .map { prefs -> decodeProfiles(prefs[Keys.PROFILES_JSON].orEmpty()) }

    /** Saves the current settings as a profile, replacing one with the same name. Returns false when the list is full. */
    suspend fun saveConnectionProfile(name: String): Boolean {
        val trimmed = name.trim().take(40)
        if (trimmed.isEmpty()) return true
        val snap = settingsToPayload(current())
        var saved = false
        context.vdpiDataStore.edit { prefs ->
            val others = decodeProfiles(prefs[Keys.PROFILES_JSON].orEmpty())
                .filterNot { it.name.equals(trimmed, ignoreCase = true) }
            val added = ConnectionProfile(id = java.util.UUID.randomUUID().toString(), name = trimmed, settings = snap)
            val list = prependProfile(others, added)
            saved = list != null
            if (list != null) prefs[Keys.PROFILES_JSON] = encodeProfiles(list)
        }
        return saved
    }

    suspend fun deleteConnectionProfile(id: String) {
        context.vdpiDataStore.edit { prefs ->
            val list = decodeProfiles(prefs[Keys.PROFILES_JSON].orEmpty()).filterNot { it.id == id }
            prefs[Keys.PROFILES_JSON] = compactJson.encodeToString(kotlinx.serialization.builtins.ListSerializer(ConnectionProfile.serializer()), list)
            if (prefs[Keys.WIFI_PROFILE_ID] == id) prefs.remove(Keys.WIFI_PROFILE_ID)
            if (prefs[Keys.CELLULAR_PROFILE_ID] == id) prefs.remove(Keys.CELLULAR_PROFILE_ID)
        }
    }

    suspend fun renameConnectionProfile(id: String, name: String) {
        val trimmed = name.trim().take(40)
        if (trimmed.isEmpty()) return
        context.vdpiDataStore.edit { prefs ->
            val list = decodeProfiles(prefs[Keys.PROFILES_JSON].orEmpty()).map { if (it.id == id) it.copy(name = trimmed) else it }
            prefs[Keys.PROFILES_JSON] = compactJson.encodeToString(kotlinx.serialization.builtins.ListSerializer(ConnectionProfile.serializer()), list)
        }
    }

    /** Returns false when the profile list is full. */
    suspend fun duplicateConnectionProfile(id: String): Boolean {
        var saved = true
        context.vdpiDataStore.edit { prefs ->
            val src = decodeProfiles(prefs[Keys.PROFILES_JSON].orEmpty())
            val p = src.firstOrNull { it.id == id } ?: return@edit
            val copy = p.copy(id = java.util.UUID.randomUUID().toString(), name = (p.name + " copy").take(40))
            val list = prependProfile(src, copy)
            saved = list != null
            if (list != null) prefs[Keys.PROFILES_JSON] = encodeProfiles(list)
        }
        return saved
    }

    suspend fun updateConnectionProfile(id: String): Boolean {
        val snap = settingsToPayload(current())
        var updated = false
        context.vdpiDataStore.edit { prefs ->
            val list = decodeProfiles(prefs[Keys.PROFILES_JSON].orEmpty()).map { p ->
                if (p.id == id) {
                    updated = true
                    p.copy(settings = snap)
                } else {
                    p
                }
            }
            if (updated) {
                prefs[Keys.PROFILES_JSON] = compactJson.encodeToString(kotlinx.serialization.builtins.ListSerializer(ConnectionProfile.serializer()), list)
            }
        }
        return updated
    }

    suspend fun getConnectionProfileSettings(id: String): DpiMobileSettings? {
        val profile = decodeProfiles(context.vdpiDataStore.data.first()[Keys.PROFILES_JSON].orEmpty()).firstOrNull { it.id == id } ?: return null
        val parsed = payloadToSettings(profile.settings) ?: return null
        val currentSettings = current()
        // Only apply tunnel/network fields from a connection profile; preserve
        // device security and UI preferences (biometricLock, autoConnectOnBoot,
        // theme, language, glassMode) so switching profiles never weakens lock
        // protection or resets appearance.
        return currentSettings.copy(
            desyncMode = parsed.desyncMode,
            chunkSize = parsed.chunkSize,
            dnsAddr = parsed.dnsAddr,
            enableDoh = parsed.enableDoh,
            ipv4Only = parsed.ipv4Only,
            blockQuic = parsed.blockQuic,
            bypassDomains = parsed.bypassDomains,
            splitTunnelMode = parsed.splitTunnelMode,
            splitPackages = parsed.splitPackages,
        )
    }

    val sessionHistoryFlow: Flow<List<SessionHistoryEntry>> = context.vdpiDataStore.data
        .catch { err -> if (err is IOException) emit(emptyPreferences()) else throw err }
        .map { prefs -> decodeSessionHistory(prefs[Keys.SESSION_HISTORY_JSON].orEmpty()) }

    suspend fun appendSessionHistory(entry: SessionHistoryEntry) {
        context.vdpiDataStore.edit { prefs ->
            val list = listOf(entry) + decodeSessionHistory(prefs[Keys.SESSION_HISTORY_JSON].orEmpty())
            prefs[Keys.SESSION_HISTORY_JSON] = compactJson.encodeToString(
                kotlinx.serialization.builtins.ListSerializer(SessionHistoryEntry.serializer()),
                list.take(MAX_SESSION_HISTORY),
            )
        }
    }

    suspend fun clearSessionHistory() {
        context.vdpiDataStore.edit { prefs -> prefs.remove(Keys.SESSION_HISTORY_JSON) }
    }

    val trustedWifiFlow: Flow<Set<String>> = context.vdpiDataStore.data
        .catch { err -> if (err is IOException) emit(emptyPreferences()) else throw err }
        .map { prefs -> prefs[Keys.TRUSTED_WIFI_SSIDS].orEmpty() }

    /** Trusted Wi-Fi names stay on the device: they are not part of backups, profiles or diagnostics. */
    suspend fun addTrustedWifi(ssid: String) {
        context.vdpiDataStore.edit { prefs ->
            prefs[Keys.TRUSTED_WIFI_SSIDS] = prefs[Keys.TRUSTED_WIFI_SSIDS].orEmpty() + ssid
        }
    }

    suspend fun removeTrustedWifi(ssid: String) {
        context.vdpiDataStore.edit { prefs ->
            prefs[Keys.TRUSTED_WIFI_SSIDS] = prefs[Keys.TRUSTED_WIFI_SSIDS].orEmpty() - ssid
        }
    }

    /**
     * Saves a profile received from a QR code. Name collisions get a numeric suffix instead of overwriting.
     * Returns false when the profile list is full.
     */
    suspend fun importConnectionProfile(name: String, payload: SettingsBackupPayload): Boolean {
        val base = name.trim().take(40).ifEmpty { "Profile" }
        var saved = false
        context.vdpiDataStore.edit { prefs ->
            val list = decodeProfiles(prefs[Keys.PROFILES_JSON].orEmpty())
            var candidate = base
            var n = 2
            while (list.any { it.name.equals(candidate, ignoreCase = true) }) {
                candidate = "${base.take(36)} $n"
                n++
            }
            val added = ConnectionProfile(id = java.util.UUID.randomUUID().toString(), name = candidate, settings = payload)
            val updated = prependProfile(list, added)
            saved = updated != null
            if (updated != null) prefs[Keys.PROFILES_JSON] = encodeProfiles(updated)
        }
        return saved
    }

    suspend fun applyConnectionProfile(id: String): Boolean {
        val settings = getConnectionProfileSettings(id) ?: return false
        applySettings(settings)
        return true
    }

    fun decodeCachedUpdate(raw: String): ReleaseUpdateInfo? =
        Companion.decodeCachedUpdate(raw)

    fun exportSettingsJson(settings: DpiMobileSettings): String =
        Companion.exportSettingsJson(settings)

    fun parseSettingsJson(raw: String): Result<DpiMobileSettings> =
        Companion.parseSettingsJson(raw)

    companion object {
        private const val LANGUAGE_MIRROR_PREFS = "vdpi_language_mirror"
        private const val LANGUAGE_MIRROR_KEY = "language"
        private const val BIOMETRIC_MIRROR_KEY = "biometric_lock"
        private const val BIOMETRIC_DEBUG_KEY = "biometric_debug"

        @Volatile
        private var cachedLanguage: AppLanguage? = null

        fun readLanguageSync(context: Context): AppLanguage {
            cachedLanguage?.let { return it }
            val appContext = context.applicationContext ?: context
            val raw = runCatching {
                appContext.getSharedPreferences(LANGUAGE_MIRROR_PREFS, Context.MODE_PRIVATE)
                    .getString(LANGUAGE_MIRROR_KEY, null)
            }.getOrNull()
            return AppLanguage.fromCode(raw).also { cachedLanguage = it }
        }

        /**
         * Synchronous mirror of the biometric-lock flag (same prefs file as the
         * language mirror). MainActivity reads it in onCreate so the UI starts
         * locked before the async DataStore value arrives; the DataStore value
         * remains authoritative and re-unlocks if the mirror is stale.
         */
        fun readBiometricLockSync(context: Context): Boolean {
            val appContext = context.applicationContext ?: context
            return runCatching {
                appContext.getSharedPreferences(LANGUAGE_MIRROR_PREFS, Context.MODE_PRIVATE)
                    .getBoolean(BIOMETRIC_MIRROR_KEY, false)
            }.getOrDefault(false)
        }

        internal fun writeBiometricMirror(context: Context, enabled: Boolean) {
            val appContext = context.applicationContext ?: context
            runCatching {
                appContext.getSharedPreferences(LANGUAGE_MIRROR_PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(BIOMETRIC_MIRROR_KEY, enabled)
                    .apply()
            }
        }

        /** Last biometric-lock diagnostic snapshot (canAuthenticate/prompt codes). */
        fun readBiometricDebug(context: Context): String {
            val appContext = context.applicationContext ?: context
            return runCatching {
                appContext.getSharedPreferences(LANGUAGE_MIRROR_PREFS, Context.MODE_PRIVATE)
                    .getString(BIOMETRIC_DEBUG_KEY, null)
            }.getOrNull().orEmpty()
        }

        internal fun writeBiometricDebug(context: Context, info: String) {
            val appContext = context.applicationContext ?: context
            runCatching {
                appContext.getSharedPreferences(LANGUAGE_MIRROR_PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putString(BIOMETRIC_DEBUG_KEY, info)
                    .apply()
            }
        }

        internal fun writeLanguageMirror(context: Context, language: AppLanguage) {
            cachedLanguage = language
            val appContext = context.applicationContext ?: context
            runCatching {
                appContext.getSharedPreferences(LANGUAGE_MIRROR_PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putString(LANGUAGE_MIRROR_KEY, language.code)
                    .apply()
            }
        }

        fun resolveStrings(context: Context): DpiMobileStrings {
            val language = readLanguageSync(context)
            if (language != AppLanguage.SYSTEM) {
                return DpiMobileStrings.resolve(language, context = context)
            }
            val systemLocale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                runCatching {
                    val appContext = context.applicationContext ?: context
                    val localeManager = appContext.getSystemService(LocaleManager::class.java)
                    if (localeManager != null && localeManager.applicationLocales.isEmpty) {
                        localeManager.systemLocales
                            .takeIf { !it.isEmpty }
                            ?.get(0)
                    } else {
                        null
                    }
                }.getOrNull()
            } else {
                null
            }
            val locale = systemLocale
                ?: context.resources?.configuration?.locales
                    ?.takeIf { !it.isEmpty }
                    ?.get(0)
                ?: Locale.getDefault()
            return DpiMobileStrings.resolve(language, locale, context)
        }

        private val backupJson = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            prettyPrint = true
        }

        private val compactJson = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

        private fun redactDnsInputForError(raw: String): String {
            val trimmed = raw.trim()
            if (trimmed.contains("https://", ignoreCase = true)) {
                val lower = trimmed.lowercase(Locale.ROOT)
                if (!lower.startsWith("https://")) return "https://<redacted>"
                val parsed = runCatching { URI(trimmed) }.getOrNull()
                val host = parsed?.host?.takeIf { it.isNotBlank() && parsed.userInfo == null }
                val portSuffix = parsed?.port?.takeIf { it in 1..65535 }?.let { ":$it" }.orEmpty()
                return if (host != null) "https://$host$portSuffix/<redacted>" else "https://<redacted>"
            }
            if (trimmed.contains("http://", ignoreCase = true)) {
                return "http://<redacted>"
            }
            return trimmed.ifEmpty { "<empty>" }
        }

        fun decodeCachedUpdate(raw: String): ReleaseUpdateInfo? {
            if (raw.isBlank()) return null
            return runCatching {
                compactJson.decodeFromString(ReleaseUpdateInfo.serializer(), raw)
            }.getOrNull()
        }

        fun decodeProfiles(raw: String): List<ConnectionProfile> {
            if (raw.isBlank()) return emptyList()
            return runCatching {
                compactJson.decodeFromString(kotlinx.serialization.builtins.ListSerializer(ConnectionProfile.serializer()), raw)
            }.getOrDefault(emptyList())
        }

        fun decodeSessionHistory(raw: String): List<SessionHistoryEntry> {
            if (raw.isBlank()) return emptyList()
            return runCatching {
                compactJson.decodeFromString(kotlinx.serialization.builtins.ListSerializer(SessionHistoryEntry.serializer()), raw)
            }.getOrDefault(emptyList())
        }

        /** Serializes a profile for QR. Returns null when the result would not fit in a single QR code. */
        fun encodeProfileForQr(profile: ConnectionProfile): String? {
            val text = PROFILE_QR_PREFIX + compactJson.encodeToString(
                ProfileShare.serializer(),
                ProfileShare(name = profile.name, settings = tunnelFieldsOnly(profile.settings)),
            )
            return text.takeIf { it.length <= MAX_PROFILE_QR_CHARS }
        }

        /** Parses text scanned from a profile QR code. Validates the settings before returning them. */
        fun parseProfileQr(raw: String): Result<ProfileShare> = runCatching {
            require(raw.length <= MAX_PROFILE_QR_CHARS) { "Profile QR too large" }
            require(raw.startsWith(PROFILE_QR_PREFIX)) { "Not a DPI Mobile profile" }
            val share = compactJson.decodeFromString(ProfileShare.serializer(), raw.removePrefix(PROFILE_QR_PREFIX))
            // The code comes from outside the app: keep only cleaned tunnel settings and a plain one-line name.
            val settings = requireNotNull(payloadToSettings(share.settings)) { "Invalid profile settings" }
            ProfileShare(
                name = share.name.filterNot { it.isISOControl() || it in BIDI_CONTROLS }.trim(),
                settings = tunnelFieldsOnly(settingsToPayload(settings)),
            )
        }

        /** Drops device preferences such as the app lock, language and per-network profiles. */
        private fun tunnelFieldsOnly(payload: SettingsBackupPayload) = SettingsBackupPayload(
            version = payload.version,
            desyncMode = payload.desyncMode,
            chunkSize = payload.chunkSize,
            dnsAddr = payload.dnsAddr,
            enableDoh = payload.enableDoh,
            ipv4Only = payload.ipv4Only,
            blockQuic = payload.blockQuic,
            bypassDomains = payload.bypassDomains,
            splitTunnelMode = payload.splitTunnelMode,
            splitPackages = payload.splitPackages,
        )

        /** Puts [added] first, or returns null when the list is full, so no saved profile is dropped silently. */
        internal fun prependProfile(
            existing: List<ConnectionProfile>,
            added: ConnectionProfile,
        ): List<ConnectionProfile>? =
            if (existing.size >= MAX_CONNECTION_PROFILES) null else listOf(added) + existing

        private fun encodeProfiles(list: List<ConnectionProfile>): String =
            compactJson.encodeToString(kotlinx.serialization.builtins.ListSerializer(ConnectionProfile.serializer()), list)

        fun settingsToPayload(settings: DpiMobileSettings): SettingsBackupPayload {
            val cleanedDns = settings.dnsAddr.trim().takeIf { isValidDnsInput(it) } ?: "1.1.1.1"
            return SettingsBackupPayload(
                version = BACKUP_SCHEMA_VERSION,
                desyncMode = settings.desyncMode.wireName,
                chunkSize = settings.chunkSize.coerceIn(1, 64),
                dnsAddr = cleanedDns,
                enableDoh = settings.enableDoh || cleanedDns.startsWith("https://", ignoreCase = true),
                ipv4Only = settings.ipv4Only,
                blockQuic = settings.blockQuic,
                autoConnectOnBoot = settings.autoConnectOnBoot,
                biometricLock = settings.biometricLock,
                bypassDomains = settings.bypassDomains.map { sanitizeDomainInput(it) }.filter { isValidBypassDomain(it) }.distinct().sorted(),
                splitTunnelMode = settings.splitTunnelMode.wireName,
                splitPackages = settings.splitPackages.map { it.trim() }.filter { PACKAGE_NAME_REGEX.matches(it) }.distinct().sorted(),
                theme = settings.theme.wireName,
                language = settings.language.code,
                glassMode = settings.glassMode.wireName,
                glassEnabled = settings.glassMode != GlassMode.OFF,
                wifiProfileId = settings.wifiProfileId?.trim()?.takeIf { it.isNotEmpty() },
                cellularProfileId = settings.cellularProfileId?.trim()?.takeIf { it.isNotEmpty() },
            )
        }

        fun payloadToSettings(payload: SettingsBackupPayload): DpiMobileSettings? = runCatching {
            val desyncMode = DesyncMode.entries.firstOrNull { it.wireName.equals(payload.desyncMode.trim(), true) || it.name.equals(payload.desyncMode.trim(), true) } ?: return@runCatching null
            val dns = payload.dnsAddr.trim()
            if (!isValidDnsInput(dns)) return@runCatching null
            val splitMode = SplitTunnelMode.entries.firstOrNull { it.wireName.equals(payload.splitTunnelMode.trim(), true) || it.name.equals(payload.splitTunnelMode.trim(), true) } ?: return@runCatching null
            DpiMobileSettings(
                desyncMode = desyncMode,
                chunkSize = payload.chunkSize.coerceIn(1, 64),
                dnsAddr = dns,
                enableDoh = payload.enableDoh || dns.startsWith("https://", ignoreCase = true),
                ipv4Only = payload.ipv4Only,
                blockQuic = payload.blockQuic,
                autoConnectOnBoot = payload.autoConnectOnBoot,
                biometricLock = payload.biometricLock,
                bypassDomains = payload.bypassDomains.map { sanitizeDomainInput(it) }.filter { isValidBypassDomain(it) }.distinct().sorted(),
                splitTunnelMode = splitMode,
                splitPackages = payload.splitPackages.map { it.trim() }.filter { PACKAGE_NAME_REGEX.matches(it) }.distinct().sorted().toSet(),
                theme = ThemePreference.fromWire(payload.theme),
                language = AppLanguage.fromCode(payload.language),
                glassMode = GlassMode.fromWire(payload.glassMode).let { m -> if (payload.glassEnabled == false && payload.glassMode == GlassMode.SOFT.wireName) GlassMode.OFF else m },
                wifiProfileId = payload.wifiProfileId?.trim()?.takeIf { it.isNotEmpty() },
                cellularProfileId = payload.cellularProfileId?.trim()?.takeIf { it.isNotEmpty() },
            )
        }.getOrNull()

        /**
         * Compares only the tunnel/network fields of two payloads so active
         * profile detection stays stable when UI/security preferences change.
         */
        fun tunnelMatches(a: SettingsBackupPayload, b: SettingsBackupPayload): Boolean =
            a.desyncMode.equals(b.desyncMode, ignoreCase = true) &&
                a.chunkSize == b.chunkSize &&
                a.dnsAddr.trim() == b.dnsAddr.trim() &&
                a.enableDoh == b.enableDoh &&
                a.ipv4Only == b.ipv4Only &&
                a.blockQuic == b.blockQuic &&
                a.bypassDomains == b.bypassDomains &&
                a.splitTunnelMode.equals(b.splitTunnelMode, ignoreCase = true) &&
                a.splitPackages == b.splitPackages

        fun autoProfileIdForTransport(
            settings: DpiMobileSettings,
            isWifi: Boolean,
            isCellular: Boolean,
        ): String? = when {
            isWifi -> settings.wifiProfileId?.takeIf { it.isNotBlank() }
            isCellular -> settings.cellularProfileId?.takeIf { it.isNotBlank() }
            else -> null
        }

        fun isEncryptedBackupEnvelope(raw: String): Boolean {
            if (raw.length > MAX_BACKUP_JSON_CHARS) return false
            val obj = runCatching {
                compactJson.decodeFromString(kotlinx.serialization.json.JsonObject.serializer(), raw.trim())
            }.getOrNull() ?: return false
            return obj["dpim_enc"] != null
        }

        private const val ENCRYPTED_BACKUP_VERSION_V1 = 1
        private const val ENCRYPTED_BACKUP_VERSION_V2 = 2
        private const val PBKDF2_ITERATIONS_V1 = 120_000
        private const val PBKDF2_ITERATIONS_V2 = 600_000
        private const val PBKDF2_MIN_ITERATIONS = 120_000
        private const val PBKDF2_MAX_ITERATIONS = 2_000_000

        private fun deriveKey(password: CharArray, salt: ByteArray, iterations: Int): SecretKeySpec {
            val spec = PBEKeySpec(password, salt, iterations, 256)
            var bytes: ByteArray? = null
            return try {
                bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
                SecretKeySpec(bytes, "AES")
            } finally {
                spec.clearPassword()
                password.fill('\u0000')
                bytes?.fill(0)
            }
        }

        private fun buildV2Aad(iterations: Int, saltB64: String, ivB64: String): ByteArray =
            "dpim_enc=2;iter=$iterations;salt=$saltB64;iv=$ivB64".toByteArray(Charsets.UTF_8)

        fun exportEncryptedSettingsJson(settings: DpiMobileSettings, password: String): String {
            val plain = exportSettingsJson(settings).toByteArray(Charsets.UTF_8)
            val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
            val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
            val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
            val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
            val enc = try {
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                val key = deriveKey(password.toCharArray(), salt, PBKDF2_ITERATIONS_V2)
                cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
                cipher.updateAAD(buildV2Aad(PBKDF2_ITERATIONS_V2, saltB64, ivB64))
                cipher.doFinal(plain)
            } finally {
                plain.fill(0)
            }
            val obj = kotlinx.serialization.json.buildJsonObject {
                put("dpim_enc", kotlinx.serialization.json.JsonPrimitive(ENCRYPTED_BACKUP_VERSION_V2))
                put("iter", kotlinx.serialization.json.JsonPrimitive(PBKDF2_ITERATIONS_V2))
                put("salt", kotlinx.serialization.json.JsonPrimitive(saltB64))
                put("iv", kotlinx.serialization.json.JsonPrimitive(ivB64))
                put("data", kotlinx.serialization.json.JsonPrimitive(Base64.encodeToString(enc, Base64.NO_WRAP)))
            }
            return compactJson.encodeToString(kotlinx.serialization.json.JsonObject.serializer(), obj)
        }

        fun parseEncryptedSettingsJson(raw: String, password: String): Result<DpiMobileSettings> = runCatching {
            if (raw.length > MAX_BACKUP_JSON_CHARS) {
                throw SettingsImportException.TooLarge()
            }
            val obj = compactJson.decodeFromString(kotlinx.serialization.json.JsonObject.serializer(), raw.trim())
            val encVer = (obj["dpim_enc"] as? kotlinx.serialization.json.JsonPrimitive)?.content?.toIntOrNull()
                ?: throw SettingsImportException.UnrecognizedFormat()
            if (encVer != ENCRYPTED_BACKUP_VERSION_V1 && encVer != ENCRYPTED_BACKUP_VERSION_V2) {
                throw SettingsImportException.UnsupportedSchema(encVer)
            }
            val saltStr = (obj["salt"] as? kotlinx.serialization.json.JsonPrimitive)?.takeIf { it.isString }?.content
                ?: throw SettingsImportException.UnrecognizedFormat()
            val ivStr = (obj["iv"] as? kotlinx.serialization.json.JsonPrimitive)?.takeIf { it.isString }?.content
                ?: throw SettingsImportException.UnrecognizedFormat()
            val dataStr = (obj["data"] as? kotlinx.serialization.json.JsonPrimitive)?.takeIf { it.isString }?.content
                ?: throw SettingsImportException.UnrecognizedFormat()
            val salt = Base64.decode(saltStr, Base64.DEFAULT)
            val iv = Base64.decode(ivStr, Base64.DEFAULT)
            val data = Base64.decode(dataStr, Base64.DEFAULT)
            if (salt.size != 16 || iv.size != 12 || data.size < 16) {
                throw SettingsImportException.UnrecognizedFormat()
            }
            val iterations = if (encVer == ENCRYPTED_BACKUP_VERSION_V2) {
                val parsedIter = (obj["iter"] as? kotlinx.serialization.json.JsonPrimitive)?.content?.toIntOrNull()
                    ?: PBKDF2_ITERATIONS_V2
                if (parsedIter !in PBKDF2_MIN_ITERATIONS..PBKDF2_MAX_ITERATIONS) {
                    throw SettingsImportException.UnrecognizedFormat()
                }
                parsedIter
            } else {
                PBKDF2_ITERATIONS_V1
            }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val key = deriveKey(password.toCharArray(), salt, iterations)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            if (encVer == ENCRYPTED_BACKUP_VERSION_V2) {
                cipher.updateAAD(buildV2Aad(iterations, saltStr, ivStr))
            }
            val plainBytes = cipher.doFinal(data)
            val plain = try {
                plainBytes.toString(Charsets.UTF_8)
            } finally {
                plainBytes.fill(0)
            }
            parseSettingsJson(plain).getOrThrow()
        }

        fun exportSettingsJson(settings: DpiMobileSettings): String {
            val cleanedDns = settings.dnsAddr.trim().takeIf { isValidDnsInput(it) } ?: "1.1.1.1"
            val cleanedDomains = settings.bypassDomains
                .map { sanitizeDomainInput(it) }
                .filter { isValidBypassDomain(it) }
                .distinct()
                .sorted()
            val cleanedPackages = settings.splitPackages
                .map { it.trim() }
                .filter { PACKAGE_NAME_REGEX.matches(it) }
                .distinct()
                .sorted()

            val payload = SettingsBackupPayload(
                version = BACKUP_SCHEMA_VERSION,
                desyncMode = settings.desyncMode.wireName,
                chunkSize = settings.chunkSize.coerceIn(1, 64),
                dnsAddr = cleanedDns,
                enableDoh = settings.enableDoh || cleanedDns.startsWith("https://", ignoreCase = true),
                ipv4Only = settings.ipv4Only,
                blockQuic = settings.blockQuic,
                autoConnectOnBoot = settings.autoConnectOnBoot,
                biometricLock = settings.biometricLock,
                bypassDomains = cleanedDomains,
                splitTunnelMode = settings.splitTunnelMode.wireName,
                splitPackages = cleanedPackages,
                theme = settings.theme.wireName,
                language = settings.language.code,
                glassMode = settings.glassMode.wireName,
                glassEnabled = settings.glassMode != GlassMode.OFF,
            )
            return backupJson.encodeToString(SettingsBackupPayload.serializer(), payload)
        }

        fun parseSettingsJson(raw: String): Result<DpiMobileSettings> = runCatching {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) throw SettingsImportException.Empty()
            if (trimmed.length > MAX_BACKUP_JSON_CHARS) throw SettingsImportException.TooLarge()

            val element = try {
                backupJson.parseToJsonElement(trimmed)
            } catch (e: SerializationException) {
                throw SettingsImportException.InvalidJson(e)
            } catch (e: IllegalArgumentException) {
                throw SettingsImportException.InvalidJson(e)
            }
            val obj = element as? JsonObject
                ?: throw SettingsImportException.InvalidJson()

            if (obj["dpim_enc"] != null) throw SettingsImportException.EncryptedBackup()
            val hasKnownKey = obj.keys.any { it in KNOWN_BACKUP_KEYS }
            if (!hasKnownKey) throw SettingsImportException.UnrecognizedFormat()

            obj["version"]?.let { versionElem ->
                val ver = (versionElem as? JsonPrimitive)?.takeIf { !it.isString }?.intOrNull
                    ?: throw SettingsImportException.UnsupportedSchema(version = null)
                if (ver !in 1..BACKUP_SCHEMA_VERSION) {
                    throw SettingsImportException.UnsupportedSchema(version = ver)
                }
            }

            val payload = try {
                backupJson.decodeFromJsonElement(SettingsBackupPayload.serializer(), obj)
            } catch (e: SerializationException) {
                throw SettingsImportException.InvalidJson(e)
            } catch (e: IllegalArgumentException) {
                throw SettingsImportException.InvalidJson(e)
            }

            val modeKey = payload.desyncMode.trim()
            val desyncMode = DesyncMode.entries.firstOrNull {
                it.wireName.equals(modeKey, ignoreCase = true) ||
                    it.name.equals(modeKey, ignoreCase = true)
            } ?: throw SettingsImportException.InvalidDesyncMode(modeKey)

            val dns = payload.dnsAddr.trim()
            if (!isValidDnsInput(dns)) {
                throw SettingsImportException.InvalidDns(redactDnsInputForError(payload.dnsAddr))
            }
            val normalizedEnableDoh = payload.enableDoh ||
                dns.startsWith("https://", ignoreCase = true)

            val splitModeKey = payload.splitTunnelMode.trim()
            val splitMode = SplitTunnelMode.entries.firstOrNull {
                it.wireName.equals(splitModeKey, ignoreCase = true) ||
                    it.name.equals(splitModeKey, ignoreCase = true)
            } ?: throw SettingsImportException.InvalidSplitMode(splitModeKey)

            val sanitizedDomains = payload.bypassDomains
                .map { sanitizeDomainInput(it) }
                .filter { isValidBypassDomain(it) }
                .distinct()
                .sorted()

            val sanitizedPackages = payload.splitPackages
                .map { it.trim() }
                .filter { PACKAGE_NAME_REGEX.matches(it) }
                .toSet()

            val themeKey = payload.theme.trim()
            val theme = ThemePreference.entries.firstOrNull {
                it.wireName.equals(themeKey, ignoreCase = true) ||
                    it.name.equals(themeKey, ignoreCase = true)
            } ?: throw SettingsImportException.InvalidTheme(themeKey)

            val langKey = payload.language.trim()
            val language = AppLanguage.entries.firstOrNull {
                it.code.equals(langKey, ignoreCase = true) ||
                    it.name.equals(langKey, ignoreCase = true)
            } ?: throw SettingsImportException.InvalidLanguage(langKey)

            DpiMobileSettings(
                desyncMode = desyncMode,
                chunkSize = payload.chunkSize.coerceIn(1, 64),
                dnsAddr = dns,
                enableDoh = normalizedEnableDoh,
                ipv4Only = payload.ipv4Only,
                blockQuic = payload.blockQuic,
                autoConnectOnBoot = payload.autoConnectOnBoot,
                biometricLock = payload.biometricLock,
                bypassDomains = sanitizedDomains,
                splitTunnelMode = splitMode,
                splitPackages = sanitizedPackages,
                theme = theme,
                language = language,
                glassMode = GlassMode.fromWire(payload.glassMode).let { m ->
                    if (payload.glassEnabled == false && payload.glassMode == GlassMode.SOFT.wireName) GlassMode.OFF else m
                },
            )
        }
    }
}

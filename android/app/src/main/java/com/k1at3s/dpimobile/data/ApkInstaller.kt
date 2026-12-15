package com.k1at3s.dpimobile.data

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import java.io.File
import java.security.MessageDigest

enum class InstallLaunchResult {
    LAUNCHED_INSTALLER,
    NEEDS_UNKNOWN_SOURCES_PERMISSION,
    APK_MISSING,
    LAUNCH_FAILED,
}

object ApkInstaller {
    private const val APK_MIME_TYPE = "application/vnd.android.package-archive"

    fun canRequestPackageInstalls(context: Context): Boolean =
        runCatching { context.packageManager.canRequestPackageInstalls() }.getOrDefault(false)

    fun openUnknownSourcesSettings(context: Context): Boolean = runCatching {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}"),
        ).apply {
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    @Suppress("DEPRECATION")
    private fun signingCertDigests(info: PackageInfo): List<ByteArray> {
        val sigs: Array<Signature> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo ?: return emptyList()
            if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo.signingCertificateHistory
            } ?: return emptyList()
        } else {
            info.signatures ?: return emptyList()
        }
        return sigs.map { sig ->
            MessageDigest.getInstance("SHA-256").digest(sig.toByteArray())
        }
    }

    /**
     * Verifies that the downloaded APK has the exact same packageName and
     * signing certificate as the installed app, and strictly upgrades versionCode.
     */
    @Suppress("DEPRECATION")
    internal fun verifyApkIdentity(context: Context, apkFile: File): Boolean = runCatching {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }
        val installedInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            pm.getPackageInfo(context.packageName, flags)
        }
        val archiveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
        } ?: return@runCatching false

        if (archiveInfo.packageName != context.packageName) return@runCatching false
        val installedCode = PackageInfoCompat.getLongVersionCode(installedInfo)
        val archiveCode = PackageInfoCompat.getLongVersionCode(archiveInfo)
        if (archiveCode <= installedCode) return@runCatching false

        val installedDigests = signingCertDigests(installedInfo)
        val archiveDigests = signingCertDigests(archiveInfo)
        if (installedDigests.isEmpty() || archiveDigests.isEmpty()) return@runCatching false

        archiveDigests.any { candidate ->
            installedDigests.any { trusted -> MessageDigest.isEqual(candidate, trusted) }
        }
    }.getOrDefault(false)

    fun installApk(context: Context, apkFile: File): InstallLaunchResult {
        if (!apkFile.isFile || apkFile.length() <= 0L) {
            return InstallLaunchResult.APK_MISSING
        }

        if (!verifyApkIdentity(context, apkFile)) {
            runCatching { apkFile.delete() }
            return InstallLaunchResult.LAUNCH_FAILED
        }

        if (!canRequestPackageInstalls(context)) {
            return if (openUnknownSourcesSettings(context)) {
                InstallLaunchResult.NEEDS_UNKNOWN_SOURCES_PERMISSION
            } else {
                InstallLaunchResult.LAUNCH_FAILED
            }
        }

        val apkUri = runCatching {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile,
            )
        }.getOrElse {
            return InstallLaunchResult.LAUNCH_FAILED
        }

        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, APK_MIME_TYPE)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return runCatching {
            context.startActivity(installIntent)
            InstallLaunchResult.LAUNCHED_INSTALLER
        }.getOrElse {
            InstallLaunchResult.LAUNCH_FAILED
        }
    }
}

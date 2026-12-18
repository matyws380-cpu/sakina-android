package com.example.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import java.io.File

/**
 * Abstraction for app updates so Play builds route through external release / Play Store UI
 * cleanly without REQUEST_INSTALL_PACKAGES, while self-hosted builds can verify and hand off APKs.
 */
interface AppUpdateCoordinator {
  val supportsDirectApkInstall: Boolean

  fun openUpdateReleasePage(context: Context, releaseUrl: String): Boolean

  fun launchVerifiedApkInstall(context: Context, verifiedApkFile: File): Boolean
}

class SakinaUpdateCoordinator : AppUpdateCoordinator {

  override val supportsDirectApkInstall: Boolean
    get() = BuildConfig.ENABLE_SELF_APK_UPDATER

  fun canRequestPackageInstalls(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return true
    return runCatching { context.packageManager.canRequestPackageInstalls() }.getOrDefault(true)
  }

  fun openUnknownSourcesSettings(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
    return runCatching {
      val intent =
        Intent(
          Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
          Uri.parse("package:${context.packageName}"),
        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }

  fun openDirectUpdateDownload(context: Context, manifest: UpdateManifest): Boolean {
    val target =
      when {
        ApkIntegrityVerifier.isTrustedHttpsUrl(manifest.apkUrl) -> manifest.apkUrl
        ApkIntegrityVerifier.isTrustedHttpsUrl(manifest.releasePageUrl) -> manifest.releasePageUrl
        else -> BuildConfig.UPDATE_RELEASES_PAGE_URL
      }
    return openUpdateReleasePage(context, target)
  }

  override fun openUpdateReleasePage(context: Context, releaseUrl: String): Boolean {
    val target =
      if (ApkIntegrityVerifier.isTrustedHttpsUrl(releaseUrl)) releaseUrl
      else BuildConfig.UPDATE_RELEASES_PAGE_URL
    return runCatching {
      val intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(target)).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }

  override fun launchVerifiedApkInstall(context: Context, verifiedApkFile: File): Boolean {
    if (!BuildConfig.ENABLE_SELF_APK_UPDATER) {
      return openUpdateReleasePage(context, BuildConfig.UPDATE_RELEASES_PAGE_URL)
    }
    val compatCheck = ApkIntegrityVerifier.verifyApkCompatibility(context, verifiedApkFile)
    if (compatCheck.isFailure) {
      verifiedApkFile.delete()
      return false
    }
    if (!canRequestPackageInstalls(context)) {
      openUnknownSourcesSettings(context)
      return false
    }
    return runCatching {
      val uri =
        FileProvider.getUriForFile(
          context,
          "${context.packageName}.fileprovider",
          verifiedApkFile,
        )
      val intent =
        Intent(Intent.ACTION_VIEW).apply {
          setDataAndType(uri, "application/vnd.android.package-archive")
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }
}

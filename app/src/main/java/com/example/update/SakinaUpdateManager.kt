package com.example.update

import android.content.Context
import com.example.BuildConfig
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request

class SakinaUpdateManager(private val context: Context) {

  private val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
  private val updatePrefs = context.getSharedPreferences("sakina_update_prefs", Context.MODE_PRIVATE)
  private val client =
    OkHttpClient.Builder()
      .connectTimeout(12, TimeUnit.SECONDS)
      .readTimeout(30, TimeUnit.SECONDS)
      .build()

  val coordinator: AppUpdateCoordinator = SakinaUpdateCoordinator()

  private val _state = MutableStateFlow<UpdateCheckState>(UpdateCheckState.Idle)
  val state: StateFlow<UpdateCheckState> = _state.asStateFlow()

  @Volatile private var activeDownloadCall: Call? = null
  @Volatile private var activeDownloadJob: Job? = null
  @Volatile private var userCancelledDownload: Boolean = false
  @Volatile private var lastAvailableState: UpdateCheckState.Available? = null

  init {
    cleanupOrphanedUpdateParts()
  }

  private fun cleanupOrphanedUpdateParts() {
    updatesDir.listFiles()?.forEach { file ->
      if (file.isFile && file.name.endsWith(".part")) {
        file.delete()
      }
    }
  }

  suspend fun checkForUpdates(silent: Boolean = false) =
    withContext(Dispatchers.IO) {
      val manifestUrl = BuildConfig.UPDATE_MANIFEST_URL
      if (!ApkIntegrityVerifier.isTrustedHttpsUrl(manifestUrl)) {
        if (!silent) {
          _state.value = UpdateCheckState.Error("رابط التحقق من التحديثات غير موثوق.")
        }
        return@withContext
      }

      if (!silent) {
        _state.value = UpdateCheckState.Checking
      }

      val result =
        fetchManifestWithFallback(manifestUrl).also {
          updatePrefs.edit().putLong(KEY_LAST_AUTO_CHECK_MS, System.currentTimeMillis()).apply()
        }

      result.fold(
        onSuccess = { manifest ->
          val currentCode = BuildConfig.VERSION_CODE
          val currentName = BuildConfig.VERSION_NAME
          if (ApkIntegrityVerifier.isNewerRelease(currentCode, currentName, manifest)) {
            val isMandatory = ApkIntegrityVerifier.isMandatoryUpdate(currentCode, manifest)
            val dismissedVersion = updatePrefs.getInt(KEY_DISMISSED_VERSION_CODE, -1)
            if (silent && !isMandatory && dismissedVersion == manifest.versionCode) {
              return@fold
            }
            val available =
              UpdateCheckState.Available(
                manifest = manifest,
                isMandatory = isMandatory,
                selfApkDownloadAllowed = BuildConfig.ENABLE_SELF_APK_UPDATER,
              )
            lastAvailableState = available
            _state.value = available
          } else {
            lastAvailableState = null
            _state.value =
              if (silent) {
                UpdateCheckState.Idle
              } else {
                UpdateCheckState.UpToDate(
                  currentVersionName = currentName,
                  currentVersionCode = currentCode,
                )
              }
          }
        },
        onFailure = { err ->
          if (err is CancellationException) throw err
          if (!silent) {
            _state.value =
              UpdateCheckState.Error(
                "تعذر التحقق من التحديثات حالياً. تأكد من اتصال الإنترنت أو افتح صفحة الإصدارات الرسمية."
              )
          }
        },
      )
    }

  private fun fetchManifestWithFallback(primaryUrl: String): Result<UpdateManifest> {
    val primary = fetchManifestFromUrl(primaryUrl, acceptHeader = "application/json")
    if (primary.isSuccess) return primary

    val apiFallback = ApkIntegrityVerifier.deriveGitHubApiFallbackUrl(primaryUrl)
    if (apiFallback != null && apiFallback != primaryUrl) {
      val fallbackResult =
        fetchManifestFromUrl(apiFallback, acceptHeader = "application/vnd.github+json")
      if (fallbackResult.isSuccess) return fallbackResult
    }
    return primary
  }

  private fun fetchManifestFromUrl(url: String, acceptHeader: String): Result<UpdateManifest> =
    runCatching {
      val req =
        Request.Builder()
          .url(url)
          .header("Accept", acceptHeader)
          .header("User-Agent", "Sakina-Android/${BuildConfig.VERSION_NAME}")
          .build()
      client.newCall(req).execute().use { resp ->
        if (!resp.isSuccessful) error("HTTP ${resp.code}")
        val raw = resp.body?.string().orEmpty()
        ApkIntegrityVerifier.parseManifestJson(raw, BuildConfig.UPDATE_RELEASES_PAGE_URL)
          .getOrThrow()
      }
    }

  suspend fun downloadAndVerifyUpdate(manifest: UpdateManifest) =
    withContext(Dispatchers.IO) {
      if (!BuildConfig.ENABLE_SELF_APK_UPDATER) {
        openDirectUpdateDownload(manifest)
        return@withContext
      }
      if (!ApkIntegrityVerifier.isTrustedHttpsUrl(manifest.apkUrl)) {
        _state.value = UpdateCheckState.Error("رابط حزمة التحديث غير مصرح به.")
        return@withContext
      }
      val expectedSha = manifest.sha256Hex.trim().lowercase()
      if (!ApkIntegrityVerifier.isValidSha256Hex(expectedSha)) {
        _state.value =
          UpdateCheckState.Error(
            "تعذر بدء التحديث لعدم توفر بصمة التحقق الأمنية SHA-256 صالحة في بيانات الإصدار."
          )
        return@withContext
      }

      userCancelledDownload = false
      activeDownloadJob = coroutineContext[Job]

      val dest = File(updatesDir, "sakina_${manifest.versionCode}.apk")
      val part = File(updatesDir, "sakina_${manifest.versionCode}.apk.part")
      if (dest.exists()) dest.delete()
      if (part.exists()) part.delete()

      val declaredTotal = manifest.fileSizeBytes.coerceAtLeast(0L)
      _state.value = UpdateCheckState.Downloading(manifest, 0.02f, 0L, declaredTotal)

      var completed = false
      try {
        val req =
          Request.Builder()
            .url(manifest.apkUrl)
            .header("User-Agent", "Sakina-Android/${BuildConfig.VERSION_NAME}")
            .build()
        val call = client.newCall(req)
        activeDownloadCall = call

        call.execute().use { resp ->
          if (!resp.isSuccessful) error("HTTP ${resp.code}")
          val body = resp.body ?: error("استجابة فارغة")
          val total =
            body.contentLength().takeIf { it > 0L } ?: declaredTotal
          body.byteStream().use { input ->
            FileOutputStream(part).use { output ->
              val buffer = ByteArray(16 * 1024)
              var copied = 0L
              var lastEmittedBytes = 0L
              var read: Int
              while (input.read(buffer).also { read = it } != -1) {
                coroutineContext.ensureActive()
                output.write(buffer, 0, read)
                copied += read
                if (copied - lastEmittedBytes >= 65_536L || (total > 0L && copied >= total)) {
                  lastEmittedBytes = copied
                  val ratio =
                    if (total > 0L) (copied.toFloat() / total.toFloat()).coerceIn(0.02f, 0.96f)
                    else 0.35f
                  _state.value = UpdateCheckState.Downloading(manifest, ratio, copied, total)
                }
              }
            }
          }
        }

        coroutineContext.ensureActive()
        _state.value =
          UpdateCheckState.Downloading(
            manifest = manifest,
            progress = 0.98f,
            downloadedBytes = part.length(),
            totalBytes = part.length().coerceAtLeast(declaredTotal),
          )

        if (!ApkIntegrityVerifier.verifySha256(part, expectedSha)) {
          part.delete()
          dest.delete()
          _state.value =
            UpdateCheckState.Error("فشل التحقق الأمني من سلامة حزمة التحديث (SHA-256). تم حذف الملف حفاظاً على أمانك.")
          return@withContext
        }

        val compatResult = ApkIntegrityVerifier.verifyApkCompatibility(context, part)
        if (compatResult.isFailure) {
          part.delete()
          dest.delete()
          _state.value =
            UpdateCheckState.Error(
              compatResult.exceptionOrNull()?.message
                ?: "فشل التحقق من توافق حزمة التحديث وتوقيعها الرقمي."
            )
          return@withContext
        }

        if (!part.renameTo(dest)) {
          part.copyTo(dest, overwrite = true)
          part.delete()
        }
        if (!ApkIntegrityVerifier.verifySha256(dest, expectedSha)) {
          dest.delete()
          _state.value =
            UpdateCheckState.Error("تعذر تأكيد سلامة حزمة التحديث بعد الحفظ.")
          return@withContext
        }

        completed = true
        _state.value = UpdateCheckState.ReadyToInstall(manifest, dest)
      } catch (e: CancellationException) {
        part.delete()
        dest.delete()
        if (userCancelledDownload) {
          _state.value = lastAvailableState ?: UpdateCheckState.Idle
        }
        throw e
      } catch (_: Exception) {
        part.delete()
        dest.delete()
        if (userCancelledDownload) {
          _state.value = lastAvailableState ?: UpdateCheckState.Idle
        } else {
          _state.value =
            UpdateCheckState.Error("تعذر تنزيل التحديث. يمكنك التحميل مباشرة من صفحة الإصدارات الرسمية.")
        }
      } finally {
        activeDownloadCall = null
        activeDownloadJob = null
        if (!completed) {
          part.delete()
        }
      }
    }

  fun cancelDownload() {
    userCancelledDownload = true
    runCatching { activeDownloadCall?.cancel() }
    activeDownloadCall = null
    activeDownloadJob?.cancel()
    activeDownloadJob = null
    cleanupOrphanedUpdateParts()
    _state.value = lastAvailableState ?: UpdateCheckState.Idle
  }

  fun openDirectUpdateDownload(manifest: UpdateManifest): Boolean {
    val sakinaCoordinator = coordinator as? SakinaUpdateCoordinator
    return sakinaCoordinator?.openDirectUpdateDownload(context, manifest)
      ?: openReleasePage(manifest)
  }

  fun openReleasePage(manifest: UpdateManifest? = null): Boolean {
    return coordinator.openUpdateReleasePage(
      context,
      manifest?.releasePageUrl ?: BuildConfig.UPDATE_RELEASES_PAGE_URL,
    )
  }

  fun installVerifiedUpdate(apkFile: File): Boolean {
    val launched = coordinator.launchVerifiedApkInstall(context, apkFile)
    if (!launched && !apkFile.exists()) {
      _state.value = UpdateCheckState.Error("تم رفض حزمة التحديث لعدم تطابق التوقيع أو البيانات الأمنية.")
    }
    return launched
  }

  fun dismissNotice(versionCode: Int? = null) {
    if (versionCode != null) {
      updatePrefs.edit().putInt(KEY_DISMISSED_VERSION_CODE, versionCode).apply()
    }
    _state.value = UpdateCheckState.Idle
  }

  fun resetState() {
    _state.value = UpdateCheckState.Idle
  }

  companion object {
    private const val KEY_LAST_AUTO_CHECK_MS = "last_auto_check_ms"
    private const val KEY_DISMISSED_VERSION_CODE = "dismissed_version_code"
  }
}

package com.example.update

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.io.File
import java.io.FileInputStream
import java.net.URI
import java.security.MessageDigest
import java.util.Locale

object ApkIntegrityVerifier {

  private val moshi = Moshi.Builder().build()
  private val mapType =
    Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
  private val mapAdapter = moshi.adapter<Map<String, Any?>>(mapType)

  private val trustedHosts =
    setOf(
      "github.com",
      "raw.githubusercontent.com",
      "objects.githubusercontent.com",
      "release-assets.githubusercontent.com",
      "api.github.com",
    )

  fun isValidSha256Hex(rawSha: String): Boolean {
    val clean = rawSha.trim().lowercase()
    return clean.length == 64 && clean.all { it in '0'..'9' || it in 'a'..'f' }
  }

  fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return ""
    val kb = bytes / 1024.0
    if (kb < 1024.0) {
      return "${kb.toInt().coerceAtLeast(1)} كيلوبايت"
    }
    val mb = kb / 1024.0
    return String.format(Locale.US, "%.1f ميجابايت", mb)
  }

  fun sha256Hex(file: File): String {
    if (!file.exists() || !file.isFile) return ""
    val digest = MessageDigest.getInstance("SHA-256")
    FileInputStream(file).use { input ->
      val buffer = ByteArray(8192)
      var read: Int
      while (input.read(buffer).also { read = it } != -1) {
        digest.update(buffer, 0, read)
      }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
  }

  fun sha256Hex(bytes: ByteArray): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
    return digest.joinToString("") { "%02x".format(it) }
  }

  fun verifySha256(file: File, expectedHex: String): Boolean {
    val normalizedExpected = expectedHex.trim().lowercase()
    if (!isValidSha256Hex(normalizedExpected)) {
      return false
    }
    val actual = sha256Hex(file).lowercase()
    if (actual.length != normalizedExpected.length) return false
    var diff = 0
    for (i in actual.indices) {
      diff = diff or (actual[i].code xor normalizedExpected[i].code)
    }
    return diff == 0
  }

  fun verifyApkCompatibility(context: Context, apkFile: File): Result<Unit> = runCatching {
    if (!apkFile.exists() || !apkFile.isFile || apkFile.length() < 10_000L) {
      error("ملف حزمة التحديث غير مكتمل أو تالف.")
    }
    val pm = context.packageManager
    val flags = signingQueryFlags()

    val installedInfo =
      getInstalledPackageInfo(pm, context.packageName, flags)
        ?: error("تعذر قراءة بيانات النسخة المثبتة حالياً للتحقق الأمني.")

    @Suppress("DEPRECATION")
    val archiveInfo =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.getPackageArchiveInfo(
          apkFile.absolutePath,
          PackageManager.PackageInfoFlags.of(flags.toLong()),
        )
      } else {
        pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
      }
        ?: error("ملف التحديث ليس حزمة APK صالحة.")

    if (archiveInfo.packageName != context.packageName) {
      error("معرّف حزمة التحديث لا يطابق تطبيق سكينة.")
    }

    val installedCode = PackageInfoCompat.getLongVersionCode(installedInfo)
    val archiveCode = PackageInfoCompat.getLongVersionCode(archiveInfo)
    if (archiveCode <= installedCode) {
      error("رقم إصدار حزمة التحديث ($archiveCode) ليس أحدث من الإصدار المثبت ($installedCode).")
    }

    val installedDigests = extractSigningSha256Digests(installedInfo)
    val archiveDigests =
      extractSigningSha256Digests(archiveInfo).ifEmpty {
        // Some Android versions omit SigningInfo on getPackageArchiveInfo unless legacy flags are queried
        @Suppress("DEPRECATION")
        val legacyArchive =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(
              apkFile.absolutePath,
              PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNATURES.toLong()),
            )
          } else {
            pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNATURES)
          }
        if (legacyArchive != null) extractSigningSha256Digests(legacyArchive) else emptySet()
      }

    if (installedDigests.isEmpty() || archiveDigests.isEmpty()) {
      error("تعذر التحقق من شهادة التوقيع الرقمي لحزمة التحديث.")
    }
    if (archiveDigests.none { it in installedDigests }) {
      error("توقيع حزمة التحديث لا يطابق التوقيع الرقمي للنسخة المثبتة.")
    }
  }

  @Suppress("DEPRECATION")
  private fun signingQueryFlags(): Int =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
      PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_SIGNATURES
    } else {
      PackageManager.GET_SIGNATURES
    }

  @Suppress("DEPRECATION")
  private fun getInstalledPackageInfo(
    pm: PackageManager,
    packageName: String,
    flags: Int,
  ): PackageInfo? =
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
      } else {
        pm.getPackageInfo(packageName, flags)
      }
    }.getOrNull()

  @Suppress("DEPRECATION")
  private fun extractSigningSha256Digests(info: PackageInfo): Set<String> {
    val digests = LinkedHashSet<String>()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
      val signingInfo = info.signingInfo
      if (signingInfo != null) {
        val signers =
          if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners
          else signingInfo.signingCertificateHistory
        signers?.forEach { sig ->
          digests.add(sha256Hex(sig.toByteArray()))
        }
      }
    }
    if (digests.isEmpty()) {
      info.signatures?.forEach { sig ->
        digests.add(sha256Hex(sig.toByteArray()))
      }
    }
    return digests
  }

  fun isTrustedHttpsUrl(rawUrl: String): Boolean {
    val clean = rawUrl.trim()
    if (!clean.startsWith("https://", ignoreCase = true)) return false
    return runCatching {
      val host = URI(clean).host?.lowercase().orEmpty()
      trustedHosts.any { allowed -> host == allowed || host.endsWith(".$allowed") }
    }.getOrDefault(false)
  }

  fun deriveGitHubApiFallbackUrl(manifestUrl: String): String? {
    val clean = manifestUrl.trim()
    if (!isTrustedHttpsUrl(clean)) return null
    val uri = runCatching { URI(clean) }.getOrNull() ?: return null
    val host = uri.host?.lowercase().orEmpty()
    val segments = uri.path.orEmpty().trim('/').split('/').filter { it.isNotEmpty() }
    if ((host == "github.com" || host == "raw.githubusercontent.com") && segments.size >= 2) {
      val owner = segments[0]
      val repo = segments[1]
      return "https://api.github.com/repos/$owner/$repo/releases/latest"
    }
    return null
  }

  fun isUpdateAvailable(currentVersionCode: Int, manifest: UpdateManifest): Boolean {
    return manifest.versionCode > currentVersionCode
  }

  fun isNewerRelease(
    currentVersionCode: Int,
    currentVersionName: String,
    manifest: UpdateManifest,
  ): Boolean {
    if (manifest.versionCode <= currentVersionCode) return false
    val normalizedCurrent = currentVersionName.trim().removePrefix("v").removePrefix("V")
    val normalizedRemote = manifest.versionName.trim().removePrefix("v").removePrefix("V")
    if (normalizedCurrent.isNotEmpty() && normalizedCurrent.equals(normalizedRemote, ignoreCase = true)) {
      return false
    }
    return true
  }

  fun isMandatoryUpdate(currentVersionCode: Int, manifest: UpdateManifest): Boolean {
    return manifest.mandatory || currentVersionCode < manifest.minSupportedVersionCode
  }

  fun parseManifestJson(
    rawJson: String,
    fallbackReleasePageUrl: String,
  ): Result<UpdateManifest> = runCatching {
    val json = mapAdapter.fromJson(rawJson.trim()) ?: error("Empty manifest JSON")
    if (json.containsKey("versionCode") && json.containsKey("versionName")) {
      val versionCode = (json["versionCode"] as? Number)?.toInt() ?: error("Invalid versionCode")
      val versionName = (json["versionName"] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: error("Invalid versionName")
      val minSupported = (json["minSupportedVersionCode"] as? Number)?.toInt() ?: 1
      val apkUrl = (json["apkUrl"] as? String)?.trim().orEmpty()
      val sha256 = (json["sha256"] as? String)?.trim().orEmpty()
      val fileSizeBytes =
        (json["fileSizeBytes"] as? Number)?.toLong()?.coerceAtLeast(0L)
          ?: (json["size"] as? Number)?.toLong()?.coerceAtLeast(0L)
          ?: 0L
      val notes =
        ((json["releaseNotesAr"] as? String)?.takeIf { it.isNotBlank() }
          ?: (json["releaseNotes"] as? String)?.takeIf { it.isNotBlank() }
          ?: "تحديث جديد يتضمن تحسينات في الأداء والاستقرار.")
      val mandatory = (json["mandatory"] as? Boolean) ?: false
      val publishedAt = (json["publishedAt"] as? String).orEmpty()
      val pageUrl =
        (json["releasePageUrl"] as? String)?.takeIf { it.isNotBlank() } ?: fallbackReleasePageUrl
      UpdateManifest(
        versionCode = versionCode,
        versionName = versionName,
        minSupportedVersionCode = minSupported,
        apkUrl = apkUrl,
        sha256Hex = sha256,
        releaseNotesAr = notes,
        mandatory = mandatory,
        publishedAt = publishedAt,
        releasePageUrl = pageUrl,
        fileSizeBytes = fileSizeBytes,
      )
    } else if (json.containsKey("tag_name")) {
      val tag =
        ((json["tag_name"] as? String) ?: error("Invalid tag_name"))
          .trim()
          .removePrefix("v")
          .removePrefix("V")
      val parsedCode = parseVersionCodeFromTag(tag)
      val notes =
        (json["body"] as? String)?.takeIf { it.isNotBlank() }
          ?: "تحديث جديد متاح عبر صفحة الإصدارات الرسمية."
      val htmlUrl =
        (json["html_url"] as? String)?.takeIf { it.isNotBlank() } ?: fallbackReleasePageUrl
      val publishedAt = (json["published_at"] as? String).orEmpty()
      val assets = (json["assets"] as? List<*>) ?: emptyList<Any?>()
      var apkAssetUrl = ""
      var shaFromAssetDigest = ""
      var apkSizeBytes = 0L
      for (item in assets) {
        val asset = item as? Map<*, *> ?: continue
        val dl = (asset["browser_download_url"] as? String).orEmpty()
        if (dl.endsWith(".apk", ignoreCase = true)) {
          apkAssetUrl = dl
          apkSizeBytes = (asset["size"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
          val rawDigest = (asset["digest"] as? String).orEmpty().trim()
          if (rawDigest.startsWith("sha256:", ignoreCase = true)) {
            shaFromAssetDigest = rawDigest.substringAfter(":").trim().lowercase()
          }
          break
        }
      }
      val resolvedSha =
        shaFromAssetDigest.takeIf { isValidSha256Hex(it) } ?: extractSha256FromNotes(notes)
      UpdateManifest(
        versionCode = parsedCode,
        versionName = tag,
        minSupportedVersionCode = 1,
        apkUrl = apkAssetUrl,
        sha256Hex = resolvedSha,
        releaseNotesAr = notes,
        mandatory = notes.contains("[MANDATORY]", ignoreCase = true),
        publishedAt = publishedAt,
        releasePageUrl = htmlUrl,
        fileSizeBytes = apkSizeBytes,
      )
    } else {
      error("Invalid update manifest JSON schema")
    }
  }

  private fun parseVersionCodeFromTag(tag: String): Int {
    val parts = tag.split("+", ".").mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
    if (parts.isEmpty()) return 1
    return when (parts.size) {
      1 -> parts[0]
      2 -> parts[0] * 100 + parts[1]
      else -> parts[0] * 10_000 + parts[1] * 100 + parts[2]
    }
  }

  private fun extractSha256FromNotes(notes: String): String {
    val match = Regex("\\b[a-fA-F0-9]{64}\\b").find(notes)
    return match?.value?.lowercase().orEmpty()
  }
}

package com.example

import com.example.update.ApkIntegrityVerifier
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SakinaUpdateTests {

  @Test
  fun parseManifestJson_parsesLatestJsonSchema() {
    val raw =
      """
      {
        "versionCode": 2,
        "versionName": "1.1.0",
        "minSupportedVersionCode": 1,
        "apkUrl": "https://github.com/sakina-islamic/sakina-android/releases/download/v1.1.0/sakina-release.apk",
        "sha256": "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
        "releaseNotesAr": "تحسين دقة الأذان وأصول بصرية جديدة.",
        "mandatory": false,
        "publishedAt": "2026-12-14",
        "releasePageUrl": "https://github.com/sakina-islamic/sakina-android/releases/tag/v1.1.0"
      }
      """
        .trimIndent()

    val parsed =
      ApkIntegrityVerifier.parseManifestJson(
        raw,
        fallbackReleasePageUrl = "https://github.com/sakina-islamic/sakina-android/releases/latest",
      )
    assertTrue(parsed.isSuccess)
    val m = parsed.getOrThrow()
    assertEquals(2, m.versionCode)
    assertEquals("1.1.0", m.versionName)
    assertEquals(1, m.minSupportedVersionCode)
    assertFalse(m.mandatory)
    assertTrue(ApkIntegrityVerifier.isUpdateAvailable(currentVersionCode = 1, manifest = m))
    assertFalse(ApkIntegrityVerifier.isUpdateAvailable(currentVersionCode = 2, manifest = m))
    assertFalse(ApkIntegrityVerifier.isMandatoryUpdate(currentVersionCode = 1, manifest = m))
  }

  @Test
  fun parseManifestJson_parsesGitHubReleaseFallbackAndMinSupported() {
    val raw =
      """
      {
        "tag_name": "v2.1.0",
        "html_url": "https://github.com/sakina-islamic/sakina-android/releases/tag/v2.1.0",
        "published_at": "2026-12-14T10:00:00Z",
        "body": "تحديث مهم [MANDATORY] SHA256: aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
        "assets": [
          {
            "browser_download_url": "https://github.com/sakina-islamic/sakina-android/releases/download/v2.1.0/app-release.apk"
          }
        ]
      }
      """
        .trimIndent()

    val m =
      ApkIntegrityVerifier.parseManifestJson(
        raw,
        fallbackReleasePageUrl = "https://github.com/sakina-islamic/sakina-android/releases/latest",
      ).getOrThrow()

    assertTrue(m.versionCode > 1)
    assertTrue(m.mandatory)
    assertEquals("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", m.sha256Hex)
    assertTrue(m.apkUrl.endsWith(".apk"))
    assertTrue(ApkIntegrityVerifier.isMandatoryUpdate(currentVersionCode = 1, manifest = m))
  }

  @Test
  fun verifySha256_detectsMatchAndTamperedFile() {
    val tempFile = File.createTempFile("sakina_update_test", ".bin")
    try {
      tempFile.writeText("sakina-release-payload-v1")
      val expectedDigest = ApkIntegrityVerifier.sha256Hex(tempFile)
      assertEquals(64, expectedDigest.length)
      assertTrue(ApkIntegrityVerifier.verifySha256(tempFile, expectedDigest.uppercase()))

      // Tamper with payload
      tempFile.writeText("tampered-payload")
      assertFalse(ApkIntegrityVerifier.verifySha256(tempFile, expectedDigest))
      assertFalse(ApkIntegrityVerifier.verifySha256(tempFile, "invalid-short-hash"))
    } finally {
      tempFile.delete()
    }
  }

  @Test
  fun isTrustedHttpsUrl_rejectsHttpAndUntrustedDomains() {
    assertTrue(
      ApkIntegrityVerifier.isTrustedHttpsUrl(
        "https://github.com/sakina-islamic/sakina-android/releases/latest"
      )
    )
    assertTrue(
      ApkIntegrityVerifier.isTrustedHttpsUrl(
        "https://objects.githubusercontent.com/github-production-release-asset/foo.apk"
      )
    )
    assertFalse(
      ApkIntegrityVerifier.isTrustedHttpsUrl(
        "http://github.com/sakina-islamic/sakina-android/releases/latest"
      )
    )
    assertFalse(ApkIntegrityVerifier.isTrustedHttpsUrl("https://evil-example.com/update.apk"))
    assertFalse(ApkIntegrityVerifier.isTrustedHttpsUrl(""))
  }

  @Test
  fun deriveGitHubApiFallbackUrl_andIsNewerRelease_preventFalsePositives() {
    assertEquals(
      "https://api.github.com/repos/sakina-islamic/sakina-android/releases/latest",
      ApkIntegrityVerifier.deriveGitHubApiFallbackUrl(
        "https://github.com/sakina-islamic/sakina-android/releases/latest/download/latest.json"
      ),
    )
    assertEquals(null, ApkIntegrityVerifier.deriveGitHubApiFallbackUrl("https://example.com/latest.json"))

    val sameVersionTag =
      com.example.update.UpdateManifest(
        versionCode = 100,
        versionName = "1.0",
        minSupportedVersionCode = 1,
        apkUrl = "https://github.com/sakina-islamic/sakina-android/releases/download/v1.0/app.apk",
        sha256Hex = "",
        releaseNotesAr = "",
        mandatory = false,
        publishedAt = "",
        releasePageUrl = "https://github.com/sakina-islamic/sakina-android/releases/tag/v1.0",
      )
    assertFalse(ApkIntegrityVerifier.isNewerRelease(1, "1.0", sameVersionTag))

    val nextVersion = sameVersionTag.copy(versionCode = 101, versionName = "1.1")
    assertTrue(ApkIntegrityVerifier.isNewerRelease(1, "1.0", nextVersion))
  }

  @Test
  fun parseManifestJson_extractsGitHubAssetDigestSha256() {
    val expectedHex = "b".repeat(64)
    val raw =
      """
      {
        "tag_name": "v1.2.0",
        "html_url": "https://github.com/matyws380-cpu/sakina-android/releases/tag/v1.2.0",
        "body": "تحسينات عامة",
        "assets": [
          {
            "name": "sakina-release.apk",
            "digest": "sha256:$expectedHex",
            "browser_download_url": "https://github.com/matyws380-cpu/sakina-android/releases/download/v1.2.0/sakina-release.apk"
          }
        ]
      }
      """
        .trimIndent()

    val parsed =
      ApkIntegrityVerifier.parseManifestJson(
        raw,
        fallbackReleasePageUrl = "https://github.com/matyws380-cpu/sakina-android/releases/latest",
      ).getOrThrow()

    assertEquals(expectedHex, parsed.sha256Hex)
    assertTrue(parsed.apkUrl.endsWith("sakina-release.apk"))
  }

  @Test
  fun parseManifestJson_gitHubReleaseWithoutShaIsRejectedByStrictShaValidator() {
    val raw =
      """
      {
        "tag_name": "v1.3.0",
        "html_url": "https://github.com/matyws380-cpu/sakina-android/releases/tag/v1.3.0",
        "body": "إصدار جديد",
        "assets": [
          {
            "name": "app-release.apk",
            "size": 52428800,
            "browser_download_url": "https://github.com/matyws380-cpu/sakina-android/releases/download/v1.3.0/app-release.apk"
          }
        ]
      }
      """
        .trimIndent()

    val parsed =
      ApkIntegrityVerifier.parseManifestJson(
        raw,
        fallbackReleasePageUrl = "https://github.com/matyws380-cpu/sakina-android/releases/latest",
      ).getOrThrow()

    assertEquals("", parsed.sha256Hex)
    assertEquals(52_428_800L, parsed.fileSizeBytes)
    assertFalse(ApkIntegrityVerifier.isValidSha256Hex(parsed.sha256Hex))
    assertFalse(ApkIntegrityVerifier.isValidSha256Hex("zzzz".repeat(16)))
    assertTrue(ApkIntegrityVerifier.isValidSha256Hex("0123456789abcdef".repeat(4)))
    assertTrue(ApkIntegrityVerifier.isTrustedHttpsUrl(parsed.apkUrl))
  }

  @Test
  fun parseManifestJson_parsesFileSizeBytesFromLatestJson() {
    val raw =
      """
      {
        "versionCode": 5,
        "versionName": "1.5.0",
        "minSupportedVersionCode": 1,
        "apkUrl": "https://github.com/matyws380-cpu/sakina-android/releases/download/v1.5.0/sakina-v1.5.0.apk",
        "sha256": "${"c".repeat(64)}",
        "fileSizeBytes": 41943040,
        "releaseNotesAr": "تحديث شامل",
        "mandatory": false,
        "releasePageUrl": "https://github.com/matyws380-cpu/sakina-android/releases/tag/v1.5.0"
      }
      """
        .trimIndent()

    val parsed =
      ApkIntegrityVerifier.parseManifestJson(
        raw,
        fallbackReleasePageUrl = "https://github.com/matyws380-cpu/sakina-android/releases/latest",
      ).getOrThrow()

    assertEquals(41_943_040L, parsed.fileSizeBytes)
    assertTrue(ApkIntegrityVerifier.isValidSha256Hex(parsed.sha256Hex))
    assertEquals("40.0 ميجابايت", ApkIntegrityVerifier.formatFileSize(parsed.fileSizeBytes))
  }
}

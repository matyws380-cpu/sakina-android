package com.example.update

import java.io.File

data class UpdateManifest(
  val versionCode: Int,
  val versionName: String,
  val minSupportedVersionCode: Int,
  val apkUrl: String,
  val sha256Hex: String,
  val releaseNotesAr: String,
  val mandatory: Boolean,
  val publishedAt: String,
  val releasePageUrl: String,
  val fileSizeBytes: Long = 0L,
)

sealed interface UpdateCheckState {
  data object Idle : UpdateCheckState

  data object Checking : UpdateCheckState

  data class UpToDate(val currentVersionName: String, val currentVersionCode: Int) : UpdateCheckState

  data class Available(
    val manifest: UpdateManifest,
    val isMandatory: Boolean,
    val selfApkDownloadAllowed: Boolean,
  ) : UpdateCheckState

  data class Downloading(
    val manifest: UpdateManifest,
    val progress: Float,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
  ) : UpdateCheckState

  data class ReadyToInstall(val manifest: UpdateManifest, val apkFile: File) : UpdateCheckState

  data class Error(val message: String) : UpdateCheckState
}

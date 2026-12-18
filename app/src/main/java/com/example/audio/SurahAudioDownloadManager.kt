package com.example.audio

import android.content.Context
import android.net.Uri
import com.example.model.MoshafInfo
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

data class SurahDownloadProgress(
  val downloadingKey: String? = null,
  val progress: Float = 0f,
  val downloadedKeys: Set<String> = emptySet(),
)

class SurahAudioDownloadManager(private val context: Context) {

  private val dir = File(context.filesDir, "surah_audio").apply { mkdirs() }
  private val client = OkHttpClient()

  init {
    cleanupOrphanedParts()
  }

  private val _state = MutableStateFlow(SurahDownloadProgress(downloadedKeys = scanExisting()))
  val state: StateFlow<SurahDownloadProgress> = _state.asStateFlow()

  private fun cleanupOrphanedParts() {
    dir.listFiles()?.forEach { file ->
      if (file.isFile && file.name.endsWith(".part")) {
        file.delete()
      }
    }
  }

  private fun keyFor(moshafId: Int, surahNumber: Int): String = "${moshafId}_${surahNumber}"

  private fun fileFor(moshafId: Int, surahNumber: Int): File =
    File(dir, "${moshafId}_${surahNumber.toString().padStart(3, '0')}.mp3")

  private fun scanExisting(): Set<String> {
    val files = dir.listFiles() ?: return emptySet()
    return files
      .filter { it.isFile && it.length() > 10_000L && it.name.endsWith(".mp3") }
      .mapNotNull { file ->
        val parts = file.nameWithoutExtension.split("_")
        val moshaf = parts.getOrNull(0)?.toIntOrNull()
        val surah = parts.getOrNull(1)?.toIntOrNull()
        if (moshaf != null && surah != null) keyFor(moshaf, surah) else null
      }
      .toSet()
  }

  fun resolvePlaybackSource(surahNumber: Int, moshaf: MoshafInfo): Pair<String, Boolean> {
    val local = fileFor(moshaf.id, surahNumber)
    return if (local.exists() && local.length() > 10_000L) {
      Uri.fromFile(local).toString() to true
    } else {
      moshaf.buildSurahUrl(surahNumber) to false
    }
  }

  suspend fun downloadSurah(surahNumber: Int, moshaf: MoshafInfo): Result<File> =
    withContext(Dispatchers.IO) {
      val key = keyFor(moshaf.id, surahNumber)
      val dest = fileFor(moshaf.id, surahNumber)
      if (dest.exists() && dest.length() > 10_000L) {
        _state.value = _state.value.copy(downloadedKeys = scanExisting())
        return@withContext Result.success(dest)
      }

      val tempFile = File(dir, "${dest.name}.part")
      _state.value = _state.value.copy(downloadingKey = key, progress = 0.05f)

      var completed = false
      val result: Result<File> =
        try {
          val url = moshaf.buildSurahUrl(surahNumber)
          val request = Request.Builder().url(url).build()
          client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("HTTP ${response.code}")
            val body = response.body ?: error("Empty audio response")
            val totalBytes = body.contentLength()
            body.byteStream().use { input ->
              FileOutputStream(tempFile).use { output ->
                val buffer = ByteArray(8192)
                var copied = 0L
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                  output.write(buffer, 0, read)
                  copied += read
                  if (totalBytes > 0) {
                    val ratio = (copied.toFloat() / totalBytes.toFloat()).coerceIn(0.05f, 0.99f)
                    _state.value = _state.value.copy(downloadingKey = key, progress = ratio)
                  }
                }
              }
            }
          }
          if (tempFile.length() < 10_000L) error("Invalid MP3")
          if (!tempFile.renameTo(dest)) {
            tempFile.copyTo(dest, overwrite = true)
            tempFile.delete()
          }
          completed = true
          Result.success(dest)
        } catch (ce: CancellationException) {
          throw ce
        } catch (t: Throwable) {
          Result.failure(t)
        } finally {
          if (!completed) {
            tempFile.delete()
          }
          _state.value =
            SurahDownloadProgress(
              downloadingKey = null,
              progress = 0f,
              downloadedKeys = scanExisting(),
            )
        }
      result
    }

  fun deleteDownloadedSurah(surahNumber: Int, moshafId: Int) {
    fileFor(moshafId, surahNumber).delete()
    _state.value = _state.value.copy(downloadedKeys = scanExisting())
  }
}

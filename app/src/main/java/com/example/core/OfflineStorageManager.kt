package com.example.core

import android.content.Context
import java.io.File
import java.util.Locale

data class StorageCategorySummary(
  val id: String,
  val title: String,
  val subtitle: String,
  val fileCount: Int,
  val totalBytes: Long,
  val intactCount: Int,
) {
  val formattedSize: String
    get() = OfflineStorageManager.formatBytesArabic(totalBytes)
}

object OfflineStorageManager {

  fun inspectStorage(context: Context): List<StorageCategorySummary> {
    return listOf(
      inspectDir(
        id = "surah_audio",
        title = "تلاوات القرآن المحمّلة",
        subtitle = "ملفات MP3 للتشغيل بدون إنترنت",
        dir = File(context.filesDir, "surah_audio"),
        minValidBytes = 10_000L,
      ),
      inspectDir(
        id = "hadith_cache",
        title = "كتب الأحاديث النبوية",
        subtitle = "البخاري، مسلم، السنن والموطأ المحفوظة محلياً",
        dir = File(context.filesDir, "hadith_cache"),
        minValidBytes = 1_000L,
      ),
      inspectDir(
        id = "tafsir_cache",
        title = "التفاسير والترجمات المحفوظة",
        subtitle = "بيانات ابن كثير والطبري والسعدي والقرطبي والبغوي",
        dir = File(context.filesDir, "tafsir_cache"),
        minValidBytes = 100L,
      ),
      inspectDir(
        id = "quran_cache",
        title = "الروايات القرآنية الإضافية",
        subtitle = "ورش وقالون والدوري والسوسي والإملائي",
        dir = File(context.filesDir, "quran_cache"),
        minValidBytes = 500L,
      ),
      inspectDir(
        id = "adhan_ruqyah_cache",
        title = "أصوات المؤذنين والرقية الصوتية",
        subtitle = "ملفات الأذان والرقية المحمّلة",
        dir = File(context.filesDir, "adhan_cache"),
        extraDir = File(context.filesDir, "ruqyah_cache"),
        minValidBytes = 10_000L,
      ),
    )
  }

  private fun inspectDir(
    id: String,
    title: String,
    subtitle: String,
    dir: File,
    extraDir: File? = null,
    minValidBytes: Long,
  ): StorageCategorySummary {
    val files =
      (dir.listFiles()?.toList().orEmpty() + extraDir?.listFiles()?.toList().orEmpty())
        .filter { it.isFile && !it.name.endsWith(".part") }
    val bytes = files.sumOf { it.length() }
    val intact = files.count { it.length() >= minValidBytes }
    return StorageCategorySummary(
      id = id,
      title = title,
      subtitle = subtitle,
      fileCount = files.size,
      totalBytes = bytes,
      intactCount = intact,
    )
  }

  fun clearCategory(context: Context, categoryId: String): Int {
    val dirs =
      when (categoryId) {
        "surah_audio" -> listOf(File(context.filesDir, "surah_audio"))
        "hadith_cache" -> listOf(File(context.filesDir, "hadith_cache"))
        "tafsir_cache" -> listOf(File(context.filesDir, "tafsir_cache"))
        "quran_cache" -> listOf(File(context.filesDir, "quran_cache"))
        "adhan_ruqyah_cache" ->
          listOf(File(context.filesDir, "adhan_cache"), File(context.filesDir, "ruqyah_cache"))
        else -> emptyList()
      }
    var deleted = 0
    dirs.forEach { d ->
      d.listFiles()?.forEach { file ->
        if (file.isFile && file.delete()) deleted++
      }
    }
    return deleted
  }

  fun cleanupOrphanedPartFiles(context: Context): Int {
    val dirs =
      listOf(
        File(context.filesDir, "surah_audio"),
        File(context.filesDir, "hadith_cache"),
        File(context.filesDir, "tafsir_cache"),
        File(context.filesDir, "quran_cache"),
        File(context.filesDir, "adhan_cache"),
        File(context.filesDir, "ruqyah_cache"),
        File(context.cacheDir, "updates"),
      )
    var removed = 0
    dirs.forEach { d ->
      d.listFiles()?.forEach { file ->
        if (file.isFile && file.name.endsWith(".part") && file.delete()) {
          removed++
        }
      }
    }
    return removed
  }

  fun formatBytesArabic(bytes: Long): String {
    if (bytes <= 0L) return "0 ك.ب"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return if (mb >= 1.0) {
      String.format(Locale.US, "%.2f م.ب", mb)
    } else {
      String.format(Locale.US, "%.0f ك.ب", kb.coerceAtLeast(1.0))
    }
  }
}

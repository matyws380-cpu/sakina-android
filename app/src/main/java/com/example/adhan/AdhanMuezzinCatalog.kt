package com.example.adhan

import android.content.Context
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

data class AdhanMuezzin(
  val id: String,
  val arabicName: String,
  val locationLabel: String,
  val audioUrl: String,
  val isBundledOffline: Boolean = false,
)

object AdhanMuezzinCatalog {
  val list: List<AdhanMuezzin> =
    listOf(
      AdhanMuezzin(
        id = "makkah",
        arabicName = "أذان المسجد الحرام",
        locationLabel = "مكة المكرمة • مدمج بدون إنترنت",
        audioUrl = "https://www.islamcan.com/audio/adhan/azan2.mp3",
        isBundledOffline = true,
      ),
      AdhanMuezzin(
        id = "madinah",
        arabicName = "أذان المسجد النبوي",
        locationLabel = "المدينة المنورة • صوت هادئ خاشع",
        audioUrl = "https://www.islamcan.com/audio/adhan/azan1.mp3",
      ),
      AdhanMuezzin(
        id = "afasy",
        arabicName = "القارئ مشاري العفاسي",
        locationLabel = "الكويت • نبرة عذبة مميزة",
        audioUrl = "https://www.islamcan.com/audio/adhan/azan3.mp3",
      ),
      AdhanMuezzin(
        id = "aqsa",
        arabicName = "أذان المسجد الأقصى",
        locationLabel = "القدس الشريف • مقام حجازي",
        audioUrl = "https://www.islamcan.com/audio/adhan/azan4.mp3",
      ),
      AdhanMuezzin(
        id = "cairo",
        arabicName = "الأذان المصري الأصيل",
        locationLabel = "القاهرة • مقام تقليدي خاشع",
        audioUrl = "https://www.islamcan.com/audio/adhan/azan6.mp3",
      ),
      AdhanMuezzin(
        id = "haram_soft",
        arabicName = "أذان الفجر الرخيم",
        locationLabel = "الحرمين • تلاوة أذان مؤثرة",
        audioUrl = "https://www.islamcan.com/audio/adhan/azan7.mp3",
      ),
    )

  fun findById(id: String): AdhanMuezzin = list.firstOrNull { it.id == id } ?: list.first()

  fun cacheDir(context: Context): File = File(context.filesDir, "adhan_cache").apply { mkdirs() }

  fun cachedFile(context: Context, muezzinId: String): File =
    File(cacheDir(context), "adhan_$muezzinId.mp3")

  fun isAvailableOffline(context: Context, muezzin: AdhanMuezzin): Boolean =
    muezzin.isBundledOffline || cachedFile(context, muezzin.id).let { it.exists() && it.length() > 10_000L }

  suspend fun ensureCached(context: Context, muezzin: AdhanMuezzin): Result<File> =
    withContext(Dispatchers.IO) {
      val dest = cachedFile(context, muezzin.id)
      if (dest.exists() && dest.length() > 10_000L) {
        return@withContext Result.success(dest)
      }
      runCatching {
        val client = OkHttpClient()
        val request = Request.Builder().url(muezzin.audioUrl).build()
        client.newCall(request).execute().use { response ->
          if (!response.isSuccessful) error("HTTP ${response.code}")
          val bytes = response.body?.bytes() ?: error("Empty body")
          if (bytes.size < 10_000) error("Invalid audio size")
          dest.writeBytes(bytes)
        }
        dest
      }
    }
}

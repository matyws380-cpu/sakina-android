package com.example.network

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class QuranChapterResponse(
  @Json(name = "chapter") val chapter: List<VerseDto>? = null,
)

data class VerseDto(
  @Json(name = "chapter") val chapter: Int = 1,
  @Json(name = "verse") val verse: Int = 1,
  @Json(name = "text") val text: String = "",
)

data class RadiosResponse(
  @Json(name = "radios") val radios: List<RadioDto> = emptyList(),
)

data class RadioDto(
  @Json(name = "id") val id: Int = 0,
  @Json(name = "name") val name: String = "",
  @Json(name = "url") val url: String = "",
)

data class RecitersResponse(
  @Json(name = "reciters") val reciters: List<ReciterDto> = emptyList(),
)

data class ReciterDto(
  @Json(name = "id") val id: Int = 0,
  @Json(name = "name") val name: String = "",
  @Json(name = "letter") val letter: String = "",
  @Json(name = "moshaf") val moshaf: List<MoshafDto> = emptyList(),
)

data class MoshafDto(
  @Json(name = "id") val id: Int = 0,
  @Json(name = "name") val name: String = "",
  @Json(name = "server") val server: String = "",
  @Json(name = "surah_total") val surahTotal: Int = 0,
  @Json(name = "surah_list") val surahList: String = "",
)

interface QuranTextApi {
  @GET("gh/fawazahmed0/quran-api@1/editions/{edition}/{chapter}.json")
  suspend fun getChapter(
    @Path("edition") edition: String,
    @Path("chapter") chapter: Int,
  ): QuranChapterResponse
}

interface Mp3QuranApi {
  @GET("api/v3/radios")
  suspend fun getRadios(@Query("language") language: String = "ar"): RadiosResponse

  @GET("api/v3/reciters")
  suspend fun getReciters(@Query("language") language: String = "ar"): RecitersResponse

  @GET("api/v3/ayat_timing")
  suspend fun getAyahTimingsRaw(
    @Query("surah") surah: Int,
    @Query("read") readId: Int,
  ): okhttp3.ResponseBody

  @GET("api/v3/ayat_timing/reads")
  suspend fun getAyahTimingReadsRaw(): okhttp3.ResponseBody
}

data class QuranComTafsirResponse(
  @Json(name = "tafsir") val tafsir: QuranComTafsirDto? = null,
)

data class QuranComTafsirDto(
  @Json(name = "resource_id") val resourceId: Int = 0,
  @Json(name = "resource_name") val resourceName: String = "",
  @Json(name = "text") val text: String = "",
)

data class QuranComVerseResponse(
  @Json(name = "verse") val verse: QuranComVerseDto? = null,
)

data class QuranComVerseDto(
  @Json(name = "verse_key") val verseKey: String = "",
  @Json(name = "translations") val translations: List<QuranComTranslationDto> = emptyList(),
)

data class QuranComTranslationDto(
  @Json(name = "resource_id") val resourceId: Int = 0,
  @Json(name = "text") val text: String = "",
)

interface QuranComV4Api {
  @GET("api/v4/tafsirs/{tafsir_id}/by_ayah/{ayah_key}")
  suspend fun getAyahTafsir(
    @Path("tafsir_id") tafsirId: Int,
    @Path("ayah_key") ayahKey: String,
  ): QuranComTafsirResponse

  @GET("api/v4/verses/by_key/{ayah_key}")
  suspend fun getAyahTranslation(
    @Path("ayah_key") ayahKey: String,
    @Query("translations") translationIds: Int,
  ): QuranComVerseResponse
}

object QuranNetworkClient {
  private val moshi: Moshi
    get() = SakinaNetworkCache.moshi

  private val okHttpClient: OkHttpClient
    get() = SakinaNetworkCache.sharedHttpClient

  val quranTextApi: QuranTextApi by lazy {
    Retrofit.Builder()
      .baseUrl("https://cdn.jsdelivr.net/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(QuranTextApi::class.java)
  }

  val mp3QuranApi: Mp3QuranApi by lazy {
    Retrofit.Builder()
      .baseUrl("https://www.mp3quran.net/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(Mp3QuranApi::class.java)
  }

  val quranComApi: QuranComV4Api by lazy {
    Retrofit.Builder()
      .baseUrl("https://api.quran.com/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(QuranComV4Api::class.java)
  }
}

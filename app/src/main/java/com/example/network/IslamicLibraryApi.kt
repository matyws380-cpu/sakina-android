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

data class IslamHouseListResponse(
  val data: List<IslamHouseItemDto> = emptyList(),
  val links: IslamHouseLinksDto? = null,
)

data class IslamHouseLinksDto(
  @Json(name = "current_page") val currentPage: Int = 1,
  @Json(name = "pages_number") val pagesNumber: Int = 1,
  @Json(name = "total_items") val totalItems: Int = 0,
)

data class IslamHouseAuthorDto(
  val id: Long = 0L,
  val title: String = "",
)

data class IslamHouseAttachmentDto(
  val order: Int = 0,
  val size: String? = null,
  @Json(name = "extension_type") val extensionType: String? = null,
  val description: String? = null,
  val url: String? = null,
)

data class IslamHouseItemDto(
  val id: Long = 0L,
  val title: String = "",
  val type: String = "",
  val description: String? = null,
  @Json(name = "full_description") val fullDescription: String? = null,
  @Json(name = "add_date") val addDate: Long = 0L,
  @Json(name = "prepared_by") val preparedBy: List<IslamHouseAuthorDto> = emptyList(),
  val attachments: List<IslamHouseAttachmentDto> = emptyList(),
)

interface HadithCdnApi {
  @GET("editions/{edition}.min.json")
  suspend fun getHadithEditionRaw(@Path("edition") edition: String): okhttp3.ResponseBody
}

interface IslamHouseApi {
  @GET("v3/paV29H2gm56kvLPy/main/{type}/ar/ar/{page}/20/json")
  suspend fun getItemsByType(
    @Path("type") type: String,
    @Path("page") page: Int,
  ): IslamHouseListResponse

  @GET("v3/paV29H2gm56kvLPy/main/get-category-items/{categoryId}/{type}/ar/ar/{page}/20/json")
  suspend fun getCategoryItems(
    @Path("categoryId") categoryId: Int,
    @Path("type") type: String,
    @Path("page") page: Int,
  ): IslamHouseListResponse

  @GET("v3/paV29H2gm56kvLPy/main/get-item/{itemId}/ar/json")
  suspend fun getItemDetails(@Path("itemId") itemId: Long): IslamHouseItemDto
}

object IslamicLibraryNetworkClient {
  private val okHttp: OkHttpClient
    get() = SakinaNetworkCache.sharedHttpClient

  private val moshi: Moshi
    get() = SakinaNetworkCache.moshi

  val hadithCdnApi: HadithCdnApi by lazy {
    Retrofit.Builder()
      .baseUrl("https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/")
      .client(okHttp)
      .build()
      .create(HadithCdnApi::class.java)
  }

  val islamHouseApi: IslamHouseApi by lazy {
    Retrofit.Builder()
      .baseUrl("https://api3.islamhouse.com/")
      .client(okHttp)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(IslamHouseApi::class.java)
  }

  val sharedHttpClient: OkHttpClient
    get() = okHttp
}

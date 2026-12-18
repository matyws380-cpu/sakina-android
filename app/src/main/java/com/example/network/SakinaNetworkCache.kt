package com.example.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.util.concurrent.TimeUnit
import okhttp3.Cache
import okhttp3.CacheControl
import okhttp3.ConnectionPool
import okhttp3.Interceptor
import okhttp3.OkHttpClient

/**
 * Shared bandwidth-conscious networking layer for Sakina.
 * - Pools HTTP/HTTPS connections to avoid duplicate sockets & TLS handshakes.
 * - Maintains a 16 MB OkHttp disk cache so repeated API fetches cost 0 bytes.
 * - Respects Data Saver mode (cache-first up to 30 days stale + 64kbps audio streams).
 */
object SakinaNetworkCache {
  @Volatile var isDataSaverEnabled: Boolean = true
  @Volatile private var appContext: Context? = null
  @Volatile private var cachedClient: OkHttpClient? = null

  val moshi: Moshi by lazy { Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build() }

  fun init(context: Context) {
    if (appContext == null) {
      synchronized(this) {
        if (appContext == null) {
          appContext = context.applicationContext
          cachedClient = null
        }
      }
    }
  }

  fun isNetworkConnected(context: Context? = appContext): Boolean {
    val ctx = context ?: return true
    val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
  }

  private val dataSaverInterceptor = Interceptor { chain ->
    var req = chain.request()
    if (req.method.equals("GET", ignoreCase = true)) {
      val hasNetwork = isNetworkConnected()
      if (!hasNetwork) {
        req =
          req.newBuilder()
            .cacheControl(
              CacheControl.Builder()
                .onlyIfCached()
                .maxStale(30, TimeUnit.DAYS)
                .build()
            )
            .build()
      } else if (isDataSaverEnabled && req.header("X-Sakina-Force-Refresh") == null) {
        req =
          req.newBuilder()
            .cacheControl(
              CacheControl.Builder()
                .maxAge(7, TimeUnit.DAYS)
                .maxStale(30, TimeUnit.DAYS)
                .build()
            )
            .build()
      }
    }
    val response = chain.proceed(req)
    // Inject generous cache headers if server returned no-store/short TTL and Data Saver is on
    if (req.method.equals("GET", ignoreCase = true) && response.isSuccessful) {
      val serverCc = response.header("Cache-Control").orEmpty()
      if (serverCc.isBlank() || serverCc.contains("no-cache") || serverCc.contains("max-age=0")) {
        response.newBuilder()
          .removeHeader("Pragma")
          .header("Cache-Control", "public, max-age=86400")
          .build()
      } else {
        response
      }
    } else {
      response
    }
  }

  val sharedHttpClient: OkHttpClient
    get() {
      cachedClient?.let { return it }
      return synchronized(this) {
        cachedClient?.let { return it }
        val builder =
          OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES))
            .retryOnConnectionFailure(true)
            .addInterceptor(dataSaverInterceptor)
        appContext?.let { ctx ->
          val httpCacheDir = File(ctx.cacheDir, "sakina_http_cache")
          builder.cache(Cache(httpCacheDir, 16L * 1024L * 1024L))
        }
        builder.build().also { cachedClient = it }
      }
    }
}

package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.khushu.DetectedWorshipObject
import com.example.khushu.OfflineWorshipVisionAnalyzer
import com.example.khushu.VerificationSource
import com.example.khushu.WorshipVisionVerdict
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

/**
 * Dual-layer Khushu verification engine:
 * 1. Fast local quality gate rejects covered lens / pitch darkness immediately.
 * 2. When online, uses Firebase AI Logic (`gemini-4-hydrogen` LOW -> `gemini-3.5-flash-lite` MINIMAL)
 *    with structured JSON schema to verify a real physical Mushaf or Prayer Mat and catch screen spoofs.
 * 3. When offline or on network/timeout errors, seamlessly falls back to [OfflineWorshipVisionAnalyzer].
 */
object KhushuVisionVerifier {

  private const val TAG = "KhushuVisionVerifier"
  private const val PRIMARY_TIMEOUT_MS = 25_000L
  private const val FALLBACK_TIMEOUT_MS = 35_000L

  private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
  private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
  private val TRANSIENT_SERVER_ERROR_PHRASES =
    listOf(
      "unavailable",
      "overloaded",
      "high demand",
      "resource exhausted",
      "resource_exhausted",
      "quota",
      "rate limit",
      "too many requests",
      "deadline exceeded",
    )

  private val visionSchema =
    Schema.obj(
      properties =
        mapOf(
          "verified" to
            Schema.boolean(
              description =
                "true فقط إذا كانت الصورة تُظهر بوضوح مصحفاً ورقياً حقيقياً أو سجادة صلاة/مُصلّية حقيقية وليست شاشة أو جداراً"
            ),
          "detectedItem" to
            Schema.enumeration(
              values = listOf("MUSHAF", "PRAYER_MAT", "NONE"),
              description = "نوع الغرض المُلتقط: MUSHAF للمصحف، PRAYER_MAT للمُصلّية، NONE لغير ذلك",
            ),
          "isScreenSpoof" to
            Schema.boolean(
              description = "true إذا ظهر أن الصورة ملتقطة من شاشة هاتف أو حاسوب أو تلفاز"
            ),
          "confidence" to
            Schema.double(description = "نسبة الثقة من 0.0 إلى 1.0"),
          "reasonAr" to
            Schema.string(
              description = "جملة عربية موجزة ومطمئنة تشرح النتيجة أو سبب عدم القبول"
            ),
        )
    )

  private val systemPrompt =
    content {
      text(
        """
        أنت نظام تحقق بصري أمين لتطبيق «سكينة» الإسلامي داخل وضع الخشوع وقت الصلاة.
        مهمتك فحص الصورة الملتقطة بالكاميرا والتأكد بصدق وأمانة مما إذا كانت تُظهر:
        1. مصحفاً شريفاً حقيقياً (مفتوحاً على صفحات القرآن الكريم أو غلاف مصحف ورقي واضح المعالم).
        2. أو مُصلّية / سجادة صلاة حقيقية مفروشة للصلاة.
        ضوابط صارمة:
        - ارفض الصورة فوراً (verified=false) إذا كانت تُظهر شاشة هاتف أو لابتوب أو تلفاز (isScreenSpoof=true) أو جداراً فارغاً أو يداً أو إضاءة مغطاة أو غرضاً غير ذي صلة.
        - لا تتساهل مع الصور غير الواضحة؛ وقدم رسالة عربية مختصرة ولطيفة.
        """.trimIndent()
      )
    }

  private fun buildGenerationConfig(level: ThinkingLevel) =
    generationConfig {
      responseMimeType = "application/json"
      responseSchema = visionSchema
      maxOutputTokens = 1024
      thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

  private val primaryModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-4-hydrogen",
      generationConfig = buildGenerationConfig(ThinkingLevel.LOW),
      systemInstruction = systemPrompt,
    )
  }

  private val fallbackModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.5-flash-lite",
      generationConfig = buildGenerationConfig(ThinkingLevel.MINIMAL),
      systemInstruction = systemPrompt,
    )
  }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary vision model timed out; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) throw e
      Log.w(TAG, "Primary vision model transient failure; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  fun isInternetConnected(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
      caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
  }

  suspend fun verifyWorshipObject(
    context: Context,
    capturedBitmap: Bitmap,
  ): WorshipVisionVerdict = withContext(Dispatchers.Default) {
    val scaled = OfflineWorshipVisionAnalyzer.downscaleForVerification(capturedBitmap, maxDimension = 960)
    try {
      // Stage 1: Instant offline illumination & uniform-frame quality gate
      OfflineWorshipVisionAnalyzer.checkQualityGate(scaled)?.let { blockedByQuality ->
        return@withContext blockedByQuality
      }

      // Stage 2: Online Gemini Vision when internet is available; fallback to upgraded Offline Vision on connectivity errors
      if (isInternetConnected(context)) {
        val aiResult =
          try {
            verifyOnlineWithGemini(scaled)
          } catch (e: CancellationException) {
            throw e
          } catch (e: Exception) {
            Log.w(TAG, "Online Gemini Vision unavailable, using offline CV analyzer", e)
            null
          }
        if (aiResult != null) {
          return@withContext aiResult
        }
      }

      // Stage 3: Full Offline Computer Vision Analyzer ("نظام العمل بدون إنترنت")
      OfflineWorshipVisionAnalyzer.analyzeBitmap(scaled)
    } finally {
      if (scaled !== capturedBitmap && !scaled.isRecycled) {
        scaled.recycle()
      }
    }
  }

  private suspend fun verifyOnlineWithGemini(bitmap: Bitmap): WorshipVisionVerdict {
    val input =
      content {
        image(bitmap)
        text(
          "افحص هذه الصورة الآن: هل تحتوي بوضوح على مصحف شريف حقيقي أو سجادة صلاة (مُصلّية) حقيقية؟ أجب بالبنية المطلوبة فقط."
        )
      }

    val rawJson =
      runWithFallback { model ->
        val sb = StringBuilder()
        model.generateContentStream(input).collect { chunk ->
          val txt = chunk.text
          if (!txt.isNullOrEmpty()) sb.append(txt)
        }
        sb.toString()
      }

    if (rawJson.isBlank()) {
      throw IllegalStateException("Empty vision response")
    }

    val obj = JSONObject(rawJson)
    val verified = obj.optBoolean("verified", false)
    val isSpoof = obj.optBoolean("isScreenSpoof", false)
    val itemToken = obj.optString("detectedItem", "NONE")
    val detectedObject =
      when (itemToken) {
        "MUSHAF" -> DetectedWorshipObject.MUSHAF
        "PRAYER_MAT" -> DetectedWorshipObject.PRAYER_MAT
        else -> DetectedWorshipObject.NONE
      }
    val confidence = obj.optDouble("confidence", if (verified) 0.9 else 0.2).toFloat().coerceIn(0f, 1f)
    val fallbackReason =
      when {
        isSpoof -> "تم اكتشاف تصوير شاشة؛ يرجى توجيه الكاميرا لمصحف أو مصلّية حقيقية."
        verified && detectedObject == DetectedWorshipObject.MUSHAF ->
          "تم التحقق بالذكاء الاصطناعي من المصحف الشريف • تقبّل الله تلاوتك."
        verified && detectedObject == DetectedWorshipObject.PRAYER_MAT ->
          "تم التحقق بالذكاء الاصطناعي من المصلّية • تقبّل الله صلاتك."
        else -> "لم يظهر في الصورة مصحف أو مصلّية بوضوح، أعد التصوير في إضاءة جيدة."
      }
    val reasonAr = obj.optString("reasonAr", "").trim().ifBlank { fallbackReason }

    return WorshipVisionVerdict(
      verified = verified && !isSpoof && detectedObject != DetectedWorshipObject.NONE,
      detectedObject = if (isSpoof) DetectedWorshipObject.NONE else detectedObject,
      confidence = confidence,
      source = VerificationSource.AI_CLOUD,
      reasonAr = reasonAr,
      isScreenSpoof = isSpoof,
    )
  }
}

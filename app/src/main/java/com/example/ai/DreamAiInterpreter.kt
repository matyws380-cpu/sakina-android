package com.example.ai

import android.util.Log
import com.example.model.DreamAiAnalysisResult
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
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

object DreamAiInterpreter {

  private const val TAG = "DreamAiInterpreter"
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

  private val dreamSchema =
    Schema.obj(
      properties =
        mapOf(
          "classification" to
            Schema.enumeration(
              values = listOf("رؤيا صالحة", "تنبيه وإرشاد", "حديث نفس"),
              description = "تصنيف المنام وفق ضوابط السنة النبوية",
            ),
          "summary" to
            Schema.string(
              description =
                "خلاصة تعبير الرؤيا بلغة عربية فصيحة لطيفة مبنية على أصول ابن سيرين والنابلسي دون جزم بالغيب"
            ),
          "matchedSymbols" to
            Schema.array(
              items =
                Schema.obj(
                  properties =
                    mapOf(
                      "symbol" to Schema.string(description = "الرمز المذكور في المنام"),
                      "meaning" to Schema.string(description = "دلالة الرمز التراثية باختصار"),
                    )
                ),
              description = "أبرز الرموز المستخلصة من المنام",
            ),
          "practicalAdvice" to
            Schema.string(description = "نصيحة عملية أو إيمانية هادئة تناسب سياق المنام"),
          "etiquetteReminder" to
            Schema.string(
              description = "تذكير بآداب الرؤيا النبوية (الشكر أو الاستعاذة وستر المكروه)"
            ),
        )
    )

  private val systemPrompt =
    content {
      text(
        """
        أنت مساعد إسلامي وقور متخصص في تعبير الرؤى وفق منهج العلماء (ابن سيرين والنابلسي) وضوابط السنة النبوية.
        التزم دائماً بما يلي:
        ١. التفسير اجتهاد وظن واستئناس بالخير؛ لا تجزم بالغيب ولا تحكم على الناس ولا تُفتِ بأحكام شرعية من المنامات.
        ٢. فرّق بين الرؤيا الصالحة، والتنبيه الإيماني، وحديث النفس اليومي.
        ٣. اجعل الأسلوب مطمئناً وموجزاً، وإذا احتوى المنام على ما يكره المرء فاجعل التوجيه رفيقاً ومذكراً بالاستعاذة وأذكار الحفظ.
        ٤. أجب باللغة العربية الفصيحة فقط وبحسب البنية المطلوبة.
        """.trimIndent()
      )
    }

  private fun buildGenerationConfig(level: ThinkingLevel) =
    generationConfig {
      responseMimeType = "application/json"
      responseSchema = dreamSchema
      maxOutputTokens = 4096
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
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) throw e
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  suspend fun interpretDream(dreamText: String): DreamAiAnalysisResult {
    val trimmed = dreamText.trim()
    val prompt =
      "الرجاء تعبير هذه الرؤيا باختصار وحكمة وفق أصول التفسير المعتمدة:\n\n$trimmed"

    val jsonString =
      runWithFallback { model ->
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
          val delta = chunk.text
          if (!delta.isNullOrEmpty()) {
            buffer.append(delta)
          }
        }
        buffer.toString()
      }

    if (jsonString.isBlank()) {
      throw IllegalStateException("لم يُرجع الخادم نتيجة لتعبير الرؤيا.")
    }

    val obj = JSONObject(jsonString)
    val classification = obj.optString("classification", "رؤيا صالحة")
    val summary = obj.getString("summary")
    val symArray = obj.optJSONArray("matchedSymbols") ?: JSONArray()
    val symbols =
      buildList {
        for (i in 0 until symArray.length()) {
          val entry = symArray.optJSONObject(i) ?: continue
          val sym = entry.optString("symbol")
          val meaning = entry.optString("meaning")
          if (sym.isNotBlank() && meaning.isNotBlank()) {
            add(sym to meaning)
          }
        }
      }
    val practicalAdvice = obj.optString("practicalAdvice")
    val etiquetteReminder = obj.optString("etiquetteReminder")

    return DreamAiAnalysisResult(
      summary = summary,
      classification = classification,
      matchedSymbols = symbols,
      practicalAdvice = practicalAdvice,
      etiquetteReminder = etiquetteReminder,
      isFromAi = true,
      isFromCache = false,
    )
  }
}

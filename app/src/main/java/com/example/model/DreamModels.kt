package com.example.model

data class DreamSymbolEntry(
  val id: String,
  val keyword: String,
  val category: DreamCategory,
  val classicalMeaning: String,
  val positiveIndicators: String,
  val advisoryNote: String,
  val sourceRef: String,
)

enum class DreamCategory(val arabicTitle: String) {
  WORSHIP("العبادات والقرآن"),
  NATURE("الماء والطبيعة"),
  TRAVEL("السفر والطريق"),
  PROVISION("الرزق والطعام"),
  EMOTIONS("الأحوال والمشاعر"),
  PEOPLE("الناس والأهل"),
}

data class DreamJournalEntry(
  val id: String,
  val title: String,
  val dreamText: String,
  val interpretationSummary: String,
  val classification: String, // "رؤيا صالحة" | "تنبيه وإرشاد" | "حديث نفس"
  val hijriDate: String,
  val createdAtMillis: Long,
  val isAiAssisted: Boolean = false,
)

data class DreamAiAnalysisResult(
  val summary: String,
  val classification: String,
  val matchedSymbols: List<Pair<String, String>>,
  val practicalAdvice: String,
  val etiquetteReminder: String,
  val isFromAi: Boolean,
  val isFromCache: Boolean = false,
)

package com.example.data

data class FatimiTasbihStep(
  val dhikr: String,
  val target: Int,
  val subtitle: String,
)

/**
 * Pure JVM helper for the Sunnah post-prayer Tasbih sequence (Fatimi 33-33-34).
 */
object FatimiTasbihSequence {
  val steps: List<FatimiTasbihStep> =
    listOf(
      FatimiTasbihStep("سبحان الله", 33, "المرحلة الأولى • ٣٣"),
      FatimiTasbihStep("الحمد لله", 33, "المرحلة الثانية • ٣٣"),
      FatimiTasbihStep("الله أكبر", 34, "المرحلة الثالثة • ٣٤"),
    )

  fun indexOf(dhikr: String): Int =
    steps.indexOfFirst { it.dhikr == dhikr }.let { if (it >= 0) it else 0 }

  fun targetFor(dhikr: String): Int =
    steps.firstOrNull { it.dhikr == dhikr }?.target ?: 33

  fun nextStep(currentDhikr: String): FatimiTasbihStep {
    val curIdx = steps.indexOfFirst { it.dhikr == currentDhikr }
    return if (curIdx < 0) steps.first() else steps[(curIdx + 1) % steps.size]
  }
}

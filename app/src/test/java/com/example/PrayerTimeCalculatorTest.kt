package com.example

import com.example.adhan.PrayerAlarmScheduler
import com.example.domain.PrayerTimeCalculator
import com.example.model.CalculationMethod
import com.example.model.PrayerType
import com.example.model.PresetCities
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerTimeCalculatorTest {

  @Test
  fun cairoSchedule_hasStrictChronologicalOrder() {
    val cairo = PresetCities.findById("cairo")
    val cal =
      Calendar.getInstance(TimeZone.getTimeZone(cairo.timeZoneId)).apply {
        set(2026, Calendar.MARCH, 15, 3, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }

    val schedule =
      PrayerTimeCalculator.calculateSchedule(
        city = cairo,
        method = CalculationMethod.EGYPTIAN,
        nowMillis = cal.timeInMillis,
      )

    assertEquals(6, schedule.entries.size)
    for (i in 0 until schedule.entries.lastIndex) {
      assertTrue(
        "Expected ${schedule.entries[i].type} before ${schedule.entries[i + 1].type}",
        schedule.entries[i].timeMillis < schedule.entries[i + 1].timeMillis,
      )
    }
  }

  @Test
  fun cairoQiblaBearing_isSouthEastAround136Degrees() {
    val cairo = PresetCities.findById("cairo")
    val bearing = PrayerTimeCalculator.calculateQiblaBearing(cairo.latitude, cairo.longitude)
    assertTrue("Expected Cairo Qibla near 136°, got $bearing", bearing in 132.0..140.0)
  }

  @Test
  fun ummAlQura_ishaIs90MinutesAfterMaghrib() {
    val makkah = PresetCities.findById("makkah")
    val cal =
      Calendar.getInstance(TimeZone.getTimeZone(makkah.timeZoneId)).apply {
        set(2026, Calendar.JUNE, 10, 12, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }

    val schedule =
      PrayerTimeCalculator.calculateSchedule(
        city = makkah,
        method = CalculationMethod.UMM_AL_QURA,
        nowMillis = cal.timeInMillis,
      )

    val maghrib = schedule.entries[4].timeMillis
    val isha = schedule.entries[5].timeMillis
    val diffMinutes = (isha - maghrib) / 60_000L
    assertEquals(90L, diffMinutes)
  }

  @Test
  fun nawafilTimes_duhaAndLastThird_arePopulated() {
    val cairo = PresetCities.findById("cairo")
    val cal =
      Calendar.getInstance(TimeZone.getTimeZone(cairo.timeZoneId)).apply {
        set(2026, Calendar.APRIL, 10, 12, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val schedule =
      PrayerTimeCalculator.calculateSchedule(
        city = cairo,
        method = CalculationMethod.EGYPTIAN,
        nowMillis = cal.timeInMillis,
      )
    assertTrue(schedule.duhaFormattedTime.isNotBlank())
    assertTrue(schedule.lastThirdNightFormattedTime.isNotBlank())
  }

  @Test
  fun iqamahTarget_picksCurrentWindowAfterAdhanAndSkipsDisabledOrSunrise() {
    val cairo = PresetCities.findById("cairo")
    val cal =
      Calendar.getInstance(TimeZone.getTimeZone(cairo.timeZoneId)).apply {
        set(2026, Calendar.MAY, 15, 0, 1, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val dayStart = cal.timeInMillis
    val todaySchedule =
      PrayerTimeCalculator.calculateSchedule(cairo, CalculationMethod.EGYPTIAN, dayStart)
    val tomorrowSchedule =
      PrayerTimeCalculator.calculateSchedule(cairo, CalculationMethod.EGYPTIAN, dayStart + 86_400_000L)

    val dhuhrTime = todaySchedule.entries.first { it.type == PrayerType.DHUHR }.timeMillis
    val sunriseTime = todaySchedule.entries.first { it.type == PrayerType.SUNRISE }.timeMillis

    // 5 minutes after Dhuhr Adhan with 15 min delay -> selects Dhuhr Iqamah at dhuhrTime + 15 min
    val activeDhuhrIqamah =
      PrayerAlarmScheduler.computeNextIqamahTarget(
        todayEntries = todaySchedule.entries,
        tomorrowEntries = tomorrowSchedule.entries,
        disabledPrayerAlerts = emptySet(),
        nowMillis = dhuhrTime + 5L * 60_000L,
        iqamahDelayMinutes = 15,
      )
    assertNotNull(activeDhuhrIqamah)
    assertEquals(PrayerType.DHUHR, activeDhuhrIqamah!!.prayerType)
    assertEquals(dhuhrTime + 15L * 60_000L, activeDhuhrIqamah.triggerAtMillis)

    // Right at Sunrise: Sunrise never gets Iqamah -> selects Dhuhr Iqamah
    val afterSunrise =
      PrayerAlarmScheduler.computeNextIqamahTarget(
        todayEntries = todaySchedule.entries,
        tomorrowEntries = tomorrowSchedule.entries,
        disabledPrayerAlerts = emptySet(),
        nowMillis = sunriseTime + 60_000L,
        iqamahDelayMinutes = 15,
      )
    assertEquals(PrayerType.DHUHR, afterSunrise?.prayerType)

    // If Dhuhr is disabled, skips Dhuhr and schedules Asr Iqamah
    val skippedDhuhr =
      PrayerAlarmScheduler.computeNextIqamahTarget(
        todayEntries = todaySchedule.entries,
        tomorrowEntries = tomorrowSchedule.entries,
        disabledPrayerAlerts = setOf(PrayerType.DHUHR.name),
        nowMillis = dhuhrTime + 60_000L,
        iqamahDelayMinutes = 15,
      )
    assertEquals(PrayerType.ASR, skippedDhuhr?.prayerType)
  }
}

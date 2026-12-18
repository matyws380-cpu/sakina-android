package com.example.domain

import com.example.model.CalculationMethod
import com.example.model.CityLocation
import com.example.model.PrayerSchedule
import com.example.model.PrayerTimeEntry
import com.example.model.PrayerType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

  private const val KAABA_LAT = 21.422487
  private const val KAABA_LNG = 39.826206

  fun calculateSchedule(
    city: CityLocation,
    method: CalculationMethod,
    nowMillis: Long = System.currentTimeMillis(),
    offsetsMinutes: Map<String, Int> = emptyMap(),
  ): PrayerSchedule {
    val timeZone = TimeZone.getTimeZone(city.timeZoneId)
    val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }

    val todayEntries = computeDayEntries(cal, city, method, timeZone, offsetsMinutes)
    val tomorrowCal =
      (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
    val tomorrowEntries = computeDayEntries(tomorrowCal, city, method, timeZone, offsetsMinutes)

    val upcomingToday = todayEntries.firstOrNull { it.timeMillis > nowMillis && it.type != PrayerType.SUNRISE }
      ?: todayEntries.firstOrNull { it.timeMillis > nowMillis }

    val nextPrayer: PrayerTimeEntry
    val finalEntries: List<PrayerTimeEntry>
    if (upcomingToday != null) {
      nextPrayer = upcomingToday
      finalEntries = todayEntries.map { it.copy(isNext = it.type == nextPrayer.type) }
    } else {
      nextPrayer = tomorrowEntries.first()
      finalEntries = todayEntries.map { it.copy(isNext = false) }
    }

    val formatter = SimpleDateFormat("hh:mm a", Locale("ar")).apply { this.timeZone = timeZone }
    val fajrEntry = todayEntries.firstOrNull { it.type == PrayerType.FAJR }
    val imsakMillis = (fajrEntry?.timeMillis ?: 0L) - 10L * 60_000L
    val imsakFormatted = if (fajrEntry != null) formatter.format(Date(imsakMillis)) else ""

    val sunriseEntry = todayEntries.firstOrNull { it.type == PrayerType.SUNRISE }
    val duhaMillis = (sunriseEntry?.timeMillis ?: 0L) + 20L * 60_000L
    val duhaFormatted = if (sunriseEntry != null) formatter.format(Date(duhaMillis)) else ""

    val maghribEntry = todayEntries.firstOrNull { it.type == PrayerType.MAGHRIB }
    val tomorrowFajrEntry = tomorrowEntries.firstOrNull { it.type == PrayerType.FAJR }
    val nightValid =
      maghribEntry != null && tomorrowFajrEntry != null && tomorrowFajrEntry.timeMillis > maghribEntry.timeMillis
    val midnightFormatted =
      if (nightValid) {
        val nightDuration = tomorrowFajrEntry!!.timeMillis - maghribEntry!!.timeMillis
        val midnightMillis = maghribEntry.timeMillis + nightDuration / 2L
        formatter.format(Date(midnightMillis))
      } else {
        ""
      }
    val lastThirdFormatted =
      if (nightValid) {
        val nightDuration = tomorrowFajrEntry!!.timeMillis - maghribEntry!!.timeMillis
        val lastThirdMillis = maghribEntry.timeMillis + (nightDuration * 2L) / 3L
        formatter.format(Date(lastThirdMillis))
      } else {
        ""
      }

    val remaining = (nextPrayer.timeMillis - nowMillis).coerceAtLeast(0L)
    return PrayerSchedule(
      entries = finalEntries,
      nextPrayer = nextPrayer,
      remainingMillis = remaining,
      duhaFormattedTime = duhaFormatted,
      lastThirdNightFormattedTime = lastThirdFormatted,
      imsakFormattedTime = imsakFormatted,
      midnightFormattedTime = midnightFormatted,
      calculatedAtMillis = nowMillis,
    )
  }

  private fun computeDayEntries(
    dayCal: Calendar,
    city: CityLocation,
    method: CalculationMethod,
    timeZone: TimeZone,
    offsetsMinutes: Map<String, Int>,
  ): List<PrayerTimeEntry> {
    val year = dayCal.get(Calendar.YEAR)
    val month = dayCal.get(Calendar.MONTH) + 1
    val day = dayCal.get(Calendar.DAY_OF_MONTH)

    val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
    val d = jd - 2451545.0

    val g = fixAngle(357.529 + 0.98560028 * d)
    val q = fixAngle(280.459 + 0.98564736 * d)
    val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))

    val e = 23.439 - 0.00000036 * d
    val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
    val decl = asinDeg(sinDeg(e) * sinDeg(l))
    val eqT = q / 15.0 - fixHour(ra)

    val tzOffsetHours = timeZone.getOffset(dayCal.timeInMillis) / 3_600_000.0
    val dhuhr = 12.0 + tzOffsetHours - city.longitude / 15.0 - eqT

    val sunrise = dhuhr - sunHourAngle(0.833, city.latitude, decl)
    val sunset = dhuhr + sunHourAngle(0.833, city.latitude, decl)
    val fajr = dhuhr - sunHourAngle(method.fajrAngle, city.latitude, decl)

    val asrShadowAngle = -atanDeg(1.0 / (1.0 + tanDeg(abs(city.latitude - decl))))
    val asr = dhuhr + sunHourAngle(asrShadowAngle, city.latitude, decl)

    val maghrib = sunset
    val isha =
      if (method.ishaIntervalMinutes != null) {
        maghrib + method.ishaIntervalMinutes / 60.0
      } else {
        dhuhr + sunHourAngle(method.ishaAngle, city.latitude, decl)
      }

    val formatter =
      SimpleDateFormat("hh:mm a", Locale("ar")).apply { this.timeZone = timeZone }

    val rawTimes =
      listOf(
        PrayerType.FAJR to fajr,
        PrayerType.SUNRISE to sunrise,
        PrayerType.DHUHR to dhuhr,
        PrayerType.ASR to asr,
        PrayerType.MAGHRIB to maghrib,
        PrayerType.ISHA to isha,
      )

    return rawTimes.map { (type, decimalHour) ->
      val offsetMin = (offsetsMinutes[type.name] ?: 0).coerceIn(-20, 20)
      val millis = decimalHourToMillis(dayCal, decimalHour) + offsetMin * 60_000L
      PrayerTimeEntry(
        type = type,
        formattedTime = formatter.format(Date(millis)),
        timeMillis = millis,
      )
    }
  }

  private fun decimalHourToMillis(baseCal: Calendar, decimalHour: Double): Long {
    val normalized = fixHour(decimalHour)
    val hours = floor(normalized).toInt()
    val minutes = ((normalized - hours) * 60.0).toInt().coerceIn(0, 59)
    val target =
      (baseCal.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, hours)
        set(Calendar.MINUTE, minutes)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    return target.timeInMillis
  }

  private fun julianDate(year: Int, month: Int, day: Int): Double {
    var y = year
    var m = month
    if (m <= 2) {
      y -= 1
      m += 12
    }
    val a = floor(y / 100.0)
    val b = 2 - a + floor(a / 4.0)
    return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
  }

  private fun sunHourAngle(angleDeg: Double, latDeg: Double, declDeg: Double): Double {
    val numerator = -sinDeg(angleDeg) - sinDeg(latDeg) * sinDeg(declDeg)
    val denominator = cosDeg(latDeg) * cosDeg(declDeg)
    val cosH = (numerator / denominator).coerceIn(-1.0, 1.0)
    return acosDeg(cosH) / 15.0
  }

  fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
    val lat1 = Math.toRadians(latitude)
    val lng1 = Math.toRadians(longitude)
    val lat2 = Math.toRadians(KAABA_LAT)
    val lng2 = Math.toRadians(KAABA_LNG)
    val dLng = lng2 - lng1

    val y = sin(dLng) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLng)
    val bearingRad = atan2(y, x)
    return (Math.toDegrees(bearingRad) + 360.0) % 360.0
  }

  fun formatCountdown(remainingMillis: Long): String {
    val totalSeconds = (remainingMillis / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale("ar"), "%02d:%02d:%02d", hours, minutes, seconds)
  }

  fun formatHijriDateArabic(nowMillis: Long = System.currentTimeMillis()): String {
    return try {
      val islamicCal = android.icu.util.IslamicCalendar().apply {
        calculationType = android.icu.util.IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
        timeInMillis = nowMillis
      }
      val day = islamicCal.get(android.icu.util.Calendar.DAY_OF_MONTH)
      val monthIndex = islamicCal.get(android.icu.util.Calendar.MONTH)
      val year = islamicCal.get(android.icu.util.Calendar.YEAR)
      val months =
        listOf(
          "محرم",
          "صفر",
          "ربيع الأول",
          "ربيع الآخر",
          "جمادى الأولى",
          "جمادى الآخرة",
          "رجب",
          "شعبان",
          "رمضان",
          "شوال",
          "ذو القعدة",
          "ذو الحجة",
        )
      val monthName = months.getOrElse(monthIndex) { "" }
      "$day $monthName $year هـ"
    } catch (_: Throwable) {
      ""
    }
  }

  fun formatGregorianDateArabic(nowMillis: Long = System.currentTimeMillis()): String {
    val fmt = SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar"))
    return fmt.format(Date(nowMillis))
  }

  private fun sinDeg(d: Double) = sin(Math.toRadians(d))
  private fun cosDeg(d: Double) = cos(Math.toRadians(d))
  private fun tanDeg(d: Double) = tan(Math.toRadians(d))
  private fun asinDeg(x: Double) = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
  private fun acosDeg(x: Double) = Math.toDegrees(acos(x.coerceIn(-1.0, 1.0)))
  private fun atanDeg(x: Double) = Math.toDegrees(atan(x))
  private fun atan2Deg(y: Double, x: Double) = Math.toDegrees(atan2(y, x))

  private fun fixAngle(a: Double): Double {
    val r = a - 360.0 * floor(a / 360.0)
    return if (r < 0) r + 360.0 else r
  }

  private fun fixHour(h: Double): Double {
    val r = h - 24.0 * floor(h / 24.0)
    return if (r < 0) r + 24.0 else r
  }
}

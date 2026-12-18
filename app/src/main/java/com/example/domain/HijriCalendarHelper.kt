package com.example.domain

import android.icu.util.Calendar
import android.icu.util.IslamicCalendar

data class HijriDayCell(
  val hijriDay: Int,
  val isToday: Boolean,
  val isWhiteDay: Boolean,
  val eventLabel: String?,
  val gregorianDay: Int,
)

data class HijriEventItem(
  val title: String,
  val hijriDateLabel: String,
  val categoryLabel: String,
  val virtueHint: String,
  val isTodayOrActive: Boolean = false,
)

data class HijriMonthGrid(
  val monthTitleArabic: String,
  val hijriYear: Int,
  val hijriMonthZeroBased: Int,
  val leadingEmptySlots: Int,
  val cells: List<HijriDayCell>,
  val upcomingEvents: List<String>,
  val eventItems: List<HijriEventItem> = emptyList(),
)

data class SunnahHabit(
  val id: String,
  val title: String,
  val subtitle: String,
)

data class ConvertedDateResult(
  val year: Int,
  val month1Based: Int,
  val day: Int,
  val monthNameArabic: String,
  val weekdayArabic: String,
)

object SunnahCatalog {
  val dailyHabits: List<SunnahHabit> =
    listOf(
      SunnahHabit("fajr_sunnah", "سنة الفجر القبلية", "ركعتان خفيفتان خير من الدنيا وما فيها"),
      SunnahHabit("duha", "صلاة الضحى", "صلاة الأوابين • ركعتان على الأقل بعد الشروق"),
      SunnahHabit("rawatib", "السنن الرواتب", "12 ركعة في اليوم والليلة لبناء بيت في الجنة"),
      SunnahHabit("witr", "صلاة الوتر وقيام الليل", "ختام صلاة الليل ولو بركعة واحدة"),
      SunnahHabit("daily_wird", "الورد القرآني اليومي", "قراءة الورد المحدد من خطة الختمة"),
      SunnahHabit("charity", "صدقة أو جبر خاطر اليوم", "تبسمك أو صدقة يسيرة تبارك يومك"),
    )

  val fridaySunnahs: List<SunnahHabit> =
    listOf(
      SunnahHabit("fri_ghusl", "الغُسل والتطهر", "الاغتسال يوم الجمعة سنة مؤكدة لكل محتلم"),
      SunnahHabit("fri_siwak_perfume", "السواك والتطيب", "استخدام السواك والتطيب بأحسن الطيب"),
      SunnahHabit("fri_best_clothes", "لبس أحسن الثياب", "التجمل بالملبس النظيف الحسن لصلاة الجمعة"),
      SunnahHabit("fri_early", "التبكير إلى المسجد", "الذهاب مبكراً لنيل أجر الساعات الأولى"),
      SunnahHabit("fri_kahf", "قراءة سورة الكهف", "نور ما بين الجمعتين لمن قرأها يوم الجمعة"),
      SunnahHabit("fri_salawat", "الإكثار من الصلاة على النبي ﷺ", "أكثروا من الصلاة عليّ في يوم الجمعة وليلتها"),
      SunnahHabit("fri_khutbah", "الإنصات التام للخطبة", "ترك الكلام والعبث عند صعود الإمام المنبر"),
      SunnahHabit("fri_dua", "تحري ساعة الإجابة", "الإكثار من الدعاء خاصة آخر ساعة بعد العصر"),
    )
}

object HijriCalendarHelper {

  val hijriMonths =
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

  val gregorianMonthsArabic =
    listOf(
      "يناير",
      "فبراير",
      "مارس",
      "أبريل",
      "مايو",
      "يونيو",
      "يوليو",
      "أغسطس",
      "سبتمبر",
      "أكتوبر",
      "نوفمبر",
      "ديسمبر",
    )

  private val weekdaysArabic =
    listOf("الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد")

  fun gregorianToJulianDay(year: Int, month1Based: Int, day: Int): Long {
    val m = month1Based.coerceIn(1, 12)
    val a = (14 - m) / 12
    val y2 = year.toLong() + 4800L - a
    val m2 = m + 12 * a - 3
    return day.toLong() + ((153L * m2 + 2L) / 5L) + 365L * y2 + y2 / 4L - y2 / 100L + y2 / 400L - 32045L
  }

  fun julianDayToGregorian(jd: Long): ConvertedDateResult {
    val l = jd + 68569L
    val n = (4L * l) / 146097L
    val l2 = l - (146097L * n + 3L) / 4L
    val i = (4000L * (l2 + 1L)) / 1461001L
    val l3 = l2 - (1461L * i) / 4L + 31L
    val j = (80L * l3) / 2447L
    val day = (l3 - (2447L * j) / 80L).toInt()
    val l4 = j / 11L
    val month = (j + 2L - 12L * l4).toInt()
    val year = (100L * (n - 49L) + i + l4).toInt()
    val weekdayIdx = ((jd % 7L + 7L) % 7L).toInt()
    return ConvertedDateResult(
      year = year,
      month1Based = month,
      day = day,
      monthNameArabic = gregorianMonthsArabic.getOrElse(month - 1) { "" },
      weekdayArabic = weekdaysArabic.getOrElse(weekdayIdx) { "" },
    )
  }

  fun hijriToJulianDay(hijriYear: Int, hijriMonth1Based: Int, hijriDay: Int): Long {
    val y = hijriYear.coerceAtLeast(1).toLong()
    val m = hijriMonth1Based.coerceIn(1, 12).toLong()
    val d = hijriDay.coerceIn(1, 30).toLong()
    return ((11L * y + 3L) / 30L) + 354L * y + 30L * m - ((m - 1L) / 2L) + d + 1948440L - 385L
  }

  fun julianDayToHijri(jd: Long): ConvertedDateResult {
    val safeJd = jd.coerceAtLeast(1948440L)
    var y = (((safeJd - 1948440L) * 30L) / 10631L + 1L).toInt().coerceAtLeast(1)
    while (hijriToJulianDay(y + 1, 1, 1) <= safeJd) y++
    while (y > 1 && hijriToJulianDay(y, 1, 1) > safeJd) y--
    var m = 1
    while (m < 12 && hijriToJulianDay(y, m + 1, 1) <= safeJd) m++
    val d = (safeJd - hijriToJulianDay(y, m, 1) + 1L).toInt().coerceIn(1, 30)
    val weekdayIdx = ((safeJd % 7L + 7L) % 7L).toInt()
    return ConvertedDateResult(
      year = y,
      month1Based = m,
      day = d,
      monthNameArabic = hijriMonths.getOrElse(m - 1) { "" },
      weekdayArabic = weekdaysArabic.getOrElse(weekdayIdx) { "" },
    )
  }

  fun convertGregorianToHijri(year: Int, month1Based: Int, day: Int): ConvertedDateResult {
    val clampedDay = day.coerceIn(1, 31)
    val jd = gregorianToJulianDay(year, month1Based, clampedDay)
    return julianDayToHijri(jd)
  }

  fun convertHijriToGregorian(hijriYear: Int, hijriMonth1Based: Int, hijriDay: Int): ConvertedDateResult {
    val jd = hijriToJulianDay(hijriYear, hijriMonth1Based, hijriDay)
    return julianDayToGregorian(jd)
  }

  fun buildMonthGrid(monthOffset: Int = 0, nowMillis: Long = System.currentTimeMillis()): HijriMonthGrid {
    val todayCal =
      IslamicCalendar().apply {
        calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
        timeInMillis = nowMillis
      }
    val todayYear = todayCal.get(Calendar.YEAR)
    val todayMonth = todayCal.get(Calendar.MONTH)
    val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)

    val displayCal =
      IslamicCalendar().apply {
        calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
        timeInMillis = nowMillis
        set(Calendar.DAY_OF_MONTH, 1)
        add(Calendar.MONTH, monthOffset)
      }

    val year = displayCal.get(Calendar.YEAR)
    val month = displayCal.get(Calendar.MONTH)
    val monthTitle = hijriMonths.getOrElse(month) { "" }
    val daysInMonth = displayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    // Saturday = 0 in Arab calendar week header (السبت..الجمعة)
    val dayOfWeek = displayCal.get(Calendar.DAY_OF_WEEK) // Sun=1 .. Sat=7
    val leadingSlots =
      when (dayOfWeek) {
        Calendar.SATURDAY -> 0
        Calendar.SUNDAY -> 1
        Calendar.MONDAY -> 2
        Calendar.TUESDAY -> 3
        Calendar.WEDNESDAY -> 4
        Calendar.THURSDAY -> 5
        Calendar.FRIDAY -> 6
        else -> 0
      }

    val gregCal = java.util.Calendar.getInstance()
    val cells = ArrayList<HijriDayCell>(daysInMonth)
    val events = mutableListOf<String>()
    val structuredEvents = mutableListOf<HijriEventItem>()

    for (day in 1..daysInMonth) {
      displayCal.set(Calendar.DAY_OF_MONTH, day)
      gregCal.timeInMillis = displayCal.timeInMillis
      val event = occasionName(month, day)
      val isTodayCell = year == todayYear && month == todayMonth && day == todayDay
      if (event != null) {
        events.add("$day $monthTitle: $event")
        structuredEvents.add(
          HijriEventItem(
            title = event,
            hijriDateLabel = "$day $monthTitle",
            categoryLabel = occasionCategory(month, day),
            virtueHint = occasionVirtue(month, day),
            isTodayOrActive = isTodayCell,
          )
        )
      }
      cells.add(
        HijriDayCell(
          hijriDay = day,
          isToday = isTodayCell,
          isWhiteDay = day in 13..15,
          eventLabel = event,
          gregorianDay = gregCal.get(java.util.Calendar.DAY_OF_MONTH),
        )
      )
    }

    events.add("الأيام البيض المستحب صيامها: ١٣ و١٤ و١٥ من الشهر")
    structuredEvents.add(
      HijriEventItem(
        title = "الأيام البيض المستحب صيامها",
        hijriDateLabel = "١٣ - ١٥ $monthTitle",
        categoryLabel = "صيام تطوع",
        virtueHint = "صيام ثلاثة أيام من كل شهر يعدل صيام الدهر كله.",
        isTodayOrActive = year == todayYear && month == todayMonth && todayDay in 13..15,
      )
    )

    return HijriMonthGrid(
      monthTitleArabic = monthTitle,
      hijriYear = year,
      hijriMonthZeroBased = month,
      leadingEmptySlots = leadingSlots,
      cells = cells,
      upcomingEvents = events.distinct(),
      eventItems = structuredEvents.distinctBy { it.hijriDateLabel + it.title },
    )
  }

  private fun occasionName(monthZeroBased: Int, day: Int): String? =
    when {
      monthZeroBased == 0 && day == 1 -> "رأس السنة الهجرية"
      monthZeroBased == 0 && day == 9 -> "تاسوعاء"
      monthZeroBased == 0 && day == 10 -> "يوم عاشوراء"
      monthZeroBased == 2 && day == 12 -> "ذكرى المولد النبوي الشريف"
      monthZeroBased == 6 && day == 27 -> "ذكرى الإسراء والمعراج"
      monthZeroBased == 7 && day == 15 -> "ليلة النصف من شعبان"
      monthZeroBased == 8 && day == 1 -> "أول أيام شهر رمضان المبارك"
      monthZeroBased == 8 && day in 21..29 && day % 2 == 1 -> "العشر الأواخر • ليلة وترية"
      monthZeroBased == 9 && day == 1 -> "عيد الفطر المبارك"
      monthZeroBased == 11 && day in 1..8 -> "العشر الأوائل من ذي الحجة"
      monthZeroBased == 11 && day == 9 -> "يوم عرفة"
      monthZeroBased == 11 && day == 10 -> "عيد الأضحى المبارك"
      else -> null
    }

  private fun occasionCategory(monthZeroBased: Int, day: Int): String =
    when {
      (monthZeroBased == 0 && (day == 9 || day == 10)) ||
        (monthZeroBased == 11 && day == 9) ||
        monthZeroBased == 8 -> "فضائل وعبادة"
      (monthZeroBased == 9 && day == 1) || (monthZeroBased == 11 && day == 10) -> "عيد مبارك"
      else -> "مناسبة هجرية"
    }

  private fun occasionVirtue(monthZeroBased: Int, day: Int): String =
    when {
      monthZeroBased == 0 && day == 9 -> "يُستحب صيام تاسوعاء مع عاشوراء مخالفةً واتباعاً للسنة."
      monthZeroBased == 0 && day == 10 -> "صيام يوم عاشوراء احتساباً على الله يكفّر السنة التي قبله."
      monthZeroBased == 0 && day == 1 -> "مطلع عام هجري جديد؛ جدّد النية وأكثر من الطاعات."
      monthZeroBased == 2 && day == 12 -> "أكثر من الصلاة على النبي ﷺ وقراءة سيرته العطرة."
      monthZeroBased == 6 && day == 27 -> "تأمل عظمة فرض الصلوات الخمس ليلة الإسراء والمعراج."
      monthZeroBased == 7 && day == 15 -> "اغتنم صفاء القلب وصلة الرحم وتهيّأ لاستقبال رمضان."
      monthZeroBased == 8 && day == 1 -> "أقبل على القرآن والقيام والصدقة في شهر الرحمة والغفران."
      monthZeroBased == 8 && day in 21..29 -> "التمس ليلة القدر بالقيام والدعاء: اللهم إنك عفو تحب العفو فاعف عني."
      monthZeroBased == 9 && day == 1 -> "يوم الفرح والشكر وصلة الأرحام بعد إتمام الصيام."
      monthZeroBased == 11 && day in 1..8 -> "ما من أيام العمل الصالح فيها أحب إلى الله من هذه الأيام العشر."
      monthZeroBased == 11 && day == 9 -> "صيام يوم عرفة يكفّر السنة الماضية والباقية، وخير الدعاء دعاء عرفة."
      monthZeroBased == 11 && day == 10 -> "يوم النحر والتكبير وصلة الرحم والأضحية تقرباً إلى الله."
      else -> "اغتنم هذا اليوم بالذكر والطاعة وصلة الرحم."
    }
}

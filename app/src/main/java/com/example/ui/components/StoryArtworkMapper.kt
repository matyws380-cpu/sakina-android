package com.example.ui.components

import androidx.annotation.DrawableRes
import com.example.R

enum class PrayerAtmosphereWindow {
    FAJR,
    DHUHR,
    ASR,
    MAGHRIB,
    ISHA
}

object StoryArtworkMapper {

    fun atmosphereForPrayerName(nextPrayerArabic: String): PrayerAtmosphereWindow {
        val normalized = nextPrayerArabic.trim()
        return when {
            normalized.contains("الفجر") || normalized.contains("الشروق") -> PrayerAtmosphereWindow.FAJR
            normalized.contains("الظهر") || normalized.contains("الجمعة") -> PrayerAtmosphereWindow.DHUHR
            normalized.contains("العصر") -> PrayerAtmosphereWindow.ASR
            normalized.contains("المغرب") -> PrayerAtmosphereWindow.MAGHRIB
            else -> PrayerAtmosphereWindow.ISHA
        }
    }

    @DrawableRes
    fun drawableForPrayerWindow(window: PrayerAtmosphereWindow): Int = when (window) {
        PrayerAtmosphereWindow.FAJR -> R.drawable.vec_dawn_horizon
        PrayerAtmosphereWindow.DHUHR -> R.drawable.img_seerah_madinah_palms
        PrayerAtmosphereWindow.ASR -> R.drawable.img_mosque_golden_sky
        PrayerAtmosphereWindow.MAGHRIB -> R.drawable.img_story_desert_horizon
        PrayerAtmosphereWindow.ISHA -> R.drawable.img_prayer_night_sky
    }

    @DrawableRes
    fun drawableForStoryId(id: String): Int = when {
        // Prophets with desert, dawn, valley, or mountain symbolism (strictly no person depiction)
        id in setOf("p_nuh", "p_yunus", "p_musa", "p_harun") -> R.drawable.img_prophets_ark
        id in setOf("p_adam", "p_idris", "p_hud", "p_salih", "p_shuayb", "p_dhulkifl", "p_ilyas", "p_alyasa") ->
            R.drawable.img_story_desert_horizon
        id in setOf("p_ibrahim", "p_ismail", "p_ishaq", "p_yaqub", "p_yusuf", "p_lut", "p_ayyub") ->
            R.drawable.vec_story_cave_light
        id in setOf("p_dawud", "p_sulaiman", "p_zakariya", "p_yahya", "p_isa") ->
            R.drawable.img_splash_arch
        id == "p_muhammad" -> R.drawable.img_seerah_madinah_palms

        // Companions & Seerah — Madinah courtyards, palm horizons, twilight landscapes, olive cave
        id in setOf("s_abubakr", "s_khadija", "s_aisha", "s_fatimah", "s_asma", "s_talha", "s_zubair") ->
            R.drawable.img_seerah_madinah_palms
        id in setOf("s_umar", "s_uthman", "s_ali", "s_abdurrahman", "s_abuubaydah") ->
            R.drawable.img_mosque_golden_sky
        id in setOf("s_bilal", "s_khalid", "s_salman", "s_abudhar") ->
            R.drawable.img_story_desert_horizon

        // Seerah milestones
        id in setOf("seerah_1", "seerah_2", "seerah_3") -> R.drawable.vec_story_cave_light
        id in setOf("seerah_4", "seerah_5", "seerah_6") -> R.drawable.img_story_desert_horizon
        id in setOf("seerah_7", "seerah_8", "seerah_9", "seerah_10") -> R.drawable.img_seerah_madinah_palms

        // Islamic History eras
        id in setOf("hist_rashidun", "hist_umayyad") -> R.drawable.img_mosque_golden_sky
        id in setOf("hist_abbasid", "hist_andalus") -> R.drawable.img_splash_arch
        id in setOf("hist_ayyubid_mamluk", "hist_ottoman") -> R.drawable.img_prayer_night_sky

        // Scholars — classic Islamic manuscripts & quill ink heritage
        id.startsWith("sch_") -> R.drawable.img_fiqh_manuscript_ink

        // Quranic narratives
        id in setOf("qs_kahf", "qs_khidr") -> R.drawable.vec_story_cave_light
        id in setOf("qs_dhulqarnayn", "qs_feel", "qs_talut") -> R.drawable.img_story_desert_horizon
        id in setOf("qs_sahib_jannatayn", "qs_qarun", "qs_uzayr") -> R.drawable.img_seerah_madinah_palms
        id in setOf("qs_ukhdood", "qs_mumin_firaun", "qs_sabt", "qs_luqman") -> R.drawable.vec_islamic_stars_banner

        else -> R.drawable.img_splash_arch
    }

    @DrawableRes
    fun drawableForSection(sectionKey: String): Int = when (sectionKey.lowercase()) {
        "quran" -> R.drawable.img_mushaf_luxury
        "azkar" -> R.drawable.img_azkar_beads
        "hadith" -> R.drawable.img_hadith_books
        "fiqh", "library" -> R.drawable.img_fiqh_manuscript_ink
        "radio" -> R.drawable.vec_radio_waves
        "dreams", "calendar" -> R.drawable.vec_islamic_stars_banner
        "seerah" -> R.drawable.img_seerah_madinah_palms
        else -> R.drawable.img_mosque_golden_sky
    }
}

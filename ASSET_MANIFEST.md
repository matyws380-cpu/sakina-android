# Sakina (`سكينة`) — Asset Manifest

All visual assets below are bundled locally inside `app/src/main/res/drawable/` for full offline availability, fast startup, and consistent look across compact phones, foldables, and tablets.

## 1. Adaptive Launcher Icon
| Resource | Dimensions | Format | Size | Usage |
| :--- | :--- | :--- | :--- | :--- |
| `ic_sakina_fg.jpg` | `432 x 432` | JPEG (sRGB, stripped EXIF) | 25 KB | Foreground emblem centered on deep emerald (`#0C3827`) inside `ic_launcher_foreground.xml` |
| `ic_launcher_background.xml` | Vector adaptive layer | XML | 183 B | Deep emerald `#0C3827` adaptive icon backing (`mipmap-anydpi-v26`) |

## 2. Editorial & Atmospheric Photographic Artwork (Bundled Offline)
| Resource | Dimensions | Size | Sections / Context |
| :--- | :--- | :--- | :--- |
| `img_mosque_golden_sky.jpg` | `900 x 502` | 75 KB | Home Hero (Asr/Dhuhr fallback), Rashidun/Umayyad eras, Companions architecture |
| `img_seerah_madinah_palms.jpg` | `900 x 506` | 154 KB | Madinah Sanctuary & Seerah milestones, Dhuhr atmosphere, Seerah main tab header |
| `img_story_desert_horizon.jpg` | `900 x 506` | 51 KB | Maghrib atmosphere, Makkah/Hijrah desert journeys, early Prophets horizons |
| `img_prayer_night_sky.jpg` | `900 x 506` | 106 KB | Isha/Tahajjud atmosphere, Andalusian/Ayyubid/Ottoman nocturnal study |
| `img_fiqh_manuscript_ink.jpg` | `900 x 506` | 98 KB | Fiqh & Aqeeda section, Classical Scholars (`sch_*`), Library Editorial header |
| `img_mushaf_luxury.jpg` | `900 x 672` | 139 KB | Quran card preview & Mushaf editorial showcase |
| `img_hadith_books.jpg` | `900 x 672` | 86 KB | Hadith Library cover & Nawawi / Kutub al-Sittah |
| `img_azkar_beads.jpg` | `900 x 672` | 79 KB | Azkar & Tasbih calm section visuals |
| `img_prophets_ark.jpg` | `900 x 502` | 100 KB | Oceanic/Prophetic salvation stories (Nuh, Yunus, Musa) |
| `img_splash_arch.jpg` | `502 x 900` | 93 KB | Architectural arch motifs, Abbasid/Andalus eras, Quranic kingship narratives |

## 3. Custom Original Vector Illustrations (Zero Bitmap Bloat)
| Resource | Viewport | Size | Sections / Context |
| :--- | :--- | :--- | :--- |
| `vec_story_cave_light.xml` | `360 x 202` | 3.1 KB | Cave of Hira / Ashab al-Kahf / contemplative valleys (replaces external text art) |
| `vec_dawn_horizon.xml` | `360 x 202` | 1.7 KB | Fajr & Sunrise atmospheric hero art |
| `vec_radio_waves.xml` | `360 x 180` | 2.0 KB | Quran Radio & audio broadcast studio card |
| `vec_islamic_stars_banner.xml` | `360 x 180` | 2.2 KB | Dream Interpretation (Ru'ya), Islamic Calendar, Night Worship |

## 4. Strict Visual Policy Checks
- Zero depictions or portraits of Prophets, Companions (`رضي الله عنهم`), or Angels.
- Zero baked-in English poster text or promotional typography inside story artwork.
- Zero third-party app watermarks or unverified external hotlinks.
- Total bundled drawable footprint: ~1.0 MB.

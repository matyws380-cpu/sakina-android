# Sakina (`سكينة`) — Asset Licenses & Provenance

This repository maintains a strict policy that all visual assets shipped inside the APK/AAB are original or properly licensed for commercial and non-commercial mobile app distribution without attribution ambiguity or watermark encumbrance.

## Asset Provenance Table

| File (`app/src/main/res/drawable/`) | Origin / Creation Method | License / Rights Status | Notes |
| :--- | :--- | :--- | :--- |
| `ic_sakina_fg.jpg` | Original generated brand artwork commissioned for Sakina and optimized (`432x432`, 25 KB) | Project-owned bespoke brand asset (`Sakina`) | Deep emerald & warm parchment calligraphy emblem; non-infringing, zero external trademarks |
| `img_seerah_madinah_palms.jpg` | Original generated architectural artwork commissioned for Sakina (`900x506`) | Project-owned bespoke visual asset | Depicts calm Islamic limestone courtyard and palm silhouettes; zero human figures |
| `img_story_desert_horizon.jpg` | Original generated landscape artwork commissioned for Sakina (`900x506`) | Project-owned bespoke visual asset | Depicts calm twilight dunes and crescent sky; zero human figures |
| `img_prayer_night_sky.jpg` | Original generated nocturnal courtyard artwork commissioned for Sakina (`900x506`) | Project-owned bespoke visual asset | Depicts starry sky and warm brass lantern reflection; zero human figures |
| `img_fiqh_manuscript_ink.jpg` | Original generated scholarly still-life artwork commissioned for Sakina (`900x506`) | Project-owned bespoke visual asset | Depicts clean blank parchment, brass astrolabe, reed pen; zero watermarks |
| `img_mosque_golden_sky.jpg` | Pre-existing project visual asset (`900x502`) | Project-bundled bespoke visual asset | Golden-hour architectural silhouette |
| `img_mushaf_luxury.jpg` | Pre-existing project visual asset (`900x672`) | Project-bundled bespoke visual asset | Warm Mushaf editorial cover visual |
| `img_hadith_books.jpg` | Pre-existing project visual asset (`900x672`) | Project-bundled bespoke visual asset | Bound heritage volumes editorial visual |
| `img_azkar_beads.jpg` | Pre-existing project visual asset (`900x672`) | Project-bundled bespoke visual asset | Calm wooden tasbih beads on warm cloth |
| `img_prophets_ark.jpg` | Pre-existing project visual asset (`900x502`) | Project-bundled bespoke visual asset | Symbolic wooden vessel on calm waters (zero people) |
| `img_splash_arch.jpg` | Pre-existing project visual asset (`502x900`) | Project-bundled bespoke visual asset | Vertical architectural arch framing |
| `vec_story_cave_light.xml` | Hand-authored Android VectorDrawable (`Sakina`) | Original source code (`Sakina` project license) | Pure XML vector paths replacing rejected poster graphic |
| `vec_dawn_horizon.xml` | Hand-authored Android VectorDrawable (`Sakina`) | Original source code (`Sakina` project license) | Pure XML vector paths for Fajr atmosphere |
| `vec_radio_waves.xml` | Hand-authored Android VectorDrawable (`Sakina`) | Original source code (`Sakina` project license) | Pure XML vector paths for Radio player |
| `vec_islamic_stars_banner.xml` | Hand-authored Android VectorDrawable (`Sakina`) | Original source code (`Sakina` project license) | Pure XML vector paths for Calendar & Dreams |
| `widget_*.xml`, `floating_dhikr_*.xml`, `ic_launcher_*.xml` | Hand-authored Android XML drawables | Original source code (`Sakina` project license) | Native UI shapes & adaptive icon layers |

## Typography Assets (`app/src/main/res/font/`)
Local font files (`amiri_*.ttf`, `noto_naskh_arabic_*.ttf`, `cairo_*.ttf`) are bundled under their respective open-source **SIL Open Font License (OFL 1.1)** terms (`Amiri`, `Noto Naskh Arabic`, `Cairo`).

## Verification Policy
- No scraped stock thumbnails, watermarks, or third-party app icons are included.
- All JPEG images were stripped of unnecessary EXIF metadata via ImageMagick (`-strip`) prior to bundling.
- Whenever third-party network media streams are played (e.g., MP3Quran recitations, IslamHouse library PDFs/audio, Islamic Radio streams), content is streamed/linked directly from public official endpoints listed in `/ISLAMIC_CONTENT_SOURCES.md`.

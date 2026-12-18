# Sakina — Comprehensive Technical, Creative, Content & Release Audit (Phase 1)

**تاريخ التدقيق:** 2026-12-14
**التطبيق:** سكينة (`Sakina`) — `com.aistudio.sakina.qmzrkt` (`namespace = "com.example"`)
**الإصدار الحالي:** `versionCode = 1` • `versionName = "1.0"`
**الهدف:** تقييم شامل وصادق للبنية البرمجية، التصميم البصري، الأصول، الموثوقية الخلفية، المصادر الشرعية، وجاهزية النشر تمهيداً لإعادة الابتكار والتطوير المرحلي.

---

## 1. ملخص البنية الحالية (Architecture Overview)

- **الواجهة وتجربة المستخدم:** Android + Kotlin + Jetpack Compose + Material 3 (`compileSdk = 36`, `minSdk = 24`, `targetSdk = 36`)، بنشاط رئيسي واحد (`MainActivity`) يدعم `enableEdgeToEdge()` والاتجاه العربي الصحيح `LayoutDirection.Rtl`.
- **إدارة الحالة:** نمط MVVM عبر `SakinaViewModel` (`StateFlow<SakinaUiState>`) و`SakinaPreferencesRepository` المبني على **DataStore Preferences** (مكتبات Room معلّقة وغير مستخدمة).
- **الشبكة والتخزين المؤقت:** Retrofit + OkHttp + Moshi عبر `SakinaNetworkCache` مع ذاكرة قرصية `16 MB` ووضع توفير الإنترنت `dataSaverEnabled`.
- **الصوتيات:** Media3 ExoPlayer + `SakinaAudioService` (`MediaSessionService`) + `SurahAudioDownloadManager` للتحميل أوفلاين + `AdhanPlaybackService` للأذان.
- **مفسّر الرؤى:** `DreamInterpretationRepository` (موسوعة رموز أوفلاين مصنفة بالكتاب والسنة وكلام المعبرين) + `DreamAiInterpreter` عبر `Firebase.ai`، دون إظهار أي طابع ذكاء اصطناعي سطحي في الواجهة.

---

## 2. نقاط القوة الحالية (What Works Well)

1. **توفر بيانات شاملة أوفلاين:**
   - مصحف كامل مدمج (حفص، ورش، قالون مع فهرسة صفحات المدينة الـ 604 وجزء/حزب وبيانات السور).
   - ملفات حديثية مدمجة (الأربعون النووية، القدسية، ومختارات مسند أحمد، رياض الصالحين، بلوغ المرام، والأدب المفرد) مع دعم جلب الكتب الستة والموطأ عند الاتصال.
   - محتوى أذكار الصباح والمساء والنوم والصلاة، الرقية، أسماء الله الحسنى، قصص الأنبياء والصحابة والسيرة، الفقه المقارن، والتقويم الهجري.
2. **منظومة الخطوط العربية المدمجة محلياً:**
   - وجود `amiri.ttf` و`noto_naskh_arabic.ttf` و`cairo.ttf` في `res/font/` دون الاعتماد على خطوط الإنترنت.
3. **تجربة قراءة المصحف الأساسية:**
   - قراءة صفحية `HorizontalPager` RTL، أوضاع الورق الـ 5 (`PARCHMENT`, `MIDNIGHT`, `IVORY`, `EMERALD`, `OLED`)، ألوان التجويد، التفسير والترجمة، العلامات والملاحظات، وتكرار آيات الحفظ.
4. **ميزات خلوة وعبادة عملية:**
   - وضع الخشوع (`KhushuFocusService`, `KhushuLockActivity`)، الذكر العائم (`FloatingDhikrOverlayService`), ويدجات الشاشة الرئيسية (3 Widgets).

---

## 3. المشاكل والقصور الحقيقي (Real Gaps & Technical Debt)

### أ. التصميم البصري وتكرار القوالب (Visual & UX Issues)
1. **تشابه الشاشات وتكرار البطاقات:**
   - أغلب الشاشات (`PrayersHomeScreen`, `WorshipCalendarScreen`, `NamesAndRuqyahScreen`, `IslamicLibraryScreen`, `KhushuScreen`, `QiblaSettingsScreen`) تعتمد على نفس القالب المتكرر: `SakinaEmeraldHeroCard` ثم قائمة عمودية من `SakinaParchmentCard` مما يقلل التمايز الوظيفي والشخصية المستقلة لكل قسم.
2. **صقل شاشة المصحف مقارنة بالمراجع المعتمدة:**
   - في `QuranReaderView.kt`: شريط التقدم السفلي يعرض نصاً مزدحماً في المنتصف مع حاجة لتبسيط الرأس العلوي وإطار المصحف الداخلي المزدوج، وتنسيق سطر `الجزء ١ • ٧ آيات • مدنية` وزخرفة البسملة العلوية بروح المراجع المرفقة (العاجي الدافئ والفحمي الليلي العميق).
3. **ندرة الصور وتنوعها:**
   - المجلد `res/drawable/` يحتوي على 7 ملفات JPG فقط؛ معظم القصص والمواسم وأوقات الصلاة وفئات المكتبة والإذاعات إما بلا صور أو تعيد استخدام نفس الصورة المتكررة (`img_mosque_golden_sky` و`img_prophets_ark`).
4. **أيقونة التطبيق وحجم ملفها:**
   - `ic_sakina_fg.jpg` حجمه `642 KB` كصورة JPG مربعة معتمة داخل `ic_launcher_foreground.xml` (`layer-list`), وهو ما يضخّم الحجم بلا مبرر ويقلل نقاء الأيقونة التكيفية؛ يجب استبدالها بـ Adaptive Vector/PNG عالية الجودة ذات خلفية شفافة داخل المنطقة الآمنة (`66%`).
5. **شوائب نصوص/أيقونات صغيرة:**
   - وجود رمز تعبيري `🔁` في `QuranReaderView.kt:1636` وعلامات `✓` نصية يمكن استبدالها بأيقونات Vector نظيفة متسقة مع Material Symbols.
6. **الانتقالات والحركة (Motion):**
   - غياب انتقالات هادفة بين الشاشات الرئيسية والفرعية أو عند فتح تفاصيل القصص والأذكار، وعدم وجود نظام حركة مركزي يحترم `reduceMotion` في كل شاشة.

### ب. الموثوقية والأذان والمنبهات (Prayer Alarms & System Resilience)
1. **عدم استخدام Exact Alarms:**
   - `PrayerAlarmScheduler` يستخدم `setAndAllowWhileIdle()` فقط، مما يسمح لنظام Android Doze بتأخير الأذان عدة دقائق. يجب استخدام `setExactAndAllowWhileIdle` (أو `setAlarmClock` عند الإذن) في أوقات الصلاة مع التحقق من `AlarmManager.canScheduleExactAlarms()` على Android 12+ وتوجيه المستخدم بلطف إذا كان الإذن معطلاً.
2. **انعدام الاستمرارية بعد إعادة التشغيل أو تغير المنطقة الزمنية:**
   - ملف `AndroidManifest.xml` لا يحتوي على `BroadcastReceiver` يستمع لأحداث `BOOT_COMPLETED`, `LOCKED_BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`, `TIME_SET`, و`TIMEZONE_CHANGED`. إعادة تشغيل الهاتف أو السفر يُفقد المستخدم منبهات الأذان والأذكار حتى يفتح التطبيق يدوياً.
3. **غياب إرشاد تحسين البطارية (Battery Optimization Guidance):**
   - لا توجد بطاقة أو مؤشر صريح في الإعدادات يوضح للمستخدم حالة "دقة المنبهات" و"استثناء توفير البطارية" لضمان عدم توقف الأذان في الخلفية.

### ج. الصوتيات والملفات والتحديثات (Audio, Storage & In-App Updates)
1. **عدم وجود نظام تحديثات مجاني داخل التطبيق:**
   - لا يوجد فحص تحديثات عبر GitHub Releases (`latest.json`)، ولا تنزيل مع تتبع التقدم والتحقق من SHA-256 checksum قبل التثبيت، ولا طبقة جاهزة لتحديثات متجر Google Play تحافظ على التوافق مع سياسات Play Store (تجنب `REQUEST_INSTALL_PACKAGES` وDCL في حزمة المتجر).
2. **إدارة `FileProvider`:**
   - `res/xml/file_paths.xml` يعرّف مسار `cards/` فقط؛ يجب إضافة مسار آمن للملفات المصدّرة أو التحديثات عند التشغيل المباشر.

### د. التوثيق المصدري للمحتوى الديني (Content Attribution)
- النصوص الدينية الحالية غالباً تحتوي على `sourceRef`/`reference`/`grade` نصياً، لكن ينقصها:
  - نموذج توثيق موحّد (`ContentSourceMetadata`) يوضح الكتاب/المؤلف/المرجع/حالة التحقق وملاحظة الخلاف الفقهي أو المعرفي.
  - ملف مرجعي شامل `ISLAMIC_CONTENT_SOURCES.md` يوثّق كل مصدر بصدق ويميز المحتوى المعتمد عن الملخصات التحريرية التي تحتاج لمراجعة علمية إضافية.

---

## 4. خطة العمل المعتمدة (Phases 2 → 9)

1. **المرحلة 2:** ابتكار الهوية البصرية وتطوير `Color.kt`, `Theme.kt`, `Type.kt`, نظام الحركة, وتحديث الأيقونة التكيفية + كتابة `DESIGN_SYSTEM.md`.
2. **المرحلة 3:** توليد وتجهيز أصول وصور أوفلاين متخصصة (بدون أي تصوير للأنبياء أو الصحابة) وضغطها وربطها بكل شاشة + كتابة `ASSET_MANIFEST.md` و`ASSET_LICENSES.md`.
3. **المرحلة 4 و 5:** إعادة تصميم وتطوير الشاشات بشخصية مستقلة لكل قسم (المصحف، الرئيسية، القصص التحريرية، الأذكار الهادئة، السبحة، المكتبة، السيرة، الفقه، الإذاعات، الرؤى، القبلة، التقويم، البحث) مع انتقالات سلسة وإزالة الرموز التعبيرية النصية.
4. **المرحلة 6:** تقوية نظام الأذان (`BootAndTimeChangeReceiver`, Exact Alarms, Battery guidance)، مراجعة الخشوع والصوتيات، وبناء نظام التحديثات المجاني + دعم Play Store Compliance.
5. **المرحلة 7:** إضافة طبقة توثيق المصادر الشرعية (`ContentSourceMetadata`) وإنشاء `ISLAMIC_CONTENT_SOURCES.md` و`PRIVACY_POLICY.md`.
6. **المرحلة 8 و 9:** كتابة وتشغيل اختبارات الوحدة، التحقق من البناء (Debug APK + App Bundle)، وتوثيق `CHANGELOG.md` و`RELEASE_SIGNING_AND_UPDATES.md`.

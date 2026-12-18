# Sakina — Engineering Development Audit & Delivery Status

**آخر تحديث:** 2026-12-18  
**التطبيق:** سكينة (`Sakina`) — `com.aistudio.sakina.qmzrkt` (`namespace = "com.example"`)  
**الإعدادات الأساسية المحفوظة:** `minSdk = 24` • `targetSdk = 36` • `compileSdk = 36.1` • AGP `9.1.1` • Kotlin `2.4.21`

---

## 1. ملخص البنية الحالية (Architecture Overview)

- **الواجهة وتجربة المستخدم:** Android + Kotlin + Jetpack Compose + Material 3 بنشاط رئيسي واحد (`MainActivity`) مع دعم `enableEdgeToEdge()` والاتجاه العربي `LayoutDirection.Rtl` وهوامش النوافذ الآمنة (`WindowInsets`) وتكبير وتصغير التخطيط للشاشات الواسعة (`NavigationBar` / `NavigationRail`).
- **إدارة الحالة والتخزين:** نمط MVVM عبر `SakinaViewModel` (`StateFlow<SakinaUiState>`) و`SakinaPreferencesRepository` المبني على **DataStore Preferences**، مع النسخ الاحتياطي/الاستعادة JSON وإدارة ملفات الأوفلاين عبر `OfflineStorageManager`.
- **الشبكة والتخزين المؤقت:** Retrofit + OkHttp + Moshi عبر `SakinaNetworkCache` مع ذاكرة قرصية ووضع توفير الإنترنت `dataSaverEnabled`.
- **الصوتيات والوسائط:** Media3 ExoPlayer + `SakinaAudioService` (`MediaSessionService`) + `SurahAudioDownloadManager` + `AdhanPlaybackService` + `SakinaSpeechPlayer` بالصوت العربي البشري (`R.raw.salawat_human` + التخزين المؤقت للأذكار في `filesDir/azkar_audio/`).
- **السحابة والذكاء الاصطناعي:** تكامل `Firebase.ai` وFirebase App Check داخل `DreamAiInterpreter` مع موسوعة أوفلاين متوازنة في `DreamInterpretationRepository`.

---

## 2. حالة الإصلاحات والتطوير المنفذة (Completed Engineering & Feature Upgrades)

### الإصلاح الأول: GitHub Actions وبناء الإصدار الموقّع (`/.github/workflows/free-release.yml`)
- **تم التنفيذ:**
  - التحقق الصارم من وجود `KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD` قبل البناء وإيقاف خط العمل بوضوح عند فقدانها.
  - فك ترميز المفتاح إلى مسار مؤقت آمن (`${{ runner.temp }}/sakina-upload.jks`) مع صلاحيات `chmod 600` وتنظيفه دائماً (`if: always()`).
  - بناء `:app:assembleRelease` الموقّع، التحقق من عدم وجود `-unsigned.apk`، استخراج `sha256` من 64 خانة و`fileSizeBytes`، وإصدار `dist/latest.json` مع إصلاح مخرجات التاج (`steps.meta.outputs.tag`).

### الإصلاح الثاني: أمان وموثوقية نظام التحديثات (`com.example.update`)
- **تم التنفيذ:**
  - **التحقق الإلزامي من SHA-256 (`ApkIntegrityVerifier`, `SakinaUpdateManager`):** رفض أي حزمة بدون بصمة SHA-256 صحيحة مكونة من 64 محرفاً سداسي عشري، والتحقق من الملف في `.part` قبل الترقية إلى `.apk`.
  - **فحص توافق الحزمة والشهادة (`verifyApkCompatibility`):** التحقق عبر `PackageManager.getPackageArchiveInfo` من تطابق `packageName`، وعدم انخفاض `versionCode`، وتطابق بصمة شهادة التوقيع (`signingInfo` على API 28+ و`signatures` على API 24–27) داخل كلٍّ من `SakinaUpdateManager` و`PlayStoreUpdateCoordinator`.
  - **تحسين تجربة التنزيل:** إضافة إلغاء التنزيل الفعلي (`cancelDownload`) مع إغلاق اتصال OkHttp وتنظيف ملفات `.part`/`.apk` التالفة، وعرض حجم التحديث والتقدم بالميجابايت في `SakinaAutoUpdateDialog` و`QiblaSettingsScreen`.
  - **استمرارية التثبيت:** الحفاظ على التثبيت الفوري بعد التحقق واستئنافه تلقائياً عند العودة من شاشة صلاحية المصادر غير المعروفة (`ON_RESUME`).

### الإصلاح الثالث: التوثيق التقني والمرجعي
- **تم التنفيذ:**
  - إنشاء ملف [`README.md`](./README.md) شامل ومحدّث بأسس التشغيل والأمان والتحديثات.
  - تحديث [`DEVELOPMENT_AUDIT.md`](./DEVELOPMENT_AUDIT.md) ليعكس الواقع الفعلي للكود والبناء والاختبارات بدلاً من تقرير المرحلة الأولى الأولي.

### التطويرات الوظيفية المضافة للمستخدم
1. **الصوت العربي البشري للصلوات والأذكار (`AzkarHumanAudioCatalog`, `SakinaSpeechPlayer`, `AzkarScreen`, `SakinaViewModel`):**
   - استبدال النغمة الاصطناعية عند التشغيل بصوت بشري مدمج (`R.raw.salawat_human`).
   - تشغيل الأذكار والذكر العائم بصوت بشري مسجل مع تخزين محلي في `filesDir/azkar_audio/` وتراجع مرن إلى TTS العربي للبنود التي لم تُحمّل أو لا يتوفر لها تسجيل مدمج.
2. **التظليل والتتبع التلقائي للآيات أثناء التلاوة (`SurahAyahTimingResolver`, `QuranApiService`, `QuranRepository`, `SakinaAudioController`, `SakinaViewModel`, `QuranReaderView`):**
   - دعم MP3Quran `ayat_timing` و`ayat_timing/reads` مع ربط معرفات القراء الاحتياطية بالاسم المعياري وحفظ الجداول الزمنية محلياً في `filesDir/timing_cache/`.
   - إسناد زمني متناسب ذكي للأوضاع الأوفلاين أو القراء غير المفهرسين زمنياً، مع تحديث موضع المشغل كل `250ms`، وتظليل الآية المتلوة وتمرير الصفحة أو القائمة تلقائياً.
3. **البحث داخل السورة وفلترة القراء (`QuranReaderView`, `QuranMushafScreen`, `MainActivity`):**
   - نافذة بحث مستقلة داخل السورة الحالية بالكلمة (مع تجريد التشكيل) أو رقم الآية والانتقال المباشر لها.
   - حقل بحث فوري باسم القارئ أو الرواية داخل نافذة اختيار القارئ مع حالة فارغة واضحة عند عدم وجود نتائج.

---

## 3. قيود بيئة البناء والاختبار المحلية

- **الاختبارات المحلّية (JVM Unit Tests):** جميع اختبارات المنطق والتحديثات والصلوات والقرآن والصوتيات تعمل محلياً على JVM عبر `./gradlew :app:testDebugUnitTest --tests ...`.
- **اختبار Robolectric (`ExampleRobolectricTest`):** يتطلب تنزيل حزمة `android-all` لـ API 36 عبر الشبكة من مستودعات Maven، لذا يفشل تشغيله في البيئات المعزولة بدون إنترنت؛ بينما يُتحقق من بناء الحزمة الكاملة عبر تجميع Gradle (`compileDebugSources` / `assembleDebug`).
- **الحسابات والإطلاق الفعلي:** إعدادات التوقيع النهائي (`release`) تعتمد على متغيرات البيئة/GitHub Secrets ولا يتم تفعيل أي رفع أو نشر تلقائي على GitHub من بيئة التطوير.

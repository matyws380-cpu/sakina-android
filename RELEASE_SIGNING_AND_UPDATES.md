# دليل التوقيع الأمني، بناء الإصدار، ونظام التحديثات المجاني — سكينة (Sakina)

## ١. معرّف التطبيق والإصدار
- **Application ID**: `com.aistudio.sakina.qmzrkt`
- **Namespace**: `com.example`
- **SDK**: `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36.1`

---

## ٢. التوقيع الرقمي لإصدارات المتجر (Release Signing)
تستخدم تهيئة Gradle (`app/build.gradle.kts`) متغيرات البيئة التالية لبناء حزمة الإصدار الموقعة (`assembleRelease` / `bundleRelease`) دون تخزين أي كلمات مرور داخل الشيفرة المصدرية:

| المتغير | الوظيفة |
| :--- | :--- |
| `KEYSTORE_PATH` | مسار ملف مفتاح الرفع (`my-upload-key.jks` افتراضياً) |
| `STORE_PASSWORD` | كلمة مرور مخزن المفاتيح |
| `KEY_PASSWORD` | كلمة مرور مفتاح الرفع (`alias = "upload"`) |

### إنشاء مفتاح رفع جديد (لمرة واحدة)
```bash
keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```
احتفظ بملف `my-upload-key.jks` في مكان آمن وخارج مستودع Git، ولا تشاركه مطلقاً.

### أوامر البناء
- **حزمة اختبار محلية (`Debug APK / AAB`)**:
  ```bash
  ./gradlew :app:assembleDebug :app:bundleDebug
  ```
- **حزمة نشر رسمية بعد ضبط متغيرات التوقيع (`Release AAB`)**:
  ```bash
  KEYSTORE_PATH=/path/to/my-upload-key.jks STORE_PASSWORD=... KEY_PASSWORD=... ./gradlew :app:bundleRelease
  ```

---

## ٣. نظام التحديثات المجاني عبر GitHub Releases
يستخدم تطبيق سكينة الحزمة `com.example.update` للتحقق المجاني من التحديثات دون خوادم مدفوعة:
1. **مسار المتجر (الافتراضي المتوافق مع Google Play)**:
   - `BuildConfig.ENABLE_SELF_APK_UPDATER = false`.
   - لا يطلب التطبيق إذن `REQUEST_INSTALL_PACKAGES` في `AndroidManifest.xml`.
   - يتحقق التطبيق من ملف البيان `latest.json` عبر `HTTPS` (مقتصر على نطاقات `github.com` / `githubusercontent.com` الموثوقة) وعند توفر إصدار أحدث يفتح صفحة الإصدارات الرسمية عبر المتصفح أو صفحة المتجر.
2. **مسار التوزيع المباشر (Optional Self-Hosted Build)**:
   - عند تفعيل `ENABLE_SELF_APK_UPDATER = true` في بناء مخصص للتوزيع المباشر، يقوم `SakinaUpdateManager` بتنزيل ملف APK إلى مجلد التخزين المؤقت `cache/updates/` ثم التحقق الصارم من بصمة `SHA-256` بمقارنة ثابتة الزمن قبل تمرير الملف لنظام التثبيت عبر `FileProvider`.

### صيغة ملف البيان `latest.json` على GitHub Releases
```json
{
  "versionCode": 2,
  "versionName": "1.1.0",
  "minSupportedVersionCode": 1,
  "apkUrl": "https://github.com/sakina-islamic/sakina-android/releases/download/v1.1.0/sakina-release.apk",
  "sha256": "<64-char lowercase sha256 hex>",
  "releaseNotesAr": "تحسينات في الأداء ومواقيت الصلاة.",
  "mandatory": false,
  "publishedAt": "2026-12-14",
  "releasePageUrl": "https://github.com/sakina-islamic/sakina-android/releases/tag/v1.1.0"
}
```
لحساب البصمة `SHA-256` قبل الرفع:
```bash
sha256sum app-release.apk
```

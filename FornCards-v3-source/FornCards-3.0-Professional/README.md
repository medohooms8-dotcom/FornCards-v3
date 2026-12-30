# FornCards 2.0 — Android Native

تطبيق محلي مساعد لإدارة سجلات بطاقات العملاء وعمليات صرف الخبز داخل المخبز. لا يتصل بمنظومة التموين الرسمية، ولا يتحقق من صلاحية البطاقة أو الرصيد الحكومي، ولا ينفذ أو يعتمد صرفًا حكوميًا. يجب الرجوع إلى الأنظمة والمصادر الرسمية المعتمدة.

## الوظائف المضمنة
- واجهة عربية RTL بسيطة، ألوان كحلي/أزرق/ذهبي، وأيقونة رغيف بلدي.
- إضافة وتعديل وحذف البطاقات (اسم، رقم اختياري، عدد أفراد، حصة يومية مدخلة يدويًا).
- البحث بالاسم أو رقم البطاقة، وملخص لكل بطاقة.
- تسجيل عمليات الصرف محليًا مع التحقق من الحصة اليومية المدخلة داخل التطبيق.
- سجل آخر 500 عملية، مع تعديل الكمية أو حذف العملية، والتحقق من الحصة عند تعديل عملية اليوم.
- تقارير اليوم وآخر 7 أيام والشهر الحالي، ومخطط أسبوعي.
- تقرير لكل بطاقة، وتصدير CSV.
- إنشاء تقارير PDF عبر Android PdfDocument.
- نسخ احتياطي JSON واستعادة بعد التحقق من بنية الملف وعرض تأكيد قبل استبدال البيانات.
- قفل PIN اختياري (تخزين بصمة SHA-256 للرمز) ووضع ليلي/نهاري.
- قاعدة بيانات SQLite محلية، ولا يحتاج التطبيق إلى اتصال إنترنت.
- GitHub Actions لبناء Debug APK باستخدام Java 17 وGradle 8.9.

## البناء
افتح المستودع في GitHub ثم Actions وشغّل `FornCards APK`. سينشئ workflow ملف `app-debug.apk` ويرفعه كـ Artifact باسم `FornCards-APK`.

## متطلبات الاختبار قبل الاستخدام الفعلي
- اختبار البناء على GitHub Actions ثم تثبيت APK على جهاز Android.
- اختبار إضافة/تعديل/حذف البطاقات والعمليات.
- اختبار النسخ الاحتياطي والاستعادة بملف تجريبي قبل إدخال بيانات حقيقية.
- اختبار إنشاء PDF وCSV على الجهاز المستهدف.
- اختبار PIN والوضع الليلي/النهاري.
- احتفظ بنسخ احتياطية دورية في مكان آمن. حذف بطاقة يحذف سجل عملياتها المحلي المرتبط بها.

## حدود مهمة
- الحصص وأرقام البطاقات بيانات يدخلها المستخدم يدويًا، وليست استعلامًا من منظومة التموين.
- التطبيق سجل مساعد فقط وليس بديلًا لأي نظام رسمي أو إجراء معتمد.
- قفل PIN حماية محلية أساسية وليس تشفيرًا لقاعدة البيانات. لا تخزن بيانات حساسة أكثر مما يلزم.
- النسخة Debug مخصصة للاختبار. لا تعتبر جاهزة للتوزيع قبل اختبارها على أجهزة فعلية.


## FornCards 3.0 Professional
- Preserves the existing cards and operations database through a versioned SQLite migration.
- Adds a local audit trail for card changes, imports, and operation changes/deletions.
- Adds card import from CSV files exported by Excel (UTF-8 CSV).
- Retains existing card search, issue workflow, reports, PDF/CSV export, backup/restore, PIN lock, and theme settings.

### CSV card import format
Export an Excel sheet as CSV UTF-8 with these columns in this order:
`name,number,members,quota`
The first row is treated as a header. Duplicate non-empty card numbers and invalid rows are skipped.

## Visual refresh (3.0)
- Updated the in-app navy, blue, gold and white visual identity.
- Added the FornCards bakery brand mark to the top app bar.
- Reworked dashboard statistic tiles with high-contrast color surfaces.
- Updated bottom navigation to match the reference layout (Home, Cards, Issue, Reports, Settings); the operation history remains accessible from Home and Reports.
- Rebuilt the issue quantity confirmation with plus/minus controls and a live remaining-quota summary.

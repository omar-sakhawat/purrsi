# اطلاعات پروژهٔ Purrsi

## مشخصات
- وضعیت مخزن هنگام نگارش: خصوصی؛ درخواست فعلی کاربر این است که پس از بررسی امنیتی عمومی شود.
- مالک/مخزن: `omar-sakhawat/purrsi`؛ شاخهٔ پیش‌فرض مشاهده‌شده: `main`، شاخهٔ کاری: `dev`.
- نوع پروژه: دستیار و همراه مجازی اندرویدی با رابط Jetpack Compose.
- نسخهٔ فعلی مبنا: **3.0.1**؛ `versionCode` برابر 57.
- مخزن: `omar-sakhawat/purrsi`، شاخهٔ کاری در زمان ثبت: `dev`.
- ماژول‌ها: `app` (اپ اصلی)، `tester` (اپ تست جداگانه)، `purrsi-lite`.

## ساختار مهم
- `app/src/main/java/com/purrsi/MainActivity.kt` — صفحهٔ اصلی، state رابط، واکنش‌ها و اتصال تنظیمات.
- `app/src/main/java/com/purrsi/data/PurrsiPreferences.kt` — تنظیمات محلی، زبان، نام همراه، اندازه، حالت‌ها و اکسسوری‌ها.
- `app/src/main/java/com/purrsi/feature/settings/DexSettingsSheet.kt` — شیت تنظیمات و مرکز شخصی‌سازی.
- `app/src/main/java/com/purrsi/feature/settings/DexWardrobe.kt` — انتخاب لباس/اکسسوری همراه.
- `app/src/main/java/com/purrsi/ui/DexPetSheet.kt` — نمای حیوان خانگی، هویت، مراقبت و فروشگاه.
- `app/src/main/java/com/purrsi/ui/skin/` — تم‌ها و ظاهرهای رابط.
- `app/src/qa/` و `tester/` — اجزای QA آزمایشی و برنامهٔ Tester.

## وضعیت کار شخصی‌سازی
هدف محصولی تعیین‌شده: گردآوردن شخصی‌سازی‌های همراه در یک مرکز، شامل هویت، ظاهر، پوشش، اندازه، واکنش و صدا. الهام از بازی‌های همراه مجازی مانند Talking Tom در حد حس همراهِ تعاملی و قابل‌شخصی‌سازی است؛ طراحی یا دارایی‌های اختصاصی آن کپی نمی‌شوند.

تغییرهای محلی موجود در زمان ثبت این سند (هنوز commit نشده‌اند):
- میان‌بر تنظیمات به «شخصی‌سازی» و عنوان بخش به «مرکز شخصی‌سازی پرسی» تغییر یافته.
- فیلد نام دلخواه همراه اضافه شده؛ نام تا ۲۴ نویسه در SharedPreferences ذخیره می‌شود و ورودی خالی به `Purrsi` بازمی‌گردد.
- نام انتخابی در عنوان و قهرمان صفحهٔ حیوان خانگی نمایش داده می‌شود.
- توضیح مرکز شخصی‌سازی به ظاهر، لباس، اندازه، واکنش‌ها و صداها اشاره دارد.

فایل‌های دارای تغییر محلی:
- `app/src/main/java/com/purrsi/MainActivity.kt`
- `app/src/main/java/com/purrsi/data/PurrsiPreferences.kt`
- `app/src/main/java/com/purrsi/feature/settings/DexSettingsSheet.kt`
- `app/src/main/java/com/purrsi/ui/DexPetSheet.kt`

## نگهداری محصول و انتشار
- انتشار مرجع: نسخهٔ 3.0.1 (versionCode 57).
- workflowهای ساخت اندروید در `.github/workflows/` قرار دارند؛ build آزمایشی Tester از release عادی جداست.
- آزمون‌های unit و UI در `app/src/test/`, `app/src/testQa/` و پیکربندی‌های Gradle؛ اسکریپت‌های emulator/QA زیر `tools/`.
- در مستندات یا مخزن نباید کلید API، توکن، رمز یا کلید امضای واقعی وجود داشته باشد؛ مقادیر تست باید واضحاً fake باشند.
- هیچ credential واقعی در این سند درج نشده است.
- در اسکن نسخهٔ جاری، چند رشتهٔ شبیه کلید/توکن فقط در fixtureهای آزمون و اسکریپت QA دیده شد و در آخرین تغییر به مقادیر آشکارا آزمایشی تبدیل شدند. نسخه‌های قدیمی همین fixtureها در تاریخچهٔ Git باقی مانده‌اند؛ پیش از اعلام پاک بودن کامل تاریخچه، مالک باید تأیید کند که مقادیر قدیمی صرفاً دادهٔ آزمایشی بوده‌اند. اگر حتی یکی واقعی بوده، باید لغو/تعویض شود و تاریخچهٔ Git پاک‌سازی شود.

## آزمون‌ها و CI
- اجرای `:app:compileDebugKotlin` در محیط قبلی چند بار بدون نتیجهٔ نهایی پس از timeout متوقف شد؛ کامپایل تغییرهای محلی تأیید نشده است.
- در زمان بررسی، `adb devices -l` دستگاهی نشان نداد؛ تست زنده روی گوشی انجام نشده است.
- اجرای CI با شناسهٔ `49782210354` موفق گزارش شده و artifactهای APK، `skin-shots`، `sprite-frames` و R8 mapping داشته است.
- اجرای CI قبلی `49775410109` یک artifact جداگانهٔ `Purrsi-Tester-v3.0.1` داشت؛ اجرای بعدی چنین artifactای نداشت.
- Release مرجع: `https://github.com/omar-sakhawat/purrsi/releases/tag/v3.0.1`
- اجرای CI مرجع: `https://github.com/omar-sakhawat/purrsi/actions/runs/49782210354`

## دارایی‌های تحویل قبلی
- بستهٔ APK نسخهٔ 3.0.1 در Google Drive: `https://drive.google.com/file/d/1r0thbZWLVwbkJ8rGreubpEbwCp6eE-m0/view?usp=drivesdk`

# Dragon Tiger Capture Test — ابتدائی ورژن 0.1.0

یہ APK نہیں بلکہ Android Studio/Cloud Build کے لیے سورس پروجیکٹ ہے۔

## مقصد
پہلے یہ جانچنا کہ Teen Patti Crow گیم MediaProjection کے ذریعے اسکرین capture ہونے دیتی ہے یا نہیں۔ یہ ورژن کارڈ نہیں پہچانتا، شرط نہیں لگاتا، اور کوئی پیش گوئی نہیں کرتا۔

## مفت Cloud Build (GitHub Actions)
1. GitHub پر نیا خالی repository بنائیں۔
2. اس ZIP کے اندر موجود تمام فائلیں repository میں upload کریں، ZIP فائل خود upload نہ کریں۔
3. فائلیں root میں `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `app/` اور `.github/` کی صورت میں ہونی چاہئیں۔
4. GitHub کے Actions tab میں `Build Android APK` workflow کھولیں۔
5. `Run workflow` دبائیں۔
6. کامیاب build کے بعد workflow run کے نیچے Artifacts میں `DragonTigerCaptureTest-debug` ڈاؤن لوڈ کریں۔
7. ZIP extract کریں، `app-debug.apk` موبائل میں منتقل کریں اور انسٹال کریں۔ Android نامعلوم ذرائع سے انسٹال کی اجازت مانگ سکتا ہے۔

## موبائل پر ٹیسٹ
1. ایپ کھولیں اور Start Screen Capture Test دبائیں۔
2. Android کا system screen-sharing اجازت نامہ قبول کریں۔
3. گیم پر واپس جائیں اور 10–15 سیکنڈ انتظار کریں۔
4. نوٹیفکیشن میں capture service چلتی نظر آنی چاہیے۔
5. اگر گیم کی اسکرین black/blank ہو یا capture رک جائے تو اسکرین شاٹ اور فون کی معلومات بھیجیں۔

## اہم
- گیم `FLAG_SECURE` استعمال کرے تو capture black ہو سکتا ہے۔
- یہ ابتدائی smoke-test ہے؛ فریم موصول ہونے کی بصری تصدیق اگلے ورژن میں status/preview کے ذریعے شامل ہوگی۔
- Android 10 کے لیے تیار کیا گیا؛ target SDK 29 رکھا گیا ہے۔ موجودہ Android ورژنز پر compatibility الگ ٹیسٹ ہوگی۔
- کوئی automated betting نہیں۔

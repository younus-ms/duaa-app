# تطبيق الأدعية والأسماء الحسنى / Duaa App

![screenshot](docs/screenshot.png)

---

## العربية

### ما هو المشروع

قارئ أوفلاين لكتابين عربيين: «١٠٠ دعاء من الكتاب وصحيح السنة» لمحمد صالح المنجد، و«دعاء الأسماء الحسنى» لابن قيم الجوزية. النص العربي محفوظ كبيانات في ملفات JSON جوه التطبيق، وما بيتعدّلش فيه حرف.

المستودع فيه نسختين من نفس المحتوى: نسخة ويب في ملف واحد (`web/duas-app.html`) وتطبيق أندرويد أصلي بلغة Java (`android/`).

الصورة اللي فوق من التشغيل الفعلي لنسخة الويب في Chrome: فهرس الكتاب الأول، 11 باب وفهرس الدعوات.

### اللي بيعمل

- الصفحة الرئيسية: مبدّل بين الكتابين، وفصول الكتاب المفتوح بعدد دعوات كل باب، والملحق، والمفضلة، والبحث، وحجم الخط، والوضع الليلي.
- الباب بيعرض الدعوات بأرقامها، والاسم بيعرض دعواته.
- صفحة الدعوة: النص كامل بالحجم اللي اختاره القارئ، مع الصفحة، والحاشية المطبوعة لو موجودة، والفائدة، ونجمة المفضلة، وزرار نسخ.
- بحث في الكتابين بيتجاهل التشكيل وأشكال الألف والهمزة والياء والتاء المربوطة.
- المفضلة محفوظة لكل كتاب ومجمّعة في قائمة واحدة.
- الوضع الليلي وحجم الخط (85% إلى 200%) محفوظين.
- بدون إعلانات ولا تحليلات ولا تتبع، وتطبيق الأندرويد ما بيطلبش أي صلاحية، ولا حتى الإنترنت.

### التشغيل

```bash
# نسخة الويب: ملف واحد، بدون تثبيت
web/duas-app.html            # افتحه في أي متصفح

# للتجربة على خادم محلي
python3 -m http.server 8080  # من داخل مجلد web

# نسخة أندرويد
# افتح مجلد android/ في أدوات بناء أندرويد، أو اتبع build2.py لإعادة بناء ملف الويب
```

### اللي اتجرّب واللي ما اتجرّبش

اتجرّب هنا في 12 ديسمبر 2026 على لينكس:

- خدمت `web/duas-app.html` على خادم محلي وفتحته في Chrome headless وصورته. الصورة فوق من التشغيل الفعلي.
- الفهرس ظهر كامل: 11 باب للكتاب الأول، مع أرقام الدعوات في كل باب، والملحق.

ما اتجرّبش:

- بناء تطبيق الأندرويد وتشغيله على جهاز أو محاكي، مافيش أدوات أندرويد في بيئة التشغيل دي.
- ملف `TEST-REPORT.md` اللي بيشير له `README-original.md` مش موجود في المستودع، فالنتائج اللي فيه ما اتأكدتش من هنا.
- البحث والتشكيل والمفضلة اتعرضوا في الواجهة، لكن ما اتعملش فحص شامل لكل حالة بحث.

### الملفات الجاهزة على Drive

https://drive.google.com/drive/folders/1aafKUQy6G8Hp6CFGvgO7QeJ-HOJi8LRS

- `duas-app-web-source.zip` نسخة الويب بالمصادر
- `duas-app-android-source.zip` نسخة الأندرويد بالمصادر

---

## English

### What this is

An offline reader for two Arabic books: "100 duas from the Book and the authentic Sunnah" by Muhammad Salih al-Munajjid, and "The supplications of the beautiful names" by Ibn Qayyim al-Jawziyya. The Arabic text is data inside the app, stored as JSON files, and not a character of it is edited.

The repository holds two builds of the same content: a single-file web app (`web/duas-app.html`) and a native Android app in Java (`android/`).

The image above is a real run of the web build in Chrome: the contents of the first book, 11 chapters plus the appendix.

### What works

- Home screen: a switcher between the two books, the open book's chapters with their dua counts, the appendix, favourites, search, font size and night mode.
- A chapter lists its duas with their numbers; a name lists its supplications.
- The entry page shows the full text at the reader's chosen size, with the page, the printed footnote when there is one, the benefit, a favourite star and a copy button.
- Search runs across both books and ignores tashkeel and the shapes of alef, hamza, yaa and taa marbuta.
- Favourites are stored per book and listed together.
- Night mode and font size (85% to 200%) are remembered.
- No ads, no analytics, no tracking, and the Android app requests no permissions at all, not even INTERNET.

### How to run

```bash
# web build: one file, no install
web/duas-app.html            # open in any browser

# or serve it locally
python3 -m http.server 8080  # run inside the web folder

# Android build
# open android/ with the Android build tools, or rerun build2.py to rebuild the web file
```

### What was tested and what was not

Tested here on December 12, 2026, on Linux:

- Served `web/duas-app.html` from a local server, opened it in headless Chrome and captured it. The image above is that run.
- The contents screen rendered fully: 11 chapters for the first book with dua ranges per chapter, plus the appendix.

Not tested:

- Building and running the Android app on a device or emulator. There are no Android tools in this environment.
- The `TEST-REPORT.md` referenced by `README-original.md` is not in the repository, so its results were not confirmed here.
- Search, tashkeel handling and favourites are visible in the interface, but no full sweep of search cases was run.

### Files on Drive

https://drive.google.com/drive/folders/1aafKUQy6G8Hp6CFGvgO7QeJ-HOJi8LRS

- `duas-app-web-source.zip`: the web build with sources
- `duas-app-android-source.zip`: the Android build with sources

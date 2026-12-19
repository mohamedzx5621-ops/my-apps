مشروع البداية — تطبيق أندرويد بلغة جافا من غير Gradle
=====================================================

إيه ده
تطبيق صغير كامل بيوريك الهيكل اللي بنبني بيه: قائمة كتب، شاشة قراءة، تقليب بالسحب،
بيانات SQLite جوه assets. مفيش Gradle ولا Android Studio.

المطلوب على جهازك
1) JDK 17 (أو 11) مثبت، والأمر javac شغال.
2) Android SDK فيه:
   - build-tools 34.0.0
   - platforms/android-34/android.jar
   تقدر تنزلهم بأداة sdkmanager من غير ما تنزل Android Studio كله:
   sdkmanager "build-tools;34.0.0" "platforms;android-34"

خطوات البناء
1) افتح build.sh وغيّر السطرين:
   BT=/opt/android-sdk/build-tools/34.0.0
   AJ=/opt/android-sdk/platforms/android-34/android.jar
   للمسار اللي عندك.
2) شغّل:
   bash build.sh
3) هيطلع لك out/aligned.apk (غير موقّع). للتوقيع شوف القسم 5 في الدليل.

ملفات المشروع
AndroidManifest.xml   اسم الحزمة، النسخة، الأنشطة
build.sh              سكربت البناء كامل (aapt2، javac، d8، zipalign)
res/values/strings.xml نصوص الموارد
assets/books.db       قاعدة البيانات (كتب + صفحات)
src/com/example/starter/MainActivity.java    قائمة الكتب
src/com/example/starter/ReaderActivity.java  شاشة القراءة والتقسيم
src/com/example/starter/Pager.java           الحركة والسحب
src/com/example/starter/Turn.java            منحنى الحركة وقرار التقليب
src/com/example/starter/Swipe.java           قرار السحب والضغط
src/com/example/starter/Store.java           فتح قاعدة البيانات
src/com/example/starter/Book.java            تحميل الكتاب كنص واحد

ملاحظة
الكود ده مبني على نفس الأساس اللي بنستخدمه في التطبيقات الكبيرة، ومقصّر عشان تقرا منه
وتعدّل عليه. جرّبه على تليفون حقيقي قبل أي نشر.

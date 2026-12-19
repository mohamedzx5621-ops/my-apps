#!/usr/bin/env bash
# بناء التطبيق: aapt2 ثم javac ثم d8 ثم zipalign ثم التوقيع
set -e
# المسارات: تقدر تحددها من بره (BT و AJ) أو تسيبها وتغيّرها هنا
BT=${BT:-/opt/android-sdk/build-tools/34.0.0}
AJ=${AJ:-/opt/android-sdk/platforms/android-34/android.jar}
cd "$(dirname "$0")"
rm -rf out gen && mkdir -p out/res out/cls gen
$BT/aapt2 compile --dir res -o out/res
$BT/aapt2 link -o out/base.apk -I $AJ --manifest AndroidManifest.xml --java gen \
    --min-sdk-version 21 --target-sdk-version 34 --version-code 1 --version-name 1.0 \
    -A assets out/res/*.flat
javac -encoding UTF-8 -source 8 -target 8 -cp $AJ -Xlint:-options -d out/cls \
    gen/com/example/starter/R.java src/com/example/starter/*.java
$BT/d8 --release --min-api 21 --lib $AJ --output out out/cls/com/example/starter/*.class
cp out/base.apk out/app.apk && (cd out && zip -q -j app.apk classes.dex)
$BT/zipalign -p -f 4 out/app.apk out/aligned.apk
echo "تم: out/aligned.apk  (باقي التوقيع)"

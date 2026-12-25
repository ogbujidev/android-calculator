#!/bin/bash
set -e
export BT=$HOME/android-sdk/build-tools/33.0.2
export AJ=$HOME/android-sdk/platforms/android-33/android.jar
cd ~/CalcApp
rm -rf gen/* obj/* *.apk *.flat classes.dex
time aapt2 compile --dir res -o compiled.zip
time aapt2 link -o unsigned.apk -I $AJ --manifest AndroidManifest.xml --java gen compiled.zip
time javac -J-Xmx256m --release 8 -encoding UTF-8 -cp $AJ -d obj $(find src gen -name "*.java")
time java -Xmx256m -cp $BT/lib/d8.jar com.android.tools.r8.D8 --lib $AJ --output . $(find obj -name "*.class")
zip -j unsigned.apk classes.dex
keytool -genkeypair -keystore debug.keystore -alias androiddebugkey -storepass android -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug" 2>/dev/null || true
time $BT/apksigner sign --ks debug.keystore --ks-pass pass:android --out CalcPro.apk unsigned.apk
ls -lh CalcPro.apk

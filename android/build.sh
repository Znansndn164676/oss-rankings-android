#!/usr/bin/env bash
# 无 Gradle 直接构建 APK（依赖 Android SDK build-tools 34 与 platform android-34）
# 用法: ANDROID_HOME=/path/to/android-sdk bash build.sh
set -euo pipefail

SDK="${ANDROID_HOME:?请设置 ANDROID_HOME}"
BT="$SDK/build-tools/34.0.0"
AJ="$SDK/platforms/android-34/android.jar"
ROOT="$(cd "$(dirname "$0")" && pwd)"
OUT="$ROOT/build"

mkdir -p "$OUT/classes" "$OUT/dex" "$OUT/gen"
rm -rf "$OUT/gen"/* "$OUT/classes"/* "$OUT/dex"/*

"$BT/aapt2" compile --dir "$ROOT/res" -o "$OUT/res.zip"
"$BT/aapt2" link -o "$OUT/base.apk" -I "$AJ" \
  --manifest "$ROOT/AndroidManifest.xml" -A "$ROOT/assets" "$OUT/res.zip" \
  --java "$OUT/gen" --min-sdk-version 24 --target-sdk-version 34 \
  --version-code 2 --version-name 1.1 --auto-add-overlay

javac -source 8 -target 8 -bootclasspath "$AJ" -d "$OUT/classes" \
  $(find "$ROOT/src" "$OUT/gen" -name "*.java")

"$BT/d8" --release --lib "$AJ" --min-api 24 --output "$OUT/dex" \
  $(find "$OUT/classes" -name "*.class")

cp "$OUT/base.apk" "$OUT/unaligned.apk"
(cd "$OUT/dex" && zip -q -j "$OUT/unaligned.apk" classes.dex)
"$BT/zipalign" -p -f 4 "$OUT/unaligned.apk" "$OUT/aligned.apk"

KS="$HOME/.android/debug.keystore"
if [ ! -f "$KS" ]; then
  mkdir -p "$HOME/.android"
  keytool -genkeypair -keystore "$KS" -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US"
fi
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --key-pass pass:android \
  --ks-key-alias androiddebugkey --out "$ROOT/../release/oss-rankings-nav-v1.1.apk" "$OUT/aligned.apk"
"$BT/apksigner" verify "$ROOT/../release/oss-rankings-nav-v1.1.apk"
echo "构建完成: ../release/oss-rankings-nav-v1.1.apk"

#!/usr/bin/env bash
# Manual (no-Gradle) build of the PadPowerModeUnlock LSPosed module.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
SDK=/home/hatch/workspace/tools/android-toolchain/android-sdk
BT=$SDK/build-tools/35.0.0
ANDROID_JAR=$SDK/platforms/android-35/android.jar
export JAVA_HOME=/home/hatch/workspace/tools/android-toolchain/jdk21
export PATH="$JAVA_HOME/bin:$PATH"
OUT=$ROOT/build
rm -rf "$OUT"; mkdir -p "$OUT/gen" "$OUT/classes"

# 0) Xposed API jar (compile-only, provided by the framework at runtime)
if [ ! -f "$ROOT/tools/xposed-api-82.jar" ]; then
  echo "Downloading Xposed API 82 jar..."
  curl -sL -o "$ROOT/tools/xposed-api-82.jar" \
    "https://maven.aliyun.com/repository/public/de/robv/android/xposed/api/82/api-82.jar"
fi

# 1) compile + link resources
"$BT/aapt2" compile --dir "$ROOT/app/src/main/res" -o "$OUT/res.zip"
"$BT/aapt2" link \
  -I "$ANDROID_JAR" \
  --manifest "$ROOT/app/src/main/AndroidManifest.xml" \
  -A "$ROOT/app/src/main/assets" \
  --java "$OUT/gen" \
  -o "$OUT/app-unsigned.apk" \
  "$OUT/res.zip"

# 2) compile java
javac -source 17 -target 17 \
  -cp "$ANDROID_JAR:$ROOT/tools/xposed-api-82.jar" \
  -d "$OUT/classes" \
  "$ROOT/app/src/main/java/io/github/ryandxter/padpower/"*.java

# 3) dex
mkdir -p "$OUT/dex"
jar cf "$OUT/classes.jar" -C "$OUT/classes" .
"$BT/d8" --lib "$ANDROID_JAR" --output "$OUT/dex" "$OUT/classes.jar"
cd "$OUT"
zip -uj app-unsigned.apk dex/classes.dex >/dev/null
cd "$ROOT"

# 4) align + sign
"$BT/zipalign" -f 4 "$OUT/app-unsigned.apk" "$OUT/app-aligned.apk"
if [ ! -f "$ROOT/tools/release.keystore" ]; then
  keytool -genkeypair -v -keystore "$ROOT/tools/release.keystore" \
    -storepass padpower -keypass padpower -alias padpower \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=rvmeur, O=rvmeur, C=ID" >/dev/null 2>&1
fi
"$BT/apksigner" sign \
  --ks "$ROOT/tools/release.keystore" --ks-pass pass:padpower \
  --key-pass pass:padpower \
  --out "$OUT/PadPowerModeUnlock.apk" "$OUT/app-aligned.apk"
"$BT/apksigner" verify --print-certs "$OUT/PadPowerModeUnlock.apk" | head -3
ls -lh "$OUT/PadPowerModeUnlock.apk"

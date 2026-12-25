#!/usr/bin/env bash
# 🏗️ よる推し活 - オフライン手動ビルド (Gradle/AGP不使用: aapt2 + kotlinc + D8)
# 依存は kotlin-stdlib と Android 標準のみ。dex化は単体R8 jarがあればそれを、
# 無ければ build-tools の d8 を使う (tools/r8-*.jar は大きいので git 追跡外)。
set -euo pipefail
cd "$(dirname "$0")"
export LANG="${LANG:-C.UTF-8}" LC_ALL="${LC_ALL:-C.UTF-8}"
export JAVA_HOME="${JAVA_HOME:-$HOME/workspace/tools/jdk-21}"
export PATH="$JAVA_HOME/bin:$PATH"
. "$(dirname "$0")/tools/kotlin-env.sh"
SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/workspace/tools/android/sdk}}"
BUILD_TOOLS="$SDK/build-tools/34.0.0"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
[ -f "$ANDROID_JAR" ] || { echo "android.jar が見つかりません: $ANDROID_JAR" >&2; exit 1; }
JAVAC="$JAVA_HOME/bin/javac"; KEYTOOL="$JAVA_HOME/bin/keytool"
WORK=build/manual
rm -rf "$WORK"; mkdir -p "$WORK/gen" "$WORK/classes" "$WORK/dex" "$WORK/libres"

echo "[1/6] aapt2 compile"
"$BUILD_TOOLS/aapt2" compile --dir app/src/main/res -o "$WORK/libres/app.zip"
echo "[2/6] aapt2 link"
sed 's|<manifest xmlns:android="http://schemas.android.com/apk/res/android"|<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="jp.yoru.oshikatsu"|' \
  app/src/main/AndroidManifest.xml > "$WORK/AndroidManifest.xml"
"$BUILD_TOOLS/aapt2" link -o "$WORK/app-unsigned.apk" -I "$ANDROID_JAR" \
  --manifest "$WORK/AndroidManifest.xml" "$WORK/libres/app.zip" \
  --java "$WORK/gen" --min-sdk-version 26 --target-sdk-version 34

echo "[3/6] kotlinc"
APP_SOURCES=(); while IFS= read -r f; do APP_SOURCES+=("$f"); done < <(find app/src/main/java -name '*.kt' | sort)
GEN_SOURCES=(); while IFS= read -r f; do GEN_SOURCES+=("$f"); done < <(find "$WORK/gen" -name '*.java' | sort)
kotlin_compile "$WORK/classes" "$ANDROID_JAR" "${APP_SOURCES[@]}" "${GEN_SOURCES[@]}"
if [ "${#GEN_SOURCES[@]}" -gt 0 ]; then
  "$JAVAC" --release 17 -encoding UTF-8 -cp "$ANDROID_JAR" -d "$WORK/classes" "${GEN_SOURCES[@]}"
fi

echo "[4/6] d8"
[ -f "$WORK/classes/jp/yoru/oshikatsu/MainActivity.class" ] || { echo "MainActivity.class がありません" >&2; exit 1; }
CLASS_FILES=(); while IFS= read -r f; do CLASS_FILES+=("$f"); done < <(find "$WORK/classes" -name '*.class' | sort)
R8_JAR=""
for cand in tools/r8-*.jar "$HOME/workspace/yoru-clock/tools/r8-8.7.18.jar"; do [ -f "$cand" ] && { R8_JAR="$cand"; break; }; done
if [ -n "$R8_JAR" ]; then
  "$JAVA_HOME/bin/java" -Xmx1g -cp "$R8_JAR" com.android.tools.r8.D8 --min-api 26 --thread-count 2 --lib "$ANDROID_JAR" --output "$WORK/dex" "${CLASS_FILES[@]}" "$KOTLIN_STDLIB_JAR"
else
  "$BUILD_TOOLS/d8" --min-api 26 --lib "$ANDROID_JAR" --output "$WORK/dex" "${CLASS_FILES[@]}" "$KOTLIN_STDLIB_JAR"
fi
ls "$WORK/dex"

echo "[5/6] package + zipalign"
cp "$WORK/app-unsigned.apk" "$WORK/app-with-dex.apk"
( cd "$WORK/dex" && zip -q -uj ../app-with-dex.apk classes*.dex )
"$BUILD_TOOLS/zipalign" -f -p 4 "$WORK/app-with-dex.apk" "$WORK/app-aligned.apk"

echo "[6/6] sign"
# 🔐 署名鍵: ローカル既定は自動生成のdebug.keystore（git管理外）。配布は正式鍵を環境変数で指定する（値はファイルに書かない）
# 💡 RELEASE_KEYSTORE / RELEASE_KEYSTORE_PASS / RELEASE_KEY_ALIAS / RELEASE_KEY_PASS
KEYSTORE="${YORU_OSHIKATSU_KEYSTORE:-${RELEASE_KEYSTORE:-debug.keystore}}"
KEYSTORE_PASS="${RELEASE_KEYSTORE_PASS:-android}"
KEY_ALIAS="${RELEASE_KEY_ALIAS:-androiddebugkey}"
KEY_PASS="${RELEASE_KEY_PASS:-$KEYSTORE_PASS}"
if [ ! -f "$KEYSTORE" ]; then
  if [ "$KEYSTORE" = "debug.keystore" ]; then
    "$KEYTOOL" -genkeypair -keystore "$KEYSTORE" -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=YoruOshikatsu,C=JP" >/dev/null 2>&1
  else echo "鍵ストアが見つかりません: $KEYSTORE" >&2; exit 1; fi
fi
"$BUILD_TOOLS/apksigner" sign --ks "$KEYSTORE" --ks-pass "pass:$KEYSTORE_PASS" --key-pass "pass:$KEY_PASS" --ks-key-alias "$KEY_ALIAS" --out "$WORK/yoru-oshikatsu.apk" "$WORK/app-aligned.apk"
"$BUILD_TOOLS/apksigner" verify --print-certs "$WORK/yoru-oshikatsu.apk" | head -3
mkdir -p dist; cp "$WORK/yoru-oshikatsu.apk" dist/yoru-oshikatsu.apk
echo "OK: dist/yoru-oshikatsu.apk"

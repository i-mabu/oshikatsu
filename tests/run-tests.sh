#!/usr/bin/env bash
# 🧪 純ロジック単体テスト (JVM)
set -euo pipefail
cd "$(dirname "$0")/.."
export JAVA_HOME="${JAVA_HOME:-$HOME/workspace/tools/jdk-21}"
. "$(pwd)/tools/kotlin-env.sh"
OUT_DIR="$(mktemp -d)"; trap 'rm -rf "$OUT_DIR"' EXIT
kotlin_compile "$OUT_DIR" "" \
  app/src/main/java/jp/yoru/oshikatsu/Models.kt \
  app/src/main/java/jp/yoru/oshikatsu/MiniJson.kt \
  app/src/main/java/jp/yoru/oshikatsu/HolodexParser.kt \
  app/src/main/java/jp/yoru/oshikatsu/AnniversaryLogic.kt \
  app/src/main/java/jp/yoru/oshikatsu/FilterLogic.kt \
  app/src/main/java/jp/yoru/oshikatsu/SampleData.kt \
  tests/TestMain.kt
# 🧪 テスト0件の素通りを防ぐ
"$JAVA_HOME/bin/java" -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Tokyo -cp "$OUT_DIR:$KOTLIN_STDLIB_JAR" TestMain | tee "$OUT_DIR/test.log"
grep -Eq 'ALL TESTS PASSED: [1-9][0-9]* checks' "$OUT_DIR/test.log"

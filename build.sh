#!/usr/bin/env bash
# 🧪 よる推し活 - 一括ビルド: 単体テスト → APKビルド
#   ./build.sh [--skip-tests]
set -euo pipefail
cd "$(dirname "$0")"
SKIP=0; for a in "$@"; do case "$a" in --skip-tests) SKIP=1;; *) echo "不明な引数: $a" >&2; exit 2;; esac; done
if [ "$SKIP" -eq 0 ]; then echo "===== [1/2] 単体テスト ====="; ./tests/run-tests.sh; else echo "===== [1/2] 単体テスト (省略) ====="; fi
echo "===== [2/2] APK ビルド ====="
./build-apk.sh
echo "===== 完了 ====="; ls -la dist/yoru-oshikatsu.apk; sha256sum dist/yoru-oshikatsu.apk 2>/dev/null || true

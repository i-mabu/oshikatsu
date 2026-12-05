@echo off
rem よる推し活の一括ビルド (Windows用ラッパー)。本体は bash のため Git Bash / WSL から実行する。
setlocal
chcp 65001 >nul
cd /d "%~dp0"
where bash >nul 2>nul
if errorlevel 1 (
  echo ERROR: bash が見つかりません。Git Bash または WSL から実行してください: bash build.sh 1>&2
  exit /b 1
)
bash build.sh %*
if errorlevel 1 (
  echo ERROR: ビルドが失敗しました 1>&2
  exit /b 1
)
exit /b 0

@echo off
chcp 65001 >nul
title todo-app
cd /d "%~dp0"

rem Node.jsを入れた直後でも見つかるようにする
set "PATH=%ProgramFiles%\nodejs;%PATH%"

where node >nul 2>nul
if errorlevel 1 (
  echo Node.js が見つかりません。https://nodejs.org からインストールしてください。
  pause
  exit /b 1
)

if not exist node_modules\express (
  echo 必要なパッケージの準備をしています...
  call npm.cmd install
  if errorlevel 1 (
    echo 準備に失敗しました。上のメッセージを確認してください。
    pause
    exit /b 1
  )
)

echo todoリストを起動します。止めるときは、この画面を閉じてください。
call npm.cmd run dev -- --open
if errorlevel 1 pause

#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
if [ -z "${ANDROID_HOME:-}" ] && [ -d "$HOME/Library/Android/sdk" ]; then export ANDROID_HOME="$HOME/Library/Android/sdk"; fi
if [ -z "${ANDROID_HOME:-}" ] && [ -d "$HOME/Android/Sdk" ]; then export ANDROID_HOME="$HOME/Android/Sdk"; fi
export ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [ -z "${ANDROID_HOME:-}" ] || [ ! -d "$ANDROID_HOME/platforms/android-35" ]; then
  echo "Install Android SDK Platform 35 through Android Studio > SDK Manager, then rerun."
  exit 1
fi
./gradlew assembleDebug
cp app/build/outputs/apk/debug/app-debug.apk ./STUDYHQ-debug.apk
echo "APK created at: $(pwd)/STUDYHQ-debug.apk"

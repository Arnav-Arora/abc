#!/usr/bin/env sh
set -eu
APP_HOME="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
GRADLE_VERSION="8.7"
if [ -n "${GRADLE_HOME:-}" ] && [ -x "$GRADLE_HOME/bin/gradle" ]; then
  exec "$GRADLE_HOME/bin/gradle" -p "$APP_HOME" "$@"
fi
if command -v gradle >/dev/null 2>&1; then
  exec gradle -p "$APP_HOME" "$@"
fi
CACHE_DIR="${HOME:-$APP_HOME}/.gradle/studyhq-gradle-$GRADLE_VERSION"
if [ ! -x "$CACHE_DIR/gradle-$GRADLE_VERSION/bin/gradle" ]; then
  mkdir -p "$CACHE_DIR"
  ZIP="$CACHE_DIR/gradle-$GRADLE_VERSION-bin.zip"
  echo "Downloading Gradle $GRADLE_VERSION (one-time setup)..."
  if command -v curl >/dev/null 2>&1; then
    curl -fL "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -o "$ZIP"
  else
    echo "Please install Gradle $GRADLE_VERSION or use Android Studio." >&2
    exit 1
  fi
  if command -v unzip >/dev/null 2>&1; then unzip -q -o "$ZIP" -d "$CACHE_DIR"; else echo "Please install unzip." >&2; exit 1; fi
fi
exec "$CACHE_DIR/gradle-$GRADLE_VERSION/bin/gradle" -p "$APP_HOME" "$@"

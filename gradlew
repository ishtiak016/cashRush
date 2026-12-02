#!/usr/bin/env sh
# Source-only bootstrap: fetch the pinned official Gradle distribution if needed.
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
cd "$ROOT"
BASE="${GRADLE_USER_HOME:-$HOME/.gradle}/cashrush-bootstrap"
BIN="$BASE/gradle-8.13/bin/gradle"
if [ ! -x "$BIN" ]; then
  mkdir -p "$BASE"
  TMP=$(mktemp -d "$BASE/download.XXXXXX")
  trap 'rm -rf "$TMP"' EXIT HUP INT TERM
  URL=https://services.gradle.org/distributions/gradle-8.13-bin.zip
  curl -fL "$URL" -o "$TMP/gradle.zip"
  curl -fL "$URL.sha256" -o "$TMP/sha256"
  EXPECTED=$(tr -d '[:space:]' < "$TMP/sha256")
  printf '%s  %s\n' "$EXPECTED" "$TMP/gradle.zip" | sha256sum -c -
  unzip -q "$TMP/gradle.zip" -d "$TMP"
  mv "$TMP/gradle-8.13" "$BASE/"
fi
exec "$BIN" "$@"

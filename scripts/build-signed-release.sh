#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
KEYSTORE_PATH=${1:-"$HOME/.android-keys/cashrush-upload.jks"}
KEY_ALIAS=cashrush-upload

case "$KEYSTORE_PATH" in
  /*) ;;
  *) echo "ERROR: Keystore path must be absolute." >&2; exit 1 ;;
esac

if [[ ! -f "$KEYSTORE_PATH" ]]; then
  echo "No upload key found at $KEYSTORE_PATH"
  echo "Creating it now. Save the passwords in your password manager."
  "$PROJECT_DIR/scripts/create-upload-key.sh" "$KEYSTORE_PATH"
fi

read -rsp "Keystore password: " CASHRUSH_KEYSTORE_PASSWORD
echo
read -rsp "Key password: " CASHRUSH_KEY_PASSWORD
echo

export CASHRUSH_KEYSTORE_FILE="$KEYSTORE_PATH"
export CASHRUSH_KEYSTORE_PASSWORD
export CASHRUSH_KEY_ALIAS="$KEY_ALIAS"
export CASHRUSH_KEY_PASSWORD
trap 'unset CASHRUSH_KEYSTORE_PASSWORD CASHRUSH_KEY_PASSWORD' EXIT

cd "$PROJECT_DIR"
./gradlew releaseReadiness :app:bundleRelease

BUNDLE_PATH="$PROJECT_DIR/app/build/outputs/bundle/release/app-release.aab"
jarsigner -verify "$BUNDLE_PATH" >/dev/null
echo "Signed bundle: $BUNDLE_PATH"
echo "Back up this upload key securely: $KEYSTORE_PATH"

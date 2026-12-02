#!/usr/bin/env sh
set -eu

if [ "$#" -ne 1 ]; then
    echo "Usage: $0 /absolute/private/path/cashrush-upload.jks" >&2
    exit 1
fi

KEYSTORE_PATH=$1
case "$KEYSTORE_PATH" in
    /*) ;;
    *) echo "ERROR: Use an absolute keystore path." >&2; exit 1 ;;
esac

if [ -e "$KEYSTORE_PATH" ]; then
    echo "ERROR: Refusing to overwrite existing file: $KEYSTORE_PATH" >&2
    exit 1
fi

command -v keytool >/dev/null 2>&1 || { echo "ERROR: keytool from JDK 17 is required." >&2; exit 1; }
mkdir -p "$(dirname -- "$KEYSTORE_PATH")"

echo "Creating Cash Rush upload key. keytool will securely ask for passwords and certificate details."
keytool -genkeypair \
    -keystore "$KEYSTORE_PATH" \
    -alias cashrush-upload \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000

chmod 600 "$KEYSTORE_PATH"
echo "Created: $KEYSTORE_PATH"
echo "Back it up securely, then copy release.properties.example values to ~/.gradle/gradle.properties."

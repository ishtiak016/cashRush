#!/usr/bin/env sh
set -eu

PROJECT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$PROJECT_DIR"

command -v java >/dev/null 2>&1 || { echo "ERROR: JDK 17 is required." >&2; exit 1; }
command -v node >/dev/null 2>&1 || { echo "ERROR: Node.js is required for engine tests." >&2; exit 1; }

echo "1/5 Checking JavaScript syntax"
node --check app/src/main/assets/engine.js
node --check app/src/main/assets/game.js

echo "2/5 Testing all generated puzzle configurations"
node tests/engine.test.js

echo "3/5 Checking release signing and AdMob configuration"
./gradlew :app:releaseReadiness

echo "4/5 Building debug APK"
./gradlew :app:assembleDebug

echo "5/5 Building signed release AAB"
./gradlew :app:bundleRelease

echo "READY: app/build/outputs/bundle/release/app-release.aab"

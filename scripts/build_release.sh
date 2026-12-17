#!/usr/bin/env bash
# Build MicroG Lite release APKs (universal and arm64-v8a), run the static APK
# audit, and write dist/SHA256SUMS.txt.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

VERSION="$(sed -nE 's/^def ourGmsVersionName = "([^"]+)"$/\1/p' build.gradle | head -1)"
if [ -z "$VERSION" ]; then
    echo "Could not read ourGmsVersionName from build.gradle" >&2
    exit 1
fi

BUILD_OUT="play-services-core/build/outputs/apk/default/release/microg-release-${VERSION}.apk"
UNIVERSAL="dist/microg-${VERSION}-coreonly-universal.apk"
ARM64="dist/microg-${VERSION}-coreonly-arm64-v8a.apk"

mkdir -p dist

echo "== Build universal release ${VERSION}"
sh gradlew --no-daemon --no-configuration-cache :play-services-core:assembleDefaultRelease
cp "$BUILD_OUT" "$UNIVERSAL"

echo "== Build arm64-v8a release ${VERSION}"
sh gradlew --no-daemon --no-configuration-cache :play-services-core:assembleDefaultRelease -Pabi=arm64-v8a
cp "$BUILD_OUT" "$ARM64"

echo "== Audit APKs"
python scripts/audit_apk.py

echo "== Write checksums"
python - "$UNIVERSAL" "$ARM64" <<'PY'
import hashlib
import sys
from pathlib import Path

lines = []
for arg in sys.argv[1:]:
    path = Path(arg)
    digest = hashlib.sha256(path.read_bytes()).hexdigest()
    lines.append(f"{digest}  {path.name}")
Path("dist/SHA256SUMS.txt").write_text("\n".join(lines) + "\n")
print("\n".join(lines))
PY

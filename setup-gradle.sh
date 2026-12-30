#!/usr/bin/env bash
set -euo pipefail

VERSION="8.13"
CACHE_ROOT="${GRADLE_USER_HOME:-$HOME/.gradle}/dailume-bootstrap"
DIST_DIR="$CACHE_ROOT/gradle-$VERSION"
ARCHIVE="$CACHE_ROOT/gradle-$VERSION-bin.zip"
URL="https://services.gradle.org/distributions/gradle-$VERSION-bin.zip"
EXPECTED_SHA256="20f1b1176237254a6fc204d8434196fa11a4cfb387567519c61556e8710aed78"

mkdir -p "$CACHE_ROOT"
if [[ ! -x "$DIST_DIR/bin/gradle" ]]; then
  echo "Downloading Gradle $VERSION from the official Gradle distribution service..."
  if command -v curl >/dev/null 2>&1; then
    curl --fail --location --retry 3 "$URL" --output "$ARCHIVE"
  elif command -v wget >/dev/null 2>&1; then
    wget -O "$ARCHIVE" "$URL"
  else
    echo "Please install curl or wget, then run this script again." >&2
    exit 1
  fi
  if command -v sha256sum >/dev/null 2>&1; then
    ACTUAL_SHA256="$(sha256sum "$ARCHIVE" | awk '{print $1}')"
  elif command -v shasum >/dev/null 2>&1; then
    ACTUAL_SHA256="$(shasum -a 256 "$ARCHIVE" | awk '{print $1}')"
  else
    echo "A SHA-256 utility (sha256sum or shasum) is required to verify the Gradle download." >&2
    exit 1
  fi
  if [[ "$ACTUAL_SHA256" != "$EXPECTED_SHA256" ]]; then
    echo "Gradle archive checksum did not match the official Gradle 8.13 checksum." >&2
    rm -f "$ARCHIVE"
    exit 1
  fi
  unzip -q -o "$ARCHIVE" -d "$CACHE_ROOT"
  rm -f "$ARCHIVE"
fi

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
"$DIST_DIR/bin/gradle" -p "$SCRIPT_DIR" wrapper --gradle-version "$VERSION" --distribution-type bin

echo "Gradle wrapper generated. Next run: ./gradlew :app:assembleDebug"

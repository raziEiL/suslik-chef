#!/usr/bin/env sh
set -eu

GRADLE_VERSION="8.7"
GRADLE_DIST_URL="https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip"
GRADLE_HOME_DIR="${GRADLE_USER_HOME:-$HOME/.gradle}/wrapper/dists/gradle-${GRADLE_VERSION}-bin"

mkdir -p "$GRADLE_HOME_DIR"
ZIP_FILE="$GRADLE_HOME_DIR/gradle-${GRADLE_VERSION}-bin.zip"
EXTRACTED_DIR="$GRADLE_HOME_DIR/gradle-${GRADLE_VERSION}"

if [ ! -x "$EXTRACTED_DIR/bin/gradle" ]; then
  curl -fsSL "$GRADLE_DIST_URL" -o "$ZIP_FILE"
  unzip -qo "$ZIP_FILE" -d "$GRADLE_HOME_DIR"
  chmod +x "$EXTRACTED_DIR/bin/gradle"
fi

exec "$GRADLE_HOME_DIR/gradle-${GRADLE_VERSION}/bin/gradle" "$@"

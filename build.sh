#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}" )" && pwd)"
BUILD_DIR="$ROOT_DIR/build"
# old basic names removed in favor of versioned final names
PLUGIN_POM="$ROOT_DIR/plugin/pom.xml"
PLUGIN_MODULE="$ROOT_DIR/plugin"
PLUGIN_JAR_NAME="pebblecraft-1.0.0.jar"
PLUGIN_JAR_PATH="$PLUGIN_MODULE/target/$PLUGIN_JAR_NAME"

rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR"

# Compile the Paper plugin (skipping tests matches regular workflow).
( cd "$PLUGIN_MODULE" && mvn -q -DskipTests package )

if [[ ! -f "$PLUGIN_JAR_PATH" ]]; then
  echo "Expected plugin jar not found at $PLUGIN_JAR_PATH" >&2
  exit 1
fi

cp "$PLUGIN_JAR_PATH" "$BUILD_DIR/$PLUGIN_JAR_NAME"

PLUGIN_POM="$ROOT_DIR/plugin/pom.xml"

# Attempt to extract version from plugin/pom.xml; if not found fall back to "unversioned" label
VERSION="$(grep -m 1 -oP '(?<=<version>).*?(?=</version>)' "$PLUGIN_POM" 2>/dev/null || true)"
if [[ -z "$VERSION" ]]; then
  VERSION="unversioned"
fi
FINAL_DATAPACK_NAME="SilicaCraft_Datapack_${VERSION}.zip"
FINAL_RESOURCEPACK_NAME="SilicaCraft_Resourcepack_${VERSION}.zip"

# rename plugin jar to SilicaCraft_plugin_<version>.jar inside build folder
PLUGIN_FINAL_JAR_NAME="SilicaCraft_plugin_${VERSION}.jar"
mv "$BUILD_DIR/$PLUGIN_JAR_NAME" "$BUILD_DIR/$PLUGIN_FINAL_JAR_NAME"

# Validate pack.mcmeta exists in source datapack and resourcepack directories
if [[ ! -f "$ROOT_DIR/datapack/pack.mcmeta" ]]; then
  echo "ERROR: missing pack.mcmeta in datapack/ directory" >&2
  exit 1
fi
if [[ ! -f "$ROOT_DIR/resourcespack/pack.mcmeta" ]]; then
  echo "ERROR: missing pack.mcmeta in resourcespack/ directory" >&2
  exit 1
fi

# Zip the contents of the directories rather than the folder itself, so pack.mcmeta sits at the zip root
rm -f "$BUILD_DIR/$FINAL_DATAPACK_NAME" "$BUILD_DIR/$FINAL_RESOURCEPACK_NAME"
( cd "$ROOT_DIR/datapack" && zip -rq "$BUILD_DIR/$FINAL_DATAPACK_NAME" . )
( cd "$ROOT_DIR/resourcespack" && zip -rq "$BUILD_DIR/$FINAL_RESOURCEPACK_NAME" . )

rm -f "$ROOT_DIR/SandSystem_Project.zip"

# Validate that the created zips contain pack.mcmeta at the root
ensure_packmeta_in_zip() {
  local zipfile="$1"
  if command -v zipinfo >/dev/null 2>&1; then
    zipinfo -1 "$zipfile" | grep -qx "pack.mcmeta" || return 1
  else
    unzip -l "$zipfile" | awk 'NR>3 {print $4}' | grep -qx "pack.mcmeta" || return 1
  fi
  return 0
}

if ! ensure_packmeta_in_zip "$BUILD_DIR/$FINAL_DATAPACK_NAME"; then
  echo "ERROR: $BUILD_DIR/$FINAL_DATAPACK_NAME does not contain pack.mcmeta at the root" >&2
  exit 1
fi
if ! ensure_packmeta_in_zip "$BUILD_DIR/$FINAL_RESOURCEPACK_NAME"; then
  echo "ERROR: $BUILD_DIR/$FINAL_RESOURCEPACK_NAME does not contain pack.mcmeta at the root" >&2
  exit 1
fi

echo "Build complete. Outputs:"
echo " - Plugin jar: $BUILD_DIR/$PLUGIN_FINAL_JAR_NAME"
echo " - Datapack zip: $BUILD_DIR/$FINAL_DATAPACK_NAME"
echo " - Resourcepack zip: $BUILD_DIR/$FINAL_RESOURCEPACK_NAME"

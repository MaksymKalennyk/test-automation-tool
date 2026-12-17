#!/bin/bash
# Copyright 2000-2022 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.

#immediately exit script with an error if a command fails
set -euo pipefail

cd "$(dirname "$0")"

MOUNT_POINT="/Volumes/$1"
EXPLODED=${4:-"./$2.exploded"}
RESULT_DMG=${3:-"$1.dmg"}
TEMP_DMG="$2.temp.dmg"
BG_PIC="$2.png"
CLEANUP_EXPLODED=${5:-"true"}
CONTENT_SIGNED=${6:-"true"}

ENTITLEMENTS="$TESTLUM_IDE_PROJECT_LOCATION/platform/build-scripts/tools/mac/scripts/entitlements.xml"
ENTITLEMENTS_RECORDER="$TESTLUM_IDE_PROJECT_LOCATION/platform/build-scripts/tools/mac/scripts/entitlements.plist"

function log() {
  echo "$(date '+[%H:%M:%S]') [$RESULT_DMG] $*"
}

function retry() {
  local operation=$1
  local limit=$2
  shift
  shift
  local attempt=1
  while true; do
    # shellcheck disable=SC2015
    "$@" && { log "$operation done"; return 0; } || {
      ec=$?
      if [[ $attempt -ge limit ]]; then
        log "$operation failed with exit code $ec. Attempt $attempt/$limit."
        return $ec
      fi
      log "$operation failed with exit code $ec. Attempt $attempt/$limit, will wait 30 seconds before next attempt."
      sleep 30;
      ((attempt++))
    }
  done
}


BUILD_NAME=$(ls "$EXPLODED")
log "BUILD_NAME is $BUILD_NAME"
VOLNAME="${BUILD_NAME%.app}"
log "VOLNAME is $VOLNAME"

function cleanup() {
  if [ "$CLEANUP_EXPLODED" = "true" ]; then
    rm -rf "$EXPLODED"
  fi
  rm -f "$TEMP_DMG" || true
}

trap 'cleanup' EXIT

function generate_DS_Store() {
  if ! python3 --version; then
    log "python3 is required for DMG/DS_Store generation"
    exit 1
  fi
  log "ds_store library is required for DMG/DS_Store generation, installing in a Python virtual environment"
  python3 -m venv .
  ./bin/pip3 install mac-alias==2.2.0 ds-store==1.3.0
  ./bin/python3 makedmg.py "$VOLNAME" "$BG_PIC" "$1"
  log "DMG/DS_Store is generated"
  rm -rf "$MOUNT_POINT/.fseventsd"
}

sign_macho() {
  local f="$1"
  [[ -f "$f" ]] || return 0
  if [[ -L "$f" ]]; then
    local tmp="${f}.tmp"; /bin/cp -L "$f" "$tmp" && mv -f "$tmp" "$f"
  fi
  /usr/bin/xattr -c "$f" 2>/dev/null || true
  chmod +x "$f" 2>/dev/null || true
  /usr/bin/codesign -s "$MAC_SIGNING_KEY_ID" --force --options runtime --timestamp "$f"
  /usr/bin/codesign --verify -v "$f"
}

sign_jar_contents() {
  local jar_path="$1"
  local abs_jar_path=""
  local tmp_dir=""

  abs_jar_path=$(realpath "$jar_path")
  tmp_dir=$(mktemp -d)

  log "Processing JAR: $jar_path"

  if ! unzip -q "$abs_jar_path" -d "$tmp_dir"; then
    log "Error: Failed to unzip $jar_path"
    rm -rf "$tmp_dir"
    return 1
  fi

  find "$tmp_dir" -type f \( -name "*.jnilib" -o -name "*.dylib" -o -name "*.so" \) -print0 > "${tmp_dir}/sign_list"

  while IFS= read -r -d '' binary; do
    log "Signing nested binary: $binary"
    /usr/bin/codesign -s "$MAC_SIGNING_KEY_ID" --force --options runtime --timestamp "$binary"
  done < "${tmp_dir}/sign_list"

  log "Repacking JAR: $jar_path"
  (cd "$tmp_dir" && jar cf "$abs_jar_path" .)

  rm -rf "$tmp_dir"
}

copyRecorderApp() {
  # copy entire recorder app from build artifact in recorder project based on final build architecture
    if [[ "$RESULT_DMG" == *"aarch64"* ]]; then
      cp -a "$RECORDER_PROJECT_LOCATION/packages/selenium-ide/dist/mac-arm64/Testlum Recorder.app" "$EXPLODED/$BUILD_NAME/Contents"
    else
      cp -a "$RECORDER_PROJECT_LOCATION/packages/selenium-ide/dist/mac/Testlum Recorder.app" "$EXPLODED/$BUILD_NAME/Contents"
      # replace some recorder's files from ide project (all files which we usually rolled back during commits)
      cp -a "$TESTLUM_IDE_PROJECT_LOCATION/Testlum Recorder.app/Contents/Frameworks/Electron Framework.framework/Electron Framework" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Frameworks/Electron Framework.framework/Electron Framework"
      cp -a "$TESTLUM_IDE_PROJECT_LOCATION/Testlum Recorder.app/Contents/Frameworks/Mantle.framework/Mantle" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Frameworks/Mantle.framework/Mantle"
      cp -a "$TESTLUM_IDE_PROJECT_LOCATION/Testlum Recorder.app/Contents/Frameworks/ReactiveObjC.framework/ReactiveObjC" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Frameworks/ReactiveObjC.framework/ReactiveObjC"
      cp -a "$TESTLUM_IDE_PROJECT_LOCATION/Testlum Recorder.app/Contents/Frameworks/Squirrel.framework/Squirrel" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Frameworks/Squirrel.framework/Squirrel"
      cp -a "$TESTLUM_IDE_PROJECT_LOCATION/Testlum Recorder.app/Contents/Resources/app.asar.unpacked/node_modules/electron-chromedriver/bin/chromedriver" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Resources/app.asar.unpacked/node_modules/electron-chromedriver/bin/chromedriver"
      cp -a "$TESTLUM_IDE_PROJECT_LOCATION/Testlum Recorder.app/Contents/Resources/app.asar.unpacked/node_modules/electron-chromedriver/bin/libffmpeg.dylib" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Resources/app.asar.unpacked/node_modules/electron-chromedriver/bin/libffmpeg.dylib"
    fi
}

if [[ "$DO_NEED_TO_SIGN" == "true" ]]; then
  if [[ "$RESULT_DMG" == *"aarch64"* ]]; then
    DISPATCH="aarch64"
    SQLITE="mac-aarch64"
  else
    DISPATCH="amd64"
    SQLITE="mac-x86_64"
  fi

  log "Signing app bundle $EXPLODED/$BUILD_NAME ..."
  xattr -cr "$EXPLODED/$BUILD_NAME" || true

  copyRecorderApp

  codesign --force --options runtime --sign "$MAC_SIGNING_KEY_ID" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Frameworks/Electron Framework.framework/Versions/A/Libraries/libffmpeg.dylib"
  codesign --force --options runtime --sign "$MAC_SIGNING_KEY_ID" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Frameworks/Electron Framework.framework/Versions/A/Libraries/libEGL.dylib"
  codesign --force --options runtime --sign "$MAC_SIGNING_KEY_ID" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Frameworks/Electron Framework.framework/Versions/A/Libraries/libGLESv2.dylib"
  codesign --force --options runtime --sign "$MAC_SIGNING_KEY_ID" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Frameworks/Electron Framework.framework/Versions/A/Libraries/libvk_swiftshader.dylib"
  codesign --force --options runtime --sign "$MAC_SIGNING_KEY_ID" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Frameworks/Squirrel.framework/Versions/A/Resources/ShipIt"
  codesign --force --options runtime --sign "$MAC_SIGNING_KEY_ID" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Resources/app.asar.unpacked/node_modules/@seleniumhq/side-api/node_modules/@seleniumhq/side-runtime/node_modules/selenium-webdriver/bin/macos/selenium-manager"
  codesign --force --options runtime --sign "$MAC_SIGNING_KEY_ID" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Resources/app.asar.unpacked/node_modules/@seleniumhq/side-runtime/node_modules/selenium-webdriver/bin/macos/selenium-manager"
  codesign --force --options runtime --sign "$MAC_SIGNING_KEY_ID" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Resources/app.asar.unpacked/node_modules/selenium-webdriver/bin/macos/selenium-manager"
  codesign --force --options runtime --sign "$MAC_SIGNING_KEY_ID" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Resources/app.asar.unpacked/node_modules/electron-chromedriver/bin/chromedriver"

  if [[ "$RESULT_DMG" != *"aarch64"* ]]; then
    codesign --force --options runtime --sign "$MAC_SIGNING_KEY_ID" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app/Contents/Resources/app.asar.unpacked/node_modules/electron-chromedriver/bin/libffmpeg.dylib"
  fi


  codesign --sign "$MAC_SIGNING_KEY_ID" --verbose=4 --deep --options runtime --force --timestamp --entitlements "$ENTITLEMENTS_RECORDER" "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app"

  log "Verifying Recorder app..."
  codesign --verify --deep --verbose=4 "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app"
  codesign -dvv "$EXPLODED/$BUILD_NAME/Contents/Testlum Recorder.app"
  # IDE libs
  sign_macho "$EXPLODED/$BUILD_NAME/Contents/lib/jna/$DISPATCH/libjnidispatch.jnilib"
  sign_macho "$EXPLODED/$BUILD_NAME/Contents/lib/native/$SQLITE/libsqliteij.jnilib"
  sign_macho "$EXPLODED/$BUILD_NAME/Contents/lib/pty4j/darwin/libpty.dylib"

#  sign_macho "$EXPLODED/$BUILD_NAME/Contents/lib/grpc.jar"
#  sign_macho "$EXPLODED/$BUILD_NAME/Contents/lib/util-8.jar"
#  sign_macho "$EXPLODED/$BUILD_NAME/Contents/plugins/maven/lib/maven3/lib/jansi-2.4.0.jar"
#  sign_macho "$EXPLODED/$BUILD_NAME/Contents/plugins/vcs-svn/lib/vcs-svn.jar"

  # Find all JARs and check if they contain native Apple binaries
  sign_jar_contents "$EXPLODED/$BUILD_NAME/Contents/lib/grpc.jar"
  sign_jar_contents "$EXPLODED/$BUILD_NAME/Contents/lib/util-8.jar"
  sign_jar_contents "$EXPLODED/$BUILD_NAME/Contents/plugins/maven/lib/maven3/lib/jansi-2.4.0.jar"
  sign_jar_contents "$EXPLODED/$BUILD_NAME/Contents/plugins/vcs-svn/lib/vcs-svn.jar"
  sign_macho "$EXPLODED/$BUILD_NAME/Contents/bin/fsnotifier"
  sign_macho "$EXPLODED/$BUILD_NAME/Contents/bin/libmacscreenmenu64.dylib"
  sign_macho "$EXPLODED/$BUILD_NAME/Contents/bin/libnst64.dylib"
  sign_macho "$EXPLODED/$BUILD_NAME/Contents/bin/printenv"
  sign_macho "$EXPLODED/$BUILD_NAME/Contents/bin/repair"
  sign_macho "$EXPLODED/$BUILD_NAME/Contents/bin/restarter"
  sign_macho "$EXPLODED/$BUILD_NAME/Contents/plugins/webp/lib/libwebp/mac/libwebp_jni64.dylib"
  for L in \
    "$EXPLODED/$BUILD_NAME/Contents/lib/jna/aarch64/libjnidispatch.jnilib" \
    "$EXPLODED/$BUILD_NAME/Contents/lib/native/mac-aarch64/libsqliteij.jnilib" \
    "$EXPLODED/$BUILD_NAME/Contents/lib/pty4j/darwin-aarch64/libpty.dylib" \
    "$EXPLODED/$BUILD_NAME/Contents/lib/pty4j/darwin/arm64/libpty.dylib"
  do
    sign_macho "$L"
  done

  codesign -s "$MAC_SIGNING_KEY_ID" --force --options runtime --timestamp "$EXPLODED/$BUILD_NAME/Contents/pretty_print_xml.xsl"
  codesign -s "$MAC_SIGNING_KEY_ID" --force --options runtime --timestamp "$EXPLODED/$BUILD_NAME/Contents/pretty_print_config_xml.xsl"
  codesign -s "$MAC_SIGNING_KEY_ID" --force --options runtime --timestamp "$EXPLODED/$BUILD_NAME/Contents/user_data.enc"
  codesign -s "$MAC_SIGNING_KEY_ID" --force --options runtime --timestamp "$EXPLODED/$BUILD_NAME/Contents/build_config.properties"
  codesign --remove-signature "$EXPLODED/$BUILD_NAME" 2>/dev/null || true
  codesign -s "$MAC_SIGNING_KEY_ID" --deep --options runtime --timestamp --entitlements "$ENTITLEMENTS" "$EXPLODED/$BUILD_NAME"
  codesign --verify --deep --strict -v "$EXPLODED/$BUILD_NAME"
else
  copyRecorderApp
fi

mkdir "${EXPLODED}/.background"
if [ -f "${BG_PIC}" ]; then
  mv "${BG_PIC}" "${EXPLODED}/.background"
fi
ln -s /Applications "${EXPLODED}/Applications"
# allocate space for .DS_Store
# it's ok to have relatively big (10 MB) empty file, those space would be compressed in resulted dmg
# otherwise 'no space left on device' errors may occur on attempt to generate relatively small .DS_Store (12 KB)
dd if=/dev/zero of="${EXPLODED}/DSStorePlaceHolder" bs=1024 count=10240
stat "${EXPLODED}/DSStorePlaceHolder"

log "Creating unpacked r/w disk image ${VOLNAME}..."
hdiutil create -srcfolder "${EXPLODED}" -volname "$VOLNAME" -anyowners -nospotlight -fs HFS+ -fsargs "-c c=64,a=16,e=16" -format UDRW "$TEMP_DMG"

# check if the image already mounted
if [ -d "$MOUNT_POINT" ]; then
  diskutil unmount "$MOUNT_POINT"
fi
retry "Waiting for $MOUNT_POINT unmounted" 10 [ ! -d "$MOUNT_POINT" ]

# mount this image
log "Mounting unpacked r/w disk image..."
device=$(hdiutil attach -readwrite -noverify -noautoopen -mountpoint "$MOUNT_POINT" "$TEMP_DMG" | grep '^/dev/' | awk 'NR==1{print $1}')
log "Mounted as $device"
sleep 10
find "$MOUNT_POINT" -maxdepth 1

# set properties
log "Updating $VOLNAME disk image styles..."
stat "$MOUNT_POINT/DSStorePlaceHolder"
rm "$MOUNT_POINT/DSStorePlaceHolder"

generate_DS_Store "$1"

if [[ -n ${SOURCE_DATE_EPOCH+x} ]]; then
  timestamp=$(date -r "$SOURCE_DATE_EPOCH" +%Y%m%d%H%m)
  log "Updating access and modification times for files and symbolic links in $RESULT_DMG to $timestamp"
  find "$MOUNT_POINT" -exec touch -amht "$timestamp" '{}' \;
fi

if [ "$DO_NEED_TO_SIGN" == "true" ]; then
  codesign --verify --deep --strict --verbose "$MOUNT_POINT/$BUILD_NAME"
fi

function detach_disk() {
  sync --file-system "$MOUNT_POINT"
  hdiutil detach "$device"
}

retry "Detaching disk" 3 detach_disk

log "Compressing r/w disk image to ${RESULT_DMG}..."
hdiutil convert "$TEMP_DMG" -format ULFO -imagekey lzfse-level=9 -o "$RESULT_DMG"

if hdiutil internet-enable -help >/dev/null 2>/dev/null; then
  hdiutil internet-enable -no "$RESULT_DMG"
fi
hdiutil verify "$RESULT_DMG"

# --- SIGN DMG ---
if [[ "$DO_NEED_TO_SIGN" == "true" ]]; then
  log "Signing DMG $RESULT_DMG ..."
  codesign --force --verify --verbose --sign "$MAC_SIGNING_KEY_ID" "$RESULT_DMG"
  log "DMG signed"
fi

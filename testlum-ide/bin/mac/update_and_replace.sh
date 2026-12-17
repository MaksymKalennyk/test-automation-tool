#!/bin/bash
set -e

if [[ $# -ne 2 ]]; then
  exit 1
fi

DMG="$1"
TARGET="$2"
APP_NAME="Testlum Desktop PE.app"

hdiutil attach "$DMG" >/dev/null
hdiutil verify "$DMG" || exit 10
MOUNT_POINT="/Volumes/Testlum Desktop PE"
if [ ! -d "$MOUNT_POINT" ]; then
  exit 2
fi

APP_PATH="$TARGET/$APP_NAME"
if pgrep -f "$APP_PATH" > /dev/null; then
  pkill -f "$APP_PATH"
  for i in {1..15}; do
    if ! pgrep -f "$APP_PATH" > /dev/null; then
      break
    fi
    sleep 1
  done
  if pgrep -f "$APP_PATH" > /dev/null; then
    pkill -9 -f "$APP_PATH"
    sleep 1
  fi
fi

if [ -d "$APP_PATH" ]; then
  sudo rm -rf "$APP_PATH"
fi

sudo cp -R "$MOUNT_POINT/$APP_NAME" "$TARGET/"
REALUSER=$(stat -f "%Su" "$HOME")
sudo chown -R "$REALUSER" "$TARGET/$APP_NAME"
sudo xattr -r -d com.apple.quarantine "$TARGET/$APP_NAME" 2>/dev/null || true

cd /
sync

sleep 2

detach_dmg() {
  local MOUNT_POINT="$1"
  for i in {1..5}; do
    sleep 2
    hdiutil detach "$MOUNT_POINT" -force && return 0
  done
  return 1
}

detach_dmg "$MOUNT_POINT"

rm -f "$DMG"

open "$TARGET/$APP_NAME"
#!/bin/bash

if [ -z "$1" ]; then
  echo "Error: No target OS specified."
  echo "Usage: $0 <target_os>"
  exit 1
fi

TARGET_OS=$1

SOURCE_DIR="/opt/app/out/idea-ce/artifacts"

DEST_DIR="/opt/app/installers"
DEST_DIR_INTEL="$DEST_DIR/intel"
DEST_DIR_M="$DEST_DIR/m"

echo "Create destination directory for installers for INTEL processors..."
mkdir -p "$DEST_DIR_INTEL"
echo "Create destination directory for installers for M processors..."
mkdir -p "$DEST_DIR_M"

case "$TARGET_OS" in
  windows)
    echo "Copy installers for WINDOWS and INTEL processors..."
        for file in "$SOURCE_DIR"/*.exe;
        do
          if [[ -e "$file" && ! "$file" == *-aarch64.exe ]]; then
            cp "$file" "$DEST_DIR_INTEL"
          fi
        done
    echo "Copy installers for WINDOWS and M processors..."
        for file in "$SOURCE_DIR"/*-aarch64.exe;
        do
          if [ -e "$file" ]; then
            cp "$file" "$DEST_DIR_M"
          fi
        done
        ;;
  linux)
    echo "Copy installers for LINUX and INTEL processors..."
        for file in "$SOURCE_DIR"/*.tar.gz;
        do
          if [[ -e "$file" && ! "$file" == *-aarch64.tar.gz ]]; then
            cp "$file" "$DEST_DIR_INTEL"
          fi
        done
    echo "Copy installers for LINUX and M processors..."
        for file in "$SOURCE_DIR"/*-aarch64.tar.gz;
        do
          if [ -e "$file" ]; then
            cp "$file" "$DEST_DIR_M"
          fi
        done
        ;;
  *)
    echo "Error: Unsupported target OS '$TARGET_OS'. Supported values are: mac, windows, linux."
    exit 1
    ;;
esac

echo "Files have been copied to $DEST_DIR based on target OS '$TARGET_OS'."
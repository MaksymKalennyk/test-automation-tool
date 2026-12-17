#!/bin/sh

if [ -z "$1" ]; then
  echo "Error: No IDE Build version specified."
  echo "Usage: sh pushExeToS3.sh <IDE_VERSION> <dev|prod>"
  echo "Example: sh pushExeToS3.sh 1.0.0 dev"
  exit 1
fi

IDE_VERSION="$1"
ENVIRONMENT="$2"

if [ "$ENVIRONMENT" = "dev" ]; then
  S3_BUCKET="testlum-build"
elif [ "$ENVIRONMENT" = "prod" ]; then
  S3_BUCKET="testlum-build-prod"
else
  echo "Error: Wrong environment was provided. Possible values: dev / prod"
  exit 1
fi

export AWS_ACCESS_KEY_ID="AKIAQUV3CEHHGO3NPPUE"
export AWS_SECRET_ACCESS_KEY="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"
export AWS_DEFAULT_REGION="eu-north-1"

ARTIFACTS_DIR="./out/idea-ce/artifacts"

if [ -f "$ARTIFACTS_DIR/testlumIC-$IDE_VERSION.exe" ]; then
  mv "$ARTIFACTS_DIR/testlumIC-$IDE_VERSION.exe" \
     "$ARTIFACTS_DIR/TestlumIDE_$IDE_VERSION.exe"
else
  echo "Warning: $ARTIFACTS_DIR/testlumIC-$IDE_VERSION.exe not found"
fi

if [ -f "$ARTIFACTS_DIR/testlumIC-$IDE_VERSION-aarch64.exe" ]; then
  mv "$ARTIFACTS_DIR/testlumIC-$IDE_VERSION-aarch64.exe" \
     "$ARTIFACTS_DIR/TestlumIDE_$IDE_VERSION-aarch64.exe"
fi

aws s3 cp "$ARTIFACTS_DIR" "s3://$S3_BUCKET/$IDE_VERSION/" \
  --recursive --exclude "*" --include "TestlumIDE_*.exe"

if [ -f "./changelog.md" ]; then
  aws s3 cp ./changelog.md "s3://$S3_BUCKET/$IDE_VERSION/changelog.md"
else
  echo "Warning: changelog.md not found, skipping upload"
fi

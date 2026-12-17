#!/bin/sh

if [ -z "$1" ]; then
  echo "Error: No IDE Build version specified."
  echo "Usage: sh pushDmgToS3.sh <IDE_VERSION>"
  echo "Example: sh pushDmgToS3.sh 1.0.0 dev/prod"
  exit 1
fi

IDE_VERSION=$1
ENVIRONMENT=$2

if [ "$ENVIRONMENT" == "dev" ]; then
  S3_BUCKET="testlum-build"
elif [ "$ENVIRONMENT" == "prod" ]; then
  S3_BUCKET="testlum-build-prod"
else
  echo "Error: Wrong environment was provided. Possible values: dev / prod"
  exit 1
fi

export AWS_ACCESS_KEY_ID="AKIAQUV3CEHHGO3NPPUE"
export AWS_SECRET_ACCESS_KEY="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"
export AWS_DEFAULT_REGION="eu-north-1"

mv ./out/idea-ce/artifacts/testlumIC-$IDE_VERSION.dmg ./out/idea-ce/artifacts/TestlumIDE_$IDE_VERSION.dmg
mv ./out/idea-ce/artifacts/testlumIC-$IDE_VERSION-aarch64.dmg ./out/idea-ce/artifacts/TestlumIDE_$IDE_VERSION-aarch64.dmg

aws s3 cp ./out/idea-ce/artifacts s3://$S3_BUCKET/$IDE_VERSION/ --recursive --exclude "*" --include "TestlumIDE_*.dmg"
aws s3 cp ./changelog.md s3://$S3_BUCKET/$IDE_VERSION/changelog.md

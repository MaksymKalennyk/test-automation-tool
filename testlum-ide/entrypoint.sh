#!/bin/sh

mv /s3/installers/intel/testlumIC-232.SNAPSHOT.$FILE_EXTENSION /s3/installers/intel/TestlumIDE_$IDE_VERSION.$FILE_EXTENSION
mv /s3/installers/m/testlumIC-232.SNAPSHOT-aarch64.$FILE_EXTENSION /s3/installers/m/TestlumIDE_$IDE_VERSION-aarch64.$FILE_EXTENSION

aws s3 cp /s3/installers/m s3://testlum-build-prod/$IDE_VERSION/ --recursive --exclude "*" --include "TestlumIDE_*.$FILE_EXTENSION"
aws s3 cp /s3/installers/intel s3://testlum-build-prod/$IDE_VERSION/ --recursive --exclude "*" --include "TestlumIDE_*.$FILE_EXTENSION"

exec "$@"
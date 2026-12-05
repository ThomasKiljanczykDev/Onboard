#!/usr/bin/env bash
# Fails when the committed api.txt files differ from the public API. Run from the repository root.
set -euo pipefail

./gradlew metalavaGenerateSignatureRelease --stacktrace
if ! git diff --exit-code -- '*/api.txt'; then
  echo "::error::Public API changed. Run ./gradlew metalavaGenerateSignatureRelease and commit api.txt."
  exit 1
fi

#!/usr/bin/env bash
# Fails when the committed ABI dumps differ from the public API. Run from the repository root on macOS.
set -euo pipefail

./gradlew checkKotlinAbi --stacktrace || {
  echo "::error::Public API changed. Run ./gradlew updateKotlinAbi and commit the api/ dumps."
  exit 1
}

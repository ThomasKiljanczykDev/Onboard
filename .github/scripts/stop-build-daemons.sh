#!/usr/bin/env bash
# Frees the build daemons' memory for the emulator. Run from the repository root.
set -euo pipefail

./gradlew --stop
# `--stop` does not reach the Kotlin compile daemons.
pkill -f KotlinCompileDaemon || true
for _ in {1..15}; do
  if ! pgrep -f KotlinCompileDaemon > /dev/null; then
    break
  fi
  sleep 2
done
pkill -9 -f KotlinCompileDaemon || true
free -m

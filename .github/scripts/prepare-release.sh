#!/usr/bin/env bash
# Writes the next version to GITHUB_OUTPUT, the notes to RUNNER_TEMP/notes.md, and both to the step summary.
# Fails when no commit since the last release releases. Needs git-cliff and the full history.
set -euo pipefail

notes="$RUNNER_TEMP/notes.md"
version="$("$(dirname "$0")/next-version.sh" --notes "$notes")"
if [ -z "$version" ]; then
  echo "::error::Nothing to release: no feat, fix, perf, revert, or build(deps) commit since the last release."
  exit 1
fi
echo "version=$version" >> "$GITHUB_OUTPUT"
{
  echo "## Onboard $version"
  echo
  cat "$notes"
} >> "$GITHUB_STEP_SUMMARY"

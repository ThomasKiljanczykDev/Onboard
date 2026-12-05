#!/usr/bin/env bash
# Creates the tag vVERSION on GITHUB_SHA and its GitHub release with the notes in RUNNER_TEMP/notes.md.
# Skips a release that exists. Needs an authenticated gh.
set -euo pipefail

if gh release view "v$VERSION" > /dev/null 2>&1; then
  echo "The release v$VERSION exists."
else
  gh release create "v$VERSION" --target "$GITHUB_SHA" --title "Onboard $VERSION" \
    --notes-file "$RUNNER_TEMP/notes.md"
fi

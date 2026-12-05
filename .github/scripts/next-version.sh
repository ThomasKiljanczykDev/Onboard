#!/usr/bin/env bash
# Prints the next version, computed from the Conventional Commits since the last v* tag, or nothing.
# A "Release-As: X.Y.Z" footer sets the version. Needs git-cliff and the full history.
#
# Usage: next-version.sh [--with-commit MESSAGE] [--notes FILE]
#   --with-commit  Counts MESSAGE as one more commit, as a pull request preview does.
#   --notes        Writes the release notes to FILE: .github/release-notes/<version>.md if it exists,
#                  otherwise the notes git-cliff generates.
set -euo pipefail
cd "$(dirname "$0")/../.."

extra=""
notes=""
while (($#)); do
  case "$1" in
    --with-commit) extra="$2"; shift 2 ;;
    --notes) notes="$2"; shift 2 ;;
    *) echo "Unknown argument: $1" >&2; exit 2 ;;
  esac
done

cliff=(git-cliff --unreleased)
if [[ -n "$extra" ]]; then
  cliff+=(--with-commit "$extra")
fi

last_tag=$(git describe --tags --abbrev=0 --match 'v[0-9]*.[0-9]*.[0-9]*' 2>/dev/null || true)
range=${last_tag:+$last_tag..}HEAD
release_as=$({ git log --format=%B "$range"; printf '%s\n' "$extra"; } |
  sed -n 's/^Release-As: *v\{0,1\}\([0-9][0-9.]*[0-9]\) *$/\1/p' | head -n1)

releasable=$("${cliff[@]}" --context 2>/dev/null | jq '[.[].commits[]] | length')
if [[ -z "$release_as" && "$releasable" -eq 0 ]]; then
  exit 0
fi

version=${release_as:-$("${cliff[@]}" --bumped-version 2>/dev/null)}
version=${version#v}

if [[ -n "$notes" ]]; then
  if [[ -f ".github/release-notes/$version.md" ]]; then
    cp ".github/release-notes/$version.md" "$notes"
  else
    "${cliff[@]}" --tag "v$version" --strip all > "$notes" 2>/dev/null
  fi
fi
echo "$version"

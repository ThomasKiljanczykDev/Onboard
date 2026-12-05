#!/usr/bin/env bash
# Creates or updates the pull request comment that shows the release a merge produces.
# Needs NUMBER, TITLE, BODY, GITHUB_REPOSITORY, RUNNER_TEMP, git-cliff, the full history, and an authenticated gh.
set -euo pipefail

marker='<!-- release-preview -->'
notes="$RUNNER_TEMP/notes.md"
comment="$RUNNER_TEMP/comment.md"

version="$("$(dirname "$0")/next-version.sh" --with-commit "$(printf '%s\n\n%s' "$TITLE" "$BODY")" \
  --notes "$notes" || true)"
{
  echo "$marker"
  if [ -n "$version" ]; then
    echo "The next release after this pull request merges is **$version**."
    echo
    echo "<details><summary>Release notes</summary>"
    echo
    cat "$notes"
    echo
    echo "</details>"
  else
    echo "This pull request does not produce a release."
    echo "Only feat, fix, perf, revert, and build(deps) commits release."
  fi
} > "$comment"

id="$(gh api "repos/$GITHUB_REPOSITORY/issues/$NUMBER/comments" --paginate \
  --jq ".[] | select(.body | startswith(\"$marker\")) | .id" | head -n1)"
if [ -n "$id" ]; then
  gh api -X PATCH "repos/$GITHUB_REPOSITORY/issues/comments/$id" -F body=@"$comment" > /dev/null
else
  gh api "repos/$GITHUB_REPOSITORY/issues/$NUMBER/comments" -F body=@"$comment" > /dev/null
fi

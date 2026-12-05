#!/usr/bin/env bash
# Opens an issue for each release credential that expires within 60 days, unless one is open.
# Needs FINGERPRINT (signing key), TOKEN_EXPIRES (YYYY-MM-DD), GITHUB_REPOSITORY, and an authenticated gh. GNU date.
set -euo pipefail

warn_before=$((60 * 86400))
now=$(date +%s)

key_expiry=$(curl -sf "https://keyserver.ubuntu.com/pks/lookup?op=get&search=0x$FINGERPRINT" |
  gpg --show-keys --with-colons 2>/dev/null | awk -F: '/^pub/ { print $7; exit }')
if [ -z "$key_expiry" ]; then
  echo "::error::keyserver.ubuntu.com does not serve the key $FINGERPRINT, or the key has no expiry."
  exit 1
fi
token_expiry=$(date -d "$TOKEN_EXPIRES" +%s)

remind() {
  local title="$1" expires="$2" body="$3"
  if [ $((expires - now)) -gt "$warn_before" ]; then
    echo "$title: $(date -d "@$expires" +%F), more than 60 days away."
    return
  fi
  open_issues=$(gh issue list --repo "$GITHUB_REPOSITORY" --state open --search "\"$title\" in:title" \
    --json number --jq 'length')
  if [ "$open_issues" -eq 0 ]; then
    gh issue create --repo "$GITHUB_REPOSITORY" --title "$title" \
      --body "$(printf 'Expires on %s.\n\n%s\n\nSteps: RELEASING.md, section "Renew the credentials".' \
        "$(date -d "@$expires" +%F)" "$body")"
  fi
}

remind "Renew the release signing key" "$key_expiry" \
  "Releases fail after this date, and Maven Central rejects signatures from an expired key."
remind "Renew the Maven Central token" "$token_expiry" \
  "Uploads to Maven Central fail after this date."

#!/usr/bin/env bash

# smoke.sh: run after each deployment. Needs curl and jq.
set -euo pipefail
API="${API_BASE_URL:?}"
ORIGIN="${FRONTEND_ORIGIN:?}"
USERNAME="${GITHUB_USERNAME:?}"

headers=$(mktemp)
body=$(curl -fsS --max-time 15 -D "$headers" -H "Origin: $ORIGIN" "$API/api/github/calendar/$USERNAME")

grep -qi '^content-type: application/json'          "$headers"
grep -qi '^cache-control: max-age=1800, public'     "$headers"
grep -qi '^x-content-type-options: nosniff'         "$headers"
grep -qi "^access-control-allow-origin: $ORIGIN"    "$headers"

echo "$body" | jq -e '(.points | length) > 0'                               >/dev/null
echo "$body" | jq -e '.totalCommits | type == "number"'                     >/dev/null
echo "$body" | jq -e '.newest.date | test("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")'   >/dev/null

[ "$(curl -s -o /dev/null -w '%{http_code}' "$API/api/github/calendar/unknown-username")" = 404 ]
[ "$(curl -s -o /dev/null -w '%{http_code}' "$API/api/github/calendar/invalid_username")" = 400 ]

echo "smoke OK"

# after run, search deployment logs for github_pat_ and Bearer .
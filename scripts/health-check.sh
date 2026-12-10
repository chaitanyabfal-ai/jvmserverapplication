#!/usr/bin/env bash
# Curl all /api monitoring endpoints and report HTTP status codes.
set -u

BASE_URL="${BASE_URL:-http://localhost}"
ENDPOINTS=("/api/health" "/api/info" "/api/jvm" "/api/pool" "/api/threads" "/api/db/tables")

failures=0
for ep in "${ENDPOINTS[@]}"; do
    url="${BASE_URL}${ep}"
    body="$(curl -sS -m 10 -o /tmp/health-body.json -w '%{http_code}' "$url" 2>/dev/null)"
    if [ "$body" = "200" ]; then
        printf 'OK    %-18s HTTP %s\n' "$ep" "$body"
    else
        printf 'FAIL  %-18s HTTP %s\n' "$ep" "${body:-no-response}"
        failures=$((failures + 1))
    fi
done

if [ "$failures" -gt 0 ]; then
    echo "Health check FAILED: ${failures} endpoint(s) not returning 200."
    exit 1
fi
echo "Health check PASSED: all ${#ENDPOINTS[@]} endpoints return 200."

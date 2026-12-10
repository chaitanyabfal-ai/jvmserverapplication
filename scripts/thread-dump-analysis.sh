#!/usr/bin/env bash
# Analyze thread dumps: state histogram, blocked threads, deadlock check.
set -u

PID="${1:-${TOMCAT_PID:-}}"
OUT_DIR="${OUT_DIR:-/var/log/middleware-app}"

if [ -z "$PID" ]; then
    PID="$(jps -l 2>/dev/null | awk '/catalina|Bootstrap/ {print $1; exit}')"
fi
if [ -z "$PID" ]; then
    echo "ERROR: could not determine JVM pid. Pass it as argument: $0 <pid>" >&2
    exit 1
fi

mkdir -p "$OUT_DIR"
STAMP="$(date +%Y%m%d-%H%M%S)"
DUMP="${OUT_DIR}/threaddump-${STAMP}.txt"

echo "Capturing thread dump for pid ${PID} -> ${DUMP}"
jstack "$PID" > "$DUMP" || { echo "ERROR: jstack failed" >&2; exit 1; }

echo "-- deadlock check --"
if grep -q 'Found .* deadlock' "$DUMP"; then
    echo "DEADLOCK DETECTED:"
    grep -A 20 'Found .* deadlock' "$DUMP"
else
    echo "No deadlock detected."
fi

echo "-- thread state histogram --"
grep -oE '^java.lang.Thread.State: [A-Z_]+' "$DUMP" | awk '{print $NF}' | sort | uniq -c | sort -rn

echo "-- BLOCKED threads (top 20) --"
awk '/java.lang.Thread.State: BLOCKED/{getline; print}' "$DUMP" | head -20

echo "-- summary --"
TOTAL=$(grep -c '^"' "$DUMP")
BLOCKED=$(grep -c 'java.lang.Thread.State: BLOCKED' "$DUMP")
echo "total threads: ${TOTAL}, blocked: ${BLOCKED}"
if [ "$BLOCKED" -gt 25 ]; then
    echo "WARNING: blocked thread count above critical threshold (>25)."
fi

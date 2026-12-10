#!/usr/bin/env bash
# Analyze the JDK unified GC log: pause stats, Full vs Young counts, heap trend.
set -u

GC_LOG="${1:-${GC_LOG:-/var/log/middleware-app/gc.log}}"

if [ ! -f "$GC_LOG" ]; then
    echo "ERROR: GC log not found at ${GC_LOG}" >&2
    echo "Usage: $0 <path-to-gc.log>" >&2
    exit 1
fi

echo "== GC log analysis: ${GC_LOG} =="

echo "-- total GC events and Full GC events --"
TOTAL=$(grep -c 'Pause ' "$GC_LOG" || true)
FULL=$(grep -c 'Pause Full' "$GC_LOG" || true)
YOUNG=$(grep -cE 'Pause (Young|G1 Young|Mixed)' "$GC_LOG" || true)
echo "total pauses : ${TOTAL}"
echo "young/mixed  : ${YOUNG}"
echo "full GC      : ${FULL}"
if [ "$TOTAL" -gt 0 ] && [ "$FULL" -gt 0 ]; then
    PCT=$(( FULL * 100 / TOTAL ))
    echo "full GC ratio: ${PCT}%"
    if [ "$FULL" -gt 2 ]; then
        echo "WARNING: more than 2 Full GC events in this log window (threshold: <=2/hour)."
    fi
fi

echo "-- pause statistics (ms) --"
grep -oE '[0-9]+(\.[0-9]+)?ms' "$GC_LOG" | tr -d 'ms' | sort -n > /tmp/gc-pauses.txt
if [ -s /tmp/gc-pauses.txt ]; then
    COUNT=$(wc -l < /tmp/gc-pauses.txt)
    SUM=$(awk '{s+=$1} END {printf "%.0f", s}' /tmp/gc-pauses.txt)
    MIN=$(head -1 /tmp/gc-pauses.txt)
    MAX=$(tail -1 /tmp/gc-pauses.txt)
    P99=$(awk -v c="$COUNT" 'NR==int(c*0.99)+1' /tmp/gc-pauses.txt)
    AVG=$(awk -v s="$SUM" -v c="$COUNT" 'BEGIN {printf "%.1f", s/c}')
    echo "count=${COUNT} min=${MIN}ms avg=${AVG}ms p99=${P99}ms max=${MAX}ms"
    if awk -v p="$P99" 'BEGIN {exit !(p+0 > 1000)}'; then
        echo "WARNING: p99 pause ${P99}ms exceeds 1s threshold."
    fi
else
    echo "no pause durations found"
fi

echo "-- heap trend (after-GC heap used, last 10 events) --"
grep -E 'Pause ' "$GC_LOG" | grep -oE '[0-9]+M->[0-9]+M\([0-9]+M\)' | tail -10

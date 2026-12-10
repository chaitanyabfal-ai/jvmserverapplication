#!/usr/bin/env bash
# Capture a JVM snapshot: jstat heap/GC stats and a jstack thread dump.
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

echo "== JVM snapshot for pid ${PID} at ${STAMP} =="
echo "-- jstat -gcutil (5 samples, 1s interval) --"
jstat -gcutil "$PID" 1000 5

echo "-- jstat -gccapacity --"
jstat -gccapacity "$PID"

echo "-- jcmd VM.uptime / VM.flags --"
jcmd "$PID" VM.uptime
jcmd "$PID" VM.flags

echo "-- saving thread dump --"
jstack "$PID" > "${OUT_DIR}/threaddump-${STAMP}.txt"
echo "thread dump written to ${OUT_DIR}/threaddump-${STAMP}.txt"

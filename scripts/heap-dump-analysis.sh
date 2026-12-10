#!/usr/bin/env bash
# Trigger a live heap dump with jmap and print analysis guidance (MAT / VisualVM).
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
DUMP="${OUT_DIR}/heapdump-${STAMP}.hprof"

echo "Heap usage before dump:"
jstat -gc "$PID" | tail -1

echo "Writing live heap dump to ${DUMP} (only reachable objects)..."
jmap -dump:live,format=b,file="$DUMP" "$PID" || { echo "ERROR: jmap dump failed" >&2; exit 1; }

ls -lh "$DUMP"

echo ""
echo "Next steps (run on a workstation with the dump file):"
echo "  1. Eclipse MAT:   File > Open Heap Dump -> ${DUMP}"
echo "     Run 'Leak Suspects Report' and 'Dominator Tree'."
echo "  2. VisualVM:       File > Load -> ${DUMP}, inspect biggest objects."
echo "  3. jhat (legacy):  jhat ${DUMP}  then query OQL:"
echo "     select x from instanceof java.util.HashMap x where x.size > 100000"
echo "  4. Look for: HikariCP connection leaks, session accumulation,"
echo "     unbounded caches (HashMap growth), and large byte[] buffers."

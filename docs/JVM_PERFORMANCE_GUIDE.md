# JVM Performance Guide

Tuning and diagnosing the Java 17 JVM for the middleware demo (G1GC, 512m–1024m heap).

## 1. JVM flags in use (`config/tomcat/setenv.sh`)

| Flag | Purpose |
|---|---|
| `-Xms512m -Xmx1024m` | fixed-ish heap sizing; avoid resize pauses |
| `-XX:+UseG1GC` | low-pause collector for web workloads |
| `-XX:MaxGCPauseMillis=200` | G1 pause target (soft) |
| `-XX:+HeapDumpOnOutOfMemoryError` | automatic heap dump on OOM |
| `-Xlog:gc*:file=.../gc.log:...` | JDK unified GC log (rotating, 10 x 50 MB) |

## 2. Reading `/api/jvm`

- `heap.usedPercent` — alert > 85% sustained.
- `gcCollectors` — expect `G1 Young Generation` and `G1 Old Generation` (or `G1 Concurrent GC`).
- `totalGcCount` / `totalGcTimeMillis` — rising GC time per hour = GC pressure.

## 3. Common symptoms and causes

| Symptom | Likely cause | Next step |
|---|---|---|
| heap.usedPercent climbs to 100%, OOM | leak or undersized heap | `heap-dump-analysis.sh`, MAT Leak Suspects |
| Full GC > 2/h | heap too small, humongous allocations, leak | `gc-log-analysis.sh`, check `Pause Full` lines |
| p99 GC pause > 1 s | large heap, allocation rate, `-XX:MaxGCPauseMillis` too low for heap | raise heap or pause target, check gc.log |
| thread count grows unbounded | thread leak (no pool) | `/api/threads`, `thread-dump-analysis.sh` |

## 4. Tools

`jstat -gcutil <pid> 1000 5`, `jstat -gccapacity`, `jcmd <pid> VM.flags`, `jcmd <pid> GC.heap_info`, `jmap -histo:live` (see `scripts/jvm-monitoring.sh`).

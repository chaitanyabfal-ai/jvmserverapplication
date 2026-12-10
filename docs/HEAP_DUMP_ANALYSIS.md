# Heap Dump Analysis

Use when heap usage climbs to OOM. Automate capture with `scripts/heap-dump-analysis.sh <pid>` (`jmap -dump:live`).

## 1. Capture

```bash
jmap -dump:live,format=b,file=heapdump.hprof <pid>   # live objects only (triggers Full GC)
# on OOM the JVM already writes one via -XX:+HeapDumpOnOutOfMemoryError
```

## 2. Analyze

- **Eclipse MAT**: Open Heap Dump → *Leak Suspects Report* → *Dominator Tree*. Group by class, sort by retained heap.
- **VisualVM**: Load the dump, inspect the largest objects.
- **jhat OQL example**: `select x from instanceof java.util.HashMap x where x.size > 100000`.

## 3. What to look for in this app

| Suspect | Meaning |
|---|---|
| `com.zaxxer.hikari.pool.HikariPool` / `ProxyConnection` retained | connection leak (missing `close()` / try-with-resources) — Hikari leakDetectionThreshold 60 s should log it |
| `byte[]` / `char[]` dominating | large payloads or response buffers retained |
| `HashMap` growth in session/cache objects | unbounded cache |
| `ThreadLocal` entries on pooled threads | ThreadLocal not removed on Tomcat's reused threads |

## 4. Confirm with metrics

Correlate the dump with `/api/jvm` (heap trend) and `/api/pool` (active vs total connections). If `active == maxPoolSize` persistently, the leak is upstream of the pool.

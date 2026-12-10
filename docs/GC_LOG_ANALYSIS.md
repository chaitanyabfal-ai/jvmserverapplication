# GC Log Analysis

The JVM writes a unified GC log (`-Xlog:gc*`) to `/var/log/middleware-app/gc.log`. Automate with `scripts/gc-log-analysis.sh`.

## 1. Key lines (G1GC)

```
[info][gc] GC(42) Pause Young (Normal) (G1 Evacuation Pause) 24M->6M(512M) 3.412ms
[info][gc] GC(50) Pause Full (G1 Compaction Pause) 480M->460M(512M) 812.113ms
```

- `Pause Young` — normal young/mixed collections; should be single-digit ms.
- `Pause Full` — stop-the-world compaction; **never acceptable at > 2/hour**.
- `24M->6M(512M)` — heap before->after (total). A rising "after" value = live set growing (leak or cache growth).

## 2. Metrics to compute

- p50 / p95 / p99 pause per hour (`gc-log-analysis.sh` prints p99; alert > 1 s).
- Full GC count per hour (alert > 2).
- Heap after-GC trend (last N events) — monotonically rising = leak.
- Allocation rate: young GC frequency × young gen size.

## 3. Remediation

| Finding | Action |
|---|---|
| Frequent Full GC, small live set | increase `-Xmx`, or fix humongous allocations (objects > 50% of region size) |
| Rising after-GC heap | heap dump analysis (`HEAP_DUMP_ANALYSIS.md`) |
| Long young pauses | lower `MaxGCPauseMillis` is wrong direction — increase heap or reduce allocation rate; check for large arrays |
| GC overhead (too much time in GC) | same as OOM path: leak or undersized heap |

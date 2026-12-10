# Alerting Guidelines — middleware-monitoring-app

Thresholds, Splunk queries, and Grafana panels for 24x7 production support.

## 1. Alert thresholds

| Metric | Warning | Critical | Source |
|---|---|---|---|
| Heap used / max | > 75% for 5 min | > 85% for 5 min | `/api/jvm` |
| GC pause p99 | > 500 ms | > 1 s | `gc.log` (`-Xlog:gc*`) |
| Full GC frequency | > 1/hour | > 2/hour | `gc.log` |
| Connection pool usage (active/max) | > 70% | > 80% | `/api/pool` |
| Threads awaiting connection | > 0 for 2 min | > 5 for 5 min | `/api/pool` |
| Blocked threads | > 10 | > 25 or any deadlock | `/api/threads` |
| Deadlock detected | — | any occurrence | `/api/threads` |
| `/api/health` | 1 failed check | 2 consecutive failures | `health-check.sh` |
| HTTP 5xx rate | > 1% | > 5% | Nginx access log |

## 2. Splunk queries

Logs are shipped from `/var/log/middleware-app/` (app log + `gc.log`).

```
# Heap usage trend (per minute)
index=middleware sourcetype=middleware-app
| spath output=heap_used path=heap.used
| timechart span=1m avg(heap_used) as heap_used, max(heap.max) as heap_max

# Full GC events
index=middleware source=*/gc.log "Pause Full"
| stats count as full_gc_count by date_hour
| where full_gc_count > 2

# Long GC pauses (p99)
index=middleware source=*/gc.log "Pause Young" OR "Pause Full"
| rex field=_raw "Pause \w+ \(.*\) (?<pause_ms>\d+)ms"
| stats perc99(pause_ms) as p99_pause_ms by date_hour

# Hikari pool exhaustion / leak warnings
index=middleware sourcetype=middleware-app "HikariPool"
| search "leak" OR "awaiting" OR "Add connection"
| stats count by _raw

# Blocked threads from thread dumps
index=middleware sourcetype=threaddump state=BLOCKED
| stats count by thread_name, lock_name
```

## 3. Grafana panels

1. **JVM heap** — used / committed / max from `/api/jvm`, scraped every 15 s; alert at 85% of max.
2. **GC pauses** — parse `gc.log` pause durations; histogram panel with p50/p95/p99; alert p99 > 1 s.
3. **Full GC count** — counter panel from `gc.log`; alert > 2/hour.
4. **Hikari pool** — active / idle / total / awaiting from `/api/pool`; stacked area + awaiting gauge.
5. **Threads** — total vs daemon vs blocked from `/api/jvm` + `/api/threads`; deadlock boolean panel.
6. **Request latency** — Nginx `$request_time` histogram; p99 panel.
7. **Health** — up/down from `/api/health` with 30 s probe.

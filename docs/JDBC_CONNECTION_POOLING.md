# JDBC & Connection Pooling

## 1. Pool configuration (`AppConfig.java`, HikariCP)

| Setting | Value | Rationale |
|---|---|---|
| `maximumPoolSize` | 20 | matches Tomcat maxThreads=200 with short DB calls; prevents DB overload |
| `minimumIdle` | 5 | warm connections, avoids cold-start latency |
| `connectionTimeout` | 30 s | fail fast when pool is exhausted |
| `maxLifetime` | 30 min | recycle connections before DB/firewall idle timeouts kill them |
| `idleTimeout` | 10 min | shrink idle pool when traffic drops |
| `leakDetectionThreshold` | 60 s | logs a stack trace when a connection is held > 60 s (leak detector) |
| prepared-statement cache | `cachePrepStmts`, size 250, limit 2048, `useServerPrepStmts` | avoids re-parsing SQL; essential for throughput |

## 2. Correct resource handling (`DemoDao.java`)

Always use try-with-resources so connections return to the pool even on exceptions:

```java
try (Connection c = dataSource.getConnection();
     ResultSet rs = ...) { ... }
```

With `JdbcTemplate`, this is handled for you.

## 3. Troubleshooting via `/api/pool`

| Symptom | Meaning | Fix |
|---|---|---|
| `threadsAwaitingConnection` > 0 sustained | pool exhausted; queries too slow or leak | slow-query log, `heap-dump-analysis.sh`, check leak detection log |
| `active` pinned at 20 (= max) | all connections checked out | raise pool **and** Tomcat threads together, or fix slow queries |
| `total` < `minimumIdle` after idle | DB killed idle connections | lower `maxLifetime` below DB wait_timeout |
| Connection timeouts in log | DB down / network / firewall | `/api/health`, check MySQL processlist |

## 4. MySQL side

```sql
SHOW PROCESSLIST;                 -- who holds connections
SHOW VARIABLES LIKE 'wait_timeout';
```

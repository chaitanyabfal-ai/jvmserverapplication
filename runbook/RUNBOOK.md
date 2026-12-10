# Runbook — middleware-monitoring-app

## 1. Prerequisites

- Docker 24+ with docker compose plugin (quick start), **or** JDK 17 + Maven 3.9 + Tomcat 10.1 + MySQL 8 (standalone).
- 2 vCPU / 2 GB RAM minimum for the compose stack.

## 2. Quick start (docker compose)

```bash
cd app && mvn clean package                 # build the WAR first
docker compose -f docker/docker-compose.yml up --build -d
docker compose -f docker/docker-compose.yml logs -f tomcat
./scripts/health-check.sh                    # BASE_URL=http://localhost by default
```

Services: `nginx` on :80, `tomcat` on :8080, `mysql` on :3306. Logs land in the `app-logs` volume (`/var/log/middleware-app`).

## 3. Standalone Tomcat deploy

```bash
cd app && mvn clean package
cp app/target/middleware-monitoring-app.war $CATALINA_HOME/webapps/ROOT.war
cp config/tomcat/server.xml $CATALINA_HOME/conf/server.xml
cp config/tomcat/tomcat-users.xml $CATALINA_HOME/conf/tomcat-users.xml
cp config/tomcat/setenv.sh $CATALINA_HOME/bin/setenv.sh && chmod +x $CATALINA_HOME/bin/setenv.sh
$CATALINA_HOME/bin/startup.sh
```

## 4. Database setup

```sql
CREATE DATABASE middleware_demo CHARACTER SET utf8mb4;
CREATE USER 'middleware_user'@'%' IDENTIFIED BY 'middleware_pass';
GRANT ALL PRIVILEGES ON middleware_demo.* TO 'middleware_user'@'%';
```

`data.sql` (schema + seed rows for `demo_records`) runs automatically on startup via Spring's `DataSourceInitializer`; re-run manually with `mysql middleware_demo < app/src/main/resources/data.sql`.

## 5. Endpoint table

| Endpoint | Description |
|---|---|
| `GET /api/health` | DB ping (`SELECT 1`); `{"status":"UP"}` |
| `GET /api/info` | app version, Java version/vendor, OS, CPUs, uptime |
| `GET /api/jvm` | heap used/committed/max + %, non-heap, thread counts, GC collectors, GC count/time |
| `GET /api/pool` | Hikari active / idle / total / awaiting |
| `GET /api/threads` | state histogram, blocked threads, deadlock flag |
| `GET /api/db/tables` | table list + demo_records count |

## 6. Incident diagnostics

```bash
./scripts/health-check.sh                       # is the app up?
./scripts/jvm-monitoring.sh <pid>               # jstat + jstack snapshot
./scripts/thread-dump-analysis.sh <pid>        # histogram + deadlock check
./scripts/heap-dump-analysis.sh <pid>           # jmap live dump + MAT steps
./scripts/gc-log-analysis.sh /var/log/middleware-app/gc.log
```

Find the pid with `jps -l`. Typical triage order: health → jvm (heap/GC) → threads (blocked/deadlock) → pool (awaiting > 0) → heap dump if OOM suspected.

## 7. Alert thresholds (summary)

Heap > 85%, GC p99 > 1 s, Full GC > 2/h, pool > 80%, awaiting > 0, any deadlock. Full list + Splunk queries + Grafana panels: `config/monitoring/alerting-guidelines.md`.

## 8. Shutdown

```bash
docker compose -f docker/docker-compose.yml down          # compose stack
$CATALINA_HOME/bin/shutdown.sh                            # standalone Tomcat
```

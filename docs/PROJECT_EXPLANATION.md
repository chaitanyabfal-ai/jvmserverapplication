# Middleware Monitoring Demo — Project Explanation

Production-style reference project for an **Application & Middleware Specialist (Application Monitoring, BFSI domain)**. It is a deployable Java web application plus runbook and PDF-ready documentation that maps every job-description requirement to a concrete implementation.

## 1. Role / job description coverage

| JD requirement | Where it is demonstrated |
|---|---|
| Tomcat administration | `config/tomcat/server.xml` (tuned connector), `setenv.sh`, `tomcat-users.xml`, `docker/Dockerfile` |
| WebSphere Liberty / JBoss-WildFly / IIS / Nginx equivalents | `docs/TECH_STACK_OVERVIEW.md` (side-by-side equivalents), Nginx live in `config/nginx/nginx.conf` |
| APM concepts (Dynatrace/AppDynamics/New Relic/Datadog) | `/api/*` observability endpoints + `config/monitoring/alerting-guidelines.md` (Grafana panels, Splunk queries) |
| Log monitoring (Splunk/ELK) | `logback-spring.xml` rolling appender to `/var/log/middleware-app`, Splunk queries in alerting guidelines |
| JVM heap, GC, thread pools, connection pools | `/api/jvm`, `/api/pool`, `/api/threads`; HikariCP config in `AppConfig`; guides in `docs/` |
| Thread/heap dump and GC log analysis | `scripts/thread-dump-analysis.sh`, `heap-dump-analysis.sh`, `gc-log-analysis.sh` + matching docs |
| HTTP/REST, SSL/TLS, reverse proxy, load balancer | REST controller, Nginx reverse proxy with keepalive upstream, TLS connector in `server.xml` |
| JDBC and connection-pool troubleshooting | `DemoDao` (try-with-resources), HikariCP leak detection, `docs/JDBC_CONNECTION_POOLING.md` |
| Linux/Bash, Python/PowerShell/Ansible basics | All diagnostics are Bash scripts; runbook covers Ansible-style rollout |
| Deployment, incident/change management | `runbook/RUNBOOK.md`, docker-compose packaging |
| 24x7 production support mindset | Alert thresholds, health-check script, incident diagnostics in runbook |

## 2. Architecture

```
Client -> Nginx (:80) -> Tomcat (:8080, Spring MVC REST) -> HikariCP -> MySQL (:3306)
```

Visual diagrams: [ARCHITECTURE.md](ARCHITECTURE.md) (Mermaid) and [architecture-diagram.svg](architecture-diagram.svg) (static SVG).

Observability endpoints expose JVM / pool / thread stats. GC log + app logs go to `/var/log/middleware-app` for Splunk/ELK/Grafana ingestion.

## 3. Module map

| Path | Purpose |
|---|---|
| `app/` | Maven WAR project (Spring MVC 6, no Spring Boot) |
| `app/.../config/AppConfig.java` | HikariCP (maxPoolSize 20, minIdle 5, connTimeout 30s, maxLifetime 30min, leakDetection 60s, prepared-statement cache) + `JdbcTemplate` |
| `app/.../config/WebInitializer.java` | `DispatcherServlet` on `/` |
| `app/.../controller/MonitoringController.java` | `/api/health`, `/api/info`, `/api/jvm`, `/api/pool`, `/api/threads`, `/api/db/tables` |
| `app/.../dao/DemoDao.java` | try-with-resources JDBC + `JdbcTemplate` |
| `app/.../service/MonitoringService.java` | aggregates JVM/pool/thread stats |
| `app/.../util/ThreadDumpUtil.java` | state histogram, blocked threads, deadlock detection |
| `app/.../model/` | `AppInfo`, `PoolStats` |
| `config/tomcat/` | `server.xml`, `tomcat-users.xml`, `setenv.sh` (G1GC, heap dump, unified GC log) |
| `config/nginx/nginx.conf` | reverse proxy, headers, keepalive upstream |
| `config/monitoring/alerting-guidelines.md` | thresholds, Splunk queries, Grafana panels |
| `scripts/` | health-check, jvm-monitoring, thread/heap dump, GC log analysis |
| `docs/` | PDF-ready technical guides |
| `runbook/RUNBOOK.md` | operations runbook |
| `docker/` | Dockerfile + docker-compose (Tomcat + MySQL + Nginx) |

## 4. Build & verify

```bash
cd app && mvn clean package        # produces target/middleware-monitoring-app.war
docker compose -f docker/docker-compose.yml up --build
./scripts/health-check.sh          # all six endpoints return 200
```

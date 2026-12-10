# middleware-monitoring-app

Production-style reference project for an **Application & Middleware Specialist (Application Monitoring, BFSI)**: Spring MVC 6 WAR on Tomcat 10.1 behind Nginx, HikariCP + MySQL 8, with JVM/pool/thread observability endpoints, diagnostic scripts, alerting guidelines, and a full runbook.

## Layout

```
app/                 Maven WAR project (Java 17, Spring MVC 6, HikariCP, Logback)
config/tomcat/       server.xml, tomcat-users.xml, setenv.sh (G1GC + GC log + heap dump)
config/nginx/        reverse proxy with keepalive upstream
config/monitoring/   alerting thresholds, Splunk queries, Grafana panels
scripts/             health-check, jvm-monitoring, thread/heap dump, GC log analysis
docs/                PDF-ready technical guides + ARCHITECTURE.md / architecture-diagram.svg (visual diagrams)
runbook/RUNBOOK.md   operations runbook
docker/              Dockerfile + docker-compose (Tomcat + MySQL + Nginx)
```

## Quick start

```bash
cd app && mvn clean package
docker compose -f docker/docker-compose.yml up --build
./scripts/health-check.sh        # all six /api endpoints return 200
```

Architecture: `Client -> Nginx (:80) -> Tomcat (:8080, Spring MVC REST) -> HikariCP -> MySQL (:3306)`.

See `docs/PROJECT_EXPLANATION.md` for the full JD-to-implementation mapping and `runbook/RUNBOOK.md` for operations.

# Architecture Diagrams

Visual reference for the middleware-monitoring-app. A static, high-resolution version is in [architecture-diagram.svg](architecture-diagram.svg).

## 1. High-level architecture

```mermaid
flowchart LR
    C[Client / Browser / health probe] -->|HTTP :80| N[Nginx reverse proxy
    keepalive upstream, X-Forwarded-* headers]
    N -->|proxy_pass :8080| T[Tomcat 10.1 :8080
    Spring MVC 6 WAR
    DispatcherServlet on /]
    T --> MC[MonitoringController /api/*
    health, info, jvm, pool, threads, db/tables]
    MC --> MS[MonitoringService + ThreadDumpUtil]
    MS --> DAO[DemoDao
    JdbcTemplate + try-with-resources]
    DAO --> H[HikariCP MiddlewareDemoPool
    max 20, minIdle 5, leak detection 60s,
    prep-stmt cache]
    H -->|JDBC :3306| DB[(MySQL 8
    middleware_demo / demo_records)]
```

## 2. Request lifecycle (one /api call)

```mermaid
sequenceDiagram
    participant C as Client
    participant N as Nginx :80
    participant T as Tomcat :8080
    participant MC as MonitoringController
    participant S as MonitoringService
    participant P as HikariCP
    participant DB as MySQL :3306
    C->>N: GET /api/health
    N->>T: proxy_pass (keepalive conn)
    T->>MC: DispatcherServlet routes /api/health
    MC->>S: health()
    S->>P: borrow connection
    P->>DB: SELECT 1
    DB-->>P: 1
    P-->>S: return connection
    S-->>MC: {"status":"UP"}
    MC-->>T: JSON 200
    T-->>N: 200
    N-->>C: 200 {"status":"UP"}
```

## 3. Observability pipeline

```mermaid
flowchart TB
    subgraph App[Tomcat JVM]
        API[/api/jvm · /api/pool · /api/threads/]
        LOG[logback rolling app.log]
        GC[gc.log -Xlog:gc*]
        HD[heapdump.hprof on OOM]
    end
    API --> SCR[scripts/ health-check, jvm-monitoring,
    thread/heap dump, gc-log analysis]
    LOG --> SIEM[Splunk / ELK ingestion]
    GC --> SIEM
    SIEM --> GF[Grafana dashboards]
    SIEM --> AL[Alerts: heap>85%, GC p99>1s,
    Full GC>2/h, pool>80%, awaiting>0, deadlock]
    HD --> MAT[Eclipse MAT / VisualVM offline analysis]
```

## 4. Deployment topology (docker compose)

```mermaid
flowchart LR
    subgraph Host[docker host]
        N[nginx:1.27-alpine
        :80 published] --> T[tomcat:10.1-jdk17
        middleware-monitoring-app.war as ROOT.war
        :8080 published, volume app-logs]
        T --> M[(mysql:8
        :3306 published
        volume mysql-data + init SQL)]
    end
    U[operator] -->|curl :80| N
    U -->|scripts/*.sh| T
```

## 5. JVM internals exposed by /api/jvm

```mermaid
flowchart TB
    subgraph JVM[Java 17, G1GC, -Xms512m -Xmx1024m]
        H[Heap: used / committed / max]
        NH[Non-heap: metaspace, code cache]
        TH[Threads: count, daemon, peak]
        GC[GC collectors + count + time]
    end
    H & NH & TH & GC --> E[/api/jvm JSON]
```

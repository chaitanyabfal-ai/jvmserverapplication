# Tech Stack Overview — app-server equivalents

The demo runs on **Tomcat 10.1 + Nginx**, but the same patterns apply across servers.

| Concern | Tomcat 10.1 (this project) | WebSphere Liberty | JBoss / WildFly | IIS |
|---|---|---|---|---|
| Deploy unit | WAR in `webapps/` | WAR/EAR in `dropins/` or via admin console | WAR in `standalone/deployments/` | WAR via WAR-deploy or app cmd |
| Main config | `conf/server.xml` | `server.xml` (XML, much smaller) | `standalone.xml` / `domain.xml` | `applicationHost.config`, IIS Manager |
| Thread pool | Connector `maxThreads` (200) | `webContainer maxThreads` | `http-listener max-threads` (default 200+) | process model + `processModel`, app-pool queue |
| Connection pool | HikariCP in-app (`AppConfig`) | Liberty `dataSource` JNDI + built-in pool | IronJacamar datasource in `standalone.xml` | app-level pool (HikariCP in .NET/Java apps) |
| JVM args | `bin/setenv.sh` `JAVA_OPTS` | `jvm.options` | `standalone.conf` | n/a (CLR) — use .NET equivalents |
| GC log | `-Xlog:gc*` in `setenv.sh` | `-Xlog:gc*` in `jvm.options` | `-Xlog:gc*` in `standalone.conf` | n/a |
| Heap dump on OOM | `-XX:+HeapDumpOnOutOfMemoryError` | same JVM flag | same JVM flag | n/a |
| Access log | `AccessLogValve` | `httpEndpoint accessLogging` | `access-log` in undertow | IIS logs (W3C) |
| Reverse proxy | Nginx upstream keepalive | IBM HTTP Server / Datapower | mod_cluster / Apache httpd | ARR (Application Request Routing) |
| Admin console | Tomcat Manager (`tomcat-users.xml`) | Liberty admin center (`https://host:9443/adminCenter`) | WildFly console `/console` | IIS Manager |

## Nginx fronting (this project)

`config/nginx/nginx.conf` proxies `:80 -> tomcat:8080` with `proxy_http_version 1.1`, `Connection ""`, and an `upstream` block with `keepalive 32` so Nginx reuses backend connections instead of paying TCP setup per request.

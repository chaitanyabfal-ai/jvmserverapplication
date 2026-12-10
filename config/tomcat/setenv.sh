#!/bin/sh
# JVM tuning for the middleware monitoring demo (Java 17, G1GC).
LOG_DIR="${LOG_DIR:-/var/log/middleware-app}"
mkdir -p "${LOG_DIR}"

JAVA_OPTS="${JAVA_OPTS} -Xms512m -Xmx1024m"
JAVA_OPTS="${JAVA_OPTS} -XX:+UseG1GC -XX:MaxGCPauseMillis=200"
JAVA_OPTS="${JAVA_OPTS} -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=${LOG_DIR}/heapdump.hprof"
JAVA_OPTS="${JAVA_OPTS} -Xlog:gc*:file=${LOG_DIR}/gc.log:time,uptime,level,tags:filecount=10,filesize=50m"
JAVA_OPTS="${JAVA_OPTS} -DLOG_DIR=${LOG_DIR}"

export JAVA_OPTS

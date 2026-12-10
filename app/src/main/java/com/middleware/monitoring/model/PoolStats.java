package com.middleware.monitoring.model;

public class PoolStats {

    private final String poolName;
    private final int activeConnections;
    private final int idleConnections;
    private final int totalConnections;
    private final int threadsAwaitingConnection;

    public PoolStats(String poolName, int activeConnections, int idleConnections,
                     int totalConnections, int threadsAwaitingConnection) {
        this.poolName = poolName;
        this.activeConnections = activeConnections;
        this.idleConnections = idleConnections;
        this.totalConnections = totalConnections;
        this.threadsAwaitingConnection = threadsAwaitingConnection;
    }

    public String getPoolName() { return poolName; }
    public int getActiveConnections() { return activeConnections; }
    public int getIdleConnections() { return idleConnections; }
    public int getTotalConnections() { return totalConnections; }
    public int getThreadsAwaitingConnection() { return threadsAwaitingConnection; }
}

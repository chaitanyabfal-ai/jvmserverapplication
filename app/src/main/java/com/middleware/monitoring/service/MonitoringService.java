package com.middleware.monitoring.service;

import com.middleware.monitoring.dao.DemoDao;
import com.middleware.monitoring.model.AppInfo;
import com.middleware.monitoring.model.PoolStats;
import com.middleware.monitoring.util.ThreadDumpUtil;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MonitoringService {

    private final DataSource dataSource;
    private final DemoDao demoDao;

    public MonitoringService(DataSource dataSource, DemoDao demoDao) {
        this.dataSource = dataSource;
        this.demoDao = demoDao;
    }

    public Map<String, Object> health() {
        Map<String, Object> result = new LinkedHashMap<>();
        boolean dbUp = demoDao.ping();
        result.put("status", dbUp ? "UP" : "DOWN");
        result.put("database", dbUp ? "reachable" : "unreachable");
        return result;
    }

    public AppInfo info() {
        Runtime runtime = Runtime.getRuntime();
        return new AppInfo(
                "middleware-monitoring-app",
                "1.0.0",
                System.getProperty("java.version"),
                System.getProperty("java.vendor"),
                System.getProperty("os.name"),
                System.getProperty("os.arch"),
                runtime.availableProcessors(),
                ManagementFactory.getRuntimeMXBean().getUptime()
        );
    }

    public Map<String, Object> jvm() {
        MemoryMXBean memory = ManagementFactory.getMemoryMXBean();
        MemoryUsage heap = memory.getHeapMemoryUsage();
        MemoryUsage nonHeap = memory.getNonHeapMemoryUsage();

        List<String> collectors = new ArrayList<>();
        long totalGcCount = 0;
        long totalGcTime = 0;
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            collectors.add(gc.getName());
            totalGcCount += gc.getCollectionCount();
            totalGcTime += gc.getCollectionTime();
        }

        Map<String, Object> heapMap = new LinkedHashMap<>();
        heapMap.put("used", heap.getUsed());
        heapMap.put("committed", heap.getCommitted());
        heapMap.put("max", heap.getMax());
        heapMap.put("usedPercent", heap.getMax() > 0
                ? Math.round(heap.getUsed() * 10000.0 / heap.getMax()) / 100.0 : -1);

        Map<String, Object> nonHeapMap = new LinkedHashMap<>();
        nonHeapMap.put("used", nonHeap.getUsed());
        nonHeapMap.put("committed", nonHeap.getCommitted());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("heap", heapMap);
        result.put("nonHeap", nonHeapMap);
        result.put("threadCount", ManagementFactory.getThreadMXBean().getThreadCount());
        result.put("daemonThreadCount", ManagementFactory.getThreadMXBean().getDaemonThreadCount());
        result.put("gcCollectors", collectors);
        result.put("totalGcCount", totalGcCount);
        result.put("totalGcTimeMillis", totalGcTime);
        result.put("uptimeMillis", ManagementFactory.getRuntimeMXBean().getUptime());
        return result;
    }

    public PoolStats pool() {
        if (dataSource instanceof HikariDataSource hikari) {
            var poolMXBean = hikari.getHikariPoolMXBean();
            return new PoolStats(
                    hikari.getPoolName(),
                    poolMXBean.getActiveConnections(),
                    poolMXBean.getIdleConnections(),
                    poolMXBean.getTotalConnections(),
                    poolMXBean.getThreadsAwaitingConnection()
            );
        }
        return new PoolStats("unknown", -1, -1, -1, -1);
    }

    public Map<String, Object> threads() {
        return ThreadDumpUtil.snapshot();
    }

    public Map<String, Object> dbTables() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("tables", demoDao.listTables());
        result.put("demoRecordCount", demoDao.countDemoRecords());
        return result;
    }
}

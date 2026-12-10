package com.middleware.monitoring.controller;

import com.middleware.monitoring.model.AppInfo;
import com.middleware.monitoring.model.PoolStats;
import com.middleware.monitoring.service.MonitoringService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class MonitoringController {

    private final MonitoringService monitoringService;

    public MonitoringController(MonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return monitoringService.health();
    }

    @GetMapping("/info")
    public AppInfo info() {
        return monitoringService.info();
    }

    @GetMapping("/jvm")
    public Map<String, Object> jvm() {
        return monitoringService.jvm();
    }

    @GetMapping("/pool")
    public PoolStats pool() {
        return monitoringService.pool();
    }

    @GetMapping("/threads")
    public Map<String, Object> threads() {
        return monitoringService.threads();
    }

    @GetMapping("/db/tables")
    public Map<String, Object> dbTables() {
        return monitoringService.dbTables();
    }
}

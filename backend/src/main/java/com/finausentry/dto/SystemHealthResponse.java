package com.finausentry.dto;

import java.time.LocalDateTime;
import java.util.Map;

public class SystemHealthResponse {
    private String platform;
    private String version;
    private String status;
    private String environment;
    private LocalDateTime timestamp;
    private Map<String, Object> modules;
    private Map<String, Object> metrics;

    public SystemHealthResponse() {
        this.platform = "FINAUSENTRY AI-Powered Financial Crime & AML Platform";
        this.version = "1.0.0-SNAPSHOT";
        this.status = "UP";
        this.timestamp = LocalDateTime.now();
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Map<String, Object> getModules() {
        return modules;
    }

    public void setModules(Map<String, Object> modules) {
        this.modules = modules;
    }

    public Map<String, Object> getMetrics() {
        return metrics;
    }

    public void setMetrics(Map<String, Object> metrics) {
        this.metrics = metrics;
    }
}


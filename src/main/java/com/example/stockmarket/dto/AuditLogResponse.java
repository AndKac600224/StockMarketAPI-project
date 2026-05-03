

package com.example.stockmarket.dto;

import java.util.List;

public class AuditLogResponse {

    private List<LogEntry> log;

    public AuditLogResponse(List<LogEntry> log) {
        this.log = log;
    }

    public List<LogEntry> getLog() {
        return log;
    }

    public void setLog(List<LogEntry> log) {
        this.log = log;
    }
}

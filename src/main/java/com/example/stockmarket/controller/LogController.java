package com.example.stockmarket.controller;


import com.example.stockmarket.dto.AuditLogResponse;
import com.example.stockmarket.dto.LogEntry;
import com.example.stockmarket.model.AuditLogEntry;
import com.example.stockmarket.service.AuditLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class LogController {

    private final AuditLogService auditLogService;

    public LogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }
    // DI

    @GetMapping("/log")
    public ResponseEntity<AuditLogResponse> getLog() {
        List<AuditLogEntry> oldLogs = auditLogService.getAll();
        List<LogEntry> readyLogs = oldLogs.stream()
                .map(log -> new LogEntry(log.getType(), log.getWalletId(), log.getStockName()))
                .toList();


        AuditLogResponse finalAnswer = new AuditLogResponse(readyLogs);

        return ResponseEntity.ok(finalAnswer);

    }
}

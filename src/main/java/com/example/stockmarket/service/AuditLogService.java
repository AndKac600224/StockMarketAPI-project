package com.example.stockmarket.service;


import com.example.stockmarket.model.AuditLogEntry;
import com.example.stockmarket.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String type, String walletId, String stockName) {
        AuditLogEntry entry = new AuditLogEntry(type, walletId, stockName);
        auditLogRepository.save(entry); //kazemy bibliotekarzowi to zapisac
    }

    public List<AuditLogEntry> getAll() {
        return auditLogRepository.findAll();
    }
}

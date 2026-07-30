package com.portfolio.fundoffice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.fundoffice.domain.control.AuditLog;
import com.portfolio.fundoffice.domain.operator.Operator;
import com.portfolio.fundoffice.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

/** 감사 기록(v0.7) — 운영자 개입은 반드시 이 서비스를 거쳐 흔적을 남긴다 */
@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public AuditService(AuditLogRepository auditLogRepository, ObjectMapper objectMapper) {
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
    }

    public void record(Operator operator, String action, String targetTable, Object targetPk,
                       Object before, Object after, String reason) {
        auditLogRepository.save(AuditLog.builder()
                .operator(operator).actionCode(action)
                .targetTable(targetTable).targetPk(String.valueOf(targetPk))
                .beforeValue(toJson(before)).afterValue(toJson(after))
                .reason(reason).build());
    }

    private String toJson(Object value) {
        if (value == null) return null;
        try { return objectMapper.writeValueAsString(value); }
        catch (JsonProcessingException e) { return "\"" + value + "\""; }
    }
}

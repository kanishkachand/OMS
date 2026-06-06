package com.oms.mapper;

import com.oms.domain.entity.AuditLog;
import com.oms.dto.response.AuditLogResponse;
import org.springframework.stereotype.Component;

/**
 * Maps between AuditLog entities and response DTOs.
 */
@Component
public class AuditLogMapper {

    public AuditLogResponse toResponse(AuditLog auditLog) {
        return AuditLogResponse.builder()
                .id(auditLog.getId())
                .userId(auditLog.getUserId())
                .username(auditLog.getUsername())
                .action(auditLog.getAction())
                .entityType(auditLog.getEntityType())
                .entityId(auditLog.getEntityId())
                .details(auditLog.getDetails())
                .ipAddress(auditLog.getIpAddress())
                .createdAt(auditLog.getCreatedAt())
                .build();
    }
}

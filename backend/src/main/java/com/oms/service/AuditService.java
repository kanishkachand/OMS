package com.oms.service;

import com.oms.domain.entity.AuditLog;
import com.oms.repository.AuditLogRepository;
import com.oms.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Service for recording audit log entries.
 * <p>
 * Audit logging is fire-and-forget — it should never block or fail
 * the main business operation. All methods are async.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    /**
     * Logs an audit event for the currently authenticated user.
     */
    public void logAction(String action, String entityType, UUID entityId, String details) {
        try {
            UserPrincipal currentUser = getCurrentUser();
            UUID userId = currentUser != null ? currentUser.getId() : null;
            String username = currentUser != null ? currentUser.getUsername() : "SYSTEM";

            AuditLog auditLog = AuditLog.builder()
                    .userId(userId)
                    .username(username)
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .details(details)
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit: {} performed {} on {} {}", username, action, entityType, entityId);
        } catch (Exception e) {
            // Audit logging must never fail the main operation
            log.error("Failed to create audit log entry: {}", e.getMessage(), e);
        }
    }

    /**
     * Logs an audit event for a specific user (e.g., system operations).
     */
    public void logAction(UUID userId, String username, String action,
                          String entityType, UUID entityId, String details) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .userId(userId)
                    .username(username)
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .details(details)
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit: {} performed {} on {} {}", username, action, entityType, entityId);
        } catch (Exception e) {
            log.error("Failed to create audit log entry: {}", e.getMessage(), e);
        }
    }

    private UserPrincipal getCurrentUser() {
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
                return principal;
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}

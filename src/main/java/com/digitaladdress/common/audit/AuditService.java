package com.digitaladdress.common.audit;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class AuditService {

    private final JdbcTemplate jdbcTemplate;

    public AuditService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Async
    public void log(String entityType, UUID entityId, String action,
                    Map<String, Object> oldValues, Map<String, Object> newValues) {
        try {
            jdbcTemplate.update(
                """
                INSERT INTO audit_logs (entity_type, entity_id, action, old_values, new_values, created_at)
                VALUES (?, ?, ?, ?::jsonb, ?::jsonb, NOW())
                """,
                entityType,
                entityId,
                action,
                toJson(oldValues),
                toJson(newValues)
            );
        } catch (Exception e) {
            log.warn("Failed to write audit log for {}/{}/{}: {}", entityType, entityId, action, e.getMessage());
        }
    }

    private String toJson(Map<String, Object> map) {
        if (map == null || map.isEmpty()) return null;
        try {
            StringBuilder sb = new StringBuilder("{");
            map.forEach((k, v) -> {
                if (sb.length() > 1) sb.append(",");
                sb.append("\"").append(k).append("\":\"").append(v).append("\"");
            });
            sb.append("}");
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }
}

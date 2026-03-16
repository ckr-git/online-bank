package com.onlinebank.common.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinebank.common.trace.TraceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditEventRepository {

    private final AuditEventMapper auditEventMapper;
    private final ObjectMapper objectMapper;

    public void save(AuditEvent event) {
        if (event.getRequestId() == null) {
            event.setRequestId(TraceContext.getRequestId());
        }
        if (event.getCreatedAt() == null) {
            event.setCreatedAt(LocalDateTime.now());
        }
        auditEventMapper.insert(event);
    }

    public void save(Long userId, String userType, String action,
                     String resourceType, String resourceId, Object detail) {
        AuditEvent event = new AuditEvent();
        event.setUserId(userId);
        event.setUserType(userType);
        event.setAction(action);
        event.setResourceType(resourceType);
        event.setResourceId(resourceId);
        event.setDetail(toJson(detail));
        event.setRequestId(TraceContext.getRequestId());
        event.setCreatedAt(LocalDateTime.now());
        auditEventMapper.insert(event);
    }

    private String toJson(Object obj) {
        if (obj == null) return null;
        try {
            String json = objectMapper.writeValueAsString(obj);
            return json.length() > 2000 ? json.substring(0, 2000) : json;
        } catch (Exception e) {
            log.warn("Failed to serialize audit detail: {}", e.getMessage());
            return obj.toString();
        }
    }
}

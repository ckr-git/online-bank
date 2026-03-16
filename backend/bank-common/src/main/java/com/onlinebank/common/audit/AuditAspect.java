package com.onlinebank.common.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinebank.common.trace.TraceContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditEventRepository auditEventRepository;
    private final ObjectMapper objectMapper;

    @Around("@annotation(audited)")
    public Object around(ProceedingJoinPoint joinPoint, Audited audited) throws Throwable {
        HttpServletRequest request = getRequest();
        AuditEvent event = buildBaseEvent(request, audited);

        String resourceId = extractResourceId(joinPoint);
        event.setResourceId(resourceId);

        try {
            Object result = joinPoint.proceed();
            event.setDetail(toJson(Map.of("status", "SUCCESS", "result", summarize(result))));
            saveAsync(event);
            return result;
        } catch (Throwable ex) {
            event.setAction(audited.action() + "_FAILED");
            event.setDetail(toJson(Map.of("status", "FAILED", "error", ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName())));
            saveAsync(event);
            throw ex;
        }
    }

    private AuditEvent buildBaseEvent(HttpServletRequest request, Audited audited) {
        AuditEvent event = new AuditEvent();
        event.setAction(audited.action());
        event.setResourceType(audited.resourceType());
        event.setRequestId(TraceContext.getRequestId());
        event.setCreatedAt(LocalDateTime.now());

        if (request != null) {
            String userIdHeader = request.getHeader("X-User-Id");
            if (userIdHeader != null && !userIdHeader.isEmpty()) {
                try {
                    event.setUserId(Long.parseLong(userIdHeader));
                } catch (NumberFormatException ignored) {}
            }
            event.setUserType(request.getHeader("X-User-Type"));
            event.setIp(getClientIp(request));
            event.setDevice(request.getHeader("User-Agent"));
        }
        return event;
    }

    private String extractResourceId(ProceedingJoinPoint joinPoint) {
        MethodSignature sig = (MethodSignature) joinPoint.getSignature();
        Method method = sig.getMethod();
        Parameter[] params = method.getParameters();
        Object[] args = joinPoint.getArgs();

        for (int i = 0; i < params.length; i++) {
            if (args[i] == null) continue;
            for (Annotation ann : params[i].getAnnotations()) {
                if (ann instanceof PathVariable pv) {
                    String name = pv.value().isEmpty() ? params[i].getName() : pv.value();
                    if ("id".equalsIgnoreCase(name) || name.endsWith("Id")) {
                        return args[i].toString();
                    }
                }
                if (ann instanceof RequestParam rp) {
                    String name = rp.value().isEmpty() ? params[i].getName() : rp.value();
                    if ("id".equalsIgnoreCase(name)) {
                        return args[i].toString();
                    }
                }
            }
        }
        return null;
    }

    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isEmpty()) {
            return xff.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isEmpty()) {
            return realIp;
        }
        return request.getRemoteAddr();
    }

    private HttpServletRequest getRequest() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attrs != null ? attrs.getRequest() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private void saveAsync(AuditEvent event) {
        try {
            auditEventRepository.save(event);
        } catch (Exception e) {
            log.error("Failed to save audit event: action={}, error={}", event.getAction(), e.getMessage());
        }
    }

    private String toJson(Object obj) {
        try {
            String json = objectMapper.writeValueAsString(obj);
            return json.length() > 2000 ? json.substring(0, 2000) : json;
        } catch (Exception e) {
            return "{}";
        }
    }

    private String summarize(Object result) {
        if (result == null) return "null";
        String str = result.toString();
        return str.length() > 200 ? str.substring(0, 200) + "..." : str;
    }
}

package com.onlinebank.common.trace;

import java.util.UUID;

public final class TraceContext {

    private static final ThreadLocal<String> REQUEST_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> TRACE_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> SPAN_ID = new ThreadLocal<>();

    private TraceContext() {}

    public static String getRequestId() {
        return REQUEST_ID.get();
    }

    public static void setRequestId(String requestId) {
        REQUEST_ID.set(requestId);
    }

    public static String getTraceId() {
        return TRACE_ID.get();
    }

    public static void setTraceId(String traceId) {
        TRACE_ID.set(traceId);
    }

    public static String getSpanId() {
        return SPAN_ID.get();
    }

    public static void setSpanId(String spanId) {
        SPAN_ID.set(spanId);
    }

    public static void clear() {
        REQUEST_ID.remove();
        TRACE_ID.remove();
        SPAN_ID.remove();
    }

    public static String generateId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}

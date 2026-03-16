package com.onlinebank.common.saga;

import java.util.Map;

public interface SagaEventListener {
    String sagaType();

    String stepName();

    Map<String, Object> execute(Long sagaInstanceId, Integer stepOrder, Map<String, Object> payload);

    Map<String, Object> compensate(Long sagaInstanceId, Integer stepOrder, Map<String, Object> payload);
}

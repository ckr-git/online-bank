package com.onlinebank.common.idempotency;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.onlinebank.common.exception.BizException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private static final int DEFAULT_EXPIRE_HOURS = 24;

    private final IdempotencyRecordMapper idempotencyRecordMapper;
    private final ObjectMapper objectMapper;

    public void check(String bizType, String requestId) {
        if (requestId == null || requestId.isBlank()) {
            return;
        }
        int inserted = idempotencyRecordMapper.insertIgnore(
                requestId,
                bizType,
                null,
                LocalDateTime.now().plusHours(DEFAULT_EXPIRE_HOURS)
        );
        if (inserted == 0) {
            throw new BizException(409, "Duplicate request: " + requestId);
        }
    }

    public <T> T storeSuccess(String requestId, String bizType, Long userId, T result) {
        if (requestId == null || requestId.isBlank()) {
            return result;
        }
        String json;
        try {
            json = objectMapper.writeValueAsString(result);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize idempotency result for requestId={}", requestId, e);
            json = "{}";
        }
        idempotencyRecordMapper.updateResult(requestId, bizType, json);
        return result;
    }

    @Scheduled(cron = "${bank.idempotency.cleanup-cron:0 0 * * * *}")
    public void cleanupExpired() {
        int deleted = idempotencyRecordMapper.deleteExpired();
        if (deleted > 0) {
            log.info("Cleaned up {} expired idempotency records", deleted);
        }
    }
}

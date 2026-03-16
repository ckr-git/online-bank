package com.onlinebank.notification.consumer;

import com.onlinebank.notification.service.InAppNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventRouter {

    private final InAppNotificationService notificationService;

    private static final Map<String, String> EVENT_TEMPLATE_MAP = Map.ofEntries(
            Map.entry("TRANSFER_SUCCESS", "TRANSFER_SUCCESS"),
            Map.entry("LOAN_SUBMITTED", "LOAN_SUBMITTED"),
            Map.entry("LOAN_APPROVED", "LOAN_APPROVED"),
            Map.entry("LOAN_REJECTED", "LOAN_REJECTED"),
            Map.entry("LOAN_REPAID", "LOAN_REPAID"),
            Map.entry("CARD_SUBMITTED", "CARD_SUBMITTED"),
            Map.entry("CARD_APPROVED", "CARD_APPROVED"),
            Map.entry("CARD_REJECTED", "CARD_REJECTED"),
            Map.entry("CARD_REPAID", "CARD_REPAID"),
            Map.entry("DEPOSIT_CREATED", "DEPOSIT_CREATED"),
            Map.entry("DEPOSIT_WITHDRAWN", "DEPOSIT_WITHDRAWN"),
            Map.entry("FINANCE_PURCHASED", "FINANCE_PURCHASED"),
            Map.entry("FINANCE_REDEEMED", "FINANCE_REDEEMED")
    );

    @SuppressWarnings("unchecked")
    public void dispatch(String eventType, Map<String, Object> payload) {
        String templateCode = EVENT_TEMPLATE_MAP.get(eventType);
        if (templateCode == null) {
            log.debug("No template mapping for event: {}", eventType);
            return;
        }

        Object userIdObj = payload.get("userId");
        if (userIdObj == null) {
            log.warn("No userId in event payload: {}", eventType);
            return;
        }
        Long userId = userIdObj instanceof Number n ? n.longValue() : Long.parseLong(userIdObj.toString());

        Map<String, String> params = new HashMap<>();
        payload.forEach((k, v) -> {
            if (v != null) params.put(k, v.toString());
        });

        notificationService.send(userId, templateCode, params);
        log.debug("Notification dispatched: event={}, userId={}", eventType, userId);
    }
}

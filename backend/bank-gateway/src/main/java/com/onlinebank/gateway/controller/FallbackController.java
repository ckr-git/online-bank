package com.onlinebank.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class FallbackController {

    @RequestMapping("/fallback/rate-limit")
    public Mono<ResponseEntity<Map<String, Object>>> rateLimitFallback() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", 429);
        body.put("message", "Too many requests");
        body.put("data", null);
        return Mono.just(ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(body));
    }

    @RequestMapping("/fallback/notification")
    public Mono<ResponseEntity<Map<String, Object>>> notificationFallback() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", 503);
        body.put("message", "Notification service temporarily unavailable");
        body.put("data", List.of());
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body));
    }

    @RequestMapping("/fallback/reporting")
    public Mono<ResponseEntity<Map<String, Object>>> reportingFallback() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", 200);
        body.put("message", "Reporting service fallback response");
        body.put("data", List.of());
        return Mono.just(ResponseEntity.ok(body));
    }
}

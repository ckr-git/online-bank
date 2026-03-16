package com.onlinebank.notification.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.common.result.Result;
import com.onlinebank.notification.entity.NotificationMessage;
import com.onlinebank.notification.service.InAppNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final InAppNotificationService notificationService;

    @GetMapping("/unread")
    public Result<Page<NotificationMessage>> getUnread(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(notificationService.getUnread(userId, page, size));
    }

    @GetMapping("/unread/count")
    public Result<Long> getUnreadCount(@RequestHeader("X-User-Id") Long userId) {
        return Result.success(notificationService.getUnreadCount(userId));
    }

    @PostMapping("/{id}/read")
    public Result<Void> markRead(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        notificationService.markRead(userId, id);
        return Result.success();
    }

    @PostMapping("/read-all")
    public Result<Void> markAllRead(@RequestHeader("X-User-Id") Long userId) {
        notificationService.markAllRead(userId);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<Page<NotificationMessage>> getAll(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(notificationService.getAll(userId, page, size));
    }
}

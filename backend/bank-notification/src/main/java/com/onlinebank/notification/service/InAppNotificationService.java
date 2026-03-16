package com.onlinebank.notification.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.onlinebank.notification.entity.NotificationMessage;
import com.onlinebank.notification.entity.NotificationTemplate;
import com.onlinebank.notification.mapper.NotificationMessageMapper;
import com.onlinebank.notification.mapper.NotificationTemplateMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class InAppNotificationService {

    private final NotificationTemplateMapper templateMapper;
    private final NotificationMessageMapper messageMapper;

    public void send(Long userId, String templateCode, Map<String, String> params) {
        NotificationTemplate template = templateMapper.selectOne(
                new LambdaQueryWrapper<NotificationTemplate>()
                        .eq(NotificationTemplate::getTemplateCode, templateCode)
                        .eq(NotificationTemplate::getStatus, 1));
        if (template == null) {
            log.warn("Notification template not found: {}", templateCode);
            return;
        }

        String title = renderTemplate(template.getTitleTemplate(), params);
        String content = renderTemplate(template.getContentTemplate(), params);
        String bizType = params.getOrDefault("bizType", template.getBizType());
        String bizId = params.get("bizId");

        sendDirect(userId, title, content, bizType, bizId);
    }

    public void sendDirect(Long userId, String title, String content, String bizType, String bizId) {
        NotificationMessage message = new NotificationMessage();
        message.setUserId(userId);
        message.setChannel("IN_APP");
        message.setTitle(title);
        message.setContent(content);
        message.setStatus(0);
        message.setBizType(bizType);
        message.setBizId(bizId);
        message.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(message);
    }

    public Page<NotificationMessage> getUnread(Long userId, int page, int size) {
        return messageMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<NotificationMessage>()
                        .eq(NotificationMessage::getUserId, userId)
                        .eq(NotificationMessage::getStatus, 0)
                        .orderByDesc(NotificationMessage::getCreatedAt));
    }

    public Page<NotificationMessage> getAll(Long userId, int page, int size) {
        return messageMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<NotificationMessage>()
                        .eq(NotificationMessage::getUserId, userId)
                        .orderByDesc(NotificationMessage::getCreatedAt));
    }

    public long getUnreadCount(Long userId) {
        return messageMapper.selectCount(
                new LambdaQueryWrapper<NotificationMessage>()
                        .eq(NotificationMessage::getUserId, userId)
                        .eq(NotificationMessage::getStatus, 0));
    }

    public void markRead(Long userId, Long messageId) {
        messageMapper.update(null, new LambdaUpdateWrapper<NotificationMessage>()
                .eq(NotificationMessage::getId, messageId)
                .eq(NotificationMessage::getUserId, userId)
                .eq(NotificationMessage::getStatus, 0)
                .set(NotificationMessage::getStatus, 1)
                .set(NotificationMessage::getReadAt, LocalDateTime.now()));
    }

    public void markAllRead(Long userId) {
        messageMapper.update(null, new LambdaUpdateWrapper<NotificationMessage>()
                .eq(NotificationMessage::getUserId, userId)
                .eq(NotificationMessage::getStatus, 0)
                .set(NotificationMessage::getStatus, 1)
                .set(NotificationMessage::getReadAt, LocalDateTime.now()));
    }

    private String renderTemplate(String template, Map<String, String> params) {
        if (template == null) return "";
        String result = template;
        for (Map.Entry<String, String> entry : params.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue() != null ? entry.getValue() : "");
        }
        return result;
    }
}

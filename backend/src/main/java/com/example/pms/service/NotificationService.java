package com.example.pms.service;

import com.example.pms.common.PageResult;
import com.example.pms.entity.Notification;

public interface NotificationService {

    void notifyAdmins(String type, String title, String content);

    void notifyAllUsers(String type, String title, String content);

    PageResult<Notification> page(Long userId, int page, int size);

    long unreadCount(Long userId);

    void markRead(Long id, Long userId);

    void markAllRead(Long userId);

    void delete(Long id, Long userId);
}

package com.example.pms.service.impl;

import com.example.pms.common.PageParam;
import com.example.pms.common.PageResult;
import com.example.pms.entity.Notification;
import com.example.pms.entity.SysUser;
import com.example.pms.mapper.NotificationMapper;
import com.example.pms.mapper.SysUserMapper;
import com.example.pms.service.NotificationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;
    private final SysUserMapper sysUserMapper;

    public NotificationServiceImpl(NotificationMapper notificationMapper, SysUserMapper sysUserMapper) {
        this.notificationMapper = notificationMapper;
        this.sysUserMapper = sysUserMapper;
    }

    @Override
    public void notifyAdmins(String type, String title, String content) {
        notifyUsers(sysUserMapper.findSuperAdmins(), type, title, content);
    }

    @Override
    public void notifyAllUsers(String type, String title, String content) {
        notifyUsers(sysUserMapper.findAllActive(), type, title, content);
    }

    // 按账号逐条插入而非一条广播: 每个账号需要独立的已读状态, 可各自标记/删除
    private void notifyUsers(List<SysUser> users, String type, String title, String content) {
        for (SysUser user : users) {
            Notification n = new Notification();
            n.setUserId(user.getId());
            n.setType(type);
            n.setTitle(title);
            n.setContent(content);
            n.setIsRead(0);
            notificationMapper.insert(n);
        }
    }

    @Override
    public PageResult<Notification> page(Long userId, int page, int size) {
        PageParam pp = PageParam.of(page, size);
        long total = notificationMapper.countByUser(userId);
        List<Notification> list = notificationMapper.findPageByUser(userId, pp.offset(), pp.size());
        return new PageResult<>(total, list);
    }

    @Override
    public long unreadCount(Long userId) {
        return notificationMapper.countUnread(userId);
    }

    @Override
    public void markRead(Long id, Long userId) {
        notificationMapper.markRead(id, userId);
    }

    @Override
    public void markAllRead(Long userId) {
        notificationMapper.markAllRead(userId);
    }

    @Override
    public void delete(Long id, Long userId) {
        notificationMapper.deleteById(id, userId);
    }
}

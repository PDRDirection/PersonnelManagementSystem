package com.example.pms.service.impl;

import com.example.pms.common.PageParam;
import com.example.pms.common.PageResult;
import com.example.pms.entity.Announcement;
import com.example.pms.mapper.AnnouncementMapper;
import com.example.pms.service.AnnouncementService;
import com.example.pms.service.NotificationService;
import org.springframework.stereotype.Service;

@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementMapper announcementMapper;
    private final NotificationService notificationService;

    public AnnouncementServiceImpl(AnnouncementMapper announcementMapper, NotificationService notificationService) {
        this.announcementMapper = announcementMapper;
        this.notificationService = notificationService;
    }

    @Override
    public PageResult<Announcement> page(int page, int size) {
        PageParam pp = PageParam.of(page, size);
        return new PageResult<>(announcementMapper.count(), announcementMapper.findPage(pp.offset(), pp.size()));
    }

    @Override
    public Announcement create(Announcement announcement) {
        announcementMapper.insert(announcement);
        // 公告落库的同时给所有启用账号发通知, 用户打开通知中心即可看到
        notificationService.notifyAllUsers("ANNOUNCEMENT", announcement.getTitle(), announcement.getContent());
        return announcementMapper.findById(announcement.getId());
    }

    @Override
    public void delete(Long id) {
        if (announcementMapper.findById(id) == null) {
            throw new IllegalArgumentException("公告不存在");
        }
        announcementMapper.deleteById(id);
    }
}

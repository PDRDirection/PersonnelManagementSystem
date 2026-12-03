package com.example.pms.service;

import com.example.pms.common.PageResult;
import com.example.pms.entity.Announcement;

public interface AnnouncementService {

    PageResult<Announcement> page(int page, int size);

    Announcement create(Announcement announcement);

    void delete(Long id);
}

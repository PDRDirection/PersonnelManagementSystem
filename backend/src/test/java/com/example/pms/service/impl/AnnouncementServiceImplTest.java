package com.example.pms.service.impl;

import com.example.pms.entity.Announcement;
import com.example.pms.mapper.AnnouncementMapper;
import com.example.pms.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnnouncementServiceImplTest {

    @Mock
    private AnnouncementMapper announcementMapper;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private AnnouncementServiceImpl service;

    @Test
    void createPublishesToAllUsers() {
        Announcement announcement = new Announcement();
        announcement.setTitle("元旦放假通知");
        announcement.setContent("1 月 1 日放假一天");

        service.create(announcement);

        verify(announcementMapper).insert(announcement);
        verify(notificationService).notifyAllUsers("ANNOUNCEMENT", "元旦放假通知", "1 月 1 日放假一天");
    }

    @Test
    void deleteMissingAnnouncementThrows() {
        when(announcementMapper.findById(99L)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> service.delete(99L));
        verify(announcementMapper, never()).deleteById(any());
    }
}

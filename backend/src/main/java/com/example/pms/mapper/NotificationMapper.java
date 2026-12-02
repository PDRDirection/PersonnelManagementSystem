package com.example.pms.mapper;

import com.example.pms.entity.Notification;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface NotificationMapper {

    List<Notification> findPageByUser(@Param("userId") Long userId,
                                      @Param("offset") int offset,
                                      @Param("size") int size);

    long countByUser(@Param("userId") Long userId);

    long countUnread(@Param("userId") Long userId);

    int insert(Notification notification);

    int markRead(@Param("id") Long id, @Param("userId") Long userId);

    int markAllRead(@Param("userId") Long userId);

    int deleteById(@Param("id") Long id, @Param("userId") Long userId);
}

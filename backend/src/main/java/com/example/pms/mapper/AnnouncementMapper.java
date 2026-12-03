package com.example.pms.mapper;

import com.example.pms.entity.Announcement;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AnnouncementMapper {

    List<Announcement> findPage(@Param("offset") int offset, @Param("size") int size);

    long count();

    Announcement findById(@Param("id") Long id);

    void insert(Announcement announcement);

    void deleteById(@Param("id") Long id);
}

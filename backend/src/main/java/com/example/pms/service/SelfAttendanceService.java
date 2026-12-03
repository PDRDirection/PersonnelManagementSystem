package com.example.pms.service;

import com.example.pms.entity.Attendance;

import java.util.List;
import java.util.Map;

public interface SelfAttendanceService {

    Map<String, Object> today(Long userId);

    Attendance checkIn(Long userId);

    Attendance checkOut(Long userId);

    List<Attendance> history(Long userId);
}

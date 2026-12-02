package com.example.pms.service;

import com.example.pms.common.PageResult;
import com.example.pms.entity.Attendance;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface AttendanceService {

    PageResult<Attendance> page(String employeeKeyword, LocalDate startDate, LocalDate endDate,
                                String status, int page, int size);

    Attendance create(Attendance attendance);

    Attendance update(Long id, Attendance attendance);

    void delete(Long id);

    List<Attendance> listForExport(String employeeKeyword, LocalDate startDate, LocalDate endDate, String status);

    Map<String, Object> todayStats();
}

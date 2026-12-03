package com.example.pms.mapper;

import com.example.pms.entity.Attendance;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface AttendanceMapper {

    List<Attendance> findPage(@Param("employeeKeyword") String employeeKeyword,
                              @Param("startDate") LocalDate startDate,
                              @Param("endDate") LocalDate endDate,
                              @Param("status") String status,
                              @Param("offset") int offset,
                              @Param("size") int size);

    long count(@Param("employeeKeyword") String employeeKeyword,
               @Param("startDate") LocalDate startDate,
               @Param("endDate") LocalDate endDate,
               @Param("status") String status);

    Attendance findById(@Param("id") Long id);

    Attendance findByEmployeeAndDate(@Param("employeeId") Long employeeId,
                                     @Param("attendanceDate") LocalDate attendanceDate);

    List<Attendance> findRecentByEmployee(@Param("employeeId") Long employeeId,
                                          @Param("limit") int limit);

    int insert(Attendance attendance);

    int update(Attendance attendance);

    int deleteById(@Param("id") Long id);

    long countMonthAbnormal();

    long countMonthTotal();

    Map<String, Object> todayStats();

    List<Map<String, Object>> countByDayRecent(@Param("days") int days);
}

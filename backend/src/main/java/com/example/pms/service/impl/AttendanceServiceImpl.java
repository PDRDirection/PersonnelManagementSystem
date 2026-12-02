package com.example.pms.service.impl;

import com.example.pms.common.PageParam;
import com.example.pms.common.PageResult;
import com.example.pms.entity.Attendance;
import com.example.pms.mapper.AttendanceMapper;
import com.example.pms.mapper.EmployeeMapper;
import com.example.pms.service.AttendanceService;
import com.example.pms.service.NotificationService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceMapper attendanceMapper;
    private final EmployeeMapper employeeMapper;
    private final NotificationService notificationService;

    public AttendanceServiceImpl(AttendanceMapper attendanceMapper, EmployeeMapper employeeMapper, NotificationService notificationService) {
        this.attendanceMapper = attendanceMapper;
        this.employeeMapper = employeeMapper;
        this.notificationService = notificationService;
    }

    @Override
    public PageResult<Attendance> page(String employeeKeyword, LocalDate startDate, LocalDate endDate,
                                       String status, int page, int size) {
        PageParam pp = PageParam.of(page, size);
        return new PageResult<>(attendanceMapper.count(employeeKeyword, startDate, endDate, status),
                attendanceMapper.findPage(employeeKeyword, startDate, endDate, status, pp.offset(), pp.size()));
    }

    @Override
    public Attendance create(Attendance attendance) {
        if (employeeMapper.findById(attendance.getEmployeeId()) == null) {
            throw new IllegalArgumentException("所选员工不存在");
        }
        if (attendance.getStatus() == null || attendance.getStatus().isEmpty()) {
            attendance.setStatus("NORMAL");
        }
        attendanceMapper.insert(attendance);
        notifyIfAbnormal(attendance);
        return attendanceMapper.findById(attendance.getId());
    }

    @Override
    public Attendance update(Long id, Attendance attendance) {
        if (attendanceMapper.findById(id) == null) {
            throw new IllegalArgumentException("考勤记录不存在");
        }
        if (employeeMapper.findById(attendance.getEmployeeId()) == null) {
            throw new IllegalArgumentException("所选员工不存在");
        }
        attendance.setId(id);
        attendanceMapper.update(attendance);
        notifyIfAbnormal(attendance);
        return attendanceMapper.findById(id);
    }

    @Override
    public void delete(Long id) {
        if (attendanceMapper.findById(id) == null) {
            throw new IllegalArgumentException("考勤记录不存在");
        }
        attendanceMapper.deleteById(id);
    }

    @Override
    public List<Attendance> listForExport(String employeeKeyword, LocalDate startDate, LocalDate endDate, String status) {
        return attendanceMapper.findPage(employeeKeyword, startDate, endDate, status, 0, 10000);
    }

    private void notifyIfAbnormal(Attendance attendance) {
        if (attendance.getStatus() != null && !"NORMAL".equals(attendance.getStatus())) {
            notificationService.notifyAdmins("ATTENDANCE", "考勤异常",
                    employeeMapper.findById(attendance.getEmployeeId()).getName() + " " + attendance.getAttendanceDate() + " 状态: " + attendance.getStatus());
        }
    }

    @Override
    public Map<String, Object> todayStats() {
        return attendanceMapper.todayStats();
    }
}

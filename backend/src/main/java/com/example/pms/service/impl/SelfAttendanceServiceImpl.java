package com.example.pms.service.impl;

import com.example.pms.entity.Attendance;
import com.example.pms.entity.Employee;
import com.example.pms.entity.SysUser;
import com.example.pms.mapper.AttendanceMapper;
import com.example.pms.mapper.EmployeeMapper;
import com.example.pms.service.AttendanceService;
import com.example.pms.service.SelfAttendanceService;
import com.example.pms.service.UserService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SelfAttendanceServiceImpl implements SelfAttendanceService {

    private static final LocalTime WORK_START = LocalTime.of(9, 0);
    private static final LocalTime WORK_END = LocalTime.of(18, 0);

    private final AttendanceMapper attendanceMapper;
    private final AttendanceService attendanceService;
    private final EmployeeMapper employeeMapper;
    private final UserService userService;

    public SelfAttendanceServiceImpl(AttendanceMapper attendanceMapper, AttendanceService attendanceService,
                                     EmployeeMapper employeeMapper, UserService userService) {
        this.attendanceMapper = attendanceMapper;
        this.attendanceService = attendanceService;
        this.employeeMapper = employeeMapper;
        this.userService = userService;
    }

    @Override
    public Map<String, Object> today(Long userId) {
        Employee employee = requireEmployee(userId);
        Attendance record = attendanceMapper.findByEmployeeAndDate(employee.getId(), LocalDate.now());
        Map<String, Object> data = new HashMap<>();
        data.put("employeeName", employee.getName());
        data.put("record", record);
        data.put("canCheckIn", record == null || record.getCheckInTime() == null);
        data.put("canCheckOut", record != null && record.getCheckInTime() != null && record.getCheckOutTime() == null);
        return data;
    }

    @Override
    public Attendance checkIn(Long userId) {
        Employee employee = requireEmployee(userId);
        LocalDate today = LocalDate.now();
        Attendance existing = attendanceMapper.findByEmployeeAndDate(employee.getId(), today);
        if (existing != null && existing.getCheckInTime() != null) {
            throw new IllegalArgumentException("今天已签到，请勿重复打卡");
        }
        LocalTime now = LocalTime.now();
        Attendance target = existing == null ? new Attendance() : existing;
        target.setEmployeeId(employee.getId());
        target.setAttendanceDate(today);
        target.setCheckInTime(now);
        // 超过上班时间签到记为迟到, 由 AttendanceService 统一触发异常通知
        target.setStatus(now.isAfter(WORK_START) ? "LATE" : "NORMAL");
        return existing == null ? attendanceService.create(target) : attendanceService.update(existing.getId(), target);
    }

    @Override
    public Attendance checkOut(Long userId) {
        Employee employee = requireEmployee(userId);
        Attendance existing = attendanceMapper.findByEmployeeAndDate(employee.getId(), LocalDate.now());
        if (existing == null || existing.getCheckInTime() == null) {
            throw new IllegalArgumentException("请先签到，再签退");
        }
        if (existing.getCheckOutTime() != null) {
            throw new IllegalArgumentException("今天已签退，请勿重复打卡");
        }
        LocalTime now = LocalTime.now();
        existing.setCheckOutTime(now);
        // 已迟到的记录保留迟到状态; 否则早于下班时间签退记为早退
        if (!"LATE".equals(existing.getStatus())) {
            existing.setStatus(now.isBefore(WORK_END) ? "EARLY" : "NORMAL");
        }
        return attendanceService.update(existing.getId(), existing);
    }

    @Override
    public List<Attendance> history(Long userId) {
        Employee employee = requireEmployee(userId);
        return attendanceMapper.findRecentByEmployee(employee.getId(), 7);
    }

    /**
     * 自助打卡必须知道“我是谁”: 账号未绑定员工时拒绝操作, 避免替别人打卡。
     */
    private Employee requireEmployee(Long userId) {
        SysUser user = userService.getById(userId);
        if (user == null || user.getEmployeeId() == null) {
            throw new IllegalArgumentException("当前账号未绑定员工，请联系管理员");
        }
        Employee employee = employeeMapper.findById(user.getEmployeeId());
        if (employee == null) {
            throw new IllegalArgumentException("绑定的员工不存在，请联系管理员");
        }
        return employee;
    }
}

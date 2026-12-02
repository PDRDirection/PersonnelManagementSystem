package com.example.pms.service.impl;

import com.example.pms.mapper.AttendanceMapper;
import com.example.pms.mapper.CandidateMapper;
import com.example.pms.mapper.DepartmentMapper;
import com.example.pms.mapper.EmployeeMapper;
import com.example.pms.mapper.PositionMapper;
import com.example.pms.mapper.SalaryMapper;
import com.example.pms.mapper.SysUserMapper;
import com.example.pms.service.DashboardService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final EmployeeMapper employeeMapper;
    private final DepartmentMapper departmentMapper;
    private final PositionMapper positionMapper;
    private final AttendanceMapper attendanceMapper;
    private final SalaryMapper salaryMapper;
    private final CandidateMapper candidateMapper;
    private final SysUserMapper sysUserMapper;

    public DashboardServiceImpl(EmployeeMapper employeeMapper, DepartmentMapper departmentMapper,
                                PositionMapper positionMapper, AttendanceMapper attendanceMapper,
                                SalaryMapper salaryMapper, CandidateMapper candidateMapper,
                                SysUserMapper sysUserMapper) {
        this.employeeMapper = employeeMapper;
        this.departmentMapper = departmentMapper;
        this.positionMapper = positionMapper;
        this.attendanceMapper = attendanceMapper;
        this.salaryMapper = salaryMapper;
        this.candidateMapper = candidateMapper;
        this.sysUserMapper = sysUserMapper;
    }

    @Override
    public Map<String, Object> summary() {
        Map<String, Object> data = new HashMap<>();
        data.put("employeeCount", employeeMapper.count(null));
        data.put("departmentCount", departmentMapper.count(null));
        data.put("positionCount", positionMapper.count(null));
        data.put("monthAttendanceAbnormal", attendanceMapper.countMonthAbnormal());
        data.put("monthAttendanceTotal", attendanceMapper.countMonthTotal());
        data.put("unpaidSalaryCount", salaryMapper.countUnpaid());
        data.put("recruitingCount", candidateMapper.countRecruiting());
        data.put("userCount", sysUserMapper.count(null));
        data.put("latestEmployees", employeeMapper.findPage(null, 0, 5));
        data.put("latestCandidates", candidateMapper.findPage(null, null, 0, 5));
        data.put("deptDistribution", employeeMapper.countByDepartment());
        data.put("attendanceTrend", attendanceMapper.countByDayRecent(7));
        data.put("candidateStatus", candidateMapper.countByStatus());
        return data;
    }
}

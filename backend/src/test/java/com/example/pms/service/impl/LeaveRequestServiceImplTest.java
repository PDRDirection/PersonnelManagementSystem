package com.example.pms.service.impl;

import com.example.pms.entity.Employee;
import com.example.pms.entity.LeaveRequest;
import com.example.pms.mapper.EmployeeMapper;
import com.example.pms.mapper.LeaveRequestMapper;
import com.example.pms.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeaveRequestServiceImplTest {

    @Mock
    private LeaveRequestMapper leaveMapper;

    @Mock
    private EmployeeMapper employeeMapper;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private LeaveRequestServiceImpl service;

    private LeaveRequest buildLeave() {
        LeaveRequest leave = new LeaveRequest();
        leave.setEmployeeId(1L);
        leave.setLeaveType("SICK");
        leave.setStartDate(LocalDate.of(2026, 12, 1));
        leave.setEndDate(LocalDate.of(2026, 12, 3));
        leave.setReason("感冒发烧");
        return leave;
    }

    private Employee employee() {
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setName("张三");
        return employee;
    }

    @Test
    void createCalculatesDaysAndNotifies() {
        when(employeeMapper.findById(1L)).thenReturn(employee());
        LeaveRequest leave = buildLeave();

        service.create(leave);

        assertEquals(3, leave.getDays());
        assertEquals("PENDING", leave.getStatus());
        verify(leaveMapper).insert(leave);
        verify(notificationService).notifyAdmins(eq("LEAVE"), eq("员工请假申请"), contains("张三"));
    }

    @Test
    void createRejectsInvalidDateRange() {
        when(employeeMapper.findById(1L)).thenReturn(employee());
        LeaveRequest leave = buildLeave();
        leave.setEndDate(leave.getStartDate().minusDays(1));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> service.create(leave));

        assertEquals("结束日期不能早于开始日期", error.getMessage());
        verify(leaveMapper, never()).insert(any());
    }

    @Test
    void updateRejectsApprovedLeave() {
        LeaveRequest existing = buildLeave();
        existing.setStatus("APPROVED");
        when(leaveMapper.findById(5L)).thenReturn(existing);

        assertThrows(IllegalArgumentException.class, () -> service.update(5L, buildLeave()));
        verify(leaveMapper, never()).update(any());
    }

    @Test
    void approvePendingLeave() {
        LeaveRequest existing = buildLeave();
        existing.setStatus("PENDING");
        when(leaveMapper.findById(5L)).thenReturn(existing);

        service.approve(5L, "同意");

        verify(leaveMapper).updateStatus(5L, "APPROVED", "同意");
    }

    @Test
    void rejectPendingLeave() {
        LeaveRequest existing = buildLeave();
        existing.setStatus("PENDING");
        when(leaveMapper.findById(5L)).thenReturn(existing);

        service.reject(5L, "当前项目紧张");

        verify(leaveMapper).updateStatus(5L, "REJECTED", "当前项目紧张");
    }

    @Test
    void approveRejectsAlreadyApprovedLeave() {
        LeaveRequest existing = buildLeave();
        existing.setStatus("APPROVED");
        when(leaveMapper.findById(5L)).thenReturn(existing);

        assertThrows(IllegalArgumentException.class, () -> service.approve(5L, "重复审批"));
        verify(leaveMapper, never()).updateStatus(any(), any(), any());
    }

    @Test
    void deleteRejectsApprovedLeave() {
        LeaveRequest existing = buildLeave();
        existing.setStatus("APPROVED");
        when(leaveMapper.findById(5L)).thenReturn(existing);

        assertThrows(IllegalArgumentException.class, () -> service.delete(5L));
        verify(leaveMapper, never()).deleteById(any());
    }
}

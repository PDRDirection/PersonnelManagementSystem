package com.example.pms.service.impl;

import com.example.pms.entity.Attendance;
import com.example.pms.entity.Employee;
import com.example.pms.entity.SysUser;
import com.example.pms.mapper.AttendanceMapper;
import com.example.pms.mapper.EmployeeMapper;
import com.example.pms.service.AttendanceService;
import com.example.pms.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SelfAttendanceServiceImplTest {

    @Mock
    private AttendanceMapper attendanceMapper;

    @Mock
    private AttendanceService attendanceService;

    @Mock
    private EmployeeMapper employeeMapper;

    @Mock
    private UserService userService;

    @InjectMocks
    private SelfAttendanceServiceImpl service;

    private SysUser boundUser() {
        SysUser user = new SysUser();
        user.setId(4L);
        user.setEmployeeId(1L);
        return user;
    }

    private Employee employee() {
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setName("王伟");
        return employee;
    }

    private void mockBoundEmployee() {
        when(userService.getById(4L)).thenReturn(boundUser());
        when(employeeMapper.findById(1L)).thenReturn(employee());
    }

    @Test
    void unboundUserCannotCheckIn() {
        SysUser user = new SysUser();
        user.setEmployeeId(null);
        when(userService.getById(4L)).thenReturn(user);

        assertThrows(IllegalArgumentException.class, () -> service.checkIn(4L));
        verify(attendanceService, never()).create(any());
    }

    @Test
    void duplicateCheckInRejected() {
        mockBoundEmployee();
        Attendance existing = new Attendance();
        existing.setCheckInTime(LocalTime.of(9, 30));
        when(attendanceMapper.findByEmployeeAndDate(anyLong(), any(LocalDate.class))).thenReturn(existing);

        assertThrows(IllegalArgumentException.class, () -> service.checkIn(4L));
        verify(attendanceService, never()).create(any());
        verify(attendanceService, never()).update(anyLong(), any());
    }

    @Test
    void checkInCreatesRecord() {
        mockBoundEmployee();
        when(attendanceMapper.findByEmployeeAndDate(anyLong(), any(LocalDate.class))).thenReturn(null);
        when(attendanceService.create(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Attendance result = service.checkIn(4L);

        assertNotNull(result.getCheckInTime());
        assertNotNull(result.getStatus());
        verify(attendanceService).create(any());
    }

    @Test
    void checkOutWithoutCheckInRejected() {
        mockBoundEmployee();
        when(attendanceMapper.findByEmployeeAndDate(anyLong(), any(LocalDate.class))).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> service.checkOut(4L));
        verify(attendanceService, never()).update(anyLong(), any());
    }

    @Test
    void checkOutUpdatesRecord() {
        mockBoundEmployee();
        Attendance existing = new Attendance();
        existing.setId(9L);
        existing.setCheckInTime(LocalTime.of(9, 0));
        when(attendanceMapper.findByEmployeeAndDate(anyLong(), any(LocalDate.class))).thenReturn(existing);
        when(attendanceService.update(anyLong(), any())).thenAnswer(invocation -> invocation.getArgument(1));

        Attendance result = service.checkOut(4L);

        assertNotNull(result.getCheckOutTime());
        verify(attendanceService).update(anyLong(), any());
    }
}

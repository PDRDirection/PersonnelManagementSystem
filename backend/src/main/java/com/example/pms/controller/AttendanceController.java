package com.example.pms.controller;

import com.example.pms.common.Result;
import com.example.pms.common.CsvUtil;
import com.example.pms.dto.AttendanceRequest;
import com.example.pms.entity.Attendance;
import com.example.pms.service.AttendanceService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping
    public Result<?> page(@RequestParam(required = false) String employeeKeyword,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                          @RequestParam(required = false) String status,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size) {
        return Result.ok(attendanceService.page(employeeKeyword, startDate, endDate, status, page, size));
    }

    @GetMapping("/today")
    public Result<?> today() {
        return Result.ok(attendanceService.todayStats());
    }

    @PostMapping
    public Result<?> create(@Valid @RequestBody AttendanceRequest req) {
        return Result.ok(attendanceService.create(toEntity(req)));
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody AttendanceRequest req) {
        return Result.ok(attendanceService.update(id, toEntity(req)));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        attendanceService.delete(id);
        return Result.ok(null);
    }

    @GetMapping("/export")
    public void export(@RequestParam(required = false) String employeeKeyword,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                       @RequestParam(required = false) String status,
                       HttpServletResponse response) throws IOException {
        List<Attendance> list = attendanceService.listForExport(employeeKeyword, startDate, endDate, status);
        Map<String, String> statusNames = new HashMap<>();
        statusNames.put("NORMAL", "正常");
        statusNames.put("LATE", "迟到");
        statusNames.put("EARLY", "早退");
        statusNames.put("ABSENT", "缺勤");
        statusNames.put("LEAVE", "请假");
        List<String[]> rows = new ArrayList<>();
        for (Attendance a : list) {
            rows.add(new String[]{
                    a.getEmployeeName(), a.getAttendanceDate() == null ? "" : a.getAttendanceDate().toString(),
                    a.getCheckInTime() == null ? "" : a.getCheckInTime().toString(),
                    a.getCheckOutTime() == null ? "" : a.getCheckOutTime().toString(),
                    statusNames.getOrDefault(a.getStatus(), a.getStatus()), a.getRemark()
            });
        }
        CsvUtil.write(response, "attendance.csv", new String[]{"员工", "日期", "签到", "签退", "状态", "备注"}, rows);
    }

    private Attendance toEntity(AttendanceRequest req) {
        Attendance a = new Attendance();
        a.setEmployeeId(req.getEmployeeId());
        a.setAttendanceDate(req.getAttendanceDate());
        a.setCheckInTime(req.getCheckInTime());
        a.setCheckOutTime(req.getCheckOutTime());
        a.setStatus(req.getStatus());
        a.setRemark(req.getRemark());
        return a;
    }
}

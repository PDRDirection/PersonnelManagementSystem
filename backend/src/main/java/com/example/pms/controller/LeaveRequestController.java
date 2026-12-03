package com.example.pms.controller;

import com.example.pms.common.CsvUtil;
import com.example.pms.common.Result;
import com.example.pms.dto.LeaveApprovalDto;
import com.example.pms.dto.LeaveRequestDto;
import com.example.pms.entity.LeaveRequest;
import com.example.pms.entity.SysUser;
import com.example.pms.service.LeaveRequestService;
import com.example.pms.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveRequestController {

    private final LeaveRequestService leaveService;
    private final UserService userService;

    public LeaveRequestController(LeaveRequestService leaveService, UserService userService) {
        this.leaveService = leaveService;
        this.userService = userService;
    }

    @GetMapping
    public Result<?> page(@RequestParam(required = false) String employeeKeyword,
                          @RequestParam(required = false) String status,
                          @RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size) {
        return Result.ok(leaveService.page(employeeKeyword, status, page, size));
    }

    @PostMapping
    public Result<?> create(@Valid @RequestBody LeaveRequestDto req) {
        return Result.ok(leaveService.create(toEntity(req)));
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody LeaveRequestDto req) {
        return Result.ok(leaveService.update(id, toEntity(req)));
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        leaveService.delete(id);
        return Result.ok(null);
    }

    @PutMapping("/{id}/approve")
    public Result<?> approve(HttpServletRequest request, @PathVariable Long id,
                             @RequestBody(required = false) LeaveApprovalDto req) {
        Result<?> forbid = checkSuperAdmin(request);
        if (forbid != null) return forbid;
        return Result.ok(leaveService.approve(id, req == null ? null : req.getRemark()));
    }

    @PutMapping("/{id}/reject")
    public Result<?> reject(HttpServletRequest request, @PathVariable Long id,
                            @RequestBody(required = false) LeaveApprovalDto req) {
        Result<?> forbid = checkSuperAdmin(request);
        if (forbid != null) return forbid;
        return Result.ok(leaveService.reject(id, req == null ? null : req.getRemark()));
    }

    @GetMapping("/export")
    public void export(@RequestParam(required = false) String employeeKeyword,
                       @RequestParam(required = false) String status,
                       HttpServletResponse response) throws IOException {
        List<LeaveRequest> list = leaveService.listForExport(employeeKeyword, status);
        List<String[]> rows = new ArrayList<>();
        for (LeaveRequest leave : list) {
            rows.add(new String[]{
                    leave.getEmployeeName(), leaveTypeText(leave.getLeaveType()),
                    String.valueOf(leave.getStartDate()), String.valueOf(leave.getEndDate()),
                    String.valueOf(leave.getDays()), leave.getReason(),
                    leaveStatusText(leave.getStatus()), leave.getRemark()
            });
        }
        CsvUtil.write(response, "leaves.csv",
                new String[]{"员工", "类型", "开始日期", "结束日期", "天数", "原因", "状态", "审批备注"}, rows);
    }

    private LeaveRequest toEntity(LeaveRequestDto req) {
        LeaveRequest leave = new LeaveRequest();
        leave.setEmployeeId(req.getEmployeeId());
        leave.setLeaveType(req.getLeaveType());
        leave.setStartDate(req.getStartDate());
        leave.setEndDate(req.getEndDate());
        leave.setReason(req.getReason());
        return leave;
    }

    private Result<?> checkSuperAdmin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SysUser current = userService.getById(userId);
        if (current == null || !"SUPER_ADMIN".equals(current.getRole())) {
            return new Result<>(403, "仅超级管理员可执行此操作", null);
        }
        return null;
    }

    private String leaveTypeText(String type) {
        if (type == null) return "";
        switch (type) {
            case "ANNUAL": return "年假";
            case "SICK": return "病假";
            case "PERSONAL": return "事假";
            case "MARRIAGE": return "婚假";
            case "MATERNITY": return "产假";
            default: return "其他";
        }
    }

    private String leaveStatusText(String status) {
        if (status == null) return "";
        switch (status) {
            case "PENDING": return "待审批";
            case "APPROVED": return "已批准";
            case "REJECTED": return "已驳回";
            default: return status;
        }
    }
}

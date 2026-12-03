package com.example.pms.service.impl;

import com.example.pms.common.PageParam;
import com.example.pms.common.PageResult;
import com.example.pms.entity.Employee;
import com.example.pms.entity.LeaveRequest;
import com.example.pms.mapper.EmployeeMapper;
import com.example.pms.mapper.LeaveRequestMapper;
import com.example.pms.service.LeaveRequestService;
import com.example.pms.service.NotificationService;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LeaveRequestServiceImpl implements LeaveRequestService {

    private static final String PENDING = "PENDING";
    private static final String APPROVED = "APPROVED";
    private static final String REJECTED = "REJECTED";

    private final LeaveRequestMapper leaveMapper;
    private final EmployeeMapper employeeMapper;
    private final NotificationService notificationService;

    public LeaveRequestServiceImpl(LeaveRequestMapper leaveMapper, EmployeeMapper employeeMapper,
                                   NotificationService notificationService) {
        this.leaveMapper = leaveMapper;
        this.employeeMapper = employeeMapper;
        this.notificationService = notificationService;
    }

    @Override
    public PageResult<LeaveRequest> page(String employeeKeyword, String status, int page, int size) {
        PageParam pp = PageParam.of(page, size);
        return new PageResult<>(leaveMapper.count(employeeKeyword, status),
                leaveMapper.findPage(employeeKeyword, status, pp.offset(), pp.size()));
    }

    @Override
    public LeaveRequest create(LeaveRequest leave) {
        validateAndFill(leave);
        leave.setStatus(PENDING);
        leaveMapper.insert(leave);
        notifyNewLeave(leave);
        return leaveMapper.findById(leave.getId());
    }

    @Override
    public LeaveRequest update(Long id, LeaveRequest leave) {
        requirePending(id);
        validateAndFill(leave);
        leave.setId(id);
        leaveMapper.update(leave);
        return leaveMapper.findById(id);
    }

    @Override
    public void delete(Long id) {
        requirePending(id);
        leaveMapper.deleteById(id);
    }

    @Override
    public LeaveRequest approve(Long id, String remark) {
        return changeStatus(id, APPROVED, remark);
    }

    @Override
    public LeaveRequest reject(Long id, String remark) {
        return changeStatus(id, REJECTED, remark);
    }

    private LeaveRequest changeStatus(Long id, String status, String remark) {
        requirePending(id);
        leaveMapper.updateStatus(id, status, remark);
        return leaveMapper.findById(id);
    }

    @Override
    public List<LeaveRequest> listForExport(String employeeKeyword, String status) {
        return leaveMapper.findPage(employeeKeyword, status, 0, 10000);
    }

    /**
     * 只有待审批的请假允许编辑/删除/审批, 已审批的记录作为审批历史保留。
     */
    private LeaveRequest requirePending(Long id) {
        LeaveRequest existing = leaveMapper.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("请假记录不存在");
        }
        if (!PENDING.equals(existing.getStatus())) {
            throw new IllegalArgumentException("该请假已审批，不能继续操作");
        }
        return existing;
    }

    /**
     * 校验员工与日期, 并由服务端计算请假天数(含首尾), 不信任前端传值。
     */
    private void validateAndFill(LeaveRequest leave) {
        Employee employee = employeeMapper.findById(leave.getEmployeeId());
        if (employee == null) {
            throw new IllegalArgumentException("所选员工不存在");
        }
        if (leave.getStartDate() == null || leave.getEndDate() == null) {
            throw new IllegalArgumentException("请选择请假开始和结束日期");
        }
        if (leave.getEndDate().isBefore(leave.getStartDate())) {
            throw new IllegalArgumentException("结束日期不能早于开始日期");
        }
        leave.setDays((int) (ChronoUnit.DAYS.between(leave.getStartDate(), leave.getEndDate()) + 1));
        leave.setEmployeeName(employee.getName());
    }

    private void notifyNewLeave(LeaveRequest leave) {
        notificationService.notifyAdmins("LEAVE", "员工请假申请",
                leave.getEmployeeName() + " " + leave.getStartDate() + " 至 " + leave.getEndDate()
                        + " 共 " + leave.getDays() + " 天");
    }
}

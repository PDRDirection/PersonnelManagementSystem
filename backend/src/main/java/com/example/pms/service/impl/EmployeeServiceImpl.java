package com.example.pms.service.impl;

import com.example.pms.common.PageParam;
import com.example.pms.common.PageResult;
import com.example.pms.entity.Employee;
import com.example.pms.mapper.EmployeeMapper;
import com.example.pms.service.EmployeeService;
import com.example.pms.service.NotificationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeMapper employeeMapper;
    private final NotificationService notificationService;

    public EmployeeServiceImpl(EmployeeMapper employeeMapper, NotificationService notificationService) {
        this.employeeMapper = employeeMapper;
        this.notificationService = notificationService;
    }

    @Override
    public PageResult<Employee> page(String keyword, int page, int size) {
        PageParam pp = PageParam.of(page, size);
        return new PageResult<>(employeeMapper.count(keyword), employeeMapper.findPage(keyword, pp.offset(), pp.size()));
    }

    @Override
    public List<Employee> listAll() {
        return employeeMapper.findAll();
    }

    @Override
    public Employee getById(Long id) {
        Employee employee = employeeMapper.findById(id);
        if (employee == null) {
            throw new IllegalArgumentException("员工不存在");
        }
        return employee;
    }

    @Override
    public Employee create(Employee employee) {
        if (employee.getStatus() == null) {
            employee.setStatus(1);
        }
        if (employee.getEmploymentType() == null || employee.getEmploymentType().isEmpty()) {
            employee.setEmploymentType("FORMAL");
        }
        employeeMapper.insert(employee);
        notificationService.notifyAdmins("EMPLOYEE", "新员工入职",
                "员工「" + employee.getName() + "」已入职" + (employee.getDepartment() != null && !employee.getDepartment().isEmpty() ? "（" + employee.getDepartment() + "）" : ""));
        return employeeMapper.findById(employee.getId());
    }

    @Override
    public Employee update(Long id, Employee employee) {
        if (employeeMapper.findById(id) == null) {
            throw new IllegalArgumentException("员工不存在");
        }
        employee.setId(id);
        employeeMapper.update(employee);
        return employeeMapper.findById(id);
    }

    @Override
    public void delete(Long id) {
        if (employeeMapper.findById(id) == null) {
            throw new IllegalArgumentException("员工不存在");
        }
        employeeMapper.deleteById(id);
    }

    @Override
    public Employee regularize(Long id) {
        Employee existing = employeeMapper.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("员工不存在");
        }
        if (!"PROBATION".equals(existing.getEmploymentType())) {
            throw new IllegalArgumentException("该员工已是正式员工，无需转正");
        }
        employeeMapper.regularize(id);
        notificationService.notifyAdmins("EMPLOYEE", "员工转正", "员工「" + existing.getName() + "」已转正");
        return employeeMapper.findById(id);
    }

    @Override
    public List<Employee> listForExport(String keyword) {
        return employeeMapper.findPage(keyword, 0, 10000);
    }
}
